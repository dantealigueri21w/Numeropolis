package pe.appmobile.numeropolis.domain.engine

import pe.appmobile.numeropolis.domain.model.Hora
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MotorTiempoTest {

    @Test
    fun `sumarMinutos sin cruzar la hora`() {
        assertEquals(Hora(9, 45), MotorTiempo.sumarMinutos(Hora(9, 15), 30))
    }

    @Test
    fun `sumarMinutos cruzando la medianoche`() {
        assertEquals(Hora(0, 10), MotorTiempo.sumarMinutos(Hora(23, 50), 20))
    }

    @Test
    fun `diferenciaMinutos en el mismo dia`() {
        assertEquals(45, MotorTiempo.diferenciaMinutos(Hora(8, 0), Hora(8, 45)))
    }

    @Test
    fun `diferenciaMinutos cruzando la medianoche`() {
        assertEquals(30, MotorTiempo.diferenciaMinutos(Hora(23, 45), Hora(0, 15)))
    }

    @Test
    fun `estaEnRango dentro del intervalo`() {
        assertTrue(MotorTiempo.estaEnRango(Hora(10, 0), Hora(9, 0), Hora(11, 0)))
    }

    @Test
    fun `proximoBusDespuesDe encuentra el mas cercano`() {
        val horarios = listOf(Hora(7, 0), Hora(7, 30), Hora(8, 0))
        assertEquals(Hora(7, 30), MotorTiempo.proximoBusDespuesDe(Hora(7, 5), horarios))
    }

    @Test
    fun `proximoBusDespuesDe devuelve null si ya no hay buses`() {
        val horarios = listOf(Hora(7, 0), Hora(7, 30))
        assertNull(MotorTiempo.proximoBusDespuesDe(Hora(8, 0), horarios))
    }
}
