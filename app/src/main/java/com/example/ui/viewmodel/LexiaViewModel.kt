package com.example.ui.viewmodel

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ai.GeminiLegalService
import com.example.data.export.DocumentExporter
import com.example.data.model.AppGlobalConfig
import com.example.data.model.AppRole
import com.example.data.model.BacnFavorite
import com.example.data.model.CaseRecord
import com.example.data.model.CaseStatus
import com.example.data.model.DeadlineRecord
import com.example.data.model.LawArticle
import com.example.data.model.LegalConversation
import com.example.data.model.LegalField
import com.example.data.model.LegalMessage
import com.example.data.model.LegalNote
import com.example.data.model.OfficialNotice
import com.example.data.model.ParaguayanLegalCatalog
import com.example.data.model.PortalCategory
import com.example.data.model.PortalResource
import com.example.data.model.UiState
import com.example.data.model.UserAccountProfile
import com.example.data.model.UserProfile
import com.example.data.model.WebViewSnapshot
import com.example.data.repository.LegalDataRepository
import com.example.data.security.SecurityManager
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout

enum class AppTab(val label: String) {
    INICIO("Inicio"),
    CHAT("Asistente"),
    LEYES("Leyes PY"),
    DESPACHO("Despacho"),
    REPORTES("Reportes"),
    ADMIN("Admin")
}

sealed interface QuickAiState {
    data object Idle : QuickAiState
    data object Loading : QuickAiState
    data class Streaming(val question: String, val partialAnswer: String) : QuickAiState
    data class Success(val question: String, val answer: String, val portalUrl: String) : QuickAiState
    data class Error(val message: String) : QuickAiState
}

class LexiaViewModel(
    private val repository: LegalDataRepository,
    private val aiService: GeminiLegalService,
    private val currentUserId: String,
    val isAdmin: Boolean = false,
    private val currentUserEmail: String = "",
    private val currentUserName: String = ""
) : ViewModel() {

    val appRole: AppRole = if (isAdmin) AppRole.ADMIN else AppRole.ABOGADO

    private companion object {
        const val TAG = "LexiaVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
        const val AI_TIMEOUT_MILLIS = 60_000L
        const val NOTE_AI_TIMEOUT_MILLIS = 30_000L
    }

    private val _selectedTab = MutableStateFlow(AppTab.INICIO)
    val selectedTab: StateFlow<AppTab> = _selectedTab.asStateFlow()

    private val _lawsSubTab = MutableStateFlow(0)
    val lawsSubTab: StateFlow<Int> = _lawsSubTab.asStateFlow()

    private val _despachoSubTab = MutableStateFlow(0)
    val despachoSubTab: StateFlow<Int> = _despachoSubTab.asStateFlow()

    private val _userProfile = MutableStateFlow(UserProfile.ABOGADO)
    val userProfile: StateFlow<UserProfile> = _userProfile.asStateFlow()

    private val _activeConversationId = MutableStateFlow<String?>(null)
    val activeConversationId: StateFlow<String?> = _activeConversationId.asStateFlow()

    private val _activePortal = MutableStateFlow<PortalResource?>(null)
    val activePortal: StateFlow<PortalResource?> = _activePortal.asStateFlow()

    private val _streamingReply = MutableStateFlow<String?>(null)
    val streamingReply: StateFlow<String?> = _streamingReply.asStateFlow()

    private val _isSendingMessage = MutableStateFlow(false)
    val isSendingMessage: StateFlow<Boolean> = _isSendingMessage.asStateFlow()

    private val _chatError = MutableStateFlow<String?>(null)
    val chatError: StateFlow<String?> = _chatError.asStateFlow()

    private val _selectedTopicTag = MutableStateFlow("General")
    val selectedTopicTag: StateFlow<String> = _selectedTopicTag.asStateFlow()

    private val _lastFailedPrompt = MutableStateFlow<String?>(null)
    val lastFailedPrompt: StateFlow<String?> = _lastFailedPrompt.asStateFlow()

    private val _isStructuringNote = MutableStateFlow(false)
    val isStructuringNote: StateFlow<Boolean> = _isStructuringNote.asStateFlow()

    private val _quickAiState = MutableStateFlow<QuickAiState>(QuickAiState.Idle)
    val quickAiState: StateFlow<QuickAiState> = _quickAiState.asStateFlow()

    private val _isPortalMinimized = MutableStateFlow(false)
    val isPortalMinimized: StateFlow<Boolean> = _isPortalMinimized.asStateFlow()

    private val _activeWebViewSnapshot = MutableStateFlow<WebViewSnapshot?>(null)
    val activeWebViewSnapshot: StateFlow<WebViewSnapshot?> = _activeWebViewSnapshot.asStateFlow()

    private var webViewLiveExtractor: (((url: String, title: String, text: String) -> Unit) -> Unit)? = null

    // Laws Search State
    private val _lawSearchQuery = MutableStateFlow("")
    val lawSearchQuery: StateFlow<String> = _lawSearchQuery.asStateFlow()

    private val _selectedLawField = MutableStateFlow<LegalField?>(null)
    val selectedLawField: StateFlow<LegalField?> = _selectedLawField.asStateFlow()

    private val _lawSearchResults = MutableStateFlow<List<LawArticle>>(emptyList())
    val lawSearchResults: StateFlow<List<LawArticle>> = _lawSearchResults.asStateFlow()

    private val _selectedLawArticle = MutableStateFlow<LawArticle?>(null)
    val selectedLawArticle: StateFlow<LawArticle?> = _selectedLawArticle.asStateFlow()

    // Cases State
    private val _caseStatusFilter = MutableStateFlow<CaseStatus?>(null)
    val caseStatusFilter: StateFlow<CaseStatus?> = _caseStatusFilter.asStateFlow()

    private val _caseSearchQuery = MutableStateFlow("")
    val caseSearchQuery: StateFlow<String> = _caseSearchQuery.asStateFlow()

    private val _selectedCaseDetail = MutableStateFlow<CaseRecord?>(null)
    val selectedCaseDetail: StateFlow<CaseRecord?> = _selectedCaseDetail.asStateFlow()

    private val _showNewCaseDialog = MutableStateFlow(false)
    val showNewCaseDialog: StateFlow<Boolean> = _showNewCaseDialog.asStateFlow()

    // Deadlines Dialog
    private val _showNewDeadlineDialog = MutableStateFlow(false)
    val showNewDeadlineDialog: StateFlow<Boolean> = _showNewDeadlineDialog.asStateFlow()

    // Security & Audit Log
    private val _showSecurityDialog = MutableStateFlow(false)
    val showSecurityDialog: StateFlow<Boolean> = _showSecurityDialog.asStateFlow()

    private val _isVaultUnlocked = MutableStateFlow(true)
    val isVaultUnlocked: StateFlow<Boolean> = _isVaultUnlocked.asStateFlow()

    private val _securityAuditLog = MutableStateFlow(
        listOf(
            "Sesión iniciada con validación Google & App Check",
            "Bóveda criptográfica SHA-256 inicializada",
            "MFA activo: Tokens de un solo uso configurados"
        )
    )
    val securityAuditLog: StateFlow<List<String>> = _securityAuditLog.asStateFlow()

    private val _snackbarEvents = MutableSharedFlow<String>(extraBufferCapacity = 6)
    val snackbarEvents: SharedFlow<String> = _snackbarEvents.asSharedFlow()

    val conversationsState: StateFlow<UiState<List<LegalConversation>>> =
        repository.observeConversations(currentUserId)
            .map<List<LegalConversation>, UiState<List<LegalConversation>>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing conversations", rootError)
                emit(UiState.Error(localizeErrorSpanish(rootError, "No se pudieron cargar tus consultas.")))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )

    val notesState: StateFlow<UiState<List<LegalNote>>> =
        repository.observeLegalNotes(currentUserId)
            .map<List<LegalNote>, UiState<List<LegalNote>>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing legal notes", rootError)
                emit(UiState.Error(localizeErrorSpanish(rootError, "No se pudieron cargar las notas jurídicas.")))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )

    val officialNoticesState: StateFlow<UiState<List<OfficialNotice>>> =
        repository.observeOfficialNotices(isAdmin)
            .map<List<OfficialNotice>, UiState<List<OfficialNotice>>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing official notices", rootError)
                emit(UiState.Error(localizeErrorSpanish(rootError, "No se pudieron cargar los avisos oficiales.")))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )

    val casesState: StateFlow<UiState<List<CaseRecord>>> =
        repository.observeCases(currentUserId)
            .map<List<CaseRecord>, UiState<List<CaseRecord>>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing cases", rootError)
                emit(UiState.Error(localizeErrorSpanish(rootError, "No se pudieron cargar los expedientes.")))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )

    val deadlinesState: StateFlow<UiState<List<DeadlineRecord>>> =
        repository.observeDeadlines(currentUserId)
            .map<List<DeadlineRecord>, UiState<List<DeadlineRecord>>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing deadlines", rootError)
                emit(UiState.Error(localizeErrorSpanish(rootError, "No se pudieron cargar los plazos procesales.")))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )

    @OptIn(ExperimentalCoroutinesApi::class)
    val messagesState: StateFlow<UiState<List<LegalMessage>>> =
        _activeConversationId
            .flatMapLatest { convId ->
                if (convId.isNullOrBlank()) {
                    flowOf(UiState.Success(emptyList()))
                } else {
                    repository.observeMessages(currentUserId, convId)
                        .map<List<LegalMessage>, UiState<List<LegalMessage>>> { UiState.Success(it) }
                        .catch { error ->
                            val firestoreError = generateSequence(error) { it.cause }
                                .filterIsInstance<FirebaseFirestoreException>()
                                .firstOrNull()
                            if (firestoreError == null && error is CancellationException) throw error
                            val rootError = firestoreError ?: error
                            Log.w(TAG, "Error observing messages", rootError)
                            emit(UiState.Error(localizeErrorSpanish(rootError, "No se pudieron cargar los mensajes.")))
                        }
                }
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Success(emptyList())
            )

    val bacnFavoritesState: StateFlow<UiState<List<BacnFavorite>>> =
        repository.observeBacnFavorites(currentUserId)
            .map<List<BacnFavorite>, UiState<List<BacnFavorite>>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing BACN favorites", rootError)
                emit(UiState.Error(localizeErrorSpanish(rootError, "No se pudieron cargar las leyes favoritas.")))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )

    val userAccountsState: StateFlow<UiState<List<UserAccountProfile>>> =
        (if (isAdmin) {
            repository.observeAllUserAccounts()
                .map<List<UserAccountProfile>, UiState<List<UserAccountProfile>>> { UiState.Success(it) }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val rootError = firestoreError ?: error
                    Log.w(TAG, "Error observing user accounts", rootError)
                    emit(UiState.Error(localizeErrorSpanish(rootError, "No se pudieron cargar los usuarios.")))
                }
        } else {
            flowOf(UiState.Success(emptyList()))
        }).stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = if (isAdmin) UiState.Loading else UiState.Success(emptyList())
        )

    val appGlobalConfigState: StateFlow<AppGlobalConfig> =
        repository.observeAppGlobalConfig()
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                Log.w(TAG, "Error observing appGlobalConfig", error)
                emit(AppGlobalConfig())
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = AppGlobalConfig()
            )

    init {
        _lawSearchResults.value = repository.getAllLaws()
        viewModelScope.launch {
            repository.seedInitialWorkspaceIfNeeded(currentUserId)
            repository.syncUserAccountOnSignIn(
                userId = currentUserId,
                email = currentUserEmail,
                displayName = currentUserName,
                isVerifiedAdmin = isAdmin
            )
        }
    }

    fun selectTab(tab: AppTab) {
        _selectedTab.value = tab
    }

    fun selectLawsSubTab(subTab: Int) {
        _lawsSubTab.value = subTab
    }

    fun selectDespachoSubTab(subTab: Int) {
        _despachoSubTab.value = subTab
    }

    fun openLawsTab(subTab: Int = 0) {
        _lawsSubTab.value = subTab
        _selectedTab.value = AppTab.LEYES
    }

    fun openDespachoTab(subTab: Int = 0) {
        _despachoSubTab.value = subTab
        _selectedTab.value = AppTab.DESPACHO
    }

    fun toggleUserProfile() {
        val next = if (_userProfile.value == UserProfile.ABOGADO) UserProfile.CIUDADANO else UserProfile.ABOGADO
        _userProfile.value = next
        _snackbarEvents.tryEmit("Cambiado a ${next.label}")
        addAuditLog("Perfil cambiado a ${next.label}")
    }

    fun selectTopicTag(tag: String) {
        _selectedTopicTag.value = tag
    }

    fun startNewConversation() {
        _activeConversationId.value = null
        _chatError.value = null
        _lastFailedPrompt.value = null
        _streamingReply.value = null
        _selectedTab.value = AppTab.CHAT
    }

    fun selectConversation(conversationId: String) {
        _activeConversationId.value = conversationId
        _chatError.value = null
        _lastFailedPrompt.value = null
        _streamingReply.value = null
        val convTopic = (conversationsState.value as? UiState.Success)
            ?.data
            ?.firstOrNull { it.id == conversationId }
            ?.topicTag
        if (!convTopic.isNullOrBlank()) {
            _selectedTopicTag.value = convTopic
        }
        _selectedTab.value = AppTab.CHAT
    }

    fun clearChatError() {
        _chatError.value = null
        _lastFailedPrompt.value = null
    }

    fun showFeedback(message: String) {
        _snackbarEvents.tryEmit(message)
    }

    fun openPortal(portal: PortalResource) {
        _quickAiState.value = QuickAiState.Idle
        _isPortalMinimized.value = false
        _activePortal.value = portal
    }

    fun openPortalByUrl(url: String, title: String) {
        val known = (ParaguayanLegalCatalog.bacnPortals + ParaguayanLegalCatalog.csjPortals)
            .firstOrNull { it.url == url }
        openPortal(
            known ?: PortalResource(
                id = "custom_portal",
                title = title,
                subtitle = "Portal oficial consultado en línea",
                url = url,
                category = PortalCategory.LEGISLACION,
                badge = "Portal Oficial"
            )
        )
    }

    fun minimizePortal() {
        _isPortalMinimized.value = true
    }

    fun restorePortal() {
        if (_activePortal.value != null) {
            _isPortalMinimized.value = false
        }
    }

    fun closePortal() {
        _activePortal.value = null
        _isPortalMinimized.value = false
        webViewLiveExtractor = null
        _quickAiState.value = QuickAiState.Idle
    }

    fun updateWebViewSnapshot(url: String, title: String, extractedText: String) {
        if (url.isBlank()) return
        _activeWebViewSnapshot.value = WebViewSnapshot(
            url = url,
            title = title.ifBlank { "Portal Oficial" },
            extractedText = extractedText.take(12000),
            updatedAtMillis = System.currentTimeMillis()
        )
    }

    fun registerWebViewExtractor(
        extractor: (((url: String, title: String, text: String) -> Unit) -> Unit)?
    ) {
        webViewLiveExtractor = extractor
    }

    fun askAboutLawArticle(prompt: String, topicTag: String = "Civil y Procesal") {
        _activeConversationId.value = null
        _chatError.value = null
        _lastFailedPrompt.value = null
        _streamingReply.value = null
        _selectedTab.value = AppTab.CHAT
        sendMessage(rawPrompt = prompt, topicTag = topicTag)
    }

    fun sendMessage(
        rawPrompt: String,
        topicTag: String = _selectedTopicTag.value,
        portalContextUrl: String? = null,
        pageExcerpt: String? = null
    ) {
        val prompt = rawPrompt.trim()
        if (prompt.isBlank() || _isSendingMessage.value) return

        _selectedTopicTag.value = topicTag

        viewModelScope.launch {
            _isSendingMessage.value = true
            _chatError.value = null
            _lastFailedPrompt.value = null
            _streamingReply.value = ""

            try {
                val existingConvId = _activeConversationId.value
                val currentHistory = if (existingConvId.isNullOrBlank()) {
                    emptyList()
                } else {
                    val liveMessages = (messagesState.value as? UiState.Success)?.data
                    liveMessages ?: repository.fetchMessagesOnce(currentUserId, existingConvId)
                }

                val convId = if (existingConvId.isNullOrBlank()) {
                    val created = repository.createConversation(
                        userId = currentUserId,
                        title = prompt.take(80),
                        topicTag = topicTag,
                        initialPreview = prompt.take(160)
                    )
                    val newId = created.getOrElse { err ->
                        _chatError.value = localizeErrorSpanish(err, "Error al crear la conversación.")
                        _lastFailedPrompt.value = prompt
                        return@launch
                    }
                    _activeConversationId.value = newId
                    newId
                } else {
                    existingConvId
                }

                val alreadyRecordedPrompt = currentHistory.lastOrNull()?.let {
                    it.role == "user" && it.content == prompt
                } == true

                if (!alreadyRecordedPrompt) {
                    repository.addMessage(
                        userId = currentUserId,
                        conversationId = convId,
                        role = "user",
                        content = prompt,
                        portalContextUrl = portalContextUrl
                    ).onFailure { err ->
                        _chatError.value = localizeErrorSpanish(err, "No se pudo guardar tu mensaje.")
                        _lastFailedPrompt.value = prompt
                        return@launch
                    }
                }

                val accumulated = StringBuilder()
                withTimeout(AI_TIMEOUT_MILLIS) {
                    aiService.streamChatReply(
                        historyMessages = currentHistory,
                        userPrompt = prompt,
                        topicTag = topicTag,
                        userProfile = _userProfile.value,
                        portalContextUrl = portalContextUrl,
                        pageExcerpt = pageExcerpt
                    ).collect { chunk ->
                        if (chunk.isNotEmpty()) {
                            accumulated.append(chunk)
                            _streamingReply.value = accumulated.toString()
                        }
                    }
                }

                val finalReply = accumulated.toString().trim()
                if (finalReply.isBlank()) {
                    _chatError.value = "El asistente no devolvió contenido. Inténtalo nuevamente."
                    _lastFailedPrompt.value = prompt
                } else {
                    repository.addMessage(
                        userId = currentUserId,
                        conversationId = convId,
                        role = "model",
                        content = finalReply
                    ).onFailure { err ->
                        _chatError.value = localizeErrorSpanish(err, "Error al guardar la respuesta.")
                    }
                    repository.updateConversationPreview(
                        userId = currentUserId,
                        conversationId = convId,
                        lastMessagePreview = finalReply.take(280)
                    )
                    addAuditLog("Consulta procesada por IA Jurídica: '${prompt.take(30)}...'")
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Gemini chat generation timed out", e)
                _chatError.value = "La consulta excedió el tiempo de espera (60 s). Intenta nuevamente."
                _lastFailedPrompt.value = prompt
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Gemini chat generation failed", e)
                _chatError.value = localizeErrorSpanish(e, "No se pudo completar la consulta con el asistente jurídico.")
                _lastFailedPrompt.value = prompt
            } finally {
                _streamingReply.value = null
                _isSendingMessage.value = false
            }
        }
    }

    fun retryLastMessage() {
        val pending = _lastFailedPrompt.value ?: return
        sendMessage(pending, topicTag = _selectedTopicTag.value)
    }

    fun deleteConversation(conversationId: String) {
        viewModelScope.launch {
            repository.deleteConversation(currentUserId, conversationId)
                .onSuccess {
                    if (_activeConversationId.value == conversationId) {
                        _activeConversationId.value = null
                    }
                    _snackbarEvents.tryEmit("Conversación eliminada.")
                }
                .onFailure { err ->
                    _snackbarEvents.tryEmit(localizeErrorSpanish(err, "No se pudo eliminar la conversación."))
                }
        }
    }

    fun saveMessageAsNote(content: String, sourceReference: String? = null) {
        if (content.isBlank() || _isStructuringNote.value) return
        viewModelScope.launch {
            _isStructuringNote.value = true
            try {
                val structured = withTimeout(NOTE_AI_TIMEOUT_MILLIS) {
                    aiService.structureLegalNote(content)
                }
                repository.saveLegalNote(
                    userId = currentUserId,
                    title = structured.title,
                    content = structured.summary,
                    category = structured.category,
                    sourceReference = sourceReference
                ).onSuccess {
                    _snackbarEvents.tryEmit("Nota jurídica guardada: ${structured.title}")
                }.onFailure { err ->
                    _snackbarEvents.tryEmit(localizeErrorSpanish(err, "Error al guardar la nota en la nube."))
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Structured note extraction timed out", e)
                _snackbarEvents.tryEmit("Tiempo de espera agotado al estructurar la nota con IA.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Failed to structure legal note with AI", e)
                _snackbarEvents.tryEmit(localizeErrorSpanish(e, "Error al analizar y guardar la nota con IA."))
            } finally {
                _isStructuringNote.value = false
            }
        }
    }

    fun saveManualNote(
        noteId: String?,
        title: String,
        content: String,
        category: String,
        sourceReference: String? = null
    ) {
        if (title.isBlank() || content.isBlank()) {
            _snackbarEvents.tryEmit("Completa el título y el contenido de la nota.")
            return
        }
        viewModelScope.launch {
            val result = if (noteId.isNullOrBlank()) {
                repository.saveLegalNote(currentUserId, title, content, category, sourceReference)
                    .map { }
            } else {
                repository.updateLegalNote(currentUserId, noteId, title, content, category)
            }
            result
                .onSuccess { _snackbarEvents.tryEmit("Nota jurídica sincronizada.") }
                .onFailure { err ->
                    _snackbarEvents.tryEmit(localizeErrorSpanish(err, "No se pudo guardar la nota."))
                }
        }
    }

    fun deleteNote(noteId: String) {
        viewModelScope.launch {
            repository.deleteLegalNote(currentUserId, noteId)
                .onSuccess { _snackbarEvents.tryEmit("Nota eliminada.") }
                .onFailure { err ->
                    _snackbarEvents.tryEmit(localizeErrorSpanish(err, "No se pudo eliminar la nota."))
                }
        }
    }

    // --- Law Search ---
    fun onLawSearchQueryChanged(query: String) {
        _lawSearchQuery.value = query
        _lawSearchResults.value = repository.searchLaws(query, _selectedLawField.value)
    }

    fun onLawFieldSelected(field: LegalField?) {
        _selectedLawField.value = field
        _lawSearchResults.value = repository.searchLaws(_lawSearchQuery.value, field)
    }

    fun selectLawArticle(article: LawArticle?) {
        _selectedLawArticle.value = article
    }

    // --- Cases Management ---
    fun onCaseSearchQueryChanged(query: String) {
        _caseSearchQuery.value = query
    }

    fun onCaseStatusFilterSelected(status: CaseStatus?) {
        _caseStatusFilter.value = status
    }

    fun selectCaseDetail(caseRecord: CaseRecord?) {
        _selectedCaseDetail.value = caseRecord
    }

    fun openNewCaseDialog() {
        _showNewCaseDialog.value = true
    }

    fun closeNewCaseDialog() {
        _showNewCaseDialog.value = false
    }

    fun createNewCase(
        caseNumber: String,
        title: String,
        court: String,
        secretary: String,
        judge: String,
        client: String,
        counterparty: String,
        field: LegalField,
        status: CaseStatus,
        notes: String
    ) {
        if (title.isBlank() || client.isBlank()) return
        viewModelScope.launch {
            val currentCount = (casesState.value as? UiState.Success)?.data?.size ?: 0
            val resolvedNumber = caseNumber.trim().ifBlank { "N° ${currentCount + 1}/2026" }
            val hash = SecurityManager.generateSha256Checksum(
                "$resolvedNumber-$title-$client-${System.currentTimeMillis()}"
            )
            repository.createCase(
                userId = currentUserId,
                caseNumber = resolvedNumber,
                title = title,
                court = court.ifBlank { "Juzgado de Primera Instancia en lo Civil - Capital" },
                secretary = secretary.ifBlank { "Secretaría N° 1" },
                judge = judge.ifBlank { "Dr. Juez Letrado" },
                clientName = client,
                counterpartyName = counterparty.ifBlank { "A Determinar" },
                legalField = field,
                status = status,
                encryptionHash = hash,
                notes = notes
            ).onSuccess {
                _showNewCaseDialog.value = false
                _snackbarEvents.tryEmit("Expediente creado con sello SHA-256")
                addAuditLog("Nuevo expediente judicial registrado: $resolvedNumber")
            }.onFailure { err ->
                _snackbarEvents.tryEmit(localizeErrorSpanish(err, "No se pudo guardar el expediente."))
            }
        }
    }

    fun deleteCase(caseRecord: CaseRecord) {
        viewModelScope.launch {
            repository.deleteCase(currentUserId, caseRecord.id)
                .onSuccess {
                    if (_selectedCaseDetail.value?.id == caseRecord.id) {
                        _selectedCaseDetail.value = null
                    }
                    _snackbarEvents.tryEmit("Expediente eliminado")
                    addAuditLog("Expediente eliminado: ${caseRecord.caseNumber}")
                }
                .onFailure { err ->
                    _snackbarEvents.tryEmit(localizeErrorSpanish(err, "No se pudo eliminar el expediente."))
                }
        }
    }

    // --- Deadlines Management ---
    fun openNewDeadlineDialog() {
        _showNewDeadlineDialog.value = true
    }

    fun closeNewDeadlineDialog() {
        _showNewDeadlineDialog.value = false
    }

    fun createNewDeadline(
        caseTitle: String,
        title: String,
        description: String,
        businessDays: Int,
        isFatal: Boolean
    ) {
        if (title.isBlank()) return
        viewModelScope.launch {
            val dueDateMillis = System.currentTimeMillis() + (businessDays.coerceAtLeast(1) * 24 * 3600 * 1000L)
            repository.createDeadline(
                userId = currentUserId,
                caseId = "custom-case",
                caseTitle = caseTitle.ifBlank { "Expediente General" },
                title = title,
                description = description,
                dueDateMillis = dueDateMillis,
                businessDaysRemaining = businessDays,
                fatal = isFatal
            ).onSuccess {
                _showNewDeadlineDialog.value = false
                _snackbarEvents.tryEmit("Plazo judicial agendado ($businessDays días hábiles)")
                addAuditLog("Alerta de plazo programada: $title")
            }.onFailure { err ->
                _snackbarEvents.tryEmit(localizeErrorSpanish(err, "No se pudo agendar el plazo."))
            }
        }
    }

    fun toggleDeadline(deadline: DeadlineRecord) {
        viewModelScope.launch {
            repository.toggleDeadlineCompleted(currentUserId, deadline)
                .onSuccess {
                    val stateText = if (deadline.completed) "marcado pendiente" else "cumplido"
                    _snackbarEvents.tryEmit("Plazo $stateText")
                }
                .onFailure { err ->
                    _snackbarEvents.tryEmit(localizeErrorSpanish(err, "No se pudo actualizar el plazo."))
                }
        }
    }

    fun deleteDeadline(deadline: DeadlineRecord) {
        viewModelScope.launch {
            repository.deleteDeadline(currentUserId, deadline.id)
                .onSuccess {
                    _snackbarEvents.tryEmit("Plazo eliminado")
                }
                .onFailure { err ->
                    _snackbarEvents.tryEmit(localizeErrorSpanish(err, "No se pudo eliminar el plazo."))
                }
        }
    }

    // --- Security Vault & MFA ---
    fun openSecurityDialog() {
        _showSecurityDialog.value = true
    }

    fun closeSecurityDialog() {
        _showSecurityDialog.value = false
    }

    fun verifyPinAndUnlockVault(pin: String): Boolean {
        val success = SecurityManager.verifyPin(pin)
        if (success) {
            _isVaultUnlocked.value = true
            _snackbarEvents.tryEmit("Bóveda judicial desbloqueada")
            addAuditLog("Acceso concedido a bóveda documental mediante PIN")
        } else {
            _snackbarEvents.tryEmit("PIN incorrecto (PIN demo: 1234)")
            addAuditLog("Intento fallido de acceso con PIN")
        }
        return success
    }

    fun lockVault() {
        _isVaultUnlocked.value = false
        _snackbarEvents.tryEmit("Bóveda judicial bloqueada")
        addAuditLog("Bóveda documental bloqueada por el usuario")
    }

    private fun addAuditLog(entry: String) {
        _securityAuditLog.value = listOf(entry) + _securityAuditLog.value.take(15)
    }

    // --- Export Reports ---
    fun exportExcel(context: Context) {
        val cases = (casesState.value as? UiState.Success)?.data ?: emptyList()
        val deadlines = (deadlinesState.value as? UiState.Success)?.data ?: emptyList()
        val csvData = DocumentExporter.generateExcelCsv(cases, deadlines)
        DocumentExporter.shareExport(
            context = context,
            content = csvData,
            title = "Reporte_LexiaPy_Expedientes.csv",
            filename = "Reporte_LexiaPy_Expedientes.csv",
            mimeType = "text/csv"
        )
        addAuditLog("Exportación de datos generada en formato CSV/Excel")
    }

    fun exportPrintablePdf(context: Context) {
        val cases = (casesState.value as? UiState.Success)?.data ?: emptyList()
        val deadlines = (deadlinesState.value as? UiState.Success)?.data ?: emptyList()
        val reportText = DocumentExporter.generatePrintableReportText(cases, deadlines)
        DocumentExporter.shareExport(
            context = context,
            content = reportText,
            title = "Informe_Judicial_LexiaPy.txt",
            filename = "Informe_Judicial_LexiaPy.txt",
            mimeType = "text/plain"
        )
        addAuditLog("Informe oficial de gestión exportado para PDF/Impresión")
    }

    // --- Quick Portal AI & Admin ---
    fun askQuickPortalAi(
        rawQuestion: String,
        portalTitle: String,
        portalUrl: String,
        pageContent: String? = null
    ) {
        val question = rawQuestion.trim()
        if (question.isBlank()) return

        viewModelScope.launch {
            _quickAiState.value = QuickAiState.Loading
            val accumulated = StringBuilder()
            try {
                withTimeout(AI_TIMEOUT_MILLIS) {
                    aiService.streamQuickPortalQuery(
                        question = question,
                        portalTitle = portalTitle,
                        portalUrl = portalUrl,
                        pageContent = pageContent
                    ).collect { chunk ->
                        if (chunk.isNotEmpty()) {
                            accumulated.append(chunk)
                            _quickAiState.value = QuickAiState.Streaming(question, accumulated.toString())
                        }
                    }
                }
                val finalAnswer = accumulated.toString().trim()
                if (finalAnswer.isBlank()) {
                    _quickAiState.value = QuickAiState.Error("La Consulta Rápida con IA no devolvió respuesta.")
                } else {
                    _quickAiState.value = QuickAiState.Success(
                        question = question,
                        answer = finalAnswer,
                        portalUrl = portalUrl
                    )
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Quick portal AI timed out", e)
                _quickAiState.value = QuickAiState.Error("Consulta rápida expirada (60 s). Intenta nuevamente.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Quick portal AI failed", e)
                _quickAiState.value = QuickAiState.Error(
                    localizeErrorSpanish(e, "Error al consultar con IA sobre la página actual.")
                )
            }
        }
    }

    fun promoteQuickAiToChat(
        question: String,
        portal: PortalResource,
        currentUrl: String,
        pageContent: String? = null
    ) {
        closePortal()
        _activeConversationId.value = null
        _selectedTab.value = AppTab.CHAT
        sendMessage(
            rawPrompt = question,
            topicTag = if (portal.category == PortalCategory.LEGISLACION) "BACN" else "Gestión CSJ",
            portalContextUrl = currentUrl.ifBlank { portal.url },
            pageExcerpt = pageContent
        )
    }

    fun resetQuickAi() {
        _quickAiState.value = QuickAiState.Idle
    }

    fun saveOfficialNotice(
        noticeId: String?,
        title: String,
        body: String,
        sourceLabel: String,
        targetUrl: String?,
        published: Boolean
    ) {
        if (!isAdmin) {
            _snackbarEvents.tryEmit("Acción reservada al administrador.")
            return
        }
        if (title.isBlank() || body.isBlank()) {
            _snackbarEvents.tryEmit("Completa el título y el contenido del aviso.")
            return
        }
        viewModelScope.launch {
            val result = if (noticeId.isNullOrBlank()) {
                repository.createOfficialNotice(title, body, sourceLabel, targetUrl, published)
                    .map { }
            } else {
                repository.updateOfficialNotice(noticeId, title, body, sourceLabel, targetUrl, published)
            }
            result
                .onSuccess { _snackbarEvents.tryEmit("Aviso oficial guardado correctamente.") }
                .onFailure { err ->
                    _snackbarEvents.tryEmit(localizeErrorSpanish(err, "No se pudo guardar el aviso oficial."))
                }
        }
    }

    fun deleteOfficialNotice(noticeId: String) {
        if (!isAdmin) return
        viewModelScope.launch {
            repository.deleteOfficialNotice(noticeId)
                .onSuccess { _snackbarEvents.tryEmit("Aviso oficial eliminado.") }
                .onFailure { err ->
                    _snackbarEvents.tryEmit(localizeErrorSpanish(err, "No se pudo eliminar el aviso oficial."))
                }
        }
    }

    // --- BACN Favorites ---

    fun toggleBacnFavorite(
        title: String,
        url: String,
        lawCodeOrArticle: String,
        category: String = "BACN"
    ) {
        val currentFavs = (bacnFavoritesState.value as? UiState.Success)?.data.orEmpty()
        val existing = currentFavs.firstOrNull { it.url.equals(url.trim(), ignoreCase = true) }
        viewModelScope.launch {
            if (existing != null) {
                repository.removeBacnFavorite(currentUserId, existing.id)
                    .onSuccess { _snackbarEvents.tryEmit("Ley quitada de tus favoritos.") }
                    .onFailure { err ->
                        _snackbarEvents.tryEmit(localizeErrorSpanish(err, "No se pudo quitar de favoritos."))
                    }
            } else {
                repository.addBacnFavorite(currentUserId, title, url, lawCodeOrArticle, category)
                    .onSuccess {
                        _snackbarEvents.tryEmit("Ley guardada en Favoritos BACN.")
                        addAuditLog("Ley BACN guardada como favorita: ${title.take(40)}")
                    }
                    .onFailure { err ->
                        _snackbarEvents.tryEmit(localizeErrorSpanish(err, "No se pudo guardar en favoritos."))
                    }
            }
        }
    }

    fun removeBacnFavorite(favoriteId: String) {
        viewModelScope.launch {
            repository.removeBacnFavorite(currentUserId, favoriteId)
                .onSuccess { _snackbarEvents.tryEmit("Enlace favorito eliminado.") }
                .onFailure { err ->
                    _snackbarEvents.tryEmit(localizeErrorSpanish(err, "No se pudo eliminar el favorito."))
                }
        }
    }

    // --- In-Chat WebView Legal Text Extraction & Auto Summary ---

    fun summarizeActiveWebViewInChat() {
        val extractor = webViewLiveExtractor
        if (extractor != null) {
            extractor { liveUrl, liveTitle, liveText ->
                updateWebViewSnapshot(liveUrl, liveTitle, liveText)
                _isPortalMinimized.value = true
                _selectedTab.value = AppTab.CHAT
                runWebViewSummaryInChat(
                    pageUrl = liveUrl,
                    pageTitle = liveTitle,
                    extractedText = liveText
                )
            }
            return
        }

        val snap = _activeWebViewSnapshot.value
        if (snap != null && snap.url.isNotBlank()) {
            _isPortalMinimized.value = true
            _selectedTab.value = AppTab.CHAT
            runWebViewSummaryInChat(
                pageUrl = snap.url,
                pageTitle = snap.title,
                extractedText = snap.extractedText
            )
        } else {
            _snackbarEvents.tryEmit("Abriendo Legislación BACN. Navega a una ley y vuelve al chat o toca Resumir.")
            openPortal(ParaguayanLegalCatalog.bacnPortals.first())
        }
    }

    private fun runWebViewSummaryInChat(
        pageUrl: String,
        pageTitle: String,
        extractedText: String
    ) {
        if (_isSendingMessage.value) return
        val userMessageText = "Extraer y resumir el texto legal relevante de la página abierta en WebView: $pageTitle"
        _selectedTopicTag.value = if (pageUrl.contains("csj") || pageUrl.contains("pj.gov")) "Gestión CSJ" else "BACN"

        viewModelScope.launch {
            _isSendingMessage.value = true
            _chatError.value = null
            _lastFailedPrompt.value = null
            _streamingReply.value = ""

            try {
                val existingConvId = _activeConversationId.value
                val convId = if (existingConvId.isNullOrBlank()) {
                    val created = repository.createConversation(
                        userId = currentUserId,
                        title = "Resumen WebView: ${pageTitle.take(60)}",
                        topicTag = _selectedTopicTag.value,
                        initialPreview = userMessageText.take(160)
                    )
                    val newId = created.getOrElse { err ->
                        _chatError.value = localizeErrorSpanish(err, "Error al iniciar la conversación de resumen.")
                        return@launch
                    }
                    _activeConversationId.value = newId
                    newId
                } else {
                    existingConvId
                }

                repository.addMessage(
                    userId = currentUserId,
                    conversationId = convId,
                    role = "user",
                    content = userMessageText,
                    portalContextUrl = pageUrl
                )

                val accumulated = StringBuilder()
                withTimeout(AI_TIMEOUT_MILLIS) {
                    aiService.streamWebPageLegalSummary(
                        pageTitle = pageTitle,
                        pageUrl = pageUrl,
                        extractedLegalText = extractedText,
                        userProfile = _userProfile.value
                    ).collect { chunk ->
                        if (chunk.isNotEmpty()) {
                            accumulated.append(chunk)
                            _streamingReply.value = accumulated.toString()
                        }
                    }
                }

                val finalReply = accumulated.toString().trim()
                if (finalReply.isBlank()) {
                    _chatError.value = "No se pudo resumir el texto de la página web."
                } else {
                    repository.addMessage(
                        userId = currentUserId,
                        conversationId = convId,
                        role = "model",
                        content = finalReply,
                        portalContextUrl = pageUrl
                    )
                    repository.updateConversationPreview(
                        userId = currentUserId,
                        conversationId = convId,
                        lastMessagePreview = finalReply.take(280)
                    )
                    addAuditLog("Resumen legal extraído desde WebView: ${pageTitle.take(35)}")
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "WebView summary timed out", e)
                _chatError.value = "La extracción y resumen superó el tiempo límite (60 s)."
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "WebView summary failed", e)
                _chatError.value = localizeErrorSpanish(e, "Error al resumir la página del WebView.")
            } finally {
                _streamingReply.value = null
                _isSendingMessage.value = false
            }
        }
    }

    // --- Admin User Management & App Global Config ---

    fun updateUserAccountRole(
        account: UserAccountProfile,
        newRole: AppRole,
        active: Boolean
    ) {
        if (!isAdmin) return
        viewModelScope.launch {
            repository.updateUserAccount(
                targetUserId = account.userId,
                displayName = account.displayName,
                role = newRole,
                active = active
            ).onSuccess {
                _snackbarEvents.tryEmit("Usuario actualizado (${newRole.label})")
                addAuditLog("Rol de ${account.email} cambiado a ${newRole.name}")
            }.onFailure { err ->
                _snackbarEvents.tryEmit(localizeErrorSpanish(err, "No se pudo actualizar el usuario."))
            }
        }
    }

    fun saveAppGlobalConfig(
        welcomeHeadline: String,
        bacnBaseUrl: String,
        supportEmail: String,
        maintenanceNotice: String
    ) {
        if (!isAdmin) return
        viewModelScope.launch {
            repository.saveAppGlobalConfig(
                welcomeHeadline = welcomeHeadline,
                bacnBaseUrl = bacnBaseUrl,
                supportEmail = supportEmail,
                maintenanceNotice = maintenanceNotice
            ).onSuccess {
                _snackbarEvents.tryEmit("Configuración global guardada en la nube.")
                addAuditLog("Configuración institucional actualizada")
            }.onFailure { err ->
                _snackbarEvents.tryEmit(localizeErrorSpanish(err, "No se pudo guardar la configuración global."))
            }
        }
    }

    private fun localizeErrorSpanish(error: Throwable?, fallback: String): String {
        val raw = error?.message.orEmpty()
        return when {
            raw.contains("PERMISSION_DENIED", ignoreCase = true) ->
                "Permiso denegado. Verifica tu sesión de Google autorizada."
            raw.contains("UNAVAILABLE", ignoreCase = true) || raw.contains("network", ignoreCase = true) ->
                "Sin conexión con el servidor. Verifica tu acceso a internet."
            raw.contains("UNAUTHENTICATED", ignoreCase = true) || raw.contains("403", ignoreCase = true) ->
                "No se pudo verificar la autenticación de la aplicación."
            else -> fallback
        }
    }
}
