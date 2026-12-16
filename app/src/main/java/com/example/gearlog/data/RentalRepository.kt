package com.example.gearlog.data

import androidx.lifecycle.LiveData
import com.example.gearlog.data.local.GearItemDao
import com.example.gearlog.data.local.GearItemEntity
import com.example.gearlog.data.local.RentalDao
import com.example.gearlog.data.local.RentalEntity

class RentalRepository(
    private val rentalDao: RentalDao,
    private val gearItemDao: GearItemDao
) {

    fun getAllRentals(): LiveData<List<RentalEntity>> {
        return rentalDao.getAllRentals()
    }

    fun getRentalById(id: Int): LiveData<RentalEntity?> {
        return rentalDao.getRentalById(id)
    }

    suspend fun insertRental(rental: RentalEntity) {
        rentalDao.insertRentalWithStock(rental)
    }

    suspend fun updateRental(rental: RentalEntity) {
        rentalDao.updateRental(rental)
    }

    suspend fun deleteRental(rental: RentalEntity) {
        rentalDao.deleteRental(rental)
    }

    suspend fun markReturned(
        id: Int,
        condition: String,
        note: String
    ) {
        rentalDao.markReturnedAndRestoreStock(id, condition, note)
    }

    suspend fun countOverdue(now: Long): Int {
        return rentalDao.countOverdue(now)
    }

    fun getAllGearItems(): LiveData<List<GearItemEntity>> {
        return gearItemDao.getAllGearItems()
    }

    suspend fun insertGearItem(item: GearItemEntity) {
        gearItemDao.insertGearItem(item)
    }

    suspend fun findGearItemByName(name: String): GearItemEntity? {
        return gearItemDao.findGearItemByName(name)
    }
}
