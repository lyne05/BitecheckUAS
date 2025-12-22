package com.example.bitechecktest.ui

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.bitechecktest.MainActivity
import com.example.bitechecktest.databinding.ActivityAddEditFoodBinding

class AddEditFoodActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddEditFoodBinding

    companion object {
        const val EXTRA_FOOD_NAME = "EXTRA_FOOD_NAME"
        const val EXTRA_CALORIES = "EXTRA_CALORIES"
        const val EXTRA_PROTEIN = "EXTRA_PROTEIN"
        const val EXTRA_CARBS = "EXTRA_CARBS"
        const val EXTRA_FAT = "EXTRA_FAT"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddEditFoodBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.toolbar.setNavigationOnClickListener {
            finish()
        }

        binding.btnSave.setOnClickListener { saveFood() }

        binding.btnCamera.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java).apply {
                putExtra("NAVIGATE_TO", "SCAN_FRAGMENT")
                flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            }
            startActivity(intent)
        }

        binding.btnAiChat.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java).apply {
                putExtra("NAVIGATE_TO", "AI_CHAT_FRAGMENT")
                flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            }
            startActivity(intent)
        }
    }

    private fun saveFood() {
        val foodName = binding.etFoodName.text.toString()
        val calories = binding.etCalories.text.toString().toIntOrNull() ?: 0
        val protein = binding.etProtein.text.toString().toDoubleOrNull() ?: 0.0
        val carbs = binding.etCarbs.text.toString().toDoubleOrNull() ?: 0.0
        val fat = binding.etFat.text.toString().toDoubleOrNull() ?: 0.0

        if (foodName.isBlank()) {
            Toast.makeText(this, "Food name cannot be empty.", Toast.LENGTH_SHORT).show()
            return
        }

        Toast.makeText(this, "Data saved successfully", Toast.LENGTH_SHORT).show()

        val resultIntent = Intent().apply {
            putExtra(EXTRA_FOOD_NAME, foodName)
            putExtra(EXTRA_CALORIES, calories)
            putExtra(EXTRA_PROTEIN, protein)
            putExtra(EXTRA_CARBS, carbs)
            putExtra(EXTRA_FAT, fat)
        }

        setResult(RESULT_OK, resultIntent)
        finish()
    }
}
