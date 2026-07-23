package com.example.bitechecktest

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.MenuItem
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.OnBackPressedCallback
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.fragment.app.commit
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ProcessLifecycleOwner
import androidx.appcompat.app.AlertDialog
import com.example.bitechecktest.data.FoodLogEntity
import com.example.bitechecktest.data.SessionManager
import com.example.bitechecktest.databinding.ActionLogoutLayoutBinding
import com.example.bitechecktest.databinding.ActivityMainBinding
import com.example.bitechecktest.ui.AddEditFoodActivity
import com.example.bitechecktest.ui.AiChatFragment
import com.example.bitechecktest.ui.FoodLogFragment
import com.example.bitechecktest.ui.HomeFragment
import com.example.bitechecktest.ui.ScanFragment
import com.example.bitechecktest.ui.LoginActivity
import com.example.bitechecktest.viewmodel.SharedViewModel
import com.example.bitechecktest.viewmodel.ChatViewModel
import com.google.android.material.snackbar.Snackbar
import com.google.firebase.auth.FirebaseAuth
import java.text.SimpleDateFormat
import java.util.Locale

class MainActivity : AppCompatActivity() {

    lateinit var binding: ActivityMainBinding
    private lateinit var logoutBinding: ActionLogoutLayoutBinding
    private val requestCodeNotification = 1001
    private val sharedViewModel by lazy { SharedViewModel(application) }
    private val chatViewModel: ChatViewModel by viewModels()
    private var lastDeletedFood: FoodLogEntity? = null
    private var lastDeletedLogGroup: List<FoodLogEntity>? = null
    private val appLifecycleObserver = object : DefaultLifecycleObserver {
        override fun onStop(owner: LifecycleOwner) {
            chatViewModel.archiveCurrentChat()
        }
    }

    private val addFoodLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            val data = result.data ?: return@registerForActivityResult
            val name = data.getStringExtra(AddEditFoodActivity.EXTRA_FOOD_NAME) ?: ""
            val calories = data.getIntExtra(AddEditFoodActivity.EXTRA_CALORIES, 0)
            val protein = data.getDoubleExtra(AddEditFoodActivity.EXTRA_PROTEIN, 0.0)
            val carbs = data.getDoubleExtra(AddEditFoodActivity.EXTRA_CARBS, 0.0)
            val fat = data.getDoubleExtra(AddEditFoodActivity.EXTRA_FAT, 0.0)
            val today = SimpleDateFormat("yyyyMMdd", Locale.getDefault()).format(System.currentTimeMillis()).toLong()
            val entity = FoodLogEntity(
                id = 0,
                name = name,
                calories = calories,
                protein = protein,
                carbs = carbs,
                fat = fat,
                date = today
            )
            sharedViewModel.insertLog(entity)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setupToolbar()
        setupBackNavigation()
        ProcessLifecycleOwner.get().lifecycle.addObserver(appLifecycleObserver)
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
        val logoutView = LayoutInflater.from(this).inflate(R.layout.action_logout_layout, null, false)
        logoutItem?.actionView = logoutView
        logoutBinding = ActionLogoutLayoutBinding.bind(logoutView)
        logoutBinding.ivLogout.setOnClickListener {

            AlertDialog.Builder(this)
                .setTitle("Logout")
                .setMessage("Are you sure you want to logout?")
                .setPositiveButton("Yes") { _, _ ->
                    sharedViewModel.clearLocalCache()
                    FirebaseAuth.getInstance().signOut()
                    SessionManager(this).logout()
                    val intent = Intent(this, LoginActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    startActivity(intent)
                    finish()
                }
                .setNegativeButton("Cancel") { dialog, _ -> dialog.dismiss() }
                .show()
        }
    }

    private fun setupBottomNavigation() {
        binding.bottomNavigation.bottomNavigationView.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> { openHomeFragment(); true }
                R.id.nav_log -> { openFoodLogFragment(); true }
                R.id.nav_scan -> { openScanFragment(); true }
                R.id.nav_chat -> { openChatFragment(); true }
                else -> false
            }
        }
        binding.bottomNavigation.fab.setOnClickListener {
            addFoodLauncher.launch(Intent(this, AddEditFoodActivity::class.java))
        }
    }

    private fun openHomeFragment() {
        binding.toolbar.title = "Home"
        val fragment = HomeFragment()
        sharedViewModel.getLogs(System.currentTimeMillis()).observe(this) { list ->
            if (lastDeletedFood != null) {
                Snackbar.make(binding.root, "Data deleted", Snackbar.LENGTH_LONG)
                    .setAction("Undo") {
                        sharedViewModel.insertLog(lastDeletedFood!!)
                        lastDeletedFood = null
                    }.show()
            }
        }
        supportFragmentManager.commit {
            setReorderingAllowed(true)
            replace(R.id.fragment_container, fragment)
        }
    }

    fun openFoodLogFragment() {
        binding.toolbar.title = "Food Log"
        supportFragmentManager.commit {
            setReorderingAllowed(true)
            replace(R.id.fragment_container, FoodLogFragment())
        }
    }

    override fun onDestroy() {
        ProcessLifecycleOwner.get().lifecycle.removeObserver(appLifecycleObserver)
        super.onDestroy()
    }

    fun openAllLogs() {
        binding.toolbar.title = "All Food Logs"
        supportFragmentManager.commit {
            setReorderingAllowed(true)
            replace(R.id.fragment_container, HomeFragment.newInstance(showAllLogs = true))
            addToBackStack("food_log")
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

    private fun setupBackNavigation() {
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (supportFragmentManager.backStackEntryCount > 0) {
                    supportFragmentManager.popBackStack()
                    binding.toolbar.title = "Food Log"
                } else {
                    isEnabled = false
                    onBackPressedDispatcher.onBackPressed()
                }
            }
        })
    }

    fun deleteFoodWithUndo(food: FoodLogEntity) {
        lastDeletedFood = food
        sharedViewModel.deleteLog(food)
        Snackbar.make(binding.root, "Log deleted", Snackbar.LENGTH_LONG)
            .setAction("Undo") {
                sharedViewModel.insertLog(food)
            }.show()
    }

    fun deleteFinalLogWithUndo(date: Long, logs: List<FoodLogEntity>) {
        lastDeletedLogGroup = logs

        sharedViewModel.deleteLogPermanently(date) {
            com.google.android.material.snackbar.Snackbar.make(binding.root, "Log deleted", com.google.android.material.snackbar.Snackbar.LENGTH_LONG)
                .setAction("Undo") {
                    lastDeletedLogGroup?.let { backupList ->
                        backupList.forEach { food ->
                            sharedViewModel.insertLog(food)
                        }
                        sharedViewModel.logToday(date) {}
                    }
                }.show()
        }
    }
}
