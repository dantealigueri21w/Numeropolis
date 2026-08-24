package pe.appmobile.numeropolis

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import pe.appmobile.numeropolis.ui.NumeropolisViewModelFactory
import pe.appmobile.numeropolis.ui.navigation.NumeropolisNavHost
import pe.appmobile.numeropolis.ui.theme.CremaFondo
import pe.appmobile.numeropolis.ui.theme.NumeropolisTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val contenedor = (application as NumeropolisApplication).contenedor
        setContent {
            NumeropolisApp(factory = NumeropolisViewModelFactory(contenedor.repositorio))
        }
    }
}

@Composable
fun NumeropolisApp(factory: NumeropolisViewModelFactory) {
    NumeropolisTheme {
        Surface(modifier = Modifier.fillMaxSize(), color = CremaFondo) {
            val viewModel = viewModel<pe.appmobile.numeropolis.ui.NumeropolisViewModel>(factory = factory)
            NumeropolisNavHost(viewModel = viewModel)
        }
    }
}
