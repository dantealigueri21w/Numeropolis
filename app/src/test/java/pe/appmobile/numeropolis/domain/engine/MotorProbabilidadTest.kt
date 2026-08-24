package pe.appmobile.numeropolis.domain.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MotorProbabilidadTest {

    @Test
    fun `compararPrediccion acierto`() {
        assertTrue(MotorProbabilidad.compararPrediccion("rojo", "rojo"))
    }

    @Test
    fun `compararPrediccion fallo`() {
        assertFalse(MotorProbabilidad.compararPrediccion("rojo", "azul"))
    }

    @Test
    fun `calcularFrecuencia con historial vacio es cero`() {
        assertEquals(0.0, MotorProbabilidad.calcularFrecuencia(emptyList(), "rojo"), 0.001)
    }

    @Test
    fun `calcularFrecuencia calcula la proporcion correcta`() {
        val historial = listOf("rojo", "azul", "rojo", "rojo")
        assertEquals(0.75, MotorProbabilidad.calcularFrecuencia(historial, "rojo"), 0.001)
    }

    @Test
    fun `opcionMasFrecuente encuentra la mayoria`() {
        val historial = listOf("rojo", "azul", "rojo", "verde", "rojo")
        assertEquals("rojo", MotorProbabilidad.opcionMasFrecuente(historial))
    }

    @Test
    fun `opcionMasFrecuente con historial vacio es null`() {
        assertNull(MotorProbabilidad.opcionMasFrecuente(emptyList()))
    }
}
