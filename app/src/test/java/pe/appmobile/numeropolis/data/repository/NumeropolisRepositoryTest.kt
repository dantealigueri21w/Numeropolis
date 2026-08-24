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
}
