package com.example.gearlog.viewmodel

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.gearlog.data.RentalRepository
import com.example.gearlog.data.local.RentalDatabase

class RentalViewModelFactory(
    private val application: Application
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(
        modelClass: Class<T>
    ): T {
        val database = RentalDatabase.getDatabase(application)
        val repository = RentalRepository(
            database.rentalDao(),
            database.gearItemDao()
        )
        return RentalViewModel(repository) as T
    }
}
