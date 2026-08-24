package pe.appmobile.numeropolis.domain.engine

/**
 * Resuelve pagos y vuelto en soles peruanos. Todos los montos se manejan
 * en céntimos (Int) para no arrastrar errores de coma flotante.
 */
object MotorMonedas {

    /** Denominaciones reales de soles, en céntimos. */
    val DENOMINACIONES_CENTIMOS = listOf(10, 20, 50, 100, 200, 500, 1000, 2000, 5000, 10000)

    class PagoInsuficienteException(val faltanCentimos: Int) : Exception()

    /** Vuelto = pago - precio. Lanza [PagoInsuficienteException] si el pago no alcanza. */
    fun calcularVuelto(precioCentimos: Int, pagoCentimos: Int): Int {
        val vuelto = pagoCentimos - precioCentimos
        if (vuelto < 0) throw PagoInsuficienteException(-vuelto)
        return vuelto
    }

    /**
     * Descompone un monto en la menor cantidad de monedas/billetes posibles
     * a partir de las denominaciones disponibles (algoritmo goloso).
     * Devuelve null si no es posible formar el monto exacto.
     */
    fun descomponerEnMonedas(montoCentimos: Int, disponibles: List<Int> = DENOMINACIONES_CENTIMOS): List<Int>? {
        if (montoCentimos == 0) return emptyList()
        if (montoCentimos < 0) return null

        var restante = montoCentimos
        val resultado = mutableListOf<Int>()
        val ordenadas = disponibles.sortedDescending()

        for (denominacion in ordenadas) {
            while (restante >= denominacion) {
                resultado.add(denominacion)
                restante -= denominacion
            }
        }
        return if (restante == 0) resultado else null
    }

    /** ¿La suma de las monedas elegidas coincide exactamente con el objetivo? */
    fun validarCombinacion(monedasElegidasCentimos: List<Int>, montoObjetivoCentimos: Int): Boolean {
        return monedasElegidasCentimos.sum() == montoObjetivoCentimos
    }

    /** ¿La combinación usa la menor cantidad de piezas posible para ese monto? */
    fun esVueltoOptimo(monedasElegidas: List<Int>, montoCentimos: Int): Boolean {
        if (!validarCombinacion(monedasElegidas, montoCentimos)) return false
        val optimo = descomponerEnMonedas(montoCentimos) ?: return false
        return monedasElegidas.size == optimo.size
    }
}
