package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CaseRecord
import com.example.data.model.CaseStatus
import com.example.data.model.DeadlineRecord
import com.example.data.model.LegalField
import com.example.data.model.PortalResource
import com.example.data.model.UiState
import com.example.ui.theme.AlertRedBg
import com.example.ui.theme.StatusResolved
import com.example.ui.theme.StatusUrgent
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DespachoScreen(
    selectedSubTab: Int,
    onSelectSubTab: (Int) -> Unit,
    casesState: UiState<List<CaseRecord>>,
    caseSearchQuery: String,
    caseStatusFilter: CaseStatus?,
    selectedCase: CaseRecord?,
    showNewCaseDialog: Boolean,
    onCaseSearchChanged: (String) -> Unit,
    onCaseStatusFilterSelected: (CaseStatus?) -> Unit,
    onSelectCase: (CaseRecord?) -> Unit,
    onOpenNewCaseDialog: () -> Unit,
    onCloseNewCaseDialog: () -> Unit,
    onCreateCase: (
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
    ) -> Unit,
    onDeleteCase: (CaseRecord) -> Unit,
    deadlinesState: UiState<List<DeadlineRecord>>,
    showNewDeadlineDialog: Boolean,
    onOpenNewDeadlineDialog: () -> Unit,
    onCloseNewDeadlineDialog: () -> Unit,
    onCreateDeadline: (
        caseTitle: String,
        title: String,
        description: String,
        businessDays: Int,
        isFatal: Boolean
    ) -> Unit,
    onToggleDeadline: (DeadlineRecord) -> Unit,
    onDeleteDeadline: (DeadlineRecord) -> Unit,
    onOpenPortal: (PortalResource) -> Unit,
    isVaultUnlocked: Boolean = true,
    onOpenSecurity: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        PrimaryTabRow(
            selectedTabIndex = selectedSubTab,
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Tab(
                selected = selectedSubTab == 0,
                onClick = { onSelectSubTab(0) },
                text = { Text("Expedientes", maxLines = 1) },
                modifier = Modifier.testTag("despacho_subtab_cases")
            )
            Tab(
                selected = selectedSubTab == 1,
                onClick = { onSelectSubTab(1) },
                text = { Text("Plazos", maxLines = 1) },
                modifier = Modifier.testTag("despacho_subtab_deadlines")
            )
            Tab(
                selected = selectedSubTab == 2,
                onClick = { onSelectSubTab(2) },
                text = { Text("Portales CSJ", maxLines = 1) },
                modifier = Modifier.testTag("despacho_subtab_csj")
            )
        }

        when (selectedSubTab) {
            0 -> {
                when (casesState) {
                    is UiState.Loading -> Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                    is UiState.Error -> Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        ErrorNoticeCard(message = casesState.message)
                    }
                    is UiState.Success -> {
                        CasesBody(
                            cases = casesState.data,
                            searchQuery = caseSearchQuery,
                            statusFilter = caseStatusFilter,
                            selectedCase = selectedCase,
                            showNewCaseDialog = showNewCaseDialog,
                            isVaultUnlocked = isVaultUnlocked,
                            onOpenSecurity = onOpenSecurity,
                            onSearchChanged = onCaseSearchChanged,
                            onStatusFilterSelected = onCaseStatusFilterSelected,
                            onSelectCase = onSelectCase,
                            onOpenNewCaseDialog = onOpenNewCaseDialog,
                            onCloseNewCaseDialog = onCloseNewCaseDialog,
                            onCreateCase = onCreateCase,
                            onDeleteCase = onDeleteCase
                        )
                    }
                }
            }
            1 -> {
                when (deadlinesState) {
                    is UiState.Loading -> Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                    is UiState.Error -> Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        ErrorNoticeCard(message = deadlinesState.message)
                    }
                    is UiState.Success -> {
                        CalendarBody(
                            deadlines = deadlinesState.data,
                            showNewDeadlineDialog = showNewDeadlineDialog,
                            onOpenNewDeadlineDialog = onOpenNewDeadlineDialog,
                            onCloseNewDeadlineDialog = onCloseNewDeadlineDialog,
                            onCreateDeadline = onCreateDeadline,
                            onToggleDeadline = onToggleDeadline,
                            onDeleteDeadline = onDeleteDeadline
                        )
                    }
                }
            }
            else -> {
                GestionJudicialScreen(onOpenPortal = onOpenPortal)
            }
        }
    }
}

@Composable
private fun CasesBody(
    cases: List<CaseRecord>,
    searchQuery: String,
    statusFilter: CaseStatus?,
    selectedCase: CaseRecord?,
    showNewCaseDialog: Boolean,
    isVaultUnlocked: Boolean,
    onOpenSecurity: () -> Unit,
    onSearchChanged: (String) -> Unit,
    onStatusFilterSelected: (CaseStatus?) -> Unit,
    onSelectCase: (CaseRecord?) -> Unit,
    onOpenNewCaseDialog: () -> Unit,
    onCloseNewCaseDialog: () -> Unit,
    onCreateCase: (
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
    ) -> Unit,
    onDeleteCase: (CaseRecord) -> Unit
) {
    val filteredCases = cases.filter { caseItem ->
        val matchesStatus = statusFilter == null || caseItem.status == statusFilter.name
        val matchesQuery = if (searchQuery.isBlank()) {
            true
        } else {
            caseItem.title.contains(searchQuery, ignoreCase = true) ||
                caseItem.caseNumber.contains(searchQuery, ignoreCase = true) ||
                caseItem.clientName.contains(searchQuery, ignoreCase = true) ||
                caseItem.counterpartyName.contains(searchQuery, ignoreCase = true) ||
                caseItem.court.contains(searchQuery, ignoreCase = true)
        }
        matchesStatus && matchesQuery
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = onOpenNewCaseDialog,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.testTag("add_case_fab")
            ) {
                Icon(Icons.Default.Add, contentDescription = "Nuevo Expediente")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            Surface(
                tonalElevation = 2.dp,
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = onSearchChanged,
                        placeholder = { Text("Buscar expediente por carátula, parte, N°...") },
                        leadingIcon = {
                            Icon(
                                Icons.Default.Search,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                        },
                        trailingIcon = {
                            if (searchQuery.isNotBlank()) {
                                IconButton(onClick = { onSearchChanged("") }) {
                                    Icon(Icons.Default.Close, contentDescription = "Limpiar")
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("case_search_input")
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = statusFilter == null,
                            onClick = { onStatusFilterSelected(null) },
                            label = { Text("Todos (${cases.size})") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                            )
                        )
                        CaseStatus.entries.forEach { status ->
                            val count = cases.count { it.status == status.name }
                            FilterChip(
                                selected = statusFilter == status,
                                onClick = {
                                    onStatusFilterSelected(if (statusFilter == status) null else status)
                                },
                                label = { Text("${status.label} ($count)") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = Color(status.colorHex),
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${filteredCases.size} causas registradas",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Shield,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp),
                        tint = StatusResolved
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Sello SHA-256 & Cloud Sync",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = StatusResolved
                    )
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filteredCases, key = { it.id }) { caseItem ->
                    CaseCard(
                        caseRecord = caseItem,
                        onClick = { onSelectCase(caseItem) }
                    )
                }
                item { Spacer(modifier = Modifier.height(76.dp)) }
            }
        }
    }

    if (selectedCase != null) {
        CaseDetailDialog(
            caseRecord = selectedCase,
            isVaultUnlocked = isVaultUnlocked,
            onOpenSecurity = onOpenSecurity,
            onDismiss = { onSelectCase(null) },
            onDelete = {
                onDeleteCase(selectedCase)
                onSelectCase(null)
            }
        )
    }

    if (showNewCaseDialog) {
        NewCaseDialog(
            onDismiss = onCloseNewCaseDialog,
            onConfirm = onCreateCase
        )
    }
}

@Composable
fun CaseCard(
    caseRecord: CaseRecord,
    onClick: () -> Unit
) {
    val statusEnum = CaseStatus.fromName(caseRecord.status)

    Card(
        onClick = onClick,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(14.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("case_card_${caseRecord.id}")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = caseRecord.caseNumber,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.primary
                )

                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = Color(statusEnum.colorHex).copy(alpha = 0.15f)
                ) {
                    Text(
                        text = statusEnum.label,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(statusEnum.colorHex),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = caseRecord.title,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurface,
                lineHeight = 19.sp
            )

            Spacer(modifier = Modifier.height(6.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Gavel,
                    contentDescription = null,
                    modifier = Modifier.size(13.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "${caseRecord.court} (${caseRecord.secretary})",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = null,
                    modifier = Modifier.size(13.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "${caseRecord.clientName} vs. ${caseRecord.counterpartyName}",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(6.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = null,
                        modifier = Modifier.size(11.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "SHA-256: ${caseRecord.encryptionHash.take(12)}...",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Text(
                    text = "${caseRecord.documentsCount} docs",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun CaseDetailDialog(
    caseRecord: CaseRecord,
    isVaultUnlocked: Boolean = true,
    onOpenSecurity: () -> Unit = {},
    onDismiss: () -> Unit,
    onDelete: () -> Unit
) {
    val statusEnum = CaseStatus.fromName(caseRecord.status)
    val fieldEnum = LegalField.fromName(caseRecord.legalField)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = caseRecord.caseNumber,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        fontSize = 16.sp
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Cerrar")
                    }
                }
                Text(
                    text = caseRecord.title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CaseDetailRow("Juzgado", caseRecord.court)
                CaseDetailRow("Secretaría", caseRecord.secretary)
                CaseDetailRow("Juez / Actuario", caseRecord.judge)
                CaseDetailRow("Cliente", caseRecord.clientName)
                CaseDetailRow("Contraparte", caseRecord.counterpartyName)
                CaseDetailRow("Fuero Jurídico", fieldEnum.displayName)
                CaseDetailRow("Estado Procesal", statusEnum.label)

                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Notas y Observaciones de Secretaría:",
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.primary
                )
                if (!isVaultUnlocked) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = AlertRedBg,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "Bóveda judicial bloqueada. Desbloquea con PIN (demo: 1234) para leer notas confidenciales y sellos SHA-256.",
                                fontSize = 12.sp,
                                color = StatusUrgent
                            )
                            TextButton(onClick = onOpenSecurity) {
                                Text("Desbloquear bóveda ahora")
                            }
                        }
                    }
                } else {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = caseRecord.notes.ifBlank { "Sin notas registradas." },
                            fontSize = 12.sp,
                            modifier = Modifier.padding(8.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Bóveda Criptográfica (E2EE):",
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(8.dp)) {
                            Text(
                                text = "Algoritmo: AES-256 GCM / SHA-256",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "Hash SHA-256: ${caseRecord.encryptionHash}",
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) {
                Text("Cerrar")
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onDelete,
                colors = ButtonDefaults.outlinedButtonColors(contentColor = StatusUrgent)
            ) {
                Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Eliminar")
            }
        }
    )
}

@Composable
private fun CaseDetailRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(end = 8.dp)
        )
        Text(
            text = value,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewCaseDialog(
    onDismiss: () -> Unit,
    onConfirm: (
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
    ) -> Unit
) {
    var caseNumber by remember { mutableStateOf("") }
    var title by remember { mutableStateOf("") }
    var court by remember { mutableStateOf("Juzgado Civil y Comercial del 3er Turno") }
    var secretary by remember { mutableStateOf("Secretaría N° 5") }
    var judge by remember { mutableStateOf("Dr. Alejandro Vera Benítez") }
    var client by remember { mutableStateOf("") }
    var counterparty by remember { mutableStateOf("") }
    var selectedField by remember { mutableStateOf(LegalField.CIVIL_COMERCIAL) }
    var selectedStatus by remember { mutableStateOf(CaseStatus.EN_TRAMITE) }
    var notes by remember { mutableStateOf("") }

    var fieldExpanded by remember { mutableStateOf(false) }
    var statusExpanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Registrar Nuevo Expediente",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = caseNumber,
                    onValueChange = { caseNumber = it },
                    label = { Text("Número y Año (ej: N° 195/2026)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Carátula del Juicio *") },
                    placeholder = { Text("ej: Gómez c/ Empresa S.A. s/ Indemnización") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("new_case_title_input")
                )
                OutlinedTextField(
                    value = client,
                    onValueChange = { client = it },
                    label = { Text("Nombre del Cliente *") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("new_case_client_input")
                )
                OutlinedTextField(
                    value = counterparty,
                    onValueChange = { counterparty = it },
                    label = { Text("Contraparte / Demandado") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                ExposedDropdownMenuBox(
                    expanded = fieldExpanded,
                    onExpandedChange = { fieldExpanded = !fieldExpanded }
                ) {
                    OutlinedTextField(
                        value = selectedField.displayName,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Fuero Jurídico") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = fieldExpanded) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                    )
                    ExposedDropdownMenu(
                        expanded = fieldExpanded,
                        onDismissRequest = { fieldExpanded = false }
                    ) {
                        LegalField.entries.forEach { field ->
                            DropdownMenuItem(
                                text = { Text(field.displayName) },
                                onClick = {
                                    selectedField = field
                                    fieldExpanded = false
                                }
                            )
                        }
                    }
                }

                ExposedDropdownMenuBox(
                    expanded = statusExpanded,
                    onExpandedChange = { statusExpanded = !statusExpanded }
                ) {
                    OutlinedTextField(
                        value = selectedStatus.label,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Estado Procesal") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = statusExpanded) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                    )
                    ExposedDropdownMenu(
                        expanded = statusExpanded,
                        onDismissRequest = { statusExpanded = false }
                    ) {
                        CaseStatus.entries.forEach { st ->
                            DropdownMenuItem(
                                text = { Text(st.label) },
                                onClick = {
                                    selectedStatus = st
                                    statusExpanded = false
                                }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = court,
                    onValueChange = { court = it },
                    label = { Text("Juzgado / Circunscripción") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = secretary,
                    onValueChange = { secretary = it },
                    label = { Text("Secretaría") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = judge,
                    onValueChange = { judge = it },
                    label = { Text("Juez / Actuario") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Notas de Estado y Plazos") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank() && client.isNotBlank()) {
                        onConfirm(
                            caseNumber,
                            title,
                            court,
                            secretary,
                            judge,
                            client,
                            counterparty,
                            selectedField,
                            selectedStatus,
                            notes
                        )
                    }
                },
                enabled = title.isNotBlank() && client.isNotBlank(),
                modifier = Modifier.testTag("save_new_case_button")
            ) {
                Text("Guardar Expediente")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}

@Composable
private fun CalendarBody(
    deadlines: List<DeadlineRecord>,
    showNewDeadlineDialog: Boolean,
    onOpenNewDeadlineDialog: () -> Unit,
    onCloseNewDeadlineDialog: () -> Unit,
    onCreateDeadline: (
        caseTitle: String,
        title: String,
        description: String,
        businessDays: Int,
        isFatal: Boolean
    ) -> Unit,
    onToggleDeadline: (DeadlineRecord) -> Unit,
    onDeleteDeadline: (DeadlineRecord) -> Unit
) {
    val pendingDeadlines = deadlines.filter { !it.completed }
    val completedDeadlines = deadlines.filter { it.completed }
    val urgentDeadlines = pendingDeadlines.filter { it.businessDaysRemaining <= 3 }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = onOpenNewDeadlineDialog,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.testTag("add_deadline_fab")
            ) {
                Icon(Icons.Default.Add, contentDescription = "Agendar Plazo")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            Surface(
                tonalElevation = 2.dp,
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.CalendarToday,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Agenda de Plazos Procesales",
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Text(
                        text = "Cómputo en Días Hábiles Judiciales conforme al Art. 145 del C.P.C. Paraguayo (excluye sábados, domingos, feriados y asuetos de la CSJ).",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 4.dp),
                        lineHeight = 16.sp
                    )
                }
            }

            if (urgentDeadlines.isNotEmpty()) {
                Surface(
                    color = StatusUrgent.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = null,
                            tint = StatusUrgent,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "¡Alerta de Términos Críticos!",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = StatusUrgent
                            )
                            Text(
                                text = "Tiene ${urgentDeadlines.size} plazo(s) fatales que vencen en 3 días hábiles o menos.",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    Text(
                        text = "Plazos Activos (${pendingDeadlines.size})",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }

                items(pendingDeadlines, key = { it.id }) { deadline ->
                    DeadlineCard(
                        deadline = deadline,
                        onToggle = { onToggleDeadline(deadline) },
                        onDelete = { onDeleteDeadline(deadline) }
                    )
                }

                if (completedDeadlines.isNotEmpty()) {
                    item {
                        Text(
                            text = "Plazos Cumplidos (${completedDeadlines.size})",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 16.dp)
                        )
                    }

                    items(completedDeadlines, key = { it.id }) { deadline ->
                        DeadlineCard(
                            deadline = deadline,
                            onToggle = { onToggleDeadline(deadline) },
                            onDelete = { onDeleteDeadline(deadline) }
                        )
                    }
                }

                item { Spacer(modifier = Modifier.height(76.dp)) }
            }
        }
    }

    if (showNewDeadlineDialog) {
        NewDeadlineDialog(
            onDismiss = onCloseNewDeadlineDialog,
            onConfirm = onCreateDeadline
        )
    }
}

@Composable
fun DeadlineCard(
    deadline: DeadlineRecord,
    onToggle: () -> Unit,
    onDelete: () -> Unit
) {
    val isUrgent = !deadline.completed && deadline.businessDaysRemaining <= 3
    val dateStr = remember(deadline.dueDateMillis) {
        SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date(deadline.dueDateMillis))
    }

    Card(
        colors = CardDefaults.cardColors(
            containerColor = when {
                deadline.completed -> MaterialTheme.colorScheme.surface.copy(alpha = 0.6f)
                isUrgent -> AlertRedBg
                else -> MaterialTheme.colorScheme.surface
            }
        ),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = if (deadline.completed) 0.dp else 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("deadline_card_${deadline.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onToggle) {
                Icon(
                    imageVector = if (deadline.completed) {
                        Icons.Default.CheckCircle
                    } else {
                        Icons.Default.RadioButtonUnchecked
                    },
                    contentDescription = "Marcar Cumplido",
                    tint = when {
                        deadline.completed -> StatusResolved
                        isUrgent -> StatusUrgent
                        else -> MaterialTheme.colorScheme.primary
                    }
                )
            }

            Spacer(modifier = Modifier.width(6.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = deadline.title,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = if (deadline.completed) {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        } else if (isUrgent) {
                            Color(0xFF111827)
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        },
                        modifier = Modifier.weight(1f)
                    )

                    if (!deadline.completed) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = if (isUrgent) StatusUrgent else MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Text(
                                text = "${deadline.businessDaysRemaining} días hábiles",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isUrgent) Color.White else MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }

                Text(
                    text = "Causa: ${deadline.caseTitle}",
                    fontSize = 11.sp,
                    color = if (isUrgent) Color(0xFF1E3E62) else MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Medium
                )

                if (deadline.description.isNotBlank()) {
                    Text(
                        text = deadline.description,
                        fontSize = 11.sp,
                        color = if (isUrgent) Color(0xFF475569) else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }

                Row(
                    modifier = Modifier.padding(top = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Alarm,
                        contentDescription = null,
                        modifier = Modifier.size(12.dp),
                        tint = if (isUrgent) StatusUrgent else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Vence: $dateStr • ${if (deadline.fatal) "Plazo Perentorio (Fatal)" else "Plazo Ordinario"}",
                        fontSize = 10.sp,
                        color = if (isUrgent) StatusUrgent else MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = if (isUrgent) FontWeight.Bold else FontWeight.Normal
                    )
                }
            }

            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Eliminar plazo",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
fun NewDeadlineDialog(
    onDismiss: () -> Unit,
    onConfirm: (
        caseTitle: String,
        title: String,
        description: String,
        businessDays: Int,
        isFatal: Boolean
    ) -> Unit
) {
    var caseTitle by remember { mutableStateOf("") }
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var businessDaysText by remember { mutableStateOf("5") }
    var isFatal by remember { mutableStateOf(true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Agendar Plazo Judicial (C.P.C.)",
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Actuación / Plazo *") },
                    placeholder = { Text("ej: Contestar traslado de demanda") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("new_deadline_title_input")
                )

                OutlinedTextField(
                    value = caseTitle,
                    onValueChange = { caseTitle = it },
                    label = { Text("Carátula o N° de Causa") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = businessDaysText,
                    onValueChange = { businessDaysText = it },
                    label = { Text("Días Hábiles Judiciales *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Fundamento o Instrucciones") },
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Plazo Fatal / Perentorio", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Text(
                            "Caduca de pleno derecho (Art. 145 CPC)",
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(checked = isFatal, onCheckedChange = { isFatal = it })
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val days = businessDaysText.toIntOrNull() ?: 5
                    if (title.isNotBlank()) {
                        onConfirm(caseTitle, title, description, days, isFatal)
                    }
                },
                enabled = title.isNotBlank(),
                modifier = Modifier.testTag("save_new_deadline_button")
            ) {
                Text("Agendar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}
