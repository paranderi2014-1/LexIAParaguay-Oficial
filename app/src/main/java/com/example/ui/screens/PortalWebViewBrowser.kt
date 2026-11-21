package com.example.ui.screens

import android.annotation.SuppressLint
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.view.ViewGroup
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Minimize
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.runtime.DisposableEffect
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.data.model.ParaguayanLegalCatalog
import com.example.data.model.PortalResource
import com.example.ui.viewmodel.QuickAiState
import org.json.JSONTokener

private const val PAGE_TEXT_EXTRACTION_JS =
    "(function(){ try { var el = document.querySelector('article, main, .ley, .contenido, .content, #content') || document.body; var t = el ? (el.innerText || '') : ''; return t.replace(/\\s+/g,' ').trim().slice(0,12000); } catch(e) { return ''; } })();"

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun PortalWebViewBrowser(
    portal: PortalResource,
    isMinimized: Boolean,
    favoriteUrls: Set<String>,
    quickAiState: QuickAiState,
    onSwitchPortal: (PortalResource) -> Unit,
    onToggleFavorite: (title: String, url: String, code: String, category: String) -> Unit,
    onSnapshotUpdated: (url: String, title: String, extractedText: String) -> Unit,
    onRegisterLiveExtractor: ((((url: String, title: String, text: String) -> Unit) -> Unit)?) -> Unit,
    onSummarizeInChat: () -> Unit,
    onMinimize: () -> Unit,
    onAskQuickAi: (question: String, pageTitle: String, pageUrl: String, pageContent: String?) -> Unit,
    onPromoteToChat: (question: String, currentUrl: String, pageContent: String?) -> Unit,
    onSaveQuickAnswerAsNote: (answer: String, url: String) -> Unit,
    onResetQuickAi: () -> Unit,
    onClose: () -> Unit
) {
    val context = LocalContext.current
    var webViewRef by remember { mutableStateOf<WebView?>(null) }
    var currentUrl by remember(portal.url) { mutableStateOf(portal.url) }
    var currentTitle by remember(portal.title) { mutableStateOf(portal.title) }
    var canGoBack by remember { mutableStateOf(false) }
    var canGoForward by remember { mutableStateOf(false) }
    var pageProgress by remember { mutableIntStateOf(0) }
    var loadError by remember(portal.url) { mutableStateOf<String?>(null) }
    var lastExtractedContent by remember(portal.url) { mutableStateOf<String?>(null) }
    var isExtractingPage by remember { mutableStateOf(false) }

    var isQuickBarExpanded by remember { mutableStateOf(true) }
    var quickQuery by remember { mutableStateOf("") }

    val isCurrentUrlFavorite = remember(favoriteUrls, currentUrl) {
        favoriteUrls.any { it.equals(currentUrl.trim(), ignoreCase = true) }
    }

    val allPortals = remember {
        ParaguayanLegalCatalog.bacnPortals + ParaguayanLegalCatalog.csjPortals
    }

    var loadedRootUrl by remember { mutableStateOf(portal.url) }

    DisposableEffect(Unit) {
        onDispose {
            onRegisterLiveExtractor(null)
            try {
                webViewRef?.stopLoading()
                webViewRef?.destroy()
            } catch (_: Exception) {
            }
            webViewRef = null
        }
    }

    DisposableEffect(webViewRef, currentUrl, currentTitle) {
        onRegisterLiveExtractor { callback ->
            val wv = webViewRef
            if (wv == null) {
                callback(currentUrl, currentTitle, lastExtractedContent.orEmpty())
            } else {
                wv.evaluateJavascript(PAGE_TEXT_EXTRACTION_JS) { rawJson ->
                    val extracted = parseJsStringResult(rawJson).ifBlank { lastExtractedContent.orEmpty() }
                    if (extracted.isNotBlank()) lastExtractedContent = extracted
                    val liveUrl = wv.url ?: currentUrl
                    val liveTitle = wv.title?.takeIf { it.isNotBlank() } ?: currentTitle
                    callback(liveUrl, liveTitle, extracted)
                }
            }
        }
        onDispose { }
    }

    fun dispatchPageAnalysis(question: String) {
        val cleanQuestion = question.trim()
        if (cleanQuestion.isBlank()) return
        val wv = webViewRef
        if (wv == null) {
            onAskQuickAi(cleanQuestion, currentTitle, currentUrl, lastExtractedContent)
            return
        }
        isExtractingPage = true
        wv.evaluateJavascript(PAGE_TEXT_EXTRACTION_JS) { rawJson ->
            isExtractingPage = false
            val extracted = parseJsStringResult(rawJson)
            if (extracted.isNotBlank()) {
                lastExtractedContent = extracted
            }
            val liveUrl = wv.url ?: currentUrl
            val liveTitle = wv.title?.takeIf { it.isNotBlank() } ?: currentTitle
            onSnapshotUpdated(liveUrl, liveTitle, extracted.ifBlank { lastExtractedContent.orEmpty() })
            onAskQuickAi(
                cleanQuestion,
                liveTitle,
                liveUrl,
                extracted.ifBlank { lastExtractedContent }
            )
        }
    }

    BackHandler(enabled = !isMinimized) {
        val wv = webViewRef
        if (wv != null && wv.canGoBack()) {
            wv.goBack()
        } else {
            onClose()
        }
    }

    Surface(
        color = MaterialTheme.colorScheme.background,
        modifier = if (isMinimized) {
            Modifier.size(0.dp)
        } else {
            Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .imePadding()
        }
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top Navigation & Portal Switcher Header
            Surface(
                color = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                tonalElevation = 4.dp
            ) {
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 6.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = onClose,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("portal_close_button")
                        ) {
                            Icon(Icons.Filled.Close, contentDescription = "Cerrar navegador")
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = currentTitle,
                                style = MaterialTheme.typography.titleSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Filled.Lock,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(12.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = currentUrl,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        IconButton(
                            onClick = {
                                onToggleFavorite(
                                    currentTitle,
                                    currentUrl,
                                    portal.badge,
                                    if (currentUrl.contains("bacn", ignoreCase = true)) "BACN" else "CSJ / PJ"
                                )
                            },
                            modifier = Modifier
                                .size(44.dp)
                                .testTag("webview_favorite_button")
                        ) {
                            Icon(
                                imageVector = if (isCurrentUrlFavorite) Icons.Filled.Star else Icons.Outlined.StarBorder,
                                contentDescription = if (isCurrentUrlFavorite) "Quitar de favoritos" else "Guardar como favorito",
                                tint = if (isCurrentUrlFavorite) androidx.compose.ui.graphics.Color(0xFFFBBF24) else MaterialTheme.colorScheme.onPrimary
                            )
                        }
                        IconButton(
                            onClick = onMinimize,
                            modifier = Modifier
                                .size(44.dp)
                                .testTag("webview_minimize_button")
                        ) {
                            Icon(
                                Icons.Filled.Minimize,
                                contentDescription = "Minimizar WebView"
                            )
                        }
                        IconButton(
                            onClick = { webViewRef?.goBack() },
                            enabled = canGoBack,
                            modifier = Modifier
                                .size(40.dp)
                                .testTag("webview_back_button")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Atrás")
                        }
                        IconButton(
                            onClick = { webViewRef?.goForward() },
                            enabled = canGoForward,
                            modifier = Modifier
                                .size(40.dp)
                                .testTag("webview_forward_button")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Adelante")
                        }
                        IconButton(
                            onClick = {
                                loadError = null
                                webViewRef?.reload()
                            },
                            modifier = Modifier
                                .size(40.dp)
                                .testTag("webview_reload_button")
                        ) {
                            Icon(Icons.Filled.Refresh, contentDescription = "Recargar")
                        }
                        IconButton(
                            onClick = {
                                try {
                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(currentUrl)))
                                } catch (_: Exception) {
                                }
                            },
                            modifier = Modifier
                                .size(40.dp)
                                .testTag("webview_external_button")
                        ) {
                            Icon(
                                Icons.AutoMirrored.Filled.OpenInNew,
                                contentDescription = "Abrir en navegador externo"
                            )
                        }
                    }

                    // Quick BACN & CSJ Portal Switcher
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(allPortals, key = { it.id }) { item ->
                            val isSelected = item.id == portal.id
                            FilterChip(
                                selected = isSelected,
                                onClick = {
                                    if (!isSelected) {
                                        onSwitchPortal(item)
                                        webViewRef?.loadUrl(item.url)
                                    }
                                },
                                label = {
                                    Text(
                                        text = item.title.replace(" (BACN)", "").replace(" CSJ", ""),
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.secondary,
                                    selectedLabelColor = MaterialTheme.colorScheme.onSecondary,
                                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                                    labelColor = MaterialTheme.colorScheme.onPrimaryContainer
                                ),
                                border = null,
                                modifier = Modifier.testTag("portal_switcher_${item.id}")
                            )
                        }
                    }

                    if (pageProgress in 1..99) {
                        LinearProgressIndicator(
                            progress = { pageProgress / 100f },
                            color = MaterialTheme.colorScheme.secondary,
                            trackColor = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            // WebView Content Area
            Box(modifier = Modifier.weight(1f)) {
                AndroidView(
                    modifier = Modifier.fillMaxSize(),
                    factory = { ctx ->
                        WebView(ctx).apply {
                            layoutParams = ViewGroup.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                ViewGroup.LayoutParams.MATCH_PARENT
                            )
                            settings.javaScriptEnabled = true
                            settings.domStorageEnabled = true
                            settings.loadWithOverviewMode = true
                            settings.useWideViewPort = true
                            settings.builtInZoomControls = true
                            settings.displayZoomControls = false

                            webViewClient = object : WebViewClient() {
                                override fun shouldOverrideUrlLoading(
                                    view: WebView?,
                                    request: WebResourceRequest?
                                ): Boolean {
                                    val url = request?.url?.toString() ?: return false
                                    return if (url.startsWith("http://") || url.startsWith("https://")) {
                                        false
                                    } else {
                                        try {
                                            ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                                        } catch (_: Exception) {
                                        }
                                        true
                                    }
                                }

                                override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                                    loadError = null
                                    if (url != null) currentUrl = url
                                    canGoBack = view?.canGoBack() == true
                                    canGoForward = view?.canGoForward() == true
                                }

                                override fun onPageFinished(view: WebView?, url: String?) {
                                    if (url != null) currentUrl = url
                                    val pageTitle = view?.title?.takeIf { it.isNotBlank() } ?: currentTitle
                                    currentTitle = pageTitle
                                    canGoBack = view?.canGoBack() == true
                                    canGoForward = view?.canGoForward() == true
                                    view?.evaluateJavascript(PAGE_TEXT_EXTRACTION_JS) { rawJson ->
                                        val extracted = parseJsStringResult(rawJson)
                                        if (extracted.isNotBlank()) {
                                            lastExtractedContent = extracted
                                        }
                                        onSnapshotUpdated(url ?: currentUrl, pageTitle, extracted)
                                    }
                                }

                                override fun onReceivedError(
                                    view: WebView?,
                                    request: WebResourceRequest?,
                                    error: WebResourceError?
                                ) {
                                    if (request?.isForMainFrame == true) {
                                        loadError = error?.description?.toString()
                                            ?: "No se pudo cargar el portal oficial."
                                    }
                                }
                            }
                            webChromeClient = object : WebChromeClient() {
                                override fun onProgressChanged(view: WebView?, newProgress: Int) {
                                    pageProgress = newProgress
                                }

                                override fun onReceivedTitle(view: WebView?, title: String?) {
                                    if (!title.isNullOrBlank()) {
                                        currentTitle = title
                                    }
                                }
                            }
                            loadUrl(portal.url)
                            loadedRootUrl = portal.url
                            webViewRef = this
                        }
                    },
                    update = { view ->
                        webViewRef = view
                        if (loadedRootUrl != portal.url) {
                            loadedRootUrl = portal.url
                            loadError = null
                            view.loadUrl(portal.url)
                        }
                    }
                )

                if (loadError != null) {
                    Surface(
                        color = MaterialTheme.colorScheme.background,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.WifiOff,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(48.dp)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "Error al conectar con el portal",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = loadError ?: "",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Button(
                                    onClick = {
                                        loadError = null
                                        webViewRef?.reload()
                                    }
                                ) {
                                    Text("Reintentar")
                                }
                                OutlinedButton(
                                    onClick = {
                                        try {
                                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(currentUrl)))
                                        } catch (_: Exception) {
                                        }
                                    }
                                ) {
                                    Text("Abrir fuera")
                                }
                            }
                        }
                    }
                }
            }

            // Integrated "Consulta Rápida con IA" Bar
            Surface(
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 8.dp,
                shadowElevation = 6.dp,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .testTag("consulta_rapida_ia_bar")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { isQuickBarExpanded = !isQuickBarExpanded },
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AutoAwesome,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = "Consulta Rápida con IA",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "Analiza el texto visible de la página actual",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Icon(
                            imageVector = if (isQuickBarExpanded) Icons.Filled.ExpandMore else Icons.Filled.ExpandLess,
                            contentDescription = "Alternar Consulta Rápida con IA"
                        )
                    }

                    AnimatedVisibility(visible = isQuickBarExpanded) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            // One-tap Page Analysis Chips
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                item(key = "chip_summarize_in_chat") {
                                    AssistChip(
                                        onClick = onSummarizeInChat,
                                        label = { Text("Resumir en Chat IA", style = MaterialTheme.typography.labelSmall) },
                                        leadingIcon = {
                                            Icon(
                                                imageVector = Icons.Filled.AutoAwesome,
                                                contentDescription = null,
                                                modifier = Modifier.size(14.dp)
                                            )
                                        },
                                        colors = AssistChipDefaults.assistChipColors(
                                            containerColor = MaterialTheme.colorScheme.primary,
                                            labelColor = MaterialTheme.colorScheme.onPrimary,
                                            leadingIconContentColor = MaterialTheme.colorScheme.onPrimary
                                        ),
                                        modifier = Modifier.testTag("quick_chip_resumir_en_chat")
                                    )
                                }
                                val quickActions = listOf(
                                    "Resumir página" to "Resume los puntos jurídicos más importantes de esta página actual.",
                                    "Explicar artículos" to "Explica en lenguaje claro las disposiciones o artículos visibles en esta página.",
                                    "Requisitos y plazos" to "Identifica requisitos, tasas o plazos mencionados en esta página."
                                )
                                items(quickActions) { (chipLabel, chipPrompt) ->
                                    AssistChip(
                                        onClick = { dispatchPageAnalysis(chipPrompt) },
                                        label = { Text(chipLabel, style = MaterialTheme.typography.labelSmall) },
                                        leadingIcon = {
                                            Icon(
                                                imageVector = Icons.Filled.AutoAwesome,
                                                contentDescription = null,
                                                modifier = Modifier.size(14.dp)
                                            )
                                        },
                                        colors = AssistChipDefaults.assistChipColors(
                                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                            labelColor = MaterialTheme.colorScheme.onSecondaryContainer
                                        ),
                                        modifier = Modifier.testTag("quick_chip_${chipLabel.lowercase().replace(" ", "_")}")
                                    )
                                }
                            }

                            when {
                                isExtractingPage || quickAiState is QuickAiState.Loading -> {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(vertical = 4.dp)
                                    ) {
                                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = if (isExtractingPage) {
                                                "Leyendo contenido de la página actual..."
                                            } else {
                                                "Analizando contenido con Gemini..."
                                            },
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                    }
                                }
                                quickAiState is QuickAiState.Streaming -> {
                                    Surface(
                                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(max = 170.dp)
                                    ) {
                                        Text(
                                            text = quickAiState.partialAnswer,
                                            style = MaterialTheme.typography.bodySmall,
                                            modifier = Modifier
                                                .verticalScroll(rememberScrollState())
                                                .padding(10.dp)
                                        )
                                    }
                                }
                                quickAiState is QuickAiState.Success -> {
                                    Surface(
                                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(modifier = Modifier.padding(10.dp)) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .heightIn(max = 170.dp)
                                                    .verticalScroll(rememberScrollState())
                                            ) {
                                                Text(
                                                    text = quickAiState.answer,
                                                    style = MaterialTheme.typography.bodySmall
                                                )
                                            }
                                            Spacer(modifier = Modifier.height(6.dp))
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                TextButton(
                                                    onClick = {
                                                        onSaveQuickAnswerAsNote(
                                                            quickAiState.answer,
                                                            quickAiState.portalUrl
                                                        )
                                                    },
                                                    modifier = Modifier.testTag("quick_ai_save_note")
                                                ) {
                                                    Icon(
                                                        Icons.Filled.BookmarkAdd,
                                                        contentDescription = null,
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                    Text("Guardar nota")
                                                }
                                                Row {
                                                    TextButton(onClick = onResetQuickAi) {
                                                        Text("Limpiar")
                                                    }
                                                    Button(
                                                        onClick = {
                                                            onPromoteToChat(
                                                                quickAiState.question,
                                                                currentUrl,
                                                                lastExtractedContent
                                                            )
                                                        },
                                                        colors = ButtonDefaults.buttonColors(
                                                            containerColor = MaterialTheme.colorScheme.primary
                                                        ),
                                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                                        modifier = Modifier.testTag("quick_ai_promote_chat")
                                                    ) {
                                                        Text("Seguir en Chat", style = MaterialTheme.typography.labelSmall)
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                                quickAiState is QuickAiState.Error -> {
                                    ErrorNoticeCard(message = quickAiState.message)
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = quickQuery,
                                    onValueChange = { quickQuery = it },
                                    placeholder = {
                                        Text("Consulta rápida sobre el contenido de esta página...")
                                    },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                                    keyboardActions = KeyboardActions(
                                        onSend = {
                                            if (quickQuery.isNotBlank()) {
                                                val q = quickQuery
                                                quickQuery = ""
                                                dispatchPageAnalysis(q)
                                            }
                                        }
                                    ),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("portal_quick_ai_input")
                                )
                                Surface(
                                    shape = CircleShape,
                                    color = if (quickQuery.isNotBlank()) {
                                        MaterialTheme.colorScheme.secondary
                                    } else {
                                        MaterialTheme.colorScheme.surfaceVariant
                                    },
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    IconButton(
                                        onClick = {
                                            if (quickQuery.isNotBlank()) {
                                                val q = quickQuery
                                                quickQuery = ""
                                                dispatchPageAnalysis(q)
                                            }
                                        },
                                        enabled = quickQuery.isNotBlank(),
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .testTag("portal_quick_ai_send")
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.Send,
                                            contentDescription = "Analizar página con IA",
                                            tint = if (quickQuery.isNotBlank()) {
                                                MaterialTheme.colorScheme.onSecondary
                                            } else {
                                                MaterialTheme.colorScheme.onSurfaceVariant
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun parseJsStringResult(raw: String?): String {
    if (raw.isNullOrBlank() || raw == "null") return ""
    return try {
        val parsed = JSONTokener(raw).nextValue()
        (parsed as? String)?.trim().orEmpty()
    } catch (_: Exception) {
        raw.trim().removeSurrounding("\"").trim()
    }
}
