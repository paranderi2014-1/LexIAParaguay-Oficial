package com.example.ui.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.LegalMarco

/**
 * Lector del Marco Legal Integral de LexIAParaguay: Política de Privacidad,
 * Aviso Legal de IA y Términos y Condiciones de Uso.
 */
@Composable
fun LegalMarcoDialog(
    initialDocumentId: String = LegalMarco.PRIVACY_ID,
    onDismiss: () -> Unit
) {
    var selectedId by remember(initialDocumentId) { mutableStateOf(initialDocumentId) }
    val document = LegalMarco.document(selectedId)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "Marco Legal Integral",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "LexIAParaguay · Actualizado el ${LegalMarco.LAST_UPDATED}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .testTag("legal_marco_dialog"),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    LegalMarco.documents.forEach { doc ->
                        FilterChip(
                            selected = doc.id == selectedId,
                            onClick = { selectedId = doc.id },
                            label = { Text(text = doc.title, fontSize = 11.sp) }
                        )
                    }
                }
                Text(
                    text = document.summary,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = document.body,
                    style = MaterialTheme.typography.bodySmall
                )
                Text(
                    text = "Titular: ${LegalMarco.holderSummary}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) {
                Text("Entendido")
            }
        }
    )
}
