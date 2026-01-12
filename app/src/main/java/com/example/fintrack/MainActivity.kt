package com.example.fintrack

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.example.fintrack.ui.calendar.CalendarFragment
import com.example.fintrack.ui.home.HomeFragment
import com.example.fintrack.ui.home.UpcomingFragment
import com.example.fintrack.ui.stats.StatsFragment
import com.google.android.material.bottomnavigation.BottomNavigationView

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val bottomNav = findViewById<BottomNavigationView>(R.id.bottomNavigation)
        
        if (savedInstanceState == null) {
            loadFragment(HomeFragment(), "home")
        }

        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> loadFragment(HomeFragment(), "home")
                R.id.nav_calendar -> loadFragment(CalendarFragment(), "calendar")
                R.id.nav_upcoming -> loadFragment(UpcomingFragment(), "upcoming")
                R.id.nav_stats -> loadFragment(StatsFragment(), "stats")
            }
            true
        }
    }

    private fun loadFragment(fragment: Fragment, tag: String) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.container, fragment, tag)
            .commit()
    }
}
