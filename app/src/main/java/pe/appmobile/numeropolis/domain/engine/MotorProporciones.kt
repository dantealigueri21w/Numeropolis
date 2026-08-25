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

    /**
     * ¿La cantidad que propuso el niño es exactamente la esperada?
     *
     * Antes aceptaba cualquier valor dentro de un 5% — eso significaba que
     * una respuesta incorrecta podía marcarse como correcta. El margen aquí
     * (1e-9) no es pedagógico ni una necesidad demostrada hoy: los pasos de
     * 0.25 que usa La Panadería son potencias de dos exactas en binario, así
     * que `base + pasos * 0.25` nunca tiene ruido real de punto flotante para
     * los datos actuales. El epsilon es un seguro defensivo por si en el
     * futuro el paso deja de ser una potencia de dos limpia, o la cantidad
     * esperada se deriva por una división que sí puede dejar residuo binario.
     */
    fun validarAjuste(cantidadPropuesta: Double, cantidadEsperada: Double): Boolean {
        return abs(cantidadPropuesta - cantidadEsperada) < 1e-9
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
