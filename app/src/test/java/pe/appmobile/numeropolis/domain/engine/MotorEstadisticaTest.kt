package pe.appmobile.numeropolis.domain.engine

import pe.appmobile.numeropolis.domain.model.DatoBarrio
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MotorEstadisticaTest {

    private val datosDeEjemplo = listOf(
        DatoBarrio("mercado", problemasResueltos = 6, aciertosPrimerIntento = 4),
        DatoBarrio("panaderia", problemasResueltos = 3, aciertosPrimerIntento = 3),
        DatoBarrio("obra", problemasResueltos = 0, aciertosPrimerIntento = 0)
    )

    @Test
    fun `totalProblemasResueltos suma todos los barrios`() {
        assertEquals(9, MotorEstadistica.totalProblemasResueltos(datosDeEjemplo))
    }

    @Test
    fun `calcularPromedioAciertos con datos reales`() {
        // 7 aciertos de 9 resueltos
        assertEquals(7.0 / 9.0, MotorEstadistica.calcularPromedioAciertos(datosDeEjemplo), 0.001)
    }

    @Test
    fun `calcularPromedioAciertos con lista vacia es cero`() {
        assertEquals(0.0, MotorEstadistica.calcularPromedioAciertos(emptyList()), 0.001)
    }

    @Test
    fun `barrioConMasProgreso encuentra el correcto`() {
        assertEquals("mercado", MotorEstadistica.barrioConMasProgreso(datosDeEjemplo)?.barrioId)
    }

    @Test
    fun `barrioConMasProgreso con lista vacia es null`() {
        assertNull(MotorEstadistica.barrioConMasProgreso(emptyList()))
    }

    @Test
    fun `generarDatosGrafico mapea barrio a cantidad`() {
        val grafico = MotorEstadistica.generarDatosGrafico(datosDeEjemplo)
        assertEquals("mercado" to 6, grafico[0])
    }
}
