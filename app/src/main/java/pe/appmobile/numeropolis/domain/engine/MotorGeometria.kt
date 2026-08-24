package pe.appmobile.numeropolis.domain.engine

/**
 * Perímetro, área y patrones. Sirve a La Obra (construir con una medida objetivo)
 * y a La Plaza (simetría y continuación de patrones con baldosas).
 */
object MotorGeometria {

    fun calcularPerimetro(largo: Int, ancho: Int): Int = 2 * (largo + ancho)

    fun calcularArea(largo: Int, ancho: Int): Int = largo * ancho

    /**
     * ¿Lo que el niño colocó (largo × ancho) cumple el objetivo pedido?
     * Se puede pedir perímetro, área, o ambos a la vez.
     */
    fun cumpleMedidaObjetivo(
        largoColocado: Int,
        anchoColocado: Int,
        perimetroObjetivo: Int? = null,
        areaObjetivo: Int? = null
    ): Boolean {
        val cumplePerimetro = perimetroObjetivo == null ||
            calcularPerimetro(largoColocado, anchoColocado) == perimetroObjetivo
        val cumpleArea = areaObjetivo == null ||
            calcularArea(largoColocado, anchoColocado) == areaObjetivo
        return cumplePerimetro && cumpleArea
    }

    /** ¿El patrón (filas de baldosas true/false) es simétrico de izquierda a derecha? */
    fun esSimetricoHorizontal(patron: List<List<Boolean>>): Boolean {
        return patron.all { fila -> fila == fila.reversed() }
    }

    /** ¿El patrón es simétrico de arriba a abajo? */
    fun esSimetricoVertical(patron: List<List<Boolean>>): Boolean {
        return patron == patron.reversed()
    }

    /**
     * Detecta una secuencia aritmética (diferencia constante) y predice el siguiente valor.
     * Devuelve null si la secuencia tiene menos de 3 elementos o no es aritmética.
     */
    fun siguientePatron(secuencia: List<Int>): Int? {
        if (secuencia.size < 3) return null
        val diferencia = secuencia[1] - secuencia[0]
        for (i in 2 until secuencia.size) {
            if (secuencia[i] - secuencia[i - 1] != diferencia) return null
        }
        return secuencia.last() + diferencia
    }
}
