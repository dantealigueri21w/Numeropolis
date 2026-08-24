package pe.appmobile.numeropolis.domain.model

/** Una hora del día, en formato 24 horas. */
data class Hora(val h: Int, val m: Int) : Comparable<Hora> {
    init {
        require(h in 0..23) { "La hora debe estar entre 0 y 23" }
        require(m in 0..59) { "Los minutos deben estar entre 0 y 59" }
    }

    val minutosDesdeMedianoche: Int get() = h * 60 + m

    override fun compareTo(other: Hora): Int = minutosDesdeMedianoche.compareTo(other.minutosDesdeMedianoche)

    companion object {
        fun desdeMinutos(minutosTotales: Int): Hora {
            val normalizado = ((minutosTotales % 1440) + 1440) % 1440
            return Hora(normalizado / 60, normalizado % 60)
        }
    }
}
