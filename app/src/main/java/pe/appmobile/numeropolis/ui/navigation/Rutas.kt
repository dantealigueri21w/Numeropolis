package pe.appmobile.numeropolis.ui.navigation

/** Todas las rutas de navegación en un solo lugar. */
object Rutas {
    const val ONBOARDING = "onboarding"
    const val HOME = "home"
    const val ALBUM = "album"
    const val AJUSTES = "ajustes"
    const val BARRIO = "barrio/{barrioId}"

    fun barrio(barrioId: String) = "barrio/$barrioId"
}
