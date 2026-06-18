package com.example.mival

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.Menu
import android.view.MenuItem
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import androidx.navigation.NavOptions
import androidx.navigation.findNavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.NavigationUI
import androidx.navigation.ui.navigateUp
import androidx.navigation.ui.setupActionBarWithNavController
import androidx.appcompat.app.AppCompatActivity
import com.example.mival.config.SupabaseClient
import com.example.mival.data.model.AuditAction
import com.example.mival.data.model.UserRole
import com.example.mival.data.repository.firebase.FirebaseAuditLogRepository
import com.example.mival.data.repository.firebase.FirebaseUserRepository
import com.example.mival.databinding.ActivityMainBinding
import com.example.mival.service.NotificationService
import com.example.mival.utils.FirebaseDiagnostic
import com.example.mival.utils.SessionManager
import com.example.mival.utils.SessionRefreshWorker
import com.example.mival.utils.SupabaseSeeder
import com.google.android.material.snackbar.Snackbar
import io.github.jan.supabase.auth.auth
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var appBarConfiguration: AppBarConfiguration
    private lateinit var binding: ActivityMainBinding
    lateinit var sessionManager: SessionManager
    private lateinit var notificationService: NotificationService

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) Log.d("MainActivity", "Permission notifications accordée")
        startNotificationService()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try {
            sessionManager = SessionManager(this)
            notificationService = NotificationService(this)

            binding = ActivityMainBinding.inflate(layoutInflater)
            setContentView(binding.root)
            setSupportActionBar(binding.appBarMain.toolbar)

            val navHostFragment = supportFragmentManager
                .findFragmentById(R.id.nav_host_fragment_content_main) as NavHostFragment
            val navController = navHostFragment.navController

            appBarConfiguration = AppBarConfiguration(
                setOf(
                    R.id.nav_home, R.id.nav_about, R.id.nav_structure,
                    R.id.nav_activities, R.id.nav_events, R.id.nav_gallery,
                    R.id.nav_documents, R.id.nav_membership, R.id.nav_contact,
                    R.id.nav_admin_dashboard
                ),
                binding.drawerLayout
            )

            setupActionBarWithNavController(navController, appBarConfiguration)
            
            // Gestion du Drawer (Menu latéral)
            binding.navView.setNavigationItemSelectedListener { item ->
                val handled = when (item.itemId) {
                    R.id.nav_logout -> { performLogout(); true }
                    else -> NavigationUI.onNavDestinationSelected(item, navController)
                }
                if (handled) binding.drawerLayout.closeDrawers()
                handled
            }

            updateNavigationForRole()
            checkNotificationPermission()

            if (sessionManager.isLoggedIn()) {
                SessionRefreshWorker.startPeriodicRefresh(this)
            }

            lifecycleScope.launch {
                if (SupabaseClient.isConfigured) refreshUserProfile()
            }
        } catch (e: Throwable) {
            Log.e("MainActivity", "Crash onCreate", e)
        }
    }

    fun updateNavigationForRole() {
        if (!::binding.isInitialized) return
        val role = sessionManager.getCurrentRole()
        val isLoggedIn = sessionManager.isLoggedIn()

        binding.navView.menu.findItem(R.id.nav_member_section)?.isVisible = (role == UserRole.MEMBER || role == UserRole.ADMIN)
        binding.navView.menu.findItem(R.id.nav_admin_section)?.isVisible = (role == UserRole.ADMIN)
        
        updateNavHeader(role, sessionManager.getLoggedInUser()?.displayName, isLoggedIn)
        invalidateOptionsMenu()
    }

    private fun checkNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            } else {
                startNotificationService()
            }
        } else {
            startNotificationService()
        }
    }

    private fun startNotificationService() {
        SupabaseClient.clientOrNull?.let { notificationService.startListening(it) }
    }

    private fun updateNavHeader(role: UserRole, displayName: String?, isLoggedIn: Boolean) {
        val headerView = try { binding.navView.getHeaderView(0) } catch (_: Exception) { null } ?: return
        headerView.findViewById<TextView>(R.id.tv_nav_header_title)?.text = if (isLoggedIn) displayName else "MIVAL App"
    }

    override fun onResume() {
        super.onResume()
        startNotificationService()
    }

    private suspend fun refreshUserProfile() {
        try {
            val user = SupabaseClient.clientOrNull?.auth?.currentUserOrNull() ?: return
            val fresh = FirebaseUserRepository.getUserByUidFromServer(user.id) ?: return
            if (sessionManager.getLoggedInUser()?.role != fresh.role) {
                sessionManager.saveSession(fresh)
                runOnUiThread { updateNavigationForRole() }
            }
        } catch (_: Exception) {}
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.overflow, menu)
        return true
    }

    override fun onPrepareOptionsMenu(menu: Menu): Boolean {
        val isLoggedIn = sessionManager.isLoggedIn()
        menu.findItem(R.id.nav_login)?.isVisible = !isLoggedIn
        menu.findItem(R.id.nav_logout)?.isVisible = isLoggedIn
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        val navController = findNavController(R.id.nav_host_fragment_content_main)
        
        return when (item.itemId) {
            R.id.nav_logout -> {
                performLogout()
                true
            }
            // Mappage manuel pour les IDs qui ne correspondent pas exactement au graphe
            R.id.nav_member_profile -> {
                navController.navigate(R.id.nav_member_profile_edit)
                true
            }
            R.id.nav_member_history -> {
                navController.navigate(R.id.nav_member_history_detail)
                true
            }
            R.id.nav_member_gallery -> {
                navController.navigate(R.id.nav_gallery)
                true
            }
            R.id.nav_member_documents -> {
                navController.navigate(R.id.nav_documents)
                true
            }
            R.id.nav_member_events -> {
                navController.navigate(R.id.nav_events)
                true
            }
            else -> {
                // Utilise NavigationUI pour nav_login, nav_settings, nav_member_settings car les IDs MATCHENT
                NavigationUI.onNavDestinationSelected(item, navController) || super.onOptionsItemSelected(item)
            }
        }
    }

    private fun performLogout() {
        SupabaseClient.clientOrNull?.let { notificationService.stopListening(it) }
        sessionManager.logout()
        updateNavigationForRole()
        findNavController(R.id.nav_host_fragment_content_main).navigate(R.id.nav_home)
    }

    override fun onSupportNavigateUp() = findNavController(R.id.nav_host_fragment_content_main).navigateUp(appBarConfiguration) || super.onSupportNavigateUp()
}
