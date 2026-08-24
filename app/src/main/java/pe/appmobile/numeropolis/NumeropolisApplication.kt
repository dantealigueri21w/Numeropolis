package pe.appmobile.numeropolis

import android.app.Application
import pe.appmobile.numeropolis.di.AppContainer

class NumeropolisApplication : Application() {
    lateinit var contenedor: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        contenedor = AppContainer(this)
    }
}
