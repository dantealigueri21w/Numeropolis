package pe.appmobile.numeropolis.domain.engine

import pe.appmobile.numeropolis.domain.model.EstadoJugador
import pe.appmobile.numeropolis.domain.model.Insignia
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class MotorProgresoTest {

    private val prerequisitos = mapOf(
        "obra" to listOf("mercado"),
        "plaza" to listOf("obra")
    )

    @Test
    fun `barrio sin prerequisito esta desbloqueado desde el inicio`() {
        assertTrue(MotorProgreso.barrioDesbloqueado("mercado", emptySet(), prerequisitos))
    }

    @Test
    fun `barrio con prerequisito no cumplido esta bloqueado`() {
        assertFalse(MotorProgreso.barrioDesbloqueado("obra", emptySet(), prerequisitos))
    }

    @Test
    fun `barrio con prerequisito cumplido esta desbloqueado`() {
        assertTrue(MotorProgreso.barrioDesbloqueado("obra", setOf("mercado"), prerequisitos))
    }

    @Test
    fun `radioDesbloqueada es falsa con menos de 4 barrios`() {
        assertFalse(MotorProgreso.radioDesbloqueada(setOf("mercado", "panaderia", "obra")))
    }

    @Test
    fun `radioDesbloqueada es verdadera con 4 barrios o mas`() {
        assertTrue(MotorProgreso.radioDesbloqueada(setOf("mercado", "panaderia", "obra", "paradero")))
    }

    @Test
    fun `calcularInsigniasGanadas detecta primer vecino`() {
        val estado = EstadoJugador(problemasResueltosTotal = 1)
        assertTrue(Insignia.PRIMER_VECINO in MotorProgreso.calcularInsigniasGanadas(estado))
    }

    @Test
    fun `calcularInsigniasGanadas no otorga nada sin cumplir condiciones`() {
        val estado = EstadoJugador()
        assertEquals(emptySet<Insignia>(), MotorProgreso.calcularInsigniasGanadas(estado))
    }

    @Test
    fun `calcularInsigniasGanadas detecta insignia de barrio completado`() {
        val estado = EstadoJugador(barriosCompletados = setOf(Insignia.BARRIO_OBRA))
        assertTrue(Insignia.A_PLOMO in MotorProgreso.calcularInsigniasGanadas(estado))
    }

    @Test
    fun `actualizarRacha primera vez es uno`() {
        assertEquals(1, MotorProgreso.actualizarRacha(0, null, LocalDate.of(2026, 8, 24)))
    }

    @Test
    fun `actualizarRacha el mismo dia se mantiene`() {
        val hoy = LocalDate.of(2026, 8, 24)
        assertEquals(3, MotorProgreso.actualizarRacha(3, hoy, hoy))
    }

    @Test
    fun `actualizarRacha al dia siguiente sube en uno`() {
        val ayer = LocalDate.of(2026, 8, 23)
        val hoy = LocalDate.of(2026, 8, 24)
        assertEquals(4, MotorProgreso.actualizarRacha(3, ayer, hoy))
    }

    @Test
    fun `actualizarRacha con un salto de dias se reinicia`() {
        val hace3dias = LocalDate.of(2026, 8, 21)
        val hoy = LocalDate.of(2026, 8, 24)
        assertEquals(1, MotorProgreso.actualizarRacha(5, hace3dias, hoy))
    }
}
