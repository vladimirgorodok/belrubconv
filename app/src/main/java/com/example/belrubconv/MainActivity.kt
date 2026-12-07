package com.example.belrubconv

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.example.belrubconv.databinding.ActivityMainBinding
import com.example.belrubconv.update.UpdateNotificationManager
import com.example.belrubconv.update.UpdateScheduler
import com.example.belrubconv.utils.Logger
import com.google.android.material.bottomnavigation.BottomNavigationView

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Logger.info("BelRubConv app started")

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        UpdateNotificationManager.createChannels(this)

        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        val navController = navHostFragment.navController

        val bottomNavigationView = findViewById<BottomNavigationView>(R.id.bottom_navigation)
        bottomNavigationView.setupWithNavController(navController)

        // Планируем фоновые проверки обновлений (идемпотентно)
        UpdateScheduler(this).schedulePeriodicUpdateChecks()
    }
}
