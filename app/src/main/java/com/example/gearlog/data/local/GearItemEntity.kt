package com.example.gearlog.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "gear_items")
data class GearItemEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val category: String,
    val dailyRate: Long,
    val stock: Int,
    val description: String = "",
    val imageUri: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)
