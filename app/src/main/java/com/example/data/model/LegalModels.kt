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

enum class UserProfile(val label: String, val shortLabel: String, val subtitle: String) {
    ABOGADO("Perfil Abogado", "Abogado", "Herramientas procesales, expedientes y citas técnicas"),
    CIUDADANO("Perfil Ciudadano", "Ciudadano", "Derechos cotidianos, trámites claros y liquidaciones")
}

enum class LegalField(val displayName: String) {
    CIVIL_COMERCIAL("Civil y Comercial"),
    PENAL("Penal"),
    LABORAL("Laboral"),
    NINEZ_ADOLESCENCIA("Niñez y Adolescencia"),
    CONSTITUCIONAL("Constitucional"),
    CONTENCIOSO_ADMINISTRATIVO("Contencioso Admin.");

    companion object {
        fun fromName(raw: String?): LegalField {
            return entries.firstOrNull { it.name == raw } ?: CIVIL_COMERCIAL
        }
    }
}

enum class CaseStatus(val label: String, val colorHex: Long) {
    EN_TRAMITE("En Trámite", 0xFFF59E0B),
    AUTOS_PARA_SENTENCIA("Autos p/ Sentencia", 0xFF3B82F6),
    APELACION("En Apelación", 0xFF8B5CF6),
    PLAZO_URGENTE("Plazo Urgente", 0xFFEF4444),
    CONCLUIDO("Concluido", 0xFF10B981);

    companion object {
        fun fromName(raw: String?): CaseStatus {
            return entries.firstOrNull { it.name == raw } ?: EN_TRAMITE
        }
    }
}

data class LawArticle(
    val id: String,
    val codeName: String,
    val articleNumber: String,
    val title: String,
    val field: LegalField,
    val content: String,
    val jurisprudenceQuote: String? = null
)

@Keep
@IgnoreExtraProperties
data class CaseRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val caseNumber: String = "",
    val title: String = "",
    val court: String = "",
    val secretary: String = "",
    val judge: String = "",
    val clientName: String = "",
    val counterpartyName: String = "",
    val legalField: String = LegalField.CIVIL_COMERCIAL.name,
    val status: String = CaseStatus.EN_TRAMITE.name,
    val encrypted: Boolean = true,
    val encryptionHash: String = "",
    val notes: String = "",
    val documentsCount: Int = 1,
    val lastUpdatedMillis: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class DeadlineRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val caseId: String = "custom-case",
    val caseTitle: String = "",
    val title: String = "",
    val description: String = "",
    val dueDateMillis: Long = 0L,
    val businessDaysRemaining: Int = 5,
    val fatal: Boolean = true,
    val completed: Boolean = false,
    val reminderHour: Int = 9,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class LegalConversation(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val lastMessagePreview: String = "",
    val topicTag: String = "General",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class LegalMessage(
    @DocumentId val id: String = "",
    val userId: String = "",
    val role: String = "user",
    val content: String = "",
    val portalContextUrl: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null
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
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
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

enum class AppRole(val label: String) {
    ADMIN("Administrador"),
    ABOGADO("Abogado"),
    CIUDADANO("Ciudadano");

    companion object {
        fun fromRaw(raw: String?): AppRole {
            return entries.firstOrNull {
                it.name.equals(raw, ignoreCase = true) ||
                    it.label.equals(raw, ignoreCase = true)
            } ?: ABOGADO
        }
    }
}

@Keep
@IgnoreExtraProperties
data class BacnFavorite(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val url: String = "",
    val lawCodeOrArticle: String = "",
    val category: String = "BACN",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class UserAccountProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val email: String = "",
    val displayName: String = "",
    val role: String = AppRole.ABOGADO.name,
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AppGlobalConfig(
    val welcomeHeadline: String = "Asistente Jurídico Especializado en Normativa Paraguaya",
    val bacnBaseUrl: String = "https://www.bacn.gov.py/leyes-paraguayas",
    val supportEmail: String = LegalMarco.CONTACT_EMAIL,
    val maintenanceNotice: String = "",
    val updatedByEmail: String = "",
    @ServerTimestamp val updatedAt: Timestamp? = null
)

data class WebViewSnapshot(
    val url: String = "",
    val title: String = "",
    val extractedText: String = "",
    val updatedAtMillis: Long = 0L
)

data class BacnLawBookmarkLink(
    val id: String,
    val title: String,
    val lawCodeOrArticle: String,
    val category: String,
    val url: String,
    val description: String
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
            topicTag = "Civil y Procesal",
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

    val bacnDirectLinks = listOf(
        BacnLawBookmarkLink(
            id = "bacn_constitucion_1992",
            title = "Constitución de la República del Paraguay (1992)",
            lawCodeOrArticle = "Carta Magna 1992",
            category = "Constitucional",
            url = "https://www.bacn.gov.py/constitucion-nacional-de-la-republica-del-paraguay",
            description = "Derechos, deberes, garantías constitucionales (Amparo, Habeas Data) y organización del Estado."
        ),
        BacnLawBookmarkLink(
            id = "bacn_ley_1183_85",
            title = "Código Civil Paraguayo",
            lawCodeOrArticle = "Ley N° 1183/1985",
            category = "Civil",
            url = "https://www.bacn.gov.py/leyes-paraguayas/5247/ley-n-1183-codigo-civil",
            description = "Obligaciones, contratos, locaciones, derechos reales, responsabilidad civil y sucesiones."
        ),
        BacnLawBookmarkLink(
            id = "bacn_ley_1337_88",
            title = "Código Procesal Civil",
            lawCodeOrArticle = "Ley N° 1337/1988",
            category = "Procesal Civil",
            url = "https://www.bacn.gov.py/leyes-paraguayas/3118/ley-n-1337-codigo-procesal-civil",
            description = "Plazos procesales (Art. 145), juicio ordinario, ejecutivo, desalojo y recursos."
        ),
        BacnLawBookmarkLink(
            id = "bacn_ley_213_93",
            title = "Código del Trabajo",
            lawCodeOrArticle = "Ley N° 213/1993",
            category = "Laboral",
            url = "https://www.bacn.gov.py/leyes-paraguayas/2608/ley-n-213-establece-el-codigo-del-trabajo",
            description = "Contratos laborales, preaviso, indemnización por despido, aguinaldo, salario y estabilidad."
        ),
        BacnLawBookmarkLink(
            id = "bacn_ley_1160_97",
            title = "Código Penal Paraguayo",
            lawCodeOrArticle = "Ley N° 1160/1997",
            category = "Penal",
            url = "https://www.bacn.gov.py/leyes-paraguayas/2359/codigo-penal",
            description = "Hechos punibles, penas, medidas de seguridad y prescripción penal."
        ),
        BacnLawBookmarkLink(
            id = "bacn_ley_1680_01",
            title = "Código de la Niñez y la Adolescencia",
            lawCodeOrArticle = "Ley N° 1680/2001",
            category = "Niñez",
            url = "https://www.bacn.gov.py/leyes-paraguayas/2588/ley-n-1680-codigo-de-la-ninez-y-la-adolescencia",
            description = "Asistencia alimentaria, convivencia, tutela y protección integral."
        ),
        BacnLawBookmarkLink(
            id = "bacn_ley_6534_20",
            title = "Protección de Datos Personales Crediticios",
            lawCodeOrArticle = "Ley N° 6534/2020",
            category = "Datos y Crédito",
            url = "https://www.bacn.gov.py/leyes-paraguayas/9431/ley-n-6534-de-proteccion-de-datos-personales-crediticios",
            description = "Derechos ARCO, actualización de historial crediticio y sanciones por uso indebido."
        )
    )
}
