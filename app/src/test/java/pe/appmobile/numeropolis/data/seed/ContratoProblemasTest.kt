package pe.appmobile.numeropolis.data.seed

import pe.appmobile.numeropolis.data.local.CodecParametros
import pe.appmobile.numeropolis.data.local.CodecParametros.double
import pe.appmobile.numeropolis.data.local.CodecParametros.int
import pe.appmobile.numeropolis.data.local.CodecParametros.texto
import pe.appmobile.numeropolis.domain.engine.MotorGeometria
import pe.appmobile.numeropolis.domain.engine.MotorMonedas
import pe.appmobile.numeropolis.domain.engine.MotorProporciones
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
    fun `cada problema de Panaderia es alcanzable con pasos de 0,25 desde su base, dentro del rango que el nino puede mover`() {
        SemillaProblemas.problemas.filter { it.barrioId == "panaderia" }.forEach { problema ->
            val base = CodecParametros.decodificar(problema.parametros).double("cantidadBase")
            val esperado = CodecParametros.decodificar(problema.respuesta).double("cantidad")

            // Mejor propuesta posible con el contador de +/- 0.25: el mismo
            // calculo que hace PanaderiaScreen.kt (val propuesta = base + pasos * 0.25),
            // no un proxy sobre el conteo de pasos.
            val pasos = Math.round((esperado - base) / 0.25)
            val propuesta = base + pasos * 0.25

            assertTrue(
                "El problema '${problema.enunciado}' pide $esperado desde una base de $base: " +
                    "la mejor propuesta alcanzable con pasos de 0.25 es $propuesta, y " +
                    "MotorProporciones.validarAjuste no la acepta como igual a $esperado",
                MotorProporciones.validarAjuste(propuesta, esperado)
            )
            assertTrue(
                "El problema '${problema.enunciado}' necesita $pasos pasos de 0.25, pero " +
                    "PanaderiaScreen solo deja bajar el contador hasta -20",
                pasos >= -20
            )
        }
    }

    @Test
    fun `cada perimetro pedido en La Obra es alcanzable con un rectangulo de lados enteros`() {
        SemillaProblemas.problemas.filter { it.barrioId == "obra" }
            .filter { CodecParametros.decodificar(it.parametros).texto("tipo") == "perimetro" }
            .forEach { problema ->
                val valorObjetivo = CodecParametros.decodificar(problema.respuesta).int("valor")

                // Candidato mas simple: largo = 1 (el minimo con el que arranca
                // ObraScreen) y ancho ajustado para intentar llegar al perimetro
                // pedido. calcularPerimetro = 2 * (largo + ancho) siempre da par,
                // asi que cualquier valorObjetivo impar es inalcanzable de raiz.
                val anchoCandidato = valorObjetivo / 2 - 1
                val alcanzable = anchoCandidato >= 1 &&
                    MotorGeometria.cumpleMedidaObjetivo(
                        largoColocado = 1,
                        anchoColocado = anchoCandidato,
                        perimetroObjetivo = valorObjetivo
                    )

                assertTrue(
                    "El problema '${problema.enunciado}' pide un perimetro de $valorObjetivo, pero " +
                        "ningun rectangulo de lados enteros >= 1 (via MotorGeometria.cumpleMedidaObjetivo) " +
                        "lo alcanza: no seria alcanzable en ObraScreen",
                    alcanzable
                )
            }
    }

    @Test
    fun `cada vuelto pedido en El Mercado se puede formar con las denominaciones reales de moneda`() {
        SemillaProblemas.problemas.filter { it.barrioId == "mercado" }.forEach { problema ->
            val vuelto = CodecParametros.decodificar(problema.respuesta).int("vuelto")
            val formable = MotorMonedas.descomponerEnMonedas(vuelto) != null
            assertTrue(
                "El problema '${problema.enunciado}' pide un vuelto de $vuelto centimos que " +
                    "MotorMonedas.descomponerEnMonedas no puede formar con las denominaciones reales " +
                    "(todas multiplos de 10 centimos): el nino nunca podria armarlo tocando monedas",
                formable
            )
        }
    }

    @Test
    fun `cada reparto pedido en El Almacen se puede hacer sin que sobre ninguna caja`() {
        SemillaProblemas.problemas.filter { it.barrioId == "almacen" }.forEach { problema ->
            val d = CodecParametros.decodificar(problema.parametros)
            val total = d.int("total")
            val grupos = d.int("grupos")
            val esperado = CodecParametros.decodificar(problema.respuesta).int("resultado")

            val reparto = MotorProporciones.repartirSinSobrante(total, grupos)

            assertTrue(
                "El problema '${problema.enunciado}' reparte $total cajas entre $grupos camiones, " +
                    "que MotorProporciones.repartirSinSobrante no puede hacer sin que sobre ninguna: " +
                    "el nino nunca podria terminar el reparto tocando cajas",
                reparto != null
            )
            assertEquals(esperado, reparto?.first())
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
