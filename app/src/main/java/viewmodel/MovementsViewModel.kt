package viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import model.Inventories.InventoryMovement
import repository.InventoryMovementRepository

class MovementsViewModel(private val repository: InventoryMovementRepository) : ViewModel() {

    private val _movements = MutableStateFlow<List<InventoryMovement>>(emptyList())
    val movements: StateFlow<List<InventoryMovement>> = _movements

    var loading = MutableStateFlow(false)
    var error = MutableStateFlow<String?>(null)

    var activeTab = MutableStateFlow("entradas")

    fun loadMovements() {
        viewModelScope.launch {
            loading.value = true
            error.value = null
            try {
                _movements.value = repository.getMovements()
            } catch (e: Exception) {
                error.value = e.message
            } finally {
                loading.value = false
            }
        }
    }

    val entries: StateFlow<List<InventoryMovement>> =
        movements.map { list -> list.filter { it.type == "entrada" } }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val exits: StateFlow<List<InventoryMovement>> =
        movements.map { list -> list.filter { it.type == "salida" } }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val adjustments: StateFlow<List<InventoryMovement>> =
        movements.map { list -> list.filter { it.type == "ajuste" } }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
}