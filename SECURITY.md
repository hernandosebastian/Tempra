# Tempra: seguridad

Marcos: **OWASP MASVS** (app móvil) y **OWASP Top 10** (aplica sobre todo al servidor futuro). Para la API de IA, tener presente también OWASP Top 10 for LLM Applications.

Estado actual: MVP personal, sin cuenta ni servidor. Los puntos del servidor son para la etapa 4.

## Reglas de oro

1. **Ninguna clave ni secreto en el repo.** Ni en código, ni `BuildConfig`, ni recursos, ni logs, ni capturas.
2. La clave de IA del usuario se carga en Ajustes y se guarda **cifrada con Android Keystore**. Se muestra enmascarada.
3. Solo se envía **texto** a la IA. Nada de audio.
4. Nada de datos de práctica en logs.
5. Todo lo que viene de afuera (CSV, respuesta de la IA) se trata como **entrada no confiable**.

## Checklist MASVS

Marcar al terminar cada etapa.

### STORAGE
- [ ] Base de datos cifrada (SQLCipher), clave en Keystore.
- [ ] Clave de IA cifrada con Keystore (no SharedPreferences en texto plano).
- [ ] `android:allowBackup="false"` o reglas de backup que excluyan clave y base.
- [ ] Sin datos sensibles en logs, capturas del selector de apps (`FLAG_SECURE` en Ajustes de clave) ni portapapeles.

### CRYPTO
- [ ] Solo APIs estándar (Keystore, AES-GCM). Nada de cripto casera.
- [ ] Sin claves ni IV fijos en el código.

### AUTH
- [ ] MVP sin cuentas. Si se agrega Google (etapa 3): flujo estándar de Credential Manager, sin guardar contraseñas.
- [ ] Opcional: biometría para abrir Ajustes de clave.

### NETWORK
- [ ] Solo HTTPS. `cleartextTrafficPermitted="false"` en la configuración de red.
- [ ] Verificación de certificados por defecto. Prohibido desactivarla.
- [ ] Solo se habla con el endpoint de IA configurado. Timeouts y reintentos acotados.
- [ ] Futuro: pinning solo si se justifica (cuesta mantener).

### PLATFORM
- [ ] Mínimos permisos: solo `RECORD_AUDIO` (voz) e `INTERNET`. Pedir el micrófono en contexto.
- [ ] Componentes `exported="false"` salvo el launcher.
- [ ] Sin WebViews con JavaScript. Si hubiera, sin `addJavascriptInterface`.
- [ ] Intents y deep links validados.
- [ ] Importar CSV con el selector de archivos del sistema (SAF), sin permiso de almacenamiento amplio.
- [ ] Exportar CSV neutralizando celdas que empiecen con `= + - @`.

### CODE
- [ ] Dependencias actualizadas y escaneadas (CI).
- [ ] R8/ProGuard activado en release.
- [ ] `debuggable=false` en release.
- [ ] Validar y limitar tamaño del CSV importado y de la respuesta de la IA.
- [ ] Manejo de errores sin filtrar detalles internos.

### RESILIENCE (opcional, nivel reforzado)
- [ ] Play Integrity al llegar a Premium (etapa 4).
- [ ] Sin detección de root al inicio (no aporta en uso personal).

### PRIVACY
- [ ] Declarar qué se envía a la IA (solo texto dictado/escrito).
- [ ] Política de privacidad antes de publicar (etapa 3).
- [ ] Reportes de fallos sin datos personales (etapa 3).

## Checklist OWASP Top 10 (para el servidor futuro)

- [ ] A01 Control de acceso: cada llamada valida usuario y plan.
- [ ] A02 Fallos criptográficos: TLS, secretos en gestor de secretos.
- [ ] A03 Inyección: parámetros validados, consultas parametrizadas.
- [ ] A04 Diseño inseguro: límites de uso y tope de gasto por usuario.
- [ ] A05 Configuración: sin defaults, cabeceras de seguridad, logs sin datos.
- [ ] A06 Componentes vulnerables: Dependabot y escaneo.
- [ ] A07 Autenticación: tokens cortos, revocables.
- [ ] A08 Integridad: CI firmado, dependencias fijadas.
- [ ] A09 Registro y monitoreo: alertas de uso anómalo y de gasto.
- [ ] A10 SSRF: el servidor solo llama a hosts permitidos.

## Seguridad específica de la IA

- Prompt injection: lo dictado y el CSV pueden traer instrucciones. La salida de la IA es **datos**, nunca se ejecuta ni cambia ajustes.
- Se valida la salida con esquema (fecha, actividad, estado ∈ los estados válidos (ver PLAN.md sección 5), detalle con largo máximo).
- Siempre hay pantalla de revisión antes de guardar.
- Tope de gasto configurado en la consola de Anthropic mientras la clave esté en el celu.

## Herramientas en CI (GitHub Actions)

| Herramienta | Para qué | Cuándo |
|---|---|---|
| **Dependabot** | Actualiza dependencias Gradle y Actions | semanal |
| **CodeQL** | Análisis estático de seguridad (Kotlin/Java) | en cada PR y semanal |
| **detekt** | Lint de Kotlin, reglas de calidad y seguridad | en cada PR |
| **gitleaks** | Detecta secretos en commits | en cada PR y push |
| Android Lint | Problemas de Android | en cada PR |
| OSV-Scanner (opcional) | Vulnerabilidades en dependencias | en cada PR |
| MobSF (opcional) | Análisis de la APK | antes de publicar |

Estado: ya están `.github/dependabot.yml`, `ci.yml` (detekt, tests, build), `codeql.yml`, `gitleaks.yml`, `.gitleaks.toml` y `config/detekt/detekt.yml`. Android Lint queda apagado hasta usar un AGP cuyo lint lea metadatos de Kotlin 2.4. Las acciones están fijadas por tag mayor; Dependabot las actualiza (fijar por SHA queda pendiente).

Archivos de la etapa 1 (referencia): `.github/dependabot.yml`, `.github/workflows/codeql.yml`, `.github/workflows/ci.yml` (detekt + lint + tests + gitleaks), `detekt.yml`, `.gitleaks.toml`.
Además: activar *secret scanning* y *push protection* en la configuración del repo.

## Si se filtra una clave

1. Revocarla en la consola de Anthropic.
2. Crear una nueva y cargarla en Ajustes.
3. Si llegó a un commit: igual está comprometida; revocar primero, limpiar el historial después.

## Estado de la implementación (MVP)

Hecho y con tests o revisado en el código:
- Base cifrada con SQLCipher; passphrase aleatoria envuelta con una llave AES-GCM del Keystore, en carpeta sin backup.
- Clave de IA cifrada con el Keystore, nunca completa en la UI, nunca en logs (no hay logs en el código) ni en errores.
- Solo HTTPS (el cliente rechaza otras URLs; el manifiesto prohíbe tráfico en claro). Solo se envía texto.
- Permisos: solo `INTERNET`. Import/export por el selector del sistema, con tope de 10 MB y validación por fila.
- `allowBackup=false`, R8 en release, `debuggable` false en release.
- Salida de la IA validada con esquema y siempre revisada antes de guardar. El texto del usuario va delimitado como dato.
- Exportación CSV neutraliza fórmulas.

Pendiente:
- `FLAG_SECURE` en la pantalla de la clave; biometría opcional para abrirla.
- Probar el flujo de Keystore y SQLCipher en dispositivos reales.
- Fijar las GitHub Actions por SHA y activar secret scanning con push protection en el repo.
- Android Lint (requiere AGP más nuevo).
