package pe.appmobile.numeropolis.domain.engine

import pe.appmobile.numeropolis.domain.model.DatoBarrio

/**
 * Calcula los agregados reales que La Radio Municipal grafica: nunca datos
 * inventados, siempre derivados de lo que el jugador hizo en Room.
 */
object MotorEstadistica {

    fun totalProblemasResueltos(datos: List<DatoBarrio>): Int {
        return datos.sumOf { it.problemasResueltos }
    }

    fun calcularPromedioAciertos(datos: List<DatoBarrio>): Double {
        if (datos.isEmpty()) return 0.0
        val totalResueltos = totalProblemasResueltos(datos)
        if (totalResueltos == 0) return 0.0
        val totalAciertos = datos.sumOf { it.aciertosPrimerIntento }
        return totalAciertos.toDouble() / totalResueltos
    }

    /** El barrio donde más problemas resolvió. Null si no hay datos. */
    fun barrioConMasProgreso(datos: List<DatoBarrio>): DatoBarrio? {
        return datos.maxByOrNull { it.problemasResueltos }
    }

    /** Pares (barrio, problemas resueltos) listos para dibujar como barras. */
    fun generarDatosGrafico(datos: List<DatoBarrio>): List<Pair<String, Int>> {
        return datos.map { it.barrioId to it.problemasResueltos }
    }
}
