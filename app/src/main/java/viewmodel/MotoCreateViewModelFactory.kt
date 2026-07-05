package viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import repository.MotoRepository

class MotoCreateViewModelFactory(
    private val repository: MotoRepository
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {

        if (modelClass.isAssignableFrom(MotoCreateViewModel::class.java)) {

            @Suppress("UNCHECKED_CAST")
            return MotoCreateViewModel(repository) as T

        }

        throw IllegalArgumentException("Unknown ViewModel class")
    }
}