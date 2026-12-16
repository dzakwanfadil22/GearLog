package com.example.gearlog.data.local

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface GearItemDao {

    @Query("SELECT * FROM gear_items ORDER BY createdAt DESC")
    fun getAllGearItems(): LiveData<List<GearItemEntity>>

    @Query("SELECT * FROM gear_items WHERE name = :name COLLATE NOCASE LIMIT 1")
    suspend fun findGearItemByName(name: String): GearItemEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGearItem(item: GearItemEntity)
}
