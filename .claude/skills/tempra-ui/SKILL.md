---
name: tempra-ui
description: Usar siempre que se cree o modifique UI de Tempra (pantallas, componentes, tema, textos, íconos, layouts de celular o tablet, pantalla de clave de IA). Obliga a leer DESIGN.md y SECURITY.md y a seguir sus reglas.
---

# Tempra UI

Antes de escribir o cambiar cualquier UI:

1. **Leé `DESIGN.md` entero** (tokens, componentes, pantallas, reglas del punto 12).
2. **Leé `SECURITY.md`**, sobre todo STORAGE, NETWORK, PLATFORM y la sección de IA.
3. Si tocás Ajustes, voz o la clave de IA, releé esas secciones.

## Reglas obligatorias
- Solo tokens y componentes de `core/designsystem`. Prohibido: hex sueltos, `Color(0x...)`, `sp`/`dp` fuera de la escala, textos en el código.
- Textos en recursos `es` y `en`. Voseo en español, tono amable, sin culpa ni FOMO.
- Un único botón principal por pantalla.
- Estado de práctica = color + forma + texto accesible (full / bien / nada).
- Celular y tablet: decidir por `WindowSizeClass`, no por modelo. Tablet = riel lateral + dos paneles.
- Objetivos táctiles ≥ 48dp, contraste AA, `contentDescription` en íconos.
- Si falta un componente, agregalo primero en `DESIGN.md` y `core/designsystem`.
- La clave de IA siempre enmascarada; nunca en logs, capturas ni estado de UI persistido en claro.
- La salida de la IA se muestra en la pantalla de revisión; nunca se guarda sin confirmación.
- No agregar permisos, WebViews ni tráfico no HTTPS.

## Antes de dar por terminado
- [ ] Probado en claro y oscuro.
- [ ] Probado con fuente grande (130% y 200%).
- [ ] Probado en tamaño celular y tablet.
- [ ] Sin colores, medidas ni textos sueltos (buscar en el diff).
- [ ] detekt y lint pasan.
- [ ] Checklist relevante de `SECURITY.md` revisado.

Si algo del diseño o de seguridad no está claro, preguntá en una línea en vez de improvisar.
