package pe.appmobile.numeropolis.data.seed

import pe.appmobile.numeropolis.data.local.CodecParametros
import pe.appmobile.numeropolis.data.local.CodecParametros.decodificar
import pe.appmobile.numeropolis.data.local.CodecParametros.double
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * El contrato entre la semilla y las pantallas.
 *
 * Cada barrio lee unas claves concretas de [pe.appmobile.numeropolis.data.local.entity.ProblemaEntity.parametros].
 * Si un problema no las trae, la pantalla revienta al abrirlo, porque el codec
 * usa `getValue` y eso lanza excepción con una clave ausente.
 *
 * Estos tests existen porque exactamente eso pasó: tres problemas de La Feria
 * se sembraron con un esquema distinto al que la pantalla esperaba, y la app
 * se cerraba al llegar al cuarto reto. Los 73 tests que había entonces pasaban
 * todos, porque ninguno cruzaba la frontera entre los datos y la interfaz.
 */
class ContratoProblemasTest {

    /** Claves que la pantalla de cada barrio necesita sí o sí en `parametros`. */
    private val clavesDeParametros = mapOf(
        "mercado" to setOf("precio", "pago"),
        "panaderia" to setOf("cantidadBase", "personasBase", "personasObjetivo"),
        "obra" to setOf("largo", "ancho", "tipo"),
        "paradero" to setOf("h", "m", "minutos"),
        "feria" to setOf("opcionA", "cantidadA", "opcionB", "cantidadB"),
        "almacen" to setOf("total", "grupos"),
        "plaza" to setOf("secuencia"),
        "radio" to setOf("tipo")
    )

    /** Claves que cada barrio necesita en `respuesta`. */
    private val clavesDeRespuesta = mapOf(
        "mercado" to setOf("vuelto"),
        "panaderia" to setOf("cantidad"),
        "obra" to setOf("valor"),
        "paradero" to setOf("h", "m"),
        "feria" to setOf("resultado"),
        "almacen" to setOf("resultado"),
        "plaza" to setOf("resultado"),
        "radio" to setOf("tipo")
    )

    @Test
    fun `todo problema trae las claves de parametros que su pantalla espera`() {
        val fallos = mutableListOf<String>()

        SemillaProblemas.problemas.forEach { problema ->
            val requeridas = clavesDeParametros[problema.barrioId]
                ?: error("Barrio sin contrato declarado: ${problema.barrioId}")
            val presentes = CodecParametros.decodificar(problema.parametros).keys
            val faltantes = requeridas - presentes

            if (faltantes.isNotEmpty()) {
                fallos += "[${problema.barrioId}] faltan $faltantes en: \"${problema.enunciado.take(50)}...\""
            }
        }

        assertTrue(
            "Problemas que harían crashear su pantalla:\n" + fallos.joinToString("\n"),
            fallos.isEmpty()
        )
    }

    @Test
    fun `todo problema trae las claves de respuesta que su pantalla espera`() {
        val fallos = mutableListOf<String>()

        SemillaProblemas.problemas.forEach { problema ->
            val requeridas = clavesDeRespuesta[problema.barrioId]
                ?: error("Barrio sin contrato declarado: ${problema.barrioId}")
            val presentes = CodecParametros.decodificar(problema.respuesta).keys
            val faltantes = requeridas - presentes

            if (faltantes.isNotEmpty()) {
                fallos += "[${problema.barrioId}] faltan $faltantes en la respuesta de: \"${problema.enunciado.take(50)}...\""
            }
        }

        assertTrue(
            "Problemas sin la respuesta que su pantalla lee:\n" + fallos.joinToString("\n"),
            fallos.isEmpty()
        )
    }

    @Test
    fun `en La Feria, la respuesta esperada siempre es una opcion que el nino puede elegir`() {
        val fallos = mutableListOf<String>()

        SemillaProblemas.problemas.filter { it.barrioId == "feria" }.forEach { problema ->
            val parametros = CodecParametros.decodificar(problema.parametros)
            val esperado = CodecParametros.decodificar(problema.respuesta)["resultado"]
            val elegibles = setOf(parametros["opcionA"], parametros["opcionB"], "empate")

            if (esperado !in elegibles) {
                fallos += "\"$esperado\" no está entre lo que se puede tocar ($elegibles) en: \"${problema.enunciado.take(50)}...\""
            }
        }

        assertTrue(
            "Retos imposibles de resolver — la respuesta no es tocable:\n" + fallos.joinToString("\n"),
            fallos.isEmpty()
        )
    }

    @Test
    fun `los valores numericos de los parametros se pueden convertir sin reventar`() {
        val clavesNumericas = setOf(
            "precio", "pago", "cantidadA", "cantidadB", "largo", "ancho",
            "h", "m", "minutos", "total", "grupos", "personasBase", "personasObjetivo"
        )
        val fallos = mutableListOf<String>()

        SemillaProblemas.problemas.forEach { problema ->
            CodecParametros.decodificar(problema.parametros)
                .filterKeys { it in clavesNumericas }
                .forEach { (clave, valor) ->
                    if (valor.toIntOrNull() == null) {
                        fallos += "[${problema.barrioId}] $clave=\"$valor\" no es un número entero"
                    }
                }
        }

        assertTrue(fallos.joinToString("\n"), fallos.isEmpty())
    }

    @Test
    fun `hay exactamente 48 problemas, 6 por cada uno de los 8 barrios`() {
        assertEquals(48, SemillaProblemas.problemas.size)
        clavesDeParametros.keys.forEach { barrio ->
            assertEquals(
                "El barrio $barrio no tiene 6 problemas",
                6,
                SemillaProblemas.problemas.count { it.barrioId == barrio }
            )
        }
    }

    @Test
    fun `cada barrio tiene 2 problemas faciles, 2 medios y 2 dificiles`() {
        clavesDeParametros.keys.forEach { barrio ->
            val delBarrio = SemillaProblemas.problemas.filter { it.barrioId == barrio }
            assertEquals("$barrio: dificultad FACIL", 2, delBarrio.count { it.dificultad == "FACIL" })
            assertEquals("$barrio: dificultad MEDIO", 2, delBarrio.count { it.dificultad == "MEDIO" })
            assertEquals("$barrio: dificultad DIFICIL", 2, delBarrio.count { it.dificultad == "DIFICIL" })
        }
    }

    @Test
    fun `todo enunciado esta escrito y no esta vacio`() {
        SemillaProblemas.problemas.forEach { problema ->
            assertTrue(
                "Enunciado vacío en el barrio ${problema.barrioId}",
                problema.enunciado.length > 15
            )
        }
    }

    @Test
    fun `cada problema de Panaderia es alcanzable con pasos de 0,25 desde su base`() {
        SemillaProblemas.problemas.filter { it.barrioId == "panaderia" }.forEach { problema ->
            val base = decodificar(problema.parametros).double("cantidadBase")
            val esperado = decodificar(problema.respuesta).double("cantidad")
            val pasos = (esperado - base) / 0.25
            val pasosRedondeados = Math.round(pasos)
            val error = kotlin.math.abs(pasos - pasosRedondeados)
            assertTrue(
                "El problema '${problema.enunciado}' pide $esperado desde una base de $base, " +
                    "que no es alcanzable con pasos de 0.25 (pasos calculados: $pasos)",
                error < 0.001
            )
        }
    }

    @Test
    fun `cada barrio de la semilla tiene su vecino, para que el album se pueda completar`() {
        val barriosConProblemas = SemillaProblemas.problemas.map { it.barrioId }.toSet()
        val barriosConVecino = SemillaVecinos.vecinos.map { it.barrioId }.toSet()

        assertTrue(
            "Barrios sin vecino asignado: ${barriosConProblemas - barriosConVecino}",
            barriosConProblemas.all { it in barriosConVecino }
        )
    }
}
