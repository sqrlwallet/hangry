package com.kevan.hangry

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.*
import androidx.navigation.NavHostController
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.Modifier
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.kevan.hangry.ui.navigation.HangryBottomNavBar
import com.kevan.hangry.ui.navigation.HangryNavGraph
import com.kevan.hangry.ui.navigation.LocalDockInset
import com.kevan.hangry.ui.navigation.rememberDockInset
import com.kevan.hangry.ui.navigation.Screen
import com.kevan.hangry.ui.theme.HangryTheme
import com.kevan.hangry.util.OnboardingFlag

class MainActivity : ComponentActivity() {

    private var activeNavController: NavHostController? = null
    private var quickLogTrigger by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        // Paint the in-app theme's canvas before the first frame: the XML theme follows the
        // system setting, so Dark picked in the app over a light system would open on cream.
        val startStyle = com.kevan.hangry.data.prefs.ThemePrefs.appStyle(this)
        val startsDark = startStyle.fixedDark ?: when (com.kevan.hangry.data.prefs.ThemePrefs.themeMode(this)) {
            com.kevan.hangry.data.prefs.ThemeMode.SYSTEM ->
                (resources.configuration.uiMode and android.content.res.Configuration.UI_MODE_NIGHT_MASK) ==
                    android.content.res.Configuration.UI_MODE_NIGHT_YES
            com.kevan.hangry.data.prefs.ThemeMode.DARK -> true
            com.kevan.hangry.data.prefs.ThemeMode.LIGHT -> false
        }
        window.decorView.setBackgroundColor(
            getColor(if (startsDark) R.color.brand_canvas_dark else R.color.brand_cream)
        )
        val appContainer = (application as HangryApplication).container

        if (intent?.action == "com.kevan.hangry.ACTION_QUICK_LOG_MEAL" || intent?.getStringExtra("action") == "quick_log_meal") {
            quickLogTrigger = true
        }

        // Start on Today (or Welcome before onboarding) from a cached flag - no waiting on the
        // database. If the flag has not yet been recorded, it is checked asynchronously off the main thread.
        var startDestination by mutableStateOf(
            when (OnboardingFlag.get(this)) {
                true -> Screen.Dashboard.route
                false -> Screen.Welcome.route
                null -> null
            }
        )

        setContent {
            val themeMode = com.kevan.hangry.data.prefs.ThemePrefs.themeMode(this)
            val appStyle = com.kevan.hangry.data.prefs.ThemePrefs.appStyle(this)
            val isDark = when (themeMode) {
                com.kevan.hangry.data.prefs.ThemeMode.SYSTEM -> androidx.compose.foundation.isSystemInDarkTheme()
                com.kevan.hangry.data.prefs.ThemeMode.DARK -> true
                com.kevan.hangry.data.prefs.ThemeMode.LIGHT -> false
            }

            LaunchedEffect(startDestination) {
                if (startDestination == null) {
                    val resolved = kotlinx.coroutines.withContext(appContainer.dispatchers.io) {
                        runCatching {
                            appContainer.userProfileRepository.getProfileSync()?.onboardingCompleted == true
                        }.getOrElse {
                            android.util.Log.e("MainActivity", "Couldn't read onboarding state, falling back to Welcome", it)
                            false
                        }
                    }
                    OnboardingFlag.set(this@MainActivity, resolved)
                    startDestination = if (resolved) Screen.Dashboard.route else Screen.Welcome.route
                }
            }

            val currentStartDestination = startDestination
            HangryTheme(darkTheme = isDark, style = appStyle) {
                // The window and the root both paint the theme's background, so nothing light
                // shows through while a tab fades out and the next fades in (or behind the
                // keyboard, or before the first frame) when the app is dark.
                val canvas = MaterialTheme.colorScheme.background
                SideEffect { window.decorView.setBackgroundColor(canvas.toArgb()) }
                if (currentStartDestination != null) {
                    val onboarded = currentStartDestination == Screen.Dashboard.route
                    // A widget/notification destination always opens on top of the start screen, so Back
                    // lands on Today instead of a blank screen. Before onboarding, only the privacy policy
                    // (which Health Connect can ask to show) is allowed through.
                    val requested = getDestinationFromIntent(intent)
                    val deepLinkOnTop = requested?.takeIf { route ->
                        route != Screen.Dashboard.route && (onboarded || route == Screen.PrivacyPolicy.route)
                    }

                    val navController = rememberNavController()
                    activeNavController = navController
                    LaunchedEffect(deepLinkOnTop) {
                        if (deepLinkOnTop != null) {
                            navController.navigate(deepLinkOnTop)
                        }
                    }
                    val navBackStackEntry by navController.currentBackStackEntryAsState()
                    val currentRoute = navBackStackEntry?.destination?.route

                    // The dock floats over the screens instead of sitting on its own strip, so
                    // content shows through behind it; tab screens pad by LocalDockInset so their
                    // last item can still scroll clear of it.
                    val tabReselectionBus = remember { com.kevan.hangry.ui.navigation.TabReselectionBus() }
                    CompositionLocalProvider(
                        LocalDockInset provides rememberDockInset(currentRoute),
                        com.kevan.hangry.ui.navigation.LocalTabReselectionBus provides tabReselectionBus
                    ) {
                        Box(modifier = Modifier.fillMaxSize().background(canvas)) {
                            HangryNavGraph(
                                navController = navController,
                                appContainer = appContainer,
                                modifier = Modifier.fillMaxSize(),
                                startDestination = currentStartDestination,
                                quickLogTrigger = quickLogTrigger,
                                onQuickLogTriggerHandled = { quickLogTrigger = false }
                            )
                            HangryBottomNavBar(
                                currentRoute = currentRoute,
                                navController = navController,
                                modifier = Modifier.align(Alignment.BottomCenter)
                            )
                        }
                    }
                } else {
                    Box(modifier = Modifier.fillMaxSize().background(canvas))
                }
            }
        }
    }

    override fun onStop() {
        super.onStop()
        // Leaving the app is when home screen widgets come into view, so bring them up to date
        // with anything logged in this visit (readings, weigh-ins, posture checks).
        com.kevan.hangry.ui.widget.HangryWidgetUpdater.updateAllWidgets(this)
        // A sync in this visit may have moved tonight's suggested bedtime.
        com.kevan.hangry.data.nudges.BedtimeReminder.reschedule(this)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        if (intent?.action == "com.kevan.hangry.ACTION_QUICK_LOG_MEAL" || intent?.getStringExtra("action") == "quick_log_meal") {
            quickLogTrigger = true
        }
        val destination = getDestinationFromIntent(intent)
        if (destination != null) {
            activeNavController?.navigate(destination)
        }
    }

    private fun getDestinationFromIntent(intent: Intent?): String? {
        val extraDest = intent?.getStringExtra("destination")
        if (!extraDest.isNullOrBlank()) return extraDest

        return when (intent?.action) {
            "android.intent.action.VIEW_PERMISSION_USAGE",
            "androidx.health.ACTION_SHOW_PERMISSIONS_RATIONALE" -> Screen.PrivacyPolicy.route
            else -> null
        }
    }
}