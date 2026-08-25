package pe.appmobile.numeropolis.domain.engine

import pe.appmobile.numeropolis.domain.model.Ingrediente
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MotorProporcionesTest {

    @Test
    fun `escalarReceta duplica cantidades al duplicar personas`() {
        val base = listOf(Ingrediente("harina", 2.0, "kg"))
        val resultado = MotorProporciones.escalarReceta(base, personasBase = 4, personasObjetivo = 8)
        assertEquals(4.0, resultado.first().cantidad, 0.001)
    }

    @Test
    fun `escalarReceta con relacion no entera calcula el decimal correcto`() {
        val base = listOf(Ingrediente("azucar", 1.0, "kg"))
        val resultado = MotorProporciones.escalarReceta(base, personasBase = 4, personasObjetivo = 6)
        assertEquals(1.5, resultado.first().cantidad, 0.001)
    }

    @Test
    fun `escalarReceta conserva el nombre y unidad de cada ingrediente`() {
        val base = listOf(Ingrediente("sal", 0.5, "cdta"))
        val resultado = MotorProporciones.escalarReceta(base, 4, 4)
        assertEquals("sal", resultado.first().nombre)
        assertEquals("cdta", resultado.first().unidad)
    }

    @Test
    fun `validarAjuste exacto es verdadero`() {
        assertTrue(MotorProporciones.validarAjuste(cantidadPropuesta = 1.5, cantidadEsperada = 1.5))
    }

    @Test
    fun `validarAjuste con una pequeña diferencia real es falso`() {
        assertFalse(MotorProporciones.validarAjuste(cantidadPropuesta = 1.52, cantidadEsperada = 1.5))
    }

    @Test
    fun `validarAjuste lejos del valor esperado es falso`() {
        assertFalse(MotorProporciones.validarAjuste(cantidadPropuesta = 2.0, cantidadEsperada = 1.5))
    }

    @Test
    fun `validarAjuste tolera solo el ruido de punto flotante, no una respuesta distinta`() {
        // 1.25 + 7 pasos de 0.25 = 3.0, pero la suma en punto flotante puede
        // no dar exactamente 3.0 por representacion binaria.
        var propuesta = 1.25
        repeat(7) { propuesta += 0.25 }
        assertTrue(MotorProporciones.validarAjuste(cantidadPropuesta = propuesta, cantidadEsperada = 3.0))
    }

    @Test
    fun `repartirSinSobrante exacto reparte equitativo`() {
        val resultado = MotorProporciones.repartirSinSobrante(totalCajas = 12, numCamiones = 3)
        assertEquals(listOf(4, 4, 4), resultado)
    }

    @Test
    fun `repartirSinSobrante con sobrante devuelve null`() {
        assertNull(MotorProporciones.repartirSinSobrante(totalCajas = 10, numCamiones = 3))
    }

    @Test
    fun `agruparEnFilas calcula filas completas y sobrantes`() {
        val (filas, sobrantes) = MotorProporciones.agruparEnFilas(totalCajas = 17, cajasPorFila = 5)
        assertEquals(3, filas)
        assertEquals(2, sobrantes)
    }
}
