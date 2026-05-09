package com.example.a216196_norfadhilahmnasir_nelsonsana_project1

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

// Ni class untuk simpan data setiap barang
data class ItemUiState(
    val title: String = "",
    val price: String = "",
    val description: String = "",
    val quantity: Int = 1,
    val college: String = "KPZ",
    val block: String = "",
    val aras: String = "",
    val pickUpTimeFrom: String = "",
    val pickUpTimeTo: String = "",
    val amPmFrom: String = "am", // asingkan am/pm
    val amPmTo: String = "pm",
    val address: String = "",
    val contactName: String = "",
    val contactPhone: String = "",
    val instructions: String = "",
    val isFree: Boolean = true,
    val isEvent: Boolean = false
)

class SiswaViewModel : ViewModel() {

    // --- STATE UNTUK FORM --- (Ni untuk simpan apa yang user tengah taip sekarang dalam form)
    private val _uiState = MutableStateFlow(ItemUiState())
    val uiState: StateFlow<ItemUiState> = _uiState.asStateFlow()

    // NEW: THE MASTER LIST (List ini akan menyimpan barang baru yang ditambah oleh user melalui form)
    private val _postList = MutableStateFlow<List<ItemUiState>>(emptyList())
    val postList: StateFlow<List<ItemUiState>> = _postList.asStateFlow()

    // NEW: Select Item to show details
    private val _selectedItem = MutableStateFlow<ItemUiState?>(null)
    val selectedItem = _selectedItem.asStateFlow()

    fun selectItem(item: ItemUiState) {
        _selectedItem.value = item
    }

    // Fungsi untuk update apa yang user taip
    fun updateDetails(
        title: String? = null,
        price: String? = null,
        description: String? = null,
        quantity: Int? = null,
        college: String? = null,
        block: String? = null,
        aras: String? = null,
        pickUpTimeFrom: String? = null,
        pickUpTimeTo: String? = null,
        amPmFrom: String? = null,
        amPmTo: String? = null,
        address: String? = null,
        contactName: String? = null,
        contactPhone: String? = null,
        instructions: String? = null,
        isFree: Boolean? = null,
        isEvent: Boolean? = null
    ) {
        _uiState.update { currentState ->
            currentState.copy(
                title = title ?: currentState.title,
                price = price ?: currentState.price,
                description = description ?: currentState.description,
                quantity = quantity ?: currentState.quantity,
                college = college ?: currentState.college,
                block = block ?: currentState.block,
                aras = aras ?: currentState.aras,
                pickUpTimeFrom = pickUpTimeFrom ?: currentState.pickUpTimeFrom,
                pickUpTimeTo = pickUpTimeTo ?: currentState.pickUpTimeTo,
                amPmFrom = amPmFrom ?: currentState.amPmFrom,
                amPmTo = amPmTo ?: currentState.amPmTo,
                address = address ?: currentState.address,
                contactName = contactName ?: currentState.contactName,
                contactPhone = contactPhone ?: currentState.contactPhone,
                instructions = instructions ?: currentState.instructions,
                isFree = isFree ?: currentState.isFree,
                isEvent = isEvent ?: currentState.isEvent
            )
        }
    }

    // NEW: SAVE FUNCTION (nak move form data ke master list)
    fun confirmAndPost() {
        _postList.update { currentList ->
            currentList + _uiState.value
        }
        resetOrder() // Clear form after adding
    }

    // Fungsi untuk kosongkan balik form (Reset)
    fun resetOrder() {
        _uiState.value = ItemUiState()
    }
}