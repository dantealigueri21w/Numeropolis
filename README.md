# Numerópolis

Aplicación móvil de simulación urbana para el aprendizaje de la matemática en niños de 8 a 12 años. Una ciudad andina que revive a medida que el niño resuelve los líos cotidianos de sus vecinos.

**Funciona sin conexión a Internet.** No pide permisos, no recoge ningún dato personal y no tiene cuentas, publicidad ni compras.

## Qué hace

El niño no responde preguntas: **manipula la situación hasta que cuadra.** Arrastra monedas para dar el vuelto, ajusta una receta hasta que alcanza para todos, levanta un muro hasta cumplir la medida pedida. Cada lío resuelto hace que ese barrio gane color y que un vecino se mude a la ciudad.

Ocho barrios, cada uno con su propia mecánica: El Mercado (dinero y vuelto), La Panadería (proporciones), La Obra (perímetro y área), El Paradero (horas y duraciones), La Feria (probabilidad, con experimento real), El Almacén (multiplicación y división), La Plaza (patrones) y La Radio Municipal, que construye un boletín con los datos reales del propio jugador.

## Cómo compilar

Requiere **JDK 17** y el **Android SDK con la plataforma 37** instalada.

```bash
./gradlew testDebugUnitTest    # pruebas unitarias
./gradlew lintDebug            # análisis estático
./gradlew assembleDebug        # genera el APK
```

El APK queda en `app/build/outputs/apk/debug/app-debug.apk`.

Antes del primer build, crea un archivo `local.properties` en la raíz apuntando a tu SDK. En Windows hay que escapar el separador de unidad:

```properties
sdk.dir=C\:/Users/<usuario>/AppData/Local/Android/Sdk
```

## Cómo está organizado

```
app/src/main/java/pe/appmobile/numeropolis/
  domain/     modelos y los 7 motores de cálculo — se prueban sin Android
  data/       entidades Room, DAO, repositorio y datos semilla
  ui/         pantallas Compose, navegación y tema
database/     esquema SQL y datos semilla, para inspección
```

La lógica de `domain/` no depende de la interfaz ni del framework: los siete motores (monedas, proporciones, geometría, tiempo, probabilidad, estadística y progreso) se prueban con JUnit puro. El repositorio es el único punto que toca la base de datos.

## Tecnología

Kotlin · Jetpack Compose · Material 3 · Navigation Compose · MVVM · Room · Coroutines y Flow.

`minSdk` 24 · `targetSdk` 37 · Gradle 9.3.1 · AGP 9.1.1 · Kotlin 2.4.0

El proyecto usa *core library desugaring* porque el cálculo de la racha diaria emplea `java.time`, que de forma nativa solo existe desde la API 26.

## Privacidad

Todos los datos se guardan en el dispositivo, en SQLite. El perfil consta únicamente de un apodo elegido por el niño y el número de uno de los ocho avatares incluidos en la app. No se pide ni se almacena nombre real, correo, teléfono ni ubicación, y el manifiesto no declara el permiso de Internet.
