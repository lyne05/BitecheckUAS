package com.example.bitechecktest.adapter
import android.graphics.Typeface
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.widget.PopupMenu
import androidx.recyclerview.widget.RecyclerView
import com.example.bitechecktest.data.FoodLogEntity
import com.example.bitechecktest.databinding.ItemFoodEntryBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class FoodAdapter(
    var foodList: List<FoodLogEntity>,
    private val isRekapMode: Boolean = false,
    private val logDate: Long? = null,
    private val onViewAllClick: (() -> Unit)? = null,
    private val onUndoClick: (() -> Unit)? = null,
    private val onDeleteClick: (() -> Unit)? = null
) : RecyclerView.Adapter<FoodAdapter.FoodViewHolder>() {

    class FoodViewHolder(val binding: ItemFoodEntryBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FoodViewHolder {
        val binding = ItemFoodEntryBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return FoodViewHolder(binding)
    }

    override fun onBindViewHolder(holder: FoodViewHolder, position: Int) {
        if (isRekapMode) {
            val sdf = SimpleDateFormat("EEEE, dd MMM yyyy", Locale.getDefault())
            val totalCalories = foodList.sumOf { it.calories }

            holder.binding.tvTitle.text = sdf.format(Date())
            holder.binding.tvTitle.setTypeface(null, Typeface.NORMAL)
            holder.binding.tvTitle.textSize = 14f

            holder.binding.tvSubtitle.text = "Total log: $totalCalories kcal"
            holder.binding.tvSubtitle.setTypeface(null, Typeface.BOLD)
            holder.binding.tvSubtitle.textSize = 18f

            holder.binding.btnMenuMore.visibility = View.VISIBLE
            holder.binding.btnMenuMore.setOnClickListener { view ->
                val popup = PopupMenu(view.context, view)

                val today = SimpleDateFormat("yyyyMMdd", Locale.getDefault()).format(Date()).toLong()
                val isToday = logDate == today

                popup.menu.add("View All")
                if (isToday) {
                    popup.menu.add("Undo")
                }
                popup.menu.add("Delete")

                popup.setOnMenuItemClickListener { menuItem ->
                    when (menuItem.title) {
                        "View All" -> {
                            onViewAllClick?.invoke()
                            true
                        }
                        "Undo" -> {
                            onUndoClick?.invoke()
                            true
                        }
                        "Delete" -> {
                            onDeleteClick?.invoke()
                            true
                        }
                        else -> false
                    }
                }
                popup.show()
            }
        } else {
            val food = foodList[position]

            holder.binding.tvTitle.text = food.name
            holder.binding.tvTitle.setTypeface(null, Typeface.BOLD)
            holder.binding.tvTitle.textSize = 16f

            holder.binding.tvSubtitle.text = "${food.calories} kcal\nP: ${food.protein}g C: ${food.carbs}g F: ${food.fat}g"
            holder.binding.tvSubtitle.setTypeface(null, Typeface.NORMAL)
            holder.binding.tvSubtitle.textSize = 14f
            holder.binding.tvSubtitle.setLineSpacing(8f, 1.0f)

            holder.binding.btnMenuMore.visibility = View.GONE
        }
    }

    override fun getItemCount(): Int = if (isRekapMode) (if (foodList.isNotEmpty()) 1 else 0) else foodList.size

    fun updateList(newList: List<FoodLogEntity>) {
        foodList = newList
        notifyDataSetChanged()
    }
}
