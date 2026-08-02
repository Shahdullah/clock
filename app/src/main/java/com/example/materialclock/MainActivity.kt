package com.example.materialclock

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.materialclock.databinding.ActivityMainBinding
import com.google.android.material.tabs.TabLayoutMediator

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val adapter = ClockPagerAdapter(this)
        binding.viewPager.adapter = adapter
        binding.viewPager.offscreenPageLimit = 4

        TabLayoutMediator(binding.tabLayout, binding.viewPager) { tab, position ->
            when (position) {
                0 -> { tab.setIcon(R.drawable.ic_alarm);     tab.text = "Alarm"     }
                1 -> { tab.setIcon(R.drawable.ic_clock);     tab.text = "Clock"     }
                2 -> { tab.setIcon(R.drawable.ic_hourglass); tab.text = "Timer"     }
                3 -> { tab.setIcon(R.drawable.ic_stopwatch); tab.text = "Stopwatch" }
                4 -> { tab.setIcon(R.drawable.ic_bedtime);   tab.text = "Bedtime"   }
            }
        }.attach()
    }
}
