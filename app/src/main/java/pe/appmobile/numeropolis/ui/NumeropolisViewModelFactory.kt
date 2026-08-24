package pe.appmobile.numeropolis.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import pe.appmobile.numeropolis.data.repository.NumeropolisRepository

class NumeropolisViewModelFactory(private val repositorio: NumeropolisRepository) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
        return NumeropolisViewModel(repositorio) as T
    }
}
