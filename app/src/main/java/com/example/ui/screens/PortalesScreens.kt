package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.model.ParaguayanLegalCatalog
import com.example.data.model.PortalResource

import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.IconButton
import androidx.compose.ui.graphics.Color

@Composable
fun NormativaScreen(
    favoriteUrls: Set<String> = emptySet(),
    onToggleFavorite: (title: String, url: String, code: String, category: String) -> Unit = { _, _, _, _ -> },
    onOpenUrl: (url: String, title: String) -> Unit = { _, _ -> },
    onOpenPortal: (PortalResource) -> Unit,
    onAskInChat: (String, String) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Legislación Paraguaya (BACN)",
                    style = MaterialTheme.typography.headlineSmall
                )
                Text(
                    text = "Biblioteca y Archivo Central del Congreso Nacional. Abre cualquier portal para leer leyes vigentes o guarda enlaces en Favoritos.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        items(ParaguayanLegalCatalog.bacnPortals, key = { it.id }) { portal ->
            val isFav = favoriteUrls.any { it.equals(portal.url, ignoreCase = true) }
            PortalCard(
                portal = portal,
                icon = Icons.Filled.MenuBook,
                isFavorite = isFav,
                onToggleFavorite = {
                    onToggleFavorite(portal.title, portal.url, portal.badge, "BACN")
                },
                onClick = { onOpenPortal(portal) }
            )
        }

        item {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Leyes BACN para guardar como favorito",
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = "Toca la estrella para fijar una ley específica de la BACN en tu perfil y en Inicio.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        items(ParaguayanLegalCatalog.bacnDirectLinks, key = { it.id }) { link ->
            val isFav = favoriteUrls.any { it.equals(link.url, ignoreCase = true) }
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenUrl(link.url, link.title) }
                    .testTag("bacn_direct_${link.id}")
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = link.lawCodeOrArticle,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(text = link.title, style = MaterialTheme.typography.titleSmall)
                        Text(
                            text = link.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(
                        onClick = {
                            onToggleFavorite(link.title, link.url, link.lawCodeOrArticle, link.category)
                        },
                        modifier = Modifier.testTag("fav_toggle_${link.id}")
                    ) {
                        Icon(
                            imageVector = if (isFav) Icons.Filled.Star else Icons.Outlined.StarBorder,
                            contentDescription = if (isFav) "Quitar de favoritos" else "Guardar como favorito",
                            tint = if (isFav) Color(0xFFD97706) else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Consultas rápidas por código paraguayo",
                style = MaterialTheme.typography.titleMedium
            )
        }

        item {
            val codes = listOf(
                "Código Civil Paraguayo (Ley N° 1183/85)" to "Resume la estructura principal y los libros del Código Civil Paraguayo (Ley N° 1183/85) y sus reformas más relevantes.",
                "Código Procesal Civil (Ley N° 1337/88)" to "Resume los tipos de procesos, plazos ordinarios y recursos previstos en el Código Procesal Civil paraguayo (Ley N° 1337/88).",
                "Código Penal Paraguayo (Ley N° 1160/97)" to "Explica la clasificación de hechos punibles (crímenes y delitos) y la prescripción en el Código Penal Paraguayo (Ley N° 1160/97).",
                "Código del Trabajo (Ley N° 213/93)" to "Explica los derechos fundamentales del trabajador, jornada laboral, aguinaldo y causales de terminación en el Código del Trabajo paraguayo."
            )
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                codes.forEachIndexed { idx, (label, prompt) ->
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onAskInChat(prompt, "BACN") }
                            .testTag("bacn_code_prompt_$idx")
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AutoAwesome,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.titleSmall
                                )
                                Text(
                                    text = "Consultar síntesis jurídica con Gemini",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = "Consultar",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun GestionJudicialScreen(
    onOpenPortal: (PortalResource) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Gestión Judicial (PJ / CSJ)",
                    style = MaterialTheme.typography.headlineSmall
                )
                Text(
                    text = "Acceso oficial al Poder Judicial, Ingresos Judiciales, Jurisprudencia e Ingreso Abogados de la Corte Suprema de Justicia con Consulta Rápida con IA.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        items(ParaguayanLegalCatalog.csjPortals, key = { it.id }) { portal ->
            PortalCard(
                portal = portal,
                icon = if (portal.id == "pj_portal") Icons.Filled.AccountBalance else Icons.Filled.Gavel,
                onClick = { onOpenPortal(portal) }
            )
        }
    }
}

@Composable
private fun PortalCard(
    portal: PortalResource,
    icon: ImageVector,
    isFavorite: Boolean? = null,
    onToggleFavorite: (() -> Unit)? = null,
    onClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (portal.isHighlighted) {
                MaterialTheme.colorScheme.primaryContainer
            } else {
                MaterialTheme.colorScheme.surface
            }
        ),
        border = if (portal.isHighlighted) {
            null
        } else {
            BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f))
        },
        elevation = CardDefaults.cardElevation(defaultElevation = if (portal.isHighlighted) 3.dp else 1.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("portal_card_${portal.id}")
    ) {
        val primaryContentColor = if (portal.isHighlighted) {
            MaterialTheme.colorScheme.onPrimaryContainer
        } else {
            MaterialTheme.colorScheme.onSurface
        }
        val secondaryContentColor = if (portal.isHighlighted) {
            MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.82f)
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        if (portal.isHighlighted) {
                            MaterialTheme.colorScheme.secondary.copy(alpha = 0.22f)
                        } else {
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (portal.isHighlighted) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Surface(
                    color = if (portal.isHighlighted) {
                        MaterialTheme.colorScheme.secondary
                    } else {
                        MaterialTheme.colorScheme.secondaryContainer
                    },
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = portal.badge,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (portal.isHighlighted) {
                            MaterialTheme.colorScheme.onSecondary
                        } else {
                            MaterialTheme.colorScheme.onSecondaryContainer
                        },
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = portal.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = primaryContentColor
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = portal.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = secondaryContentColor
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            if (isFavorite != null && onToggleFavorite != null) {
                IconButton(onClick = onToggleFavorite) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Filled.Star else Icons.Outlined.StarBorder,
                        contentDescription = if (isFavorite) "Quitar de favoritos" else "Guardar como favorito",
                        tint = if (isFavorite) Color(0xFFD97706) else primaryContentColor
                    )
                }
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = "Abrir ${portal.title}",
                tint = primaryContentColor
            )
        }
    }
}
