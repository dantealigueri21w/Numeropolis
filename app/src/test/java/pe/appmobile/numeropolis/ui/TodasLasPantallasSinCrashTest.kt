package pe.appmobile.numeropolis.ui

import androidx.compose.ui.test.junit4.createComposeRule
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import pe.appmobile.numeropolis.data.seed.SemillaBarrios
import pe.appmobile.numeropolis.data.seed.SemillaInsignias
import pe.appmobile.numeropolis.data.seed.SemillaProblemas
import pe.appmobile.numeropolis.data.seed.SemillaVecinos
import pe.appmobile.numeropolis.domain.model.DatoBarrio
import pe.appmobile.numeropolis.ui.screens.album.AlbumScreen
import pe.appmobile.numeropolis.ui.screens.ajustes.AjustesScreen
import pe.appmobile.numeropolis.ui.screens.home.HomeScreen
import pe.appmobile.numeropolis.ui.screens.obra.ObraScreen
import pe.appmobile.numeropolis.ui.screens.panaderia.PanaderiaScreen
import pe.appmobile.numeropolis.ui.screens.paradero.ParaderoScreen
import pe.appmobile.numeropolis.ui.screens.perfil.OnboardingScreen
import pe.appmobile.numeropolis.ui.screens.plaza.PlazaScreen
import pe.appmobile.numeropolis.ui.screens.radio.RadioScreen
import pe.appmobile.numeropolis.ui.screens.repaso.RepasoScreen
import pe.appmobile.numeropolis.ui.screens.feria.FeriaScreen

/**
 * BarriosSinCrashTest probó el bug real (El Mercado, El Almacén). Este archivo
 * hace el barrido del resto: cada pantalla que el niño puede llegar a abrir se
 * compone al menos una vez con datos reales de las semillas. Un test de
 * dominio/repositorio nunca mide ni dibuja Compose — solo componer la pantalla
 * de verdad revela este tipo de fallo (sección 7.1, punto 6, del prompt maestro).
 */
@RunWith(RobolectricTestRunner::class)
class TodasLasPantallasSinCrashTest {

    @get:Rule
    val compose = createComposeRule()

    private fun problemasDe(barrioId: String) = SemillaProblemas.problemas.filter { it.barrioId == barrioId }

    @Test
    fun `El Mapa no revienta la app`() {
        compose.setContent {
            HomeScreen(
                barrios = SemillaBarrios.barrios,
                alias = "Curioso",
                vecinosDescubiertos = 3,
                vecinosTotales = 15,
                rachaActual = 2,
                fraseDeBienvenida = "¡Hola de nuevo!",
                onAbrirBarrio = {},
                onAbrirAlbum = {},
                onAbrirRepaso = {},
                onAbrirAjustes = {}
            )
        }
    }

    @Test
    fun `La Feria no revienta la app`() {
        compose.setContent {
            FeriaScreen(problemasDe("feria"), { _, _, _ -> emptySet() }, {}, {})
        }
    }

    @Test
    fun `La Radio Municipal no revienta la app`() {
        compose.setContent {
            RadioScreen(
                problemas = problemasDe("radio"),
                obtenerDatos = {
                    SemillaBarrios.barrios.map { DatoBarrio(it.id, problemasResueltos = 4, aciertosPrimerIntento = 3) }
                },
                onRegistrarIntento = { _, _, _ -> emptySet() },
                onVolver = {},
                onInsigniaGanada = {}
            )
        }
    }

    @Test
    fun `La Panaderia no revienta la app`() {
        compose.setContent {
            PanaderiaScreen(problemasDe("panaderia"), { _, _, _ -> emptySet() }, {}, {})
        }
    }

    @Test
    fun `La Obra no revienta la app`() {
        compose.setContent {
            ObraScreen(problemasDe("obra"), { _, _, _ -> emptySet() }, {}, {})
        }
    }

    @Test
    fun `El Paradero no revienta la app`() {
        compose.setContent {
            ParaderoScreen(problemasDe("paradero"), { _, _, _ -> emptySet() }, {}, {})
        }
    }

    @Test
    fun `La Plaza no revienta la app`() {
        compose.setContent {
            PlazaScreen(problemasDe("plaza"), { _, _, _ -> emptySet() }, {}, {})
        }
    }

    @Test
    fun `Un barrio ya completado (sin retos pendientes) no revienta la app`() {
        // Lista vacia dispara BarrioTerminado dentro de PantallaBarrio - el
        // mismo camino que ve el niño al volver a un barrio que ya termino.
        compose.setContent {
            PanaderiaScreen(emptyList(), { _, _, _ -> emptySet() }, {}, {})
        }
    }

    @Test
    fun `El primer arranque no revienta la app`() {
        compose.setContent {
            OnboardingScreen(onListo = { _, _ -> })
        }
    }

    @Test
    fun `El Album no revienta la app`() {
        compose.setContent {
            AlbumScreen(vecinos = SemillaVecinos.vecinos, onVolver = {})
        }
    }

    @Test
    fun `Ajustes no revienta la app`() {
        compose.setContent {
            AjustesScreen(
                insignias = SemillaInsignias.insignias,
                sonidoActivo = true,
                hapticaActiva = true,
                onCambiarSonido = {},
                onCambiarHaptica = {},
                onVolver = {}
            )
        }
    }

    @Test
    fun `Practicar otra vez no revienta la app`() {
        compose.setContent {
            RepasoScreen(
                cargarResumen = { listOf("mercado" to 2, "feria" to 1) },
                nombreDeBarrio = { it },
                onRepasarBarrio = {},
                onVolver = {}
            )
        }
    }
}
