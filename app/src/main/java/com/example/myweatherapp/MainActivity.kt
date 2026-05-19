package com.example.myweatherapp

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.compose.rememberNavController
import com.example.myweatherapp.navigation.AppNavGraph
import com.example.myweatherapp.onboarding.AppInfoDialog
import com.example.myweatherapp.onboarding.FirstLaunchInfoManager
import com.example.myweatherapp.ui.theme.MyWeatherAppTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import com.example.myweatherapp.analytics.AnalyticsLogger
import android.util.Log
import com.google.firebase.messaging.FirebaseMessaging

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var analyticsLogger: AnalyticsLogger

    @Inject
    lateinit var firstLaunchInfoManager: FirstLaunchInfoManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        FirebaseMessaging.getInstance().token.addOnSuccessListener { token ->
            Log.d("FCM_TOKEN", token)
        }
        enableEdgeToEdge()

        setContent {
            MyWeatherAppTheme {
                val navController = rememberNavController()
                val showOnboarding by firstLaunchInfoManager.shouldShowOnboarding().collectAsState(initial = false)

                LaunchedEffect(showOnboarding) {
                    if (showOnboarding) {
                        analyticsLogger.logEvent("app_info_shown")
                    }
                }
                // Request notification permission for Android 13+
                val permissionLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.RequestPermission()
                ) { _ -> }

                LaunchedEffect(Unit) {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    }
                }

                if (showOnboarding) {
                    AppInfoDialog(
                        onDismiss = {
                            analyticsLogger.logEvent("app_info_close_clicked")
                            firstLaunchInfoManager.markOnboardingAsSeen()
                        }
                    )
                }
                AppNavGraph(navController = navController)
            }
        }
    }
}
