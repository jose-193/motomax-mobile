package viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import repository.InventoryMovementRepository

class MovementsViewModelFactory(
    private val repository: InventoryMovementRepository
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return MovementsViewModel(repository) as T
    }
}