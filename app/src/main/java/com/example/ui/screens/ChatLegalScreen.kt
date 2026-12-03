package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AddComment
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.LegalConversation
import com.example.data.model.LegalMessage
import com.example.data.model.ParaguayanLegalCatalog
import com.example.data.model.UiState
import com.example.data.model.UserProfile
import com.example.data.model.WebViewSnapshot
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.Summarize
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults

private val PARAGUAYAN_LEGAL_SPECIALTIES = listOf(
    "General",
    "Constitucional",
    "Civil y Procesal",
    "Laboral",
    "Penal",
    "Niñez",
    "Gestión CSJ"
)

private val FOLLOW_UP_SUGGESTIONS = listOf(
    "Citar artículos" to "¿Qué artículos exactos de las leyes o códigos paraguayos respaldan tu respuesta anterior?",
    "Plazos y trámites" to "Detalla los plazos procesales y el procedimiento práctico ante los juzgados o la CSJ para este caso.",
    "Esquema de escrito" to "Redacta una estructura breve de escrito o solicitud modelo adaptada a la práctica forense en Paraguay."
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatLegalScreen(
    userProfile: UserProfile,
    conversationsState: UiState<List<LegalConversation>>,
    activeConversationId: String?,
    messagesState: UiState<List<LegalMessage>>,
    selectedTopicTag: String,
    streamingReply: String?,
    isSendingMessage: Boolean,
    chatError: String?,
    canRetryLastMessage: Boolean,
    isStructuringNote: Boolean,
    activeWebViewSnapshot: WebViewSnapshot?,
    onSelectTopicTag: (String) -> Unit,
    onSendMessage: (String) -> Unit,
    onRetryLastMessage: () -> Unit,
    onStartNewConversation: () -> Unit,
    onSelectConversation: (String) -> Unit,
    onDeleteConversation: (String) -> Unit,
    onSaveMessageAsNote: (content: String, sourceRef: String?) -> Unit,
    onOpenSourceUrl: (String, String) -> Unit,
    onSummarizeWebViewPage: () -> Unit,
    onRestoreMinimizedPortal: () -> Unit,
    onShowFeedback: (String) -> Unit
) {
    var inputText by remember { mutableStateOf("") }
    var showHistorySheet by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()
    val clipboardManager = LocalClipboardManager.current

    val messages = (messagesState as? UiState.Success)?.data ?: emptyList()

    val quickQuestions = remember(userProfile) {
        if (userProfile == UserProfile.ABOGADO) {
            listOf(
                "Cómputo de plazo para contestar demanda ordinaria (Art. 145 y 396 CPC)",
                "Indemnización Art. 91 Código del Trabajo",
                "Redactar escrito con excepción de prescripción",
                "Caducidad y perención de instancia Art. 172 CPC",
                "Criterio de la Sala Civil CSJ sobre daño moral"
            )
        } else {
            listOf(
                "¿Cuánto me corresponde si me despidieron sin justa causa?",
                "¿Cómo solicitar la cuota de alimentos para mi hijo?",
                "¿Qué plazos tengo para apelar una sentencia?",
                "¿Cómo calcular el aguinaldo proporcional?",
                "Guía de trámites judiciales para ciudadanos"
            )
        }
    }

    LaunchedEffect(messages.size, streamingReply) {
        val totalItems = messages.size + (if (streamingReply != null) 1 else 0)
        if (totalItems > 0) {
            listState.animateScrollToItem(totalItems - 1)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .imePadding()
    ) {
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        val activeTitle = (conversationsState as? UiState.Success)
                            ?.data
                            ?.firstOrNull { it.id == activeConversationId }
                            ?.title
                            ?: "Nueva consulta jurídica"
                        Text(
                            text = activeTitle,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        val turnCount = messages.size
                        val subtitleText = if (turnCount > 0) {
                            "$turnCount mensajes • $selectedTopicTag • ${userProfile.shortLabel}"
                        } else {
                            "Especialidad: $selectedTopicTag • ${userProfile.label}"
                        }
                        Text(
                            text = subtitleText,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { showHistorySheet = true },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("chat_history_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.History,
                                contentDescription = "Historial de consultas"
                            )
                        }
                        IconButton(
                            onClick = onStartNewConversation,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("chat_new_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AddComment,
                                contentDescription = "Nueva consulta"
                            )
                        }
                    }
                }

                // Legal Specialty Chips
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(PARAGUAYAN_LEGAL_SPECIALTIES) { specialty ->
                        val selected = specialty == selectedTopicTag
                        FilterChip(
                            selected = selected,
                            onClick = { onSelectTopicTag(specialty) },
                            label = {
                                Text(
                                    text = specialty,
                                    style = MaterialTheme.typography.labelSmall
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            modifier = Modifier.testTag("chat_specialty_${specialty.lowercase().replace(" ", "_")}")
                        )
                    }
                }

                // Quick Profile Questions Row (LexiaPy style)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 14.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    quickQuestions.forEach { question ->
                        FilterChip(
                            selected = false,
                            onClick = { onSendMessage(question) },
                            label = {
                                Text(
                                    text = question,
                                    fontSize = 11.sp,
                                    maxLines = 1
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Filled.AutoAwesome,
                                    contentDescription = null,
                                    modifier = Modifier.size(14.dp),
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        )
                    }
                }

                // Live WebView Extraction & Auto-Summary Action Strip
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 4.dp)
                        .padding(bottom = 6.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Summarize,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (activeWebViewSnapshot != null) {
                                    "WebView activo: ${activeWebViewSnapshot.title}"
                                } else {
                                    "Extraer texto legal desde WebView"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = activeWebViewSnapshot?.url ?: "Abre BACN o CSJ para resumir automáticamente una ley",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (activeWebViewSnapshot != null) {
                            IconButton(
                                onClick = onRestoreMinimizedPortal,
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.OpenInBrowser,
                                    contentDescription = "Volver al WebView",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        Button(
                            onClick = onSummarizeWebViewPage,
                            enabled = !isSendingMessage,
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .heightIn(min = 36.dp)
                                .testTag("chat_summarize_webview_button")
                        ) {
                            Text(
                                text = if (activeWebViewSnapshot != null) "Resumir página" else "Abrir BACN",
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }
                }
            }
        }

        AnimatedVisibility(visible = isSendingMessage) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
            ) {
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Consultando normativa paraguaya vigente y jurisprudencia...",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }

        Box(modifier = Modifier.weight(1f)) {
            when (messagesState) {
                is UiState.Loading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }
                is UiState.Error -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        ErrorNoticeCard(message = messagesState.message)
                    }
                }
                is UiState.Success -> {
                    if (messages.isEmpty() && streamingReply == null) {
                        EmptyChatWelcome(
                            userProfile = userProfile,
                            selectedSpecialty = selectedTopicTag,
                            savedConversations = (conversationsState as? UiState.Success)?.data.orEmpty().take(3),
                            onResumeConversation = onSelectConversation,
                            onSelectStarter = { starter -> onSendMessage(starter) }
                        )
                    } else {
                        LazyColumn(
                            state = listState,
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(messages, key = { "msg_${it.id}" }) { msg ->
                                ChatMessageBubble(
                                    message = msg,
                                    isStructuringNote = isStructuringNote,
                                    onCopy = {
                                        clipboardManager.setText(AnnotatedString(msg.content))
                                        onShowFeedback("Texto copiado al portapapeles.")
                                    },
                                    onSaveAsNote = {
                                        onSaveMessageAsNote(msg.content, msg.portalContextUrl)
                                    },
                                    onOpenContextUrl = { url ->
                                        onOpenSourceUrl(url, "Portal de referencia")
                                    }
                                )
                            }

                            if (streamingReply != null) {
                                item(key = "streaming_bubble") {
                                    StreamingBubble(text = streamingReply)
                                }
                            }

                            if (!isSendingMessage && streamingReply == null && messages.lastOrNull()?.role == "model") {
                                item(key = "followup_suggestions") {
                                    FollowUpSuggestionsRow(
                                        onSelectFollowUp = { followUpPrompt ->
                                            onSendMessage(followUpPrompt)
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        if (chatError != null) {
            Surface(
                color = MaterialTheme.colorScheme.errorContainer,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = chatError,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.weight(1f)
                    )
                    if (canRetryLastMessage) {
                        TextButton(
                            onClick = onRetryLastMessage,
                            modifier = Modifier.testTag("chat_retry_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Refresh,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Reintentar")
                        }
                    }
                }
            }
        }

        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = inputText,
                        onValueChange = { inputText = it },
                        placeholder = {
                            Text(
                                text = if (userProfile == UserProfile.ABOGADO) {
                                    "Consulta técnica (ej: Art. 396 CPC, prescripción, excepciones)..."
                                } else {
                                    "Escribe tu consulta legal en lenguaje sencillo..."
                                },
                                fontSize = 13.sp
                            )
                        },
                        maxLines = 4,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                        keyboardActions = KeyboardActions(
                            onSend = {
                                if (inputText.isNotBlank() && !isSendingMessage) {
                                    onSendMessage(inputText)
                                    inputText = ""
                                }
                            }
                        ),
                        shape = RoundedCornerShape(20.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("chat_message_input")
                    )
                    Surface(
                        shape = CircleShape,
                        color = if (inputText.isNotBlank() && !isSendingMessage) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant
                        },
                        modifier = Modifier.size(48.dp)
                    ) {
                        IconButton(
                            onClick = {
                                if (inputText.isNotBlank() && !isSendingMessage) {
                                    onSendMessage(inputText)
                                    inputText = ""
                                }
                            },
                            enabled = inputText.isNotBlank() && !isSendingMessage,
                            modifier = Modifier
                                .fillMaxSize()
                                .testTag("chat_send_button")
                        ) {
                            if (isSendingMessage) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.Send,
                                    contentDescription = "Enviar consulta",
                                    tint = if (inputText.isNotBlank()) {
                                        MaterialTheme.colorScheme.onPrimary
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    }
                                )
                            }
                        }
                    }
                }
                Text(
                    text = stringResource(R.string.legal_disclaimer),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 9.5.sp,
                    lineHeight = 12.sp,
                    modifier = Modifier.testTag("chat_ai_disclaimer")
                )
            }
        }
    }

    if (showHistorySheet) {
        ModalBottomSheet(
            onDismissRequest = { showHistorySheet = false }
        ) {
            ConversationHistorySheetContent(
                conversationsState = conversationsState,
                activeConversationId = activeConversationId,
                onSelect = { convId ->
                    showHistorySheet = false
                    onSelectConversation(convId)
                },
                onDelete = onDeleteConversation,
                onNewConversation = {
                    showHistorySheet = false
                    onStartNewConversation()
                }
            )
        }
    }
}

@Composable
private fun FollowUpSuggestionsRow(
    onSelectFollowUp: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = "Continuar conversación:",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(FOLLOW_UP_SUGGESTIONS) { (label, prompt) ->
                AssistChip(
                    onClick = { onSelectFollowUp(prompt) },
                    label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp)
                        )
                    },
                    colors = AssistChipDefaults.assistChipColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                        labelColor = MaterialTheme.colorScheme.onPrimaryContainer
                    ),
                    modifier = Modifier.testTag("followup_chip_${label.lowercase().replace(" ", "_")}")
                )
            }
        }
    }
}

@Composable
private fun EmptyChatWelcome(
    userProfile: UserProfile,
    selectedSpecialty: String,
    savedConversations: List<LegalConversation>,
    onResumeConversation: (String) -> Unit,
    onSelectStarter: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Gavel,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(28.dp)
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Asistente Legal Paraguayo",
                    style = MaterialTheme.typography.headlineSmall
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Modo activo: ${userProfile.label} • Enfoque: $selectedSpecialty. Mantén múltiples turnos fundamentados en la Constitución, Códigos del Paraguay, BACN y fallos de la CSJ.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        if (savedConversations.isNotEmpty()) {
            item {
                Text(
                    text = "Retomar conversaciones anteriores",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            items(savedConversations, key = { "resume_${it.id}" }) { conv ->
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                    ),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onResumeConversation(conv.id) }
                        .testTag("resume_conv_${conv.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.History,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = conv.title,
                                style = MaterialTheme.typography.titleSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${conv.topicTag} • ${conv.lastMessagePreview}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
        items(ParaguayanLegalCatalog.promptTemplates) { template ->
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSelectStarter(template.prompt) }
                    .testTag("chat_starter_${template.topicTag.lowercase()}")
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = template.title,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = template.prompt,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun ChatMessageBubble(
    message: LegalMessage,
    isStructuringNote: Boolean,
    onCopy: () -> Unit,
    onSaveAsNote: () -> Unit,
    onOpenContextUrl: (String) -> Unit
) {
    val isUser = message.role == "user"
    val formattedText = remember(message.content, isUser) {
        if (isUser) AnnotatedString(message.content) else formatLegalMarkdown(message.content)
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
    ) {
        if (!isUser) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Gavel,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
        }

        Card(
            colors = CardDefaults.cardColors(
                containerColor = if (isUser) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.surfaceVariant
                }
            ),
            shape = RoundedCornerShape(
                topStart = 16.dp,
                topEnd = 16.dp,
                bottomStart = if (isUser) 16.dp else 4.dp,
                bottomEnd = if (isUser) 4.dp else 16.dp
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.widthIn(max = 520.dp)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                if (!isUser) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "LexIA Paraguay",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                }

                Text(
                    text = formattedText,
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    color = if (isUser) {
                        MaterialTheme.colorScheme.onPrimary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )

                val ctxUrl = message.portalContextUrl
                if (!ctxUrl.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Surface(
                        color = if (isUser) {
                            MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.14f)
                        } else {
                            MaterialTheme.colorScheme.surface
                        },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.clickable { onOpenContextUrl(ctxUrl) }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Link,
                                contentDescription = null,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = ctxUrl,
                                style = MaterialTheme.typography.labelSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                if (!isUser) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(
                            onClick = onCopy,
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                            modifier = Modifier.heightIn(min = 40.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.ContentCopy,
                                contentDescription = null,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Copiar", style = MaterialTheme.typography.labelMedium)
                        }
                        TextButton(
                            onClick = onSaveAsNote,
                            enabled = !isStructuringNote,
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                            modifier = Modifier
                                .heightIn(min = 40.dp)
                                .testTag("save_reply_as_note_${message.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.BookmarkAdd,
                                contentDescription = null,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (isStructuringNote) "Guardando..." else "Guardar nota",
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StreamingBubble(text: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Start
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Gavel,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.size(18.dp)
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp, bottomEnd = 16.dp, bottomStart = 4.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.widthIn(max = 520.dp)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(14.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Analizando normativa paraguaya...",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                if (text.isNotBlank()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = formatLegalMarkdown(text),
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun ConversationHistorySheetContent(
    conversationsState: UiState<List<LegalConversation>>,
    activeConversationId: String?,
    onSelect: (String) -> Unit,
    onDelete: (String) -> Unit,
    onNewConversation: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Historial de consultas",
                style = MaterialTheme.typography.titleLarge
            )
            TextButton(onClick = onNewConversation) {
                Text("Nueva consulta")
            }
        }

        when (conversationsState) {
            is UiState.Loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
            is UiState.Error -> {
                ErrorNoticeCard(message = conversationsState.message)
            }
            is UiState.Success -> {
                if (conversationsState.data.isEmpty()) {
                    Text(
                        text = "No hay conversaciones guardadas todavía.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 18.dp)
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.heightIn(max = 380.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(conversationsState.data, key = { "hist_${it.id}" }) { conv ->
                            val isSelected = conv.id == activeConversationId
                            Surface(
                                color = if (isSelected) {
                                    MaterialTheme.colorScheme.primaryContainer
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onSelect(conv.id) }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = conv.title,
                                            style = MaterialTheme.typography.titleSmall,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${conv.topicTag} • ${conv.lastMessagePreview}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    IconButton(
                                        onClick = { onDelete(conv.id) },
                                        modifier = Modifier.size(48.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.DeleteOutline,
                                            contentDescription = "Eliminar conversación",
                                            tint = MaterialTheme.colorScheme.error
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
    }
}

private fun formatLegalMarkdown(raw: String): AnnotatedString {
    return buildAnnotatedString {
        val lines = raw.lines()
        lines.forEachIndexed { lineIdx, originalLine ->
            val trimmed = originalLine.trimStart()
            val normalizedLine = when {
                trimmed.startsWith("### ") -> "**${trimmed.removePrefix("### ")}**"
                trimmed.startsWith("## ") -> "**${trimmed.removePrefix("## ")}**"
                trimmed.startsWith("# ") -> "**${trimmed.removePrefix("# ")}**"
                trimmed.startsWith("* ") -> "• ${trimmed.removePrefix("* ")}"
                trimmed.startsWith("- ") -> "• ${trimmed.removePrefix("- ")}"
                else -> originalLine
            }

            var cursor = 0
            while (cursor < normalizedLine.length) {
                val boldStart = normalizedLine.indexOf("**", cursor)
                if (boldStart == -1) {
                    append(normalizedLine.substring(cursor))
                    break
                }
                val boldEnd = normalizedLine.indexOf("**", boldStart + 2)
                if (boldEnd == -1) {
                    append(normalizedLine.substring(cursor))
                    break
                }
                if (boldStart > cursor) {
                    append(normalizedLine.substring(cursor, boldStart))
                }
                withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
                    append(normalizedLine.substring(boldStart + 2, boldEnd))
                }
                cursor = boldEnd + 2
            }

            if (lineIdx < lines.lastIndex) {
                append('\n')
            }
        }
    }
}
