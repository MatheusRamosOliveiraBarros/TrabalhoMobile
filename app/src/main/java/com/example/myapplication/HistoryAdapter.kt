package com.example.myapplication

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

data class HistoryItem(val date: String, val consumption: String, val goalMet: Boolean)

class HistoryAdapter(private val items: List<HistoryItem>) : RecyclerView.Adapter<HistoryAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val dateTextView: TextView = view.findViewById(R.id.tv_history_date)
        val consumptionTextView: TextView = view.findViewById(R.id.tv_history_consumption)
        val statusIcon: ImageView = view.findViewById(R.id.iv_status_icon)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.history_item, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]
        holder.dateTextView.text = item.date
        holder.consumptionTextView.text = item.consumption

        if (item.goalMet) {
            holder.statusIcon.setImageResource(R.drawable.ic_check_circle)
            holder.consumptionTextView.setTextColor(Color.parseColor("#4CAF50")) // Verde
        } else {
            holder.statusIcon.setImageResource(R.drawable.ic_cancel)
            holder.consumptionTextView.setTextColor(Color.parseColor("#F44336")) // Vermelho
        }
    }

    override fun getItemCount() = items.size
}