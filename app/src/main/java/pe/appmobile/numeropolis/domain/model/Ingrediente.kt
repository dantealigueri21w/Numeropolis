package pe.appmobile.numeropolis.domain.model

/** Un ingrediente de una receta, con la cantidad pensada para [personasBase] personas. */
data class Ingrediente(
    val nombre: String,
    val cantidad: Double,
    val unidad: String
)
