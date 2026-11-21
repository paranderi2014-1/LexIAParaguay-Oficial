package com.example.data.repository

data class CitizenFaqItem(
    val id: String,
    val question: String,
    val answer: String
)

data class CitizenGuideArticle(
    val id: String,
    val title: String,
    val topicTag: String,
    val summary: String,
    val steps: List<String>,
    val applicableLaws: String,
    val sampleDocumentTitle: String,
    val sampleDocumentBody: String
)

data class LegalGlossaryTerm(
    val term: String,
    val definition: String,
    val exampleInParaguay: String
)

data class CitizenProcedureItem(
    val id: String,
    val title: String,
    val institution: String,
    val durationEstimate: String,
    val requirements: List<String>,
    val steps: List<String>
)

object PublicCitizenData {
    const val APP_WHAT_IT_DOES =
        "LexIA Paraguay acerca el conocimiento jurídico paraguayo a ciudadanos y profesionales. " +
            "En el modo Ciudadano (Invitado) puedes explorar guías claras sobre alquileres, despidos, divorcios, " +
            "deudas y accidentes, consultar modelos de documentos, buscar conceptos en el glosario legal y realizar consultas iniciales con IA."

    val howAppWorksSteps = listOf(
        "1. Elige un tema de interés (Alquileres, Despidos, Divorcios, Deudas o Accidentes) o usa el buscador temático.",
        "2. Lee la guía práctica, los documentos necesarios, plazos comunes y la referencia a las leyes vigentes del Paraguay.",
        "3. Copia o comparte un modelo informativo de carta o nota para orientar tu trámite inicial.",
        "4. Si necesitas aclarar una duda puntual, utiliza la Consulta Inicial con IA o inicia sesión con Google para sincronizar expedientes y chat avanzado."
    )

    val citizenSearchTopics = listOf(
        "Alquileres",
        "Despidos",
        "Divorcios",
        "Deudas",
        "Accidentes",
        "Consumidor"
    )

    val citizenFaqs = listOf(
        CitizenFaqItem(
            id = "faq_free",
            question = "¿Necesito cuenta o contraseña para usar el modo Invitado?",
            answer = "No. El acceso INVITADOS permite consultar guías públicas, modelos informativos, buscador temático, soporte y orientación inicial sin crear cuenta ni ingresar contraseña."
        ),
        CitizenFaqItem(
            id = "faq_lawyer",
            question = "¿La información reemplaza a un abogado matriculado?",
            answer = "No. LexIA Paraguay brinda orientación jurídica informativa basada en leyes paraguayas vigentes. Para juicios, audiencias o firmas de escritos judiciales debes contar con patrocinio de un abogado."
        ),
        CitizenFaqItem(
            id = "faq_bacn",
            question = "¿De dónde provienen las referencias legales?",
            answer = "Todas las guías toman como base la Constitución Nacional de 1992, Códigos vigentes del Paraguay publicados en la BACN y disposiciones de la Corte Suprema de Justicia (CSJ)."
        ),
        CitizenFaqItem(
            id = "faq_sync",
            question = "¿Cómo guardo mi historial de chat y leyes favoritas?",
            answer = "Iniciando sesión con Google en la pantalla principal. Así se habilitan el perfil Abogado/Administrador, guardado de leyes BACN favoritas, expedientes y plazos sincronizados en la nube."
        )
    )

    val citizenGuides = listOf(
        CitizenGuideArticle(
            id = "guide_alquileres",
            title = "Contratos de Alquiler, Depósito y Desalojo",
            topicTag = "Alquileres",
            summary = "Conoce tus derechos como inquilino o propietario respecto a contratos de locación, devolución de garantía, aumentos y plazos de desocupación.",
            steps = listOf(
                "Exige siempre un contrato escrito con plazo, monto mensual en guaraníes/dólares, inventario y destino del inmueble.",
                "Guarda recibos o comprobantes de transferencia de cada alquiler y del depósito de garantía.",
                "El propietario no puede desalojarte por la fuerza ni cortar servicios básicos sin orden judicial de Juzgado de Paz o Civil.",
                "Antes de entregar la llave, firma un acta de entrega verificando el estado del inmueble para exigir la devolución del depósito."
            ),
            applicableLaws = "Código Civil Paraguayo (Ley N° 1183/85, Arts. 803 al 844 - Locación) y Código Procesal Civil (Juicio de Desalojo).",
            sampleDocumentTitle = "Nota de solicitud de devolución de depósito de garantía",
            sampleDocumentBody =
                "Asunción, ___ de __________ de 2026.\n\n" +
                    "Señor/a [Nombre del Propietario / Inmobiliaria]:\n" +
                    "De mi consideración:\n\n" +
                    "Por medio de la presente comunico la entrega formal y desocupación del inmueble sito en [Dirección], objeto del contrato de locación suscripto en fecha [Fecha].\n" +
                    "Encontrándose al día los pagos de alquiler y servicios básicos conforme a los comprobantes adjuntos, solicito la verificación del inmueble y la restitución íntegra del depósito de garantía de Gs. [Monto] dentro del plazo de 5 días hábiles.\n\n" +
                    "Atentamente,\n[Nombre y Firma] - C.I. N° [Documento]"
        ),
        CitizenGuideArticle(
            id = "guide_despidos",
            title = "Despido Injustificado, Preaviso y Liquidación",
            topicTag = "Despidos",
            summary = "Qué te corresponde cobrar si fuiste despedido sin causa justificada, cómo exigir tu liquidación y dónde denunciar ante el MTESS.",
            steps = listOf(
                "Solicita por escrito o telegrama colacionado la comunicación del despido y el motivo invocado.",
                "Si no hubo causa grave demostrada, te corresponde: días trabajados, preaviso (30 a 90 días según antigüedad), indemnización (15 días por año o fracción > 6 meses), vacaciones proporcionales y aguinaldo proporcional.",
                "Nunca firmes un recibo de liquidación en blanco ni renuncies presionado si fuiste despedido.",
                "Acude al Ministerio de Trabajo, Empleo y Seguridad Social (MTESS) para solicitar audiencia de conciliación gratuita o inicia demanda ante el Juzgado Laboral."
            ),
            applicableLaws = "Código del Trabajo del Paraguay (Ley N° 213/93, Arts. 81 al 95, Art. 218 y Art. 243).",
            sampleDocumentTitle = "Solicitud de liquidación de haberes y audiencia MTESS",
            sampleDocumentBody =
                "Señor/a Director/a de Trabajo - MTESS\nPresente:\n\n" +
                    "El/la que suscribe [Nombre Completo], con C.I. N° [Documento], domiciliado/a en [Dirección], comparece a fin de solicitar audiencia de mediación y pago de liquidación final contra la firma [Razón Social / RUC], donde presté servicios desde [Fecha ingreso] hasta [Fecha salida] en carácter de [Cargo], percibiendo un salario mensual de Gs. [Monto].\n" +
                    "Solicito se intime el pago de haberes devengados, preaviso, indemnización por despido injustificado, vacaciones y aguinaldo proporcional.\n\n" +
                    "Firma y teléfono de contacto."
        ),
        CitizenGuideArticle(
            id = "guide_divorcios",
            title = "Divorcio, Régimen de Bienes y Asistencia Alimentaria",
            topicTag = "Divorcios",
            summary = "Diferencia entre divorcio por mutuo consentimiento o causal, cuidado de los hijos, convivencia y fijación provisoria de pensión alimentaria.",
            steps = listOf(
                "Reúne certificado de matrimonio y certificados de nacimiento de los hijos emitidos por el Registro Civil.",
                "Por mutuo acuerdo, ambos cónyuges presentan convenio regulador sobre tenencia, régimen de relacionamiento y bienes.",
                "La asistencia alimentaria para hijos menores se tramita ante el Juzgado de la Niñez y Adolescencia; puede fijarse cuota provisoria desde el inicio.",
                "En casos de violencia familiar, solicita medidas urgentes ante el Juzgado de Paz de tu distrito las 24 horas."
            ),
            applicableLaws = "Ley N° 45/91 de Divorcio Vincular (modif. Ley 5422/15), Ley N° 1/92 de Reforma Parcial del Código Civil y Código de la Niñez (Ley 1680/01).",
            sampleDocumentTitle = "Checklist informativo para iniciar acuerdo de divorcio o alimentos",
            sampleDocumentBody =
                "DOCUMENTOS BASE REQUERIDOS EN PARAGUAY:\n" +
                    "1. Certificado de matrimonio original actualizado.\n" +
                    "2. Certificados de nacimiento originales de hijos menores.\n" +
                    "3. Fotocopias de cédulas de identidad vigentes.\n" +
                    "4. Comprobantes de ingresos o gastos escolares/médicos (para alimentos).\n" +
                    "5. Títulos de bienes registrables (inmuebles/rodados) si existiere sociedad conyugal."
        ),
        CitizenGuideArticle(
            id = "guide_deudas",
            title = "Deudas, Pagarés, Intereses y Protección en Burós",
            topicTag = "Deudas",
            summary = "Tus derechos frente a cobranzas extrajudiciales, pagarés vencidos, embargos salariales permitidos por ley y actualización de datos crediticios.",
            steps = listOf(
                "La ley prohíbe el hostigamiento telefónico a terceros o en tu lugar de trabajo para cobrar deudas.",
                "Ningún embargo de salario puede superar el límite legal (generalmente hasta 25% por deudas comunes, salvo alimentos hasta 50%).",
                "Al cancelar una deuda documentada con pagaré, exige la entrega del pagaré original inutilizado y recibo cancelatorio.",
                "Bajo la Ley N° 6534/20 tienes derecho a rectificación o supresión de datos crediticios desactualizados o cancelados (Habeas Data)."
            ),
            applicableLaws = "Ley N° 6534/20 de Protección de Datos Crediticios, Código del Trabajo (Art. 245 Embargo de Salarios) y Código Civil.",
            sampleDocumentTitle = "Nota de solicitud de cancelación y devolución de pagaré",
            sampleDocumentBody =
                "Asunción, ___ de __________ de 2026.\n\n" +
                    "Señores [Entidad / Acreedor]:\n" +
                    "Habiendo abonado totalmente la obligación correspondiente a la operación N° [Número] conforme al recibo adjunto, solicito formalmente en el plazo de 72 horas:\n" +
                    "1) La devolución del/los pagaré/s originales suscriptos debidamente anulados.\n" +
                    "2) La expedición de certificado de cancelación y la actualización inmediata en los burós de información crediticia conforme a la Ley N° 6534/20.\n\n" +
                    "Atentamente,\n[Nombre y C.I. N°]"
        ),
        CitizenGuideArticle(
            id = "guide_accidentes",
            title = "Accidentes de Tránsito: Qué Hacer y Reclamos",
            topicTag = "Accidentes",
            summary = "Pasos inmediatos tras un siniestro vial, denuncia policial, parte de tránsito, denuncia al seguro y reclamo de daños materiales o lesiones.",
            steps = listOf(
                "Prioriza la asistencia médica llamando al 141 (SEME) o 911 si existen heridos; no muevas vehículos graves hasta intervención policial.",
                "Toma fotografías de posición de vehículos, chapas, daños, señalización y datos del conductor y compañía aseguradora.",
                "Realiza la denuncia en la Comisaría jurisdiccional y sométete al alcotest si interviene la Patrulla Caminera o PMT.",
                "Comunica el siniestro a tu compañía de seguros dentro del plazo de póliza (habitualmente 3 días hábiles) acompañando copia del parte policial."
            ),
            applicableLaws = "Ley N° 5016/14 Nacional de Tránsito y Seguridad Vial, Código Civil (Arts. 1833 y ss. Responsabilidad Civil) y Código Penal.",
            sampleDocumentTitle = "Denuncia administrativa de siniestro ante aseguradora",
            sampleDocumentBody =
                "Señores [Nombre de la Aseguradora] - Dpto. de Siniestros\n\n" +
                    "Por la presente denuncio el siniestro vial ocurrido en fecha [Fecha] a las [Hora] hs., en [Ubicación exacta], involucrando al vehículo asegurado chapa N° [Chapa], Póliza N° [Póliza].\n" +
                    "Adjunto copia del parte policial de la Comisaría N° [N°], registro de conducir vigente, cédula verde y fotografías de los daños.\n" +
                    "Solicito la asignación de inspector y cobertura conforme a las condiciones de póliza.\n\n" +
                    "Firma del Asegurado - Teléfono: [Número]"
        ),
        CitizenGuideArticle(
            id = "guide_consumidor",
            title = "Defensa del Consumidor (SEDECO): Garantías y Reclamos",
            topicTag = "Consumidor",
            summary = "Cómo reclamar productos defectuosos, cobros indebidos o publicidad engañosa ante comercios y la SEDECO.",
            steps = listOf(
                "Conserva factura legal, ticket, garantía escrita o capturas de oferta.",
                "Presenta tu reclamo escrito o digital al proveedor exigiendo reparación, cambio o devolución del importe.",
                "Si no responde satisfactoriamente, ingresa tu denuncia gratuita ante la Secretaría de Defensa del Consumidor (SEDECO)."
            ),
            applicableLaws = "Ley N° 1334/98 de Defensa del Consumidor y del Usuario.",
            sampleDocumentTitle = "Reclamo previo al proveedor por falla o cobro indebido",
            sampleDocumentBody =
                "Señores [Comercio / Proveedor]:\n" +
                    "En mi carácter de consumidor amparado por la Ley N° 1334/98, reclamo por [describir producto o servicio] adquirido en fecha [Fecha] según Factura N° [Número].\n" +
                    "Solicito el cumplimiento de la garantía legal / reintegro del importe abonado dentro de 5 días hábiles, bajo apercibimiento de formular denuncia ante la SEDECO.\n\n" +
                    "Firma y C.I. N°"
        )
    )

    val legalGlossary = listOf(
        LegalGlossaryTerm(
            term = "Preaviso",
            definition = "Comunicación anticipada que debe dar el empleador o el trabajador antes de dar por terminado el contrato laboral sin justa causa.",
            exampleInParaguay = "De 30 días (hasta 1 año de servicio) hasta 90 días (más de 10 años), según el Art. 87 del Código del Trabajo."
        ),
        LegalGlossaryTerm(
            term = "Plazo Fatal / Perentorio",
            definition = "Término procesal que no admite prórroga; su vencimiento extingue automáticamente la facultad procesal no ejercida.",
            exampleInParaguay = "El Art. 145 del Código Procesal Civil establece que los plazos legales y judiciales son perentorios e improrrogables."
        ),
        LegalGlossaryTerm(
            term = "Pagaré",
            definition = "Título de crédito por el cual una persona se obliga incondicionalmente a pagar una suma determinada de dinero en fecha cierta.",
            exampleInParaguay = "Habilita el juicio ejecutivo ante el Juzgado Civil o de Paz si permanece impago a su vencimiento."
        ),
        LegalGlossaryTerm(
            term = "Asistencia Alimentaria",
            definition = "Obligación periódica destinada a cubrir alimentación, salud, educación, vivienda y vestimenta de hijos menores.",
            exampleInParaguay = "Se tramita ante el Juzgado de la Niñez y Adolescencia conforme a la Ley N° 1680/01."
        ),
        LegalGlossaryTerm(
            term = "Amparo Constitucional",
            definition = "Garantía procesal urgente para proteger derechos constitucionales vulnerados o en peligro inminente sin otra vía ordinaria.",
            exampleInParaguay = "Previsto en el Art. 134 de la Constitución Nacional del Paraguay de 1992."
        ),
        LegalGlossaryTerm(
            term = "Habeas Data",
            definition = "Acción constitucional para conocer, actualizar, rectificar o suprimir datos personales en registros públicos o privados.",
            exampleInParaguay = "Art. 135 de la Constitución Nacional y Ley N° 6534/20 sobre datos crediticios."
        ),
        LegalGlossaryTerm(
            term = "Locación / Alquiler",
            definition = "Contrato por el cual una parte cede el uso temporal de un bien inmueble o mueble a cambio de un precio cierto en dinero.",
            exampleInParaguay = "Regulado en el Código Civil Paraguayo, Arts. 803 y siguientes."
        ),
        LegalGlossaryTerm(
            term = "Estabilidad Laboral",
            definition = "Protección que adquiere el trabajador tras 10 años ininterrumpidos con un mismo empleador, impidiendo el despido sin justa causa probada en juicio.",
            exampleInParaguay = "Art. 94 del Código del Trabajo del Paraguay."
        )
    )

    val commonProcedures = listOf(
        CitizenProcedureItem(
            id = "proc_mtess",
            title = "Denuncia y Conciliación Laboral",
            institution = "Ministerio de Trabajo (MTESS)",
            durationEstimate = "Audiencia entre 5 y 15 días hábiles",
            requirements = listOf("Cédula de identidad", "Datos de la empresa (Nombre/RUC/Dirección)", "Recibos o pruebas del vínculo"),
            steps = listOf(
                "Acudir a Mesa de Entradas de la Dirección de Trabajo o portal ciudadano MTESS.",
                "Declarar fecha de ingreso, salario y causa de desvinculación.",
                "Asistir a la audiencia de conciliación con el empleador."
            )
        ),
        CitizenProcedureItem(
            id = "proc_alimentos",
            title = "Solicitud de Pensión Alimentaria",
            institution = "Juzgado de la Niñez y Adolescencia / Defensoría",
            durationEstimate = "Cuota provisoria en los primeros días de iniciado",
            requirements = listOf("Certificado de nacimiento del niño", "Cédula del solicitante", "Datos de domicilio e ingresos del obligado"),
            steps = listOf(
                "Si no cuentas con abogado privado, acude a la Defensoría de la Niñez del Ministerio de la Defensa Pública (servicio gratuito).",
                "Presentar demanda con comprobantes básicos de necesidades escolares/médicas.",
                "Solicitar apertura de cuenta judicial en el Banco Nacional de Fomento (BNF) para depósitos."
            )
        ),
        CitizenProcedureItem(
            id = "proc_sedeco",
            title = "Reclamo de Defensa del Consumidor",
            institution = "SEDECO",
            durationEstimate = "10 a 30 días hábiles",
            requirements = listOf("Factura o comprobante de compra", "Cédula de identidad", "Captura o constancia de reclamo al proveedor"),
            steps = listOf(
                "Ingresar reclamo en www.sedeco.gov.py o sede presencial.",
                "Adjuntar pruebas digitales de la compra y falla.",
                "Participar en audiencia conciliatoria o resolución administrativa."
            )
        ),
        CitizenProcedureItem(
            id = "proc_antecedentes",
            title = "Certificado de Antecedentes Judiciales y Policiales",
            institution = "Poder Judicial (CSJ) / Policía Nacional",
            durationEstimate = "En el día (trámite en línea o presencial)",
            requirements = listOf("Cédula de identidad paraguaya vigente", "Comprobante de tasa judicial / arancel"),
            steps = listOf(
                "Generar orden de pago en Ingresos Judiciales o bocas de cobranza autorizadas.",
                "Retirar o descargar el certificado validado mediante código QR."
            )
        )
    )
}
