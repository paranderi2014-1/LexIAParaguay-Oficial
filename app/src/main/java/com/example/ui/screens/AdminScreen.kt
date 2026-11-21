package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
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
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.AdminConfig
import com.example.data.model.AppGlobalConfig
import com.example.data.model.AppRole
import com.example.data.model.CaseRecord
import com.example.data.model.DeadlineRecord
import com.example.data.model.OfficialNotice
import com.example.data.model.UiState
import com.example.data.model.UserAccountProfile

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminScreen(
    noticesState: UiState<List<OfficialNotice>>,
    userAccountsState: UiState<List<UserAccountProfile>>,
    appGlobalConfig: AppGlobalConfig,
    casesState: UiState<List<CaseRecord>>,
    deadlinesState: UiState<List<DeadlineRecord>>,
    conversationsCount: Int,
    notesCount: Int,
    onSaveNotice: (
        noticeId: String?,
        title: String,
        body: String,
        sourceLabel: String,
        targetUrl: String?,
        published: Boolean
    ) -> Unit,
    onDeleteNotice: (String) -> Unit,
    onUpdateUserAccountRole: (account: UserAccountProfile, role: AppRole, active: Boolean) -> Unit,
    onSaveAppGlobalConfig: (
        welcomeHeadline: String,
        bacnBaseUrl: String,
        supportEmail: String,
        maintenanceNotice: String
    ) -> Unit,
    onOpenDespachoCases: () -> Unit
) {
    var selectedSubTab by rememberSaveable { mutableIntStateOf(0) }
    var editingNotice by remember { mutableStateOf<OfficialNotice?>(null) }
    var showCreateDialog by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize()) {
        PrimaryTabRow(
            selectedTabIndex = selectedSubTab,
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Tab(
                selected = selectedSubTab == 0,
                onClick = { selectedSubTab = 0 },
                text = { Text("Contenido", maxLines = 1) },
                modifier = Modifier.testTag("admin_subtab_content")
            )
            Tab(
                selected = selectedSubTab == 1,
                onClick = { selectedSubTab = 1 },
                text = { Text("Usuarios", maxLines = 1) },
                modifier = Modifier.testTag("admin_subtab_users")
            )
            Tab(
                selected = selectedSubTab == 2,
                onClick = { selectedSubTab = 2 },
                text = { Text("Casos y Config", maxLines = 1) },
                modifier = Modifier.testTag("admin_subtab_config")
            )
        }

        when (selectedSubTab) {
            0 -> AdminContentSubTab(
                noticesState = noticesState,
                conversationsCount = conversationsCount,
                notesCount = notesCount,
                onNewNotice = { showCreateDialog = true },
                onEditNotice = { editingNotice = it },
                onDeleteNotice = onDeleteNotice
            )
            1 -> AdminUsersSubTab(
                userAccountsState = userAccountsState,
                onUpdateUserAccountRole = onUpdateUserAccountRole
            )
            else -> AdminCasesAndConfigSubTab(
                appGlobalConfig = appGlobalConfig,
                casesState = casesState,
                deadlinesState = deadlinesState,
                onSaveAppGlobalConfig = onSaveAppGlobalConfig,
                onOpenDespachoCases = onOpenDespachoCases
            )
        }
    }

    if (showCreateDialog || editingNotice != null) {
        NoticeEditorDialog(
            initialNotice = editingNotice,
            onDismiss = {
                showCreateDialog = false
                editingNotice = null
            },
            onConfirm = { title, body, sourceLabel, targetUrl, published ->
                onSaveNotice(editingNotice?.id, title, body, sourceLabel, targetUrl, published)
                showCreateDialog = false
                editingNotice = null
            }
        )
    }
}

@Composable
private fun AdminContentSubTab(
    noticesState: UiState<List<OfficialNotice>>,
    conversationsCount: Int,
    notesCount: Int,
    onNewNotice: () -> Unit,
    onEditNotice: (OfficialNotice) -> Unit,
    onDeleteNotice: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.22f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AdminPanelSettings,
                            contentDescription = "Administrador",
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.VerifiedUser,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "ADMINISTRADOR PRINCIPAL",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = AdminConfig.ADMIN_NAME,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = AdminConfig.ADMIN_EMAIL,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                        )
                    }
                }
            }
        }

        item {
            val noticesCount = (noticesState as? UiState.Success)?.data?.size ?: 0
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AdminMetricCard(
                    label = "Avisos",
                    value = noticesCount.toString(),
                    modifier = Modifier.weight(1f)
                )
                AdminMetricCard(
                    label = "Consultas",
                    value = conversationsCount.toString(),
                    modifier = Modifier.weight(1f)
                )
                AdminMetricCard(
                    label = "Notas",
                    value = notesCount.toString(),
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Comunicados y Avisos Oficiales",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "Crea y modifica contenido visible en el Inicio de los usuarios.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = onNewNotice,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.secondary,
                        contentColor = MaterialTheme.colorScheme.onSecondary
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("admin_new_notice_button")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Publicar")
                }
            }
        }

        when (noticesState) {
            is UiState.Loading -> {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }
            }
            is UiState.Error -> {
                item { ErrorNoticeCard(message = noticesState.message) }
            }
            is UiState.Success -> {
                if (noticesState.data.isEmpty()) {
                    item {
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "Aún no hay comunicados publicados",
                                    style = MaterialTheme.typography.titleSmall
                                )
                                Text(
                                    text = "Toca \"Publicar\" para difundir acordadas de la CSJ, leyes nuevas del BACN o novedades institucionales.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                } else {
                    items(noticesState.data, key = { "admin_notice_${it.id}" }) { notice ->
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("admin_notice_card_${notice.id}")
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        AssistChip(
                                            onClick = {},
                                            label = { Text(notice.sourceLabel) },
                                            leadingIcon = {
                                                Icon(
                                                    Icons.Filled.Campaign,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                            },
                                            colors = AssistChipDefaults.assistChipColors(
                                                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                                labelColor = MaterialTheme.colorScheme.onSecondaryContainer
                                            )
                                        )
                                        Surface(
                                            color = if (notice.published) {
                                                MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                                            } else {
                                                MaterialTheme.colorScheme.surfaceVariant
                                            },
                                            shape = RoundedCornerShape(8.dp)
                                        ) {
                                            Text(
                                                text = if (notice.published) "Publicado" else "Borrador",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (notice.published) {
                                                    MaterialTheme.colorScheme.primary
                                                } else {
                                                    MaterialTheme.colorScheme.onSurfaceVariant
                                                },
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                            )
                                        }
                                    }

                                    Row {
                                        IconButton(
                                            onClick = { onEditNotice(notice) },
                                            modifier = Modifier.size(48.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Edit,
                                                contentDescription = "Editar aviso",
                                                tint = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                        IconButton(
                                            onClick = { onDeleteNotice(notice.id) },
                                            modifier = Modifier.size(48.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.DeleteOutline,
                                                contentDescription = "Eliminar aviso",
                                                tint = MaterialTheme.colorScheme.error
                                            )
                                        }
                                    }
                                }
                                Text(text = notice.title, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    text = notice.body,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 3,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminUsersSubTab(
    userAccountsState: UiState<List<UserAccountProfile>>,
    onUpdateUserAccountRole: (account: UserAccountProfile, role: AppRole, active: Boolean) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "Gestión de Usuarios y Roles",
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = "Administra las cuentas registradas, asigna roles (Administrador, Abogado, Ciudadano) o habilita accesos.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        when (userAccountsState) {
            is UiState.Loading -> {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }
            }
            is UiState.Error -> {
                item { ErrorNoticeCard(message = userAccountsState.message) }
            }
            is UiState.Success -> {
                val accounts = userAccountsState.data
                if (accounts.isEmpty()) {
                    item {
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Los usuarios autenticados con Google aparecerán aquí automáticamente.",
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                } else {
                    items(accounts, key = { it.userId.ifBlank { it.id } }) { account ->
                        val currentRole = AppRole.fromRaw(account.role)
                        val isPrimaryAdmin = account.email.equals(AdminConfig.ADMIN_EMAIL, ignoreCase = true)
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Person,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = account.displayName.ifBlank { "Usuario" },
                                                style = MaterialTheme.typography.titleSmall,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = account.email,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                    Switch(
                                        checked = account.active,
                                        enabled = !isPrimaryAdmin,
                                        onCheckedChange = { checked ->
                                            onUpdateUserAccountRole(account, currentRole, checked)
                                        }
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    AppRole.entries.forEach { roleOption ->
                                        FilterChip(
                                            selected = currentRole == roleOption,
                                            enabled = !isPrimaryAdmin,
                                            onClick = {
                                                onUpdateUserAccountRole(account, roleOption, account.active)
                                            },
                                            label = {
                                                Text(
                                                    text = when (roleOption) {
                                                        AppRole.ADMIN -> "Admin"
                                                        AppRole.ABOGADO -> "Abogado"
                                                        AppRole.CIUDADANO -> "Ciudadano"
                                                    },
                                                    style = MaterialTheme.typography.labelSmall
                                                )
                                            },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                            )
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

@Composable
private fun AdminCasesAndConfigSubTab(
    appGlobalConfig: AppGlobalConfig,
    casesState: UiState<List<CaseRecord>>,
    deadlinesState: UiState<List<DeadlineRecord>>,
    onSaveAppGlobalConfig: (
        welcomeHeadline: String,
        bacnBaseUrl: String,
        supportEmail: String,
        maintenanceNotice: String
    ) -> Unit,
    onOpenDespachoCases: () -> Unit
) {
    var headline by remember { mutableStateOf(appGlobalConfig.welcomeHeadline) }
    var bacnUrl by remember { mutableStateOf(appGlobalConfig.bacnBaseUrl) }
    var supportEmail by remember { mutableStateOf(appGlobalConfig.supportEmail) }
    var maintenanceNotice by remember { mutableStateOf(appGlobalConfig.maintenanceNotice) }

    LaunchedEffect(appGlobalConfig) {
        headline = appGlobalConfig.welcomeHeadline
        bacnUrl = appGlobalConfig.bacnBaseUrl
        supportEmail = appGlobalConfig.supportEmail
        maintenanceNotice = appGlobalConfig.maintenanceNotice
    }

    val cases = (casesState as? UiState.Success)?.data.orEmpty()
    val deadlines = (deadlinesState as? UiState.Success)?.data.orEmpty()
    val urgentCount = deadlines.count { !it.completed && it.businessDaysRemaining <= 3 }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Folder, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = "Supervisión de Casos y Plazos", style = MaterialTheme.typography.titleMedium)
                    }
                    Text(
                        text = "${cases.size} expedientes activos • ${deadlines.size} plazos agendados ($urgentCount urgentes <= 3 días).",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedButton(onClick = onOpenDespachoCases) {
                        Text("Ir a gestionar expedientes y plazos")
                    }
                }
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Settings, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = "Configuración Global de la App", style = MaterialTheme.typography.titleMedium)
                    }
                    OutlinedTextField(
                        value = headline,
                        onValueChange = { headline = it.take(240) },
                        label = { Text("Título institucional de bienvenida") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_config_headline")
                    )
                    OutlinedTextField(
                        value = bacnUrl,
                        onValueChange = { bacnUrl = it.take(500) },
                        label = { Text("URL base oficial BACN") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = supportEmail,
                        onValueChange = { supportEmail = it.take(160) },
                        label = { Text("Correo de soporte") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = maintenanceNotice,
                        onValueChange = { maintenanceNotice = it.take(500) },
                        label = { Text("Banner informativo global (opcional)") },
                        placeholder = { Text("Ej: Actualización de tasas judiciales CSJ 2026") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = {
                            onSaveAppGlobalConfig(headline, bacnUrl, supportEmail, maintenanceNotice)
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("admin_save_config_button")
                    ) {
                        Text("Guardar configuración")
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminMetricCard(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun NoticeEditorDialog(
    initialNotice: OfficialNotice?,
    onDismiss: () -> Unit,
    onConfirm: (
        title: String,
        body: String,
        sourceLabel: String,
        targetUrl: String?,
        published: Boolean
    ) -> Unit
) {
    var title by remember { mutableStateOf(initialNotice?.title ?: "") }
    var sourceLabel by remember { mutableStateOf(initialNotice?.sourceLabel ?: "CSJ / BACN") }
    var targetUrl by remember { mutableStateOf(initialNotice?.targetUrl ?: "") }
    var body by remember { mutableStateOf(initialNotice?.body ?: "") }
    var published by remember { mutableStateOf(initialNotice?.published ?: true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(if (initialNotice == null) "Publicar aviso oficial" else "Editar aviso oficial")
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it.take(160) },
                    label = { Text("Título del aviso") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_notice_title_input")
                )
                OutlinedTextField(
                    value = sourceLabel,
                    onValueChange = { sourceLabel = it.take(80) },
                    label = { Text("Fuente (ej. CSJ, BACN)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = targetUrl,
                    onValueChange = { targetUrl = it.take(500) },
                    label = { Text("Enlace oficial opcional (https://...)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = body,
                    onValueChange = { body = it.take(2000) },
                    label = { Text("Detalle del comunicado") },
                    minLines = 3,
                    maxLines = 6,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_notice_body_input")
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Visible para todos los usuarios",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Switch(
                        checked = published,
                        onCheckedChange = { published = it }
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onConfirm(
                        title,
                        body,
                        sourceLabel,
                        targetUrl.trim().ifBlank { null },
                        published
                    )
                },
                enabled = title.isNotBlank() && body.isNotBlank(),
                modifier = Modifier.testTag("admin_notice_save_button")
            ) {
                Text("Guardar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}
