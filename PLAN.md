# Tempra: plan

App para registrar la práctica de cualquier instrumento (hoy piano). Android primero. iOS a futuro, no ahora.

## 1. Alcance y etapas

| Etapa | Qué es | Estado |
|---|---|---|
| **0. Docs** | PLAN, DESIGN, SECURITY, CLAUDE, skill | hecho |
| **1. MVP personal** | Solo para el celu (Pixel 3) y la tablet (Samsung A9) de Sebastián. Sin Google Play, sin cuenta, sin servidor. La IA se llama directo desde la app con la clave del usuario | casi hecho: falta probar en dispositivos y el micrófono dentro de la app |
| **2. Pulido personal** | Resúmenes, importar/exportar CSV, modo oscuro, tablet afinada | después |
| **3. Publicación** | Google Play (prueba interna, cerrada, producción), cuentas con Google | mucho después |
| **4. Premium** | Servidor propio con la IA, pagos, tope de uso | mucho después |
| **5. iOS** | Reusar el código compartido | a futuro, no ahora |

Principio: cada etapa deja una app que funciona. No se construye nada de la 3 en adelante hasta que la 1 y la 2 anden.

## 2. Decisiones tomadas

- Kotlin Multiplatform + Compose Multiplatform. Se escribe como multiplataforma, pero solo se compila Android.
- Todo local. Offline-first: lo local manda, la nube (si llega) sincroniza después.
- Base de datos: SQLDelight. En Android cifrada con SQLCipher y la clave guardada con Android Keystore.
- Arquitectura: Clean ligera + MVI/MVVM por feature. Inyección con Koin.
- IA: modelo `claude-haiku-5-5`, siempre detrás de la interfaz `AiClient` (ver 4).
- Voz: transcripción en el celular (`SpeechRecognizer` de Android). Nunca se envía audio. Solo texto.
- Idiomas: español e inglés desde el día uno. Textos en recursos, nunca en el código.
- Target: minSdk 29, probado en Pixel 3 (Android 12) y Samsung A9 (tablet).
- Estilo: cuaderno cálido, paleta A (papel y tinta azul). Ver `DESIGN.md`.
- Gamificación: ninguna artificial. Nada de puntos, rachas con castigo, ni FOMO. Lo que da satisfacción es tachar/marcar el día, como en un papel.
- Analítica: solo reportes de fallos, sin rastreo de usuario (y recién en etapa 3).

## 3. Módulos

```
tempra/
  composeApp/           app Android (y futuro iOS): navegación, DI, tema
  core/
    model/              Activity, Entry, Status, Instrument (Kotlin puro)
    designsystem/       tema, tokens, componentes (según DESIGN.md)
    database/           SQLDelight, repositorios
    common/             utilidades, fechas, resultados
  feature/
    today/              pantalla Hoy y alta de práctica
    calendar/           calendario con estados tachados/coloreados
    summary/            resúmenes
    voice/              dictado + pantalla de revisión de la IA
    settings/           instrumento, actividades, idioma, clave de IA, export/import
  data/
    csv/                import/export CSV
    ai/                 AiClient (interfaz) + implementaciones
```

Reglas: `feature/*` depende de `core/*` y de interfaces, nunca de otra feature. `core/model` no depende de nada.

## 4. Capa de IA (preparada para cambiar)

```kotlin
interface AiClient {
    suspend fun structure(transcript: String, context: AiContext): Result<List<DraftEntry>>
    suspend fun summarize(entries: List<Entry>, period: Period): Result<String>
}
```

- **MVP:** `DirectAnthropicClient`. Llama a la API de Anthropic con la clave que el usuario carga en Ajustes. La clave se guarda cifrada con Keystore. **Nunca** en el repo, ni en `BuildConfig`, ni en `local.properties` empaquetado, ni en logs.
- **Futuro (Premium):** `ServerAiClient`, que habla con un servidor propio. El servidor valida usuario y plan, guarda la clave y limita el uso. La app no cambia, solo la implementación inyectada.
- Si la IA falla o no hay clave, la app sigue funcionando con carga manual.
- Qué hace: convierte lo que dijiste en entradas `fecha, actividad, estado, detalle`; aplica la regla de estados; anota lo pendiente a futuro; arma resúmenes.
- Regla de estados (la usa la IA y la carga manual): **full** = aprendí o avancé algo nuevo; **bien** = practiqué lo que ya sabía; **nada** = no practiqué. La IA decide el estado y se puede corregir en la revisión.
- Siempre hay una pantalla de revisión: se ve lo estructurado, se edita campo por campo y recién ahí se guarda. La IA nunca guarda sola.
- Se envía solo texto. Nada de audio ni datos personales fuera de lo que dijiste.

## 5. Datos

Entrada: `fecha, actividad, estado, detalle`.

Estados (los mismos de la planilla en papel):

| Símbolo | Estado | Valor en CSV | Cuándo |
|---|---|---|---|
| ● | full | `full` | aprendí o avancé algo nuevo |
| ▲ | bien | `bien` | practiqué lo que ya sabía, sin aprender nada nuevo |
| X | nada | `nada` | no practiqué |
| — | no tenía | `no_tenia` (a confirmar) | esa actividad no tocaba ese día |
| | "no hago más" | `no_hago_mas` (a confirmar) | dejé esa actividad |
| | sin dato | vacío | no hay información (hoy pasa en algunos registros del 1 al 5 de dic) |

Los dos valores marcados "a confirmar" todavía no aparecen en el CSV de diciembre; hay que decidirlos con Sebastián antes de implementarlos. Un estado vacío es válido y se muestra como "sin dato".

CSV con encabezado `fecha,actividad,estado,detalle`, UTF-8, fecha `YYYY-MM-DD`. Campos con comas van entre comillas. Cuando no se practicó nada, el registro es `Todo` + `nada`. El importador valida cada fila y avisa de las inválidas sin romper el resto. Al exportar, escapar campos que empiecen con `= + - @` (inyección de fórmulas). El CSV de diciembre (`practica_diciembre_2026.csv`, 54 registros) es el caso de prueba del importador.

## 5.1 Criterio de la IA (ejemplos reales)

Todo el CSV actual lo generó una IA a partir de lo que Sebastián contó. La IA de la app debe reproducir ese criterio:

- **Fiel, sin inventar.** El detalle resume lo que dijo, con sus números de compás, tempos y dudas.
- **Estado razonado, sin preguntar.** Si aprendió algo nuevo, `full`. Si repasó lo sabido, `bien` (aunque se diga "toqué todo"). Si no practicó, `nada`.
- **Lo pendiente a futuro va en el detalle** ("Próximo paso…", "Objetivo para el viernes…", "Plan: repasar de atrás para adelante").
- **Si algo es ambiguo en lo musical, lo marca en la revisión en vez de suponer**, y no enseña ni afirma teoría en la que no está segura.
- **Una entrada por actividad** del día.

Ejemplos del CSV (se usan como ejemplos de pocos disparos en el prompt y como tests):

```
2026-12-01,Sonatina Clementi Op.36 Nº6,full,"Repasé una vez del compás 0 al 17. Aprendí el 21 y 22 y la primera nota del 23."
2026-12-16,Escalas,bien,"La menor melódica y mi menor melódica. No aprendí ninguna nueva, estoy muy cansado."
2026-12-16,Bach Invención 1,bien,"Toqué todo, con foco en el 18 al 22. El 21 me cuesta puntualmente. Plan: repasar de atrás para adelante (22→21, 22→20, 22→19, 22→18)."
2026-12-15,Todo,nada,"No practiqué."
```

Nota: una entrada del 1/12 del CSV tiene estado vacío aunque el detalle dice que aprendió compases (Bach). Ese tipo de caso la app debe mostrarlo en la revisión para que lo confirmes, no resolverlo en silencio.

## 6. Etapas del MVP (etapa 1)

Estado: los pasos 1 a 7 están implementados en PRs apilados (compilan y tienen tests en JVM). Todavía no se corrió la app en un dispositivo. Un solo módulo `shared` con paquetes por área; se parte en los módulos de la sección 3 más adelante.

1. Proyecto KMP + tema con tokens de `DESIGN.md` + CI con seguridad (`SECURITY.md`).
2. Base de datos, modelos y pantalla Hoy (alta manual de práctica con un toque).
3. Calendario.
4. Ajustes: instrumento, actividades, idioma, clave de IA cifrada.
5. Voz + `DirectAnthropicClient` + pantalla de revisión.
6. CSV import/export (compatible con `practica_diciembre_2026.csv`).
7. Tablet: riel lateral y dos paneles.

## 7. Riesgos

| Riesgo | Mitigación |
|---|---|
| Clave de IA en el celu es extraíble | Solo uso personal. Keystore, nunca en el repo, tope de gasto en la consola de Anthropic. En Premium pasa al servidor |
| Dictado de `SpeechRecognizer` varía por dispositivo | Probar en Pixel 3 y A9; siempre hay entrada manual y revisión |
| La IA se equivoca en el estado o en términos musicales | Pantalla de revisión obligatoria; si no está seguro de algo musical, lo marca en vez de inventar |
| Compose Multiplatform en iOS aún en evolución | iOS queda fuera hasta etapa 5; el código común evita APIs solo-Android en `core` |
| Diseño no se ve bien en la tablet | Layouts adaptables desde el inicio (ver `DESIGN.md`), probar en A9 |
| Dependencias vulnerables | Dependabot, CodeQL, gitleaks desde la etapa 1 |
| Pérdida de datos | Export CSV fácil; backup en etapa 2 |
| Alcance que crece | Etapas arriba; nada de 3+ antes de que el MVP ande |
| Play exige pruebas cerradas con 12+ testers para cuentas nuevas | Se aborda en etapa 3 |

## 8. Fuera de alcance por ahora

Google Play, cuentas y login con Google, servidor, pagos, Premium, iOS, sincronización en la nube, analítica.
