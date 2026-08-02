package com.example.materialclock

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.example.materialclock.ui.alarm.AlarmFragment
import com.example.materialclock.ui.clock.ClockFragment
import com.example.materialclock.ui.stopwatch.StopwatchFragment
import com.example.materialclock.ui.timer.TimerFragment
import com.example.materialclock.ui.bedtime.BedtimeFragment

class ClockPagerAdapter(fragmentActivity: FragmentActivity) : FragmentStateAdapter(fragmentActivity) {

    override fun getItemCount(): Int = 5

    override fun createFragment(position: Int): Fragment {
        return when (position) {
            0 -> AlarmFragment()
            1 -> ClockFragment()
            2 -> TimerFragment()
            3 -> StopwatchFragment()
            4 -> BedtimeFragment()
            else -> ClockFragment()
        }
    }
}
