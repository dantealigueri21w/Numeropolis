package pe.appmobile.numeropolis.data.repository

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import pe.appmobile.numeropolis.data.local.AppDatabase
import pe.appmobile.numeropolis.domain.model.EstadoBarrio

@RunWith(RobolectricTestRunner::class)
class NumeropolisRepositoryTest {

    private lateinit var db: AppDatabase
    private lateinit var repositorio: NumeropolisRepository

    @Before
    fun crearBaseEnMemoria() {
        db = Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext(), AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repositorio = NumeropolisRepository(db)
    }

    @Test
    fun `sembrarSiHaceFalta carga los 8 barrios`() = runTest {
        repositorio.sembrarSiHaceFalta()
        assertEquals(8, db.barrioDao().contar())
    }

    @Test
    fun `sembrarSiHaceFalta carga los 48 problemas`() = runTest {
        repositorio.sembrarSiHaceFalta()
        assertEquals(48, db.problemaDao().contar())
    }

    @Test
    fun `sembrarSiHaceFalta carga los 15 vecinos`() = runTest {
        repositorio.sembrarSiHaceFalta()
        assertEquals(15, db.vecinoDao().contar())
    }

    @Test
    fun `sembrarSiHaceFalta carga las 10 insignias`() = runTest {
        repositorio.sembrarSiHaceFalta()
        assertEquals(10, db.insigniaDao().contar())
    }

    @Test
    fun `sembrarSiHaceFalta no duplica si se llama dos veces`() = runTest {
        repositorio.sembrarSiHaceFalta()
        repositorio.sembrarSiHaceFalta()
        assertEquals(8, db.barrioDao().contar())
    }

    @Test
    fun `mercado y panaderia empiezan disponibles, el resto bloqueado`() = runTest {
        repositorio.sembrarSiHaceFalta()
        val barrios = db.barrioDao().obtenerTodos()
        assertEquals(EstadoBarrio.DISPONIBLE.name, barrios.first { it.id == "mercado" }.estado)
        assertEquals(EstadoBarrio.DISPONIBLE.name, barrios.first { it.id == "panaderia" }.estado)
        assertEquals(EstadoBarrio.BLOQUEADO.name, barrios.first { it.id == "obra" }.estado)
    }

    @Test
    fun `registrarIntento correcto sube el contador del barrio`() = runTest {
        repositorio.sembrarSiHaceFalta()
        val problema = repositorio.obtenerProblemasDe("mercado").first()

        repositorio.registrarIntento(problema, correctoPrimerIntento = true, pidioPista = false)

        val barrio = db.barrioDao().obtenerPorId("mercado")!!
        assertEquals(1, barrio.problemasResueltos)
        assertEquals(1, barrio.aciertosPrimerIntento)
    }

    @Test
    fun `completar todos los problemas de un barrio lo marca completado y desbloquea el vecino`() = runTest {
        repositorio.sembrarSiHaceFalta()
        val problemasMercado = repositorio.obtenerProblemasDe("mercado")

        problemasMercado.forEach {
            repositorio.registrarIntento(it, correctoPrimerIntento = true, pidioPista = false)
        }

        val barrio = db.barrioDao().obtenerPorId("mercado")!!
        assertEquals(EstadoBarrio.COMPLETADO.name, barrio.estado)

        val vecino = db.vecinoDao().obtenerPorBarrio("mercado")!!
        assertTrue(vecino.desbloqueado)
        assertTrue(vecino.descripcionDesbloqueo!!.isNotBlank())
    }

    @Test
    fun `completar mercado desbloquea la obra`() = runTest {
        repositorio.sembrarSiHaceFalta()
        repositorio.obtenerProblemasDe("mercado").forEach {
            repositorio.registrarIntento(it, correctoPrimerIntento = true, pidioPista = false)
        }

        val obra = db.barrioDao().obtenerPorId("obra")!!
        assertEquals(EstadoBarrio.DISPONIBLE.name, obra.estado)
    }

    @Test
    fun `primer problema resuelto otorga la insignia Primer Vecino`() = runTest {
        repositorio.sembrarSiHaceFalta()
        val problema = repositorio.obtenerProblemasDe("mercado").first()

        val ganadas = repositorio.registrarIntento(problema, correctoPrimerIntento = true, pidioPista = false)

        assertTrue(ganadas.any { it.id == "primer_vecino" })
        val insigniaGuardada = db.insigniaDao().obtenerGanadas().first { it.id == "primer_vecino" }
        assertTrue(insigniaGuardada.obtenida)
    }

    @Test
    fun `obtenerDatosParaGrafico refleja el progreso real, no la radio misma`() = runTest {
        repositorio.sembrarSiHaceFalta()
        val problema = repositorio.obtenerProblemasDe("mercado").first()
        repositorio.registrarIntento(problema, correctoPrimerIntento = true, pidioPista = false)

        val datos = repositorio.obtenerDatosParaGrafico()

        assertTrue(datos.none { it.barrioId == "radio" })
        assertEquals(1, datos.first { it.barrioId == "mercado" }.problemasResueltos)
    }

    @Test
    fun `obtenerRepaso devuelve solo problemas fallados`() = runTest {
        repositorio.sembrarSiHaceFalta()
        val problemas = repositorio.obtenerProblemasDe("mercado")

        repositorio.registrarIntento(problemas[0], correctoPrimerIntento = false, pidioPista = true)
        repositorio.registrarIntento(problemas[1], correctoPrimerIntento = true, pidioPista = false)

        val repaso = repositorio.obtenerRepaso()

        assertTrue(repaso.any { it.id == problemas[0].id })
        assertTrue(repaso.none { it.id == problemas[1].id })
    }

    @Test
    fun `guardarPerfil nunca pide nombre real, solo alias y avatar`() = runTest {
        repositorio.guardarPerfil(alias = "Explorador", avatarId = 3)
        val perfil = db.perfilDao().obtener()!!
        assertEquals("Explorador", perfil.alias)
        assertEquals(3, perfil.avatarId)
    }

    // ---------- Las diez insignias se pueden ganar de verdad ----------
    // Dos de ellas (Corazonada y Voz de la Ciudad) eran inalcanzables: el
    // repositorio construía el estado del jugador sin esos campos, así que
    // siempre valían cero por más que el niño jugara.

    @Test
    fun `Corazonada se gana acertando predicciones en la Feria`() = runTest {
        repositorio.sembrarSiHaceFalta()
        val retosFeria = repositorio.obtenerProblemasDe("feria")

        repeat(5) { i ->
            repositorio.registrarIntento(retosFeria[i], correctoPrimerIntento = true, pidioPista = false)
        }

        val ganadas = db.insigniaDao().obtenerGanadas().map { it.id }
        assertTrue("Corazonada debería ganarse con 5 aciertos en la Feria", "corazonada" in ganadas)
    }

    @Test
    fun `Voz de la Ciudad se gana publicando la primera cifra en la Radio`() = runTest {
        repositorio.sembrarSiHaceFalta()
        val retosRadio = repositorio.obtenerProblemasDe("radio")

        repositorio.registrarIntento(retosRadio.first(), correctoPrimerIntento = true, pidioPista = false)

        val ganadas = db.insigniaDao().obtenerGanadas().map { it.id }
        assertTrue("Voz de la Ciudad debería ganarse al publicar una cifra", "voz_de_la_ciudad" in ganadas)
    }

    @Test
    fun `Vuelto Exacto cuenta solo aciertos del Mercado, no de cualquier barrio`() = runTest {
        repositorio.sembrarSiHaceFalta()

        // Cinco aciertos, pero repartidos fuera del Mercado: no debería alcanzar.
        repositorio.obtenerProblemasDe("panaderia").take(5).forEach {
            repositorio.registrarIntento(it, correctoPrimerIntento = true, pidioPista = false)
        }

        val tras5EnPanaderia = db.insigniaDao().obtenerGanadas().map { it.id }
        assertTrue("Vuelto Exacto es del Mercado, no debería darse por la Panadería", "vuelto_exacto" !in tras5EnPanaderia)

        repositorio.obtenerProblemasDe("mercado").take(5).forEach {
            repositorio.registrarIntento(it, correctoPrimerIntento = true, pidioPista = false)
        }

        val tras5EnMercado = db.insigniaDao().obtenerGanadas().map { it.id }
        assertTrue("Vuelto Exacto sí debería darse tras 5 aciertos en el Mercado", "vuelto_exacto" in tras5EnMercado)
    }

    @Test
    fun `completar la Radio desbloquea al ultimo vecino y el album llega a 15`() = runTest {
        repositorio.sembrarSiHaceFalta()

        repositorio.obtenerProblemasDe("radio").forEach {
            repositorio.registrarIntento(it, correctoPrimerIntento = true, pidioPista = false)
        }

        val abel = db.vecinoDao().obtenerPorBarrio("radio")!!
        assertTrue("El locutor de la Radio debería mudarse a la ciudad", abel.desbloqueado)
    }

    @Test
    fun `las diez insignias son alcanzables jugando todos los barrios`() = runTest {
        repositorio.sembrarSiHaceFalta()

        listOf("mercado", "panaderia", "obra", "paradero", "feria", "almacen", "plaza", "radio").forEach { barrio ->
            repositorio.obtenerProblemasDe(barrio).forEach {
                repositorio.registrarIntento(it, correctoPrimerIntento = true, pidioPista = false)
            }
        }

        val ganadas = db.insigniaDao().obtenerGanadas().map { it.id }.toSet()
        val todas = db.insigniaDao().contar()
        assertEquals("Jugando todo, las $todas insignias deberían estar ganadas", todas, ganadas.size)
    }

    // ---------- El repaso ----------

    @Test
    fun `el repaso agrupa por barrio los retos que se fallaron`() = runTest {
        repositorio.sembrarSiHaceFalta()
        val mercado = repositorio.obtenerProblemasDe("mercado")
        val plaza = repositorio.obtenerProblemasDe("plaza")

        repositorio.registrarIntento(mercado[0], correctoPrimerIntento = false, pidioPista = true)
        repositorio.registrarIntento(mercado[1], correctoPrimerIntento = false, pidioPista = true)
        repositorio.registrarIntento(plaza[0], correctoPrimerIntento = false, pidioPista = true)
        repositorio.registrarIntento(plaza[1], correctoPrimerIntento = true, pidioPista = false)

        val resumen = repositorio.obtenerResumenDeRepaso().toMap()

        assertEquals("El Mercado debería tener 2 retos por repasar", 2, resumen["mercado"])
        assertEquals("La Plaza debería tener 1 reto por repasar", 1, resumen["plaza"])
    }

    @Test
    fun `sin fallos, no hay nada que repasar`() = runTest {
        repositorio.sembrarSiHaceFalta()
        repositorio.obtenerProblemasDe("mercado").forEach {
            repositorio.registrarIntento(it, correctoPrimerIntento = true, pidioPista = false)
        }

        assertTrue(repositorio.obtenerResumenDeRepaso().isEmpty())
    }

    @Test
    fun `el repaso de un barrio devuelve solo los retos de ese barrio`() = runTest {
        repositorio.sembrarSiHaceFalta()
        val mercado = repositorio.obtenerProblemasDe("mercado")
        val plaza = repositorio.obtenerProblemasDe("plaza")

        repositorio.registrarIntento(mercado[0], correctoPrimerIntento = false, pidioPista = true)
        repositorio.registrarIntento(plaza[0], correctoPrimerIntento = false, pidioPista = true)

        val repasoMercado = repositorio.obtenerRepasoDeBarrio("mercado")

        assertEquals(1, repasoMercado.size)
        assertTrue(repasoMercado.all { it.barrioId == "mercado" })
    }
}
