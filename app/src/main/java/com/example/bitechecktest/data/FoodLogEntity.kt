package com.example.bitechecktest.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "food_log")
data class FoodLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val firebaseId: String = "",
    val foodCatalogId: String = "",
    val name: String,
    val calories: Int,
    val protein: Double,
    val carbs: Double,
    val fat: Double,
    val date: Long,
    val isLogged: Boolean = false,
    val createdAt: Long = 0L
)
