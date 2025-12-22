package com.example.bitechecktest.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.viewModelScope
import com.example.bitechecktest.data.BiteCheckDatabase
import com.example.bitechecktest.data.FoodLogEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class SharedViewModel(application: Application) : AndroidViewModel(application) {

    private val dao = BiteCheckDatabase.getDatabase(application).foodLogDao()

    private fun normalizeDate(time: Long): Long {
        val sdf = SimpleDateFormat("yyyyMMdd", Locale.getDefault())
        return sdf.format(Date(time)).toLong()
    }

    fun insertLog(food: FoodLogEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.insert(food)
        }
    }

    fun deleteLog(food: FoodLogEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.delete(food)
        }
    }

    fun getLogs(date: Long): LiveData<List<FoodLogEntity>> {
        return dao.getLogsByDateLive(date)
    }

    fun getFinalLogs(date: Long): LiveData<List<FoodLogEntity>> {
        return dao.getFinalLogsByDateLive(date)
    }

    fun logToday(todayDate: Long, onComplete: () -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.markAsLogged(todayDate)
            withContext(Dispatchers.Main) {
                onComplete()
            }
        }
    }

    fun undoTodayLog(logDate: Long, onComplete: () -> Unit) {
        val today = normalizeDate(System.currentTimeMillis())

        if (logDate == today) {
            viewModelScope.launch(Dispatchers.IO) {
                dao.undoMarkAsLogged(logDate)
                withContext(Dispatchers.Main) {
                    onComplete()
                }
            }
        }
    }

    fun deleteLogPermanently(logDate: Long, onComplete: () -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.deleteFinalLogByDate(logDate)
            withContext(Dispatchers.Main) {
                onComplete()
            }
        }
    }
}