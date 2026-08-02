package com.example.materialclock.ui.clock

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.materialclock.databinding.FragmentClockBinding
import java.text.SimpleDateFormat
import java.util.*

class ClockFragment : Fragment() {

    private var _binding: FragmentClockBinding? = null
    private val binding get() = _binding!!
    private val handler = Handler(Looper.getMainLooper())

    private val timeZones = listOf(
        Triple("New York",  TimeZone.getTimeZone("America/New_York"),    false),
        Triple("London",    TimeZone.getTimeZone("Europe/London"),        false),
        Triple("Dubai",     TimeZone.getTimeZone("Asia/Dubai"),           false),
        Triple("Tokyo",     TimeZone.getTimeZone("Asia/Tokyo"),           false),
        Triple("Sydney",    TimeZone.getTimeZone("Australia/Sydney"),     false),
        Triple("Los Angeles", TimeZone.getTimeZone("America/Los_Angeles"),false),
        Triple("Paris",     TimeZone.getTimeZone("Europe/Paris"),         false)
    )

    private val updateRunnable = object : Runnable {
        override fun run() {
            updateAllClocks()
            handler.postDelayed(this, 1000)
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentClockBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.recyclerView.adapter = WorldClockAdapter(timeZones)
        handler.post(updateRunnable)
    }

    private fun updateAllClocks() {
        val now         = Date()
        val timeSdf     = SimpleDateFormat("hh:mm", Locale.getDefault())
        val amPmSdf     = SimpleDateFormat("a",     Locale.getDefault())
        val dateSdf     = SimpleDateFormat("EEEE, MMMM d", Locale.getDefault())
        val secSdf      = SimpleDateFormat("ss",    Locale.getDefault())

        binding.localTime.text    = timeSdf.format(now)
        binding.localAmPm.text    = amPmSdf.format(now)
        binding.localDate.text    = dateSdf.format(now)
        binding.localSeconds.text = ":${secSdf.format(now)}"

        (binding.recyclerView.adapter as? WorldClockAdapter)?.notifyDataSetChanged()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        handler.removeCallbacks(updateRunnable)
        _binding = null
    }
}
