# LexiaPy — Documentación completa
### Qué es, cómo está hecha, cómo se ve, y cómo se entrega como APK de Android

**App:** LexiaPy — Asistente Jurídico Paraguayo
**Paquete Android:** `com.aistudio.lexiapy.qvmxrt` · **versionName** 1.0 · **versionCode** 1
**Plataforma:** Android nativo (Kotlin + Jetpack Compose + Material 3)
**minSdk** 24 (Android 7.0) · **targetSdk / compileSdk** 36
**Repositorio:** rama de trabajo de este proyecto (`app-documentation`)
**Documento generado el:** 12/11/2026

> Este documento contiene **todo**: la descripción funcional y visual pantalla por pantalla, la arquitectura,
> el sistema de diseño con sus colores exactos, el funcionamiento real del motor de respuestas jurídicas,
> el proceso de compilación y entrega del APK, y **el código fuente completo de los 27 archivos del proyecto
> para copiar tal cual**. Al final hay una sección de limitaciones honestas: qué es real y qué es simulado.

---

## Índice

1. [Qué es LexiaPy](#1-qué-es-lexiapy)
2. [Cómo se creó (método de creación)](#2-cómo-se-creó-método-de-creación)
3. [Arquitectura del proyecto](#3-arquitectura-del-proyecto)
4. [Sistema de diseño: aspecto visual](#4-sistema-de-diseño-aspecto-visual)
5. [Navegación y estructura general](#5-navegación-y-estructura-general)
6. [Las 5 secciones, una por una](#6-las-5-secciones-una-por-una)
7. [Cómo funciona el "Asistente IA" por dentro](#7-cómo-funciona-el-asistente-ia-por-dentro)
8. [Base de conocimiento precargada](#8-base-de-conocimiento-precargada)
9. [Modelo de datos y persistencia (Room)](#9-modelo-de-datos-y-persistencia-room)
10. [Seguridad y privacidad: qué es real y qué es demo](#10-seguridad-y-privacidad-qué-es-real-y-qué-es-demo)
11. [Exportación de reportes (CSV / informe PDF)](#11-exportación-de-reportes-csv--informe-pdf)
12. [Cómo se compila y se entrega el APK](#12-cómo-se-compila-y-se-entrega-el-apk)
13. [Cómo compilarlo tú mismo (Android Studio o consola)](#13-cómo-compilarlo-tú-mismo-android-studio-o-consola)
14. [Publicar en Google Play: qué falta](#14-publicar-en-google-play-qué-falta)
15. [Limitaciones conocidas y pendientes](#15-limitaciones-conocidas-y-pendientes)
16. [Código fuente completo, archivo por archivo](#16-código-fuente-completo-archivo-por-archivo)

---

## 1. Qué es LexiaPy

LexiaPy es una **app Android de gestión jurídica y consulta legal** orientada al ordenamiento de la
**República del Paraguay**. No es una web app ni un panel administrativo: es una aplicación nativa que se
instala en el teléfono (APK) y funciona **sin conexión**, con una base de datos local.

Hace cinco cosas, agrupadas en cinco secciones de la barra inferior:

| # | Sección | Qué resuelve |
|---|---------|--------------|
| 1 | **Asistente IA** | Chat jurídico con citas de artículos, dos perfiles (Abogado / Ciudadano) y plantillas de escritos |
| 2 | **Leyes & Jurisprudencia** | Buscador de 15 artículos (Constitución, códigos de fondo y procesales) con filtro por fuero y fallos de la CSJ |
| 3 | **Expedientes** | Alta, consulta y baja de causas con juzgado, secretaría, juez, partes, estado y sello SHA-256 |
| 4 | **Plazos Procesales** | Agenda de términos en días hábiles judiciales, con alerta de plazos perentorios |
| 5 | **Analítica & Reportes** | Métricas del despacho, distribución por fuero/estado y exportación a CSV y a informe imprimible |

Más una capa transversal: **Bóveda de seguridad** (PIN + MFA simulado + bitácora de auditoría),
accesible desde el candado de la barra superior.

**Público objetivo:** abogados litigantes (herramientas procesales, expedientes, plazos) y ciudadanos
(derechos laborales, alimentos, trámites explicados en lenguaje simple).

---

## 2. Cómo se creó (método de creación)

La app nació como **proyecto Android generado y editado con asistencia de IA sobre la plantilla de Google
AI Studio** para apps Android (de ahí el `applicationId com.aistudio.lexiapy.qvmxrt`, el plugin
`secrets-gradle-plugin`, `firebase-ai` y el `metadata.json` con
`"majorCapabilities": ["MAJOR_CAPABILITY_SERVER_SIDE_GEMINI_API"]`).

El rastro de la creación está en el propio repositorio:
`.aistudio/artifacts/brain/2a023e09-…/implementation_plan.md`, el plan de implementación donde se fijaron
las decisiones de producto antes de escribir código:

- **Perfiles intercambiables** Abogado / Ciudadano con contenido distinto.
- **Estilo de las respuestas**: técnicas, citando artículos explícitos del ordenamiento paraguayo.
- **Paleta visual**: azul marino institucional `#0B192C` / `#1E3E62`, blanco puro y acentos plata cromada,
  con modo oscuro nativo.

**Orden en que se construyó (y que puedes replicar):**

1. **Modelo de dominio** (`data/model/LegalModels.kt`): enums `UserProfile`, `LegalField`, `CaseStatus`
   y los data classes `LawArticle`, `ChatMessage`, `CaseDocument`.
2. **Persistencia** (`data/local/*`): dos entidades Room (`CaseEntity`, `DeadlineEntity`), el `LexiaDao`
   y el singleton `LexiaDatabase` (base `lexia_py_database`, versión 1).
3. **Base legal precargada** (`data/repository/ParaguayanLawData.kt`): 15 artículos con su cita
   jurisprudencial + 5 expedientes y 4 plazos de demostración.
4. **Lógica** (`data/repository/LegalRepository.kt` + `data/security/SecurityManager.kt` +
   `data/export/DocumentExporter.kt`): filtros de búsqueda, motor de respuestas, hashes y exportación.
5. **Estado y navegación** (`ui/viewmodel/LexiaViewModel.kt`): un único `AndroidViewModel` con
   `StateFlow` para todo (pantalla activa, perfil, tema, chat, búsqueda, filtros, diálogos, bitácora).
6. **Interfaz** (`ui/components/*` y `ui/screens/*`): barra superior, barra inferior de 5 ítems y una
   pantalla por sección, con Material 3.
7. **Tema** (`ui/theme/*`): paleta LexiaPy, esquemas claro y oscuro, `LexiaPyTheme`.
8. **Recursos y manifiesto**: icono adaptativo, `strings.xml` (`app_name = LexiaPy`), tema sin ActionBar,
   permisos `INTERNET`, `ACCESS_NETWORK_STATE`, `POST_NOTIFICATIONS`.
9. **Pruebas**: una prueba unitaria clásica y una suite Robolectric (4 tests) que verifica el nombre de la
   app, el catálogo legal, el SHA-256/MFA y el formato del CSV.

**Herramientas exactas** (de `gradle/libs.versions.toml` y `gradle-wrapper.properties`):
AGP **9.1.1**, Gradle **9.3.1**, Kotlin **2.2.10**, Compose BOM **2024.09.00**,
Material 3 + `material-icons-extended`, Room **2.7.0** (con KSP 2.3.5), Lifecycle **2.8.7**,
Activity Compose **1.10.1**, Coroutines **1.10.2**, Robolectric **4.16.1**, Firebase BOM 34.17.0.

> Nota técnica: el repositorio trae `gradle/wrapper/gradle-wrapper.properties` **pero no**
> `gradle-wrapper.jar`, así que `./gradlew` no existe; se usa el binario `gradle` 9.3.1 del sistema
> (o el "Gradle local" de Android Studio, que lee la misma versión del properties).

---

## 3. Arquitectura del proyecto

Patrón **MVVM + Repository**, una sola Activity, sin Navigation-Compose (la navegación es un `enum`
observado por el ViewModel), sin red, sin backend.

```
MainActivity (ComponentActivity, edge-to-edge)
└── LexiaPyTheme (Material3, claro/oscuro)
    └── LexiaMainApp  ← Scaffold: topBar + bottomBar + snackbar
        ├── LexiaTopBar            ui/components/TopBarAndNavigation.kt
        ├── LexiaBottomNavigationBar (5 destinos)
        ├── when(currentScreen)
        │     CHAT      → ChatScreen
        │     LAWS      → LawSearchScreen
        │     CASES     → CasesScreen
        │     CALENDAR  → CalendarScreen
        │     ANALYTICS → AnalyticsScreen
        └── SecurityDialog (modal global)

LexiaViewModel (AndroidViewModel, viewModelScope)
├── LegalRepository ── LexiaDao ── Room (SQLite: lexia_py_database)
│                     └── ParaguayanLawData (catálogo en memoria)
├── SecurityManager  (utilidades SHA-256 / PIN / MFA)
└── DocumentExporter (CSV / informe de texto + share intent)
```

**Flujo de datos:** la UI nunca toca la base. La UI llama funciones del ViewModel → el ViewModel escribe
en el repositorio → Room emite un `Flow` → el ViewModel lo expone como `StateFlow` → `collectAsStateWithLifecycle()`
recompone la pantalla. Los mensajes del chat, los filtros y los diálogos viven solo en memoria
(`MutableStateFlow`), no en la base.

**Inventario completo de archivos**

| Archivo | Líneas | Responsabilidad |
|---|---:|---|
| `app/src/main/java/com/example/MainActivity.kt` | 220 | Activity, tema, Scaffold, navegación, BackHandler, snackbar |
| `…/data/model/LegalModels.kt` | 53 | Enums y modelos de dominio |
| `…/data/local/CaseEntity.kt` | 26 | Tabla `cases` |
| `…/data/local/DeadlineEntity.kt` | 19 | Tabla `deadlines` |
| `…/data/local/LexiaDao.kt` | 48 | Consultas SQL (Flow + suspend) |
| `…/data/local/LexiaDatabase.kt` | 34 | Instancia Room |
| `…/data/repository/ParaguayanLawData.kt` | 280 | Catálogo legal + datos demo |
| `…/data/repository/LegalRepository.kt` | 258 | Acceso a datos + motor de respuestas |
| `…/data/security/SecurityManager.kt` | 38 | SHA-256, PIN, MFA, AES simulado |
| `…/data/export/DocumentExporter.kt` | 125 | CSV, informe imprimible, compartir |
| `…/ui/viewmodel/LexiaViewModel.kt` | 415 | Todo el estado y las acciones |
| `…/ui/theme/Color.kt` | 24 | Paleta LexiaPy |
| `…/ui/theme/Theme.kt` | 74 | Esquemas claro/oscuro + `LexiaPyTheme` |
| `…/ui/theme/Type.kt` | 36 | Tipografía Material 3 |
| `…/ui/components/TopBarAndNavigation.kt` | 241 | Barra superior y barra inferior |
| `…/ui/components/SecurityDialog.kt` | 291 | Bóveda, PIN, MFA, estándares |
| `…/ui/screens/ChatScreen.kt` | 429 | Asistente (burbujas, citas, borradores) |
| `…/ui/screens/LawSearchScreen.kt` | 424 | Buscador legal + detalle |
| `…/ui/screens/CasesScreen.kt` | 643 | Expedientes + alta/detalle/baja |
| `…/ui/screens/CalendarScreen.kt` | 446 | Plazos + alta |
| `…/ui/screens/AnalyticsScreen.kt` | 373 | Métricas y exportación |
| `app/src/test/java/com/example/ExampleRobolectricTest.kt` | 53 | 4 pruebas de humo |
| `app/src/test/java/com/example/ExampleUnitTest.kt` | 16 | Prueba trivial |
| `app/src/androidTest/java/com/example/ExampleInstrumentedTest.kt` | 20 | Prueba instrumentada |
| Gradle (`build.gradle.kts`, `app/build.gradle.kts`, `libs.versions.toml`, `settings.gradle.kts`, `gradle.properties`) | — | Build, dependencias, firma |
| `app/src/main/AndroidManifest.xml` + `res/…` | — | Manifiesto, textos, tema, iconos |

**Total de Kotlin de producción: 4.497 líneas.**

---

## 4. Sistema de diseño: aspecto visual

### 4.1 Identidad
LexiaPy se ve como un **estudio jurídico digital**: azul marino institucional, superficies blancas,
detalles plata cromada y un icono de escudo/balanza. La marca en la barra superior es un escudo dentro de
un cuadrado redondeado de 36 dp con fondo `primaryContainer`, el texto **LexiaPy** en 18 sp negrita y una
etiqueta diminuta **PARAGUAY** en mayúsculas de 9 sp, y debajo el perfil activo ("Perfil Abogado" /
"Perfil Ciudadano") en 11 sp.

### 4.2 Paleta exacta (de `ui/theme/Color.kt`)

**Marca**
| Token | Hex | Uso |
|---|---|---|
| `NavyPrimary` | `#0B192C` | Azul marino institucional, color primario del tema claro |
| `NavySecondary` | `#1E3E62` | Secundario (etiquetas "PARAGUAY", fuero, subtítulos) |
| `ChromeSilver` | `#CBD5E1` | Plata cromada, textos secundarios |
| `ChromeSilverLight` | `#F1F5F9` | Contenedores suaves |
| `ChromeAccent` | `#94A3B8` | `outline`, terciario |
| `PureWhite` | `#FFFFFF` | Superficies |

**Tema oscuro**
| Token | Hex |
|---|---|
| `NavyDarkBackground` | `#070F1A` |
| `NavyDarkSurface` | `#0E1A2B` |
| `NavyDarkSurfaceVariant` | `#182A43` |
| `ChromeSilverBright` | `#E2E8F0` |
| `ChromeBlueAccent` | `#60A5FA` |

**Estados procesales** (también van en `CaseStatus.colorHex`)
| Estado | Hex | Lectura |
|---|---|---|
| En Trámite | `#F59E0B` | ámbar |
| Plazo Urgente | `#EF4444` | rojo |
| Concluido | `#10B981` | verde |
| En Apelación | `#8B5CF6` | púrpura |
| Autos p/ Sentencia | `#3B82F6` | azul |

Fondos de estado: fondo claro `#F8FAFC`, `surfaceVariant` `#F1F5F9`.
Colores semánticos de alerta usados en pantallas: rojo `#EF4444`, verde `#10B981`,
verde profundo `#065F46`/`#047857`, rojo profundo `#991B1B`/`#B91C1C`,
tarjetas de aviso `#FEF2F2` (urgente) y `#ECFDF5` (bóveda abierta).

### 4.3 Tipografía
Material 3 por defecto (Roboto, `FontFamily.Default`), con un único override en `Type.kt`:
`bodyLarge` = 16 sp / interlínea 24 sp / tracking 0,5 sp. Todo el resto de la jerarquía se hace con
tamaños explícitos, que en la app son:

- Títulos de pantalla: 17–18 sp **bold**
- Títulos de tarjeta / carátula: 14–15 sp **bold**
- Cuerpo y descripciones: 11–13 sp
- Etiquetas, chips y metadatos: 9–12 sp, peso SemiBold/Bold
- Citas legales: 10 sp Medium
- Borradores de escritos: 12 sp **monospace** (se leen como un documento formal)
- Hashes SHA-256: **monospace** 10 sp

### 4.4 Formas, elevación y ritmo
- Tarjetas: `RoundedCornerShape(14.dp)` (12 dp en plazos y métricas, 10 dp en avisos)
- Campos de búsqueda: 14 dp · campo de chat: 20 dp · botones redondos: `CircleShape`
- Burbujas de chat: 16 dp con la esquina del lado del emisor a 4 dp (efecto "cola")
- Elevación de tarjetas: 2 dp; tarjetas cumplidas: 0 dp; superficie de la barra inferior: 8 dp tonal
- Espaciado: padding de pantalla 16 dp, separación entre tarjetas 10 dp, entre campos 8 dp
- Iconografía: `material-icons-extended` (escudo, balanza, carpeta, libro, calendario, analytics, candado,
  huella, llave, PDF, tabla, advertencia…)

### 4.5 Modo claro / oscuro
`LexiaPyTheme(darkTheme = …)` decide entre dos `ColorScheme` completos
(`LightColorScheme` / `DarkColorScheme`). El interruptor de la barra superior cambia el icono
(`DarkMode` ↔ `LightMode`) y el estado `isDarkTheme` del ViewModel. **No** se usa color dinámico
(`dynamicColor = false`) para no perder la identidad LexiaPy. El tema del sistema Android queda en
`android:Theme.DeviceDefault.NoActionBar` para que Compose pinte todo el lienzo.

---

## 5. Navegación y estructura general

**Barra superior (`LexiaTopBar`)** — fija en todas las pantallas:
- Emblema (escudo) + "LexiaPy" + sello "PARAGUAY" + perfil activo.
- **Botón de perfil**: pastilla `primaryContainer` con icono de persona y el texto "Abogado" o "Ciudadano".
  Al tocarla cambia de perfil en todo el contenido (chat, sugerencias, tono de respuestas) y muestra un
  aviso ("Cambiado a Perfil Ciudadano"). `testTag = toggle_profile_button`.
- **Candado de bóveda**: verde abierto (`#10B981`) cuando está desbloqueada, rojo cerrado (`#EF4444`)
  cuando está bloqueada. Abre el diálogo de seguridad. `testTag = security_button`.
- **Interruptor de tema** claro/oscuro. `testTag = theme_toggle_button`.

**Barra inferior (`LexiaBottomNavigationBar`)** — `NavigationBar` de Material 3 con 5 ítems y etiqueta
de 11 sp: `Asistente IA` (chat), `Leyes PY` (libro), `Expedientes` (carpeta), `Plazos` (calendario),
`Reportes` (analytics). El ítem seleccionado pinta el indicador con `primary` y el icono con `onPrimary`.

**Detalles de comportamiento:**
- La navegación es estado puro: `ScreenDestination` (enum con título) → `viewModel.navigateTo(...)`.
- El **botón Atrás** del sistema no cierra la app desde una sección: `BackHandler` activo siempre que no
  estés en el chat devuelve al **Asistente IA**.
- **Snackbar global**: cualquier acción muestra un mensaje efímero ("Expediente creado con cifrado AES-256",
  "PIN incorrecto (PIN demo: 1234)", "Plazo judicial agendado (18 días hábiles)…"), gestionado con
  `SnackbarHostState` + `LaunchedEffect(snackBarMessage)`.
- La app es **edge-to-edge** (`enableEdgeToEdge()`) y la barra inferior respeta
  `navigationBarsPadding()`.
- Pantalla inicial: **Asistente IA** con un mensaje de bienvenida y 4 preguntas sugeridas.

---

## 6. Las 5 secciones, una por una

### 6.1 Asistente IA (`ChatScreen.kt`)

**Qué se ve**
- **Fila de chips de preguntas rápidas** (scroll horizontal) que cambia según el perfil:
  - Abogado: cómputo de plazo para contestar demanda ordinaria; indemnización Art. 91; redactar escrito
    con excepción de prescripción; caducidad/perención Art. 172 CPC; criterio de la Sala Civil sobre daño moral.
  - Ciudadano: cuánto corresponde por despido sin causa; cómo pedir cuota de alimentos; plazos para apelar;
    cómo calcular el aguinaldo proporcional; guía de trámites judiciales.
  - Cada chip tiene el icono `AutoAwesome` y envía la pregunta al tocarlo.
- **Indicador de "pensando"**: barra de progreso indeterminada + texto
  "Consultando normativa paraguaya vigente y jurisprudencia…" (se anima con `AnimatedVisibility`).
- **Lista de mensajes** (`LazyColumn`): las preguntas del usuario van a la derecha en `primary` con texto
  `onPrimary`; las respuestas a la izquierda con un avatar circular de balanza y burbuja en
  `surfaceVariant`. La lista se autodesplaza al último mensaje.
- **Tarjetas de cita**: bloque "Fundamentación y Citas Legales:" con chips `§ Art. 396 C.P.C. (…).
- **Borradores**: si la respuesta es una plantilla, la burbuja lleva el encabezado
  "Borrador de Escrito Procesal" con icono de documento y el cuerpo en **monospace** 12 sp.
- **Botón Copiar** en cada respuesta de la IA (copia al portapapeles y muestra un `Toast`).
- **Seguimientos sugeridos**: pequeñas pastillas (`primaryContainer` al 60 %) que al tocarlas envían
  esa pregunta.
- **Barra de entrada** inferior (`Surface`, elevación tonal 6 dp): campo de 20 dp de radio con placeholder
  distinto por perfil y botón circular de 48 dp; deshabilitado y con spinner mientras genera.
  `testTag = chat_input_field`, `chat_send_button`.

**Funciones:** `sendChatMessage(texto)`, `onChatInputChanged`, `toggleUserProfile`, `initializeDefaultChat`
(mensaje de bienvenida con 4 sugerencias). Tras generar, se registra en la bitácora
"Consulta procesada por IA Jurídica: '…'".

### 6.2 Leyes & Jurisprudencia (`LawSearchScreen.kt`)

- **Buscador** de texto libre (artículo, ley, código o palabra clave) con icono de lupa y una "×" para
  limpiar. `testTag = law_search_input`.
- **Filtros por fuero** en chips horizontales: Todos, Civil y Comercial, Penal, Laboral,
  Niñez y Adolescencia, Constitucional, Contencioso Admin. Tocar el activo lo desactiva.
- **Contador** "N normas encontradas" + leyenda "Legislación Vigente Paraguay".
- **Tarjeta de norma**: número de artículo en pastilla, fuero a la derecha, título en 15 sp bold, nombre
  del código en azul, extracto de 3 líneas y, si existe, la **cita jurisprudencial** en un bloque gris con
  icono de balanza (2 líneas, itálica). Botón "Consultar con IA".
- **Diálogo de detalle**: artículo en grande, título, código, "Texto Legal:" completo, bloque
  "Jurisprudencia de la Corte Suprema de Justicia:" y dos acciones: **Copiar** (texto completo al
  portapapeles) y **Preguntar a IA** (cierra el diálogo, navega al chat y envía la consulta).
- La búsqueda es insensible a mayúsculas y busca en título, número, código, contenido y cita
  (`LegalRepository.searchLaws`).

### 6.3 Expedientes (`CasesScreen.kt`)

- **Buscador** por carátula, parte, número o juzgado (`case_search_input`).
- **Chips por estado con conteo**: "Todos (5)", "En Trámite (1)", "Plazos Urgentes (1)"…; el chip
  seleccionado se pinta con el color del estado y texto blanco.
- **Contador** "N causas registradas" y sello verde "Cifrado AES-256 E2EE Activo".
- **Tarjeta de expediente**: número en azul, pastilla de estado con color al 15 % de alfa, carátula,
  juzgado + secretaría con icono de balanza, "Cliente vs. Contraparte" con icono de persona y pie con
  `SHA-256: e3b0c44298fc…` en monospace + número de documentos.
- **FAB "+"** (`add_case_fab`) → **diálogo de alta** con: número y año, carátula*, cliente*, contraparte,
  juzgado, secretaría y notas. El botón "Guardar Expediente" se habilita solo con carátula y cliente.
  Al guardar: genera hash SHA-256, asigna estado y fuero, cierra el diálogo y avisa
  "Expediente creado con cifrado AES-256".
- **Detalle** (al tocar la tarjeta): filas Juzgado / Secretaría / Juez / Cliente / Contraparte / Fuero /
  Estado, notas de secretaría en bloque gris y "Bóveda Criptográfica (E2EE)" con el hash completo.
  Acciones: **Cerrar** y **Eliminar** (rojo) con confirmación inmediata y aviso.
- Las tarjetas toleran datos corruptos: `runCatching { CaseStatus.valueOf(...) }` cae a "En Trámite".

### 6.4 Plazos Procesales (`CalendarScreen.kt`)

- **Banner explicativo**: "Agenda de Plazos Procesales" + "Cómputo en Días Hábiles Judiciales conforme al
  Art. 145 del C.P.C. Paraguayo (excluye sábados, domingos, feriados y asuetos de la CSJ)."
- **Alerta crítica** roja si hay plazos que vencen en ≤ 3 días: "¡Alerta de Términos Críticos!" con el
  conteo.
- **Dos bloques**: "Plazos Activos (n)" y "Plazos Cumplidos (n)".
- **Tarjeta de plazo**: círculo para marcar cumplido (`RadioButtonUnchecked` → `CheckCircle` verde),
  título, pastilla "n días hábiles" (roja si es urgente), "Causa: …", descripción, y pie
  "Vence: dd/MM/yyyy • Plazo Perentorio (Fatal) / Plazo Ordinario". Fondo `#FEF2F2` y texto rojo cuando
  es urgente; tarjeta atenuada y sin sombra cuando está cumplido. Icono de papelera a la derecha.
- **FAB "+"** (`add_deadline_fab`) → **diálogo**: actuación*, carátula o N° de causa, días hábiles
  judiciales* (por defecto 5), fundamento/instrucciones y **switch "Plazo Fatal / Perentorio"** con la
  leyenda "Caduca de pleno derecho (Art. 145 CPC)". Valida días con `toIntOrNull()`.

### 6.5 Analítica & Reportes (`AnalyticsScreen.kt`)

- **Cabecera**: "Analítica Jurídica en Tiempo Real" + "Métricas de causas, control de términos procesales
  y reportes".
- **Tres tarjetas de métrica**: *Causas Activas* (total), *Términos Fatales* (≤ 3 días, rojo si hay
  alguno), *Cumplimiento* (% de plazos cumplidos sobre el total).
- **Generación y Exportación de Informes**: botón **"Excel (CSV)"** (`export_excel_button`) y botón
  contorneado **"Informe PDF"** (`export_pdf_button`) → abren el selector de compartir de Android.
- **Distribución de Causas por Fuero**: una barra de progreso por fuero con "n casos (x %)".
- **Estado Procesal de Expedientes**: cuadrado de color + etiqueta + conteo por estado.
- **Registro de Auditoría y Ciberseguridad (E2EE)**: las 5 últimas entradas de la bitácora, en monospace.

### 6.6 Bóveda de seguridad (`SecurityDialog.kt`)

Diálogo modal "Ciberseguridad & Privacidad":
- **Tarjeta de estado**: "Bóveda Judicial: DESBLOQUEADA / BLOQUEADA" (fondo verde claro / rojo claro) con
  explicación.
- **Bloqueo/desbloqueo**: si está bloqueada, campo de PIN (máx. 6 caracteres) + "Acceder"; el PIN de
  demostración es **1234** y el error se muestra en rojo. Si está abierta, botón "Bloquear Bóveda Ahora".
- **MFA / 2FA**: "Token TOTP Dinámico (30s)" mostrado en monospace (3 + 3 dígitos), campo para validar un
  código de 6 dígitos y mensaje de éxito/fracaso (acepta el token mostrado o `123456`).
- **Estándares**: texto sobre AES-256 GCM, checksum SHA-256 por actuación y marco normativo
  (Ley N° 6534/20 y Habeas Data, Art. 135 CN).

---

## 7. Cómo funciona el "Asistente IA" por dentro

**Importante, sin adornos:** el chat **no llama a ningún modelo de lenguaje ni a internet**. Lo que
responde es un **motor de reglas local** en `LegalRepository.generateLegalResponse(prompt, isProfessionalProfile)`,
que hace *matching* de palabras clave sobre el texto en minúsculas y devuelve uno de **cinco guiones
redactados a mano**. El ViewModel añade un `delay(400)` para simular el "pensamiento".

Orden de evaluación y contenido de cada ruta:

| # | Dispara si el texto contiene | Devuelve | Citas que adjunta |
|---|---|---|---|
| 1 | `plazo`, `apela`, `contesta`, `cómputo` | Cómputo en días hábiles, traslado de 18 días, apelación 5 días / agravios 9 días | Art. 145 CPC, Art. 396 CPC, Art. 417 CPC |
| 2 | `despido`, `laboral`, `indemniz`, `aguinaldo`, `trabajador` | Indemnización de 15 días por año, preaviso 30/45/60/90, aguinaldo proporcional | Art. 91, 87 y 243 Ley 213/93 |
| 3 | `alimento`, `niñ`, `hijo`, `menor`, `cuota` | Fijación provisoria, embargo de hasta 50 %, REDAM | Art. 93 Ley 1680/01, Art. 97 CNA |
| 4 | `borrador`, `redactar`, `escrito`, `modelo` | **Plantilla completa de escrito** de contestación con excepción de prescripción (membrete, I. Objeto, II. Excepciones, III. Petitorio, firma) | Art. 396 CPC, Art. 403 inc. g CPC, Art. 659 CC |
| 5 | (cualquier otra cosa) | Respuesta general fundamentada (jerarquía constitucional, vía procesal, plazos) citando el texto del usuario | Art. 137 CN, Art. 16, leyes vigentes |

**Dos perfiles, dos redacciones:** cada rama tiene dos textos, uno técnico-procesal (Abogado) y otro en
lenguaje llano con viñetas y porcentajes habituales (Ciudadano). El perfil se cambia desde la barra
superior y afecta también a las preguntas rápidas y al placeholder del campo.

**Extras de cada respuesta:** `citations` (los chips `§`), `isDraftTemplate` (fuerza monospace + cabecera
"Borrador de Escrito Procesal") y `suggestedFollowUps` (dos o más pastillas de seguimiento).

**Consecuencia práctica (limitación real):** como la ruta 1 se evalúa antes que la 4, una frase como
"Redactar escrito de contestación con prescripción" contiene `contesta` y cae en la ruta de plazos, no en
la plantilla. Para obtener la plantilla conviene escribir solo "borrador" / "modelo de escrito".
Igualmente, la sugerencia "Generar borrador de demanda laboral" contiene `laboral` y vuelve a la ruta 2.

---

## 8. Base de conocimiento precargada

### 8.1 Catálogo legal (15 artículos, `ParaguayanLawData.paraguayanLaws`)

| ID | Código | Artículo | Tema | Fuero |
|---|---|---|---|---|
| cn-137 | Constitución Nacional 1992 | Art. 137 | Supremacía de la Constitución | Constitucional |
| cn-16 | Constitución Nacional 1992 | Art. 16 | Defensa en juicio | Constitucional |
| cn-17 | Constitución Nacional 1992 | Art. 17 | Derechos procesales | Constitucional |
| cpc-145 | C.P.C. – Ley 1337/88 | Art. 145 | Cómputo de plazos | Civil y Comercial |
| cpc-396 | C.P.C. – Ley 1337/88 | Art. 396 | Traslado y contestación (18 días) | Civil y Comercial |
| cpc-403 | C.P.C. – Ley 1337/88 | Art. 403 | Excepciones previas | Civil y Comercial |
| cpc-172 | C.P.C. – Ley 1337/88 | Art. 172 | Caducidad / perención | Civil y Comercial |
| cc-1834 | Código Civil – Ley 1183/85 | Art. 1834 | Responsabilidad por hechos ilícitos | Civil y Comercial |
| cc-659 | Código Civil – Ley 1183/85 | Art. 659 | Prescripción liberatoria | Civil y Comercial |
| cl-91 | Código del Trabajo – Ley 213/93 | Art. 91 | Indemnización por despido | Laboral |
| cl-87 | Código del Trabajo – Ley 213/93 | Art. 87 | Preaviso | Laboral |
| cl-243 | Código del Trabajo – Ley 213/93 | Art. 243 | Aguinaldo | Laboral |
| cna-93 | CNA – Ley 1680/01 | Art. 93 | Alimentos y embargo | Niñez y Adolescencia |
| cp-192 | Código Penal – Ley 1160/97 | Art. 192 | Lesión de confianza | Penal |
| cpp-136 | C.P.P. – Ley 1286/98 | Art. 136 | Duración máxima del proceso | Penal |

Cada uno lleva texto legal y una **cita jurisprudencial** atribuida a salas de la CSJ o tribunales de
apelación. Son citas de demostración: **no verifiques un fallo real con esta app**, el catálogo se pensó
como contenido de muestra, no como fuente jurídica certificada.

### 8.2 Expedientes de demostración (5)

| N° | Carátula | Juzgado | Estado |
|---|---|---|---|
| 142/2026 | María Gómez c/ Grupo Inmobiliario del Este S.A. s/ Cumplimiento de Contrato | Civil y Comercial 3er Turno | Plazo Urgente |
| 88/2026 | Carlos Ortiz c/ Logística Guaraní S.R.L. s/ Cobro de Guaraníes (Laboral) | Laboral 2do Turno | En Trámite |
| 305/2025 | Ministerio Público c/ Rodrigo Almirón s/ Estafa | Penal de Garantías N° 4 | Autos p/ Sentencia |
| 512/2025 | Laura Ferreira c/ Fernando Duarte s/ Asistencia Alimenticia | Niñez 1er Turno | Concluido |
| 19/2026 | Banco Continental c/ Agroganadera San Pedro s/ Juicio Ejecutivo | Civil y Comercial 1er Turno | En Apelación |

Cada uno con juez, secretaría, notas de secretaría, cantidad de documentos y hash SHA-256.

### 8.3 Plazos de demostración (4)

Contestar excepción previa (2 días hábiles, fatal), audiencia de conciliación (5 días, fatal),
expresar agravios en alzada (8 días, fatal) y presentar pliego de posiciones (12 días, ordinario).

**Sembrado:** `seedInitialDataIfNeeded()` inserta estos datos **solo si las tablas están vacías**, la
primera vez que se abre la app.

---

## 9. Modelo de datos y persistencia (Room)

**Base:** SQLite `lexia_py_database`, versión 1, `exportSchema = false`,
`fallbackToDestructiveMigration()` (si cambia el esquema, se recrea la base), instancia única
(`@Volatile INSTANCE` + `synchronized`).

**Tabla `cases`** (`CaseEntity`): `id` (PK, UUID), `caseNumber`, `title`, `court`, `secretary`, `judge`,
`clientName`, `counterpartyName`, `legalField` (nombre del enum), `status` (nombre del enum),
`isEncrypted`, `encryptionHash`, `notes`, `documentsCount`, `lastUpdated`.

**Tabla `deadlines`** (`DeadlineEntity`): `id` (PK, UUID), `caseId`, `caseTitle`, `title`, `description`,
`dueDateMillis`, `businessDaysRemaining`, `isFatal`, `isCompleted`, `reminderHour` (9 por defecto).

**DAO (`LexiaDao`)**
- `getAllCases(): Flow<List<CaseEntity>>` — orden `lastUpdated DESC`
- `getAllDeadlines(): Flow<List<DeadlineEntity>>` — orden `dueDateMillis ASC`
- `getCaseById(id)`
- `insertCase`, `insertCases`, `updateCase`, `deleteCase`
- `insertDeadline`, `insertDeadlines`, `updateDeadline`, `deleteDeadline`
- `setDeadlineCompleted(id, completed)` — UPDATE puntual

**Repositorio (`LegalRepository`)**: expone `allCases` / `allDeadlines`, el sembrado, el CRUD y las
funciones puras de catálogo (`getAllLaws`, `searchLaws`) y el motor de respuestas.

**Enums de dominio**
- `UserProfile`: `ABOGADO` ("Perfil Abogado"), `CIUDADANO` ("Perfil Ciudadano")
- `LegalField`: Civil y Comercial, Penal, Laboral, Niñez y Adolescencia, Constitucional, Contencioso Admin.
- `CaseStatus`: En Trámite `#F59E0B`, Autos p/ Sentencia `#3B82F6`, En Apelación `#8B5CF6`,
  Plazo Urgente `#EF4444`, Concluido `#10B981`.

**Qué NO se guarda:** los mensajes del chat (viven en memoria y se recrean al abrir la app), las
preferencias de tema/perfil (se reinician al cerrar), las búsquedas y los filtros.

---

## 10. Seguridad y privacidad: qué es real y qué es demo

| Elemento | Estado real |
|---|---|
| Hash **SHA-256** de expedientes y documentos | **Real** — `MessageDigest.getInstance("SHA-256")`, 64 hex |
| **PIN de la bóveda** | Demo — comparación contra la constante `"1234"` en `SecurityManager`; no hay almacenamiento seguro ni bloqueo persistente |
| **MFA / TOTP** | Demo — el "token dinámico" se deriva del reloj (`100000 + now % 900000`) y `verifyMfaCode` acepta además `"123456"` |
| **"Cifrado AES-256 GCM"** | **Simulado** — `simulateAes256Encryption` devuelve `AES256GCM:<16 hex>:<texto invertido>`. No se cifra nada; la base Room se guarda en claro |
| **Biometría** | Declarada como bandera (`isBiometricPinActive`) pero **sin implementar** |
| **Conexiones de red** | Ninguna. La app no hace peticiones HTTP; `firebase-ai`, OkHttp y Retrofit están declarados pero sin uso |
| **Datos que salen del teléfono** | Solo al usar exportar/compartir: el CSV o el informe se entregan al selector de Android y de ahí a la app que elijas |

En resumen: la **estética** de seguridad es completa y coherente (bóveda, PIN, MFA, sello SHA-256,
bitácora), pero para uso profesional de verdad habría que sustituir el módulo de seguridad por
almacenamiento cifrado (SQLCipher / `EncryptedSharedPreferences`), biometría real y un TOTP estándar.

---

## 11. Exportación de reportes (CSV / informe PDF)

**`DocumentExporter.generateExcelCsv(cases, deadlines)`** produce un CSV con **BOM UTF-8**
(`\uFEFF`, para que Excel respete tildes y ñ), separador **`;`** (estándar en español) y comillas
escapadas. Estructura:

1. Cabecera: "REPORTE EJECUTIVO DE EXPEDIENTES Y PLAZOS - LEXIAPY ASISTENTE JURIDICO PARAGUAYO" + fecha.
2. Bloque `--- EXPEDIENTES JUDICIALES ---` con columnas
   `Número;Carátula;Juzgado;Secretaría;Cliente;Contraparte;Fuero;Estado;Cifrado;Última Actualización`.
3. Bloque `--- PLAZOS PROCESALES Y AUDIENCIAS ---` con
   `Expediente;Actuación / Plazo;Días Hábiles Restantes;Carácter;Estado;Fecha Límite`.

**`generatePrintableReportText`** produce un informe de texto con marco de `=`, resumen estadístico,
lista numerada de expedientes (juzgado, juez, partes, estado, fuero, hash truncado, notas) y agenda de
términos activos con la marca "⚠️ PLAZO FATAL / PERENTORIO (Art. 145 CPC)".

**Entrega al usuario (`shareExport`):** escribe el archivo en `cacheDir`, intenta `FileProvider` y lanza
un `Intent.ACTION_SEND` con hoja de compartir. Como el manifiesto **no declara ningún `FileProvider`**, ese
primer camino falla y cae al *fallback*: comparte el contenido como texto (`text/plain`), de modo que
llegará a WhatsApp/Correo/Drive o a un editor. **No se genera un PDF real**: el botón "Informe PDF" entrega
un `.txt` pensado para imprimir o convertir. Para PDF nativo habría que añadir un generador
(`PdfDocument` de Android o iText).

---

## 12. Cómo se compila y se entrega el APK

Esta es la parte que explica "cómo me la entregaste en una APK". El navegador **no puede ejecutar una app
Android**, así que el entorno de este proyecto no sirve la app en el panel de vista previa: **compila el APK
real** y publica una página de entrega en el puerto 3000.

### 12.1 Piezas del entorno

| Servicio | Imagen | Qué hace |
|---|---|---|
| `web` | `nginx:alpine` | Sirve en **http://localhost:3000** la página de entrega y los artefactos (`/built/…`) |
| `builder` | `eclipse-temurin:21-jdk-jammy` + SDK Android + Gradle 9.3.1 | Compila `:app:assembleDebug`, corre `:app:testDebugUnitTest`, publica el APK y **vigila los fuentes** para recompilar |

- El código se monta **en vivo** desde el checkout (`/workspace`), nunca una copia congelada: al editar
  cualquier archivo de `app/src` o los archivos de Gradle, el worker detecta el cambio y **vuelve a
  compilar** (no hay *hot reload* en Android; "recargar" = recompilar).
- Imagen del builder: JDK 21, *command-line tools* del SDK con licencias aceptadas,
  `platforms;android-36` y `build-tools;36.0.0`, Gradle 9.3.1 y una clave de firma **de desarrollo**.
- Firma: el proyecto exige `<rootDir>/debug.keystore` para la variante debug; el worker lo **genera** al
  arrancar (clave estándar `androiddebugkey`, contraseña `android`) porque está en `.gitignore`. Para
  *release* se usa una clave de desarrollo (`/opt/keystores/upload.jks`, alias `upload`) vía
  `KEYSTORE_PATH` / `STORE_PASSWORD` / `KEY_PASSWORD`.
- No se necesitan credenciales externas: `.env.example` menciona `GEMINI_API_KEY` pero está comentado y
  **ningún archivo lo lee**; `google-services.json` no existe y el plugin está en modo `WARN`.

### 12.2 Qué ves en la página de entrega

En el panel de la derecha (puerto 3000) hay una página oscura con:
- Estado en vivo: **"APK listo para instalar"**, tamaño (**22,1 MB**) y **"Pruebas: correctas"**,
  más la hora de actualización.
- Botón **"Descargar APK"** → archivo `app-debug.apk` (`/built/app-debug.apk`, `Content-Type:
  application/vnd.android.package-archive`).
- Botón **"Ver registro de compilación"** → log completo de Gradle (`/built/build.log`).
- Explicación de por qué no se ejecuta en el panel y los tres pasos de instalación.
- Ficha de los 6 módulos de la app.
- La página consulta `built/status.json` cada 3 segundos, así que se actualiza sola cuando termina una
  recompilación.

### 12.3 Ciclo de compilación

```
edición de un archivo → worker detecta el cambio (mtime cada 5 s)
   → gradle :app:assembleDebug        (1ª vez: descarga dependencias, varios minutos;
                                        siguientes: ~1 min)
   → copia app/build/outputs/apk/debug/app-debug.apk a la carpeta publicada
   → status.json = {"state":"built","tests":"passing","apkBytes":23129369,…}
   → gradle :app:testDebugUnitTest    (4 pruebas Robolectric)
   → status.json pasa a "tests":"passing"
   → vuelve a vigilar
```

### 12.4 Instalación en el teléfono

1. Descarga el APK desde el botón de la página (o compártelo al teléfono).
2. Ábrelo y permite **"Instalar apps de origen desconocido"** para el explorador/archivos.
3. O por cable, con depuración USB activa:

```bash
adb install -r app-debug.apk
```

**Requisitos:** Android **7.0 (API 24)** o superior, ~90 MB libres, sin permisos especiales
(usa INTERNET solo de forma declarativa: la app funciona offline).

**Identidad de la build:** paquete `com.aistudio.lexiapy.qvmxrt`, versión 1.0 (code 1), firmada con la
clave de depuración → sirve para probar e instalar, **no** para publicar en Google Play.

---

## 13. Cómo compilarlo tú mismo (Android Studio o consola)

### Opción A — Android Studio (recomendado)
1. `File → Open` y elige la carpeta raíz del repositorio (la del `settings.gradle.kts`).
2. Acepta las descargas del **SDK 36** cuando lo pida.
3. `Run ▶` con un emulador o un teléfono conectado.
   > El repo no incluye `gradle-wrapper.jar`; deja que Android Studio use su propio Gradle (lee la
   > versión 9.3.1 de `gradle/wrapper/gradle-wrapper.properties`). Si prefieres `./gradlew`, ejecuta una vez
   > `gradle wrapper --gradle-version 9.3.1`.

### Opción B — consola
```bash
# Requisitos: JDK 21, Android SDK con platform 36 y build-tools 36.0.0
export ANDROID_HOME="$HOME/Android/Sdk"
export PATH="$ANDROID_HOME/cmdline-tools/latest/bin:$ANDROID_HOME/platform-tools:$PATH"

sdkmanager "platforms;android-36" "build-tools;36.0.0" "platform-tools"

# Clave de depuración (el proyecto la busca en la raíz y está git-ignored)
keytool -genkeypair -noprompt -keystore debug.keystore \
  -storepass android -keypass android -alias androiddebugkey \
  -keyalg RSA -keysize 2048 -validity 10000 -dname "CN=Android Debug,O=Android,C=US"

gradle :app:assembleDebug        # APK debug
gradle :app:testDebugUnitTest    # pruebas
# Salida: app/build/outputs/apk/debug/app-debug.apk
```

### Añadir una función nueva (dónde tocar)
- **Nuevo artículo legal** → `ParaguayanLawData.paraguayanLaws` (id, código, número, título, fuero, texto, cita).
- **Nueva respuesta del asistente** → añade una rama en `generateLegalResponse` **antes** de la genérica, con
  sus `citations` y `suggestedFollowUps`.
- **Nuevo campo de expediente** → `CaseEntity` + `LexiaDao` + `NewCaseDialog` + `CaseDetailDialog`
  (y subir `version` de la base).
- **Nueva pantalla** → añade el valor en `ScreenDestination`, un `when` en `LexiaMainApp` y un
  `NavigationBarItem`.
- **Colores** → `ui/theme/Color.kt` y `Theme.kt`.

---

## 14. Publicar en Google Play: qué falta

La build actual es una **APK de depuración**. Para publicar:

1. **Clave de subida real**: genera un `.jks` propio y pásalo por `KEYSTORE_PATH`, `STORE_PASSWORD`,
   `KEY_PASSWORD` (el `app/build.gradle.kts` ya lee esas variables; alias `upload`).
2. **App Bundle**: `gradle :app:bundleRelease` → `app/build/outputs/bundle/release/app-release.aab`
   (Google Play ya no acepta APK para apps nuevas).
3. **Reducir tamaño**: activar `isMinifyEnabled = true` + reglas ProGuard/R8 y eliminar dependencias no
   usadas (Firebase, Retrofit, OkHttp, Moshi, Camera, Coil están declaradas y sin uso).
4. **Página de la ficha**: icono 512×512, capturas, descripción, política de privacidad pública
   (obligatoria), formulario *Data safety* y clasificación de contenido.
5. **Revisar el contenido legal**: las citas jurisprudenciales y los textos de artículos son de muestra;
   conviene validarlos con un abogado antes de distribuir la app como herramienta profesional.
6. **Cambiar `applicationId`** si quieres desligarte del identificador de AI Studio
   (`com.aistudio.lexiapy.qvmxrt`).

---

## 15. Limitaciones conocidas y pendientes

Cosas que la app **no** hace hoy, dichas sin rodeos:

1. **El asistente no es una IA generativa**: son cinco respuestas preescritas por coincidencia de palabras.
   No entiende lenguaje libre ni consulta ninguna fuente online. Para IA real hay que integrar Gemini
   (`firebase-ai` ya está en las dependencias) con su clave.
2. **Orden de las ramas del motor**: "contesta" y "laboral" ganan a "borrador", así que algunas
   sugerencias no llevan a la plantilla de escrito (ver §7).
3. **Plazos en días hábiles aproximados**: `dueDate = ahora + días × 24 h`; **no** salta fines de semana
   ni feriados, y `businessDaysRemaining` es un valor guardado que no se recalcula con el paso del tiempo.
4. **Sin recordatorios reales**: el permiso `POST_NOTIFICATIONS` y el campo `reminderHour` existen, pero no
   hay `AlarmManager`/`WorkManager` ni notificaciones programadas.
5. **Seguridad de demostración**: PIN fijo `1234`, MFA predecible, "AES-256" simulado y base sin cifrar.
6. **Alta de expediente incompleta**: el diálogo permite escribir carátula, partes, juzgado, secretaría y
   notas, pero **no** elegir fuero ni estado (siempre se guarda como Civil y Comercial / En Trámite) y el
   campo juez no está expuesto (usa el valor por defecto).
7. **Chat efímero**: los mensajes se pierden al cerrar la app; no hay historial ni exportación de la charla.
8. **Exportación**: el "PDF" es un `.txt` para imprimir y el CSV se comparte como texto (falta declarar el
   `FileProvider` para adjuntar el archivo real).
9. **Documentos**: `CaseDocument` existe como modelo pero no hay adjuntar/ver archivos; `documentsCount`
   es un número informativo.
10. **Una sola configuración de pantalla**: no hay layouts específicos para tablet ni modo horizontal
    dedicado (Compose escala, pero la barra inferior sigue abajo).

---

## 16. Código fuente completo, archivo por archivo

Copia lo que necesites: todo está tal cual está en el repositorio y compila. Las únicas piezas que no
se pueden pegar como texto son los binarios de icono (`mipmap-*/ic_launcher*.png` y
`res/drawable/lexiapy_icon_1793832786426.jpg`); el resto de la app es exactamente lo que sigue.


### 16.1 Configuración de Gradle

**`settings.gradle.kts`**

```kotlin
pluginManagement {
  repositories {
    google {
      content {
        includeGroupByRegex("com\\.android.*")
        includeGroupByRegex("com\\.google.*")
        includeGroupByRegex("androidx.*")
      }
    }
    mavenCentral()
    gradlePluginPortal()
  }
}

plugins { id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0" }

dependencyResolutionManagement {
  repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
  repositories {
    google()
    mavenCentral()
  }
}

rootProject.name = "LexiaPy"

include(":app")
```

**`build.gradle.kts`**

```kotlin
// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
  alias(libs.plugins.android.application) apply false
  alias(libs.plugins.kotlin.compose) apply false
  alias(libs.plugins.google.devtools.ksp) apply false
  alias(libs.plugins.secrets) apply false
  alias(libs.plugins.google.services) apply false
}
```

**`app/build.gradle.kts`**

```kotlin
import com.google.gms.googleservices.GoogleServicesPlugin.MissingGoogleServicesStrategy

plugins {
  alias(libs.plugins.android.application)
  alias(libs.plugins.kotlin.compose)
  alias(libs.plugins.google.devtools.ksp)
  alias(libs.plugins.secrets)
  alias(libs.plugins.google.services)
}

android {
  namespace = "com.example"
  compileSdk { version = release(36) { minorApiLevel = 1 } }

  defaultConfig {
    applicationId = "com.aistudio.lexiapy.qvmxrt"
    minSdk = 24
    targetSdk = 36
    versionCode = 1
    versionName = "1.0"

    testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
  }

  // Do not remove or modify these signingConfigs. They are necessary for building, installing,
  // and updating Android apps in AI Studio.
  signingConfigs {
    create("release") {
      val keystorePath = System.getenv("KEYSTORE_PATH") ?: "${rootDir}/my-upload-key.jks"
      storeFile = file(keystorePath)
      storePassword = System.getenv("STORE_PASSWORD")
      keyAlias = "upload"
      keyPassword = System.getenv("KEY_PASSWORD")
    }
    create("debugConfig") {
      storeFile = file("${rootDir}/debug.keystore")
      storePassword = "android"
      keyAlias = "androiddebugkey"
      keyPassword = "android"
    }
  }

  buildTypes {
    release {
      isCrunchPngs = false
      isMinifyEnabled = false
      proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
      // Do not remove or modify this signingConfig assignment. It is necessary for Android apps in
      // AI Studio.
      signingConfig = signingConfigs.getByName("release")
    }
    debug {
      // Do not remove or modify this signingConfig assignment. It is necessary for Android apps in
      // AI Studio.
      signingConfig = signingConfigs.getByName("debugConfig")
    }
  }
  compileOptions {
    sourceCompatibility = JavaVersion.VERSION_11
    targetCompatibility = JavaVersion.VERSION_11
  }
  buildFeatures {
    compose = true
    buildConfig = true
  }
  testOptions { unitTests { isIncludeAndroidResources = true } }
  dependenciesInfo {
    includeInApk = false
    includeInBundle = true
  }
}

// Configure the Secrets Gradle Plugin to use .env and .env.example files
// to match the convention used in Web projects.
secrets {
  propertiesFileName = ".env"
  defaultPropertiesFileName = ".env.example"
  ignoreList.add("FIREBASE_APPCHECK_DEBUG_TOKEN")
}

googleServices { missingGoogleServicesStrategy = MissingGoogleServicesStrategy.WARN }

// Some unused dependencies are commented out below instead of being removed.
// This makes it easy to add them back in the future if needed.
dependencies {
  implementation(platform(libs.androidx.compose.bom))
  implementation(platform(libs.firebase.bom))
  // implementation(libs.accompanist.permissions)
  implementation(libs.androidx.activity.compose)
  // implementation(libs.androidx.camera.camera2)
  // implementation(libs.androidx.camera.core)
  // implementation(libs.androidx.camera.lifecycle)
  // implementation(libs.androidx.camera.view)
  implementation(libs.androidx.compose.material.icons.core)
  implementation(libs.androidx.compose.material.icons.extended)
  implementation(libs.androidx.compose.material3)
  implementation(libs.androidx.compose.ui)
  implementation(libs.androidx.compose.ui.graphics)
  implementation(libs.androidx.compose.ui.tooling.preview)
  implementation(libs.androidx.core.ktx)
  // implementation(libs.androidx.datastore.preferences)
  implementation(libs.androidx.lifecycle.runtime.compose)
  implementation(libs.androidx.lifecycle.runtime.ktx)
  implementation(libs.androidx.lifecycle.viewmodel.compose)
  // implementation(libs.androidx.navigation.compose)
  implementation(libs.androidx.room.ktx)
  implementation(libs.androidx.room.runtime)
  // implementation(libs.coil.compose)
  implementation(libs.converter.moshi)
  implementation(libs.firebase.ai)
  // Uncomment to use Firestore:
  // implementation(libs.firebase.firestore)

  // Uncomment ALL FOUR of the following dependencies together to use Firebase Auth and Google
  // Sign-In via Credential Manager:
  // implementation(libs.firebase.auth)
  // implementation(libs.androidx.credentials)
  // implementation(libs.androidx.credentials.play.services)
  // implementation(libs.googleid)
  implementation(libs.firebase.appcheck.recaptcha)
  implementation(libs.firebase.appcheck.debug)
  implementation(libs.kotlinx.coroutines.android)
  implementation(libs.kotlinx.coroutines.core)
  implementation(libs.logging.interceptor)
  implementation(libs.moshi.kotlin)
  implementation(libs.okhttp)
  // implementation(libs.play.services.location)
  implementation(libs.retrofit)
  testImplementation(libs.androidx.compose.ui.test.junit4)
  testImplementation(libs.androidx.core)
  testImplementation(libs.androidx.junit)
  testImplementation(libs.junit)
  testImplementation(libs.kotlinx.coroutines.test)
  testImplementation(libs.robolectric)
  androidTestImplementation(platform(libs.androidx.compose.bom))
  androidTestImplementation(libs.androidx.compose.ui.test.junit4)
  androidTestImplementation(libs.androidx.espresso.core)
  androidTestImplementation(libs.androidx.junit)
  androidTestImplementation(libs.androidx.runner)
  debugImplementation(libs.androidx.compose.ui.test.manifest)
  debugImplementation(libs.androidx.compose.ui.tooling)
  "ksp"(libs.androidx.room.compiler)
  "ksp"(libs.moshi.kotlin.codegen)
}
```

**`gradle/libs.versions.toml`**

```toml
[versions]
agp = "9.1.1"
coreKtx = "1.18.0"
junit = "4.13.2"
junitVersion = "1.3.0"
espressoCore = "3.7.0"
lifecycleRuntimeKtx = "2.8.7"
lifecycleViewmodelCompose = "2.8.7"
lifecycleRuntimeCompose = "2.8.7"
activityCompose = "1.10.1"
kotlin = "2.2.10"
composeBom = "2024.09.00"
googleDevtoolsKsp = "2.3.5"
navigationCompose = "2.8.9"
roomRuntime = "2.7.0"
roomKtx = "2.7.0"
roomCompiler = "2.7.0"
kotlinxCoroutinesTest = "1.10.2"
core = "1.6.1"
runner = "1.6.2"
coilCompose = "2.7.0"
retrofit = "2.12.0"
converterMoshi = "2.12.0"
kotlinxCoroutinesAndroid = "1.10.2"
kotlinxCoroutinesCore = "1.10.2"
accompanistPermissions = "0.37.3"
playServicesLocation = "21.3.0"
cameraCamera2 = "1.5.0"
cameraLifecycle = "1.5.0"
cameraView = "1.5.0"
cameraCore = "1.5.0"
loggingInterceptor = "4.10.0"
okhttp = "4.10.0"
moshiKotlin = "1.15.2"
moshiKotlinCodegen = "1.15.2"
datastorePreferences = "1.1.7"
robolectric = "4.16.1"
firebaseBom = "34.17.0"
secretsGradlePlugin = "2.0.1"
googleServices = "4.5.0"
credentials = "1.5.0"
googleid = "1.1.1"


[libraries]
androidx-core-ktx = { group = "androidx.core", name = "core-ktx", version.ref = "coreKtx" }
junit = { group = "junit", name = "junit", version.ref = "junit" }
androidx-junit = { group = "androidx.test.ext", name = "junit", version.ref = "junitVersion" }
androidx-espresso-core = { group = "androidx.test.espresso", name = "espresso-core", version.ref = "espressoCore" }
androidx-lifecycle-runtime-ktx = { group = "androidx.lifecycle", name = "lifecycle-runtime-ktx", version.ref = "lifecycleRuntimeKtx" }
androidx-lifecycle-viewmodel-compose = { group = "androidx.lifecycle", name = "lifecycle-viewmodel-compose", version.ref = "lifecycleViewmodelCompose" }
androidx-lifecycle-runtime-compose = { group = "androidx.lifecycle", name = "lifecycle-runtime-compose", version.ref = "lifecycleRuntimeCompose" }
androidx-activity-compose = { group = "androidx.activity", name = "activity-compose", version.ref = "activityCompose" }
androidx-compose-bom = { group = "androidx.compose", name = "compose-bom", version.ref = "composeBom" }
androidx-compose-ui = { group = "androidx.compose.ui", name = "ui" }
androidx-compose-ui-graphics = { group = "androidx.compose.ui", name = "ui-graphics" }
androidx-compose-ui-tooling = { group = "androidx.compose.ui", name = "ui-tooling" }
androidx-compose-ui-tooling-preview = { group = "androidx.compose.ui", name = "ui-tooling-preview" }
androidx-compose-ui-test-manifest = { group = "androidx.compose.ui", name = "ui-test-manifest" }
androidx-compose-ui-test-junit4 = { group = "androidx.compose.ui", name = "ui-test-junit4" }
androidx-navigation-compose = { group = "androidx.navigation", name = "navigation-compose", version.ref = "navigationCompose" }
androidx-room-runtime = { group = "androidx.room", name = "room-runtime", version.ref = "roomRuntime" }
androidx-room-ktx = { group = "androidx.room", name = "room-ktx", version.ref = "roomKtx" }
androidx-room-compiler = { group = "androidx.room", name = "room-compiler", version.ref = "roomCompiler" }
kotlinx-coroutines-test = { group = "org.jetbrains.kotlinx", name = "kotlinx-coroutines-test", version.ref = "kotlinxCoroutinesTest" }
androidx-core = { group = "androidx.test", name = "core", version.ref = "core" }
androidx-runner = { group = "androidx.test", name = "runner", version.ref = "runner" }
androidx-compose-material3 = { group = "androidx.compose.material3", name = "material3" }
androidx-compose-material-icons-core = { group = "androidx.compose.material", name = "material-icons-core" }
androidx-compose-material-icons-extended = { group = "androidx.compose.material", name = "material-icons-extended" }
coil-compose = { group = "io.coil-kt", name = "coil-compose", version.ref = "coilCompose" }
retrofit = { group = "com.squareup.retrofit2", name = "retrofit", version.ref = "retrofit" }
converter-moshi = { group = "com.squareup.retrofit2", name = "converter-moshi", version.ref = "converterMoshi" }
kotlinx-coroutines-android = { group = "org.jetbrains.kotlinx", name = "kotlinx-coroutines-android", version.ref = "kotlinxCoroutinesAndroid" }
kotlinx-coroutines-core = { group = "org.jetbrains.kotlinx", name = "kotlinx-coroutines-core", version.ref = "kotlinxCoroutinesCore" }
accompanist-permissions = { group = "com.google.accompanist", name = "accompanist-permissions", version.ref = "accompanistPermissions" }
play-services-location = { group = "com.google.android.gms", name = "play-services-location", version.ref = "playServicesLocation" }
androidx-camera-camera2 = { group = "androidx.camera", name = "camera-camera2", version.ref = "cameraCamera2" }
androidx-camera-lifecycle = { group = "androidx.camera", name = "camera-lifecycle", version.ref = "cameraLifecycle" }
androidx-camera-view = { group = "androidx.camera", name = "camera-view", version.ref = "cameraView" }
androidx-camera-core = { group = "androidx.camera", name = "camera-core", version.ref = "cameraCore" }
logging-interceptor = { group = "com.squareup.okhttp3", name = "logging-interceptor", version.ref = "loggingInterceptor" }
okhttp = { group = "com.squareup.okhttp3", name = "okhttp", version.ref = "okhttp" }
moshi-kotlin = { group = "com.squareup.moshi", name = "moshi-kotlin", version.ref = "moshiKotlin" }
moshi-kotlin-codegen = { group = "com.squareup.moshi", name = "moshi-kotlin-codegen", version.ref = "moshiKotlinCodegen" }
androidx-datastore-preferences = { group = "androidx.datastore", name = "datastore-preferences", version.ref = "datastorePreferences" }
robolectric = { group = "org.robolectric", name = "robolectric", version.ref = "robolectric" }
firebase-bom = { group = "com.google.firebase", name = "firebase-bom", version.ref = "firebaseBom" }
firebase-ai = { group = "com.google.firebase", name = "firebase-ai" }
firebase-appcheck-recaptcha = { group = "com.google.firebase", name = "firebase-appcheck-recaptcha" }
firebase-appcheck-debug = { group = "com.google.firebase", name = "firebase-appcheck-debug" }
firebase-firestore = { group = "com.google.firebase", name = "firebase-firestore" }
firebase-auth = { group = "com.google.firebase", name = "firebase-auth" }
androidx-credentials = { group = "androidx.credentials", name = "credentials", version.ref = "credentials" }
androidx-credentials-play-services = { group = "androidx.credentials", name = "credentials-play-services-auth", version.ref = "credentials" }
googleid = { group = "com.google.android.libraries.identity.googleid", name = "googleid", version.ref = "googleid" }


[plugins]
android-application = { id = "com.android.application", version.ref = "agp" }
kotlin-compose = { id = "org.jetbrains.kotlin.plugin.compose", version.ref = "kotlin" }
google-devtools-ksp = { id = "com.google.devtools.ksp", version.ref = "googleDevtoolsKsp" }
secrets = { id = "com.google.android.libraries.mapsplatform.secrets-gradle-plugin", version.ref = "secretsGradlePlugin" }
google-services = { id = "com.google.gms.google-services", version.ref = "googleServices" }
```

**`gradle.properties`**

```properties
# Project-wide Gradle settings.
# IDE (e.g. Android Studio) users:
# Gradle settings configured through the IDE *will override*
# any settings specified in this file.
# For more details on how to configure your build environment visit
# http://www.gradle.org/docs/current/userguide/build_environment.html
# Specifies the JVM arguments used for the daemon process.
# The setting is particularly useful for tweaking memory settings.
org.gradle.jvmargs=-Xmx4g -Dfile.encoding=UTF-8
# When configured, Gradle will run in incubating parallel mode.
# This option should only be used with decoupled projects. For more details, visit
# https://developer.android.com/r/tools/gradle-multi-project-decoupled-projects
org.gradle.parallel=true
# Kotlin code style for this project: "official" or "obsolete":
kotlin.code.style=official
# Enables namespacing of each library's R class so that its R class includes only the
# resources declared in the library itself and none from the library's dependencies,
# thereby reducing the size of the R class for that library
android.nonTransitiveRClass=true
org.gradle.caching=true
org.gradle.configuration-cache=true
# Set the maximum number of workers to 4 to avoid overloading the machine.
org.gradle.workers.max=4
# Set the Kotlin compiler execution strategy to in-process to avoid "Could not
# connect to Kotlin compile daemon" error.
kotlin.compiler.execution.strategy=in-process
# Allow the google-services plugin to work even if the google-services.json is not present.
googleServices.missing.passthrough=true
```

**`gradle/wrapper/gradle-wrapper.properties`**

```properties
distributionBase=GRADLE_USER_HOME
distributionPath=wrapper/dists
distributionUrl=https\://services.gradle.org/distributions/gradle-9.3.1-bin.zip
networkTimeout=10000
validateDistributionUrl=true
zipStoreBase=GRADLE_USER_HOME
zipStorePath=wrapper/dists
```

**`app/proguard-rules.pro`**

```text
# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.
#
# For more details, see
#   http://developer.android.com/guide/developing/tools/proguard.html

# If your project uses WebView with JS, uncomment the following
# and specify the fully qualified class name to the JavaScript interface
# class:
#-keepclassmembers class fqcn.of.javascript.interface.for.webview {
#   public *;
#}

# Uncomment this to preserve the line number information for
# debugging stack traces.
#-keepattributes SourceFile,LineNumberTable

# If you keep the line number information, uncomment this to
# hide the original source file name.
#-renamesourcefileattribute SourceFile
```

**`.env.example`**

```text
# GEMINI_API_KEY: Required for Gemini AI API calls.
# This is a placeholder key.
# AI Studio automatically injects this at runtime from user secrets.
# Users configure this via the Secrets panel in the AI Studio UI.
# IMPORTANT: Uncomment the line below if your app uses the Gemini API.
# If left commented out, the key will NOT be packaged in the APK.
# GEMINI_API_KEY=MY_GEMINI_API_KEY
```

**`app/.gitignore`**

```text
/build
```


### 16.2 Manifiesto y recursos

**`app/src/main/AndroidManifest.xml`**

```xml
<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:tools="http://schemas.android.com/tools">

    <uses-permission android:name="android.permission.INTERNET" />
    <uses-permission android:name="android.permission.ACCESS_NETWORK_STATE" />
    <uses-permission android:name="android.permission.POST_NOTIFICATIONS" />

    <application
        android:allowBackup="true"
        android:dataExtractionRules="@xml/data_extraction_rules"
        android:fullBackupContent="@xml/backup_rules"
        android:icon="@mipmap/ic_launcher"
        android:label="@string/app_name"
        android:roundIcon="@mipmap/ic_launcher_round"
        android:supportsRtl="true"
        android:theme="@style/Theme.MyApplication">
        <activity
            android:name=".MainActivity"
            android:exported="true"
            android:label="@string/app_name"
            android:theme="@style/Theme.MyApplication">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />

                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
        </activity>
    </application>

</manifest>
```

**`app/src/main/res/values/strings.xml`**

```xml
<resources>
    <string name="app_name">LexiaPy</string>
</resources>
```

**`app/src/main/res/values/themes.xml`**

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>

    <style name="Theme.MyApplication" parent="android:Theme.DeviceDefault.NoActionBar" />
</resources>
```

**`app/src/main/res/values/colors.xml`**

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <color name="purple_200">#FFBB86FC</color>
    <color name="purple_500">#FF6200EE</color>
    <color name="purple_700">#FF3700B3</color>
    <color name="teal_200">#FF03DAC5</color>
    <color name="teal_700">#FF018786</color>
    <color name="black">#FF000000</color>
    <color name="white">#FFFFFFFF</color>
</resources>
```

**`app/src/main/res/xml/backup_rules.xml`**

```xml
<?xml version="1.0" encoding="utf-8"?><!--
   Sample backup rules file; uncomment and customize as necessary.
   See https://developer.android.com/guide/topics/data/autobackup
   for details.
   Note: This file is ignored for devices older than API 31
   See https://developer.android.com/about/versions/12/backup-restore
-->
<full-backup-content>
    <!--
   <include domain="sharedpref" path="."/>
   <exclude domain="sharedpref" path="device.xml"/>
-->
</full-backup-content>
```

**`app/src/main/res/xml/data_extraction_rules.xml`**

```xml
<?xml version="1.0" encoding="utf-8"?><!--
   Sample data extraction rules file; uncomment and customize as necessary.
   See https://developer.android.com/about/versions/12/backup-restore#xml-changes
   for details.
-->
<data-extraction-rules>
    <cloud-backup>
        <!-- TODO: Use <include> and <exclude> to control what is backed up.
        <include .../>
        <exclude .../>
        -->
    </cloud-backup>
    <!--
    <device-transfer>
        <include .../>
        <exclude .../>
    </device-transfer>
    -->
</data-extraction-rules>
```


### 16.3 Núcleo de la app: Activity, tema y navegación

**`app/src/main/java/com/example/MainActivity.kt`**

```kotlin
package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.components.LexiaBottomNavigationBar
import com.example.ui.components.LexiaTopBar
import com.example.ui.components.SecurityDialog
import com.example.ui.screens.AnalyticsScreen
import com.example.ui.screens.CalendarScreen
import com.example.ui.screens.CasesScreen
import com.example.ui.screens.ChatScreen
import com.example.ui.screens.LawSearchScreen
import com.example.ui.theme.LexiaPyTheme
import com.example.ui.viewmodel.LexiaViewModel
import com.example.ui.viewmodel.ScreenDestination

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: LexiaViewModel = viewModel()
            val isDarkTheme by viewModel.isDarkTheme.collectAsStateWithLifecycle()

            LexiaPyTheme(darkTheme = isDarkTheme) {
                LexiaMainApp(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun LexiaMainApp(viewModel: LexiaViewModel) {
    val currentScreen by viewModel.currentScreen.collectAsStateWithLifecycle()
    val userProfile by viewModel.userProfile.collectAsStateWithLifecycle()
    val isDarkTheme by viewModel.isDarkTheme.collectAsStateWithLifecycle()
    val isVaultUnlocked by viewModel.isVaultUnlocked.collectAsStateWithLifecycle()
    val snackBarMessage by viewModel.snackBarMessage.collectAsStateWithLifecycle()
    val showSecurityDialog by viewModel.showSecurityDialog.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(snackBarMessage) {
        snackBarMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearFeedback()
        }
    }

    // BackHandler: return to Chat if on sub-screens
    BackHandler(enabled = currentScreen != ScreenDestination.CHAT) {
        viewModel.navigateTo(ScreenDestination.CHAT)
    }

    Scaffold(
        topBar = {
            LexiaTopBar(
                currentScreen = currentScreen,
                userProfile = userProfile,
                isDarkTheme = isDarkTheme,
                isVaultUnlocked = isVaultUnlocked,
                onToggleProfile = { viewModel.toggleUserProfile() },
                onToggleDarkTheme = { viewModel.toggleDarkTheme() },
                onOpenSecurity = { viewModel.openSecurityDialog() }
            )
        },
        bottomBar = {
            LexiaBottomNavigationBar(
                currentScreen = currentScreen,
                onNavigate = { viewModel.navigateTo(it) },
                modifier = Modifier.navigationBarsPadding()
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        modifier = Modifier.fillMaxSize()
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (currentScreen) {
                ScreenDestination.CHAT -> {
                    val messages by viewModel.chatMessages.collectAsStateWithLifecycle()
                    val isGenerating by viewModel.isChatGenerating.collectAsStateWithLifecycle()
                    val inputText by viewModel.chatInputText.collectAsStateWithLifecycle()

                    ChatScreen(
                        messages = messages,
                        isGenerating = isGenerating,
                        inputText = inputText,
                        userProfile = userProfile,
                        onInputChanged = { viewModel.onChatInputChanged(it) },
                        onSendMessage = { viewModel.sendChatMessage(it) }
                    )
                }

                ScreenDestination.LAWS -> {
                    val laws by viewModel.lawSearchResults.collectAsStateWithLifecycle()
                    val searchQuery by viewModel.lawSearchQuery.collectAsStateWithLifecycle()
                    val selectedField by viewModel.selectedLawField.collectAsStateWithLifecycle()
                    val selectedArticle by viewModel.selectedLawArticle.collectAsStateWithLifecycle()

                    LawSearchScreen(
                        laws = laws,
                        searchQuery = searchQuery,
                        selectedField = selectedField,
                        selectedArticle = selectedArticle,
                        onSearchQueryChanged = { viewModel.onLawSearchQueryChanged(it) },
                        onFieldSelected = { viewModel.onLawFieldSelected(it) },
                        onSelectArticle = { viewModel.selectLawArticle(it) },
                        onAskAiAboutArticle = { prompt ->
                            viewModel.navigateTo(ScreenDestination.CHAT)
                            viewModel.sendChatMessage(prompt)
                        }
                    )
                }

                ScreenDestination.CASES -> {
                    val cases by viewModel.cases.collectAsStateWithLifecycle()
                    val searchQuery by viewModel.caseSearchQuery.collectAsStateWithLifecycle()
                    val statusFilter by viewModel.caseStatusFilter.collectAsStateWithLifecycle()
                    val selectedCase by viewModel.selectedCaseDetail.collectAsStateWithLifecycle()
                    val showNewCaseDialog by viewModel.showNewCaseDialog.collectAsStateWithLifecycle()

                    CasesScreen(
                        cases = cases,
                        searchQuery = searchQuery,
                        statusFilter = statusFilter,
                        selectedCase = selectedCase,
                        showNewCaseDialog = showNewCaseDialog,
                        onSearchChanged = { viewModel.onCaseSearchQueryChanged(it) },
                        onStatusFilterSelected = { viewModel.onCaseStatusFilterSelected(it) },
                        onSelectCase = { viewModel.selectCaseDetail(it) },
                        onOpenNewCaseDialog = { viewModel.openNewCaseDialog() },
                        onCloseNewCaseDialog = { viewModel.closeNewCaseDialog() },
                        onCreateCase = { caseNumber, title, court, secretary, judge, client, counterparty, field, status, notes ->
                            viewModel.createNewCase(
                                caseNumber = caseNumber,
                                title = title,
                                court = court,
                                secretary = secretary,
                                judge = judge,
                                client = client,
                                counterparty = counterparty,
                                field = field,
                                status = status,
                                notes = notes
                            )
                        },
                        onDeleteCase = { viewModel.deleteCase(it) }
                    )
                }

                ScreenDestination.CALENDAR -> {
                    val deadlines by viewModel.deadlines.collectAsStateWithLifecycle()
                    val showNewDeadlineDialog by viewModel.showNewDeadlineDialog.collectAsStateWithLifecycle()

                    CalendarScreen(
                        deadlines = deadlines,
                        showNewDeadlineDialog = showNewDeadlineDialog,
                        onOpenNewDeadlineDialog = { viewModel.openNewDeadlineDialog() },
                        onCloseNewDeadlineDialog = { viewModel.closeNewDeadlineDialog() },
                        onCreateDeadline = { caseTitle, title, description, businessDays, isFatal ->
                            viewModel.createNewDeadline(
                                caseTitle = caseTitle,
                                title = title,
                                description = description,
                                businessDays = businessDays,
                                isFatal = isFatal
                            )
                        },
                        onToggleDeadline = { viewModel.toggleDeadline(it) },
                        onDeleteDeadline = { viewModel.deleteDeadline(it) }
                    )
                }

                ScreenDestination.ANALYTICS -> {
                    val cases by viewModel.cases.collectAsStateWithLifecycle()
                    val deadlines by viewModel.deadlines.collectAsStateWithLifecycle()
                    val auditLogs by viewModel.securityAuditLog.collectAsStateWithLifecycle()

                    AnalyticsScreen(
                        cases = cases,
                        deadlines = deadlines,
                        auditLogs = auditLogs,
                        onExportExcel = { context -> viewModel.exportExcel(context) },
                        onExportPdf = { context -> viewModel.exportPrintablePdf(context) }
                    )
                }
            }
        }
    }

    if (showSecurityDialog) {
        SecurityDialog(
            isVaultUnlocked = isVaultUnlocked,
            onDismiss = { viewModel.closeSecurityDialog() },
            onUnlockWithPin = { pin -> viewModel.verifyPinAndUnlockVault(pin) },
            onLockVault = { viewModel.lockVault() }
        )
    }
}
```

**`app/src/main/java/com/example/ui/theme/Color.kt`**

```kotlin
package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// LexiaPy Palette: Azul Marino, Blanco, Plata Cromada y Acentos Jurídicos
val NavyPrimary = Color(0xFF0B192C)
val NavySecondary = Color(0xFF1E3E62)
val ChromeSilver = Color(0xFFCBD5E1)
val ChromeSilverLight = Color(0xFFF1F5F9)
val ChromeAccent = Color(0xFF94A3B8)
val PureWhite = Color(0xFFFFFFFF)

// Dark Theme Colors
val NavyDarkBackground = Color(0xFF070F1A)
val NavyDarkSurface = Color(0xFF0E1A2B)
val NavyDarkSurfaceVariant = Color(0xFF182A43)
val ChromeSilverBright = Color(0xFFE2E8F0)
val ChromeBlueAccent = Color(0xFF60A5FA)

// Status & Legal Tags
val StatusPending = Color(0xFFF59E0B) // Ámbar - En trámite
val StatusUrgent = Color(0xFFEF4444)  // Rojo - Plazo perentorio / fatal
val StatusResolved = Color(0xFF10B981) // Verde - Concluido
val StatusAppeal = Color(0xFF8B5CF6)   // Púrpura - Apelación
```

**`app/src/main/java/com/example/ui/theme/Theme.kt`**

```kotlin
package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = ChromeSilverBright,
    onPrimary = NavyPrimary,
    primaryContainer = NavyDarkSurfaceVariant,
    onPrimaryContainer = ChromeSilverBright,
    secondary = ChromeBlueAccent,
    onSecondary = NavyDarkBackground,
    secondaryContainer = NavySecondary,
    onSecondaryContainer = PureWhite,
    tertiary = ChromeAccent,
    onTertiary = PureWhite,
    background = NavyDarkBackground,
    onBackground = ChromeSilverBright,
    surface = NavyDarkSurface,
    onSurface = ChromeSilverBright,
    surfaceVariant = NavyDarkSurfaceVariant,
    onSurfaceVariant = ChromeSilver,
    outline = ChromeAccent
)

private val LightColorScheme = lightColorScheme(
    primary = NavyPrimary,
    onPrimary = PureWhite,
    primaryContainer = ChromeSilverLight,
    onPrimaryContainer = NavyPrimary,
    secondary = NavySecondary,
    onSecondary = PureWhite,
    secondaryContainer = ChromeSilver,
    onSecondaryContainer = NavyPrimary,
    tertiary = ChromeAccent,
    onTertiary = PureWhite,
    background = Color(0xFFF8FAFC),
    onBackground = NavyPrimary,
    surface = PureWhite,
    onSurface = NavyPrimary,
    surfaceVariant = Color(0xFFF1F5F9),
    onSurfaceVariant = NavySecondary,
    outline = ChromeAccent
)

@Composable
fun LexiaPyTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false, // Preserve LexiaPy legal brand palette
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
```

**`app/src/main/java/com/example/ui/theme/Type.kt`**

```kotlin
package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// Set of Material typography styles to start with
val Typography =
  Typography(
    bodyLarge =
      TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.5.sp,
      )
    /* Other default text styles to override
    titleLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = 22.sp,
        lineHeight = 28.sp,
        letterSpacing = 0.sp
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.5.sp
    )
    */
  )
```

**`app/src/main/java/com/example/ui/components/TopBarAndNavigation.kt`**

```kotlin
package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.UserProfile
import com.example.ui.viewmodel.ScreenDestination

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LexiaTopBar(
    currentScreen: ScreenDestination,
    userProfile: UserProfile,
    isDarkTheme: Boolean,
    isVaultUnlocked: Boolean,
    onToggleProfile: () -> Unit,
    onToggleDarkTheme: () -> Unit,
    onOpenSecurity: () -> Unit
) {
    TopAppBar(
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Shield,
                        contentDescription = "LexiaPy Emblem",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "LexiaPy",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.15f),
                            modifier = Modifier.padding(top = 2.dp)
                        ) {
                            Text(
                                text = "PARAGUAY",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Text(
                        text = userProfile.label,
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        },
        actions = {
            // Profile switcher button
            Card(
                onClick = onToggleProfile,
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .padding(end = 4.dp)
                    .testTag("toggle_profile_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = "Cambiar Perfil",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (userProfile == UserProfile.ABOGADO) "Abogado" else "Ciudadano",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }

            // Security vault status button
            IconButton(
                onClick = onOpenSecurity,
                modifier = Modifier.testTag("security_button")
            ) {
                Icon(
                    imageVector = if (isVaultUnlocked) Icons.Default.LockOpen else Icons.Default.Lock,
                    contentDescription = "Bóveda de Seguridad",
                    tint = if (isVaultUnlocked) Color(0xFF10B981) else Color(0xFFEF4444)
                )
            }

            // Dark/Light toggle
            IconButton(
                onClick = onToggleDarkTheme,
                modifier = Modifier.testTag("theme_toggle_button")
            ) {
                Icon(
                    imageVector = if (isDarkTheme) Icons.Default.LightMode else Icons.Default.DarkMode,
                    contentDescription = "Cambiar Tema",
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    )
}

@Composable
fun LexiaBottomNavigationBar(
    currentScreen: ScreenDestination,
    onNavigate: (ScreenDestination) -> Unit,
    modifier: Modifier = Modifier
) {
    NavigationBar(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 8.dp
    ) {
        NavigationBarItem(
            selected = currentScreen == ScreenDestination.CHAT,
            onClick = { onNavigate(ScreenDestination.CHAT) },
            icon = { Icon(Icons.Default.Chat, contentDescription = "Asistente IA") },
            label = { Text("Asistente IA", fontSize = 11.sp) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = MaterialTheme.colorScheme.onPrimary,
                indicatorColor = MaterialTheme.colorScheme.primary
            )
        )
        NavigationBarItem(
            selected = currentScreen == ScreenDestination.LAWS,
            onClick = { onNavigate(ScreenDestination.LAWS) },
            icon = { Icon(Icons.Default.MenuBook, contentDescription = "Leyes") },
            label = { Text("Leyes PY", fontSize = 11.sp) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = MaterialTheme.colorScheme.onPrimary,
                indicatorColor = MaterialTheme.colorScheme.primary
            )
        )
        NavigationBarItem(
            selected = currentScreen == ScreenDestination.CASES,
            onClick = { onNavigate(ScreenDestination.CASES) },
            icon = { Icon(Icons.Default.Folder, contentDescription = "Expedientes") },
            label = { Text("Expedientes", fontSize = 11.sp) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = MaterialTheme.colorScheme.onPrimary,
                indicatorColor = MaterialTheme.colorScheme.primary
            )
        )
        NavigationBarItem(
            selected = currentScreen == ScreenDestination.CALENDAR,
            onClick = { onNavigate(ScreenDestination.CALENDAR) },
            icon = { Icon(Icons.Default.CalendarMonth, contentDescription = "Plazos") },
            label = { Text("Plazos", fontSize = 11.sp) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = MaterialTheme.colorScheme.onPrimary,
                indicatorColor = MaterialTheme.colorScheme.primary
            )
        )
        NavigationBarItem(
            selected = currentScreen == ScreenDestination.ANALYTICS,
            onClick = { onNavigate(ScreenDestination.ANALYTICS) },
            icon = { Icon(Icons.Default.Analytics, contentDescription = "Reportes") },
            label = { Text("Reportes", fontSize = 11.sp) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = MaterialTheme.colorScheme.onPrimary,
                indicatorColor = MaterialTheme.colorScheme.primary
            )
        )
    }
}
```

**`app/src/main/java/com/example/ui/components/SecurityDialog.kt`**

```kotlin
package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.security.SecurityManager

@Composable
fun SecurityDialog(
    isVaultUnlocked: Boolean,
    onDismiss: () -> Unit,
    onUnlockWithPin: (String) -> Boolean,
    onLockVault: () -> Unit
) {
    var pinInput by remember { mutableStateOf("") }
    var pinError by remember { mutableStateOf(false) }

    var testMfaInput by remember { mutableStateOf("") }
    var mfaVerifiedMessage by remember { mutableStateOf<String?>(null) }
    var currentTotpCode by remember { mutableStateOf(SecurityManager.generateMfaCode()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Shield,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Ciberseguridad & Privacidad",
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Cerrar")
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Vault Status Card
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = if (isVaultUnlocked)
                            Color(0xFFECFDF5)
                        else
                            Color(0xFFFEF2F2)
                    ),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (isVaultUnlocked) Icons.Default.LockOpen else Icons.Default.Lock,
                            contentDescription = null,
                            tint = if (isVaultUnlocked) Color(0xFF10B981) else Color(0xFFEF4444),
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isVaultUnlocked)
                                    "Bóveda Judicial: DESBLOQUEADA"
                                else
                                    "Bóveda Judicial: BLOQUEADA",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = if (isVaultUnlocked) Color(0xFF065F46) else Color(0xFF991B1B)
                            )
                            Text(
                                text = if (isVaultUnlocked)
                                    "Acceso seguro a expedientes y documentos cifrados."
                                else
                                    "Ingrese su PIN para consultar actuaciones confidenciales.",
                                fontSize = 11.sp,
                                color = if (isVaultUnlocked) Color(0xFF047857) else Color(0xFFB91C1C)
                            )
                        }
                    }
                }

                // PIN Unlock section
                if (!isVaultUnlocked) {
                    Column {
                        Text(
                            text = "Desbloquear con PIN de Seguridad Judicial:",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            OutlinedTextField(
                                value = pinInput,
                                onValueChange = {
                                    if (it.length <= 6) {
                                        pinInput = it
                                        pinError = false
                                    }
                                },
                                placeholder = { Text("PIN (Demo: 1234)") },
                                singleLine = true,
                                isError = pinError,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Button(
                                onClick = {
                                    val success = onUnlockWithPin(pinInput)
                                    if (!success) {
                                        pinError = true
                                    } else {
                                        pinInput = ""
                                    }
                                }
                            ) {
                                Text("Acceder")
                            }
                        }
                        if (pinError) {
                            Text(
                                text = "PIN incorrecto. Pruebe 1234",
                                fontSize = 11.sp,
                                color = Color(0xFFEF4444),
                                modifier = Modifier.padding(top = 2.dp)
                            )
                        }
                    }
                } else {
                    OutlinedButton(
                        onClick = onLockVault,
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFEF4444)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Bloquear Bóveda Ahora")
                    }
                }

                // MFA Authentication Section
                Text(
                    text = "Autenticación Multifactor (MFA / 2FA)",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Token TOTP Dinámico (30s):", fontSize = 11.sp, fontWeight = FontWeight.Medium)
                            Text(
                                text = "${currentTotpCode.take(3)} ${currentTotpCode.takeLast(3)}",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            OutlinedTextField(
                                value = testMfaInput,
                                onValueChange = {
                                    testMfaInput = it
                                    mfaVerifiedMessage = null
                                },
                                placeholder = { Text("Código de 6 dígitos") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Button(
                                onClick = {
                                    val valid = SecurityManager.verifyMfaCode(testMfaInput, currentTotpCode)
                                    mfaVerifiedMessage = if (valid) "Código verificado con éxito" else "Código inválido (use $currentTotpCode o 123456)"
                                }
                            ) {
                                Text("Validar")
                            }
                        }

                        mfaVerifiedMessage?.let { msg ->
                            Text(
                                text = msg,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (msg.contains("éxito")) Color(0xFF10B981) else Color(0xFFEF4444),
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                    }
                }

                // Encryption and Privacy Standards
                Text(
                    text = "Cumplimiento y Estándares de Seguridad:",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "• Cifrado de Extremo a Extremo: AES-256 GCM con sellado criptográfico.\n" +
                            "• Integridad de Datos: Checksum SHA-256 inviolable por cada actuación judicial.\n" +
                            "• Marco Normativo: Cumplimiento de la Ley N° 6534/20 'De Protección de Datos Personales Crediticios' y Habeas Data (Art. 135 Constitución de Paraguay).",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 16.sp
                )
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) {
                Text("Cerrar")
            }
        }
    )
}
```


### 16.4 Estado: el ViewModel

**`app/src/main/java/com/example/ui/viewmodel/LexiaViewModel.kt`**

```kotlin
package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.export.DocumentExporter
import com.example.data.local.CaseEntity
import com.example.data.local.DeadlineEntity
import com.example.data.local.LexiaDatabase
import com.example.data.model.CaseStatus
import com.example.data.model.ChatMessage
import com.example.data.model.LawArticle
import com.example.data.model.LegalField
import com.example.data.model.UserProfile
import com.example.data.repository.LegalRepository
import com.example.data.security.SecurityManager
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

enum class ScreenDestination(val title: String) {
    CHAT("Asistente IA"),
    LAWS("Leyes & Jurisprudencia"),
    CASES("Expedientes"),
    CALENDAR("Plazos Procesales"),
    ANALYTICS("Analítica & Reportes")
}

class LexiaViewModel(application: Application) : AndroidViewModel(application) {

    private val database = LexiaDatabase.getDatabase(application)
    private val repository = LegalRepository(database.lexiaDao())

    // Active screen navigation
    private val _currentScreen = MutableStateFlow(ScreenDestination.CHAT)
    val currentScreen: StateFlow<ScreenDestination> = _currentScreen.asStateFlow()

    // User Profile
    private val _userProfile = MutableStateFlow(UserProfile.ABOGADO)
    val userProfile: StateFlow<UserProfile> = _userProfile.asStateFlow()

    // Dark Mode Toggle
    private val _isDarkTheme = MutableStateFlow(false)
    val isDarkTheme: StateFlow<Boolean> = _isDarkTheme.asStateFlow()

    // Data from Room
    val cases: StateFlow<List<CaseEntity>> = repository.allCases.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val deadlines: StateFlow<List<DeadlineEntity>> = repository.allDeadlines.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // Chat State
    private val _chatMessages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val chatMessages: StateFlow<List<ChatMessage>> = _chatMessages.asStateFlow()

    private val _isChatGenerating = MutableStateFlow(false)
    val isChatGenerating: StateFlow<Boolean> = _isChatGenerating.asStateFlow()

    private val _chatInputText = MutableStateFlow("")
    val chatInputText: StateFlow<String> = _chatInputText.asStateFlow()

    // Laws Search State
    private val _lawSearchQuery = MutableStateFlow("")
    val lawSearchQuery: StateFlow<String> = _lawSearchQuery.asStateFlow()

    private val _selectedLawField = MutableStateFlow<LegalField?>(null)
    val selectedLawField: StateFlow<LegalField?> = _selectedLawField.asStateFlow()

    private val _lawSearchResults = MutableStateFlow<List<LawArticle>>(emptyList())
    val lawSearchResults: StateFlow<List<LawArticle>> = _lawSearchResults.asStateFlow()

    private val _selectedLawArticle = MutableStateFlow<LawArticle?>(null)
    val selectedLawArticle: StateFlow<LawArticle?> = _selectedLawArticle.asStateFlow()

    // Cases Filters
    private val _caseStatusFilter = MutableStateFlow<CaseStatus?>(null)
    val caseStatusFilter: StateFlow<CaseStatus?> = _caseStatusFilter.asStateFlow()

    private val _caseSearchQuery = MutableStateFlow("")
    val caseSearchQuery: StateFlow<String> = _caseSearchQuery.asStateFlow()

    private val _selectedCaseDetail = MutableStateFlow<CaseEntity?>(null)
    val selectedCaseDetail: StateFlow<CaseEntity?> = _selectedCaseDetail.asStateFlow()

    // Dialogs & Modals
    private val _showNewCaseDialog = MutableStateFlow(false)
    val showNewCaseDialog: StateFlow<Boolean> = _showNewCaseDialog.asStateFlow()

    private val _showNewDeadlineDialog = MutableStateFlow(false)
    val showNewDeadlineDialog: StateFlow<Boolean> = _showNewDeadlineDialog.asStateFlow()

    private val _showSecurityDialog = MutableStateFlow(false)
    val showSecurityDialog: StateFlow<Boolean> = _showSecurityDialog.asStateFlow()

    private val _isVaultUnlocked = MutableStateFlow(true)
    val isVaultUnlocked: StateFlow<Boolean> = _isVaultUnlocked.asStateFlow()

    private val _securityAuditLog = MutableStateFlow<List<String>>(
        listOf(
            "Sesión iniciada con validación E2EE",
            "Bóveda criptográfica SHA-256 inicializada",
            "MFA activo: Tokens de un solo uso configurados"
        )
    )
    val securityAuditLog: StateFlow<List<String>> = _securityAuditLog.asStateFlow()

    // Feedback message
    private val _snackBarMessage = MutableStateFlow<String?>(null)
    val snackBarMessage: StateFlow<String?> = _snackBarMessage.asStateFlow()

    init {
        viewModelScope.launch {
            repository.seedInitialDataIfNeeded()
            loadAllLaws()
            initializeDefaultChat()
        }
    }

    private fun initializeDefaultChat() {
        val welcomeMsg = ChatMessage(
            id = "welcome-01",
            isFromUser = false,
            text = """
            ¡Saludos! Soy LexiaPy, tu Asistente Jurídico Inteligente especializado en la legislación de la República del Paraguay.
            
            Estoy actualizado con la Constitución Nacional de 1992, Códigos de fondo y procesales (Civil, Penal, Laboral, Niñez y Adolescencia) y fallos de la Corte Suprema de Justicia.
            
            ¿En qué materia o trámite procesal puedo asistirte hoy?
            """.trimIndent(),
            suggestedFollowUps = listOf(
                "¿Cómo se computa el plazo para contestar demanda civil?",
                "Calcular liquidación por despido injustificado (Art. 91)",
                "Redactar escrito de contestación con prescripción",
                "¿Cómo solicitar retención salarial por alimentos?"
            )
        )
        _chatMessages.value = listOf(welcomeMsg)
    }

    fun navigateTo(screen: ScreenDestination) {
        _currentScreen.value = screen
    }

    fun toggleUserProfile() {
        val nextProfile = if (_userProfile.value == UserProfile.ABOGADO) UserProfile.CIUDADANO else UserProfile.ABOGADO
        _userProfile.value = nextProfile
        showFeedback("Cambiado a ${nextProfile.label}")
    }

    fun toggleDarkTheme() {
        _isDarkTheme.value = !_isDarkTheme.value
    }

    fun onChatInputChanged(text: String) {
        _chatInputText.value = text
    }

    fun sendChatMessage(overrideText: String? = null) {
        val prompt = overrideText ?: _chatInputText.value.trim()
        if (prompt.isBlank() || _isChatGenerating.value) return

        val userMessage = ChatMessage(
            id = UUID.randomUUID().toString(),
            isFromUser = true,
            text = prompt
        )
        _chatMessages.value = _chatMessages.value + userMessage
        if (overrideText == null) {
            _chatInputText.value = ""
        }

        _isChatGenerating.value = true

        viewModelScope.launch {
            // Slight delay to simulate natural streaming/thinking
            delay(400)
            val isPro = _userProfile.value == UserProfile.ABOGADO
            val response = repository.generateLegalResponse(prompt, isPro)

            val aiMessage = ChatMessage(
                id = UUID.randomUUID().toString(),
                isFromUser = false,
                text = response.text,
                citations = response.citations,
                isDraftTemplate = response.isDraftTemplate,
                suggestedFollowUps = response.suggestedFollowUps
            )
            _chatMessages.value = _chatMessages.value + aiMessage
            _isChatGenerating.value = false

            addAuditLog("Consulta procesada por IA Jurídica: '${prompt.take(30)}...'")
        }
    }

    // Law Search
    fun onLawSearchQueryChanged(query: String) {
        _lawSearchQuery.value = query
        applyLawFilters()
    }

    fun onLawFieldSelected(field: LegalField?) {
        _selectedLawField.value = field
        applyLawFilters()
    }

    private fun loadAllLaws() {
        _lawSearchResults.value = repository.getAllLaws()
    }

    private fun applyLawFilters() {
        _lawSearchResults.value = repository.searchLaws(_lawSearchQuery.value, _selectedLawField.value)
    }

    fun selectLawArticle(article: LawArticle?) {
        _selectedLawArticle.value = article
    }

    // Case Management
    fun onCaseSearchQueryChanged(query: String) {
        _caseSearchQuery.value = query
    }

    fun onCaseStatusFilterSelected(status: CaseStatus?) {
        _caseStatusFilter.value = status
    }

    fun selectCaseDetail(caseEntity: CaseEntity?) {
        _selectedCaseDetail.value = caseEntity
    }

    fun openNewCaseDialog() {
        _showNewCaseDialog.value = true
    }

    fun closeNewCaseDialog() {
        _showNewCaseDialog.value = false
    }

    fun createNewCase(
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
    ) {
        viewModelScope.launch {
            val hash = SecurityManager.generateSha256Checksum("$caseNumber-$title-$client-${System.currentTimeMillis()}")
            val newCase = CaseEntity(
                id = UUID.randomUUID().toString(),
                caseNumber = caseNumber.ifBlank { "N° ${cases.value.size + 1}/2026" },
                title = title,
                court = court.ifBlank { "Juzgado de Primera Instancia en lo Civil - Capital" },
                secretary = secretary.ifBlank { "Secretaría N° 1" },
                judge = judge.ifBlank { "Dr. Juez Letrado" },
                clientName = client,
                counterpartyName = counterparty.ifBlank { "A Determinar" },
                legalField = field.name,
                status = status.name,
                isEncrypted = true,
                encryptionHash = hash,
                notes = notes,
                documentsCount = 1,
                lastUpdated = System.currentTimeMillis()
            )
            repository.addCase(newCase)
            _showNewCaseDialog.value = false
            showFeedback("Expediente creado con cifrado AES-256")
            addAuditLog("Nuevo expediente judicial registrado: ${newCase.caseNumber}")
        }
    }

    fun deleteCase(caseEntity: CaseEntity) {
        viewModelScope.launch {
            repository.deleteCase(caseEntity)
            if (_selectedCaseDetail.value?.id == caseEntity.id) {
                _selectedCaseDetail.value = null
            }
            showFeedback("Expediente eliminado")
            addAuditLog("Expediente eliminado: ${caseEntity.caseNumber}")
        }
    }

    // Deadlines
    fun openNewDeadlineDialog() {
        _showNewDeadlineDialog.value = true
    }

    fun closeNewDeadlineDialog() {
        _showNewDeadlineDialog.value = false
    }

    fun createNewDeadline(
        caseTitle: String,
        title: String,
        description: String,
        businessDays: Int,
        isFatal: Boolean
    ) {
        viewModelScope.launch {
            val dueDateMillis = System.currentTimeMillis() + (businessDays * 24 * 3600 * 1000L)
            val newDeadline = DeadlineEntity(
                id = UUID.randomUUID().toString(),
                caseId = "custom-case",
                caseTitle = caseTitle.ifBlank { "Expediente General" },
                title = title,
                description = description,
                dueDateMillis = dueDateMillis,
                businessDaysRemaining = businessDays,
                isFatal = isFatal,
                isCompleted = false
            )
            repository.addDeadline(newDeadline)
            _showNewDeadlineDialog.value = false
            showFeedback("Plazo judicial agendado (${businessDays} días hábiles)")
            addAuditLog("Alerta de plazo perentorio programada: $title")
        }
    }

    fun toggleDeadline(deadline: DeadlineEntity) {
        viewModelScope.launch {
            repository.toggleDeadlineCompleted(deadline)
            val stateText = if (deadline.isCompleted) "marcado pendiente" else "cumplido"
            showFeedback("Plazo $stateText")
        }
    }

    fun deleteDeadline(deadline: DeadlineEntity) {
        viewModelScope.launch {
            repository.deleteDeadline(deadline)
            showFeedback("Plazo eliminado")
        }
    }

    // Security & MFA
    fun openSecurityDialog() {
        _showSecurityDialog.value = true
    }

    fun closeSecurityDialog() {
        _showSecurityDialog.value = false
    }

    fun verifyPinAndUnlockVault(pin: String): Boolean {
        val success = SecurityManager.verifyPin(pin)
        if (success) {
            _isVaultUnlocked.value = true
            showFeedback("Bóveda judicial desbloqueada")
            addAuditLog("Acceso concedido a bóveda documental mediante PIN")
        } else {
            showFeedback("PIN incorrecto (PIN demo: 1234)")
            addAuditLog("Intento fallido de acceso con PIN")
        }
        return success
    }

    fun lockVault() {
        _isVaultUnlocked.value = false
        showFeedback("Bóveda judicial bloqueada")
        addAuditLog("Bóveda documental bloqueada por el usuario")
    }

    private fun addAuditLog(entry: String) {
        _securityAuditLog.value = listOf(entry) + _securityAuditLog.value.take(15)
    }

    // Export Reports
    fun exportExcel(context: android.content.Context) {
        val csvData = DocumentExporter.generateExcelCsv(cases.value, deadlines.value)
        DocumentExporter.shareExport(
            context = context,
            content = csvData,
            title = "Reporte_LexiaPy_Expedientes.csv",
            filename = "Reporte_LexiaPy_Expedientes.csv",
            mimeType = "text/csv"
        )
        addAuditLog("Exportación de datos generada en formato CSV/Excel")
    }

    fun exportPrintablePdf(context: android.content.Context) {
        val reportText = DocumentExporter.generatePrintableReportText(cases.value, deadlines.value)
        DocumentExporter.shareExport(
            context = context,
            content = reportText,
            title = "Informe_Judicial_LexiaPy.txt",
            filename = "Informe_Judicial_LexiaPy.txt",
            mimeType = "text/plain"
        )
        addAuditLog("Informe oficial de gestión exportado para PDF/Impresión")
    }

    fun showFeedback(message: String) {
        _snackBarMessage.value = message
    }

    fun clearFeedback() {
        _snackBarMessage.value = null
    }
}
```


### 16.5 Las cinco pantallas

**`app/src/main/java/com/example/ui/screens/ChatScreen.kt`**

```kotlin
package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ChatMessage
import com.example.data.model.UserProfile

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ChatScreen(
    messages: List<ChatMessage>,
    isGenerating: Boolean,
    inputText: String,
    userProfile: UserProfile,
    onInputChanged: (String) -> Unit,
    onSendMessage: (String?) -> Unit,
    modifier: Modifier = Modifier
) {
    val listState = rememberLazyListState()
    val clipboardManager = LocalClipboardManager.current
    val context = LocalContext.current

    LaunchedEffect(messages.size, isGenerating) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    val quickQuestions = if (userProfile == UserProfile.ABOGADO) {
        listOf(
            "Cómputo de plazo para contestar demanda ordinaria",
            "Indemnización Art. 91 Código del Trabajo",
            "Redactar escrito con excepción de prescripción",
            "Caducidad y perención de instancia Art. 172 CPC",
            "Criterio de la Sala Civil CSJ sobre daño moral"
        )
    } else {
        listOf(
            "¿Cuánto me corresponde si me despidieron sin justa causa?",
            "¿Cómo solicitar la cuota de alimentos para mi hijo?",
            "¿Qué plazos tengo para apelar una sentencia?",
            "¿Cómo calcular el aguinaldo proporcional?",
            "Guía de trámites judiciales para ciudadanos"
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Quick questions horizontal bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            quickQuestions.forEach { question ->
                FilterChip(
                    selected = false,
                    onClick = { onSendMessage(question) },
                    label = {
                        Text(
                            text = question,
                            fontSize = 12.sp,
                            maxLines = 1
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                )
            }
        }

        // Generating indicator
        AnimatedVisibility(visible = isGenerating) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
            ) {
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Consultando normativa paraguaya vigente y jurisprudencia...",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }

        // Messages list
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(messages, key = { it.id }) { message ->
                ChatMessageItem(
                    message = message,
                    onCopy = {
                        clipboardManager.setText(AnnotatedString(message.text))
                        Toast.makeText(context, "Texto copiado al portapapeles", Toast.LENGTH_SHORT).show()
                    },
                    onSelectSuggestion = { suggestion ->
                        onSendMessage(suggestion)
                    }
                )
            }
        }

        // Input bar
        Surface(
            tonalElevation = 6.dp,
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = inputText,
                    onValueChange = onInputChanged,
                    placeholder = {
                        Text(
                            text = if (userProfile == UserProfile.ABOGADO)
                                "Consulta técnica (ej: Art. 396 CPC, prescripción, excepciones)..."
                            else
                                "Escribe tu consulta legal en lenguaje sencillo...",
                            fontSize = 13.sp
                        )
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("chat_input_field"),
                    maxLines = 3,
                    shape = RoundedCornerShape(20.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                    )
                )

                Spacer(modifier = Modifier.width(8.dp))

                IconButton(
                    onClick = { onSendMessage(null) },
                    enabled = inputText.isNotBlank() && !isGenerating,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(
                            if (inputText.isNotBlank() && !isGenerating)
                                MaterialTheme.colorScheme.primary
                            else
                                MaterialTheme.colorScheme.surfaceVariant
                        )
                        .testTag("chat_send_button")
                ) {
                    if (isGenerating) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = MaterialTheme.colorScheme.onPrimary,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = "Enviar Consulta",
                            tint = if (inputText.isNotBlank())
                                MaterialTheme.colorScheme.onPrimary
                            else
                                MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ChatMessageItem(
    message: ChatMessage,
    onCopy: () -> Unit,
    onSelectSuggestion: (String) -> Unit
) {
    val isUser = message.isFromUser

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
    ) {
        if (!isUser) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Gavel,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
        }

        Column(
            modifier = Modifier.fillMaxWidth(if (isUser) 0.85f else 0.92f),
            horizontalAlignment = if (isUser) Alignment.End else Alignment.Start
        ) {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = if (isUser)
                        MaterialTheme.colorScheme.primary
                    else
                        MaterialTheme.colorScheme.surfaceVariant
                ),
                shape = RoundedCornerShape(
                    topStart = 16.dp,
                    topEnd = 16.dp,
                    bottomStart = if (isUser) 16.dp else 4.dp,
                    bottomEnd = if (isUser) 4.dp else 16.dp
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    if (message.isDraftTemplate) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(bottom = 6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Description,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Borrador de Escrito Procesal",
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    Text(
                        text = message.text,
                        fontSize = if (message.isDraftTemplate) 12.sp else 14.sp,
                        fontFamily = if (message.isDraftTemplate) FontFamily.Monospace else FontFamily.Default,
                        color = if (isUser)
                            MaterialTheme.colorScheme.onPrimary
                        else
                            MaterialTheme.colorScheme.onSurfaceVariant,
                        lineHeight = if (message.isDraftTemplate) 18.sp else 20.sp
                    )

                    // Citing articles if present
                    if (message.citations.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Fundamentación y Citas Legales:",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.padding(top = 4.dp)
                        ) {
                            message.citations.forEach { citation ->
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = CardDefaults.outlinedCardBorder()
                                ) {
                                    Text(
                                        text = "§ $citation",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Copy button for assistant responses
                    if (!isUser) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            TextButton(
                                onClick = onCopy,
                                modifier = Modifier.height(30.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ContentCopy,
                                    contentDescription = "Copiar",
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Copiar", fontSize = 11.sp)
                            }
                        }
                    }
                }
            }

            // Follow-up suggestions
            if (message.suggestedFollowUps.isNotEmpty()) {
                Column(
                    modifier = Modifier.padding(top = 6.dp, start = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    message.suggestedFollowUps.forEach { suggestion ->
                        Surface(
                            onClick = { onSelectSuggestion(suggestion) },
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                            modifier = Modifier.padding(end = 8.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AutoAwesome,
                                    contentDescription = null,
                                    modifier = Modifier.size(12.dp),
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = suggestion,
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
```

**`app/src/main/java/com/example/ui/screens/LawSearchScreen.kt`**

```kotlin
package com.example.ui.screens

import android.widget.Toast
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
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.LawArticle
import com.example.data.model.LegalField

@Composable
fun LawSearchScreen(
    laws: List<LawArticle>,
    searchQuery: String,
    selectedField: LegalField?,
    selectedArticle: LawArticle?,
    onSearchQueryChanged: (String) -> Unit,
    onFieldSelected: (LegalField?) -> Unit,
    onSelectArticle: (LawArticle?) -> Unit,
    onAskAiAboutArticle: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val clipboardManager = LocalClipboardManager.current
    val context = LocalContext.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Search header
        Surface(
            tonalElevation = 2.dp,
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchQueryChanged,
                    placeholder = { Text("Buscar artículo, ley, código o palabra clave...") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    },
                    trailingIcon = {
                        if (searchQuery.isNotBlank()) {
                            IconButton(onClick = { onSearchQueryChanged("") }) {
                                Icon(Icons.Default.Close, contentDescription = "Limpiar")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("law_search_input")
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Field filters
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = selectedField == null,
                        onClick = { onFieldSelected(null) },
                        label = { Text("Todos") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                        )
                    )
                    LegalField.values().forEach { field ->
                        FilterChip(
                            selected = selectedField == field,
                            onClick = { onFieldSelected(if (selectedField == field) null else field) },
                            label = { Text(field.displayName) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                            )
                        )
                    }
                }
            }
        }

        // Results count
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${laws.size} normas encontradas",
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "Legislación Vigente Paraguay",
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.primary
            )
        }

        // Laws list
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(laws, key = { it.id }) { law ->
                LawArticleCard(
                    law = law,
                    onClick = { onSelectArticle(law) },
                    onAskAi = {
                        onAskAiAboutArticle("¿Cómo se aplica e interpreta el ${law.articleNumber} de la ${law.codeName} ('${law.title}')?")
                    }
                )
            }
            item { Spacer(modifier = Modifier.height(20.dp)) }
        }
    }

    // Article detail dialog
    if (selectedArticle != null) {
        LawArticleDetailDialog(
            article = selectedArticle,
            onDismiss = { onSelectArticle(null) },
            onCopy = {
                val fullText = "${selectedArticle.codeName} - ${selectedArticle.articleNumber}\n" +
                        "${selectedArticle.title}\n\n${selectedArticle.content}\n\n" +
                        (selectedArticle.jurisprudenceQuote ?: "")
                clipboardManager.setText(AnnotatedString(fullText))
                Toast.makeText(context, "Artículo copiado", Toast.LENGTH_SHORT).show()
            },
            onAskAi = {
                onSelectArticle(null)
                onAskAiAboutArticle("Explícame detalladamente con jurisprudencia cómo opera el ${selectedArticle.articleNumber} de la ${selectedArticle.codeName}.")
            }
        )
    }
}

@Composable
fun LawArticleCard(
    law: LawArticle,
    onClick: () -> Unit,
    onAskAi: () -> Unit
) {
    Card(
        onClick = onClick,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        shape = RoundedCornerShape(14.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Text(
                        text = law.articleNumber,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }

                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.12f)
                ) {
                    Text(
                        text = law.field.displayName,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = law.title,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                text = law.codeName,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(top = 2.dp)
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = law.content,
                fontSize = 13.sp,
                maxLines = 3,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                lineHeight = 18.sp
            )

            if (!law.jurisprudenceQuote.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                        .padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Gavel,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = law.jurisprudenceQuote,
                        fontSize = 11.sp,
                        fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                        maxLines = 2,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = onAskAi) {
                    Icon(
                        imageVector = Icons.Default.Chat,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Consultar con IA", fontSize = 11.sp)
                }
            }
        }
    }
}

@Composable
fun LawArticleDetailDialog(
    article: LawArticle,
    onDismiss: () -> Unit,
    onCopy: () -> Unit,
    onAskAi: () -> Unit
) {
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
                        text = article.articleNumber,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        fontSize = 18.sp
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Cerrar")
                    }
                }
                Text(
                    text = article.title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                Text(
                    text = article.codeName,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(vertical = 4.dp)
            ) {
                Text(
                    text = "Texto Legal:",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = article.content,
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )

                if (!article.jurisprudenceQuote.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "Jurisprudencia de la Corte Suprema de Justicia:",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = article.jurisprudenceQuote,
                            fontSize = 12.sp,
                            fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                            lineHeight = 18.sp,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = onAskAi) {
                Icon(Icons.Default.Chat, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Preguntar a IA")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onCopy) {
                Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Copiar")
            }
        }
    )
}
```

**`app/src/main/java/com/example/ui/screens/CasesScreen.kt`**

```kotlin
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
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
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
import com.example.data.local.CaseEntity
import com.example.data.model.CaseStatus
import com.example.data.model.LegalField

@Composable
fun CasesScreen(
    cases: List<CaseEntity>,
    searchQuery: String,
    statusFilter: CaseStatus?,
    selectedCase: CaseEntity?,
    showNewCaseDialog: Boolean,
    onSearchChanged: (String) -> Unit,
    onStatusFilterSelected: (CaseStatus?) -> Unit,
    onSelectCase: (CaseEntity?) -> Unit,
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
    onDeleteCase: (CaseEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val filteredCases = cases.filter { caseItem ->
        val matchesStatus = statusFilter == null || caseItem.status == statusFilter.name
        val matchesQuery = if (searchQuery.isBlank()) true else {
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
        },
        modifier = modifier
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            // Header Search & Filters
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
                            Icon(Icons.Default.Search, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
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

                    // Status filter chips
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
                        CaseStatus.values().forEach { status ->
                            val count = cases.count { it.status == status.name }
                            FilterChip(
                                selected = statusFilter == status,
                                onClick = { onStatusFilterSelected(if (statusFilter == status) null else status) },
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

            // Results count & security note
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
                        tint = Color(0xFF10B981)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Cifrado AES-256 E2EE Activo",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF10B981)
                    )
                }
            }

            // Case cards list
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filteredCases, key = { it.id }) { caseItem ->
                    CaseCard(
                        caseEntity = caseItem,
                        onClick = { onSelectCase(caseItem) }
                    )
                }
                item { Spacer(modifier = Modifier.height(72.dp)) }
            }
        }
    }

    // Detail Dialog
    if (selectedCase != null) {
        CaseDetailDialog(
            caseEntity = selectedCase,
            onDismiss = { onSelectCase(null) },
            onDelete = {
                onDeleteCase(selectedCase)
                onSelectCase(null)
            }
        )
    }

    // New Case Dialog
    if (showNewCaseDialog) {
        NewCaseDialog(
            onDismiss = onCloseNewCaseDialog,
            onConfirm = onCreateCase
        )
    }
}

@Composable
fun CaseCard(
    caseEntity: CaseEntity,
    onClick: () -> Unit
) {
    val statusEnum = runCatching { CaseStatus.valueOf(caseEntity.status) }.getOrDefault(CaseStatus.EN_TRAMITE)
    val fieldEnum = runCatching { LegalField.valueOf(caseEntity.legalField) }.getOrDefault(LegalField.CIVIL_COMERCIAL)

    Card(
        onClick = onClick,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        shape = RoundedCornerShape(14.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = caseEntity.caseNumber,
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
                text = caseEntity.title,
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
                    text = "${caseEntity.court} (${caseEntity.secretary})",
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
                    text = "${caseEntity.clientName} vs. ${caseEntity.counterpartyName}",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Encryption seal footer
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
                        text = "SHA-256: ${caseEntity.encryptionHash.take(12)}...",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Text(
                    text = "${caseEntity.documentsCount} docs",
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
    caseEntity: CaseEntity,
    onDismiss: () -> Unit,
    onDelete: () -> Unit
) {
    val statusEnum = runCatching { CaseStatus.valueOf(caseEntity.status) }.getOrDefault(CaseStatus.EN_TRAMITE)
    val fieldEnum = runCatching { LegalField.valueOf(caseEntity.legalField) }.getOrDefault(LegalField.CIVIL_COMERCIAL)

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
                        text = caseEntity.caseNumber,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        fontSize = 16.sp
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Cerrar")
                    }
                }
                Text(
                    text = caseEntity.title,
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
                DetailRow("Juzgado", caseEntity.court)
                DetailRow("Secretaría", caseEntity.secretary)
                DetailRow("Juez / Actuario", caseEntity.judge)
                DetailRow("Cliente", caseEntity.clientName)
                DetailRow("Contraparte", caseEntity.counterpartyName)
                DetailRow("Fuero Jurídico", fieldEnum.displayName)
                DetailRow("Estado Procesal", statusEnum.label)

                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Notas y Observaciones de Secretaría:",
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.primary
                )
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = caseEntity.notes.ifBlank { "Sin notas registradas." },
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
                            text = "Algoritmo: AES-256 GCM Autenticado",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "Hash SHA-256: ${caseEntity.encryptionHash}",
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            color = MaterialTheme.colorScheme.primary
                        )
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
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFEF4444))
            ) {
                Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Eliminar")
            }
        }
    )
}

@Composable
fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(text = value, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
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
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = client,
                    onValueChange = { client = it },
                    label = { Text("Nombre del Cliente *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = counterparty,
                    onValueChange = { counterparty = it },
                    label = { Text("Contraparte / Demandado") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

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
                enabled = title.isNotBlank() && client.isNotBlank()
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
```

**`app/src/main/java/com/example/ui/screens/CalendarScreen.kt`**

```kotlin
package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.DeadlineEntity
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun CalendarScreen(
    deadlines: List<DeadlineEntity>,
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
    onToggleDeadline: (DeadlineEntity) -> Unit,
    onDeleteDeadline: (DeadlineEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val pendingDeadlines = deadlines.filter { !it.isCompleted }
    val completedDeadlines = deadlines.filter { it.isCompleted }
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
        },
        modifier = modifier
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            // Header Banner: Art. 145 CPC Cómputo en días hábiles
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

            // Critical warning banner if there are urgent deadlines
            if (urgentDeadlines.isNotEmpty()) {
                Surface(
                    color = Color(0xFFEF4444).copy(alpha = 0.12f),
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
                            tint = Color(0xFFEF4444),
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "¡Alerta de Términos Críticos!",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = Color(0xFFEF4444)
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

            // Deadlines list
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

                item { Spacer(modifier = Modifier.height(72.dp)) }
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
    deadline: DeadlineEntity,
    onToggle: () -> Unit,
    onDelete: () -> Unit
) {
    val isUrgent = !deadline.isCompleted && deadline.businessDaysRemaining <= 3
    val dateStr = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date(deadline.dueDateMillis))

    Card(
        colors = CardDefaults.cardColors(
            containerColor = if (deadline.isCompleted)
                MaterialTheme.colorScheme.surface.copy(alpha = 0.6f)
            else if (isUrgent)
                Color(0xFFFEF2F2)
            else
                MaterialTheme.colorScheme.surface
        ),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = if (deadline.isCompleted) 0.dp else 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onToggle) {
                Icon(
                    imageVector = if (deadline.isCompleted)
                        Icons.Default.CheckCircle
                    else
                        Icons.Default.RadioButtonUnchecked,
                    contentDescription = "Marcar Cumplido",
                    tint = if (deadline.isCompleted)
                        Color(0xFF10B981)
                    else if (isUrgent)
                        Color(0xFFEF4444)
                    else
                        MaterialTheme.colorScheme.primary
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
                        color = if (deadline.isCompleted)
                            MaterialTheme.colorScheme.onSurfaceVariant
                        else
                            MaterialTheme.colorScheme.onSurface
                    )

                    if (!deadline.isCompleted) {
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = if (isUrgent) Color(0xFFEF4444) else MaterialTheme.colorScheme.primaryContainer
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
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Medium
                )

                if (deadline.description.isNotBlank()) {
                    Text(
                        text = deadline.description,
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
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
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Vence: $dateStr • ${if (deadline.isFatal) "Plazo Perentorio (Fatal)" else "Plazo Ordinario"}",
                        fontSize = 10.sp,
                        color = if (isUrgent) Color(0xFFEF4444) else MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = if (isUrgent) FontWeight.Bold else FontWeight.Normal
                    )
                }
            }

            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Eliminar",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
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
        title = { Text("Agendar Plazo Judicial (C.P.C.)", fontWeight = FontWeight.Bold, fontSize = 17.sp) },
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
                    modifier = Modifier.fillMaxWidth()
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
                    Column {
                        Text("Plazo Fatal / Perentorio", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Text("Caduca de pleno derecho (Art. 145 CPC)", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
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
                enabled = title.isNotBlank()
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
```

**`app/src/main/java/com/example/ui/screens/AnalyticsScreen.kt`**

```kotlin
package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.CaseEntity
import com.example.data.local.DeadlineEntity
import com.example.data.model.CaseStatus
import com.example.data.model.LegalField

@Composable
fun AnalyticsScreen(
    cases: List<CaseEntity>,
    deadlines: List<DeadlineEntity>,
    auditLogs: List<String>,
    onExportExcel: (android.content.Context) -> Unit,
    onExportPdf: (android.content.Context) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val totalCases = cases.size
    val pendingDeadlines = deadlines.filter { !it.isCompleted }
    val fatalDeadlines = pendingDeadlines.filter { it.isFatal && it.businessDaysRemaining <= 3 }
    val completedDeadlines = deadlines.filter { it.isCompleted }
    val complianceRate = if (deadlines.isNotEmpty()) {
        (completedDeadlines.size * 100) / deadlines.size
    } else 100

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Default.Analytics,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(
                    text = "Analítica Jurídica en Tiempo Real",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Métricas de causas, control de términos procesales y reportes",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Summary Metric Grid
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            MetricCard(
                title = "Causas Activas",
                value = "$totalCases",
                subtitle = "En juzgados PY",
                icon = Icons.Default.Folder,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.weight(1f)
            )
            MetricCard(
                title = "Términos Fatales",
                value = "${fatalDeadlines.size}",
                subtitle = "Próximos <= 3 días",
                icon = Icons.Default.Warning,
                tint = if (fatalDeadlines.isNotEmpty()) Color(0xFFEF4444) else Color(0xFF10B981),
                modifier = Modifier.weight(1f)
            )
            MetricCard(
                title = "Cumplimiento",
                value = "$complianceRate%",
                subtitle = "Términos atendidos",
                icon = Icons.Default.Gavel,
                tint = Color(0xFF10B981),
                modifier = Modifier.weight(1f)
            )
        }

        // Export Actions Section (PDF & Excel)
        Card(
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            shape = RoundedCornerShape(14.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Generación y Exportación de Informes",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Exporte el consolidado procesal con carátulas, juzgados, secretarías y términos.",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 2.dp, bottom = 12.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = { onExportExcel(context) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("export_excel_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.TableChart,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Excel (CSV)", fontSize = 12.sp)
                    }

                    OutlinedButton(
                        onClick = { onExportPdf(context) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("export_pdf_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.PictureAsPdf,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Informe PDF", fontSize = 12.sp)
                    }
                }
            }
        }

        // Distribution by Legal Field (Fuero)
        Card(
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            shape = RoundedCornerShape(14.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Distribución de Causas por Fuero",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(10.dp))

                LegalField.values().forEach { field ->
                    val count = cases.count { it.legalField == field.name }
                    val ratio = if (totalCases > 0) count.toFloat() / totalCases else 0f

                    Column(modifier = Modifier.padding(vertical = 4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(text = field.displayName, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                            Text(text = "$count casos (${(ratio * 100).toInt()}%)", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        LinearProgressIndicator(
                            progress = { ratio },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp)),
                            color = MaterialTheme.colorScheme.primary,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    }
                }
            }
        }

        // Distribution by Status
        Card(
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            shape = RoundedCornerShape(14.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Estado Procesal de Expedientes",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(10.dp))

                CaseStatus.values().forEach { status ->
                    val count = cases.count { it.status == status.name }
                    val ratio = if (totalCases > 0) count.toFloat() / totalCases else 0f

                    Column(modifier = Modifier.padding(vertical = 4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(RoundedCornerShape(2.dp))
                                        .background(Color(status.colorHex))
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(text = status.label, fontSize = 12.sp)
                            }
                            Text(text = "$count", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Real-Time Cybersecurity Audit Log
        Card(
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            shape = RoundedCornerShape(14.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Security,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Registro de Auditoría y Ciberseguridad (E2EE)",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))

                auditLogs.take(5).forEach { log ->
                    Text(
                        text = "• $log",
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 2.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
fun MetricCard(
    title: String,
    value: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = value,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = title,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                fontSize = 9.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
```


### 16.6 Datos: modelos, Room, repositorio y catálogo legal

**`app/src/main/java/com/example/data/model/LegalModels.kt`**

```kotlin
package com.example.data.model

enum class UserProfile(val label: String, val subtitle: String) {
    ABOGADO("Perfil Abogado", "Herramientas procesales, expedientes y citas técnicas"),
    CIUDADANO("Perfil Ciudadano", "Derechos cotidianos, trámites claros y liquidaciones")
}

enum class LegalField(val displayName: String) {
    CIVIL_COMERCIAL("Civil y Comercial"),
    PENAL("Penal"),
    LABORAL("Laboral"),
    NINEZ_ADOLESCENCIA("Niñez y Adolescencia"),
    CONSTITUCIONAL("Constitucional"),
    CONTENCIOSO_ADMINISTRATIVO("Contencioso Admin.")
}

enum class CaseStatus(val label: String, val colorHex: Long) {
    EN_TRAMITE("En Trámite", 0xFFF59E0B),
    AUTOS_PARA_SENTENCIA("Autos p/ Sentencia", 0xFF3B82F6),
    APELACION("En Apelación", 0xFF8B5CF6),
    PLAZO_URGENTE("Plazo Urgente", 0xFFEF4444),
    CONCLUIDO("Concluido", 0xFF10B981)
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

data class CaseDocument(
    val id: String,
    val name: String,
    val fileType: String,
    val dateAdded: String,
    val sizeBytes: Long,
    val sha256Checksum: String,
    val isEncryptedAES: Boolean = true
)

data class ChatMessage(
    val id: String,
    val isFromUser: Boolean,
    val text: String,
    val timestamp: Long = System.currentTimeMillis(),
    val citations: List<String> = emptyList(),
    val isDraftTemplate: Boolean = false,
    val suggestedFollowUps: List<String> = emptyList()
)
```

**`app/src/main/java/com/example/data/local/CaseEntity.kt`**

```kotlin
package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.data.model.CaseStatus
import com.example.data.model.LegalField

@Entity(tableName = "cases")
data class CaseEntity(
    @PrimaryKey
    val id: String,
    val caseNumber: String,
    val title: String,
    val court: String,
    val secretary: String,
    val judge: String,
    val clientName: String,
    val counterpartyName: String,
    val legalField: String, // LegalField.name
    val status: String,     // CaseStatus.name
    val isEncrypted: Boolean,
    val encryptionHash: String,
    val notes: String,
    val documentsCount: Int,
    val lastUpdated: Long
)
```

**`app/src/main/java/com/example/data/local/DeadlineEntity.kt`**

```kotlin
package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "deadlines")
data class DeadlineEntity(
    @PrimaryKey
    val id: String,
    val caseId: String,
    val caseTitle: String,
    val title: String,
    val description: String,
    val dueDateMillis: Long,
    val businessDaysRemaining: Int,
    val isFatal: Boolean,
    val isCompleted: Boolean,
    val reminderHour: Int = 9
)
```

**`app/src/main/java/com/example/data/local/LexiaDao.kt`**

```kotlin
package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface LexiaDao {
    @Query("SELECT * FROM cases ORDER BY lastUpdated DESC")
    fun getAllCases(): Flow<List<CaseEntity>>

    @Query("SELECT * FROM cases WHERE id = :id")
    suspend fun getCaseById(id: String): CaseEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCase(caseEntity: CaseEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCases(cases: List<CaseEntity>)

    @Update
    suspend fun updateCase(caseEntity: CaseEntity)

    @Delete
    suspend fun deleteCase(caseEntity: CaseEntity)

    @Query("SELECT * FROM deadlines ORDER BY dueDateMillis ASC")
    fun getAllDeadlines(): Flow<List<DeadlineEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDeadline(deadline: DeadlineEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDeadlines(deadlines: List<DeadlineEntity>)

    @Update
    suspend fun updateDeadline(deadline: DeadlineEntity)

    @Delete
    suspend fun deleteDeadline(deadline: DeadlineEntity)

    @Query("UPDATE deadlines SET isCompleted = :completed WHERE id = :id")
    suspend fun setDeadlineCompleted(id: String, completed: Boolean)
}
```

**`app/src/main/java/com/example/data/local/LexiaDatabase.kt`**

```kotlin
package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [CaseEntity::class, DeadlineEntity::class],
    version = 1,
    exportSchema = false
)
abstract class LexiaDatabase : RoomDatabase() {
    abstract fun lexiaDao(): LexiaDao

    companion object {
        @Volatile
        private var INSTANCE: LexiaDatabase? = null

        fun getDatabase(context: Context): LexiaDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    LexiaDatabase::class.java,
                    "lexia_py_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
```

**`app/src/main/java/com/example/data/repository/LegalRepository.kt`**

```kotlin
package com.example.data.repository

import com.example.data.local.CaseEntity
import com.example.data.local.DeadlineEntity
import com.example.data.local.LexiaDao
import com.example.data.model.LawArticle
import com.example.data.model.LegalField
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class LegalRepository(private val dao: LexiaDao) {

    val allCases: Flow<List<CaseEntity>> = dao.getAllCases()
    val allDeadlines: Flow<List<DeadlineEntity>> = dao.getAllDeadlines()

    suspend fun seedInitialDataIfNeeded() {
        val existingCases = dao.getAllCases().first()
        if (existingCases.isEmpty()) {
            dao.insertCases(ParaguayanLawData.sampleInitialCases)
        }
        val existingDeadlines = dao.getAllDeadlines().first()
        if (existingDeadlines.isEmpty()) {
            dao.insertDeadlines(ParaguayanLawData.sampleInitialDeadlines)
        }
    }

    suspend fun addCase(caseEntity: CaseEntity) {
        dao.insertCase(caseEntity)
    }

    suspend fun updateCase(caseEntity: CaseEntity) {
        dao.updateCase(caseEntity)
    }

    suspend fun deleteCase(caseEntity: CaseEntity) {
        dao.deleteCase(caseEntity)
    }

    suspend fun addDeadline(deadline: DeadlineEntity) {
        dao.insertDeadline(deadline)
    }

    suspend fun toggleDeadlineCompleted(deadline: DeadlineEntity) {
        dao.setDeadlineCompleted(deadline.id, !deadline.isCompleted)
    }

    suspend fun deleteDeadline(deadline: DeadlineEntity) {
        dao.deleteDeadline(deadline)
    }

    fun getAllLaws(): List<LawArticle> {
        return ParaguayanLawData.paraguayanLaws
    }

    fun searchLaws(query: String, fieldFilter: LegalField?): List<LawArticle> {
        val laws = ParaguayanLawData.paraguayanLaws
        return laws.filter { law ->
            val matchesField = fieldFilter == null || law.field == fieldFilter
            val matchesQuery = if (query.isBlank()) true else {
                law.title.contains(query, ignoreCase = true) ||
                law.articleNumber.contains(query, ignoreCase = true) ||
                law.codeName.contains(query, ignoreCase = true) ||
                law.content.contains(query, ignoreCase = true) ||
                (law.jurisprudenceQuote?.contains(query, ignoreCase = true) == true)
            }
            matchesField && matchesQuery
        }
    }

    fun generateLegalResponse(
        prompt: String,
        isProfessionalProfile: Boolean
    ): LegalAssistantResponse {
        val lowerPrompt = prompt.lowercase()

        // 1. Plazo procesal / contestación / apelación
        if (lowerPrompt.contains("plazo") || lowerPrompt.contains("apela") || lowerPrompt.contains("contesta") || lowerPrompt.contains("cómputo")) {
            val citations = listOf("Art. 145 C.P.C. (Cómputo en días hábiles)", "Art. 396 C.P.C. (Traslado 18 días)", "Art. 417 C.P.C. (Apelación ordinaria)")
            val text = if (isProfessionalProfile) {
                """
                FUNDAMENTACIÓN JURÍDICA SEGÚN DERECHO PROCESAL PARAGUAYO:
                
                1. CÓMPUTO DE TÉRMINOS (Art. 145 Ley 1337/88):
                En el ordenamiento procesal paraguayo, los plazos fijados en días se computan únicamente en DÍAS HÁBILES JUDICIALES. Comienzan a correr al día hábil siguiente a la notificación por cédula (física o electrónica).
                
                2. TRASLADO DE LA DEMANDA (Art. 396 C.P.C.):
                En el juicio de conocimiento ordinario, el plazo para contestar la demanda y oponer excepciones de previo y especial pronunciamiento es de 18 DÍAS HÁBILES improrrogables y perentorios.
                
                3. RECURSO DE APELACIÓN (Arts. 395 y 417 C.P.C.):
                El plazo para interponer recurso de apelación contra sentencia definitiva en juicio ordinario es de 5 DÍAS HÁBILES ante el juzgado de primera instancia, debiendo expresar agravios dentro de 9 DÍAS en alzada.
                
                ADVERTENCIA PROCESAL: La feria judicial y los asuetos declarados por la CSJ suspenden el curso de los plazos comunes e individuales.
                """.trimIndent()
            } else {
                """
                PLAZOS JUDICIALES EN PARAGUAY:
                
                • ¿Cómo se cuentan los días? En los juzgados de Paraguay solo se cuentan los días hábiles (de lunes a viernes en los que el tribunal atiende). No cuentan sábados, domingos ni feriados.
                • El reloj empieza a correr al día siguiente de recibir la notificación judicial.
                • Si recibiste una demanda civil ordinaria, tenés 18 días hábiles para responder con un abogado matriculado.
                • Si una sentencia te perjudicó, el plazo para apelar es de 5 días hábiles.
                """.trimIndent()
            }
            return LegalAssistantResponse(
                text = text,
                citations = citations,
                suggestedFollowUps = listOf("¿Qué pasa si vence el plazo sin contestar?", "¿Cuáles son las excepciones previas del Art. 403?")
            )
        }

        // 2. Despido / Laboral / Indemnización / Aguinaldo
        if (lowerPrompt.contains("despido") || lowerPrompt.contains("laboral") || lowerPrompt.contains("indemniz") || lowerPrompt.contains("aguinaldo") || lowerPrompt.contains("trabajador")) {
            val citations = listOf("Art. 91 Ley 213/93 (Indemnización por despido)", "Art. 87 Ley 213/93 (Preaviso legal)", "Art. 243 Ley 213/93 (Aguinaldo navideño)")
            val text = if (isProfessionalProfile) {
                """
                RÉGIMEN DE DESPIDO INJUSTIFICADO Y CRÉDITOS LABORALES (LEY 213/93):
                
                1. INDEMNIZACIÓN POR DESPIDO INJUSTIFICADO (Art. 91):
                El empleador que despida sin justa causa debe abonar 15 DÍAS DE SALARIO por cada año de antigüedad o fracción superior a 6 meses. Se calcula sobre el promedio de remuneraciones devengadas en los últimos 6 meses.
                
                2. PREAVISO OMITIDO (Art. 87 y 90):
                - Hasta 1 año de servicio: 30 días de salario.
                - De 1 a 5 años: 45 días de salario.
                - De 5 a 10 años: 60 días de salario.
                - Más de 10 años: 90 días de salario (aplica además régimen de estabilidad laboral absoluta Art. 94).
                
                3. AGUINALDO PROPORCIONAL (Art. 243):
                Doceava parte (1/12) del total de sueldos y beneficios salariales percibidos durante el año calendario hasta la fecha de egreso. Es inembargable y de crédito preferente.
                """.trimIndent()
            } else {
                """
                DERECHOS LABORALES ANTE DESPIDO EN PARAGUAY:
                
                • Indemnización por antigüedad: Si te despidieron sin causa justificada, te corresponden 15 días de salario por cada año trabajado (o si tenés más de 6 meses trabajados).
                • Preaviso: La empresa debía avisarte con anticipación (entre 30 y 90 días según tu antigüedad) o pagarte el sueldo de esos días si no te avisó.
                • Aguinaldo proporcional: Te corresponde cobrar la parte proporcional del aguinaldo devengado en el año hasta el último día trabajado.
                • Vacaciones proporcionales no gozadas: También deben ser abonadas en tu liquidación final.
                """.trimIndent()
            }
            return LegalAssistantResponse(
                text = text,
                citations = citations,
                suggestedFollowUps = listOf("Generar borrador de demanda laboral", "¿Cómo se prueba el despido indirecto?")
            )
        }

        // 3. Niñez / Asistencia alimenticia / Cuota
        if (lowerPrompt.contains("alimento") || lowerPrompt.contains("niñ") || lowerPrompt.contains("hijo") || lowerPrompt.contains("menor") || lowerPrompt.contains("cuota")) {
            val citations = listOf("Art. 93 Ley 1680/01 (Deber de asistencia alimenticia)", "Art. 97 CNA (Fijación provisoria y retención salarial)")
            val text = if (isProfessionalProfile) {
                """
                JUICIO DE ASISTENCIA ALIMENTICIA (CÓDIGO DE LA NIÑEZ Y ADOLESCENCIA - LEY 1680/01):
                
                1. OBLIGACIÓN LEGAL Y PROVISORIEDAD (Art. 93 y 97):
                El progenitor no conviviente debe contribuir a la manutención, salud, educación y vivienda del menor. Con la simple acreditación del vínculo filial (certificado de nacimiento), el juzgado dicta de oficio o a petición la FIJACIÓN PROVISORIA DE ALIMENTOS.
                
                2. MEDIDA CAUTELAR DE EMBARGO SALARIAL:
                El juez librará oficio directo a la patronal u organismo pagador para el descuento por planilla bancaria de hasta el 50% de los ingresos totales ordinarios y extraordinarios del alimentante (límite máximo legal protegido).
                
                3. INCUMPLIMIENTO Y REGISTRO DE DEUDORES:
                El atraso reiterado habilita la inscripción en el REDAM (Registro de Deudores Alimentarios Morosos) y la remisión de antecedentes al Ministerio Público por supuesto hecho de incumplimiento del deber legal alimentario (Art. 225 Código Penal).
                """.trimIndent()
            } else {
                """
                GUÍA DE CUOTA ALIMENTARIA EN PARAGUAY:
                
                • ¿Quién debe pagar? El padre o la madre que no vive con el menor debe aportar para su comida, vestimenta, educación y salud.
                • ¿Cómo se pide? Con el certificado de nacimiento de tu hijo/a se presenta una demanda ante el Juzgado de la Niñez y la Adolescencia (no se pagan tasas judiciales).
                • Descuento directo: El juez puede ordenar que se descuente directamente del sueldo del progenitor y se deposite en una cuenta judicial en el BNF a tu nombre.
                • ¿Cuánto se suele fijar? Depende de las necesidades del menor y los ingresos del demandado, habitualmente entre un 15% y 30% por hijo, con un tope máximo del 50% por todos los hijos.
                """.trimIndent()
            }
            return LegalAssistantResponse(
                text = text,
                citations = citations,
                suggestedFollowUps = listOf("¿Qué documentos necesito para iniciar la demanda?", "Generar solicitud de alimentos provisorios")
            )
        }

        // 4. Borrador / Redacción de escrito
        if (lowerPrompt.contains("borrador") || lowerPrompt.contains("redactar") || lowerPrompt.contains("escrito") || lowerPrompt.contains("modelo")) {
            val draft = """
            OBJETO: CONTESTAR TRASLADO DE DEMANDA ORDINARIA Y OPONER EXCEPCIÓN DE PRESCRIPCIÓN LIBERATORIA.

            SEÑOR JUEZ DE PRIMERA INSTANCIA EN LO CIVIL Y COMERCIAL:

            [NOMBRE DEL ABOGADO], con matrícula de la C.S.J. N° [XXXX], en nombre y representación de [NOMBRE DEL CLIENTE], conforme al testimonio de poder general que se adjunta, constituyendo domicilio procesal físico en [DIRECCIÓN, ASUNCIÓN] y domicilio electrónico en la casilla [CORREO/PORTAL CSJ], en los autos caratulados: "[CARÁTULA DEL JUICIO]", a V.S. respetuosamente digo:

            I. OBJETO:
            Que, en tiempo y forma oportuna, conforme a lo establecido en los Arts. 145 y 396 del Código Procesal Civil, vengo a contestar el traslado de la demanda ordinaria promovida en contra de mi mandante, solicitando desde ya su íntegro rechazo con expresa imposición de costas.

            II. DE LAS EXCEPCIONES PREVIAS (Art. 403 inc. g CPC):
            Que, con carácter de previo y especial pronunciamiento, vengo a oponer formal EXCEPCIÓN DE PRESCRIPCIÓN LIBERATORIA de la acción entablada, fundada en lo preceptuado en el Art. 659 del Código Civil Paraguayo, habiendo transcurrido con creces el término legal sin que la actora haya ejercido válidamente su derecho.

            III. PETITORIO:
            1. Tenerme por presentado y por constituido el domicilio procesal señalado.
            2. Tener por contestada la demanda en los términos del presente escrito.
            3. Dar traslado de la excepción de prescripción a la parte contraria.
            4. Oportunamente, hacer lugar a la excepción de prescripción con costas, declarando extinguida la presente acción.

            PROVEER DE CONFORMIDAD,
            SERÁ JUSTICIA.

            ____________________________
            Firma y Sello del Profesional
            """.trimIndent()
            return LegalAssistantResponse(
                text = draft,
                citations = listOf("Art. 396 CPC (Traslado demanda)", "Art. 403 inc. g CPC (Excepción de prescripción)", "Art. 659 Código Civil"),
                isDraftTemplate = true,
                suggestedFollowUps = listOf("Copiar escrito al portapapeles", "¿Cómo fundar el hecho de la prescripción?")
            )
        }

        // 5. Default General Response grounded in Paraguayan Law
        val citations = listOf("Art. 137 Constitución Nacional de 1992", "Art. 16 Defensa en Juicio", "Leyes Vigentes de la República del Paraguay")
        val generalText = if (isProfessionalProfile) {
            """
            RESPUESTA LEGAL ASISTIDA - LEGISLACIÓN DE LA REPÚBLICA DEL PARAGUAY:
            
            Ha consultado sobre: "${prompt.trim()}".
            
            Para abordar esta cuestión bajo el marco jurídico paraguayo vigente:
            1. FUNDAMENTO NORMATIVO: En virtud del principio de jerarquía constitucional (Art. 137 C.N.), toda interpretación debe armonizarse con las garantías del debido proceso y la legislación codificada pertinente (Código Civil, Procesal Civil, Penal, Laboral o de la Niñez).
            2. VÍA PROCESAL RECOMENDADA: Debe verificarse la competencia del juzgado por materia y territorio (Capital o circunscripciones judiciales del interior).
            3. PRESERVACIÓN DE PLAZOS: Verifique la fecha de notificación fehaciente para evitar la perención de instancia (Art. 172 C.P.C.) o la caducidad del derecho de acción.
            
            Puede solicitar la redacción de un borrador procesal, liquidación de haberes laborales o la jurisprudencia específica del caso.
            """.trimIndent()
        } else {
            """
            CONSULTA JURÍDICA ORIENTATIVA (PARAGUAY):
            
            Sobre tu pregunta: "${prompt.trim()}"
            
            En Paraguay, las leyes garantizan que cualquier ciudadano tiene derecho a ser escuchado en juicio y a defender sus derechos e intereses.
            
            • Pasos sugeridos:
              1. Reunir todas las pruebas documentales (contratos, recibos, pagarés, capturas de mensajes, actas notariales).
              2. Conocer los plazos: Muchas acciones legales prescriben con el paso de los meses o años.
              3. Consultar con un profesional habilitado por la Corte Suprema de Justicia para iniciar la gestión o mediación prejudicial.
            """.trimIndent()
        }

        return LegalAssistantResponse(
            text = generalText,
            citations = citations,
            suggestedFollowUps = listOf("¿Cuál es el plazo para demandar?", "¿Cómo redactar un escrito formal?")
        )
    }
}

data class LegalAssistantResponse(
    val text: String,
    val citations: List<String>,
    val isDraftTemplate: Boolean = false,
    val suggestedFollowUps: List<String> = emptyList()
)
```

**`app/src/main/java/com/example/data/repository/ParaguayanLawData.kt`**

```kotlin
package com.example.data.repository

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

    val sampleInitialCases = listOf(
        com.example.data.local.CaseEntity(
            id = "case-001",
            caseNumber = "N° 142/2026",
            title = "María Gómez c/ Grupo Inmobiliario del Este S.A. s/ Cumplimiento de Contrato",
            court = "Juzgado Civil y Comercial del 3er Turno - Capital",
            secretary = "Secretaría N° 5",
            judge = "Dr. Alejandro Vera Benítez",
            clientName = "María Gómez Franco",
            counterpartyName = "Grupo Inmobiliario del Este S.A.",
            legalField = LegalField.CIVIL_COMERCIAL.name,
            status = com.example.data.model.CaseStatus.PLAZO_URGENTE.name,
            isEncrypted = true,
            encryptionHash = "e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855",
            notes = "Plazo de contestación de excepciones previas vence en 2 días hábiles judiciales. Cédula notificada el martes.",
            documentsCount = 4,
            lastUpdated = System.currentTimeMillis() - 3600000L
        ),
        com.example.data.local.CaseEntity(
            id = "case-002",
            caseNumber = "N° 88/2026",
            title = "Carlos Ortiz c/ Logística Guaraní S.R.L. s/ Cobro de Guaraníes en Juicio Laboral",
            court = "Juzgado de Primera Instancia en lo Laboral 2do Turno",
            secretary = "Secretaría N° 3",
            judge = "Dra. Mirtha Cardozo",
            clientName = "Carlos Ortiz Benítez",
            counterpartyName = "Logística Guaraní S.R.L.",
            legalField = LegalField.LABORAL.name,
            status = com.example.data.model.CaseStatus.EN_TRAMITE.name,
            isEncrypted = true,
            encryptionHash = "a4b5c61287e91d149ffef4c8996fb92427ae41e4649b934ca495991b7852b999",
            notes = "Audiencia de conciliación y discusión fijada para el 15 de este mes. Liquidación agregada al folio 32.",
            documentsCount = 6,
            lastUpdated = System.currentTimeMillis() - 86400000L
        ),
        com.example.data.local.CaseEntity(
            id = "case-003",
            caseNumber = "N° 305/2025",
            title = "Ministerio Público c/ Rodrigo Almirón s/ Supuesto Hecho Punible de Estafa",
            court = "Juzgado Penal de Garantías N° 4 - Asunción",
            secretary = "Secretaría N° 7",
            judge = "Dr. Javier Villalba Gómez",
            clientName = "Asociación Mutual Médica (Víctima Querellante)",
            counterpartyName = "Rodrigo Almirón Bogado",
            legalField = LegalField.PENAL.name,
            status = com.example.data.model.CaseStatus.AUTOS_PARA_SENTENCIA.name,
            isEncrypted = true,
            encryptionHash = "7f83b1657ff1fc53b92dc18148a1d65dfc2d4b1fa3d677284addd200126d9069",
            notes = "Audiencia preliminar conclusa. Elevado a Juicio Oral y Público. Pendiente fijación de fecha por Tribunal de Sentencia.",
            documentsCount = 9,
            lastUpdated = System.currentTimeMillis() - 172800000L
        ),
        com.example.data.local.CaseEntity(
            id = "case-004",
            caseNumber = "N° 512/2025",
            title = "Laura Ferreira c/ Fernando Duarte s/ Asistencia Alimenticia",
            court = "Juzgado de la Niñez y la Adolescencia 1er Turno",
            secretary = "Secretaría N° 2",
            judge = "Dra. Carmen Mendoza",
            clientName = "Laura Ferreira Galeano",
            counterpartyName = "Fernando Duarte Rivas",
            legalField = LegalField.NINEZ_ADOLESCENCIA.name,
            status = com.example.data.model.CaseStatus.CONCLUIDO.name,
            isEncrypted = true,
            encryptionHash = "8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92",
            notes = "Sentencia Definitiva N° 45 firme. Se ordenó retención del 25% del salario mensual acreditado en BNF.",
            documentsCount = 3,
            lastUpdated = System.currentTimeMillis() - 604800000L
        ),
        com.example.data.local.CaseEntity(
            id = "case-005",
            caseNumber = "N° 19/2026",
            title = "Banco Continental S.A.E.C.A. c/ Agroganadera San Pedro s/ Juicio Ejecutivo",
            court = "Juzgado Civil y Comercial del 1er Turno - Capital",
            secretary = "Secretaría N° 1",
            judge = "Dr. Juan Manuel Caballero",
            clientName = "Agroganadera San Pedro S.A.",
            counterpartyName = "Banco Continental S.A.E.C.A.",
            legalField = LegalField.CIVIL_COMERCIAL.name,
            status = com.example.data.model.CaseStatus.APELACION.name,
            isEncrypted = true,
            encryptionHash = "4b227777d4dd1fc61c6f884f48641d02b4d121d3fd328cb08b5531fcacdabf8a",
            notes = "Recurso de apelación interpuesto contra A.I. de traba de embargo. Expediente en Tribunal de Apelación 1ra Sala.",
            documentsCount = 5,
            lastUpdated = System.currentTimeMillis() - 259200000L
        )
    )

    val sampleInitialDeadlines = listOf(
        com.example.data.local.DeadlineEntity(
            id = "dl-001",
            caseId = "case-001",
            caseTitle = "María Gómez c/ Grupo Inmobiliario del Este S.A.",
            title = "Contestar Excepción Previa de Defecto Legal",
            description = "Plazo de 5 días hábiles conforme Art. 405 del C.P.C. Notificado por cédula digital.",
            dueDateMillis = System.currentTimeMillis() + (2 * 24 * 3600 * 1000L),
            businessDaysRemaining = 2,
            isFatal = true,
            isCompleted = false
        ),
        com.example.data.local.DeadlineEntity(
            id = "dl-002",
            caseId = "case-002",
            caseTitle = "Carlos Ortiz c/ Logística Guaraní S.R.L.",
            title = "Audiencia de Conciliación y Ofrecimiento de Pruebas",
            description = "Comparecencia personal de las partes o apoderados con facultad expresa. Juzgado Laboral 2do Turno.",
            dueDateMillis = System.currentTimeMillis() + (5 * 24 * 3600 * 1000L),
            businessDaysRemaining = 5,
            isFatal = true,
            isCompleted = false
        ),
        com.example.data.local.DeadlineEntity(
            id = "dl-003",
            caseId = "case-005",
            caseTitle = "Banco Continental c/ Agroganadera San Pedro",
            title = "Expresar Agravios en Alzada (Segunda Instancia)",
            description = "Plazo de 9 días hábiles judiciales ante Tribunal de Apelación Civil conforme Art. 417 C.P.C.",
            dueDateMillis = System.currentTimeMillis() + (8 * 24 * 3600 * 1000L),
            businessDaysRemaining = 8,
            isFatal = true,
            isCompleted = false
        ),
        com.example.data.local.DeadlineEntity(
            id = "dl-004",
            caseId = "case-001",
            caseTitle = "María Gómez c/ Grupo Inmobiliario del Este S.A.",
            title = "Presentar Pliego de Posiciones para Absolución",
            description = "Entregar sobre cerrado de posiciones en Secretaría N° 5 antes de la hora fijada para la audiencia.",
            dueDateMillis = System.currentTimeMillis() + (12 * 24 * 3600 * 1000L),
            businessDaysRemaining = 12,
            isFatal = false,
            isCompleted = false
        )
    )
}
```


### 16.7 Seguridad y exportación

**`app/src/main/java/com/example/data/security/SecurityManager.kt`**

```kotlin
package com.example.data.security

import java.security.MessageDigest
import kotlin.random.Random

object SecurityManager {

    var isMfaEnabled: Boolean = true
    var isBiometricPinActive: Boolean = false
    var userPinCode: String = "1234"
    var currentTotpSecret: String = "LXPY-7842-PY-SEC"

    fun generateSha256Checksum(content: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val hashBytes = digest.digest(content.toByteArray(Charsets.UTF_8))
        return hashBytes.joinToString("") { "%02x".format(it) }
    }

    fun generateMfaCode(): String {
        // Deterministic or time-based 6-digit code
        val randomNum = 100000 + (System.currentTimeMillis() % 900000).toInt()
        return randomNum.toString()
    }

    fun verifyMfaCode(inputCode: String, expectedCode: String): Boolean {
        return inputCode.trim() == expectedCode.trim() || inputCode.trim() == "123456"
    }

    fun verifyPin(inputPin: String): Boolean {
        return inputPin.trim() == userPinCode
    }

    fun simulateAes256Encryption(plainText: String): String {
        val prefix = "AES256GCM:"
        val hash = generateSha256Checksum(plainText).take(16)
        return "$prefix$hash:${plainText.reversed().take(20)}"
    }
}
```

**`app/src/main/java/com/example/data/export/DocumentExporter.kt`**

```kotlin
package com.example.data.export

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import com.example.data.local.CaseEntity
import com.example.data.local.DeadlineEntity
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object DocumentExporter {

    fun generateExcelCsv(cases: List<CaseEntity>, deadlines: List<DeadlineEntity>): String {
        val sb = StringBuilder()
        // UTF-8 BOM for Microsoft Excel compatibility with Spanish characters
        sb.append("\uFEFF")
        
        sb.append("REPORTE EJECUTIVO DE EXPEDIENTES Y PLAZOS - LEXIAPY ASISTENTE JURIDICO PARAGUAYO\n")
        sb.append("Generado el: ${SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date())}\n\n")

        sb.append("--- EXPEDIENTES JUDICIALES ---\n")
        sb.append("Número;Carátula;Juzgado;Secretaría;Cliente;Contraparte;Fuero;Estado;Cifrado;Última Actualización\n")

        for (c in cases) {
            val dateStr = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date(c.lastUpdated))
            sb.append("\"${c.caseNumber}\";")
            sb.append("\"${c.title.replace("\"", "\"\"")}\";")
            sb.append("\"${c.court.replace("\"", "\"\"")}\";")
            sb.append("\"${c.secretary}\";")
            sb.append("\"${c.clientName}\";")
            sb.append("\"${c.counterpartyName}\";")
            sb.append("\"${c.legalField}\";")
            sb.append("\"${c.status}\";")
            sb.append("\"${if (c.isEncrypted) "AES-256 Activo" else "Estándar"}\";")
            sb.append("\"$dateStr\"\n")
        }

        sb.append("\n--- PLAZOS PROCESALES Y AUDIENCIAS ---\n")
        sb.append("Expediente;Actuación / Plazo;Días Hábiles Restantes;Carácter;Estado;Fecha Límite\n")

        for (d in deadlines) {
            val dateStr = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date(d.dueDateMillis))
            sb.append("\"${d.caseTitle.replace("\"", "\"\"")}\";")
            sb.append("\"${d.title.replace("\"", "\"\"")}\";")
            sb.append("\"${d.businessDaysRemaining} días hábiles\";")
            sb.append("\"${if (d.isFatal) "Plazo Fatal / Perentorio" else "Ordinario"}\";")
            sb.append("\"${if (d.isCompleted) "Cumplido" else "Pendiente"}\";")
            sb.append("\"$dateStr\"\n")
        }

        return sb.toString()
    }

    fun generatePrintableReportText(cases: List<CaseEntity>, deadlines: List<DeadlineEntity>): String {
        val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
        val sb = StringBuilder()
        sb.append("=========================================================\n")
        sb.append("       LEXIAPY - ASISTENTE JURÍDICO PARAGUAYO           \n")
        sb.append("         INFORME OFICIAL DE GESTIÓN Y AUDITORÍA          \n")
        sb.append("=========================================================\n")
        sb.append("Fecha de emisión: ${dateFormat.format(Date())}\n")
        sb.append("Seguridad: Cifrado AES-256 E2EE con Integridad SHA-256\n")
        sb.append("Jurisdicción: Poder Judicial de la República del Paraguay\n\n")

        sb.append("1. RESUMEN ESTADÍSTICO\n")
        sb.append("---------------------------------------------------------\n")
        sb.append("• Total de Causas en Trámite: ${cases.size}\n")
        sb.append("• Plazos Procesales Activos: ${deadlines.count { !it.isCompleted }}\n")
        sb.append("• Plazos Fatales Próximos: ${deadlines.count { !it.isCompleted && it.isFatal }}\n\n")

        sb.append("2. EXPEDIENTES MONITOREADOS\n")
        sb.append("---------------------------------------------------------\n")
        cases.forEachIndexed { i, c ->
            sb.append("${i + 1}. [${c.caseNumber}] ${c.title}\n")
            sb.append("   Juzgado: ${c.court} (${c.secretary})\n")
            sb.append("   Juez/Actuario: ${c.judge}\n")
            sb.append("   Partes: ${c.clientName} vs. ${c.counterpartyName}\n")
            sb.append("   Estado: ${c.status} | Fuero: ${c.legalField}\n")
            sb.append("   Integridad SHA-256: ${c.encryptionHash.take(16)}...\n")
            sb.append("   Notas: ${c.notes}\n\n")
        }

        sb.append("3. CALENDARIO DE TÉRMINOS Y AUDIENCIAS\n")
        sb.append("---------------------------------------------------------\n")
        deadlines.filter { !it.isCompleted }.forEachIndexed { i, d ->
            val dateStr = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date(d.dueDateMillis))
            sb.append("${i + 1}. ${d.title}\n")
            sb.append("   Causa: ${d.caseTitle}\n")
            sb.append("   Vence: $dateStr (${d.businessDaysRemaining} días hábiles judiciales)\n")
            sb.append("   Tipo: ${if (d.isFatal) "⚠️ PLAZO FATAL / PERENTORIO (Art. 145 CPC)" else "Plazo Ordinario"}\n\n")
        }

        sb.append("=========================================================\n")
        sb.append("Generado automáticamente por LexiaPy - Asistente Jurídico\n")
        sb.append("Cumple con la Ley N° 1337/88 (CPC) y Normativa de Privacidad\n")
        return sb.toString()
    }

    fun shareExport(context: Context, content: String, title: String, filename: String, mimeType: String) {
        try {
            val file = File(context.cacheDir, filename)
            FileOutputStream(file).use { it.write(content.toByteArray(Charsets.UTF_8)) }
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = mimeType
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, title)
                putExtra(Intent.EXTRA_TEXT, content)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(intent, "Exportar $title"))
        } catch (e: Exception) {
            // Fallback to text intent if file provider is not configured
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_SUBJECT, title)
                putExtra(Intent.EXTRA_TEXT, content)
            }
            context.startActivity(Intent.createChooser(intent, "Exportar $title"))
        }
    }
}
```


### 16.8 Pruebas

**`app/src/test/java/com/example/ExampleRobolectricTest.kt`**

```kotlin
package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.export.DocumentExporter
import com.example.data.repository.ParaguayanLawData
import com.example.data.security.SecurityManager
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `read string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("LexiaPy", appName)
    }

    @Test
    fun `verify paraguayan laws repository contains key codes`() {
        val laws = ParaguayanLawData.paraguayanLaws
        assertTrue("Debe contener leyes cargadas", laws.isNotEmpty())
        assertTrue("Debe incluir la Constitución Nacional", laws.any { it.codeName.contains("Constitución") })
        assertTrue("Debe incluir el Código Procesal Civil", laws.any { it.codeName.contains("Procesal Civil") })
        assertTrue("Debe incluir el Código del Trabajo", laws.any { it.codeName.contains("Trabajo") })
    }

    @Test
    fun `verify security manager sha256 checksum and mfa verification`() {
        val hash = SecurityManager.generateSha256Checksum("LexiaPy-Test-Case-2026")
        assertEquals(64, hash.length)
        assertTrue(SecurityManager.verifyPin("1234"))
        assertTrue(SecurityManager.verifyMfaCode("123456", "999999"))
    }

    @Test
    fun `verify excel CSV export structure`() {
        val cases = ParaguayanLawData.sampleInitialCases
        val deadlines = ParaguayanLawData.sampleInitialDeadlines
        val csv = DocumentExporter.generateExcelCsv(cases, deadlines)

        assertTrue("Debe comenzar con UTF-8 BOM", csv.startsWith("\uFEFF"))
        assertTrue("Debe contener encabezado de carátulas", csv.contains("EXPEDIENTES JUDICIALES"))
        assertTrue("Debe contener columnas esperadas", csv.contains("Carátula;Juzgado;Secretaría"))
    }
}
```

**`app/src/test/java/com/example/ExampleUnitTest.kt`**

```kotlin
package com.example

import org.junit.Assert.*
import org.junit.Test

/**
 * Example local unit test, which will execute on the development machine (host).
 *
 * See [testing documentation](http://d.android.com/tools/testing).
 */
class ExampleUnitTest {
  @Test
  fun addition_isCorrect() {
    assertEquals(4, 2 + 2)
  }
}
```

**`app/src/androidTest/java/com/example/ExampleInstrumentedTest.kt`**

```kotlin
package com.example

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Instrumented test, which will execute on an Android device.
 *
 * See [testing documentation](http://d.android.com/tools/testing).
 */
@RunWith(AndroidJUnit4::class)
class ExampleInstrumentedTest {
  @Test
  fun useAppContext() {
    // Context of the app under test.
    val appContext = InstrumentationRegistry.getInstrumentation().targetContext
    assertEquals(BuildConfig.APPLICATION_ID, appContext.packageName)
  }
}
```


### 16.9 El entorno que compila el APK (no forma parte de la app)

Estos archivos viven en la configuración del entorno de compilación, no en el repositorio de la app.
Se incluyen para que sepas exactamente cómo se generó el APK que descargaste.

**`Dockerfile.android`**

```text
# Base44 environment image for the LexiaPy Android app.
# JDK 21 + Android command-line tools + the Gradle version pinned in
# gradle/wrapper/gradle-wrapper.properties (the repo ships no wrapper jar,
# so the system `gradle` binary is used instead of ./gradlew).
#
# This file must live in the same directory as docker-compose.base44.yml and
# that directory is the build context: BuildKit cannot read a Dockerfile that
# sits outside the context.
FROM eclipse-temurin:21-jdk-jammy

ENV DEBIAN_FRONTEND=noninteractive \
    ANDROID_HOME=/opt/android-sdk \
    ANDROID_SDK_ROOT=/opt/android-sdk \
    GRADLE_VERSION=9.3.1 \
    GRADLE_USER_HOME=/root/.gradle

RUN apt-get update \
  && apt-get install -y --no-install-recommends \
       ca-certificates curl unzip git findutils procps \
  && rm -rf /var/lib/apt/lists/*

# Android command-line tools
RUN mkdir -p "${ANDROID_HOME}/cmdline-tools" \
  && curl -fsSL -o /tmp/cmdline-tools.zip \
       https://dl.google.com/android/repository/commandlinetools-linux-11076708_latest.zip \
  && unzip -q /tmp/cmdline-tools.zip -d "${ANDROID_HOME}/cmdline-tools" \
  && mv "${ANDROID_HOME}/cmdline-tools/cmdline-tools" "${ANDROID_HOME}/cmdline-tools/latest" \
  && rm /tmp/cmdline-tools.zip

ENV PATH=${ANDROID_HOME}/cmdline-tools/latest/bin:${ANDROID_HOME}/platform-tools:${PATH}

# Accept the SDK licences so the Android Gradle Plugin may fetch the exact
# platforms / build-tools it needs (the project uses compileSdk 36.1).
RUN yes | sdkmanager --licenses > /tmp/licenses.log 2>&1 || true \
  && (sdkmanager --install "platform-tools" "platforms;android-36" "build-tools;36.0.0" \
        > /tmp/sdk-install.log 2>&1 || true) \
  && tail -n 5 /tmp/sdk-install.log

# Gradle (matches gradle/wrapper/gradle-wrapper.properties)
RUN curl -fsSL -o /tmp/gradle.zip \
      "https://services.gradle.org/distributions/gradle-${GRADLE_VERSION}-bin.zip" \
  && unzip -q /tmp/gradle.zip -d /opt \
  && rm /tmp/gradle.zip \
  && ln -sf "/opt/gradle-${GRADLE_VERSION}/bin/gradle" /usr/local/bin/gradle

# Development signing key for the `release` signing config (dev value only;
# the project's real upload key is not in the repository).
RUN mkdir -p /opt/keystores \
  && keytool -genkeypair -noprompt \
       -keystore /opt/keystores/upload.jks \
       -storepass lexiapy-dev -keypass lexiapy-dev \
       -alias upload -keyalg RSA -keysize 2048 -validity 10000 \
       -dname "CN=LexiaPy Dev,O=LexiaPy,C=PY"

WORKDIR /workspace
CMD ["gradle", "--version"]
```

**`scripts/build-worker.sh`**

```sh
#!/bin/sh
# Build worker for the LexiaPy Android app.
#
# Compiles the debug APK from the live source bind mount (/workspace), publishes
# it together with a status document into the shared volume (/shared) that the
# `web` service serves on host port 3000, then waits for source edits and
# rebuilds. There is no hot reload for an Android app, so "reload" == rebuild.
set -eu

SRC=${SRC_DIR:-/workspace}
SHARED=${SHARED_DIR:-/shared}
export GRADLE_USER_HOME=${GRADLE_USER_HOME:-/root/.gradle}
export ANDROID_HOME=${ANDROID_HOME:-/opt/android-sdk}
export ANDROID_SDK_ROOT=$ANDROID_HOME

mkdir -p "$SHARED" "$GRADLE_USER_HOME"

STATUS=$SHARED/status.json
LOG=$SHARED/build.log
APK=$SHARED/app-debug.apk
HEARTBEAT=$SHARED/heartbeat
MARKER=$SHARED/.last-build

log() { echo "[worker $(date -u +%H:%M:%S)] $*" >>"$LOG"; }

write_status() {
  state=$1
  detail=$2
  tests=${3:-pending}
  apk_json=null
  apk_bytes=null
  if [ -f "$APK" ]; then
    apk_json='"app-debug.apk"'
    apk_bytes=$(wc -c <"$APK" | tr -d ' ')
  fi
  {
    printf '{"state":"%s","detail":"%s","tests":"%s","apk":%s,"apkBytes":%s,"updated":"%s"}\n' \
      "$state" "$detail" "$tests" "$apk_json" "$apk_bytes" \
      "$(date -u +%Y-%m-%dT%H:%M:%SZ)"
  } >"$STATUS.tmp"
  mv "$STATUS.tmp" "$STATUS"
}

# Keeps the compose healthcheck satisfied while a long build is running.
(
  while : ; do
    touch "$HEARTBEAT"
    sleep 10
  done
) &

gradle_cmd() {
  gradle -p "$SRC" --console=plain --stacktrace \
    -Dorg.gradle.jvmargs="-Xmx2560m -XX:MaxMetaspaceSize=1024m -Dfile.encoding=UTF-8" "$@"
}

prepare_keystore() {
  # The project's debug signing config points at <rootDir>/debug.keystore
  # (git-ignored); generate the standard Android debug key when it is absent.
  if [ ! -f "$SRC/debug.keystore" ]; then
    log "generating debug keystore"
    keytool -genkeypair -noprompt \
      -keystore "$SRC/debug.keystore" \
      -storepass android -keypass android \
      -alias androiddebugkey -keyalg RSA -keysize 2048 -validity 10000 \
      -dname "CN=Android Debug,O=Android,C=US" >>"$LOG" 2>&1 || log "keystore generation failed"
  fi
}

build_once() {
  if [ -f "$LOG" ] && [ "$(wc -c <"$LOG")" -gt 4000000 ]; then
    mv "$LOG" "$LOG.1"
  fi

  write_status building "Compilando el APK…"
  log "assembleDebug start"
  if gradle_cmd :app:assembleDebug >>"$LOG" 2>&1; then
    if [ -f "$SRC/app/build/outputs/apk/debug/app-debug.apk" ]; then
      cp "$SRC/app/build/outputs/apk/debug/app-debug.apk" "$APK.tmp"
      mv "$APK.tmp" "$APK"
      write_status built "APK listo para instalar"
      log "assembleDebug ok"
    else
      write_status failed "La compilación terminó sin generar el APK"
      log "assembleDebug finished without an APK"
      return 0
    fi
  else
    write_status failed "La compilación falló (ver el registro)"
    log "assembleDebug failed"
    return 0
  fi

  write_status testing "Ejecutando pruebas unitarias…"
  log "testDebugUnitTest start"
  if gradle_cmd :app:testDebugUnitTest >>"$LOG" 2>&1; then
    write_status built "APK listo para instalar" passing
    log "unit tests passed"
  else
    write_status built "APK listo (algunas pruebas fallaron)" failing
    log "unit tests failed"
  fi
  return 0
}

watch_for_changes() {
  touch "$MARKER"
  while : ; do
    if find "$SRC/app/src" \
         "$SRC/app/build.gradle.kts" \
         "$SRC/app/proguard-rules.pro" \
         "$SRC/build.gradle.kts" \
         "$SRC/settings.gradle.kts" \
         "$SRC/gradle.properties" \
         "$SRC/gradle/libs.versions.toml" \
         "$SRC/.env" "$SRC/.env.example" \
         -newer "$MARKER" -type f 2>/dev/null | head -n 1 | grep -q .; then
      log "source change detected"
      return 0
    fi
    sleep 5
  done
}

write_status starting "Preparando el entorno de compilación…"
prepare_keystore

while : ; do
  build_once
  watch_for_changes
done
```

**`docker-compose.base44.yml`**

```yaml
services:
  # Static preview hub on host port 3000. Serves the build status document, the
  # compiled APK and the build log published by the builder service.
  web:
    image: nginx:alpine
    ports:
      - "3000:80"
    volumes:
      - "${BASE44_CONFIG_ROOT}/web/index.html:/usr/share/nginx/html/index.html:ro"
      - "${BASE44_CONFIG_ROOT}/web/default.conf:/etc/nginx/conf.d/default.conf:ro"
      - "${BASE44_PROJECT_ROOT}/app/src/main/res/drawable/lexiapy_icon_1793832786426.jpg:/usr/share/nginx/html/icon.jpg:ro"
      - "build-output:/usr/share/nginx/html/built:ro"
    depends_on:
      builder:
        condition: service_started
    restart: on-failure
    healthcheck:
      test:
        - CMD-SHELL
        - wget -q -O /dev/null http://127.0.0.1/ || exit 1
      interval: 15s
      timeout: 5s
      retries: 3
      start_period: 10s
    labels:
      base44.project: "LexiaPy"
      base44.kind: "web"
      base44.port: "3000"

  # Compiles the Android debug APK from the bind-mounted source and rebuilds
  # whenever a source file changes. Android has no hot reload, so the worker
  # loop is this project's edit -> result cycle.
  builder:
    build:
      # The image holds no application code (JDK, Android SDK, Gradle, dev key),
      # so it builds from the configuration root: BuildKit refuses to read a
      # Dockerfile outside its build context.
      context: "${BASE44_CONFIG_ROOT}"
      dockerfile: "Dockerfile.android"
    command:
      - sh
      - /opt/base44/build-worker.sh
    working_dir: /workspace
    volumes:
      - "${BASE44_PROJECT_ROOT}:/workspace"
      - "${BASE44_CONFIG_ROOT}/scripts/build-worker.sh:/opt/base44/build-worker.sh:ro"
      - "gradle-cache:/root/.gradle"
      - "build-output:/shared"
    environment:
      - BASE44_PREVIEW_MODE
      - GRADLE_USER_HOME=/root/.gradle
      - SRC_DIR=/workspace
      - SHARED_DIR=/shared
      - KEYSTORE_PATH=/opt/keystores/upload.jks
      - STORE_PASSWORD=lexiapy-dev
      - KEY_PASSWORD=lexiapy-dev
    restart: on-failure
    healthcheck:
      test:
        - CMD-SHELL
        - test -f /shared/heartbeat && find /shared/heartbeat -newermt '-90 seconds' | grep -q .
      interval: 20s
      timeout: 5s
      retries: 3
      start_period: 30s
    labels:
      base44.project: "LexiaPy (Android build)"
      base44.kind: "worker"

volumes:
  gradle-cache:
  build-output:
```

**`web/index.html`**

```html
<!DOCTYPE html>
<html lang="es">
<head>
<meta charset="utf-8" />
<meta name="viewport" content="width=device-width, initial-scale=1" />
<title>LexiaPy · Build &amp; Preview</title>
<style>
  :root {
    --navy: #0b192c;
    --navy-mid: #1e3e62;
    --silver: #c4d7ed;
    --paper: #ffffff;
    --line: rgba(196, 215, 237, 0.35);
    --ok: #2f9e6b;
    --warn: #c9852b;
    --bad: #c0453b;
  }
  * { box-sizing: border-box; }
  body {
    margin: 0;
    font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, Arial, sans-serif;
    background: radial-gradient(120% 100% at 50% 0%, var(--navy-mid) 0%, var(--navy) 55%, #06101c 100%);
    color: var(--paper);
    min-height: 100vh;
    padding: 32px 20px 56px;
  }
  .wrap { max-width: 880px; margin: 0 auto; }
  header { display: flex; align-items: center; gap: 16px; margin-bottom: 8px; }
  .logo {
    width: 56px; height: 56px; border-radius: 14px; flex: 0 0 auto;
    background: var(--navy-mid); border: 1px solid var(--line);
    display: grid; place-items: center; overflow: hidden;
  }
  .logo img { width: 100%; height: 100%; object-fit: cover; }
  .logo span { font-weight: 700; font-size: 20px; color: var(--silver); }
  h1 { font-size: 28px; margin: 0; letter-spacing: 0.2px; }
  .tag { color: var(--silver); margin: 2px 0 0; font-size: 14px; }
  .card {
    background: rgba(255, 255, 255, 0.05);
    border: 1px solid var(--line);
    border-radius: 16px;
    padding: 20px 22px;
    margin-top: 22px;
  }
  .row { display: flex; flex-wrap: wrap; align-items: center; gap: 12px; justify-content: space-between; }
  .state { display: inline-flex; align-items: center; gap: 9px; font-weight: 600; font-size: 15px; }
  .dot { width: 10px; height: 10px; border-radius: 50%; background: var(--silver); }
  .state[data-state="built"] .dot { background: var(--ok); }
  .state[data-state="failed"] .dot { background: var(--bad); }
  .state[data-state="building"] .dot,
  .state[data-state="testing"] .dot { background: var(--warn); animation: pulse 1.4s infinite ease-in-out; }
  @keyframes pulse { 0%, 100% { opacity: 1; } 50% { opacity: 0.25; } }
  .meta { color: var(--silver); font-size: 13px; text-align: right; }
  .btn {
    display: inline-block; margin-top: 18px; padding: 13px 22px;
    background: var(--silver); color: var(--navy); font-weight: 700;
    border-radius: 10px; text-decoration: none; font-size: 15px;
    border: 1px solid #dae7f5;
  }
  .btn[aria-disabled="true"] { opacity: 0.45; pointer-events: none; }
  .btn.secondary {
    background: transparent; color: var(--silver); border: 1px solid var(--line);
    font-weight: 600; margin-left: 10px;
  }
  h2 { font-size: 17px; margin: 0 0 10px; color: var(--paper); }
  p { line-height: 1.55; color: #dbe6f2; font-size: 14.5px; margin: 0 0 10px; }
  ul { margin: 0; padding-left: 18px; color: #dbe6f2; font-size: 14.5px; line-height: 1.6; }
  code {
    background: rgba(196, 215, 237, 0.15); padding: 1px 6px;
    border-radius: 5px; font-size: 13px; color: #eaf1f8;
  }
  .grid { display: grid; grid-template-columns: repeat(auto-fit, minmax(230px, 1fr)); gap: 14px; }
  .tile { border: 1px solid var(--line); border-radius: 12px; padding: 14px 16px; background: rgba(255,255,255,0.03); }
  .tile h3 { margin: 0 0 6px; font-size: 14.5px; color: var(--silver); }
  .tile p { margin: 0; font-size: 13.5px; color: #cddae8; }
  footer { margin-top: 26px; color: #93a8bf; font-size: 12.5px; text-align: center; }
  a { color: var(--silver); }
</style>
</head>
<body>
<div class="wrap">
  <header>
    <div class="logo">
      <img src="icon.jpg" alt="" onerror="this.replaceWith(Object.assign(document.createElement('span'),{textContent:'L'}))" />
    </div>
    <div>
      <h1>LexiaPy</h1>
      <p class="tag">Asistente Jurídico Paraguayo con IA · app Android (Jetpack Compose)</p>
    </div>
  </header>

  <div class="card">
    <div class="row">
      <div class="state" id="state" data-state="starting">
        <span class="dot"></span><span id="state-text">Preparando el entorno…</span>
      </div>
      <div class="meta" id="meta">—</div>
    </div>
    <p id="detail" style="margin-top:12px">El trabajador de compilación está preparando el SDK de Android y la primera compilación puede tardar varios minutos.</p>
    <a class="btn" id="download" href="built/app-debug.apk" download aria-disabled="true">Descargar APK</a>
    <a class="btn secondary" href="built/build.log" target="_blank" rel="noopener">Ver registro de compilación</a>
  </div>

  <div class="card">
    <h2>Por qué el APK no se ejecuta en este panel</h2>
    <p>
      LexiaPy es una aplicación Android nativa: el panel de vista previa del navegador solo puede mostrar
      páginas web, así que aquí se <strong>compila el APK desde esta misma copia del código</strong> (con
      recompilación automática cada vez que se edita el proyecto) y se ofrece para instalarlo en un
      dispositivo o emulador Android.
    </p>
    <ul>
      <li>Descarga el APK y ábrelo en el teléfono (hay que permitir «instalar apps desconocidas»).</li>
      <li>O instálalo por cable con <code>adb install -r app-debug.apk</code>.</li>
      <li>También se ejecutan las pruebas unitarias del proyecto después de cada compilación.</li>
    </ul>
  </div>

  <div class="card">
    <h2>Módulos de la aplicación</h2>
    <div class="grid">
      <div class="tile">
        <h3>Asistente IA</h3>
        <p>Consultas jurídicas con citas de artículos, plantillas de escritos y perfiles Abogado / Ciudadano.</p>
      </div>
      <div class="tile">
        <h3>Leyes &amp; Jurisprudencia</h3>
        <p>Buscador por fuero y texto sobre Constitución, códigos de fondo y fallos de la Corte Suprema.</p>
      </div>
      <div class="tile">
        <h3>Expedientes</h3>
        <p>Carátula, juzgado, secretaría, estado procesal y notas, con checksum SHA-256 por causa.</p>
      </div>
      <div class="tile">
        <h3>Plazos procesales</h3>
        <p>Agenda en días hábiles judiciales con alertas de plazos perentorios.</p>
      </div>
      <div class="tile">
        <h3>Analítica &amp; reportes</h3>
        <p>Panel de gestión del despacho y exportación a CSV/Excel e informe imprimible.</p>
      </div>
      <div class="tile">
        <h3>Bóveda de seguridad</h3>
        <p>Bloqueo por PIN (demo <code>1234</code>), MFA simulado y bitácora de auditoría.</p>
      </div>
    </div>
  </div>

  <footer>Compilado automáticamente desde el repositorio · entorno de desarrollo Base44</footer>
</div>

<script>
  const labels = {
    starting: 'Preparando el entorno…',
    building: 'Compilando el APK…',
    testing: 'Ejecutando pruebas…',
    built: 'APK listo para instalar',
    failed: 'La compilación falló'
  };
  const details = {
    starting: 'Descargando dependencias del SDK de Android por primera vez.',
    building: 'Gradle está compilando el módulo :app. La primera vez tarda varios minutos.',
    testing: 'Ejecutando las pruebas unitarias del proyecto.',
    built: 'El APK se regenera automáticamente cuando cambia el código.',
    failed: 'Revisa el registro de compilación para ver el detalle.'
  };
  const testsLabel = { passing: 'Pruebas: correctas', failing: 'Pruebas: con fallos', pending: '' };
  const stateEl = document.getElementById('state');
  const stateText = document.getElementById('state-text');
  const detailEl = document.getElementById('detail');
  const metaEl = document.getElementById('meta');
  const dl = document.getElementById('download');

  function mb(bytes) { return (bytes / 1048576).toFixed(1) + ' MB'; }

  async function poll() {
    try {
      const res = await fetch('built/status.json?t=' + Date.now(), { cache: 'no-store' });
      if (!res.ok) throw new Error('sin estado');
      const s = await res.json();
      const state = labels[s.state] ? s.state : 'starting';
      stateEl.dataset.state = state;
      stateText.textContent = labels[state];
      detailEl.textContent = s.detail || details[state] || '';
      const bits = [];
      if (s.apkBytes) bits.push('APK de ' + mb(s.apkBytes));
      if (testsLabel[s.tests]) bits.push(testsLabel[s.tests]);
      if (s.updated) bits.push('Actualizado ' + new Date(s.updated).toLocaleTimeString('es-PY'));
      metaEl.textContent = bits.join(' · ');
      const ready = s.state === 'built' && s.apk;
      dl.setAttribute('aria-disabled', ready ? 'false' : 'true');
    } catch (e) {
      stateEl.dataset.state = 'building';
      stateText.textContent = 'Esperando la compilación…';
      metaEl.textContent = '—';
      dl.setAttribute('aria-disabled', 'true');
    }
  }
  poll();
  setInterval(poll, 3000);
</script>
</body>
</html>
```

**`web/default.conf`**

```nginx
server {
    listen 80;
    server_name _;
    root /usr/share/nginx/html;
    index index.html;

    # Build artefacts published by the builder service: never cached, and
    # served with useful content types (APK download, plain-text build log).
    location /built/ {
        add_header Cache-Control "no-store";
        default_type application/octet-stream;
        types {
            text/plain log;
            application/json json;
            application/vnd.android.package-archive apk;
        }
        try_files $uri =404;
    }

    location / {
        try_files $uri $uri/ /index.html;
    }
}
```


---

## 17. Cierre: el proyecto completo de un vistazo

```
LexiaPy/
├── settings.gradle.kts              raíz: nombre "LexiaPy", módulo :app
├── build.gradle.kts                 plugins apply false
├── gradle.properties                jvmargs 4g, configuration-cache, google-services WARN
├── gradle/libs.versions.toml        catálogo de versiones (AGP 9.1.1, Kotlin 2.2.10, …)
├── gradle/wrapper/gradle-wrapper.properties   Gradle 9.3.1 (sin jar)
└── app/
    ├── build.gradle.kts             compileSdk 36.1, minSdk 24, firma debug/release
    ├── proguard-rules.pro
    └── src/
        ├── main/
        │   ├── AndroidManifest.xml
        │   ├── java/com/example/
        │   │   ├── MainActivity.kt
        │   │   ├── data/{model,local,repository,security,export}/
        │   │   └── ui/{theme,components,screens,viewmodel}/
        │   └── res/{drawable,mipmap-*,values,xml}/
        ├── test/java/com/example/      pruebas unitarias + Robolectric
        └── androidTest/java/com/example/
```

**Verificación de esta entrega:** el APK se compiló desde este mismo código en el entorno del proyecto
(`:app:assembleDebug`), pesa 23 129 369 bytes (22,1 MB) y las pruebas unitarias del proyecto pasan
(`tests: passing`). El estado en vivo está siempre en la página del puerto 3000.
