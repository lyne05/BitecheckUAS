package com.example.bitechecktest.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.bitechecktest.data.FoodLogEntity
import com.example.bitechecktest.databinding.ItemDailyLogBinding

class LogAdapter(
    private var logs: List<FoodLogEntity>
) : RecyclerView.Adapter<LogAdapter.LogViewHolder>() {

    class LogViewHolder(val binding: ItemDailyLogBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LogViewHolder {
        val binding = ItemDailyLogBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return LogViewHolder(binding)
    }

    override fun onBindViewHolder(holder: LogViewHolder, position: Int) {
        val data = logs[position]
        holder.binding.foodName.text = data.name
        holder.binding.foodCal.text = "${data.calories} kcal"
        holder.binding.foodMacro.text =
            "P: ${data.protein}g | C: ${data.carbs}g | F: ${data.fat}g"
    }

    override fun getItemCount(): Int = logs.size

    fun updateList(newLogs: List<FoodLogEntity>) {
        logs = newLogs
        notifyDataSetChanged()
    }
}
