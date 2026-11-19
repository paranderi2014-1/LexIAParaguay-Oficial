package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ai.GeminiLegalService
import com.example.data.model.LegalConversation
import com.example.data.model.LegalMessage
import com.example.data.model.LegalNote
import com.example.data.model.OfficialNotice
import com.example.data.model.ParaguayanLegalCatalog
import com.example.data.model.PortalResource
import com.example.data.model.UiState
import com.example.data.repository.LegalDataRepository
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
    CHAT("Chat Legal"),
    NORMATIVA("Normativa"),
    GESTION("Gestión"),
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
    val isAdmin: Boolean = false
) : ViewModel() {

    private companion object {
        const val TAG = "LexiaVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
        const val AI_TIMEOUT_MILLIS = 60_000L
        const val NOTE_AI_TIMEOUT_MILLIS = 30_000L
    }

    private val _selectedTab = MutableStateFlow(AppTab.INICIO)
    val selectedTab: StateFlow<AppTab> = _selectedTab.asStateFlow()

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

    private val _snackbarEvents = MutableSharedFlow<String>(extraBufferCapacity = 4)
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

    fun selectTab(tab: AppTab) {
        _selectedTab.value = tab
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
                category = com.example.data.model.PortalCategory.LEGISLACION,
                badge = "Portal Oficial"
            )
        )
    }

    fun closePortal() {
        _activePortal.value = null
        _quickAiState.value = QuickAiState.Idle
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
                    (messagesState.value as? UiState.Success)?.data ?: emptyList()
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
            topicTag = if (portal.category == com.example.data.model.PortalCategory.LEGISLACION) "BACN" else "Gestión CSJ",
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
