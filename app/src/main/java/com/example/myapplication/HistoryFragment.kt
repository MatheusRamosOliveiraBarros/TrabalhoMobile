package com.example.myapplication

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.myapplication.databinding.FragmentHistoryBinding
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.random.Random

class HistoryFragment : Fragment() {

    private var _binding: FragmentHistoryBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHistoryBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.rvHistory.layoutManager = LinearLayoutManager(requireContext())

        val fakeHistory = createFakeHistoryData()
        binding.rvHistory.adapter = HistoryAdapter(fakeHistory)
    }

    private fun createFakeHistoryData(): List<HistoryItem> {
        val sharedPreferences = activity?.getSharedPreferences("UserProfile", Context.MODE_PRIVATE)
        val dailyGoal = sharedPreferences?.getFloat("dailyGoal", 2000f) ?: 2000f

        val historyList = mutableListOf<HistoryItem>()
        val calendar = Calendar.getInstance()
        val dateFormat = SimpleDateFormat("dd 'de' MMM, yyyy", Locale.getDefault())

        for (i in 1..30) { // Gera dados para os últimos 30 dias
            calendar.add(Calendar.DAY_OF_YEAR, -1)
            val date = dateFormat.format(calendar.time)
            
            // Garante que metade das metas sejam batidas e metade não
            val goalMet = i % 2 == 0
            val consumption: Float
            if (goalMet) {
                consumption = Random.nextFloat() * (dailyGoal * 0.5f) + dailyGoal // Entre 100% e 150% da meta
            } else {
                consumption = Random.nextFloat() * (dailyGoal * 0.5f) + (dailyGoal * 0.4f) // Entre 40% e 90% da meta
            }
            
            val consumptionText = String.format(Locale.getDefault(), "%.0f / %.0f ml", consumption, dailyGoal)
            historyList.add(HistoryItem(date, consumptionText, goalMet))
        }
        return historyList
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}