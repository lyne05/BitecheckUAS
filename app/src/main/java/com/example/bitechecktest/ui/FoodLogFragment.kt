package com.example.bitechecktest.ui

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.bitechecktest.adapter.FoodAdapter
import com.example.bitechecktest.databinding.FragmentFoodLogBinding
import com.example.bitechecktest.viewmodel.SharedViewModel
import com.example.bitechecktest.MainActivity
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class FoodLogFragment : Fragment() {

    private var _binding: FragmentFoodLogBinding? = null
    private val binding get() = _binding!!

    private val viewModel: SharedViewModel by activityViewModels()
    private lateinit var adapter: FoodAdapter
    private var todayDate: Long = 0

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentFoodLogBinding.inflate(inflater, container, false)
        todayDate = normalizeDate(System.currentTimeMillis())
        return binding.root
    }

    private fun normalizeDate(time: Long): Long {
        val sdf = SimpleDateFormat("yyyyMMdd", Locale.getDefault())
        return sdf.format(Date(time)).toLong()
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        adapter = FoodAdapter(
            foodList = emptyList(),
            isRekapMode = true,
            logDate = todayDate,
            onViewAllClick = { (activity as? MainActivity)?.openAllLogs() },
            onUndoClick = { showUndoConfirmationDialog() },
            onDeleteClick = { showDeleteConfirmationDialog() }
        )

        binding.recyclerViewLogs.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerViewLogs.adapter = adapter
        observeLogs()
    }

    private fun observeLogs() {
        viewModel.getFinalLogs(todayDate).observe(viewLifecycleOwner) { logs ->
            adapter.updateList(logs)
            if (_binding != null) {
                binding.tvLogEmptyState.visibility = if (logs.isEmpty()) View.VISIBLE else View.GONE
            }
        }
    }

    private fun showUndoConfirmationDialog() {
        if (todayDate != normalizeDate(System.currentTimeMillis())) {
            android.widget.Toast.makeText(requireContext(), "Only today's log can be undone.", android.widget.Toast.LENGTH_SHORT).show()
            return
        }
        AlertDialog.Builder(requireContext())
            .setTitle("Undo Log")
            .setMessage("Are you sure you want to undo today's log?")
            .setPositiveButton("Yes") { _, _ ->
                viewModel.undoTodayLog(todayDate) {}
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showDeleteConfirmationDialog() {
        val currentLogs = adapter.foodList

        AlertDialog.Builder(requireContext())
            .setTitle("Delete Log")
            .setMessage("Are you sure you want to delete the log permanently?")
            .setPositiveButton("Yes") { _, _ ->
                (activity as MainActivity).deleteFinalLogWithUndo(todayDate, currentLogs)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
