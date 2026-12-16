package com.example.gearlog.viewmodel

import androidx.lifecycle.*
import com.example.gearlog.data.RentalRepository
import com.example.gearlog.data.local.GearItemEntity
import com.example.gearlog.data.local.RentalEntity
import kotlinx.coroutines.launch

class RentalViewModel(
    private val repository: RentalRepository
) : ViewModel() {

    // Data transaksi penyewaan
    val allRentals = repository.getAllRentals()

    // Data katalog barang yang tersedia untuk disewakan
    val allGearItems = repository.getAllGearItems()

    // Filter kategori katalog (state disimpan di ViewModel agar tahan rotasi)
    private val selectedCategory = MutableLiveData("Semua")

    val filteredGearItems = MediatorLiveData<List<GearItemEntity>>().apply {
        fun update() {
            val items = allGearItems.value ?: return
            val category = selectedCategory.value ?: "Semua"
            value = if (category == "Semua") {
                items
            } else {
                items.filter { it.category.equals(category, ignoreCase = true) }
            }
        }
        addSource(allGearItems) { update() }
        addSource(selectedCategory) { update() }
    }

    // Filter status transaksi: SEMUA, BERJALAN, DIKEMBALIKAN
    private val selectedRentalFilter = MutableLiveData("SEMUA")

    val filteredRentals = MediatorLiveData<List<RentalEntity>>().apply {
        fun update() {
            val rentals = allRentals.value ?: return
            val filter = selectedRentalFilter.value ?: "SEMUA"
            value = if (filter == "SEMUA") {
                rentals
            } else {
                rentals.filter { it.status == filter }
            }
        }
        addSource(allRentals) { update() }
        addSource(selectedRentalFilter) { update() }
    }

    fun getSelectedCategory(): String = selectedCategory.value ?: "Semua"

    fun setCategory(category: String) {
        selectedCategory.value = category
    }

    fun getSelectedRentalFilter(): String = selectedRentalFilter.value ?: "SEMUA"

    fun setRentalFilter(filter: String) {
        selectedRentalFilter.value = filter
    }

    private val _errorMessage = MutableLiveData<String?>()
    val errorMessage: LiveData<String?> = _errorMessage

    private val _operationSuccess = MutableLiveData<Boolean?>()
    val operationSuccess: LiveData<Boolean?> = _operationSuccess

    fun getRentalById(id: Int): LiveData<RentalEntity?> {
        return repository.getRentalById(id)
    }

    fun addRental(rental: RentalEntity) {
        _operationSuccess.value = null
        viewModelScope.launch {
            try {
                // Jika transaksi dibuat dari tombol Permintaan Baru, cocokkan nama
                // dengan katalog agar stok dan foto tetap terhubung.
                val matchedGear = if (rental.gearItemId == null) {
                    repository.findGearItemByName(rental.namaBarang)
                } else null
                val rentalToSave = if (matchedGear != null) {
                    rental.copy(
                        gearItemId = matchedGear.id,
                        imageUri = matchedGear.imageUri
                    )
                } else rental

                repository.insertRental(rentalToSave)
                _operationSuccess.value = true
            } catch (e: Exception) {
                _errorMessage.value = e.message
                _operationSuccess.value = false
            }
        }
    }

    fun addGearItem(item: GearItemEntity) {
        _operationSuccess.value = null
        viewModelScope.launch {
            try {
                repository.insertGearItem(item)
                _operationSuccess.value = true
            } catch (e: Exception) {
                _errorMessage.value = e.message
                _operationSuccess.value = false
            }
        }
    }

    fun markReturned(
        id: Int,
        condition: String,
        note: String
    ) {
        _operationSuccess.value = null
        viewModelScope.launch {
            try {
                repository.markReturned(id, condition, note)
                _operationSuccess.value = true
            } catch (e: Exception) {
                _errorMessage.value = e.message
                _operationSuccess.value = false
            }
        }
    }

    fun clearOperationState() {
        _operationSuccess.value = null
        _errorMessage.value = null
    }

    fun clearError() {
        _errorMessage.value = null
    }
}
