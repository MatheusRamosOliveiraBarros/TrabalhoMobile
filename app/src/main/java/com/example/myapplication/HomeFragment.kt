package com.example.myapplication

import android.animation.ObjectAnimator
import android.content.Context
import android.os.Bundle
import android.text.InputType
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import com.example.myapplication.databinding.FragmentHomeBinding
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

data class DailyProgress(var consumed: Double = 0.0, val history: MutableList<Double> = mutableListOf())

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private var dailyGoalInMl = 2000.0
    private val calendar: Calendar = Calendar.getInstance()
    private val progressByDate = mutableMapOf<String, DailyProgress>()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        addClickAnimation(binding.btnAdd100ml, binding.btnAdd200ml, binding.btnAdd300ml, binding.btnAdd500ml, binding.btnAddCustom, binding.btnUndo, binding.ivArrowLeft, binding.ivArrowRight)

        binding.btnAdd100ml.setOnClickListener { addWater(100.0) }
        binding.btnAdd200ml.setOnClickListener { addWater(200.0) }
        binding.btnAdd300ml.setOnClickListener { addWater(300.0) }
        binding.btnAdd500ml.setOnClickListener { addWater(500.0) }
        binding.btnAddCustom.setOnClickListener { showAddCustomAmountDialog() }
        binding.btnUndo.setOnClickListener { undoLast() }

        binding.ivArrowLeft.setOnClickListener { changeDay(-1) }
        binding.ivArrowRight.setOnClickListener { changeDay(1) }
    }

    override fun onResume() {
        super.onResume()
        loadGoalFromPrefs()
        updateDateDisplay()
        loadDataForCurrentDate()
    }

    private fun showAddCustomAmountDialog() {
        val builder = AlertDialog.Builder(requireContext())
        builder.setTitle("Adicionar Valor Personalizado")

        val input = EditText(requireContext())
        input.inputType = InputType.TYPE_CLASS_NUMBER
        input.hint = "Quantidade em ml"
        builder.setView(input)

        builder.setPositiveButton("Adicionar") { _, _ ->
            val amountStr = input.text.toString()
            if (amountStr.isNotBlank()) {
                addWater(amountStr.toDouble())
            }
        }
        builder.setNegativeButton("Cancelar", null)

        builder.show()
    }

    private fun loadGoalFromPrefs() {
        val sharedPreferences = activity?.getSharedPreferences("UserProfile", Context.MODE_PRIVATE) ?: return
        dailyGoalInMl = sharedPreferences.getFloat("dailyGoal", 2000f).toDouble()
    }

    private fun getDateKey(): String {
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        return dateFormat.format(calendar.time)
    }

    private fun changeDay(amount: Int) {
        binding.root.animate().alpha(0.5f).setDuration(150).withEndAction {
            calendar.add(Calendar.DAY_OF_YEAR, amount)
            updateDateDisplay()
            loadDataForCurrentDate()
            binding.root.animate().alpha(1f).setDuration(150).start()
        }.start()
    }

    private fun updateDateDisplay() {
        val dateFormat = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
        binding.tvCurrentDate.text = dateFormat.format(calendar.time)
    }

    private fun loadDataForCurrentDate() {
        val dateKey = getDateKey()
        val currentProgress = progressByDate.getOrPut(dateKey) { DailyProgress() }
        updateUI(currentProgress, false)
    }

    private fun addWater(amount: Double) {
        val dateKey = getDateKey()
        val currentProgress = progressByDate.getOrPut(dateKey) { DailyProgress() }
        currentProgress.consumed += amount
        currentProgress.history.add(amount)
        updateUI(currentProgress, true)
    }

    private fun undoLast() {
        val dateKey = getDateKey()
        val currentProgress = progressByDate[dateKey] ?: return
        if (currentProgress.history.isNotEmpty()) {
            val lastAmount = currentProgress.history.removeAt(currentProgress.history.size - 1)
            currentProgress.consumed -= lastAmount
            updateUI(currentProgress, true)
        }
    }

    private fun updateUI(progress: DailyProgress, animate: Boolean) {
        val achievedPercentage = if (dailyGoalInMl > 0) (progress.consumed / dailyGoalInMl * 100).toInt() else 0
        val toGoInMl = (dailyGoalInMl - progress.consumed).coerceAtLeast(0.0)

        binding.tvProgressPercentage.text = String.format(Locale.getDefault(), "%d%%", achievedPercentage)
        binding.tvDailyGoalValue.text = String.format(Locale.getDefault(), "%.0f ml", dailyGoalInMl)
        binding.tvAchievedValue.text = String.format(Locale.getDefault(), "%.0f ml", progress.consumed)
        binding.tvToGoValue.text = String.format(Locale.getDefault(), "%.0f ml", toGoInMl)

        if (animate) {
            val currentProgressOnBar = binding.progressCircular.progress
            ObjectAnimator.ofInt(binding.progressCircular, "progress", currentProgressOnBar, achievedPercentage)
                .setDuration(500)
                .start()
        } else {
            binding.progressCircular.progress = achievedPercentage
        }
    }
    
    private fun addClickAnimation(vararg views: View) {
        views.forEach { view ->
            view.setOnTouchListener { v, event ->
                when (event.action) {
                    MotionEvent.ACTION_DOWN -> v.animate().scaleX(0.9f).scaleY(0.9f).setDuration(100).start()
                    MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> v.animate().scaleX(1f).scaleY(1f).setDuration(100).start()
                }
                false
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}