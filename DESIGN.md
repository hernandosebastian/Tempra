# Tempra: design book

Estilo **cuaderno cálido**: papel crema, tinta azul, acento terracota. Se siente como anotar y tachar en un papel. Calmo, sin presión.

> Si algo no está acá, no lo inventes: preguntá o agregalo acá primero.

## 1. Principios

1. **Simple y calmo.** Cero FOMO. Nada de rachas con castigo, confeti constante ni puntos.
2. **Satisfacción de papel.** Marcar el día se siente como tachar o tildar con lapicera. Es el único "premio".
3. **Un toque para lo importante.** Anotar una práctica son pocos toques.
4. **Legible primero.** Contraste alto, texto grande, objetivos táctiles amplios.
5. **Cálido, no frío.** Nada de negro puro ni blanco puro.
6. **Adaptable.** Celular y tablet con el mismo sistema.

## 2. Color (paleta A: papel y tinta azul)

Usar siempre tokens, nunca hex sueltos en pantallas.

### Claro

| Token | Hex | Uso |
|---|---|---|
| `paper` | `#FBF4E4` | fondo de pantalla |
| `paperCard` | `#FFFDF6` | tarjetas, hojas |
| `ink` | `#2B3A55` | texto principal |
| `inkMuted` | `#6B6558` | texto secundario (solo tamaño ≥ 14sp) |
| `line` | `#DCCFB4` | bordes, líneas de cuaderno |
| `accent` | `#C65D3B` | acento terracota (fills grandes, íconos) |
| `accentStrong` | `#9E4325` | botones con texto, links (verificado por test de contraste) |
| `onAccent` | `#FFFFFF` | texto sobre acento |
| `statusFull` | `#2F4B7C` | estado full (tinta azul fuerte) |
| `statusGood` | `#5F7FB0` | estado bien (azul suave) |
| `statusNone` | transparente + `line` | estado nada (vacío) |
| `error` | `#A33A2B` | errores |

### Oscuro (cálido, no negro puro)

| Token | Hex |
|---|---|
| `paper` | `#241E18` |
| `paperCard` | `#2F2820` |
| `ink` | `#F1E7D2` |
| `inkMuted` | `#B3A88F` |
| `line` | `#4A4033` |
| `accent` | `#E08A66` |
| `statusFull` | `#8FB0E8` |
| `statusGood` | `#5C7BA8` |

Los contrastes los verifica `ContrastTest` (si cambiás un token y el test falla, el token no sirve). Reglas de color: texto normal ≥ 4.5:1, texto grande y componentes ≥ 3:1 (WCAG AA). Verificar cada par nuevo. El estado nunca se comunica **solo** por color: además lleva forma/ícono (ver 6).

## 3. Tipografía

- **Títulos:** serif cálida. Lora (SemiBold/Bold).
- **Texto e interfaz:** sans legible. Inter (Regular/SemiBold).
- Fuentes empaquetadas en la app (no descargar en ejecución).
- Se usa `sp` siempre, respetando el tamaño de fuente del sistema. Probar a 130% y 200%.

| Estilo | Fuente | Tamaño / interlineado |
|---|---|---|
| `displayTitle` | Lora Bold | 28 / 36 |
| `title` | Lora SemiBold | 22 / 28 |
| `subtitle` | Lora SemiBold | 18 / 24 |
| `body` | Inter Regular | 16 / 24 |
| `bodyStrong` | Inter SemiBold | 16 / 24 |
| `label` | Inter SemiBold | 14 / 20 |
| `caption` | Inter Regular | 12 / 16 (no para info clave) |

## 4. Espaciado, formas y elevación

- Escala base de 4dp: `4, 8, 12, 16, 24, 32, 48`.
- Margen de pantalla: 16dp en celular, 24dp en tablet.
- Objetivo táctil mínimo: **48×48dp**.
- Formas: bordes **marcados tipo papel con línea** (1.5dp, color `line`), radio 12dp en tarjetas, 8dp en chips/días, 999dp en botones pill solo para el botón principal.
- Elevación: casi nula. Se separa con líneas, no con sombras. Sombra opcional muy leve (1–2dp) en tarjeta flotante.
- Textura: opcional, línea de renglón muy sutil en fondos de listas. Nunca debe afectar el contraste.

## 5. Íconos e ilustración

- Material Symbols en estilo **outlined** (línea), peso 400, 24dp.
- Ilustraciones simples, trazo de tinta, pocas, solo en estados vacíos y bienvenida.

## 6. Componentes

Cada componente vive en `core/designsystem`. No se crean variantes en las pantallas.

- **PaperScaffold:** fondo `paper`, márgenes, barra superior simple con título serif.
- **PaperCard:** `paperCard`, borde 1.5dp `line`, radio 12dp, padding 16dp.
- **PrimaryButton:** fondo `accentStrong`, texto `onAccent` bold 16sp, alto 52dp, pill. Un solo botón principal por pantalla.
- **SecondaryButton:** borde `ink`, sin relleno.
- **TextField:** subrayado tipo renglón o borde `line`; etiqueta siempre visible arriba.
- **StatusMark:** el estado de un día/actividad.
  - `full`: relleno `statusFull` + tilde.
  - `bien`: relleno `statusGood` + punto o medio tilde.
  - `nada`: casilla vacía con borde `line`.
  - Al marcar: animación de tachado de ~200ms. Sin confeti.
- **DayCell:** celda de calendario 48dp, número + StatusMark. Hoy con borde `accent`.
- **ActivityRow:** nombre de actividad + StatusMark + detalle corto (máx. 2 líneas).
- **BottomBar (celular):** 4 secciones: Hoy, Calendario, Resumen, Ajustes. Ícono + texto siempre.
- **NavRail (tablet):** mismas 4 secciones en riel lateral.
- **ReviewCard (IA):** muestra cada entrada estructurada con campos editables y botón "Guardar" explícito. Lo dudoso de la IA se marca visualmente con un aviso en texto.
- **EmptyState:** ilustración simple + una frase amable + una acción.
- **Snackbar/Aviso:** texto claro, sin tono de culpa.

## 7. Pantallas

### Celular (≈360–411dp de ancho)

- **Hoy:** título con fecha; lista de actividades de hoy (ActivityRow); botón principal "Anotar práctica"; botón de micrófono secundario para dictar.
- **Calendario:** mes en grilla de DayCell; tocar un día abre su detalle.
- **Resumen:** período (semana/mes) y texto de resumen; sin gráficos ruidosos.
- **Ajustes:** instrumento, actividades, idioma, tema, clave de IA, importar/exportar.
- **Revisión de voz:** lista de ReviewCard, "Guardar todo" abajo.

### Tablet (≥600dp, Samsung A9)

- NavRail a la izquierda.
- **Dos paneles:** lista/calendario a la izquierda (≈40%), detalle a la derecha (≈60%).
- Ancho máximo de contenido de texto 640dp, centrado en el panel.
- Margen 24dp, calendario más grande pero mismas celdas.
- Usar `WindowSizeClass`: compact = celular, medium/expanded = tablet. Nunca decidir por modelo de dispositivo.

## 8. Movimiento

- Transiciones de 150–250ms, ease-out suave.
- Único momento "especial": tachado al marcar un día. Respetar "reducir animaciones" del sistema.

## 9. Accesibilidad

- Contraste AA, objetivos 48dp, `contentDescription` en todos los íconos, orden de foco lógico.
- Estado por color + forma + texto accesible ("Hoy, Escalas, full").
- Probar con TalkBack y fuente grande.

## 10. Textos (voz de la app)

- Español rioplatense con voseo en español ("Anotá tu práctica"). Inglés neutro.
- Tono amable, corto, sin culpa. Nada de "perdiste tu racha".
- Todo texto va en recursos (`strings`), nunca en el código.

## 11. Ejemplos

### Hoy (celular)

```
┌──────────────────────────┐
│ Jueves 17 dic            │  ← displayTitle (Lora)
│ ┌──────────────────────┐ │
│ │ Escalas        [✔]   │ │  ← PaperCard + StatusMark full
│ │ Re# menor, nuevo     │ │
│ ├──────────────────────┤ │
│ │ Bach Invención [•]   │ │  ← bien
│ │ Repasé 1–10          │ │
│ └──────────────────────┘ │
│  [ Anotar práctica ]     │  ← PrimaryButton (accentStrong)
│  ( 🎤 Dictar )           │
│ Hoy  Cal  Resumen  Ajus  │
└──────────────────────────┘
```

### Código (guía)

```kotlin
// Siempre tokens del tema:
Text(text = stringResource(Res.string.today_title),
     style = TempraTheme.type.displayTitle,
     color = TempraTheme.colors.ink)
// Nunca: Color(0xFF2B3A55), Text("Hoy"), fontSize = 17.sp
```

## 12. Reglas para quien programe la UI

1. Leer este archivo y `SECURITY.md` antes de tocar UI.
2. Solo tokens y componentes de `core/designsystem`.
3. Cero colores, tamaños o textos sueltos.
4. Probar claro/oscuro, fuente grande, celular y tablet.
5. Un botón principal por pantalla.
6. Nada de FOMO, puntos, ni culpa.
7. Si falta un componente, se agrega acá y en `designsystem` primero.
8. Nunca mostrar la clave de IA completa. Se enmascara.

## 13. Inspiración

Cuaderno de papel; apps calmas tipo Bear, Day One y Things 3. No copiar marcas ni assets. Falta revisar `getdesign.md` (pensado para web) para tomar ideas de estructura de design book.
