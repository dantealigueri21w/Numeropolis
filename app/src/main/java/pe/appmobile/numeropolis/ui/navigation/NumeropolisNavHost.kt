package pe.appmobile.numeropolis.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import pe.appmobile.numeropolis.data.local.entity.ProblemaEntity
import pe.appmobile.numeropolis.data.seed.FrasesKilo
import pe.appmobile.numeropolis.domain.model.Insignia
import pe.appmobile.numeropolis.ui.NumeropolisViewModel
import pe.appmobile.numeropolis.ui.screens.ajustes.AjustesScreen
import pe.appmobile.numeropolis.ui.screens.album.AlbumScreen
import pe.appmobile.numeropolis.ui.screens.almacen.AlmacenScreen
import pe.appmobile.numeropolis.ui.screens.feria.FeriaScreen
import pe.appmobile.numeropolis.ui.screens.home.HomeScreen
import pe.appmobile.numeropolis.ui.screens.mercado.MercadoScreen
import pe.appmobile.numeropolis.ui.screens.obra.ObraScreen
import pe.appmobile.numeropolis.ui.screens.panaderia.PanaderiaScreen
import pe.appmobile.numeropolis.ui.screens.paradero.ParaderoScreen
import pe.appmobile.numeropolis.ui.screens.perfil.OnboardingScreen
import pe.appmobile.numeropolis.ui.screens.plaza.PlazaScreen
import pe.appmobile.numeropolis.ui.screens.radio.RadioScreen
import pe.appmobile.numeropolis.ui.screens.repaso.RepasoScreen

@Composable
fun NumeropolisNavHost(viewModel: NumeropolisViewModel) {
    val navController: NavHostController = rememberNavController()
    val perfil by viewModel.perfil.collectAsState()
    val barrios by viewModel.barrios.collectAsState()
    val vecinos by viewModel.vecinos.collectAsState()
    val insignias by viewModel.insignias.collectAsState()
    val racha by viewModel.racha.collectAsState()

    var sonidoActivo by remember { mutableStateOf(true) }
    var hapticaActiva by remember { mutableStateOf(true) }

    NavHost(navController = navController, startDestination = Rutas.HOME) {

        composable(Rutas.HOME) {
            if (perfil == null) {
                OnboardingScreen(onListo = { alias, avatarId -> viewModel.guardarPerfil(alias, avatarId) })
            } else {
                HomeScreen(
                    barrios = barrios,
                    alias = perfil?.alias.orEmpty(),
                    vecinosDescubiertos = vecinos.count { it.desbloqueado },
                    vecinosTotales = vecinos.size,
                    rachaActual = racha?.rachaActual ?: 0,
                    fraseDeBienvenida = remember { FrasesKilo.bienvenidas.random() },
                    onAbrirBarrio = { navController.navigate(Rutas.barrio(it)) },
                    onAbrirAlbum = { navController.navigate(Rutas.ALBUM) },
                    onAbrirRepaso = { navController.navigate(Rutas.REPASO) },
                    onAbrirAjustes = { navController.navigate(Rutas.AJUSTES) }
                )
            }
        }

        composable(Rutas.ALBUM) {
            AlbumScreen(vecinos = vecinos, onVolver = { navController.popBackStack() })
        }

        composable(Rutas.REPASO) {
            RepasoScreen(
                cargarResumen = { viewModel.obtenerResumenDeRepaso() },
                nombreDeBarrio = { viewModel.nombreDeBarrio(it) },
                onRepasarBarrio = { navController.navigate(Rutas.repasoDeBarrio(it)) },
                onVolver = { navController.popBackStack() }
            )
        }

        composable(Rutas.AJUSTES) {
            AjustesScreen(
                insignias = insignias,
                sonidoActivo = sonidoActivo,
                hapticaActiva = hapticaActiva,
                onCambiarSonido = { sonidoActivo = it },
                onCambiarHaptica = { hapticaActiva = it },
                onVolver = { navController.popBackStack() }
            )
        }

        composable(
            route = Rutas.BARRIO,
            arguments = listOf(
                navArgument("barrioId") { type = NavType.StringType },
                navArgument("esRepaso") { type = NavType.BoolType }
            )
        ) { entrada ->
            val barrioId = entrada.arguments?.getString("barrioId") ?: return@composable
            val esRepaso = entrada.arguments?.getBoolean("esRepaso") ?: false

            var problemas by remember(barrioId, esRepaso) { mutableStateOf<List<ProblemaEntity>>(emptyList()) }
            LaunchedEffect(barrioId, esRepaso) {
                problemas = if (esRepaso) {
                    viewModel.obtenerRepasoDeBarrio(barrioId)
                } else {
                    viewModel.obtenerProblemasDe(barrioId)
                }
            }

            val onVolver: () -> Unit = { navController.popBackStack() }
            val registrar: suspend (ProblemaEntity, Boolean, Boolean) -> Set<Insignia> =
                { p, correcto, pista -> viewModel.registrarIntento(p, correcto, pista) }
            val onInsignia: (Insignia) -> Unit = { }

            when (barrioId) {
                "mercado" -> MercadoScreen(problemas, registrar, onVolver, onInsignia)
                "panaderia" -> PanaderiaScreen(problemas, registrar, onVolver, onInsignia)
                "obra" -> ObraScreen(problemas, registrar, onVolver, onInsignia)
                "paradero" -> ParaderoScreen(problemas, registrar, onVolver, onInsignia)
                "feria" -> FeriaScreen(problemas, registrar, onVolver, onInsignia)
                "almacen" -> AlmacenScreen(problemas, registrar, onVolver, onInsignia)
                "plaza" -> PlazaScreen(problemas, registrar, onVolver, onInsignia)
                "radio" -> RadioScreen(
                    problemas = problemas,
                    obtenerDatos = { viewModel.obtenerDatosParaGrafico() },
                    onRegistrarIntento = registrar,
                    onVolver = onVolver,
                    onInsigniaGanada = onInsignia
                )
            }
        }
    }
}
