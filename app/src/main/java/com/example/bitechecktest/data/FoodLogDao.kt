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

    @Query("SELECT * FROM food_log WHERE date = :date AND isLogged = 0 ORDER BY id DESC")
    fun getLogsByDateLive(date: Long): LiveData<List<FoodLogEntity>>

    @Query("SELECT * FROM food_log WHERE date = :date AND isLogged = 1 ORDER BY id DESC")
    fun getFinalLogsByDateLive(date: Long): LiveData<List<FoodLogEntity>>

    @Query("UPDATE food_log SET isLogged = 1 WHERE date = :date AND isLogged = 0")
    suspend fun markAsLogged(date: Long)

    @Query("UPDATE food_log SET isLogged = 0 WHERE date = :date AND isLogged = 1")
    suspend fun undoMarkAsLogged(date: Long)

    @Query("DELETE FROM food_log WHERE date = :date AND isLogged = 1")
    suspend fun deleteFinalLogByDate(date: Long)

    @Query("DELETE FROM food_log")
    suspend fun clearAll()
}
