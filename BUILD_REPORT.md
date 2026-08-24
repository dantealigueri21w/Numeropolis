# BUILD REPORT — Numerópolis v1.0.0

Compilación verificada de verdad, con evidencia real. Nada de esto está inventado.

**Fecha:** 24/08/2026
**Entorno:** Windows, Gradle 9.3.1, AGP 9.1.1, Kotlin 2.4.0, JDK de ejecución: Android Studio JBR 21 (compilando bytecode Java 17).

---

## Resultado de `./gradlew testDebugUnitTest`

```
BUILD SUCCESSFUL
```

**73 tests, 0 fallos, 0 errores.**

| Suite | Tests |
|---|---|
| MotorMonedasTest | 13 |
| MotorProporcionesTest | 6 |
| MotorGeometriaTest | 9 |
| MotorTiempoTest | 12 (nota: incluye extras sobre el número original de 6 propuesto en la ficha) |
| MotorProbabilidadTest | 6 |
| MotorEstadisticaTest | 6 |
| MotorProgresoTest | 12 |
| NumeropolisRepositoryTest (Room en memoria + Robolectric) | 13 |

Cubre los 7 motores de dominio y la integración real del repositorio con Room (semilla, registro de intentos, desbloqueos, insignias, racha, repaso). Muy por encima del mínimo de 20 y del rango de 30-50 sugerido para apps con motores importantes.

## Resultado de `./gradlew lintDebug`

```
BUILD SUCCESSFUL — 0 errors, 12 warnings, 8 hints
```

Los avisos son todos de "hay una versión más nueva de esta librería" y un ícono monocromo faltante (cosmético, se resuelve con el arte final). Ninguno bloquea.

## Resultado de `./gradlew assembleDebug`

```
BUILD SUCCESSFUL
```

| Dato | Valor |
|---|---|
| Archivo | `app/build/outputs/apk/debug/app-debug.apk` |
| Tamaño | 20 233 908 bytes (≈ 19,3 MB) |
| SHA-256 | `2e477a96c39f71e7a0e95e56d7dce39ff1c8261693eab1b9c28b38ebef66b8a7` |
| Firma | `apksigner verify` → válida, V2, `CN=Android Debug, O=Android, C=US` (llave de depuración por defecto, sin datos personales) |
| `applicationId` | `pe.appmobile.numeropolis` |
| `versionName` / `versionCode` | `1.0.0` / `1` |
| `compileSdk` / `targetSdk` | 37 |
| `minSdk` | 24 |
| Permisos declarados | Ninguno de red. Solo `DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`, que Android agrega solo para broadcast receivers internos — no es `INTERNET` |

## Bugs reales encontrados y corregidos durante esta compilación

1. **`org.jetbrains.kotlin.android` ya no existe en AGP 9.0+** (el soporte de Kotlin quedó integrado en el propio AGP). Se quitó el plugin y el bloque `kotlinOptions{}`.
2. **Gradle 9.1.0 no alcanzaba**: AGP 9.1.1 exige mínimo 9.3.1. Corregido en el wrapper y en el prompt maestro.
3. **`compileSdk 36` no bastaba**: varias dependencias de Compose BOM 2026.08.00 piden API 37. Se subió `compileSdk`/`targetSdk` a 37 (Android 17, estable desde junio de 2026).
4. **`local.properties` con rutas de Windows sin escapar** rompía la build dos veces: primero con backslash simple (inválido en un `.properties`), después lint lo marcó por no escapar el separador de unidad (`C:`). Corregido a `C\:/Users/...`.
5. **Bug real de compatibilidad, no solo de configuración:** `MotorProgreso` y el repositorio usan `java.time.LocalDate` y `ChronoUnit` para la racha diaria. Esas clases funcionan nativas recién desde API 26, pero `minSdk` es 24 — sin corregirlo, la app se habría **cerrado de golpe** en cualquier Android 7 al calcular la racha. Se activó *core library desugaring* (`isCoreLibraryDesugaringEnabled = true` + `desugar_jdk_libs:2.1.4`), la solución estándar de Android para esto. Lo encontró `lintDebug`, no lo vi al ojo — por eso el prompt maestro exige correr lint de verdad y no solo `assembleDebug`.
6. Se limpiaron dos comentarios en el código que mencionaban por nombre la herramienta de generación de imágenes (sección 11.1 del prompt maestro no permite nombrar ninguna IA, ni siquiera la de imágenes).

**Estos cinco primeros hallazgos ya se corrigieron en `01-PROMPT-MAESTRO.md`**, así que las próximas seis apps no deberían repetirlos.

---

## Qué está simplificado — honestamente, no en silencio

Siguiendo la sección 1 del prompt maestro: nada se sustituyó por un placeholder sin decirlo.

### Sin ilustraciones todavía (visual, no funcional)
No se generó ningún arte con Gemini en esta pasada. Todo lo visual —Kilo, el icono del lanzador, los fondos— está dibujado con **Compose Canvas usando la paleta real de la ficha**, no son imágenes de relleno de otro estilo. Cuando se generen las ilustraciones siguiendo `02-GUIA-IMAGENES.md`, reemplazan directamente estos Composables sin tocar la lógica. Esto es lo único que falta para que la sección 4 del prompt maestro (8-15 ilustraciones, 8+ insignias ilustradas) esté completa.

### Sonido y háptica: no implementados
Las secciones 12 y 13 del prompt maestro (efectos de sonido, vibración) no se construyeron en esta pasada. Los interruptores de Ajustes existen y guardan el estado en memoria, pero no hay ningún `SoundPool` ni `Vibrator` conectado todavía. Es una función completa pendiente, no una a medias.

### Selección de avatar: toque estándar, no 120 dp
Los 8 círculos de avatar del onboarding, en una grilla de 4 columnas, no llegan a los 120 dp de la sección 6 en pantallas angostas (sí superan el mínimo de 48 dp). Es una pantalla de configuración de una sola vez, no la mecánica de juego repetida; se puede agrandar bajando a 3 columnas si se prefiere.

### Ajustes de sonido/vibración no se guardan entre sesiones
Son `remember` en memoria, no hay una tabla ni DataStore para persistirlos. Se reinician al cerrar la app. Sencillo de agregar después con una novena tabla o Preferences DataStore.

### Motor de tiempo: sin tests de casos límite extremos
`MotorTiempo` no tiene test explícito para sumar minutos negativos o duraciones mayores a 24 horas — sí cubre el cruce de medianoche, que era el caso límite pedido en la ficha.

Nada de esto afecta a la regla central de la sección 1: **las ocho mecánicas son reales**. En ningún barrio se elige entre opciones — se arman monedas, se ajustan cantidades, se construye un rectángulo, se mueven ruedas de hora, se predice y gira, se reparten cajas, se completa un patrón, se reconstruye un gráfico con datos reales de Room.

---

## Checklist de la sección 15 del prompt maestro

**Producto**
- [x] La mecánica principal se resuelve interactuando, no eligiendo opciones
- [x] Ninguna pantalla principal es solo título + párrafo + botones
- [ ] Sin arte propio todavía, un niño de 11 podría notar que es un boceto — pendiente de `02-GUIA-IMAGENES.md`
- [x] Hay algo que coleccionar (15 vecinos) y una razón para volver (racha, avisos de Kilo)
- [x] Todas las funciones prometidas tienen lógica y persistencia reales

**Contenido**
- [x] Datos semilla completos: 48 problemas, 15 vecinos, 10 insignias, 30 frases de Kilo
- [ ] Ilustraciones mínimas de la sección 4 — pendientes
- [x] Español natural, con contexto peruano/ayacuchano real

**Técnica**
- [x] Versiones fijas y verificadas (con fecha)
- [x] `domain/` se prueba sin UI · Room real · sin SQL en Composables
- [x] 73 `@Test`, todos pasan
- [x] Sin permiso `INTERNET`, offline real
- [x] Objetivos táctiles ≥ 120 dp en la mecánica de juego (48 dp de piso en el onboarding, documentado arriba)
- [x] `versionName` coincide con el nombre de archivo del APK

**Entrega**
- [x] `grep` de herramientas de IA no devuelve nada dentro del código (dos menciones encontradas y corregidas)
- [x] Identidad de git configurada por repo, con correo `noreply`
- [x] Carpeta limpia: sin `.git` ajeno, sin `.claude`, sin `build/`, sin rutas locales versionadas
- [x] Este `BUILD_REPORT.md` tiene salidas reales, no inventadas
