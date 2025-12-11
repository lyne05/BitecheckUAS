package com.example.bitechecktest

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.MenuItem
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.fragment.app.commit
import com.example.bitechecktest.databinding.ActionLogoutLayoutBinding
import com.example.bitechecktest.databinding.ActivityMainBinding
import com.example.bitechecktest.ui.AddEditFoodActivity
import com.example.bitechecktest.ui.AiChatFragment
import com.example.bitechecktest.ui.FoodLogFragment
import com.example.bitechecktest.ui.HomeFragment
import com.example.bitechecktest.ui.ScanFragment
import com.example.bitechecktest.ui.LoginActivity

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var logoutBinding: ActionLogoutLayoutBinding
    private val requestCodeNotification = 1001

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupToolbar()
        setupBottomNavigation()
        checkNotificationPermission()

        handleNavigationIntent(intent)

        if (savedInstanceState == null && intent.getStringExtra("NAVIGATE_TO") == null) {
            openHomeFragment()
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleNavigationIntent(intent)
    }

    private fun handleNavigationIntent(intent: Intent?) {
        val navigateTo = intent?.getStringExtra("NAVIGATE_TO") ?: return

        when (navigateTo) {
            "SCAN_FRAGMENT" -> {
                binding.bottomNavigation.bottomNavigationView.selectedItemId = R.id.nav_scan
                openScanFragment()
            }
            "AI_CHAT_FRAGMENT" -> {
                binding.bottomNavigation.bottomNavigationView.selectedItemId = R.id.nav_chat
                openChatFragment()
            }
            "LOG_FRAGMENT" -> {
                binding.bottomNavigation.bottomNavigationView.selectedItemId = R.id.nav_log
                openFoodLogFragment()
            }
        }

        intent.removeExtra("NAVIGATE_TO")
    }

    private fun setupToolbar() {
        binding.toolbar.inflateMenu(R.menu.main_toolbar_menu)

        val logoutItem: MenuItem? = binding.toolbar.menu.findItem(R.id.action_logout)
        val logoutView = LayoutInflater.from(this)
            .inflate(R.layout.action_logout_layout, null, false)

        logoutItem?.actionView = logoutView
        logoutBinding = ActionLogoutLayoutBinding.bind(logoutView)

        logoutBinding.ivLogout.setOnClickListener {
            val intent = Intent(this, LoginActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            }
            startActivity(intent)
            finish()
        }
    }

    private fun setupBottomNavigation() {
        binding.bottomNavigation.bottomNavigationView.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> {
                    openHomeFragment()
                    true
                }
                R.id.nav_log -> {
                    openFoodLogFragment()
                    true
                }
                R.id.nav_scan -> {
                    openScanFragment()
                    true
                }
                R.id.nav_chat -> {
                    openChatFragment()
                    true
                }
                else -> false
            }
        }

        binding.bottomNavigation.fab.setOnClickListener {
            startActivity(Intent(this, AddEditFoodActivity::class.java))
        }
    }

    private fun openHomeFragment() {
        binding.toolbar.title = "Home"
        supportFragmentManager.commit {
            setReorderingAllowed(true)
            replace(R.id.fragment_container, HomeFragment())
        }
    }

    private fun openFoodLogFragment() {
        binding.toolbar.title = "Food Log"
        supportFragmentManager.commit {
            setReorderingAllowed(true)
            replace(R.id.fragment_container, FoodLogFragment())
        }
    }

    private fun openScanFragment() {
        binding.toolbar.title = "Scan Food"
        supportFragmentManager.commit {
            setReorderingAllowed(true)
            replace(R.id.fragment_container, ScanFragment())
        }
    }

    private fun openChatFragment() {
        binding.toolbar.title = "AI Chat"
        supportFragmentManager.commit {
            setReorderingAllowed(true)
            replace(R.id.fragment_container, AiChatFragment())
        }
    }

    private fun checkNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED

            if (!granted) {
                ActivityCompat.requestPermissions(
                    this,
                    arrayOf(Manifest.permission.POST_NOTIFICATIONS),
                    requestCodeNotification
                )
            }
        }
    }
}
