package com.example.data.repository

import com.example.data.model.CaseRecord
import com.example.data.model.CaseStatus
import com.example.data.model.DeadlineRecord
import com.example.data.model.LawArticle
import com.example.data.model.LegalField

object ParaguayanLawData {

    val paraguayanLaws: List<LawArticle> = listOf(
        LawArticle(
            id = "cn-137",
            codeName = "Constitución Nacional de 1992",
            articleNumber = "Art. 137",
            title = "De la Supremacía de la Constitución",
            field = LegalField.CONSTITUCIONAL,
            content = "La ley suprema de la República es la Constitución. Esta, los tratados, convenios y acuerdos internacionales aprobados y ratificados, las leyes dictadas por el Congreso y otras disposiciones jurídicas de inferior jerarquía, integran el derecho positivo nacional en el orden de prelación enunciado. Quienquiera que intente cambiar dicho orden al margen de los procedimientos previstos incurre en los delitos tipificados por la ley.",
            jurisprudenceQuote = "CSJ Sala Constitucional, A. y S. N° 341/2021: 'El control de constitucionalidad es difuso e inexcusable cuando colisiona una norma secundaria con preceptos de la Carta Magna.'"
        ),
        LawArticle(
            id = "cn-16",
            codeName = "Constitución Nacional de 1992",
            articleNumber = "Art. 16",
            title = "De la Defensa en Juicio",
            field = LegalField.CONSTITUCIONAL,
            content = "La defensa en juicio de las personas y de sus derechos es inviolable. Toda persona tiene derecho a ser juzgada por tribunales y jueces competentes, independientes e imparciales.",
            jurisprudenceQuote = "CSJ Sala Constitucional, A. y S. N° 588/2022: 'La notificación defectuosa de actos procesales decisorios cercena de manera insanable la garantía constitucional de la defensa en juicio.'"
        ),
        LawArticle(
            id = "cn-17",
            codeName = "Constitución Nacional de 1992",
            articleNumber = "Art. 17",
            title = "De los Derechos Procesales",
            field = LegalField.CONSTITUCIONAL,
            content = "En el proceso penal, o en cualquier otro del cual pudiera derivarse pena o sanción, toda persona tiene derecho a: 1) que sea presumida su inocencia; 2) que se le juzgue en juicio público; 3) que no se le condene sin juicio previo fundado en una ley anterior al hecho del proceso; 4) que no se le obligue a declarar contra sí misma.",
            jurisprudenceQuote = "CSJ Sala Penal, A. y S. N° 910/2023: 'El principio in dubio pro reo y la garantía de plazo razonable constituyen pilares de observancia obligatoria para los magistrados paraguayos.'"
        ),
        LawArticle(
            id = "cpc-145",
            codeName = "Código Procesal Civil - Ley 1337/88",
            articleNumber = "Art. 145",
            title = "Cómputo de los Plazos Procesales",
            field = LegalField.CIVIL_COMERCIAL,
            content = "Los plazos procesales empezarán a correr al día siguiente de la notificación respectiva. En los plazos fijados en días se computarán únicamente los días hábiles judiciales. Son inhábiles los sábados, domingos, feriados oficiales y aquellos declarados por la Corte Suprema de Justicia (feria judicial o asueto judicial). Los plazos que vencieren en día inhábil se considerarán prorrogados hasta el primer día hábil siguiente.",
            jurisprudenceQuote = "Tribunal de Apelación Civil y Comercial 2da Sala, Asunción: 'El cómputo de términos perentorios no incluye los días en que el juzgado suspende plazos por fallas en el expediente judicial electrónico.'"
        ),
        LawArticle(
            id = "cpc-396",
            codeName = "Código Procesal Civil - Ley 1337/88",
            articleNumber = "Art. 396",
            title = "Traslado de la Demanda y Plazo de Contestación",
            field = LegalField.CIVIL_COMERCIAL,
            content = "Presentada la demanda en la forma prescripta por el Art. 215, el juez dará traslado de ella al demandado para que la conteste dentro del plazo de diez y ocho (18) días en el proceso de conocimiento ordinario, bajo apercibimiento de tener por ciertos los hechos pertinentes expuestos en ella.",
            jurisprudenceQuote = "CSJ Sala Civil y Comercial, A. y S. N° 124/2024: 'El plazo de 18 días hábiles para contestar demanda ordinaria tiene carácter fatal e improrrogable, precluyendo el derecho con la sola expiración del plazo.'"
        ),
        LawArticle(
            id = "cpc-403",
            codeName = "Código Procesal Civil - Ley 1337/88",
            articleNumber = "Art. 403",
            title = "Excepciones Previas Admisibles",
            field = LegalField.CIVIL_COMERCIAL,
            content = "Las únicas excepciones admisibles en forma de previo y especial pronunciamiento son: incompetencia de jurisdicción, falta de personería en el demandante o demandado, litispendencia, defecto legal en la forma de proponer la demanda, cosa juzgada, transacción, prescripción y falta de acción manifiesta.",
            jurisprudenceQuote = "CSJ Sala Civil, A. y S. N° 76/2022: 'La excepción de prescripción debe ser analizada como de previo pronunciamiento siempre que no requiera diligenciamiento de pruebas complejas ajenas a la causa.'"
        ),
        LawArticle(
            id = "cpc-172",
            codeName = "Código Procesal Civil - Ley 1337/88",
            articleNumber = "Art. 172",
            title = "Caducidad o Perención de Instancia",
            field = LegalField.CIVIL_COMERCIAL,
            content = "Se producirá la caducidad de la instancia cuando no se instare el curso del proceso dentro del plazo de seis (6) meses en primera o única instancia, y de tres (3) meses en segunda o ulterior instancia. El plazo se computará desde la última notificación o actuación judicial que tuviere por objeto impulsar el procedimiento.",
            jurisprudenceQuote = "CSJ Sala Civil, A. y S. N° 451/2023: 'El impulso procesal corresponde a las partes; la inactividad durante el plazo legal de seis meses produce de pleno derecho la perención sin que quepa imputar omisiones a los actuarios salvo autos para sentencia.'"
        ),
        LawArticle(
            id = "cc-1834",
            codeName = "Código Civil Paraguayo - Ley 1183/85",
            articleNumber = "Art. 1834",
            title = "De la Responsabilidad Civil por Hechos Ilícitos",
            field = LegalField.CIVIL_COMERCIAL,
            content = "El que comete un acto ilícito queda obligado a indemnizar el daño causado. La culpa comprende tanto el dolo como la negligencia o impericia. El daño comprende el valor de la pérdida sufrida y el de la ganancia dejada de obtener por el damnificado (daño emergente y lucro cesante), así como la justa reparación del daño moral.",
            jurisprudenceQuote = "CSJ Sala Civil, A. y S. N° 312/2023: 'La cuantificación del daño moral en accidentes viales debe reflejar la alteración espiritual probada mediante elementos objetivos y pautas de equidad.'"
        ),
        LawArticle(
            id = "cc-659",
            codeName = "Código Civil Paraguayo - Ley 1183/85",
            articleNumber = "Art. 659",
            title = "Prescripción Liberatoria Ordinaria",
            field = LegalField.CIVIL_COMERCIAL,
            content = "Prescriben por diez (10) años todas las acciones personales que no tengan fijado por la ley un plazo menor. Prescriben a los dos (2) años las acciones de responsabilidad civil extracontractual y las derivadas del contrato de locación.",
            jurisprudenceQuote = "Tribunal de Apelación 3ra Sala Civil: 'La acción de indemnización nacida de accidente de tránsito prescribe inexorablemente a los 2 años computados desde el acaecimiento del hecho ilícito.'"
        ),
        LawArticle(
            id = "cl-91",
            codeName = "Código del Trabajo - Ley 213/93",
            articleNumber = "Art. 91",
            title = "Indemnización por Despido Injustificado",
            field = LegalField.LABORAL,
            content = "En caso de despido sin causa justificada dispuesto por el empleador, habiendo o no mediado preaviso, este deberá abonar al trabajador una indemnización equivalente a quince (15) días de salario por cada año de servicio o fracción superior a seis meses, calculada sobre el promedio de los salarios devengados por el trabajador durante los últimos seis meses del contrato.",
            jurisprudenceQuote = "CSJ Sala Civil y Laboral, A. y S. N° 218/2023: 'La base salarial para liquidar la indemnización del Art. 91 comprende remuneraciones ordinarias y complementarias habituales devengadas.'"
        ),
        LawArticle(
            id = "cl-87",
            codeName = "Código del Trabajo - Ley 213/93",
            articleNumber = "Art. 87",
            title = "Del Plazo de Preaviso Legal",
            field = LegalField.LABORAL,
            content = "El preaviso es obligatorio y deberá darse por escrito: a) De 30 días, después del período de prueba y hasta un año de servicio; b) De 45 días, de un año a cinco años de antigüedad; c) De 60 días, de cinco a diez años de antigüedad; d) De 90 días, de más de diez años de servicio. Durante el preaviso el trabajador gozará de una licencia remunerada de 2 horas diarias o un día a la semana para buscar nuevo empleo.",
            jurisprudenceQuote = "Tribunal del Trabajo Sala 1: 'La omisión del preaviso genera para la parte causante la obligación de abonar una indemnización sustitutiva equivalente al salario íntegro del período omitido.'"
        ),
        LawArticle(
            id = "cl-243",
            codeName = "Código del Trabajo - Ley 213/93",
            articleNumber = "Art. 243",
            title = "Del Aguinaldo o Remuneración Anual Complementaria",
            field = LegalField.LABORAL,
            content = "Queda establecida una remuneración anual complementaria o aguinaldo, equivalente a la doceava (1/12) parte de las remuneraciones devengadas durante el año calendario a favor del trabajador en todo concepto. Este beneficio es inembargable y deberá ser pagado antes del treinta y uno de diciembre de cada año, o al término de la relación laboral.",
            jurisprudenceQuote = "CSJ Sala Laboral: 'El aguinaldo proporcional integra de pleno derecho la liquidación final por despido o renuncia voluntaria, gozando de privilegio de primer orden en créditos laborales.'"
        ),
        LawArticle(
            id = "cna-93",
            codeName = "Código de la Niñez y la Adolescencia - Ley 1680/01",
            articleNumber = "Art. 93",
            title = "Del Deber y Medida Cautelar de Alimentos",
            field = LegalField.NINEZ_ADOLESCENCIA,
            content = "El padre y la madre tienen el deber de alimentar a sus hijos menores de edad. En caso de incumplimiento, el juez de la Niñez y la Adolescencia ordenará de oficio o a petición de parte una pensión alimenticia provisoria, decretando de inmediato el embargo sobre el salario o ingresos del alimentante, con retención directa por la patronal u oficina pagadora hasta un máximo del cincuenta por ciento (50%).",
            jurisprudenceQuote = "Juzgado de la Niñez 1er Turno Asunción: 'El interés superior del niño prima sobre cualquier dificultad procesal; la retención provisoria sobre el salario debe ejecutarse en 24 horas hábiles.'"
        ),
        LawArticle(
            id = "cp-192",
            codeName = "Código Penal Paraguayo - Ley 1160/97",
            articleNumber = "Art. 192",
            title = "Lesión de Confianza",
            field = LegalField.PENAL,
            content = "El que en base a una ley, a una resolución administrativa o judicial, o a un contrato, hubiera asumido la responsabilidad de proteger el patrimonio de otro, y causara un perjuicio patrimonial a este mediando violación de sus deberes de custodia, será castigado con pena privativa de libertad de hasta cinco años o con multa. En casos especialmente graves, la pena privativa de libertad podrá ser aumentada hasta diez años.",
            jurisprudenceQuote = "CSJ Sala Penal, A. y S. N° 615/2023: 'La configuración típica de la lesión de confianza exige comprobar la posición de garante sobre bienes ajenos y el daño patrimonial concreto ocasionado.'"
        ),
        LawArticle(
            id = "cpp-136",
            codeName = "Código Procesal Penal - Ley 1286/98",
            articleNumber = "Art. 136",
            title = "Duración Máxima del Procedimiento Penal",
            field = LegalField.PENAL,
            content = "Toda persona tendrá derecho a una resolución en tiempo razonable. El procedimiento ordinario tendrá una duración máxima de tres (3) años, contados desde la notificación del acta de imputación al procesado. Los plazos de suspensión o prórroga extraordinaria acordados por el Tribunal no podrán extender dicho límite fuera de los términos estrictamente autorizados por la ley penal.",
            jurisprudenceQuote = "CSJ Sala Penal, A. y S. N° 812/2022: 'El transcurso de los tres años sin que medie sentencia condenatoria firme impone la declaración inexcusable de extinción de la acción penal pública.'"
        )
    )

    fun sampleInitialCases(userId: String, nowMillis: Long = System.currentTimeMillis()): List<CaseRecord> = listOf(
        CaseRecord(
            id = "case-001",
            userId = userId,
            caseNumber = "N° 142/2026",
            title = "María Gómez c/ Grupo Inmobiliario del Este S.A. s/ Cumplimiento de Contrato",
            court = "Juzgado Civil y Comercial del 3er Turno - Capital",
            secretary = "Secretaría N° 5",
            judge = "Dr. Alejandro Vera Benítez",
            clientName = "María Gómez Franco",
            counterpartyName = "Grupo Inmobiliario del Este S.A.",
            legalField = LegalField.CIVIL_COMERCIAL.name,
            status = CaseStatus.PLAZO_URGENTE.name,
            encrypted = true,
            encryptionHash = "e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855",
            notes = "Plazo de contestación de excepciones previas vence en 2 días hábiles judiciales. Cédula notificada el martes.",
            documentsCount = 4,
            lastUpdatedMillis = nowMillis - 3600000L
        ),
        CaseRecord(
            id = "case-002",
            userId = userId,
            caseNumber = "N° 88/2026",
            title = "Carlos Ortiz c/ Logística Guaraní S.R.L. s/ Cobro de Guaraníes en Juicio Laboral",
            court = "Juzgado de Primera Instancia en lo Laboral 2do Turno",
            secretary = "Secretaría N° 3",
            judge = "Dra. Mirtha Cardozo",
            clientName = "Carlos Ortiz Benítez",
            counterpartyName = "Logística Guaraní S.R.L.",
            legalField = LegalField.LABORAL.name,
            status = CaseStatus.EN_TRAMITE.name,
            encrypted = true,
            encryptionHash = "a4b5c61287e91d149ffef4c8996fb92427ae41e4649b934ca495991b7852b999",
            notes = "Audiencia de conciliación y discusión fijada para el 15 de este mes. Liquidación agregada al folio 32.",
            documentsCount = 6,
            lastUpdatedMillis = nowMillis - 86400000L
        ),
        CaseRecord(
            id = "case-003",
            userId = userId,
            caseNumber = "N° 305/2025",
            title = "Ministerio Público c/ Rodrigo Almirón s/ Supuesto Hecho Punible de Estafa",
            court = "Juzgado Penal de Garantías N° 4 - Asunción",
            secretary = "Secretaría N° 7",
            judge = "Dr. Javier Villalba Gómez",
            clientName = "Asociación Mutual Médica (Víctima Querellante)",
            counterpartyName = "Rodrigo Almirón Bogado",
            legalField = LegalField.PENAL.name,
            status = CaseStatus.AUTOS_PARA_SENTENCIA.name,
            encrypted = true,
            encryptionHash = "7f83b1657ff1fc53b92dc18148a1d65dfc2d4b1fa3d677284addd200126d9069",
            notes = "Audiencia preliminar conclusa. Elevado a Juicio Oral y Público. Pendiente fijación de fecha por Tribunal de Sentencia.",
            documentsCount = 9,
            lastUpdatedMillis = nowMillis - 172800000L
        ),
        CaseRecord(
            id = "case-004",
            userId = userId,
            caseNumber = "N° 512/2025",
            title = "Laura Ferreira c/ Fernando Duarte s/ Asistencia Alimenticia",
            court = "Juzgado de la Niñez y la Adolescencia 1er Turno",
            secretary = "Secretaría N° 2",
            judge = "Dra. Carmen Mendoza",
            clientName = "Laura Ferreira Galeano",
            counterpartyName = "Fernando Duarte Rivas",
            legalField = LegalField.NINEZ_ADOLESCENCIA.name,
            status = CaseStatus.CONCLUIDO.name,
            encrypted = true,
            encryptionHash = "8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92",
            notes = "Sentencia Definitiva N° 45 firme. Se ordenó retención del 25% del salario mensual acreditado en BNF.",
            documentsCount = 3,
            lastUpdatedMillis = nowMillis - 604800000L
        ),
        CaseRecord(
            id = "case-005",
            userId = userId,
            caseNumber = "N° 19/2026",
            title = "Banco Continental S.A.E.C.A. c/ Agroganadera San Pedro s/ Juicio Ejecutivo",
            court = "Juzgado Civil y Comercial del 1er Turno - Capital",
            secretary = "Secretaría N° 1",
            judge = "Dr. Juan Manuel Caballero",
            clientName = "Agroganadera San Pedro S.A.",
            counterpartyName = "Banco Continental S.A.E.C.A.",
            legalField = LegalField.CIVIL_COMERCIAL.name,
            status = CaseStatus.APELACION.name,
            encrypted = true,
            encryptionHash = "4b227777d4dd1fc61c6f884f48641d02b4d121d3fd328cb08b5531fcacdabf8a",
            notes = "Recurso de apelación interpuesto contra A.I. de traba de embargo. Expediente en Tribunal de Apelación 1ra Sala.",
            documentsCount = 5,
            lastUpdatedMillis = nowMillis - 259200000L
        )
    )

    fun sampleInitialDeadlines(userId: String, nowMillis: Long = System.currentTimeMillis()): List<DeadlineRecord> = listOf(
        DeadlineRecord(
            id = "dl-001",
            userId = userId,
            caseId = "case-001",
            caseTitle = "María Gómez c/ Grupo Inmobiliario del Este S.A.",
            title = "Contestar Excepción Previa de Defecto Legal",
            description = "Plazo de 5 días hábiles conforme Art. 405 del C.P.C. Notificado por cédula digital.",
            dueDateMillis = nowMillis + (2 * 24 * 3600 * 1000L),
            businessDaysRemaining = 2,
            fatal = true,
            completed = false
        ),
        DeadlineRecord(
            id = "dl-002",
            userId = userId,
            caseId = "case-002",
            caseTitle = "Carlos Ortiz c/ Logística Guaraní S.R.L.",
            title = "Audiencia de Conciliación y Ofrecimiento de Pruebas",
            description = "Comparecencia personal de las partes o apoderados con facultad expresa. Juzgado Laboral 2do Turno.",
            dueDateMillis = nowMillis + (5 * 24 * 3600 * 1000L),
            businessDaysRemaining = 5,
            fatal = true,
            completed = false
        ),
        DeadlineRecord(
            id = "dl-003",
            userId = userId,
            caseId = "case-005",
            caseTitle = "Banco Continental c/ Agroganadera San Pedro",
            title = "Expresar Agravios en Alzada (Segunda Instancia)",
            description = "Plazo de 9 días hábiles judiciales ante Tribunal de Apelación Civil conforme Art. 417 C.P.C.",
            dueDateMillis = nowMillis + (8 * 24 * 3600 * 1000L),
            businessDaysRemaining = 8,
            fatal = true,
            completed = false
        ),
        DeadlineRecord(
            id = "dl-004",
            userId = userId,
            caseId = "case-001",
            caseTitle = "María Gómez c/ Grupo Inmobiliario del Este S.A.",
            title = "Presentar Pliego de Posiciones para Absolución",
            description = "Entregar sobre cerrado de posiciones en Secretaría N° 5 antes de la hora fijada para la audiencia.",
            dueDateMillis = nowMillis + (12 * 24 * 3600 * 1000L),
            businessDaysRemaining = 12,
            fatal = false,
            completed = false
        )
    )
}
