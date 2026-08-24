package pe.appmobile.numeropolis.domain.engine

import pe.appmobile.numeropolis.domain.model.Ingrediente
import kotlin.math.abs

/**
 * Escala recetas (La Panadería) y reparte cantidades en grupos iguales (El Almacén).
 * Ambos son razonamiento proporcional: multiplicar/dividir una cantidad real.
 */
object MotorProporciones {

    /** Escala cada ingrediente de [personasBase] a [personasObjetivo] personas. */
    fun escalarReceta(
        ingredientes: List<Ingrediente>,
        personasBase: Int,
        personasObjetivo: Int
    ): List<Ingrediente> {
        require(personasBase > 0) { "personasBase debe ser mayor que cero" }
        val factor = personasObjetivo.toDouble() / personasBase.toDouble()
        return ingredientes.map { it.copy(cantidad = it.cantidad * factor) }
    }

    /** ¿La cantidad que propuso el niño está dentro de la tolerancia de la esperada? */
    fun validarAjuste(cantidadPropuesta: Double, cantidadEsperada: Double, tolerancia: Double = 0.05): Boolean {
        if (cantidadEsperada == 0.0) return abs(cantidadPropuesta) <= tolerancia
        val errorRelativo = abs(cantidadPropuesta - cantidadEsperada) / abs(cantidadEsperada)
        return errorRelativo <= tolerancia
    }

    /** Agrupa cajas en filas completas de [cajasPorFila]: (filas completas, cajas sobrantes). */
    fun agruparEnFilas(totalCajas: Int, cajasPorFila: Int): Pair<Int, Int> {
        require(cajasPorFila > 0) { "cajasPorFila debe ser mayor que cero" }
        return Pair(totalCajas / cajasPorFila, totalCajas % cajasPorFila)
    }

    /**
     * Reparte [totalCajas] entre [numCamiones] en partes exactamente iguales.
     * Devuelve null si no se puede repartir sin que sobre ninguna caja.
     */
    fun repartirSinSobrante(totalCajas: Int, numCamiones: Int): List<Int>? {
        require(numCamiones > 0) { "numCamiones debe ser mayor que cero" }
        if (totalCajas % numCamiones != 0) return null
        val porCamion = totalCajas / numCamiones
        return List(numCamiones) { porCamion }
    }
}
