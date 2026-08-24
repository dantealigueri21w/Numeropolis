package pe.appmobile.numeropolis.di

import android.content.Context
import pe.appmobile.numeropolis.data.local.AppDatabase
import pe.appmobile.numeropolis.data.repository.NumeropolisRepository

/** Contenedor manual de dependencias. No hace falta Hilt para el tamaño de esta app. */
class AppContainer(context: Context) {
    private val database = AppDatabase.obtener(context)
    val repositorio = NumeropolisRepository(database)
}
