package viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import repository.MotoRepository

class CreateMotoViewModelFactory(
    private val repository: MotoRepository
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {

        if (modelClass.isAssignableFrom(CreateMotoViewModel::class.java)) {
            return CreateMotoViewModel(repository) as T
        }

        throw IllegalArgumentException("Unknown ViewModel class")
    }
}