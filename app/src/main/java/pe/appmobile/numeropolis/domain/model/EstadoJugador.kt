package pe.appmobile.numeropolis.domain.model

/** Todo lo que el motor de progreso necesita para decidir qué insignias se ganaron. */
data class EstadoJugador(
    val barriosCompletados: Set<String> = emptySet(),
    val problemasResueltosTotal: Int = 0,
    val pagosExactosSeguidos: Int = 0,
    val problemasSinPistaSeguidos: Int = 0,
    val prediccionesAcertadasFeria: Int = 0,
    val graficosPublicadosRadio: Int = 0
)
