# Tempra: convenciones para Claude

App para registrar la práctica de cualquier instrumento (hoy piano). Kotlin Multiplatform + Compose Multiplatform. Android primero; iOS no ahora.

## Idioma y tono
- Con Sebastián: español rioplatense (voseo), corto, fácil de leer en el celular.
- Código, nombres y commits en inglés. Documentos en español.
- Textos de la app solo en recursos (`es` y `en`).

## Leer antes de trabajar
- `PLAN.md`: alcance y etapas. **No construir cosas de etapas futuras** (Play, Premium, servidor, iOS).
- `DESIGN.md` y `SECURITY.md`: obligatorios antes de tocar UI (ver la skill `tempra-ui`).

## Stack
- Kotlin, Compose Multiplatform, Koin, SQLDelight (+SQLCipher en Android), Ktor client.
- minSdk 29. Probar en Pixel 3 (Android 12) y tablet Samsung A9.
- IA: `claude-haiku-5-5`, siempre detrás de `AiClient`.

## Arquitectura
- Módulos: `core/*`, `feature/*`, `data/*`, `composeApp` (ver `PLAN.md`).
- MVI/MVVM por feature. Una feature no depende de otra.
- `core/model` es Kotlin puro. Evitar APIs solo-Android fuera de `androidMain`.
- Offline-first.

## Reglas de código
- Estados de práctica: `full` (algo nuevo), `bien` (repaso de lo sabido), `nada`, más `no tenía`, `no hago más` y vacío (sin dato). Ver `PLAN.md` sección 5. No inventar otros.
- CSV: `fecha,actividad,estado,detalle`, UTF-8, fecha `YYYY-MM-DD`.
- UI solo con tokens y componentes de `core/designsystem`. Nada de hex ni textos sueltos.
- Corrutinas estructuradas; sin `GlobalScope`.
- Sin `!!`. Errores como `Result`/sealed types.
- Tests para repositorios, parsing de CSV, validación de salida de IA y reglas de estado.
- detekt y lint deben pasar.

## Seguridad (resumen; detalle en `SECURITY.md`)
- **Nunca** poner claves en el repo, `BuildConfig`, logs o ejemplos.
- La clave de IA va cifrada con Keystore, se enmascara en la UI.
- Solo se envía texto a la IA. La salida de la IA se valida y siempre se revisa antes de guardar.
- No desactivar verificación TLS. No agregar permisos sin necesidad.

## Git
- Ramas `claude/<tema>`. Commits chicos, en inglés, imperativos.
- Antes de cualquier push o merge a `main`, **preguntar a Sebastián**.
- PR con descripción clara. No se mergea sin su OK.

## Cuando dudés
- Si algo musical no es seguro, decirlo en vez de afirmar.
- Si un requisito es ambiguo, preguntar en una línea.
