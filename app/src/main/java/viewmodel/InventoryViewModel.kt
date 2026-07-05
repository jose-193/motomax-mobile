package viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import model.Inventories.InventoryItem
import repository.InventoryRepository

class InventoryViewModel(
    private val repo: InventoryRepository
) : ViewModel() {

    var inventory by mutableStateOf<List<InventoryItem>>(emptyList())
        private set

    var search by mutableStateOf("")

    val filteredInventory: List<InventoryItem>
        get() = inventory.filter { item ->
            item.name.contains(search, ignoreCase = true)
        }

    fun loadInventory() {
        viewModelScope.launch {
            inventory = repo.getInventory()
        }
    }
    var selectedItem by mutableStateOf<InventoryItem?>(null)
    var loadingDetail by mutableStateOf(false)
    var errorDetail by mutableStateOf<String?>(null)
    fun loadInventoryItem(id: Int) {

        viewModelScope.launch {

            loadingDetail = true
            errorDetail = null

            try {

                val response = repo.getInventoryItem(id) // tu llamada retrofit
                selectedItem = response

            } catch (e: Exception) {

                errorDetail = "Error al cargar el item"

            } finally {

                loadingDetail = false

            }

        }

    }
    var updating by mutableStateOf(false)
    var updateError by mutableStateOf<String?>(null)
    var updateSuccess by mutableStateOf(false)
    fun updateInventoryItem(id: Int, item: InventoryItem) {

        viewModelScope.launch {

            updating = true
            updateError = null

            try {

                repo.updateInventoryItem(id, item)
                updateSuccess = true

            } catch (e: Exception) {

                updateError = "Error al actualizar"

            } finally {

                updating = false

            }
        }
    }
}