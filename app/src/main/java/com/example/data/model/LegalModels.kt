package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

@Keep
@IgnoreExtraProperties
data class LegalConversation(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val lastMessagePreview: String = "",
    val topicTag: String = "General",
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class LegalMessage(
    @DocumentId val id: String = "",
    val userId: String = "",
    val role: String = "user",
    val content: String = "",
    val portalContextUrl: String? = null,
    val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class LegalNote(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val content: String = "",
    val category: String = "Consulta IA",
    val sourceReference: String? = null,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class OfficialNotice(
    @DocumentId val id: String = "",
    val title: String = "",
    val body: String = "",
    val sourceLabel: String = "Administración",
    val targetUrl: String? = null,
    val published: Boolean = true,
    val createdByEmail: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

object AdminConfig {
    const val ADMIN_NAME = "Cristhian Paranderi"
    const val ADMIN_EMAIL = "cparanderi91@gmail.com"
}

enum class PortalCategory {
    LEGISLACION,
    GESTION_JUDICIAL
}

data class PortalResource(
    val id: String,
    val title: String,
    val subtitle: String,
    val url: String,
    val category: PortalCategory,
    val badge: String,
    val isHighlighted: Boolean = false
)

data class LegalPromptTemplate(
    val title: String,
    val topicTag: String,
    val prompt: String
)

object ParaguayanLegalCatalog {
    val bacnPortals = listOf(
        PortalResource(
            id = "bacn_leyes",
            title = "Legislación Paraguaya (BACN)",
            subtitle = "Buscador oficial de leyes, códigos vigentes, decretos y tratados de la República del Paraguay.",
            url = "https://www.bacn.gov.py/leyes-paraguayas",
            category = PortalCategory.LEGISLACION,
            badge = "Repositorio Oficial",
            isHighlighted = true
        ),
        PortalResource(
            id = "bacn_cn",
            title = "Constitución Nacional (1992)",
            subtitle = "Texto íntegro de la Carta Magna de la República del Paraguay en el portal del Congreso.",
            url = "https://www.bacn.gov.py/constitucion-nacional-de-la-republica-del-paraguay",
            category = PortalCategory.LEGISLACION,
            badge = "Norma Suprema"
        ),
        PortalResource(
            id = "bacn_home",
            title = "Biblioteca del Congreso (BACN)",
            subtitle = "Portal principal de la Biblioteca y Archivo Central del Congreso de la Nación.",
            url = "https://www.bacn.gov.py/",
            category = PortalCategory.LEGISLACION,
            badge = "Congreso Nacional"
        )
    )

    val csjPortals = listOf(
        PortalResource(
            id = "pj_portal",
            title = "Portal PJ Paraguay",
            subtitle = "Sitio institucional del Poder Judicial, acordadas, edictos y servicios digitales.",
            url = "https://www.pj.gov.py/",
            category = PortalCategory.GESTION_JUDICIAL,
            badge = "Poder Judicial"
        ),
        PortalResource(
            id = "csj_ingresos",
            title = "Ingresos Judiciales CSJ",
            subtitle = "Liquidación de tasas judiciales y registrales, boletas de pago y fiscalización electrónica.",
            url = "https://apps.csj.gov.py/ingresos-judiciales",
            category = PortalCategory.GESTION_JUDICIAL,
            badge = "Tasas y Pagos",
            isHighlighted = true
        ),
        PortalResource(
            id = "csj_jurisprudencia",
            title = "Jurisprudencia CSJ",
            subtitle = "Consulta de acuerdos, sentencias y fallos relevantes de la Corte Suprema de Justicia.",
            url = "https://www.csj.gov.py/jurisprudencia/",
            category = PortalCategory.GESTION_JUDICIAL,
            badge = "Fallos y Doctrina"
        ),
        PortalResource(
            id = "csj_abogados",
            title = "Ingreso Abogados CSJ",
            subtitle = "Acceso seguro al Portal de Gestión Jurisdiccional para abogados matriculados.",
            url = "https://apps.csj.gov.py/login",
            category = PortalCategory.GESTION_JUDICIAL,
            badge = "Expediente Electrónico"
        )
    )

    val promptTemplates = listOf(
        LegalPromptTemplate(
            title = "Plazos del Código Procesal Civil",
            topicTag = "Civil",
            prompt = "¿Cuáles son los plazos principales para contestar demanda, oponer excepciones previas y apelar sentencias en el Código Procesal Civil paraguayo (Ley N° 1337/88)?"
        ),
        LegalPromptTemplate(
            title = "Despido injustificado (Código Laboral)",
            topicTag = "Laboral",
            prompt = "Explica cómo se calculan el preaviso, la indemnización por despido injustificado y la estabilidad laboral según el Código del Trabajo del Paraguay (Ley N° 213/93)."
        ),
        LegalPromptTemplate(
            title = "Garantías constitucionales",
            topicTag = "Constitucional",
            prompt = "¿En qué casos procede la Acción de Inconstitucionalidad y el Amparo Constitucional según la Constitución Nacional del Paraguay de 1992?"
        ),
        LegalPromptTemplate(
            title = "Tasas judiciales CSJ",
            topicTag = "Gestión CSJ",
            prompt = "¿Cómo funciona la liquidación y fiscalización electrónica de tasas judiciales ante el Departamento de Ingresos Judiciales de la CSJ?"
        )
    )
}
