package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.MailOutline
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Policy
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ai.GeminiLegalService
import com.example.data.repository.CitizenGuideArticle
import com.example.data.repository.PublicCitizenData
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.NavySecondary
import com.example.ui.theme.PureWhite
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout

private enum class GuestTab(val label: String) {
    INICIO("Inicio"),
    GUIAS("Guías"),
    BUSCADOR("Buscador"),
    SOPORTE("Soporte")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GuestCitizenShell(
    isDarkTheme: Boolean,
    onToggleDarkTheme: () -> Unit,
    onExitGuestToLogin: () -> Unit
) {
    var selectedTab by rememberSaveable { mutableStateOf(GuestTab.INICIO) }
    var searchTopicFilter by rememberSaveable { mutableStateOf<String?>(null) }

    val aiService = remember { GeminiLegalService() }
    val scope = rememberCoroutineScope()
    var guestAiQuestion by remember { mutableStateOf("") }
    var guestAiReply by remember { mutableStateOf<String?>(null) }
    var guestAiLoading by remember { mutableStateOf(false) }
    var guestAiError by remember { mutableStateOf<String?>(null) }

    fun submitGuestQuestion(rawQuestion: String) {
        val clean = rawQuestion.trim()
        if (clean.isBlank() || guestAiLoading) return
        guestAiQuestion = clean
        guestAiLoading = true
        guestAiError = null
        guestAiReply = ""
        scope.launch {
            val acc = StringBuilder()
            try {
                withTimeout(45_000L) {
                    aiService.streamGuestInitialQuery(clean).collect { chunk ->
                        if (chunk.isNotEmpty()) {
                            acc.append(chunk)
                            guestAiReply = acc.toString()
                        }
                    }
                }
                if (acc.isBlank()) {
                    guestAiError = "No se obtuvo respuesta. Inténtalo nuevamente."
                }
            } catch (e: TimeoutCancellationException) {
                guestAiError = "La consulta tardó más de 45 segundos. Verifica tu conexión e inténtalo de nuevo."
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                guestAiError = "No se pudo completar la orientación inicial (${e.localizedMessage ?: "error de red"})."
            } finally {
                guestAiLoading = false
            }
        }
    }

    if (selectedTab != GuestTab.INICIO) {
        BackHandler { selectedTab = GuestTab.INICIO }
    } else {
        BackHandler { onExitGuestToLogin() }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 680.dp
        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Shield,
                                    contentDescription = "LexIA Ciudadano",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "LexIA Paraguay",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    maxLines = 1
                                )
                                Text(
                                    text = "Ciudadano • Invitado",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.secondary,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1
                                )
                            }
                        }
                    },
                    actions = {
                        TextButton(
                            onClick = onExitGuestToLogin,
                            modifier = Modifier.testTag("guest_sign_in_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Login,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Ingresar", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        IconButton(onClick = onToggleDarkTheme) {
                            Icon(
                                imageVector = if (isDarkTheme) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                                contentDescription = "Cambiar tema"
                            )
                        }
                    }
                )
            },
            bottomBar = {
                if (!useRail) {
                    NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                        GuestTab.entries.forEach { tab ->
                            NavigationBarItem(
                                selected = selectedTab == tab,
                                onClick = { selectedTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = guestTabIcon(tab),
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label, fontSize = 11.sp, maxLines = 1) },
                                modifier = Modifier.testTag("guest_tab_${tab.name.lowercase()}")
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
                if (useRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        GuestTab.entries.forEach { tab ->
                            NavigationRailItem(
                                selected = selectedTab == tab,
                                onClick = { selectedTab = tab },
                                icon = { Icon(guestTabIcon(tab), contentDescription = tab.label) },
                                label = { Text(tab.label) }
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
                            GuestTab.INICIO -> CiudadanoInicioTab(
                                aiQuestion = guestAiQuestion,
                                aiReply = guestAiReply,
                                aiLoading = guestAiLoading,
                                aiError = guestAiError,
                                onAskQuestion = { submitGuestQuestion(it) },
                                onSelectTopicShortcut = { topic ->
                                    searchTopicFilter = topic
                                    selectedTab = GuestTab.BUSCADOR
                                },
                                onOpenGuides = { selectedTab = GuestTab.GUIAS },
                                onSignInClick = onExitGuestToLogin
                            )
                            GuestTab.GUIAS -> CiudadanoGuiasTab()
                            GuestTab.BUSCADOR -> CiudadanoBuscadorTab(
                                selectedTopic = searchTopicFilter,
                                onSelectTopic = { searchTopicFilter = it },
                                onAskInitialAi = { prompt ->
                                    selectedTab = GuestTab.INICIO
                                    submitGuestQuestion(prompt)
                                }
                            )
                            GuestTab.SOPORTE -> CiudadanoSoporteTab(
                                onSignInClick = onExitGuestToLogin
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun guestTabIcon(tab: GuestTab) = when (tab) {
    GuestTab.INICIO -> Icons.Filled.Home
    GuestTab.GUIAS -> Icons.Filled.MenuBook
    GuestTab.BUSCADOR -> Icons.Filled.Search
    GuestTab.SOPORTE -> Icons.Filled.SupportAgent
}

@Composable
private fun CiudadanoInicioTab(
    aiQuestion: String,
    aiReply: String?,
    aiLoading: Boolean,
    aiError: String?,
    onAskQuestion: (String) -> Unit,
    onSelectTopicShortcut: (String) -> Unit,
    onOpenGuides: () -> Unit,
    onSignInClick: () -> Unit
) {
    var draftQuestion by remember { mutableStateOf(aiQuestion) }
    var expandedFaqId by remember { mutableStateOf<String?>(PublicCitizenData.citizenFaqs.first().id) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = NavyPrimary),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                listOf(NavyPrimary, NavySecondary)
                            )
                        )
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "PORTAL PÚBLICO CIUDADANO",
                        color = PureWhite.copy(alpha = 0.85f),
                        style = MaterialTheme.typography.labelMedium
                    )
                    Text(
                        text = "¿Qué es LexIA Paraguay?",
                        color = PureWhite,
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        text = PublicCitizenData.APP_WHAT_IT_DOES,
                        color = PureWhite.copy(alpha = 0.88f),
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = onOpenGuides,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = PureWhite,
                                contentColor = NavyPrimary
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.heightIn(min = 44.dp)
                        ) {
                            Text("Ver Guías Legales", fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = onSignInClick,
                            border = BorderStroke(1.dp, PureWhite.copy(alpha = 0.6f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = PureWhite),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.heightIn(min = 44.dp)
                        ) {
                            Text("Acceso Abogados")
                        }
                    }
                }
            }
        }

        // Initial AI Orientation Widget (no Firestore)
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Consulta Inicial Pública con IA",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                    Text(
                        text = "Haz una consulta cotidiana sobre tus derechos en Paraguay (sin cuenta ni registro).",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = draftQuestion,
                            onValueChange = { draftQuestion = it },
                            placeholder = { Text("Ej: ¿Qué corresponde si me despiden sin motivo?") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                            keyboardActions = KeyboardActions(onSend = { onAskQuestion(draftQuestion) }),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("guest_initial_ai_input")
                        )
                        Button(
                            onClick = { onAskQuestion(draftQuestion) },
                            enabled = draftQuestion.isNotBlank() && !aiLoading,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .heightIn(min = 50.dp)
                                .testTag("guest_initial_ai_send")
                        ) {
                            if (aiLoading) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp,
                                    color = MaterialTheme.colorScheme.onPrimary
                                )
                            } else {
                                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Consultar")
                            }
                        }
                    }
                    if (!aiReply.isNullOrBlank()) {
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = aiReply,
                                style = MaterialTheme.typography.bodySmall,
                                lineHeight = 19.sp,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                    if (aiError != null) {
                        ErrorNoticeCard(message = aiError)
                    }
                }
            }
        }

        // Topics Quick Shortcuts
        item {
            Text(
                text = "Temas frecuentes",
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PublicCitizenData.citizenSearchTopics.forEach { topic ->
                    FilterChip(
                        selected = false,
                        onClick = { onSelectTopicShortcut(topic) },
                        label = { Text(topic) }
                    )
                }
            }
        }

        // How it Works
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "¿Cómo funciona?",
                        style = MaterialTheme.typography.titleMedium
                    )
                    PublicCitizenData.howAppWorksSteps.forEach { step ->
                        Text(
                            text = step,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            lineHeight = 18.sp
                        )
                    }
                }
            }
        }

        // FAQs
        item {
            Text(
                text = "Preguntas frecuentes",
                style = MaterialTheme.typography.titleMedium
            )
        }
        items(PublicCitizenData.citizenFaqs, key = { it.id }) { faq ->
            val isOpen = expandedFaqId == faq.id
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expandedFaqId = if (isOpen) null else faq.id }
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = faq.question,
                            style = MaterialTheme.typography.titleSmall,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(
                            imageVector = if (isOpen) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                            contentDescription = null
                        )
                    }
                    if (isOpen) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = faq.answer,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CiudadanoGuiasTab() {
    var subSection by rememberSaveable { mutableIntStateOf(0) }
    var selectedGuide by remember { mutableStateOf<CitizenGuideArticle?>(null) }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("Artículos y Modelos", "Glosario Legal", "Trámites Comunes").forEachIndexed { idx, label ->
                FilterChip(
                    selected = subSection == idx,
                    onClick = { subSection = idx },
                    label = { Text(label) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                    )
                )
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (subSection) {
                0 -> {
                    items(PublicCitizenData.citizenGuides, key = { it.id }) { guide ->
                        CitizenGuideCard(
                            guide = guide,
                            onClick = { selectedGuide = guide }
                        )
                    }
                }
                1 -> {
                    items(PublicCitizenData.legalGlossary, key = { it.term }) { item ->
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Filled.Book,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(text = item.term, style = MaterialTheme.typography.titleSmall)
                                }
                                Text(text = item.definition, style = MaterialTheme.typography.bodySmall)
                                Surface(
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "En Paraguay: ${item.exampleInParaguay}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(8.dp)
                                    )
                                }
                            }
                        }
                    }
                }
                else -> {
                    items(PublicCitizenData.commonProcedures, key = { it.id }) { proc ->
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(text = proc.title, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    text = "${proc.institution} • ${proc.durationEstimate}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "Requisitos: ${proc.requirements.joinToString(", ")}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                proc.steps.forEachIndexed { i, step ->
                                    Text(
                                        text = "${i + 1}. $step",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (selectedGuide != null) {
        CitizenGuideDetailDialog(
            guide = selectedGuide!!,
            onDismiss = { selectedGuide = null }
        )
    }
}

@Composable
private fun CiudadanoBuscadorTab(
    selectedTopic: String?,
    onSelectTopic: (String?) -> Unit,
    onAskInitialAi: (String) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedGuide by remember { mutableStateOf<CitizenGuideArticle?>(null) }

    val matchingGuides = remember(searchQuery, selectedTopic) {
        PublicCitizenData.citizenGuides.filter { g ->
            val topicOk = selectedTopic == null || g.topicTag.equals(selectedTopic, ignoreCase = true)
            val queryOk = searchQuery.isBlank() ||
                g.title.contains(searchQuery, ignoreCase = true) ||
                g.topicTag.contains(searchQuery, ignoreCase = true) ||
                g.summary.contains(searchQuery, ignoreCase = true) ||
                g.applicableLaws.contains(searchQuery, ignoreCase = true)
            topicOk && queryOk
        }
    }

    val matchingGlossary = remember(searchQuery, selectedTopic) {
        if (selectedTopic != null && searchQuery.isBlank()) {
            emptyList()
        } else {
            PublicCitizenData.legalGlossary.filter { t ->
                searchQuery.isBlank() ||
                    t.term.contains(searchQuery, ignoreCase = true) ||
                    t.definition.contains(searchQuery, ignoreCase = true)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Buscador de Información Legal",
                    style = MaterialTheme.typography.titleMedium
                )
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Buscar tema: alquiler, despido, divorcio, deuda, accidente...") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    trailingIcon = {
                        if (searchQuery.isNotBlank()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Filled.Close, contentDescription = "Limpiar")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("guest_search_input")
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = selectedTopic == null,
                        onClick = { onSelectTopic(null) },
                        label = { Text("Todos") }
                    )
                    PublicCitizenData.citizenSearchTopics.forEach { topic ->
                        FilterChip(
                            selected = selectedTopic == topic,
                            onClick = { onSelectTopic(if (selectedTopic == topic) null else topic) },
                            label = { Text(topic) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                            )
                        )
                    }
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(matchingGuides, key = { it.id }) { guide ->
                CitizenGuideCard(
                    guide = guide,
                    onClick = { selectedGuide = guide }
                )
            }
            items(matchingGlossary, key = { "gl_${it.term}" }) { term ->
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "Glosario: ${term.term}",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(text = term.definition, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }

            if (matchingGuides.isEmpty() && matchingGlossary.isEmpty()) {
                item {
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "No hay guías exactas para \"$searchQuery\"",
                                style = MaterialTheme.typography.titleSmall
                            )
                            Text(
                                text = "Puedes hacer tu consulta inicial gratuita con el asistente de IA.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Button(
                                onClick = {
                                    onAskInitialAi("Orientación en Paraguay sobre: $searchQuery")
                                }
                            ) {
                                Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Consultar con IA")
                            }
                        }
                    }
                }
            }
        }
    }

    if (selectedGuide != null) {
        CitizenGuideDetailDialog(
            guide = selectedGuide!!,
            onDismiss = { selectedGuide = null }
        )
    }
}

@Composable
private fun CiudadanoSoporteTab(
    onSignInClick: () -> Unit
) {
    val context = LocalContext.current
    var activeLegalDoc by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "Soporte y Centro de Ayuda",
                style = MaterialTheme.typography.headlineSmall
            )
            Text(
                text = "Información institucional, canales de contacto y marco legal de uso.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        item {
            SupportActionCard(
                icon = Icons.Filled.HelpOutline,
                title = "Centro de Ayuda Ciudadano",
                subtitle = "Orientación sobre cómo consultar guías, usar modelos informativos o activar tu cuenta profesional.",
                actionLabel = "Ver guía de acceso",
                onClick = { activeLegalDoc = "ayuda" }
            )
        }
        item {
            SupportActionCard(
                icon = Icons.Filled.MailOutline,
                title = "Contacto Oficial",
                subtitle = "Correo: soporte@lexiapy.com • Web: www.lexiapy.com",
                actionLabel = "Enviar correo",
                onClick = {
                    try {
                        context.startActivity(
                            Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:soporte@lexiapy.com"))
                        )
                    } catch (_: Exception) {
                        Toast.makeText(context, "Contacto: soporte@lexiapy.com", Toast.LENGTH_LONG).show()
                    }
                }
            )
        }
        item {
            SupportActionCard(
                icon = Icons.Filled.Description,
                title = "Términos y Condiciones de Uso",
                subtitle = "Alcance informativo de las guías jurídicas y límites de responsabilidad.",
                actionLabel = "Leer términos",
                onClick = { activeLegalDoc = "terminos" }
            )
        }
        item {
            SupportActionCard(
                icon = Icons.Filled.Policy,
                title = "Política de Privacidad",
                subtitle = "Tratamiento seguro de datos conforme a la Constitución Nacional y Ley N° 6534/20.",
                actionLabel = "Leer política",
                onClick = { activeLegalDoc = "privacidad" }
            )
        }
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "¿Eres abogado o administrador?",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        text = "Inicia sesión con Google para habilitar expedientes judiciales, plazos Art. 145 CPC, leyes favoritas BACN y chat con historial sincronizado.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Button(onClick = onSignInClick) {
                        Text("Ir a Iniciar sesión")
                    }
                }
            }
        }
    }

    if (activeLegalDoc != null) {
        val (title, body) = when (activeLegalDoc) {
            "terminos" -> "Términos y Condiciones" to
                "LexIA Paraguay ofrece herramientas de orientación informativa sobre la legislación vigente de la República del Paraguay.\n\n" +
                "1. Carácter informativo: Las guías ciudadanas, modelos de notas y respuestas de IA no constituyen asesoramiento legal individualizado ni patrocinio judicial.\n" +
                "2. Verificación oficial: Toda norma debe verificarse en el texto oficial de la Biblioteca y Archivo Central del Congreso Nacional (BACN) o la Corte Suprema de Justicia (CSJ).\n" +
                "3. Uso responsable: El usuario es responsable por la presentación de escritos o trámites ante organismos públicos."
            "privacidad" -> "Política de Privacidad" to
                "LexIA Paraguay protege tu privacidad en línea con el Art. 135 de la Constitución Nacional (Habeas Data) y la Ley N° 6534/20:\n\n" +
                "1. Modo Invitado: No recolectamos contraseñas ni almacenamos consultas ciudadanas en servidores de base de datos.\n" +
                "2. Cuentas Profesionales: Las conversaciones, expedientes y favoritos guardados con Google Sign-In se cifran en tránsito y quedan aislados bajo tu identificador de cuenta autenticado.\n" +
                "3. Contacto de privacidad: soporte@lexiapy.com."
            else -> "Centro de Ayuda" to
                "• Inicio Invitado: Lee qué hace la app y realiza consultas iniciales rápidas.\n" +
                "• Guías: Consulta artículos, glosario, modelos para copiar y pasos de trámites (MTESS, SEDECO, Alimentos, Antecedentes).\n" +
                "• Buscador: Filtra por tema (Alquileres, Despidos, Divorcios, Deudas, Accidentes) o palabra clave."
        }
        AlertDialog(
            onDismissRequest = { activeLegalDoc = null },
            title = { Text(title) },
            text = {
                Text(
                    text = body,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.verticalScroll(rememberScrollState())
                )
            },
            confirmButton = {
                Button(onClick = { activeLegalDoc = null }) {
                    Text("Entendido")
                }
            }
        )
    }
}

@Composable
private fun SupportActionCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    actionLabel: String,
    onClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = title, style = MaterialTheme.typography.titleSmall)
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton(onClick = onClick) {
                    Text(actionLabel)
                }
            }
        }
    }
}

@Composable
private fun CitizenGuideCard(
    guide: CitizenGuideArticle,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("citizen_guide_${guide.id}")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = guide.topicTag,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
            Text(text = guide.title, style = MaterialTheme.typography.titleSmall)
            Text(
                text = guide.summary,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Gavel,
                    contentDescription = null,
                    modifier = Modifier.size(14.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = guide.applicableLaws,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun CitizenGuideDetailDialog(
    guide: CitizenGuideArticle,
    onDismiss: () -> Unit
) {
    val clipboard = LocalClipboardManager.current
    val context = LocalContext.current

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text(text = guide.topicTag, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                Text(text = guide.title, style = MaterialTheme.typography.titleMedium)
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(text = guide.summary, style = MaterialTheme.typography.bodySmall)
                Text(
                    text = "Pasos recomendados:",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                guide.steps.forEachIndexed { idx, step ->
                    Text(text = "${idx + 1}. $step", style = MaterialTheme.typography.bodySmall)
                }
                Text(
                    text = "Normativa aplicable:",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = guide.applicableLaws,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "Modelo informativo: ${guide.sampleDocumentTitle}",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = guide.sampleDocumentBody,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    clipboard.setText(AnnotatedString(guide.sampleDocumentBody))
                    Toast.makeText(context, "Modelo copiado al portapapeles", Toast.LENGTH_SHORT).show()
                }
            ) {
                Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Copiar modelo")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cerrar")
            }
        }
    )
}
