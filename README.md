# Tempra

App para registrar la práctica de cualquier instrumento (hoy piano). Android primero, uso personal por ahora. Kotlin Multiplatform + Compose Multiplatform.

Documentos: [PLAN.md](PLAN.md) (etapas y decisiones), [DESIGN.md](DESIGN.md) (diseño), [SECURITY.md](SECURITY.md) (seguridad), [CLAUDE.md](CLAUDE.md) (convenciones).

## Qué hace hoy (etapa 1, MVP personal)

- **Hoy:** anotás una práctica con un toque (actividad, estado full / bien / nada, detalle).
- **Contar con IA:** escribís o dictás con el micrófono del teclado lo que practicaste. La IA lo ordena en entradas, vos lo revisás y recién ahí se guarda.
- **Calendario:** un mes por pantalla, una marca por día; en tablet, dos paneles.
- **Resumen:** números de los últimos 7 y 30 días y, si querés, un resumen con IA.
- **Ajustes:** tu clave de IA (cifrada en el celu) y exportar o importar CSV (`fecha,actividad,estado,detalle`).
- Español e inglés. Claro y oscuro.

Todo queda en el dispositivo, en una base cifrada. No hay servidor ni cuenta. Solo se envía texto a la IA, y solo cuando lo pedís.

## Compilar

Requisitos: JDK 21 y el Android SDK (plataforma 35). Crear `local.properties` con `sdk.dir=/ruta/al/sdk` (no se sube al repo).

```
./gradlew :shared:jvmTest          # tests
./gradlew detekt                   # estilo y calidad
./gradlew :androidApp:assembleDebug
```

El APK queda en `androidApp/build/outputs/apk/debug/androidApp-debug.apk`.

## Instalar en tu celu o tablet

1. Copiá el APK al dispositivo y abrilo (hay que permitir instalar de esa fuente), o `adb install -r androidApp-debug.apk`.
2. **Ajustes → Clave de la API:** pegá tu clave. Queda cifrada con el Keystore y nunca se muestra completa.
3. Para traer tu historial: **Ajustes → Importar CSV** y elegí tu archivo.

Ojo: el APK de debug se firma con una llave que cambia según la máquina que lo compila. Si instalás otro APK firmado distinto, Android pide desinstalar el anterior y se pierden los datos. **Exportá el CSV antes.**

## Seguridad en pocas líneas

- Sin claves en el repo ni en el APK. La clave de IA es la tuya y vive cifrada en el dispositivo.
- Solo HTTPS, sin permisos de almacenamiento (los archivos pasan por el selector del sistema), `allowBackup=false`.
- Lo que devuelve la IA se valida y nunca se guarda sin que lo revises.
- CI: detekt, tests, CodeQL, gitleaks y Dependabot. Detalle en [SECURITY.md](SECURITY.md).

## Qué falta

Micrófono dentro de la app, fuentes Lora e Inter, Android Lint (hasta subir AGP), probar todo en el Pixel 3 y la tablet. Más adelante: publicar en Google Play, servidor y Premium, iOS. Ver [PLAN.md](PLAN.md).
