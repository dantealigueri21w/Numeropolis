package pe.appmobile.numeropolis.data.local

/**
 * Codifica/decodifica los parámetros de un problema en el formato plano
 * "clave:valor|clave:valor". Evita una tabla con columnas casi siempre vacías
 * y evita agregar una dependencia de serialización solo para esto.
 */
object CodecParametros {

    fun codificar(pares: Map<String, String>): String {
        return pares.entries.joinToString("|") { "${it.key}:${it.value}" }
    }

    fun decodificar(texto: String): Map<String, String> {
        if (texto.isBlank()) return emptyMap()
        return texto.split("|").associate { par ->
            val (clave, valor) = par.split(":", limit = 2)
            clave to valor
        }
    }

    fun Map<String, String>.int(clave: String): Int = getValue(clave).toInt()
    fun Map<String, String>.double(clave: String): Double = getValue(clave).toDouble()
    fun Map<String, String>.texto(clave: String): String = getValue(clave)
}
