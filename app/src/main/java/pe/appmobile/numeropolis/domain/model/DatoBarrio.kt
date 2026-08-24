package pe.appmobile.numeropolis.domain.model

/** Resumen del avance del jugador en un barrio, para La Radio Municipal. */
data class DatoBarrio(
    val barrioId: String,
    val problemasResueltos: Int,
    val aciertosPrimerIntento: Int
)
