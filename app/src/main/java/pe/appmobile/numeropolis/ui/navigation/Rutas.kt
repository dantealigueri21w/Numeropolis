package pe.appmobile.numeropolis.ui.navigation

/** Todas las rutas de navegación en un solo lugar. */
object Rutas {
    const val HOME = "home"
    const val ALBUM = "album"
    const val AJUSTES = "ajustes"
    const val REPASO = "repaso"
    const val BARRIO = "barrio/{barrioId}/{esRepaso}"

    fun barrio(barrioId: String) = "barrio/$barrioId/false"
    fun repasoDeBarrio(barrioId: String) = "barrio/$barrioId/true"
}
