package com.example.bitechecktest.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.bitechecktest.viewmodel.SharedViewModel
import com.example.bitechecktest.adapter.FoodAdapter
import com.example.bitechecktest.databinding.FragmentFoodLogBinding
import java.util.Calendar

class FoodLogFragment : Fragment() {

    private var _binding: FragmentFoodLogBinding? = null
    private val binding get() = _binding!!

    private val viewModel: SharedViewModel by activityViewModels()
    private lateinit var adapter: FoodAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentFoodLogBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {

        adapter = FoodAdapter(
            foodList = emptyList(),
            onDeleteClicked = { viewModel.deleteLog(it) }
        )

        binding.recyclerViewLogs.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerViewLogs.adapter = adapter

        val today = getTodayDate()

        viewModel.getLogs(today).observe(viewLifecycleOwner) { logs ->
            adapter.updateList(logs)
            binding.tvLogEmptyState.visibility = if (logs.isEmpty()) View.VISIBLE else View.GONE
        }
    }

    private fun getTodayDate(): Long {
        val c = Calendar.getInstance()
        c.set(Calendar.HOUR_OF_DAY, 0)
        c.set(Calendar.MINUTE, 0)
        c.set(Calendar.SECOND, 0)
        c.set(Calendar.MILLISECOND, 0)
        return c.timeInMillis
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
