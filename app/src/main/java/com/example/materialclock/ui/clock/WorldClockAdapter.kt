package com.example.materialclock.ui.clock

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.materialclock.R
import com.example.materialclock.databinding.ItemWorldClockBinding
import java.text.SimpleDateFormat
import java.util.*

class WorldClockAdapter(
    private val timeZones: List<Triple<String, TimeZone, Boolean>>
) : RecyclerView.Adapter<WorldClockAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: ItemWorldClockBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemWorldClockBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val (city, zone, _) = timeZones[position]
        val sdf     = SimpleDateFormat("hh:mm a", Locale.getDefault()).also { it.timeZone = zone }
        val dateSdf = SimpleDateFormat("EEE, MMM d", Locale.getDefault()).also { it.timeZone = zone }
        val now     = Date()

        holder.binding.cityName.text = city
        holder.binding.timeText.text = sdf.format(now)
        holder.binding.dateText.text = dateSdf.format(now)

        val cal      = Calendar.getInstance(zone)
        val hour     = cal.get(Calendar.HOUR_OF_DAY)
        val localMs  = Calendar.getInstance().timeInMillis
        val diffHrs  = ((cal.timeInMillis - localMs) / 3_600_000L).toInt()
        holder.binding.timeDiff.text = when {
            diffHrs == 0 -> "Same time"
            diffHrs > 0  -> "+$diffHrs hrs"
            else         -> "$diffHrs hrs"
        }

        // Fix: use correct day/night icons
        val isNight = hour < 6 || hour >= 20
        holder.binding.dayNightIcon.setImageResource(
            if (isNight) R.drawable.ic_bedtime else R.drawable.ic_day
        )
    }

    override fun getItemCount() = timeZones.size
}
