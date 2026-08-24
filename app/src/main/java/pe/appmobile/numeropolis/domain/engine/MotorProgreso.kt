package pe.appmobile.numeropolis.domain.engine

import pe.appmobile.numeropolis.domain.model.EstadoJugador
import pe.appmobile.numeropolis.domain.model.Insignia
import java.time.LocalDate
import java.time.temporal.ChronoUnit

/** Desbloqueos de barrio, insignias y racha diaria. Es el motor que ata a los otros seis entre sí. */
object MotorProgreso {

    private const val BARRIOS_PARA_ABRIR_RADIO = 4

    /**
     * ¿Está desbloqueado [barrioId]? [prerequisitos] mapea cada barrio a la lista de
     * barrios que hay que haber completado antes. Un barrio sin entrada en el mapa
     * está abierto desde el principio.
     */
    fun barrioDesbloqueado(
        barrioId: String,
        barriosCompletados: Set<String>,
        prerequisitos: Map<String, List<String>>
    ): Boolean {
        val requeridos = prerequisitos[barrioId] ?: return true
        return barriosCompletados.containsAll(requeridos)
    }

    /** La Radio Municipal se abre al completar al menos 4 barrios, no por prerequisito directo. */
    fun radioDesbloqueada(barriosCompletados: Set<String>): Boolean {
        return barriosCompletados.size >= BARRIOS_PARA_ABRIR_RADIO
    }

    /** Evalúa las 10 condiciones reales contra el estado actual del jugador. */
    fun calcularInsigniasGanadas(estado: EstadoJugador): Set<Insignia> {
        val ganadas = mutableSetOf<Insignia>()

        if (estado.problemasResueltosTotal >= 1) ganadas += Insignia.PRIMER_VECINO
        if (estado.pagosExactosSeguidos >= 5) ganadas += Insignia.VUELTO_EXACTO
        if (estado.problemasSinPistaSeguidos >= 3) ganadas += Insignia.BUEN_OJO
        if (Insignia.BARRIO_PANADERIA in estado.barriosCompletados) ganadas += Insignia.MANOS_DE_MASA
        if (Insignia.BARRIO_OBRA in estado.barriosCompletados) ganadas += Insignia.A_PLOMO
        if (Insignia.BARRIO_PARADERO in estado.barriosCompletados) ganadas += Insignia.PUNTUAL
        if (estado.prediccionesAcertadasFeria >= 5) ganadas += Insignia.CORAZONADA
        if (Insignia.BARRIO_ALMACEN in estado.barriosCompletados) ganadas += Insignia.BIEN_REPARTIDO
        if (Insignia.BARRIO_PLAZA in estado.barriosCompletados) ganadas += Insignia.SIMETRIA
        if (estado.graficosPublicadosRadio >= 1) ganadas += Insignia.VOZ_DE_LA_CIUDAD

        return ganadas
    }

    /**
     * Actualiza la racha de días jugados. Si ya se jugó hoy, se mantiene igual.
     * Si se jugó ayer, sube en uno. Si hay un salto de más de un día (o es la
     * primera vez), la racha se reinicia en 1.
     */
    fun actualizarRacha(rachaActual: Int, ultimaFechaJuego: LocalDate?, fechaHoy: LocalDate): Int {
        if (ultimaFechaJuego == null) return 1
        val diasTranscurridos = ChronoUnit.DAYS.between(ultimaFechaJuego, fechaHoy)
        return when {
            diasTranscurridos == 0L -> rachaActual
            diasTranscurridos == 1L -> rachaActual + 1
            else -> 1
        }
    }
}
