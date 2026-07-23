package com.example.bitechecktest.ui

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.bitechecktest.MainActivity
import com.example.bitechecktest.R
import com.example.bitechecktest.adapter.FoodAdapter
import com.example.bitechecktest.data.FoodLogEntity
import com.example.bitechecktest.databinding.FragmentHomeBinding
import com.example.bitechecktest.viewmodel.SharedViewModel
import com.github.mikephil.charting.animation.Easing
import com.github.mikephil.charting.data.PieData
import com.github.mikephil.charting.data.PieDataSet
import com.github.mikephil.charting.data.PieEntry
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class HomeFragment : Fragment() {

    companion object {
        private const val ARG_SHOW_ALL_LOGS = "show_all_logs"

        fun newInstance(showAllLogs: Boolean) = HomeFragment().apply {
            arguments = Bundle().apply { putBoolean(ARG_SHOW_ALL_LOGS, showAllLogs) }
        }
    }

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    private val viewModel: SharedViewModel by activityViewModels()
    private lateinit var adapter: FoodAdapter
    private var todayDate: Long = 0
    private val showAllLogs get() = arguments?.getBoolean(ARG_SHOW_ALL_LOGS) == true

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        todayDate = normalizeDate(System.currentTimeMillis())
        return binding.root
    }

    private fun normalizeDate(time: Long): Long {
        val sdf = SimpleDateFormat("yyyyMMdd", Locale.getDefault())
        return sdf.format(Date(time)).toLong()
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        setupRecyclerView()
        if (showAllLogs) {
            binding.summaryCard.visibility = View.GONE
            binding.btnLogToday.visibility = View.GONE
            binding.recyclerView.setPadding(8, 16, 8, 16)
            binding.tvEmptyState.text = "No food logs found."
        }
        observeData()
        if (!showAllLogs) setupButton()
    }

    private fun setupRecyclerView() {
        adapter = FoodAdapter(emptyList(), isRekapMode = false)
        binding.recyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerView.adapter = adapter

        val swipeToDelete = object : ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT) {
            override fun onMove(rView: RecyclerView, vHolder: RecyclerView.ViewHolder, target: RecyclerView.ViewHolder): Boolean = false

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                val food = adapter.foodList[viewHolder.adapterPosition]
                AlertDialog.Builder(requireContext())
                    .setTitle("Delete Item")
                    .setMessage("Are you sure you want to delete this item?")
                    .setPositiveButton("Yes") { _, _ ->
                        (activity as? MainActivity)?.deleteFoodWithUndo(food)
                    }
                    .setNegativeButton("Cancel") { dialog, _ ->
                        adapter.notifyItemChanged(viewHolder.adapterPosition)
                        dialog.dismiss()
                    }
                    .show()
            }
        }
        ItemTouchHelper(swipeToDelete).attachToRecyclerView(binding.recyclerView)
    }

    private fun observeData() {
        val logs = if (showAllLogs) viewModel.getAllLogs() else viewModel.getLogs(todayDate)
        logs.observe(viewLifecycleOwner) { list ->
            adapter.updateList(list)
            if (!showAllLogs) updatePieChart(list)
            binding.tvEmptyState.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
            if (!showAllLogs) binding.btnLogToday.visibility = if (list.isNotEmpty()) View.VISIBLE else View.GONE

            if (!showAllLogs) {
                val totalCalories = list.sumOf { it.calories }
                binding.tvTotalCalories.text = "$totalCalories kcal"
            }
        }
    }

    private fun setupButton() {
        binding.btnLogToday.setOnClickListener {
            AlertDialog.Builder(requireContext())
                .setTitle("Log Today's Calories")
                .setMessage("Are you sure you want to save Today's Log?")
                .setPositiveButton("Yes") { _, _ ->
                    viewModel.logToday(todayDate) {
                        requireActivity().runOnUiThread {
                            val mainActivity = activity as? MainActivity
                            // Pindah ke tab Log dan sinkronkan icon Navbar
                            mainActivity?.binding?.bottomNavigation?.bottomNavigationView?.selectedItemId = R.id.nav_log
                        }
                    }
                }
                .setNegativeButton("Cancel") { dialog, _ -> dialog.dismiss() }
                .show()
        }
    }

    private fun updatePieChart(list: List<FoodLogEntity>) {
        if (list.isEmpty()) {
            binding.pieChart.clear()
            binding.pieChart.visibility = View.GONE
            binding.llChartPlaceholder.visibility = View.VISIBLE
            return
        }

        val entries = listOf(
            PieEntry(list.sumOf { it.protein }.toFloat()),
            PieEntry(list.sumOf { it.carbs }.toFloat()),
            PieEntry(list.sumOf { it.fat }.toFloat())
        )

        val dataSet = PieDataSet(entries, "").apply {
            colors = listOf(
                android.graphics.Color.parseColor("#FF8C8C"),
                android.graphics.Color.parseColor("#FFE066"),
                android.graphics.Color.parseColor("#8CE6A3")
            )
            valueTextSize = 14f
            valueTextColor = android.graphics.Color.WHITE
        }

        binding.pieChart.apply {
            data = PieData(dataSet)
            description.isEnabled = false
            setUsePercentValues(true)
            setDrawEntryLabels(false)
            legend.isEnabled = false
            setHoleColor(android.graphics.Color.TRANSPARENT)
            visibility = View.VISIBLE
            animateY(1200, Easing.EaseInOutQuad)
            invalidate()
        }
        binding.llChartPlaceholder.visibility = View.GONE
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
