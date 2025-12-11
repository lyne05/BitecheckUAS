package com.example.bitechecktest.data

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query

@Dao
interface FoodLogDao {

    @Insert
    suspend fun insert(food: FoodLogEntity)

    @Delete
    suspend fun delete(food: FoodLogEntity)

    @Query("SELECT * FROM food_log WHERE date = :date ORDER BY id DESC")
    fun getLogsByDateLive(date: Long): LiveData<List<FoodLogEntity>>

    @Query("SELECT SUM(calories) FROM food_log WHERE date = :date")
    fun getTotalCaloriesLive(date: Long): LiveData<Int?>

    @Query("SELECT SUM(calories) FROM food_log WHERE date = :date")
    suspend fun getTotalCaloriesForDateWorker(date: Long): Int?
}
