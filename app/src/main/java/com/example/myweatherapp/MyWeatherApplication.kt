package com.example.myweatherapp

import android.app.Application
import android.util.Log
import com.example.myweatherapp.analytics.UserIdProvider
import com.google.firebase.FirebaseApp
import com.google.firebase.crashlytics.FirebaseCrashlytics
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class MyWeatherApplication : Application() {

    @Inject
    lateinit var userIdProvider: UserIdProvider

    override fun onCreate() {
        super.onCreate()

        try {
            if (FirebaseApp.getApps(this).isNotEmpty()) {
                setupCrashlytics()
            } else {
                Log.w("MyWeatherApp", "Firebase is not initialized. For full functionality, add google-services.json")
            }
        } catch (e: Exception) {
            Log.e("MyWeatherApp", "Failed to initialize Firebase", e)
        }
    }

    private fun setupCrashlytics() {
        val userId = userIdProvider.getUserId()
        val crashlytics = FirebaseCrashlytics.getInstance()
        
        crashlytics.apply {
            setUserId(userId)
            setCustomKey("user_id", userId)
            setCustomKey("app_name", "MyWeatherApp")
            setCustomKey("is_debug", BuildConfig.DEBUG)
        }
        Log.d("MyWeatherApp", "Crashlytics configured for user: $userId")
    }
}
