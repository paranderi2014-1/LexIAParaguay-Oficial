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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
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
import com.example.ui.viewmodel.AppTab
import com.example.ui.viewmodel.LexiaViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

@Composable
fun AppNavigation(auth: FirebaseAuth = Firebase.auth) {
    var currentUser by remember { mutableStateOf(auth.currentUser) }

    DisposableEffect(auth) {
        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            currentUser = firebaseAuth.currentUser
        }
        auth.addAuthStateListener(listener)
        onDispose { auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(
            onAuthSuccess = {
                currentUser = auth.currentUser
            }
        )
    } else {
        val uid = user.uid
        val isAdmin = user.isEmailVerified &&
            user.email.equals(AdminConfig.ADMIN_EMAIL, ignoreCase = true)
        key(uid, isAdmin) {
            LexiaAuthenticatedShell(
                currentUserId = uid,
                userDisplayName = user.displayName.orEmpty(),
                userEmail = user.email.orEmpty(),
                isAdmin = isAdmin,
                onSignedOut = {
                    currentUser = auth.currentUser
                }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LexiaAuthenticatedShell(
    currentUserId: String,
    userDisplayName: String,
    userEmail: String,
    isAdmin: Boolean,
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
                    isAdmin = isAdmin
                )
            }
        }
    )

    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val activePortal by viewModel.activePortal.collectAsStateWithLifecycle()
    val conversationsState by viewModel.conversationsState.collectAsStateWithLifecycle()
    val notesState by viewModel.notesState.collectAsStateWithLifecycle()
    val officialNoticesState by viewModel.officialNoticesState.collectAsStateWithLifecycle()
    val activeConversationId by viewModel.activeConversationId.collectAsStateWithLifecycle()
    val messagesState by viewModel.messagesState.collectAsStateWithLifecycle()
    val streamingReply by viewModel.streamingReply.collectAsStateWithLifecycle()
    val isSendingMessage by viewModel.isSendingMessage.collectAsStateWithLifecycle()
    val chatError by viewModel.chatError.collectAsStateWithLifecycle()
    val selectedTopicTag by viewModel.selectedTopicTag.collectAsStateWithLifecycle()
    val lastFailedPrompt by viewModel.lastFailedPrompt.collectAsStateWithLifecycle()
    val isStructuringNote by viewModel.isStructuringNote.collectAsStateWithLifecycle()
    val quickAiState by viewModel.quickAiState.collectAsStateWithLifecycle()
    val visibleTabs = remember(isAdmin) {
        AppTab.entries.filter { it != AppTab.ADMIN || isAdmin }
    }

    LaunchedEffect(viewModel) {
        viewModel.snackbarEvents.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    if (selectedTab != AppTab.INICIO && activePortal == null) {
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
                    CenterAlignedTopAppBar(
                        title = {
                            Text(
                                text = stringResource(R.string.app_name),
                                style = MaterialTheme.typography.titleLarge
                            )
                        },
                        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            titleContentColor = MaterialTheme.colorScheme.secondary
                        )
                    )
                },
                bottomBar = {
                    if (!useNavigationRail) {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            tonalElevation = 6.dp
                        ) {
                            visibleTabs.forEach { tab ->
                                val selected = selectedTab == tab
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { viewModel.selectTab(tab) },
                                    icon = {
                                        Icon(
                                            imageVector = tabIcon(tab, selected),
                                            contentDescription = tab.label
                                        )
                                    },
                                    label = { Text(tab.label) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.primary,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = MaterialTheme.colorScheme.secondaryContainer
                                    ),
                                    modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}")
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (useNavigationRail) {
                        NavigationRail(
                            containerColor = MaterialTheme.colorScheme.surface,
                            modifier = Modifier.fillMaxHeight()
                        ) {
                            visibleTabs.forEach { tab ->
                                val selected = selectedTab == tab
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { viewModel.selectTab(tab) },
                                    icon = {
                                        Icon(
                                            imageVector = tabIcon(tab, selected),
                                            contentDescription = tab.label
                                        )
                                    },
                                    label = { Text(tab.label) },
                                    modifier = Modifier.testTag("rail_tab_${tab.name.lowercase()}")
                                )
                            }
                        }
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
                                    InicioScreen(
                                        userDisplayName = userDisplayName,
                                        userEmail = userEmail,
                                        isAdmin = isAdmin,
                                        officialNoticesState = officialNoticesState,
                                        conversationsState = conversationsState,
                                        notesState = notesState,
                                        onStartNewChat = { viewModel.startNewConversation() },
                                        onRunPromptTemplate = { prompt, tag ->
                                            viewModel.startNewConversation()
                                            viewModel.sendMessage(prompt, topicTag = tag)
                                        },
                                        onOpenConversation = { convId ->
                                            viewModel.selectConversation(convId)
                                        },
                                        onNavigateTab = { tab -> viewModel.selectTab(tab) },
                                        onOpenPortal = { portal -> viewModel.openPortal(portal) },
                                        onOpenUrl = { url, title ->
                                            viewModel.openPortalByUrl(url, title)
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
                                        conversationsState = conversationsState,
                                        activeConversationId = activeConversationId,
                                        messagesState = messagesState,
                                        selectedTopicTag = selectedTopicTag,
                                        streamingReply = streamingReply,
                                        isSendingMessage = isSendingMessage,
                                        chatError = chatError,
                                        canRetryLastMessage = lastFailedPrompt != null,
                                        isStructuringNote = isStructuringNote,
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
                                        onShowFeedback = { msg ->
                                            viewModel.showFeedback(msg)
                                        }
                                    )
                                }

                                AppTab.NORMATIVA -> {
                                    NormativaScreen(
                                        onOpenPortal = { portal -> viewModel.openPortal(portal) },
                                        onAskInChat = { prompt, tag ->
                                            viewModel.startNewConversation()
                                            viewModel.sendMessage(prompt, topicTag = tag)
                                        }
                                    )
                                }

                                AppTab.GESTION -> {
                                    GestionJudicialScreen(
                                        onOpenPortal = { portal -> viewModel.openPortal(portal) }
                                    )
                                }

                                AppTab.ADMIN -> {
                                    if (isAdmin) {
                                        val convCount = (conversationsState as? UiState.Success)?.data?.size ?: 0
                                        val noteCount = (notesState as? UiState.Success)?.data?.size ?: 0
                                        AdminScreen(
                                            noticesState = officialNoticesState,
                                            conversationsCount = convCount,
                                            notesCount = noteCount,
                                            onSaveNotice = { id, title, body, source, url, published ->
                                                viewModel.saveOfficialNotice(id, title, body, source, url, published)
                                            },
                                            onDeleteNotice = { noticeId ->
                                                viewModel.deleteOfficialNotice(noticeId)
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

        activePortal?.let { portal ->
            PortalWebViewBrowser(
                portal = portal,
                quickAiState = quickAiState,
                onSwitchPortal = { newPortal -> viewModel.openPortal(newPortal) },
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

private fun tabIcon(tab: AppTab, selected: Boolean): ImageVector {
    return when (tab) {
        AppTab.INICIO -> if (selected) Icons.Filled.Home else Icons.Outlined.Home
        AppTab.CHAT -> if (selected) Icons.Filled.ChatBubble else Icons.Outlined.ChatBubbleOutline
        AppTab.NORMATIVA -> if (selected) Icons.Filled.MenuBook else Icons.Outlined.MenuBook
        AppTab.GESTION -> if (selected) Icons.Filled.AccountBalance else Icons.Outlined.AccountBalance
        AppTab.ADMIN -> if (selected) Icons.Filled.AdminPanelSettings else Icons.Outlined.AdminPanelSettings
    }
}
