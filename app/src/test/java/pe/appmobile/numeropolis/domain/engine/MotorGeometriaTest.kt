package pe.appmobile.numeropolis.domain.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MotorGeometriaTest {

    @Test
    fun `calcularPerimetro de un rectangulo`() {
        assertEquals(14, MotorGeometria.calcularPerimetro(largo = 5, ancho = 2))
    }

    @Test
    fun `calcularArea de un rectangulo`() {
        assertEquals(10, MotorGeometria.calcularArea(largo = 5, ancho = 2))
    }

    @Test
    fun `cumpleMedidaObjetivo verdadero cuando el perimetro coincide`() {
        assertTrue(MotorGeometria.cumpleMedidaObjetivo(largoColocado = 4, anchoColocado = 3, perimetroObjetivo = 14))
    }

    @Test
    fun `cumpleMedidaObjetivo falso cuando el area no coincide`() {
        assertFalse(MotorGeometria.cumpleMedidaObjetivo(largoColocado = 4, anchoColocado = 3, areaObjetivo = 20))
    }

    @Test
    fun `esSimetricoHorizontal detecta patron espejado`() {
        val patron = listOf(
            listOf(true, false, true),
            listOf(false, true, false)
        )
        assertTrue(MotorGeometria.esSimetricoHorizontal(patron))
    }

    @Test
    fun `esSimetricoHorizontal detecta patron no espejado`() {
        val patron = listOf(
            listOf(true, false, false),
            listOf(false, true, false)
        )
        assertFalse(MotorGeometria.esSimetricoHorizontal(patron))
    }

    @Test
    fun `siguientePatron predice secuencia aritmetica`() {
        assertEquals(20, MotorGeometria.siguientePatron(listOf(5, 10, 15)))
    }

    @Test
    fun `siguientePatron devuelve null si no es aritmetica`() {
        assertNull(MotorGeometria.siguientePatron(listOf(1, 2, 4)))
    }

    @Test
    fun `siguientePatron devuelve null con muy pocos elementos`() {
        assertNull(MotorGeometria.siguientePatron(listOf(1, 2)))
    }
}
