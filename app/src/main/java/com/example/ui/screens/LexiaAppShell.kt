package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.R
import com.example.data.ai.GeminiLegalService
import com.example.data.firebase.signOut
import com.example.data.model.AdminConfig
import com.example.data.model.UiState
import com.example.data.repository.LegalDataRepository
import com.example.ui.components.LexiaBottomNavigationBar
import com.example.ui.components.LexiaNavigationRail
import com.example.ui.components.LexiaTopBar
import com.example.ui.components.SecurityDialog
import com.example.ui.theme.LexIAParaguayTheme
import com.example.ui.viewmodel.AppTab
import com.example.ui.viewmodel.LexiaViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

@Composable
fun AppNavigation(auth: FirebaseAuth = Firebase.auth) {
    var currentUser by remember { mutableStateOf(auth.currentUser) }
    var isDarkTheme by rememberSaveable { mutableStateOf(false) }
    var showWelcomeSplash by rememberSaveable { mutableStateOf(true) }
    var isGuestMode by rememberSaveable { mutableStateOf(false) }

    DisposableEffect(auth) {
        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            currentUser = firebaseAuth.currentUser
            if (firebaseAuth.currentUser != null) {
                isGuestMode = false
            }
        }
        auth.addAuthStateListener(listener)
        onDispose { auth.removeAuthStateListener(listener) }
    }

    LexIAParaguayTheme(darkTheme = isDarkTheme) {
        Surface(modifier = Modifier.fillMaxSize()) {
            val user = currentUser
            when {
                showWelcomeSplash -> {
                    WelcomeSplashScreen(
                        onFinished = { showWelcomeSplash = false }
                    )
                }

                user != null -> {
                    val uid = user.uid
                    val isAdmin = user.isEmailVerified &&
                        user.email.equals(AdminConfig.ADMIN_EMAIL, ignoreCase = true)
                    key(uid, isAdmin) {
                        LexiaAuthenticatedShell(
                            currentUserId = uid,
                            userDisplayName = user.displayName.orEmpty(),
                            userEmail = user.email.orEmpty(),
                            isAdmin = isAdmin,
                            isDarkTheme = isDarkTheme,
                            onToggleDarkTheme = { isDarkTheme = !isDarkTheme },
                            onSignedOut = {
                                currentUser = auth.currentUser
                            }
                        )
                    }
                }

                isGuestMode -> {
                    GuestCitizenShell(
                        isDarkTheme = isDarkTheme,
                        onToggleDarkTheme = { isDarkTheme = !isDarkTheme },
                        onExitGuestToLogin = { isGuestMode = false }
                    )
                }

                else -> {
                    AuthScreen(
                        onAuthSuccess = {
                            isGuestMode = false
                            currentUser = auth.currentUser
                        },
                        onEnterGuestMode = {
                            isGuestMode = true
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun LexiaAuthenticatedShell(
    currentUserId: String,
    userDisplayName: String,
    userEmail: String,
    isAdmin: Boolean,
    isDarkTheme: Boolean,
    onToggleDarkTheme: () -> Unit,
    onSignedOut: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val snackbarHostState = remember { SnackbarHostState() }

    val viewModel: LexiaViewModel = viewModel(
        key = "${currentUserId}_$isAdmin",
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "Falta APPLICATION_KEY en CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                LexiaViewModel(
                    repository = LegalDataRepository(db),
                    aiService = GeminiLegalService(),
                    currentUserId = currentUserId,
                    isAdmin = isAdmin,
                    currentUserEmail = userEmail,
                    currentUserName = userDisplayName
                )
            }
        }
    )

    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val lawsSubTab by viewModel.lawsSubTab.collectAsStateWithLifecycle()
    val despachoSubTab by viewModel.despachoSubTab.collectAsStateWithLifecycle()
    val userProfile by viewModel.userProfile.collectAsStateWithLifecycle()
    val activePortal by viewModel.activePortal.collectAsStateWithLifecycle()
    val isPortalMinimized by viewModel.isPortalMinimized.collectAsStateWithLifecycle()
    val activeWebViewSnapshot by viewModel.activeWebViewSnapshot.collectAsStateWithLifecycle()
    val conversationsState by viewModel.conversationsState.collectAsStateWithLifecycle()
    val notesState by viewModel.notesState.collectAsStateWithLifecycle()
    val officialNoticesState by viewModel.officialNoticesState.collectAsStateWithLifecycle()
    val bacnFavoritesState by viewModel.bacnFavoritesState.collectAsStateWithLifecycle()
    val userAccountsState by viewModel.userAccountsState.collectAsStateWithLifecycle()
    val appGlobalConfig by viewModel.appGlobalConfigState.collectAsStateWithLifecycle()
    val activeConversationId by viewModel.activeConversationId.collectAsStateWithLifecycle()
    val messagesState by viewModel.messagesState.collectAsStateWithLifecycle()
    val streamingReply by viewModel.streamingReply.collectAsStateWithLifecycle()
    val isSendingMessage by viewModel.isSendingMessage.collectAsStateWithLifecycle()
    val chatError by viewModel.chatError.collectAsStateWithLifecycle()
    val selectedTopicTag by viewModel.selectedTopicTag.collectAsStateWithLifecycle()
    val lastFailedPrompt by viewModel.lastFailedPrompt.collectAsStateWithLifecycle()
    val isStructuringNote by viewModel.isStructuringNote.collectAsStateWithLifecycle()
    val quickAiState by viewModel.quickAiState.collectAsStateWithLifecycle()

    val favoriteUrls = remember(bacnFavoritesState) {
        (bacnFavoritesState as? UiState.Success)?.data?.map { it.url }?.toSet().orEmpty()
    }

    val lawSearchQuery by viewModel.lawSearchQuery.collectAsStateWithLifecycle()
    val selectedLawField by viewModel.selectedLawField.collectAsStateWithLifecycle()
    val lawSearchResults by viewModel.lawSearchResults.collectAsStateWithLifecycle()
    val selectedLawArticle by viewModel.selectedLawArticle.collectAsStateWithLifecycle()

    val casesState by viewModel.casesState.collectAsStateWithLifecycle()
    val caseSearchQuery by viewModel.caseSearchQuery.collectAsStateWithLifecycle()
    val caseStatusFilter by viewModel.caseStatusFilter.collectAsStateWithLifecycle()
    val selectedCaseDetail by viewModel.selectedCaseDetail.collectAsStateWithLifecycle()
    val showNewCaseDialog by viewModel.showNewCaseDialog.collectAsStateWithLifecycle()

    val deadlinesState by viewModel.deadlinesState.collectAsStateWithLifecycle()
    val showNewDeadlineDialog by viewModel.showNewDeadlineDialog.collectAsStateWithLifecycle()

    val showSecurityDialog by viewModel.showSecurityDialog.collectAsStateWithLifecycle()
    val isVaultUnlocked by viewModel.isVaultUnlocked.collectAsStateWithLifecycle()
    val securityAuditLog by viewModel.securityAuditLog.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel) {
        viewModel.snackbarEvents.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    if (selectedTab != AppTab.INICIO && (activePortal == null || isPortalMinimized)) {
        BackHandler {
            viewModel.selectTab(AppTab.INICIO)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useNavigationRail = maxWidth >= 680.dp

            Scaffold(
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                topBar = {
                    LexiaTopBar(
                        selectedTab = selectedTab,
                        userProfile = userProfile,
                        isAdmin = isAdmin,
                        isDarkTheme = isDarkTheme,
                        isVaultUnlocked = isVaultUnlocked,
                        onToggleProfile = { viewModel.toggleUserProfile() },
                        onToggleDarkTheme = onToggleDarkTheme,
                        onOpenSecurity = { viewModel.openSecurityDialog() },
                        onOpenAdmin = {
                            if (isAdmin) viewModel.selectTab(AppTab.ADMIN)
                        }
                    )
                },
                bottomBar = {
                    if (!useNavigationRail) {
                        LexiaBottomNavigationBar(
                            selectedTab = selectedTab,
                            onNavigate = { tab -> viewModel.selectTab(tab) }
                        )
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (useNavigationRail) {
                        LexiaNavigationRail(
                            selectedTab = selectedTab,
                            isAdmin = isAdmin,
                            onNavigate = { tab -> viewModel.selectTab(tab) }
                        )
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .widthIn(max = 840.dp)
                        ) {
                            when (selectedTab) {
                                AppTab.INICIO -> {
                                    val casesList = (casesState as? UiState.Success)?.data ?: emptyList()
                                    val deadlinesList = (deadlinesState as? UiState.Success)?.data ?: emptyList()
                                    val urgentCount = deadlinesList.count {
                                        !it.completed && it.businessDaysRemaining <= 3
                                    }
                                    InicioScreen(
                                        userDisplayName = userDisplayName,
                                        userEmail = userEmail,
                                        userProfile = userProfile,
                                        isAdmin = isAdmin,
                                        casesCount = casesList.size,
                                        urgentDeadlinesCount = urgentCount,
                                        officialNoticesState = officialNoticesState,
                                        bacnFavoritesState = bacnFavoritesState,
                                        conversationsState = conversationsState,
                                        notesState = notesState,
                                        appGlobalConfig = appGlobalConfig,
                                        onStartNewChat = { viewModel.startNewConversation() },
                                        onRunPromptTemplate = { prompt, tag ->
                                            viewModel.startNewConversation()
                                            viewModel.sendMessage(prompt, topicTag = tag)
                                        },
                                        onOpenConversation = { convId ->
                                            viewModel.selectConversation(convId)
                                        },
                                        onNavigateTab = { tab -> viewModel.selectTab(tab) },
                                        onOpenLawsTab = { sub -> viewModel.openLawsTab(sub) },
                                        onOpenDespachoTab = { sub -> viewModel.openDespachoTab(sub) },
                                        onOpenPortal = { portal -> viewModel.openPortal(portal) },
                                        onOpenUrl = { url, title ->
                                            viewModel.openPortalByUrl(url, title)
                                        },
                                        onRemoveFavorite = { favId ->
                                            viewModel.removeBacnFavorite(favId)
                                        },
                                        onSaveNote = { id, title, content, cat ->
                                            viewModel.saveManualNote(id, title, content, cat)
                                        },
                                        onDeleteNote = { noteId -> viewModel.deleteNote(noteId) },
                                        onSignOutClick = {
                                            signOut(credentialManager, scope, onSignedOut)
                                        }
                                    )
                                }

                                AppTab.CHAT -> {
                                    ChatLegalScreen(
                                        userProfile = userProfile,
                                        conversationsState = conversationsState,
                                        activeConversationId = activeConversationId,
                                        messagesState = messagesState,
                                        selectedTopicTag = selectedTopicTag,
                                        streamingReply = streamingReply,
                                        isSendingMessage = isSendingMessage,
                                        chatError = chatError,
                                        canRetryLastMessage = lastFailedPrompt != null,
                                        isStructuringNote = isStructuringNote,
                                        activeWebViewSnapshot = activeWebViewSnapshot,
                                        onSelectTopicTag = { tag -> viewModel.selectTopicTag(tag) },
                                        onSendMessage = { prompt -> viewModel.sendMessage(prompt) },
                                        onRetryLastMessage = { viewModel.retryLastMessage() },
                                        onStartNewConversation = { viewModel.startNewConversation() },
                                        onSelectConversation = { convId ->
                                            viewModel.selectConversation(convId)
                                        },
                                        onDeleteConversation = { convId ->
                                            viewModel.deleteConversation(convId)
                                        },
                                        onSaveMessageAsNote = { content, sourceRef ->
                                            viewModel.saveMessageAsNote(content, sourceRef)
                                        },
                                        onOpenSourceUrl = { url, title ->
                                            viewModel.openPortalByUrl(url, title)
                                        },
                                        onSummarizeWebViewPage = {
                                            viewModel.summarizeActiveWebViewInChat()
                                        },
                                        onRestoreMinimizedPortal = {
                                            viewModel.restorePortal()
                                        },
                                        onShowFeedback = { msg ->
                                            viewModel.showFeedback(msg)
                                        }
                                    )
                                }

                                AppTab.LEYES -> {
                                    LawsAndPortalsScreen(
                                        selectedSubTab = lawsSubTab,
                                        onSelectSubTab = { viewModel.selectLawsSubTab(it) },
                                        laws = lawSearchResults,
                                        searchQuery = lawSearchQuery,
                                        selectedField = selectedLawField,
                                        selectedArticle = selectedLawArticle,
                                        favoriteUrls = favoriteUrls,
                                        onToggleFavorite = { title, url, code, category ->
                                            viewModel.toggleBacnFavorite(title, url, code, category)
                                        },
                                        onOpenUrl = { url, title ->
                                            viewModel.openPortalByUrl(url, title)
                                        },
                                        onSearchQueryChanged = { viewModel.onLawSearchQueryChanged(it) },
                                        onFieldSelected = { viewModel.onLawFieldSelected(it) },
                                        onSelectArticle = { viewModel.selectLawArticle(it) },
                                        onAskAiAboutArticle = { prompt, tag ->
                                            viewModel.askAboutLawArticle(prompt, tag)
                                        },
                                        onOpenPortal = { portal -> viewModel.openPortal(portal) }
                                    )
                                }

                                AppTab.DESPACHO -> {
                                    DespachoScreen(
                                        selectedSubTab = despachoSubTab,
                                        onSelectSubTab = { viewModel.selectDespachoSubTab(it) },
                                        casesState = casesState,
                                        caseSearchQuery = caseSearchQuery,
                                        caseStatusFilter = caseStatusFilter,
                                        selectedCase = selectedCaseDetail,
                                        showNewCaseDialog = showNewCaseDialog,
                                        onCaseSearchChanged = { viewModel.onCaseSearchQueryChanged(it) },
                                        onCaseStatusFilterSelected = { viewModel.onCaseStatusFilterSelected(it) },
                                        onSelectCase = { viewModel.selectCaseDetail(it) },
                                        onOpenNewCaseDialog = { viewModel.openNewCaseDialog() },
                                        onCloseNewCaseDialog = { viewModel.closeNewCaseDialog() },
                                        onCreateCase = { num, title, court, sec, judge, client, cp, field, st, notes ->
                                            viewModel.createNewCase(num, title, court, sec, judge, client, cp, field, st, notes)
                                        },
                                        onDeleteCase = { viewModel.deleteCase(it) },
                                        deadlinesState = deadlinesState,
                                        showNewDeadlineDialog = showNewDeadlineDialog,
                                        onOpenNewDeadlineDialog = { viewModel.openNewDeadlineDialog() },
                                        onCloseNewDeadlineDialog = { viewModel.closeNewDeadlineDialog() },
                                        onCreateDeadline = { caseTitle, title, desc, days, isFatal ->
                                            viewModel.createNewDeadline(caseTitle, title, desc, days, isFatal)
                                        },
                                        onToggleDeadline = { viewModel.toggleDeadline(it) },
                                        onDeleteDeadline = { viewModel.deleteDeadline(it) },
                                        onOpenPortal = { portal -> viewModel.openPortal(portal) },
                                        isVaultUnlocked = isVaultUnlocked,
                                        onOpenSecurity = { viewModel.openSecurityDialog() }
                                    )
                                }

                                AppTab.REPORTES -> {
                                    AnalyticsScreen(
                                        casesState = casesState,
                                        deadlinesState = deadlinesState,
                                        auditLogs = securityAuditLog,
                                        onExportExcel = { ctx -> viewModel.exportExcel(ctx) },
                                        onExportPdf = { ctx -> viewModel.exportPrintablePdf(ctx) }
                                    )
                                }

                                AppTab.ADMIN -> {
                                    if (isAdmin) {
                                        val convCount = (conversationsState as? UiState.Success)?.data?.size ?: 0
                                        val noteCount = (notesState as? UiState.Success)?.data?.size ?: 0
                                        AdminScreen(
                                            noticesState = officialNoticesState,
                                            userAccountsState = userAccountsState,
                                            appGlobalConfig = appGlobalConfig,
                                            casesState = casesState,
                                            deadlinesState = deadlinesState,
                                            conversationsCount = convCount,
                                            notesCount = noteCount,
                                            onSaveNotice = { id, title, body, source, url, published ->
                                                viewModel.saveOfficialNotice(id, title, body, source, url, published)
                                            },
                                            onDeleteNotice = { noticeId ->
                                                viewModel.deleteOfficialNotice(noticeId)
                                            },
                                            onUpdateUserAccountRole = { account, role, active ->
                                                viewModel.updateUserAccountRole(account, role, active)
                                            },
                                            onSaveAppGlobalConfig = { headline, bacnUrl, email, maintenance ->
                                                viewModel.saveAppGlobalConfig(headline, bacnUrl, email, maintenance)
                                            },
                                            onOpenDespachoCases = {
                                                viewModel.openDespachoTab(0)
                                            }
                                        )
                                    } else {
                                        LaunchedEffect(Unit) {
                                            viewModel.selectTab(AppTab.INICIO)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        if (showSecurityDialog) {
            SecurityDialog(
                isVaultUnlocked = isVaultUnlocked,
                onDismiss = { viewModel.closeSecurityDialog() },
                onUnlockWithPin = { pin -> viewModel.verifyPinAndUnlockVault(pin) },
                onLockVault = { viewModel.lockVault() }
            )
        }

        activePortal?.let { portal ->
            PortalWebViewBrowser(
                portal = portal,
                isMinimized = isPortalMinimized,
                favoriteUrls = favoriteUrls,
                quickAiState = quickAiState,
                onSwitchPortal = { newPortal -> viewModel.openPortal(newPortal) },
                onToggleFavorite = { title, url, code, category ->
                    viewModel.toggleBacnFavorite(title, url, code, category)
                },
                onSnapshotUpdated = { url, title, text ->
                    viewModel.updateWebViewSnapshot(url, title, text)
                },
                onRegisterLiveExtractor = { extractor ->
                    viewModel.registerWebViewExtractor(extractor)
                },
                onSummarizeInChat = {
                    viewModel.summarizeActiveWebViewInChat()
                },
                onMinimize = {
                    viewModel.minimizePortal()
                },
                onAskQuickAi = { q, title, url, content ->
                    viewModel.askQuickPortalAi(q, title, url, content)
                },
                onPromoteToChat = { q, currentUrl, content ->
                    viewModel.promoteQuickAiToChat(q, portal, currentUrl, content)
                },
                onSaveQuickAnswerAsNote = { ans, url -> viewModel.saveMessageAsNote(ans, url) },
                onResetQuickAi = { viewModel.resetQuickAi() },
                onClose = { viewModel.closePortal() }
            )
        }
    }
}
