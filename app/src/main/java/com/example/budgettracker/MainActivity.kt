package com.example.budgettracker

import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.fragment.NavHostFragment
import com.example.budgettracker.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val navHost = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        val navController = navHost.navController

        // FAB opens AddExpenseFragment
        binding.fabAdd.setOnClickListener {
            navController.navigate(R.id.addExpenseFragment)
        }

        // Custom nav item clicks
        val navItems = listOf(
            binding.navHome     to R.id.homeFragment,
            binding.navHistory  to R.id.recentFragment,
            binding.navOverview to R.id.overviewFragment,
            binding.navProfile  to R.id.profileFragment,
        )

        fun updateSelected(destId: Int) {
            navItems.forEach { (tv, id) ->
                val active = id == destId
                tv.setTextColor(
                    if (active) getColor(R.color.green_accent)
                    else getColor(R.color.gray)
                )
            }
        }

        navItems.forEach { (tv, destId) ->
            tv.setOnClickListener {
                navController.navigate(destId)
                updateSelected(destId)
            }
        }

        // Keep nav highlight in sync when back-stack changes
        navController.addOnDestinationChangedListener { _, dest, _ ->
            updateSelected(dest.id)
        }
    }
}
