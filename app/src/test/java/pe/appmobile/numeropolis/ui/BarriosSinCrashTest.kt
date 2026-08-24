package pe.appmobile.numeropolis.ui

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import pe.appmobile.numeropolis.data.local.CodecParametros
import pe.appmobile.numeropolis.data.local.entity.ProblemaEntity
import pe.appmobile.numeropolis.ui.screens.almacen.AlmacenScreen
import pe.appmobile.numeropolis.ui.screens.mercado.MercadoScreen

/**
 * PantallaBarrio hace scroll (Column.verticalScroll) para que el botón de
 * acción nunca quede fuera de pantalla. Compose no permite anidar un
 * LazyVerticalGrid/LazyColumn dentro de otro contenedor que ya hace scroll
 * en el mismo eje: lanza IllegalStateException al medir la pantalla, apenas
 * se entra al barrio. Este test reproduce exactamente eso — antes de
 * arreglarlo, debe fallar en rojo con esa excepción.
 */
@RunWith(RobolectricTestRunner::class)
class BarriosSinCrashTest {

    @get:Rule
    val compose = createComposeRule()

    private fun p(vararg pares: Pair<String, String>) = CodecParametros.codificar(pares.toMap())

    @Test
    fun `entrar a El Mercado no revienta la app`() {
        val problema = ProblemaEntity(
            barrioId = "mercado",
            dificultad = "FACIL",
            enunciado = "Pagaron S/ 5.00 por algo de S/ 3.50. ¿Cuánto es el vuelto?",
            parametros = p("precio" to "350", "pago" to "500"),
            respuesta = p("vuelto" to "150")
        )

        compose.setContent {
            MercadoScreen(
                problemas = listOf(problema),
                onRegistrarIntento = { _, _, _ -> emptySet() },
                onVolver = {},
                onInsigniaGanada = {}
            )
        }

        compose.onNodeWithText("El Mercado").assertExists()
    }

    @Test
    fun `entrar a El Almacen no revienta la app`() {
        val problema = ProblemaEntity(
            barrioId = "almacen",
            dificultad = "FACIL",
            enunciado = "Hay 12 cajas y 3 camiones. Reparte las cajas en partes iguales.",
            parametros = p("total" to "12", "grupos" to "3"),
            respuesta = p("resultado" to "4")
        )

        compose.setContent {
            AlmacenScreen(
                problemas = listOf(problema),
                onRegistrarIntento = { _, _, _ -> emptySet() },
                onVolver = {},
                onInsigniaGanada = {}
            )
        }

        compose.onNodeWithText("El Almacén").assertExists()
    }
}
