package com.example.data.model

/** Documento legal individual mostrado en el lector de marco legal. */
data class LegalDocument(
    val id: String,
    val title: String,
    val summary: String,
    val body: String
)

/**
 * Marco legal integral de LexIAParaguay: Política de Privacidad, Aviso Legal de IA
 * y Términos y Condiciones de Uso. Fuente única de verdad para la app.
 */
object LegalMarco {

    const val LAST_UPDATED = "3 de diciembre de 2026"

    const val HOLDER_NAME = "Abg. Cristhian Paranderi"
    const val HOLDER_ID = "4.556.546"
    const val HOLDER_RUC = "4556546-5"
    const val HOLDER_ADDRESS = "Félix Trujillo, Barrio Zeballos Cué, Asunción, República del Paraguay"
    const val CONTACT_PHONE = "+595 983 649 896"
    const val CONTACT_EMAIL = "abgparanderi1@gmail.com"
    const val SITE_URL = "www.lexiapy.com"
    const val APP_URL = "https://asistente-juridico-paraguayo-lexiapy.base44.app/"

    const val PRIVACY_ID = "privacidad"
    const val AI_NOTICE_ID = "aviso_ia"
    const val TERMS_ID = "terminos"

    /** Texto exacto de la casilla de aceptación en el registro. */
    const val ACCEPTANCE_TEXT =
        "He leído y acepto la Política de Privacidad, el Aviso Legal de IA y los Términos " +
            "y Condiciones de Uso de LexIAParaguay."

    /** Aviso breve de IA para el pie del chat. */
    const val AI_DISCLAIMER =
        "Aviso de IA: LexIAParaguay utiliza inteligencia artificial y puede cometer errores o " +
            "citar normativa desactualizada. Sus respuestas son orientativas, no constituyen " +
            "asesoramiento legal y requieren verificación obligatoria por un abogado matriculado. " +
            "No ingrese datos sensibles sin anonimizar."

    val holderSummary: String =
        "$HOLDER_NAME · C.I. $HOLDER_ID · RUC $HOLDER_RUC\n$HOLDER_ADDRESS\n" +
            "Tel./WhatsApp: $CONTACT_PHONE · Correo: $CONTACT_EMAIL"

    private val privacyDocument = LegalDocument(
        id = PRIVACY_ID,
        title = "Política de Privacidad",
        summary = "Tratamiento de datos conforme a los Arts. 33 y 135 de la Constitución Nacional y la Ley N.° 6534/2020.",
        body = """
            II. POLÍTICA DE PRIVACIDAD Y PROTECCIÓN DE DATOS

            1. Objeto y alcance
            La presente Política de Privacidad regula la recopilación, el almacenamiento, el uso, el procesamiento y la protección de los datos personales e información ingresada por los usuarios (profesionales del derecho, escribanos, estudiantes de derecho y operadores jurídicos) al utilizar los servicios de asistencia jurídica mediante inteligencia artificial de LexIAParaguay (en adelante, la "Plataforma").

            2. Datos que recopilamos
            Para la prestación de los servicios de LegalTech, LexIAParaguay puede recopilar las siguientes categorías de datos:
            a) Datos de registro y cuenta: nombre y apellido, dirección de correo electrónico, número de teléfono, matrícula profesional (en caso de ser solicitada), credenciales de acceso (contraseñas cifradas) y datos de facturación (Nombre/Razón Social, RUC o Cédula de Identidad).
            b) Datos técnicos y de navegación: dirección IP, tipo de dispositivo, sistema operativo, navegador utilizado, registros de actividad (logs), fecha y hora de acceso e identificadores de sesión necesarios para el funcionamiento seguro de la aplicación.
            c) Consultas, prompts y documentos cargados por el Usuario: textos, borradores de escritos judiciales, contratos, consultas jurídicas y archivos que el Usuario introduce en la Plataforma para ser procesados por las herramientas de inteligencia artificial.

            3. Secreto profesional y confidencialidad de la información jurídica
            Reconociendo la especial sensibilidad de la actividad jurídica y el deber de secreto profesional en la República del Paraguay:
            • Propiedad de los datos: el Usuario conserva en todo momento la titularidad y propiedad intelectual exclusiva sobre los documentos, hechos y textos que ingresa en la Plataforma, así como sobre los resultados generados a partir de ellos.
            • Confidencialidad y no entrenamiento público: los textos, expedientes y consultas privadas ingresadas por el Usuario no serán utilizados para entrenar modelos públicos de inteligencia artificial ni serán divulgados o comercializados a terceros.
            • Deber de anonimización: en cumplimiento del secreto profesional y las normas procesales vigentes, el Usuario se compromete a anonimizar o suprimir datos personales identificatorios, datos sensibles (salud, filiación, antecedentes penales, situación de niños, niñas y adolescentes) o secretos comerciales de terceros antes de ingresar documentos o casos reales en la Plataforma.

            4. Uso de inteligencia artificial y procesamiento automatizado
            LexIAParaguay integra modelos de lenguaje de gran escala (LLM) e inteligencia artificial generativa para asistir en el análisis de textos, redacción preliminar de escritos jurídicos y síntesis normativa o doctrinaria:
            • Naturaleza probabilística: las respuestas se generan de manera automatizada mediante algoritmos estadísticos y procesamiento de lenguaje natural a partir de las instrucciones (prompts) y documentos suministrados por el Usuario.
            • Flujo de procesamiento y APIs: el contenido ingresado por el Usuario se transmite de forma cifrada a través de interfaces de programación (APIs) hacia proveedores especializados de infraestructura de IA, quienes procesan la solicitud en tiempo real únicamente para devolver la respuesta y están contractualmente obligados a no incorporar dichos datos al entrenamiento de sus modelos fundacionales.
            • Supervisión humana obligatoria: LexIAParaguay no adopta decisiones automatizadas con efectos jurídicos ni sustituye el criterio del profesional del derecho. Todo resultado requiere revisión y validación humana obligatoria por parte del Usuario.

            5. Finalidad del tratamiento de los datos
            Los datos personales recopilados serán tratados exclusivamente para:
            • Proveer, operar y mantener las funcionalidades de asistencia jurídica de LexIAParaguay.
            • Gestionar el alta, autenticación, soporte técnico y atención al cliente de los usuarios registrados.
            • Procesar pagos, emitir comprobantes legales conforme a las disposiciones tributarias de la Dirección Nacional de Ingresos Tributarios (DNIT) y administrar suscripciones.
            • Mejorar el rendimiento, la estabilidad y la seguridad de la Plataforma, previniendo usos indebidos, fraudes o accesos no autorizados.
            • Enviar comunicaciones operativas, actualizaciones del servicio o notificaciones vinculadas a la cuenta del Usuario.

            6. Base legal del tratamiento
            El tratamiento se fundamenta en el consentimiento libre, expreso e informado del Usuario otorgado al aceptar este documento; en la ejecución de la relación contractual derivada de la prestación del servicio digital; y en el cumplimiento de las obligaciones legales vigentes en la República del Paraguay (incluyendo los artículos 33 y 135 de la Constitución Nacional sobre intimidad y Hábeas Data, y la Ley N.° 6534/2020 en lo pertinente).

            7. Proveedores tecnológicos y transferencia internacional de datos
            Para su operación, LexIAParaguay utiliza infraestructura tecnológica de terceros de reconocido prestigio (incluyendo entornos de alojamiento en la nube como Base44 y proveedores de modelos de inteligencia artificial). Dichos proveedores actúan bajo estrictos acuerdos de confidencialidad y seguridad de la información. Al utilizar la Plataforma, el Usuario autoriza el procesamiento técnico de sus consultas a través de dichos servidores, los cuales pueden ubicarse fuera del territorio de la República del Paraguay bajo estándares adecuados de protección.

            8. Conservación de los datos y medidas de seguridad
            Los datos personales se conservarán mientras el Usuario mantenga su cuenta activa y durante el plazo necesario para cumplir con obligaciones legales o tributarias en Paraguay. El Responsable implementa medidas técnicas y organizativas razonables (cifrado HTTPS/SSL, controles de acceso y gestión segura de credenciales) para proteger la información contra pérdida, acceso no autorizado o alteración, reconociendo el Usuario que ningún sistema en Internet es infalible al 100 %.

            9. Derechos del Usuario (ARCO y Hábeas Data)
            El Usuario podrá ejercer sus derechos de Acceso, Rectificación, Cancelación/Supresión y Oposición respecto de sus datos personales enviando una solicitud al correo electrónico $CONTACT_EMAIL o comunicándose al $CONTACT_PHONE, adjuntando su nombre completo, número de Cédula de Identidad y el detalle de su petición. La solicitud será respondida dentro de un plazo máximo de diez (10) días hábiles.

            10. Uso de cookies
            La Plataforma utiliza cookies técnicas y de sesión estrictamente necesarias para mantener activa la sesión del Usuario, recordar preferencias y garantizar la seguridad de la navegación. El Usuario puede bloquear o eliminar cookies desde la configuración de su navegador, aunque ello podría afectar el funcionamiento de algunas herramientas.
        """.trimIndent()
    )

    private val aiNoticeDocument = LegalDocument(
        id = AI_NOTICE_ID,
        title = "Aviso Legal de IA",
        summary = "Las respuestas de la IA son orientativas: no constituyen asesoramiento legal y exigen verificación profesional.",
        body = """
            III. AVISO LEGAL Y DESCARGO DE RESPONSABILIDAD DE IA

            1. Carácter referencial (no constituye asesoramiento legal)
            LexIAParaguay es una herramienta tecnológica de apoyo diseñada exclusivamente para asistir a profesionales y estudiantes del derecho en la República del Paraguay. Las respuestas, borradores de escritos judiciales, contratos, análisis o resúmenes generados por la inteligencia artificial tienen carácter estrictamente orientativo y de productividad. En ningún caso constituyen asesoramiento jurídico profesional ni establecen una relación abogado-cliente entre el Abg. Cristhian Paranderi y el Usuario o terceros.

            2. Riesgo de imprecisiones ("alucinaciones")
            Los sistemas de inteligencia artificial generativa operan mediante modelos probabilísticos y pueden producir información incompleta, desactualizada, interpretaciones erróneas o citas normativas y jurisprudenciales inexistentes o derogadas.

            3. Obligación inexcusable de verificación profesional
            El abogado usuario es el único y exclusivo responsable de contrastar con fuentes oficiales (Gaceta Oficial, Digesto Legislativo, Acordadas y jurisprudencia de la Corte Suprema de Justicia) la vigencia de las normas citadas, la exactitud de los hechos y la idoneidad técnica de cualquier escrito antes de presentarlo ante órganos jurisdiccionales, administrativos o clientes.

            4. Exención de responsabilidad
            El Titular de LexIAParaguay no asume responsabilidad alguna por daños directos o indirectos, pérdida de plazos procesales, caducidad de instancia, rechazo de presentaciones judiciales o perjuicios profesionales derivados del uso o la confianza depositada en los resultados generados por la inteligencia artificial sin la debida auditoría y validación humana.
        """.trimIndent()
    )

    private val termsDocument = LegalDocument(
        id = TERMS_ID,
        title = "Términos y Condiciones",
        summary = "Reglas de uso, propiedad intelectual, planes y jurisdicción aplicable en la República del Paraguay.",
        body = """
            IV. TÉRMINOS Y CONDICIONES DE USO

            1. Elegibilidad y cuenta de Usuario
            La Plataforma está dirigida a abogados matriculados, escribanos, procuradores, docentes y estudiantes de derecho mayores de edad con capacidad legal para contratar conforme al Código Civil Paraguayo. El Usuario se compromete a suministrar datos veraces en su registro y a resguardar la confidencialidad de su contraseña, siendo responsable por toda actividad realizada desde su cuenta.

            2. Reglas de uso y conductas prohibidas
            El Usuario se obliga a utilizar LexIAParaguay conforme a la ley y a las normas de ética profesional de la abogacía paraguaya. Queda prohibido:
            a) Utilizar la Plataforma para fines ilícitos, fraudulentos o contrarios al orden público.
            b) Cargar expedientes reservados o datos personales sensibles sin anonimización previa.
            c) Descompilar, realizar ingeniería inversa, extraer el código fuente, automatizar consultas masivas (scraping) o vulnerar los sistemas de seguridad de la Plataforma.
            d) Compartir, revender o sublicenciar cuentas personales a terceros no autorizados.
            e) Atribuir autoría intelectual al Titular de LexIAParaguay sobre escritos presentados en sede judicial o administrativa.
            El incumplimiento de estas reglas facultará al Titular a suspender o cancelar definitivamente la cuenta del Usuario sin derecho a reembolso.

            3. Limitación general de responsabilidad
            En la máxima medida permitida por la legislación paraguaya, el Abg. Cristhian Paranderi no será responsable por pérdidas económicas, lucro cesante, sanciones procesales, resultados adversos en litigios o reclamos de terceros originados en errores de la IA, fallas de conectividad del Usuario o interrupciones imputables a proveedores externos de alojamiento y nube (incluyendo Base44 y proveedores de modelos de IA).

            4. Propiedad intelectual
            • De la Plataforma: todos los derechos de propiedad intelectual e industrial sobre la marca LexIAParaguay, su diseño, interfaz, estructura, flujos de trabajo y contenidos propios pertenecen exclusivamente al Abg. Cristhian Paranderi, bajo la protección de la Ley N.° 1328/98 de Derecho de Autor y Derechos Conexos.
            • Del contenido del Usuario: el Usuario conserva la propiedad intelectual exclusiva sobre los textos que ingresa y el derecho de utilizar, editar y explotar libremente los borradores generados a partir de sus instrucciones.

            5. Planes, suscripciones y facturación
            LexIAParaguay podrá ofrecer modalidades gratuitas con límites de uso y planes pagos cuyas tarifas y condiciones se detallan dentro de la Plataforma. Por los servicios pagos contratados se emitirá factura legal conforme a las normativas de la Dirección Nacional de Ingresos Tributarios (DNIT) con los datos fiscales suministrados por el Usuario. El Usuario podrá cancelar la renovación de su suscripción antes del inicio del siguiente período de facturación; los pagos ya procesados por períodos en curso no son reembolsables, salvo falla técnica grave imputable exclusivamente al Titular.

            6. Disponibilidad y modificaciones
            El Titular realizará esfuerzos razonables para mantener la continuidad del servicio, sin garantizar disponibilidad ininterrumpida ante tareas de mantenimiento o incidencias de terceros proveedores. Asimismo, se reserva el derecho de actualizar este Marco Legal en cualquier momento, entrando en vigor las modificaciones desde su publicación en la Plataforma.

            7. Legislación aplicable y jurisdicción
            El presente documento se rige e interpreta de conformidad con las leyes de la República del Paraguay. Para cualquier controversia derivada de su interpretación, validez o ejecución, las partes se someten expresamente a la jurisdicción y competencia de los Juzgados y Tribunales ordinarios de la ciudad de Asunción, Capital de la República del Paraguay, con renuncia expresa a cualquier otro fuero o jurisdicción.
        """.trimIndent()
    )

    val documents: List<LegalDocument> = listOf(privacyDocument, aiNoticeDocument, termsDocument)

    fun document(id: String?): LegalDocument =
        documents.firstOrNull { it.id == id } ?: privacyDocument
}
