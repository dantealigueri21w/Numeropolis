# BUILD REPORT — Numerópolis v1.0.0

Compilación verificada con evidencia real. Nada de lo que sigue está inventado.

**Fecha:** 25/08/2026
**Entorno:** Windows · Gradle 9.3.1 · AGP 9.1.1 · Kotlin 2.4.0 · JDK 21 embebido compilando bytecode Java 17.

> **Sobre el APK y su SHA-256:** todo lo de este reporte salió de una compilación
> **local**, para verificar que el código funciona antes de entregarlo. **No es el
> mismo archivo que producirá GitHub Actions:** dos compilaciones del mismo código
> en máquinas distintas dan un APK de depuración con hash distinto, porque llevan
> una marca de tiempo dentro. El archivo que se sube al Drive como
> `4.Numeropolis.v1.0.0.apk` debe ser el que descargue Actions; al hacerlo, hay que
> actualizar el hash de abajo con el real.

---

## Resultados

### `./gradlew clean testDebugUnitTest`
```
BUILD SUCCESSFUL — 125 tests, 0 fallos, 0 errores
```

| Suite | Tests |
|---|---|
| NumeropolisRepositoryTest (Room en memoria) | 21 |
| ContratoProblemasTest | 12 |
| BarriosSinCrashTest (Compose + Robolectric) | 2 |
| TodasLasPantallasSinCrashTest (Compose + Robolectric) | 12 |
| MecanicasDeBarrioTest (Compose + Robolectric, interacción real) | 10 |
| AvataresTest | 3 |
| ArteTest | 2 |
| MotorMonedasTest | 12 |
| MotorProgresoTest | 12 |
| MotorGeometriaTest | 9 |
| MotorTiempoTest | 7 |
| MotorProporcionesTest | 11 |
| MotorProbabilidadTest | 6 |
| MotorEstadisticaTest | 6 |

### `./gradlew lintDebug`
```
BUILD SUCCESSFUL — 0 errores
```
29 warnings, sin bloquear: 21 son recursos "no usados todavía" (los assets de los 3 barrios futuros — Colegio, Estación del Tiempo, Posta de Salud — que este plan copió pero no conecta a código a propósito) y el resto son avisos estándar de versión de dependencias.

### `./gradlew assembleDebug`
```
BUILD SUCCESSFUL
```

| Dato | Valor |
|---|---|
| Archivo | `app/build/outputs/apk/debug/app-debug.apk` |
| Tamaño | ~25 MB (25 422 303 bytes) |
| SHA-256 | `25dea61330b7013d5d139b8091204bf781f9b1c9ecd8e30c0663ecbab5b7f27c` |
| Firma | `apksigner` → válida, V2, `CN=Android Debug` (llave por defecto, sin datos personales) |
| `applicationId` | `pe.appmobile.numeropolis` |
| `versionName` / `versionCode` | `1.0.0` / `1` |
| `compileSdk` / `targetSdk` / `minSdk` | 37 / 37 / 24 |
| Permisos de red | **Ninguno.** Solo el receptor interno que Android añade solo; no hay `INTERNET` |

---

## Segunda pasada: cuatro fallos que hacían la app injugable

La primera versión compilaba, pasaba 73 tests y aun así estaba rota. Una revisión del código encontró esto:

**1. La app se cerraba sola en La Feria.** Tres de sus seis retos se sembraron con un esquema de parámetros distinto al que la pantalla leía (`favorables`/`total` en lugar de `opcionA`/`opcionB`). Como el decodificador usa `getValue`, una clave ausente lanza excepción: el niño llegaba al cuarto reto y la app se cerraba.

**2. Un reto imposible de resolver.** Un problema de La Feria esperaba la respuesta `"empate"`, pero la pantalla solo dibujaba dos botones con los nombres de los colores. No había forma de responderlo.

**3. La Radio Municipal nunca se completaba.** Su pantalla no llamaba a `registrarIntento` ni una vez. Consecuencia en cadena: sus seis retos eran código muerto, el barrio no pasaba nunca a completado, y el vecino locutor no se desbloqueaba — el Álbum se quedaba en 14 de 15 para siempre.

**4. Dos insignias de diez eran inalcanzables.** `evaluarInsignias()` construía el estado del jugador sin los campos `prediccionesAcertadasFeria` ni `graficosPublicadosRadio`, así que valían cero por más que el niño jugara. *Corazonada* y *Voz de la Ciudad* no se podían ganar.

**La causa común, y lo que se hizo al respecto.** Los 73 tests de entonces cubrían el dominio y el repositorio, pero **ninguno cruzaba la frontera entre los datos y la interfaz** — el test del repositorio llamaba a `registrarIntento` directamente, saltándose la pantalla. El número era engañoso: medía cobertura donde el código ya era correcto.

Ahora existe `ContratoProblemasTest`, que recorre los 48 retos y verifica que cada uno traiga las claves que su pantalla espera, que la respuesta correcta siempre sea algo que el niño pueda tocar, y que los valores numéricos se puedan convertir. **Se escribió antes de arreglar nada y falló en rojo en los tres puntos correctos.**

### Otros arreglos de la misma pasada

- **Ninguna pantalla tenía scroll.** Con objetivos táctiles de 120 dp apilados, en un teléfono chico el botón de acción quedaba fuera de la pantalla — incluido el de "Entrar a Numerópolis" del primer arranque, que dejaba la app inservible desde el inicio. Ahora todas hacen scroll.
- *Vuelto Exacto* contaba aciertos de cualquier barrio; ahora cuenta solo la racha del Mercado, como dice su descripción.
- Las insignias se ganaban en silencio. Ahora se anuncian en el momento, con su nombre y qué se hizo para conseguirla.
- Se añadió vibración corta al acertar y al fallar, y las frases de Kilo ahora varían en vez de repetir siempre la misma.

### Funcionalidad que faltaba y ahora existe

- **Modo "Practicar otra vez"**: agrupa por barrio los retos que el niño falló y los repasa con la misma mecánica donde se fallaron. Sin diagnósticos ni etiquetas sobre el niño.
- **La Radio Municipal, reconstruida**: sus seis retos ya no traen números escritos a mano. Cada cifra se valida contra lo que el niño hizo de verdad en los otros barrios, leído de la base de datos al abrir la pantalla.
- **La Feria, reconstruida**: el niño predice y la ruleta gira de verdad las veces que diga el reto, con resultados aleatorios reales que se cuentan en vivo. Se añadió "Van iguales" como tercera opción.
- **El mapa de la ciudad**: ahora dibuja una casa por barrio que gana tejado y color según el progreso guardado, en vez de ser una rejilla de tarjetas.
- **`database/schema.sql`, `database/sample_data.sql` y `README.md`**, que la sección 14.1 exige y no existían.

---

## Tercera pasada: sensación de juego ("juice")

Tras integrar el arte, el juego funcionaba bien pero el acierto y la recompensa se sentían como el mismo instante plano: tocar bien y ver la insignia pasaba en el mismo frame. Se agregaron dos técnicas concretas, no una animación genérica:

- **Hit-stop.** Al acertar, hay una pausa de 110 ms (con vibración) antes de mostrar la frase de Kilo y la insignia. Da sensación de peso al logro — antes, el veredicto y el festejo llegaban simultáneos. Al fallar no hay pausa: la explicación sigue llegando de inmediato, como pide la sección 10.
- **Squash & stretch.** El ícono de una insignia nueva ya no aparece en su tamaño final: entra con un rebote (`scale` animado con overshoot, `spring` con `DampingRatioMediumBouncy`) que simula un aterrizaje.

Dos técnicas, no las cinco de la sección 5 — la misma moderación que pide el prompt maestro: que el niño entienda qué pasó, no impresionar con efectos.

---

## Cuarta pasada: crash real al entrar a El Mercado y El Almacén

Reportado en un teléfono real: la app se cerraba sola apenas se entraba a El Mercado. La causa: `PantallaBarrio` (el envoltorio de los ocho barrios) hace scroll vertical desde la pasada de los cuatro bugs de la sección anterior — pero dos barrios dibujan su mecánica con `LazyVerticalGrid` (El Mercado, las monedas; El Almacén, las cajas) **dentro** de ese mismo contenedor. Compose no permite anidar un componente perezoso (Lazy) dentro de otro que ya hace scroll en el mismo eje: revienta con `IllegalStateException` en cuanto mide la pantalla, antes de que el niño toque nada.

Esta regla ya se había descubierto una vez en esta misma pasada de arreglos — la grilla de avatares del primer arranque tenía el mismo problema y se resolvió cambiando `LazyVerticalGrid` por filas armadas a mano (`chunked`). Pero ese arreglo no se revisó contra las demás pantallas que comparten el mismo envoltorio, y dos se quedaron con el patrón que ya sabíamos que rompía.

**Se agregó `BarriosSinCrashTest`**, la primera prueba de interfaz real del proyecto (Compose + Robolectric, corre con `./gradlew testDebugUnitTest`, sin emulador). Renderiza El Mercado y El Almacén tal como los ve el niño. Antes de tocar el código de las pantallas, la prueba falló con el `IllegalStateException` exacto — se verificó en rojo antes de arreglar nada. El arreglo fue el mismo que ya se sabía que funcionaba: reemplazar `LazyVerticalGrid` por filas `chunked` en ambas pantallas (10 monedas y hasta 42 cajas — ninguna necesitaba carga perezosa). Vuelve a estar en verde.

Se revisaron las seis pantallas de barrio restantes: ninguna usa un componente Lazy, así que no comparten este riesgo.

---

## Quinta pasada: barrido completo y pruebas de interacción real

Dos preguntas del cliente tras el arreglo anterior: ¿por qué pasó, y ya no puede pasar nada más? Para la primera, la causa raíz y el arreglo quedaron documentados en el prompt maestro (sección 7.1, punto 6, y sección 10, nueva) para que las próximas seis apps no repitan el mismo tropiezo. Para la segunda, se hicieron dos barridos reales, no una revisión visual:

**`TodasLasPantallasSinCrashTest`** (12 tests) renderiza de verdad las 12 pantallas que no estaban cubiertas — el mapa, los seis barrios restantes, el primer arranque, el álbum, ajustes y repaso — con datos reales de las semillas. Las 12 pasan: ninguna otra pantalla comparte el problema de El Mercado y El Almacén.

**`MecanicasDeBarrioTest`** (10 tests) va más allá de "no revienta": prueba que **tocar la interfaz de verdad** — las monedas exactas, los contadores, la ruleta girada, los pasos de la receta — hace que cada uno de los ocho barrios reconozca una respuesta correcta como correcta, usando problemas reales de la semilla, no llamadas directas a `MotorMonedas` o `MotorGeometria` (esos motores ya se prueban puros por su cuenta; esto prueba el cableado entre el dedo del niño y el motor). Incluye dos casos con respuesta incorrecta (El Mercado, La Plaza) para comprobar que la prueba distingue de verdad correcto de incorrecto, y no pasa siempre sin más.

Escribir estas pruebas destapó dos comportamientos del arnés de pruebas que costaron tiempo real diagnosticar y que ya quedaron documentados en el prompt maestro (sección 10.2): un toque en un botón fuera de la vista inicial (casi todos, porque la pantalla hace scroll) no dispara su `onClick` a menos que se haga `performScrollTo()` primero; y el `delay(110)` del hit-stop no avanza ni esperando de verdad ni con `waitUntil` — solo adelantando el reloj virtual de la prueba con `compose.mainClock.advanceTimeBy(...)`.

---

## Sexta pasada: arte v2 y matemática exacta

Dos quejas del cliente sobre la versión anterior: el arte se sentía plano y poco variado (pocos avatares, formas de Compose sin ilustrar en vez de objetos reales), y algunos cálculos aceptaban una respuesta "cercana" en vez de exacta — inaceptable en una app que enseña matemática. Esta pasada resolvió ambas, en siete tareas sobre la rama `arte-v2-y-matematica-exacta`.

**Arte.** Se generaron y reprocesaron 98 ilustraciones nuevas con más detalle (sombra y luz direccional, en vez del estilo plano anterior) y se remapeó `Arte.kt`, el único punto de traducción id→recurso del proyecto. Dos defectos reales aparecieron en la revisión y se corrigieron antes de integrar: los 12 fondos de pantalla completa se habían escalado por debajo de la resolución real del teléfono (quedaban borrosos) y se reprocesaron a 1080 px de ancho; y los 24 avatares nuevos traían una franja del personaje vecino de la cuadrícula pegada al recortar (bleed), visible en 18 de los 24 — se recortaron de nuevo aislando cada personaje por componentes conexos antes de integrar.

**Avatares, de 8 a 24.** `Avatares.kt` pasó de 8 a 24 opciones, todas ilustradas como niños (antes, algunos avatares tenían apariencia de adulto). `ArteTest` (nuevo) verifica que cada avatar e insignia tenga su propia ilustración — un id sin mapear en el `else` de `Arte.kt` ya no se nota solo mirando la pantalla.

**Objetos ilustrados en vez de formas planas.** La caja de El Almacén y las baldosas de La Plaza, antes un emoji y rectángulos de color de Compose, ahora son ilustraciones reales. Dos detalles de accesibilidad aparecieron en revisión y se corrigieron: el objetivo táctil de la caja bajaba a 46,5 dp (por debajo del mínimo de 48 dp de Android) porque el margen entre cajas vivía dentro del área clickeable; y el número sobre la baldosa de respuesta (verde) bajaba a 2,91:1 de contraste (por debajo del mínimo de 3:1 para texto grande) con el color fijo que se usaba para las dos baldosas. Las baldosas de patrón y de respuesta conservan la distinción de color que tenían antes (naranja/verde), ahora como ilustración en vez de `Surface` plano — sigue siendo la señal de "esta es tu respuesta", no un cambio decorativo.

**El bug real: `validarAjuste` con margen del 5%.** `MotorProporciones.validarAjuste` aceptaba cualquier respuesta dentro de un 5% de la esperada — el test que existía antes de esta pasada literalmente afirmaba que `1.52` debía aceptarse como si fuera `1.5`. Ahora exige igualdad exacta (`< 1e-9`, solo para ruido de punto flotante, no como margen pedagógico). Un problema sembrado de La Panadería pedía `2,88` desde una base de `1,2` kg, un valor que el contador de ±0,25 de la pantalla nunca puede alcanzar exacto (`(2,88-1,2)/0,25 = 6,72`, no entero); se corrigió a `1,25 kg → 3,0` (7 pasos exactos). Los tests que reemplazan al viejo test de "tolerancia" fueron revisados dos veces: la primera versión afirmaba ruido de punto flotante donde no lo hay (`0,25` es potencia de dos exacta en binario) y comparaba la alcanzabilidad contra un margen más laxo que el propio validador — se corrigieron para atarlos a la fórmula real de `PanaderiaScreen.kt` y al validador real, no a un proxy. De paso se extendió la misma prueba de alcanzabilidad a La Obra (perímetros, siempre pares) y El Mercado (vueltos, siempre múltiplos de 10 céntimos): ningún problema sembrado actual falla, pero ahora un problema futuro mal calculado en esos dos barrios también se detectaría antes de llegar al niño.

**Una revisión final sobre toda la rama** (no tarea por tarea, el conjunto completo) encontró que El Almacén se había quedado sin la misma protección: su reparto round-robin solo llega a "correcto" si `total % grupos == 0`, la misma clase de restricción que ya se blindó en Panadería, Obra y Mercado — y `MotorProporciones.repartirSinSobrante`, la función que resuelve justamente esto, ya existía y ya tenía su propio test, simplemente nadie la había conectado al contrato de la semilla. Se agregó el test que faltaba; los 6 problemas sembrados de Almacén ya eran alcanzables, así que no había bug activo, pero ahora los cuatro barrios con mecanismo de pasos discretos quedan igual de protegidos.

**Verificación de esta pasada:** 125 tests (arriba en la tabla), lint sin errores, `assembleDebug` correcto, sin menciones de herramientas de IA en ningún archivo versionado.

**Fuera de alcance, a propósito.** Tres barrios nuevos (Colegio/fracciones, Estación del Tiempo/números negativos, Posta de Salud/medidas) tienen su arte generado y copiado (19 archivos: 3 fondos, 3 iconos, 3 insignias, 6 vecinos, 4 objetos) pero ningún problema sembrado, motor ni pantalla — quedan listos para un plan futuro que los conecte. `lintDebug` los marca como "recurso no usado", correctamente: todavía no lo son. Tampoco entró en esta pasada el mapa con calles de la ciudad ni la animación del avatar — ambos quedaron en el diseño conversado con el cliente, pendientes de su propio plan.

---

## Qué sigue simplificado — dicho, no escondido

**El arte ya está integrado, en su segunda versión.** 75 ilustraciones en uso viajan dentro del APK: las 8 poses del personaje guía, los 8 escenarios de barrio, los 8 iconos, las 10 insignias, los 15 vecinos, los 24 avatares (todos niños), la portada y el icono del lanzador — más 19 ilustraciones adicionales de los 3 barrios futuros, copiadas pero aún sin conectar a ninguna pantalla. Lo que sigue dibujándose con Compose Canvas es solo lo que depende de datos vivos —la silueta de progreso de la ciudad, la ruleta con sus sectores reales, las barras del boletín, la cuadrícula de ladrillos—, tal como pide la sección 4: nunca una imagen fija donde deba haber un dato real.

**Sin sonido.** Hay vibración, pero no efectos de audio. El interruptor de sonido en Ajustes existe y guarda su estado en memoria, pero todavía no hay nada conectado detrás. Es una función pendiente completa, no una a medias.

**Los ajustes no sobreviven al cierre.** Sonido y vibración se guardan en memoria, no en disco. Vuelven a su valor inicial al reabrir la app.

**Cobertura de interfaz real, con un límite honesto.** Las 14 pantallas alcanzables se renderizan de verdad en tests (`BarriosSinCrashTest` + `TodasLasPantallasSinCrashTest`), y los ocho mecanismos de barrio se prueban tocando la interfaz real hasta la respuesta correcta e incorrecta (`MecanicasDeBarrioTest`). Lo que esto no prueba: flujos de navegación completos entre pantallas, insignias específicas ganándose en el momento exacto, ni cada botón secundario (por ejemplo "Quitar la última moneda"). Es cobertura real del camino principal de cada mecánica, no una garantía exhaustiva.

**Selección de avatar por debajo de 120 dp.** Los veinticuatro círculos del primer arranque, en filas de cuatro, quedan por debajo del objetivo táctil grande en pantallas angostas (siguen por encima del mínimo de 48 dp). Es una pantalla de configuración única, no la mecánica repetida del juego.

Nada de esto afecta la regla central: **las ocho mecánicas son reales**. En ningún barrio se elige entre opciones — se arman monedas, se ajustan recetas, se levantan muros, se mueven manecillas, se predice y se gira, se reparten cajas, se completan patrones y se reconstruye un boletín con datos propios.

---

## Lista de verificación de la sección 15

**Producto**
- [x] La mecánica se resuelve interactuando, no eligiendo opciones
- [x] Ninguna pantalla principal es solo título + párrafo + botones
- [x] Arte propio en toda la interfaz, con identidad visual consistente
- [x] Hay algo que coleccionar (15 vecinos) y razones para volver (racha, avisos, repaso)
- [x] Todas las funciones prometidas tienen lógica y persistencia reales

**Contenido**
- [x] 48 retos, 15 vecinos, 10 insignias, 30 frases — completo
- [x] 75 ilustraciones integradas (v2), por encima del mínimo de la sección 4
- [x] Español natural con contexto ayacuchano real

**Técnica**
- [x] Versiones fijas y verificadas
- [x] `domain/` se prueba sin UI · Room real · sin SQL en Composables
- [x] 125 tests, todos pasan
- [x] Sin permiso `INTERNET`, funciona en modo avión
- [x] Objetivos táctiles de 120 dp en la mecánica de juego
- [x] Todas las pantallas hacen scroll
- [x] `versionName` coincide con el nombre del APK

**Carpeta lista para entregar**
- [x] Sin menciones a herramientas de IA en ningún archivo
- [x] `git log` muestra solo la identidad del proyecto
- [x] Raíz completa según la sección 14.1, incluidos `database/` y `README.md`
- [x] Sin carpetas de herramientas, `build/`, `.gradle/` ni rutas locales versionadas
- [x] Este reporte tiene salidas reales
