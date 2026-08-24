package pe.appmobile.numeropolis.domain.engine

/** Predicciones y frecuencias de la ruleta de La Feria. */
object MotorProbabilidad {

    fun compararPrediccion(opcionElegida: String, opcionGanadora: String): Boolean {
        return opcionElegida == opcionGanadora
    }

    /** Proporción (0.0 a 1.0) de veces que [opcion] salió en [historial]. */
    fun calcularFrecuencia(historial: List<String>, opcion: String): Double {
        if (historial.isEmpty()) return 0.0
        return historial.count { it == opcion }.toDouble() / historial.size
    }

    /** La opción que más veces salió. Null si el historial está vacío. */
    fun opcionMasFrecuente(historial: List<String>): String? {
        if (historial.isEmpty()) return null
        return historial.groupingBy { it }.eachCount().maxByOrNull { it.value }?.key
    }

    /** Probabilidad teórica de un evento: casos favorables / casos totales. */
    fun probabilidadTeorica(casosFavorables: Int, casosTotales: Int): Double {
        require(casosTotales > 0) { "casosTotales debe ser mayor que cero" }
        require(casosFavorables in 0..casosTotales) { "casosFavorables fuera de rango" }
        return casosFavorables.toDouble() / casosTotales
    }
}
