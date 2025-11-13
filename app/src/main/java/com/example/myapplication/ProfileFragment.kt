package com.example.myapplication

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.myapplication.databinding.FragmentProfileBinding

class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        loadProfileData()

        binding.btnSaveProfile.setOnClickListener {
            saveProfileAndCalculateGoal()
        }
    }

    private fun loadProfileData() {
        val sharedPreferences = activity?.getSharedPreferences("UserProfile", Context.MODE_PRIVATE) ?: return
        binding.etAge.setText(sharedPreferences.getInt("age", 0).let { if (it > 0) it.toString() else "" })
        binding.etWeight.setText(sharedPreferences.getFloat("weight", 0f).let { if (it > 0) it.toString() else "" })
        binding.etHeight.setText(sharedPreferences.getInt("height", 0).let { if (it > 0) it.toString() else "" })
    }

    private fun saveProfileAndCalculateGoal() {
        val ageStr = binding.etAge.text.toString()
        val weightStr = binding.etWeight.text.toString()
        val heightStr = binding.etHeight.text.toString()

        if (weightStr.isNotBlank()) {
            val sharedPreferences = activity?.getSharedPreferences("UserProfile", Context.MODE_PRIVATE) ?: return
            val editor = sharedPreferences.edit()

            // Salva as informações do perfil
            editor.putInt("age", ageStr.toIntOrNull() ?: 0)
            editor.putFloat("weight", weightStr.toFloatOrNull() ?: 0f)
            editor.putInt("height", heightStr.toIntOrNull() ?: 0)

            // Calcula e salva a meta diária
            val weight = weightStr.toFloat()
            val calculatedGoal = weight * 35.0f // Fórmula base
            editor.putFloat("dailyGoal", calculatedGoal)
            
            editor.apply()

            Toast.makeText(requireContext(), "Perfil salvo e meta atualizada para %.0f ml".format(calculatedGoal), Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(requireContext(), "O peso é obrigatório para calcular a meta.", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}