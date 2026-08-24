package pe.appmobile.numeropolis.ui

import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import pe.appmobile.numeropolis.data.local.entity.ProblemaEntity
import pe.appmobile.numeropolis.data.seed.SemillaProblemas
import pe.appmobile.numeropolis.domain.model.DatoBarrio
import pe.appmobile.numeropolis.domain.model.Insignia
import pe.appmobile.numeropolis.ui.screens.almacen.AlmacenScreen
import pe.appmobile.numeropolis.ui.screens.feria.FeriaScreen
import pe.appmobile.numeropolis.ui.screens.mercado.MercadoScreen
import pe.appmobile.numeropolis.ui.screens.obra.ObraScreen
import pe.appmobile.numeropolis.ui.screens.panaderia.PanaderiaScreen
import pe.appmobile.numeropolis.ui.screens.paradero.ParaderoScreen
import pe.appmobile.numeropolis.ui.screens.plaza.PlazaScreen
import pe.appmobile.numeropolis.ui.screens.radio.RadioScreen

/**
 * BarriosSinCrashTest y TodasLasPantallasSinCrashTest prueban que las pantallas
 * no revientan. Esto prueba lo siguiente: que el mecanismo de cada barrio
 * reconoce de verdad una respuesta correcta como correcta (y una incorrecta
 * como incorrecta) — tocando la interfaz real con datos reales de las
 * semillas, no llamando a la lógica de validación por atrás. Cada motor
 * (MotorMonedas, MotorGeometria, etc.) ya tiene su propio test puro; esto
 * prueba el cableado entre el dedo del niño y ese motor.
 *
 * Dos detalles no obvios de este arnés (Compose + Robolectric):
 * - PantallaBarrio hace scroll, así que casi todo botón de envío queda fuera
 *   de la vista inicial: hace falta `performScrollTo()` antes de tocarlo, o
 *   el toque no llega a registrarse.
 * - El hit-stop usa `delay(110)` real dentro de una corrutina — no alcanza
 *   con esperar (`waitUntil`, `Thread.sleep`): hay que adelantar el reloj
 *   virtual con `compose.mainClock.advanceTimeBy(...)`.
 */
@RunWith(RobolectricTestRunner::class)
class MecanicasDeBarrioTest {

    @get:Rule
    val compose = createComposeRule()

    private fun primero(barrioId: String): ProblemaEntity =
        SemillaProblemas.problemas.first { it.barrioId == barrioId }

    private fun soles(centimos: Int) = "S/ %d.%02d".format(centimos / 100, centimos % 100)

    private fun SemanticsNodeInteraction.clic() = performScrollTo().performClick()

    private fun registrador(): Pair<MutableList<Boolean>, suspend (ProblemaEntity, Boolean, Boolean) -> Set<Insignia>> {
        val llamadas = mutableListOf<Boolean>()
        val callback: suspend (ProblemaEntity, Boolean, Boolean) -> Set<Insignia> = { _, _, _ ->
            llamadas.add(true)
            emptySet()
        }
        return llamadas to callback
    }

    // ---------- El Mercado: precio 0.50, pago 1.00 -> vuelto 0.50 ----------

    @Test
    fun `El Mercado reconoce el vuelto exacto como correcto`() {
        val (llamadas, callback) = registrador()
        compose.setContent {
            MercadoScreen(listOf(primero("mercado")), callback, {}, {})
        }

        compose.onNodeWithContentDescription("Agregar moneda de ${soles(50)}").clic()
        compose.onNodeWithText("Entregar vuelto").clic()
        compose.mainClock.advanceTimeBy(300)

        assertTrue("debía registrar el intento correcto", llamadas.isNotEmpty())
        compose.onNodeWithText("Continuar").assertExists()
    }

    @Test
    fun `El Mercado reconoce un vuelto equivocado como incorrecto`() {
        val (llamadas, callback) = registrador()
        compose.setContent {
            MercadoScreen(listOf(primero("mercado")), callback, {}, {})
        }

        // El vuelto correcto es S/ 0.50; una sola moneda de S/ 0.20 no lo es.
        compose.onNodeWithContentDescription("Agregar moneda de ${soles(20)}").clic()
        compose.onNodeWithText("Entregar vuelto").clic()

        assertTrue("no debía registrar un intento con la respuesta incorrecta", llamadas.isEmpty())
        compose.onNodeWithText("Intentar de nuevo").assertExists()
    }

    // ---------- El Almacén: 12 cajas, 3 camiones -> 4 por camión ----------

    @Test
    fun `El Almacen reconoce un reparto parejo como correcto`() {
        val (llamadas, callback) = registrador()
        compose.setContent {
            AlmacenScreen(listOf(primero("almacen")), callback, {}, {})
        }

        repeat(12) {
            compose.onAllNodesWithContentDescription("Caja: enviar", substring = true)[0].clic()
        }
        compose.onNodeWithText("Así quedó el reparto").clic()
        compose.mainClock.advanceTimeBy(300)

        assertTrue("debía registrar el intento correcto", llamadas.isNotEmpty())
        compose.onNodeWithText("Continuar").assertExists()
    }

    // ---------- La Feria: 4 rojo / 2 azul, la respuesta guardada es "rojo" ----------

    @Test
    fun `La Feria reconoce la prediccion correcta tras girar de verdad`() {
        val (llamadas, callback) = registrador()
        compose.setContent {
            FeriaScreen(listOf(primero("feria")), callback, {}, {})
        }

        compose.onNodeWithContentDescription("Predecir rojo").clic()
        compose.onNodeWithText("Girar 10 veces").clic()

        // Los 10 giros animan de verdad, 220 ms cada uno: adelantar el reloj
        // virtual en vez de esperar tiempo real.
        compose.mainClock.advanceTimeBy(3000)

        compose.onNodeWithText("Ver si acerté").clic()
        compose.mainClock.advanceTimeBy(300)

        assertTrue("debía registrar el intento correcto", llamadas.isNotEmpty())
        compose.onNodeWithText("Continuar").assertExists()
    }

    // ---------- La Panadería: 2.0 kg base, pasos de 0.25 hasta 4.0 ----------

    @Test
    fun `La Panaderia reconoce la cantidad escalada correcta`() {
        val (llamadas, callback) = registrador()
        compose.setContent {
            PanaderiaScreen(listOf(primero("panaderia")), callback, {}, {})
        }

        // 2.0 + pasos*0.25 = 4.0 -> 8 pasos.
        repeat(8) { compose.onNodeWithContentDescription("Subir la cantidad").clic() }
        compose.onNodeWithText("Así está la receta").clic()
        compose.mainClock.advanceTimeBy(300)

        assertTrue("debía registrar el intento correcto", llamadas.isNotEmpty())
        compose.onNodeWithText("Continuar").assertExists()
    }

    // ---------- La Obra: perímetro 14 con largo 4, ancho 3 ----------

    @Test
    fun `La Obra reconoce la construccion con la medida pedida`() {
        val (llamadas, callback) = registrador()
        compose.setContent {
            ObraScreen(listOf(primero("obra")), callback, {}, {})
        }

        repeat(3) { compose.onNodeWithContentDescription("Subir Largo").clic() } // 1 -> 4
        repeat(2) { compose.onNodeWithContentDescription("Subir Ancho").clic() } // 1 -> 3
        compose.onNodeWithText("Esta es mi construcción").clic()
        compose.mainClock.advanceTimeBy(300)

        assertTrue("debía registrar el intento correcto", llamadas.isNotEmpty())
        compose.onNodeWithText("Continuar").assertExists()
    }

    // ---------- El Paradero: sale 7:00, demora 15 -> llega 7:15 ----------

    @Test
    fun `El Paradero reconoce la hora de llegada correcta`() {
        val (llamadas, callback) = registrador()
        compose.setContent {
            ParaderoScreen(listOf(primero("paradero")), callback, {}, {})
        }

        repeat(7) { compose.onNodeWithContentDescription("Subir Hora").clic() }    // 0 -> 7
        repeat(15) { compose.onNodeWithContentDescription("Subir Minuto").clic() } // 0 -> 15
        compose.onNodeWithText("El bus llega a esta hora").clic()
        compose.mainClock.advanceTimeBy(300)

        assertTrue("debía registrar el intento correcto", llamadas.isNotEmpty())
        compose.onNodeWithText("Continuar").assertExists()
    }

    // ---------- La Plaza: patrón 2,4,6 -> sigue 8 ----------

    @Test
    fun `La Plaza reconoce el numero que continua el patron`() {
        val (llamadas, callback) = registrador()
        compose.setContent {
            PlazaScreen(listOf(primero("plaza")), callback, {}, {})
        }

        // La baldosa propuesta arranca en 6 (el último de la secuencia); hace falta llegar a 8.
        repeat(2) { compose.onNodeWithContentDescription("Subir el número de la baldosa").clic() }
        compose.onNodeWithText("Colocar esta baldosa").clic()
        compose.mainClock.advanceTimeBy(300)

        assertTrue("debía registrar el intento correcto", llamadas.isNotEmpty())
        compose.onNodeWithText("Continuar").assertExists()
    }

    @Test
    fun `La Plaza reconoce un numero que no continua el patron como incorrecto`() {
        val (llamadas, callback) = registrador()
        compose.setContent {
            PlazaScreen(listOf(primero("plaza")), callback, {}, {})
        }

        // Sin tocar el contador: la propuesta se queda en 6, que repite el último
        // numero de la secuencia en vez de continuarla (el correcto es 8).
        compose.onNodeWithText("Colocar esta baldosa").clic()

        assertTrue("no debía registrar un intento con la respuesta incorrecta", llamadas.isEmpty())
        compose.onNodeWithText("Intentar de nuevo").assertExists()
    }

    // ---------- La Radio Municipal: reconstruir una barra con datos reales ----------

    @Test
    fun `La Radio Municipal reconoce la cifra reconstruida correctamente`() {
        val (llamadas, callback) = registrador()
        compose.setContent {
            RadioScreen(
                problemas = listOf(primero("radio")),
                obtenerDatos = { listOf(DatoBarrio("mercado", problemasResueltos = 5, aciertosPrimerIntento = 3)) },
                onRegistrarIntento = callback,
                onVolver = {},
                onInsigniaGanada = {}
            )
        }

        repeat(5) { compose.onNodeWithContentDescription("Subir la cifra de El Mercado").clic() }
        compose.onNodeWithText("Publicar esta cifra").clic()
        compose.mainClock.advanceTimeBy(300)

        assertTrue("debía registrar el intento correcto", llamadas.isNotEmpty())
        compose.onNodeWithText("Continuar").assertExists()
    }
}
