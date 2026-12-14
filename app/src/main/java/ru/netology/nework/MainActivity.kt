package ru.netology.nework

import android.os.Bundle
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.MenuProvider
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.core.view.updatePadding
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.setupActionBarWithNavController
import androidx.navigation.ui.setupWithNavController
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import dagger.hilt.android.AndroidEntryPoint
import jakarta.inject.Inject
import kotlinx.coroutines.launch
import ru.netology.nework.data.auth.AuthStore
import ru.netology.nework.databinding.ActivityMainBinding

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    private val binding by lazy { ActivityMainBinding.inflate(layoutInflater) }
    private lateinit var navController: NavController

    @Inject
    lateinit var authStore: AuthStore

    private var authenticated: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.toolbar) { view, insets ->
            val statusBar = insets.getInsets(WindowInsetsCompat.Type.statusBars())
            view.updatePadding(top = statusBar.top)
            insets
        }

        setSupportActionBar(binding.toolbar)

        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        navController = navHostFragment.navController

        val appBarConfiguration = AppBarConfiguration(
            setOf(R.id.postsFragment, R.id.eventsFragment, R.id.usersFragment)
        )
        setupActionBarWithNavController(navController, appBarConfiguration)
        binding.bottomNavigation.setupWithNavController(navController)

        observeAuth()

        addMenuProvider(object : MenuProvider {
            override fun onCreateMenu(menu: Menu, menuInflater: MenuInflater) {
                menuInflater.inflate(R.menu.menu_main, menu)
                menu.findItem(R.id.nav_registration)?.isVisible = !authenticated
                menu.findItem(R.id.nav_login)?.isVisible = !authenticated
            }

            override fun onMenuItemSelected(menuItem: MenuItem): Boolean =
                when (menuItem.itemId) {
                    R.id.nav_profile -> {
                        if (authenticated) {
                            showSignInDialog()
                            navController.navigate(R.id.profileFragment)
                        }
                        true
                    }
                    R.id.nav_registration -> {
                        navController.navigate(R.id.registrationFragment)
                        true
                    }
                    R.id.nav_login -> {
                        navController.navigate(R.id.loginFragment)
                        true
                    }
                    else -> false
                }
        })

        setupFab()
    }

    private fun setupFab() {
        navController.addOnDestinationChangedListener { _, destination, _ ->
            binding.fab.isVisible = when (destination.id) {
                R.id.postsFragment, R.id.eventsFragment -> true
                else -> false
            }
        }

        binding.fab.setOnClickListener {
            if (!authenticated) {
                showSignInDialog()
                return@setOnClickListener
            }
            when (navController.currentDestination?.id) {
                R.id.postsFragment -> navController.navigate(R.id.postCreateFragment)
                R.id.eventsFragment -> navController.navigate(R.id.eventCreateFragment)
            }
        }
    }

    private fun showSignInDialog() {
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.sign_in_required)
            .setMessage(R.string.sign_in_required_text)
            .setNegativeButton(R.string.cancel, null)
            .setPositiveButton(R.string.sign_in) { _, _ ->
                navController.navigate(R.id.loginFragment)
            }
            .show()
    }

    private fun observeAuth() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                authStore.auth.collect { state ->
                    val newState = state.authenticated
                    if (newState != authenticated) {
                        authenticated = newState
                        invalidateOptionsMenu()
                    }
                }
            }
        }
    }

    override fun onSupportNavigateUp(): Boolean =
        navController.navigateUp() || super.onSupportNavigateUp()
}