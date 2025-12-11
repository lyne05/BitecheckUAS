package com.example.bitechecktest.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.bitechecktest.data.FoodLogEntity
import com.example.bitechecktest.databinding.ItemFoodEntryBinding

class FoodAdapter(
    private var foodList: List<FoodLogEntity>,
    private val onDeleteClicked: (FoodLogEntity) -> Unit
) : RecyclerView.Adapter<FoodAdapter.FoodViewHolder>() {

    class FoodViewHolder(val binding: ItemFoodEntryBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FoodViewHolder {
        val binding = ItemFoodEntryBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return FoodViewHolder(binding)
    }

    override fun onBindViewHolder(holder: FoodViewHolder, position: Int) {
        val food = foodList[position]
        holder.binding.tvFoodName.text = food.name
        holder.binding.tvCalories.text = "${food.calories} kcal"
        holder.binding.tvMacros.text = "P: ${food.protein}g  C: ${food.carbs}g  F: ${food.fat}g"
        holder.binding.btnDelete.setOnClickListener {
            onDeleteClicked(food)
        }
    }

    override fun getItemCount(): Int = foodList.size

    fun updateList(newList: List<FoodLogEntity>) {
        foodList = newList
        notifyDataSetChanged()
    }
}
