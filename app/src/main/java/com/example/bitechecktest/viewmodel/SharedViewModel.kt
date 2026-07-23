package com.example.bitechecktest.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.bitechecktest.data.BiteCheckDatabase
import com.example.bitechecktest.data.FoodLogEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class SharedViewModel(application: Application) : AndroidViewModel(application) {

    private val dao = BiteCheckDatabase.getDatabase(application).foodLogDao()
    private val firestore = FirebaseFirestore.getInstance()

    private fun foodLogsCollection() = FirebaseAuth.getInstance().currentUser?.uid?.let { uid ->
        firestore.collection("users").document(uid).collection("food_logs")
    }

    private fun normalizeDate(time: Long): Long {
        val sdf = SimpleDateFormat("yyyyMMdd", Locale.getDefault())
        return sdf.format(Date(time)).toLong()
    }

    fun insertLog(food: FoodLogEntity) {
        val logs = foodLogsCollection() ?: return
        val document = if (food.firebaseId.isBlank()) logs.document() else logs.document(food.firebaseId)
        val catalogDocument = if (food.foodCatalogId.isBlank()) {
            firestore.collection("food_catalog").document()
        } else {
            firestore.collection("food_catalog").document(food.foodCatalogId)
        }
        val data = hashMapOf<String, Any>(
            "foodCatalogId" to catalogDocument.id,
            "name" to food.name,
            "calories" to food.calories,
            "protein" to food.protein,
            "carbs" to food.carbs,
            "fat" to food.fat,
            "date" to food.date,
            "isLogged" to food.isLogged,
            "createdAt" to System.currentTimeMillis()
        )
        if (food.foodCatalogId.isBlank()) {
            catalogDocument.set(
                mapOf(
                    "name" to food.name,
                    "calories" to food.calories,
                    "protein" to food.protein,
                    "carbs" to food.carbs,
                    "fat" to food.fat,
                    "createdBy" to FirebaseAuth.getInstance().currentUser?.uid.orEmpty(),
                    "createdAt" to System.currentTimeMillis()
                )
            ).addOnSuccessListener {
                document.set(data, SetOptions.merge())
            }
        } else {
            document.set(data, SetOptions.merge())
        }
    }

    fun deleteLog(food: FoodLogEntity) {
        if (food.firebaseId.isNotBlank()) foodLogsCollection()?.document(food.firebaseId)?.delete()
    }

    fun getLogs(date: Long): LiveData<List<FoodLogEntity>> {
        return observeLogs(date, isLogged = false)
    }

    fun getFinalLogs(date: Long): LiveData<List<FoodLogEntity>> {
        return observeLogs(date, isLogged = true)
    }

    fun getAllLogs(): LiveData<List<FoodLogEntity>> {
        val result = MutableLiveData<List<FoodLogEntity>>(emptyList())
        val logs = foodLogsCollection() ?: return result
        logs.addSnapshotListener { snapshot, error ->
            if (error != null || snapshot == null) return@addSnapshotListener
            result.value = snapshot.documents.mapNotNull(::documentToFoodLog)
                .sortedByDescending { it.createdAt }
        }
        return result
    }

    private fun observeLogs(date: Long, isLogged: Boolean): LiveData<List<FoodLogEntity>> {
        val result = MutableLiveData<List<FoodLogEntity>>(emptyList())
        val logs = foodLogsCollection() ?: return result
        logs.whereEqualTo("date", date).addSnapshotListener { snapshot, error ->
            if (error != null || snapshot == null) return@addSnapshotListener
            result.value = snapshot.documents.mapNotNull(::documentToFoodLog)
                .filter { it.isLogged == isLogged }
                .sortedByDescending { it.createdAt }
        }
        return result
    }

    private fun documentToFoodLog(document: com.google.firebase.firestore.DocumentSnapshot): FoodLogEntity? {
        val name = document.getString("name") ?: return null
        return FoodLogEntity(
            firebaseId = document.id,
            foodCatalogId = document.getString("foodCatalogId") ?: "",
            name = name,
            calories = (document.getLong("calories") ?: 0L).toInt(),
            protein = document.getDouble("protein") ?: 0.0,
            carbs = document.getDouble("carbs") ?: 0.0,
            fat = document.getDouble("fat") ?: 0.0,
            date = document.getLong("date") ?: 0L,
            isLogged = document.getBoolean("isLogged") ?: false,
            createdAt = document.getLong("createdAt") ?: 0L
        )
    }

    fun logToday(todayDate: Long, onComplete: () -> Unit) {
        updateLogStatus(todayDate, fromStatus = false, toStatus = true, onComplete)
    }

    fun undoTodayLog(logDate: Long, onComplete: () -> Unit) {
        val today = normalizeDate(System.currentTimeMillis())

        if (logDate == today) {
            updateLogStatus(logDate, fromStatus = true, toStatus = false, onComplete)
        }
    }

    fun deleteLogPermanently(logDate: Long, onComplete: () -> Unit) {
        val logs = foodLogsCollection() ?: return
        logs.whereEqualTo("date", logDate).get().addOnSuccessListener { snapshot ->
            val batch = firestore.batch()
            snapshot.documents
                .filter { it.getBoolean("isLogged") == true }
                .forEach { batch.delete(it.reference) }
            batch.commit().addOnSuccessListener { onComplete() }
        }
    }

    fun clearLocalCache() {
        viewModelScope.launch(Dispatchers.IO) { dao.clearAll() }
    }

    private fun updateLogStatus(date: Long, fromStatus: Boolean, toStatus: Boolean, onComplete: () -> Unit) {
        val logs = foodLogsCollection() ?: return
        logs.whereEqualTo("date", date).get().addOnSuccessListener { snapshot ->
            val batch = firestore.batch()
            snapshot.documents
                .filter { it.getBoolean("isLogged") == fromStatus }
                .forEach { batch.update(it.reference, "isLogged", toStatus) }
            batch.commit().addOnSuccessListener { onComplete() }
        }
    }
}
