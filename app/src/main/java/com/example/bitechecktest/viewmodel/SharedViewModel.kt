package com.example.bitechecktest.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.viewModelScope
import com.example.bitechecktest.data.BiteCheckDatabase
import com.example.bitechecktest.data.FoodLogEntity
import kotlinx.coroutines.launch
import java.util.Calendar

class SharedViewModel(application: Application) : AndroidViewModel(application) {

    private val dao = BiteCheckDatabase.getDatabase(application).foodLogDao()

    fun insertLog(log: FoodLogEntity) {
        viewModelScope.launch {
            dao.insert(log)
        }
    }

    fun deleteLog(log: FoodLogEntity) {
        viewModelScope.launch { dao.delete(log) }
    }

    fun getLogs(date: Long): LiveData<List<FoodLogEntity>> {
        return dao.getLogsByDateLive(date)
    }

    fun getTotalCalories(date: Long): LiveData<Int?> {
        return dao.getTotalCaloriesLive(date)
    }

    private fun getTodayDate(): Long {
        val c = Calendar.getInstance()
        c.set(Calendar.HOUR_OF_DAY, 0)
        c.set(Calendar.MINUTE, 0)
        c.set(Calendar.SECOND, 0)
        c.set(Calendar.MILLISECOND, 0)
        return c.timeInMillis
    }
}
