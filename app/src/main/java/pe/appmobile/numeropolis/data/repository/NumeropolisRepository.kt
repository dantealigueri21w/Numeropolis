package pe.appmobile.numeropolis.data.repository

import kotlinx.coroutines.flow.Flow
import pe.appmobile.numeropolis.data.local.AppDatabase
import pe.appmobile.numeropolis.data.local.entity.BarrioEntity
import pe.appmobile.numeropolis.data.local.entity.DatoCiudadEntity
import pe.appmobile.numeropolis.data.local.entity.InsigniaEntity
import pe.appmobile.numeropolis.data.local.entity.IntentoEntity
import pe.appmobile.numeropolis.data.local.entity.PerfilEntity
import pe.appmobile.numeropolis.data.local.entity.ProblemaEntity
import pe.appmobile.numeropolis.data.local.entity.RachaEntity
import pe.appmobile.numeropolis.data.local.entity.VecinoEntity
import pe.appmobile.numeropolis.data.seed.SemillaBarrios
import pe.appmobile.numeropolis.data.seed.SemillaInsignias
import pe.appmobile.numeropolis.data.seed.SemillaProblemas
import pe.appmobile.numeropolis.data.seed.SemillaVecinos
import pe.appmobile.numeropolis.domain.engine.MotorProgreso
import pe.appmobile.numeropolis.domain.model.DatoBarrio
import pe.appmobile.numeropolis.domain.model.EstadoBarrio
import pe.appmobile.numeropolis.domain.model.EstadoJugador
import pe.appmobile.numeropolis.domain.model.Insignia
import java.time.LocalDate

/**
 * Punto único de acceso a los datos. Orquesta los DAOs y, cuando corresponde,
 * llama a los motores de dominio para decidir desbloqueos e insignias.
 */
class NumeropolisRepository(private val db: AppDatabase) {

    // ---------- Semilla ----------

    suspend fun sembrarSiHaceFalta() {
        if (db.barrioDao().contar() == 0) db.barrioDao().insertarTodos(SemillaBarrios.barrios)
        if (db.problemaDao().contar() == 0) db.problemaDao().insertarTodos(SemillaProblemas.problemas)
        if (db.vecinoDao().contar() == 0) db.vecinoDao().insertarTodos(SemillaVecinos.vecinos)
        if (db.insigniaDao().contar() == 0) db.insigniaDao().insertarTodas(SemillaInsignias.insignias)
        if (db.datoCiudadDao().obtener() == null) db.datoCiudadDao().inicializar()
    }

    // ---------- Perfil ----------

    fun observarPerfil(): Flow<PerfilEntity?> = db.perfilDao().observar()

    suspend fun guardarPerfil(alias: String, avatarId: Int) {
        db.perfilDao().guardar(PerfilEntity(alias = alias, avatarId = avatarId))
    }

    // ---------- Barrios ----------

    fun observarBarrios(): Flow<List<BarrioEntity>> = db.barrioDao().observarTodos()

    suspend fun obtenerProblemasDe(barrioId: String): List<ProblemaEntity> =
        db.problemaDao().obtenerPorBarrio(barrioId)

    suspend fun obtenerRepaso(): List<ProblemaEntity> = db.problemaDao().obtenerParaRepaso()

    // ---------- Intentos y progreso ----------

    /**
     * Registra un intento, actualiza el contador del barrio, revisa insignias
     * nuevas y desbloquea el siguiente barrio si corresponde. Devuelve las
     * insignias recién ganadas en esta jugada (puede ser vacío).
     */
    suspend fun registrarIntento(
        problema: ProblemaEntity,
        correctoPrimerIntento: Boolean,
        pidioPista: Boolean
    ): Set<Insignia> {
        db.intentoDao().registrar(
            IntentoEntity(
                problemaId = problema.id,
                fueCorrectoPrimerIntento = correctoPrimerIntento,
                pidioPista = pidioPista,
                fechaHoraEpochMillis = System.currentTimeMillis()
            )
        )

        val barrio = db.barrioDao().obtenerPorId(problema.barrioId) ?: return emptySet()
        val nuevosResueltos = barrio.problemasResueltos + 1
        val nuevosAciertos = barrio.aciertosPrimerIntento + if (correctoPrimerIntento) 1 else 0
        val totalProblemasBarrio = db.problemaDao().obtenerPorBarrio(problema.barrioId).size
        val nuevoEstado = if (nuevosResueltos >= totalProblemasBarrio) EstadoBarrio.COMPLETADO else EstadoBarrio.INICIADO

        db.barrioDao().actualizar(
            barrio.copy(
                problemasResueltos = nuevosResueltos,
                aciertosPrimerIntento = nuevosAciertos,
                estado = nuevoEstado.name
            )
        )

        if (nuevoEstado == EstadoBarrio.COMPLETADO) {
            desbloquearSiguientes()
            desbloquearVecinoDe(problema.barrioId)
        }

        return evaluarInsignias()
    }

    private suspend fun desbloquearSiguientes() {
        val completados = db.barrioDao().obtenerTodos()
            .filter { it.estado == EstadoBarrio.COMPLETADO.name || it.estado == EstadoBarrio.DOMINADO.name }
            .map { it.id }.toSet()

        db.barrioDao().obtenerTodos().forEach { barrio ->
            if (barrio.estado == EstadoBarrio.BLOQUEADO.name) {
                val abierto = if (barrio.id == "radio") {
                    MotorProgreso.radioDesbloqueada(completados)
                } else {
                    MotorProgreso.barrioDesbloqueado(barrio.id, completados, SemillaBarrios.prerequisitos)
                }
                if (abierto) db.barrioDao().actualizar(barrio.copy(estado = EstadoBarrio.DISPONIBLE.name))
            }
        }
    }

    private suspend fun desbloquearVecinoDe(barrioId: String) {
        val vecino = db.vecinoDao().obtenerPorBarrio(barrioId) ?: return
        if (!vecino.desbloqueado) {
            db.vecinoDao().actualizar(
                vecino.copy(
                    desbloqueado = true,
                    descripcionDesbloqueo = "Completaste todos los retos de ${nombreBarrio(barrioId)}",
                    fechaDesbloqueoEpochMillis = System.currentTimeMillis()
                )
            )
        }
    }

    private fun nombreBarrio(barrioId: String): String =
        SemillaBarrios.barrios.firstOrNull { it.id == barrioId }?.nombre ?: barrioId

    private suspend fun evaluarInsignias(): Set<Insignia> {
        val historialPistas = db.intentoDao().obtenerPistasOrdenado()
        val sinPistaSeguidos = historialPistas.takeWhile { !it }.size

        // "Vuelto Exacto" es del Mercado: se cuenta la racha de ese barrio, no la global.
        val pagosExactosSeguidos = db.intentoDao().obtenerHistorialDeBarrio("mercado").takeWhile { it }.size

        val barriosCompletados = db.barrioDao().obtenerTodos()
            .filter { it.estado == EstadoBarrio.COMPLETADO.name || it.estado == EstadoBarrio.DOMINADO.name }
            .map { it.id }.toSet()

        val estado = EstadoJugador(
            barriosCompletados = barriosCompletados,
            problemasResueltosTotal = db.intentoDao().contarTotal(),
            pagosExactosSeguidos = pagosExactosSeguidos,
            problemasSinPistaSeguidos = sinPistaSeguidos,
            prediccionesAcertadasFeria = db.intentoDao().contarAciertosDeBarrio("feria"),
            graficosPublicadosRadio = db.intentoDao().contarAciertosDeBarrio("radio")
        )

        val ganadas = MotorProgreso.calcularInsigniasGanadas(estado)
        val yaObtenidas = db.insigniaDao().obtenerGanadas().map { it.id }.toSet()
        val nuevas = ganadas.filter { it.id !in yaObtenidas }

        nuevas.forEach { insignia ->
            val definicion = SemillaInsignias.insignias.first { it.id == insignia.id }
            db.insigniaDao().actualizar(
                definicion.copy(obtenida = true, fechaObtencionEpochMillis = System.currentTimeMillis())
            )
        }
        return nuevas.toSet()
    }

    // ---------- Vecinos e insignias ----------

    fun observarVecinos(): Flow<List<VecinoEntity>> = db.vecinoDao().observarTodos()

    fun observarInsignias(): Flow<List<InsigniaEntity>> = db.insigniaDao().observarTodas()

    // ---------- Radio Municipal ----------

    fun observarDatoCiudad(): Flow<DatoCiudadEntity?> = db.datoCiudadDao().observar()

    suspend fun obtenerDatosParaGrafico(): List<DatoBarrio> {
        return db.barrioDao().obtenerTodos()
            .filter { it.id != "radio" }
            .map { DatoBarrio(it.id, it.problemasResueltos, it.aciertosPrimerIntento) }
    }

    /**
     * Repaso real: los retos que el niño falló alguna vez, agrupados por barrio
     * para que se practiquen con la misma mecánica donde se fallaron.
     * No es una lista de ejemplo ni un diagnóstico sobre el niño.
     */
    suspend fun obtenerResumenDeRepaso(): List<Pair<String, Int>> {
        return db.problemaDao().obtenerParaRepaso(maximo = 100)
            .groupBy { it.barrioId }
            .map { (barrioId, problemas) -> barrioId to problemas.size }
            .sortedByDescending { it.second }
    }

    suspend fun obtenerRepasoDeBarrio(barrioId: String): List<ProblemaEntity> =
        db.problemaDao().obtenerRepasoDeBarrio(barrioId)

    fun nombreDeBarrio(barrioId: String): String =
        SemillaBarrios.barrios.firstOrNull { it.id == barrioId }?.nombre ?: barrioId

    // ---------- Racha ----------

    fun observarRacha(): Flow<RachaEntity?> = db.rachaDao().observar()

    suspend fun registrarSesionDeHoy() {
        val actual = db.rachaDao().obtener()
        val hoy = LocalDate.now()
        val ultima = actual?.ultimaFechaJuegoEpochDay?.let { LocalDate.ofEpochDay(it) }
        val nuevaRacha = MotorProgreso.actualizarRacha(actual?.rachaActual ?: 0, ultima, hoy)
        db.rachaDao().guardar(RachaEntity(rachaActual = nuevaRacha, ultimaFechaJuegoEpochDay = hoy.toEpochDay()))
    }
}
