package pe.appmobile.numeropolis.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import pe.appmobile.numeropolis.data.local.entity.BarrioEntity
import pe.appmobile.numeropolis.data.local.entity.InsigniaEntity
import pe.appmobile.numeropolis.data.local.entity.PerfilEntity
import pe.appmobile.numeropolis.data.local.entity.ProblemaEntity
import pe.appmobile.numeropolis.data.local.entity.RachaEntity
import pe.appmobile.numeropolis.data.local.entity.VecinoEntity
import pe.appmobile.numeropolis.data.repository.NumeropolisRepository
import pe.appmobile.numeropolis.domain.model.Insignia

/** Estado compartido de toda la partida. Cada pantalla de barrio pide sus propios problemas al repositorio directamente. */
class NumeropolisViewModel(private val repositorio: NumeropolisRepository) : ViewModel() {

    val barrios: StateFlow<List<BarrioEntity>> = repositorio.observarBarrios()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val perfil: StateFlow<PerfilEntity?> = repositorio.observarPerfil()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val vecinos: StateFlow<List<VecinoEntity>> = repositorio.observarVecinos()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val insignias: StateFlow<List<InsigniaEntity>> = repositorio.observarInsignias()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val racha: StateFlow<RachaEntity?> = repositorio.observarRacha()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    init {
        viewModelScope.launch {
            repositorio.sembrarSiHaceFalta()
            repositorio.registrarSesionDeHoy()
        }
    }

    fun guardarPerfil(alias: String, avatarId: Int) {
        viewModelScope.launch { repositorio.guardarPerfil(alias, avatarId) }
    }

    suspend fun obtenerProblemasDe(barrioId: String): List<ProblemaEntity> =
        repositorio.obtenerProblemasDe(barrioId)

    suspend fun obtenerRepaso(): List<ProblemaEntity> = repositorio.obtenerRepaso()

    suspend fun registrarIntento(
        problema: ProblemaEntity,
        correcto: Boolean,
        pidioPista: Boolean
    ): Set<Insignia> = repositorio.registrarIntento(problema, correcto, pidioPista)

    suspend fun obtenerDatosParaGrafico() = repositorio.obtenerDatosParaGrafico()

    suspend fun obtenerResumenDeRepaso() = repositorio.obtenerResumenDeRepaso()

    suspend fun obtenerRepasoDeBarrio(barrioId: String) = repositorio.obtenerRepasoDeBarrio(barrioId)

    fun nombreDeBarrio(barrioId: String) = repositorio.nombreDeBarrio(barrioId)
}
