package com.example.materialclock.ui.stopwatch

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.materialclock.databinding.ItemLapBinding

class LapAdapter(private val laps: List<LapItem>) : RecyclerView.Adapter<LapAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: ItemLapBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemLapBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val lap = laps[position]
        holder.binding.lapNumber.text = "Lap ${lap.lapNumber}"
        holder.binding.splitTime.text = lap.splitTime
        holder.binding.totalTime.text = lap.totalTime
    }

    override fun getItemCount() = laps.size
}
