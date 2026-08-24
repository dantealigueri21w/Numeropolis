package pe.appmobile.numeropolis.domain.model

/** Estado visual de un barrio en el mapa. Nunca se comunica solo con color. */
enum class EstadoBarrio {
    BLOQUEADO,
    DISPONIBLE,
    INICIADO,
    COMPLETADO,
    DOMINADO
}
