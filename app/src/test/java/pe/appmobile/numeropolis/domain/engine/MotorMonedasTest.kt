package pe.appmobile.numeropolis.domain.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MotorMonedasTest {

    @Test
    fun `calcularVuelto con pago exacto devuelve cero`() {
        assertEquals(0, MotorMonedas.calcularVuelto(precioCentimos = 350, pagoCentimos = 350))
    }

    @Test
    fun `calcularVuelto con pago mayor devuelve la diferencia`() {
        assertEquals(150, MotorMonedas.calcularVuelto(precioCentimos = 350, pagoCentimos = 500))
    }

    @Test(expected = MotorMonedas.PagoInsuficienteException::class)
    fun `calcularVuelto con pago insuficiente lanza excepcion`() {
        MotorMonedas.calcularVuelto(precioCentimos = 500, pagoCentimos = 300)
    }

    @Test
    fun `calcularVuelto reporta cuanto falta cuando el pago no alcanza`() {
        try {
            MotorMonedas.calcularVuelto(precioCentimos = 500, pagoCentimos = 300)
        } catch (e: MotorMonedas.PagoInsuficienteException) {
            assertEquals(200, e.faltanCentimos)
        }
    }

    @Test
    fun `descomponerEnMonedas con una sola moneda exacta`() {
        assertEquals(listOf(500), MotorMonedas.descomponerEnMonedas(500))
    }

    @Test
    fun `descomponerEnMonedas combina varias denominaciones`() {
        // 3.70 soles = 370 centimos -> 2(200) + 1(100) + 1(50) + 1(20)
        val resultado = MotorMonedas.descomponerEnMonedas(370)
        assertEquals(listOf(200, 100, 50, 20), resultado)
    }

    @Test
    fun `descomponerEnMonedas con monto imposible devuelve null`() {
        // 5 centimos no se puede formar: la denominacion minima es 10
        assertNull(MotorMonedas.descomponerEnMonedas(5))
    }

    @Test
    fun `descomponerEnMonedas con monto cero devuelve lista vacia`() {
        assertEquals(emptyList<Int>(), MotorMonedas.descomponerEnMonedas(0))
    }

    @Test
    fun `validarCombinacion correcta`() {
        assertTrue(MotorMonedas.validarCombinacion(listOf(200, 100, 50), 350))
    }

    @Test
    fun `validarCombinacion incorrecta`() {
        assertFalse(MotorMonedas.validarCombinacion(listOf(200, 100), 350))
    }

    @Test
    fun `esVueltoOptimo detecta combinacion minima`() {
        assertTrue(MotorMonedas.esVueltoOptimo(listOf(200, 100, 50, 20), 370))
    }

    @Test
    fun `esVueltoOptimo detecta combinacion no minima`() {
        // 370 con puras monedas de 10 suma correcto pero no es optimo
        val monedasDe10 = List(37) { 10 }
        assertFalse(MotorMonedas.esVueltoOptimo(monedasDe10, 370))
    }
}
