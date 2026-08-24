package pe.appmobile.numeropolis.domain.engine

import pe.appmobile.numeropolis.domain.model.Hora

/** Horas, duraciones y horarios de buses (El Paradero). */
object MotorTiempo {

    /** Suma minutos a una hora, cruzando la medianoche si hace falta. */
    fun sumarMinutos(hora: Hora, minutos: Int): Hora {
        return Hora.desdeMinutos(hora.minutosDesdeMedianoche + minutos)
    }

    /** Minutos entre [inicio] y [fin]. Si [fin] es "antes" que [inicio], asume que cruzó la medianoche. */
    fun diferenciaMinutos(inicio: Hora, fin: Hora): Int {
        val diferencia = fin.minutosDesdeMedianoche - inicio.minutosDesdeMedianoche
        return if (diferencia >= 0) diferencia else diferencia + 1440
    }

    /** ¿[horaConsulta] cae dentro de [inicio, fin] (inclusive)? */
    fun estaEnRango(horaConsulta: Hora, inicio: Hora, fin: Hora): Boolean {
        return horaConsulta in inicio..fin
    }

    /** El primer horario de la lista que sale después (o exactamente) de [horaActual]. Null si ya no hay buses. */
    fun proximoBusDespuesDe(horaActual: Hora, horarios: List<Hora>): Hora? {
        return horarios.filter { it >= horaActual }.minOrNull()
    }
}
