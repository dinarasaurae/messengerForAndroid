package com.example.messengerapp

import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.NavigationUI
import androidx.navigation.ui.setupActionBarWithNavController
import androidx.navigation.ui.setupWithNavController
import com.example.messengerapp.databinding.ActivityMainBinding
import com.example.messengerapp.service.NetworkStatusService
import com.example.messengerapp.service.PermissionService
import com.example.messengerapp.utils.PreferencesManager

class MainActivity : AppCompatActivity() {

    private lateinit var appBarConfiguration: AppBarConfiguration
    private lateinit var binding: ActivityMainBinding
    private val tag = "MainActivityLifecycle"
    private lateinit var navController: NavController
    private lateinit var networkStatusService: NetworkStatusService

    override fun onCreate(savedInstanceState: Bundle?) {
        val preferencesManager = PreferencesManager(this)
        val savedThemeMode = preferencesManager.getThemeMode()
        AppCompatDelegate.setDefaultNightMode(savedThemeMode)

        super.onCreate(savedInstanceState)
        Log.d(tag, "onCreate called")

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        requestPermissions()

        initializeServices()

        setSupportActionBar(binding.toolbar)
        
        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment_content_main) as NavHostFragment
        navController = navHostFragment.navController

        appBarConfiguration = AppBarConfiguration(
            setOf(
                R.id.nav_chats, R.id.nav_feed, R.id.nav_profile, R.id.nav_settings
            )
        )
        setupActionBarWithNavController(navController, appBarConfiguration)
        binding.bottomNavView.setupWithNavController(navController)

        binding.fab.setOnClickListener {
            triggerManualSync()
        }

        navController.addOnDestinationChangedListener { _, destination, _ ->
            when (destination.id) {
                R.id.nav_feed -> binding.fab.show()
                else -> binding.fab.hide()
            }
        }

        binding.bottomNavView.setOnItemReselectedListener { item ->
            when (item.itemId) {
                R.id.nav_feed -> {
                    val hostFragment = supportFragmentManager.findFragmentById(R.id.nav_host_fragment_content_main)
                    val currentFragment = hostFragment?.childFragmentManager?.fragments?.firstOrNull()
                    if (currentFragment is com.example.messengerapp.ui.feed.FeedFragment) {
                        currentFragment.refreshFeedFromNavigation()
                    }
                }
            }
        }
    }

    private fun requestPermissions() {
        PermissionService.requestNecessaryPermissions(
            activity = this,
            onAllPermissionsGranted = {
                Log.d(tag, "All permissions granted - starting services")
                startBackgroundServices()
            }
        )
    }

    private fun initializeServices() {
        networkStatusService = NetworkStatusService(this)

        networkStatusService.isOnline.observe(this) { isOnline ->
            Log.d(tag, "Network status changed: $isOnline")
        }
    }

    private fun startBackgroundServices() {
        setupWorkManager()
        Log.d(tag, "Background services ready (WorkManager enabled)")
    }

    private fun setupWorkManager() {
        val syncWorkRequest = androidx.work.PeriodicWorkRequestBuilder<com.example.messengerapp.service.SyncMessagesWorker>(
            15, java.util.concurrent.TimeUnit.MINUTES
        ).build()

        androidx.work.WorkManager.getInstance(this)
            .enqueueUniquePeriodicWork(
                "sync_messages",
                androidx.work.ExistingPeriodicWorkPolicy.KEEP,
                syncWorkRequest
            )

        Log.d(tag, "WorkManager periodic sync scheduled every 15 minutes")
    }

    override fun onCreateOptionsMenu(menu: android.view.Menu?): Boolean {
        menuInflater.inflate(R.menu.main, menu)
        return true
    }

    override fun onOptionsItemSelected(item: android.view.MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_test_notification -> {
                Log.d(tag, "Testing notification...")
                com.example.messengerapp.service.NotificationService.showTestNotification(this)
                android.widget.Toast.makeText(this, "Запущен тест уведомлений", android.widget.Toast.LENGTH_SHORT).show()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        if (::networkStatusService.isInitialized) {
            networkStatusService.destroy()
        }
        Log.d(tag, "onDestroy called")
    }

    override fun onSupportNavigateUp(): Boolean {
        return NavigationUI.navigateUp(navController, appBarConfiguration) || super.onSupportNavigateUp()
    }

    override fun onStart() {
        super.onStart()
        Log.d(tag, "onStart called")
    }

    override fun onResume() {
        super.onResume()
        Log.d(tag, "onResume called")
    }

    override fun onPause() {
        super.onPause()
        Log.d(tag, "onPause called")
    }

    override fun onStop() {
        super.onStop()
        Log.d(tag, "onStop called")
    }

    private fun triggerManualSync() {
        Log.d(tag, "Manual sync triggered from FAB")

        val hostFragment = supportFragmentManager.findFragmentById(R.id.nav_host_fragment_content_main)
        val currentFragment = hostFragment?.childFragmentManager?.fragments?.firstOrNull()

        if (currentFragment is com.example.messengerapp.ui.feed.FeedFragment) {
            currentFragment.triggerManualRefresh()
        } else {
            Log.w(tag, "Cannot trigger manual sync - not in FeedFragment")
            android.widget.Toast.makeText(this, "Manual sync only available in Feed", android.widget.Toast.LENGTH_SHORT).show()
        }
    }

}