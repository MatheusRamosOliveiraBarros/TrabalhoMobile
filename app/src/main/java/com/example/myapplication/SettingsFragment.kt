package com.example.myapplication

import android.app.TimePickerDialog
import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.myapplication.databinding.FragmentSettingsBinding
import java.util.Calendar

class SettingsFragment : Fragment() {

    private var _binding: FragmentSettingsBinding? = null
    private val binding get() = _binding!!

    private var startHour: Int = 8
    private var endHour: Int = 22

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSettingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.rvSchedule.layoutManager = LinearLayoutManager(requireContext())

        binding.etStartTime.setOnClickListener { showTimePicker(true) }
        binding.etEndTime.setOnClickListener { showTimePicker(false) }
        binding.btnCalculateSchedule.setOnClickListener { calculateSchedule() }

        updateTimeEditTexts()
    }

    private fun showTimePicker(isStartTime: Boolean) {
        val calendar = Calendar.getInstance()
        val currentHour = if (isStartTime) startHour else endHour

        TimePickerDialog(
            requireContext(),
            { _, hourOfDay, _ ->
                if (isStartTime) {
                    startHour = hourOfDay
                } else {
                    endHour = hourOfDay
                }
                updateTimeEditTexts()
            },
            currentHour, 0, true
        ).show()
    }

    private fun updateTimeEditTexts() {
        binding.etStartTime.setText(String.format("%02d:00", startHour))
        binding.etEndTime.setText(String.format("%02d:00", endHour))
    }

    private fun calculateSchedule() {
        // CORREÇÃO: Lê a meta correta que foi salva pelo ProfileFragment
        val sharedPreferences = requireActivity().getSharedPreferences("UserProfile", Context.MODE_PRIVATE)
        val dailyGoalInMl = sharedPreferences.getFloat("dailyGoal", 2000f).toDouble()

        if (startHour >= endHour) {
            binding.tvScheduleHeader.text = "A hora de fim deve ser maior que a de início."
            binding.rvSchedule.adapter = ScheduleAdapter(emptyList())
        } else {
            val durationInHours = endHour - startHour
            val mlPerHour = dailyGoalInMl / durationInHours

            binding.tvScheduleHeader.text = String.format("Beba aproximadamente %.0fml por hora", mlPerHour)

            val scheduleItems = mutableListOf<ScheduleItem>()
            for (hour in startHour until endHour) {
                val time = String.format("%02d:00", hour)
                val amount = String.format("Beba %.0fml", mlPerHour)
                scheduleItems.add(ScheduleItem(time, amount))
            }
            binding.rvSchedule.adapter = ScheduleAdapter(scheduleItems)
        }

        binding.cardResult.alpha = 0f
        binding.cardResult.visibility = View.VISIBLE
        binding.cardResult.animate()
            .alpha(1f)
            .setDuration(500)
            .setListener(null)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}