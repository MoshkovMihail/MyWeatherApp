package com.example.myweatherapp.analytics

import android.content.Context
import android.os.Bundle
import android.util.Log
import com.google.firebase.FirebaseApp
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.crashlytics.FirebaseCrashlytics
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AnalyticsLogger @Inject constructor(
    @ApplicationContext private val context: Context
) {

    private val firebaseAnalytics: FirebaseAnalytics? by lazy {
        try {
            if (FirebaseApp.getApps(context).isNotEmpty()) {
                FirebaseAnalytics.getInstance(context)
            } else null
        } catch (_: Exception) {
            null
        }
    }

    private val crashlytics: FirebaseCrashlytics? by lazy {
        try {
            if (FirebaseApp.getApps(context).isNotEmpty()) {
                FirebaseCrashlytics.getInstance()
            } else null
        } catch (_: Exception) {
            null
        }
    }

    fun logEvent(name: String, params: Map<String, String>? = null) {
        val bundle = params?.let {
            Bundle().apply {
                it.forEach { (key, value) -> putString(key, value) }
            }
        }
        firebaseAnalytics?.logEvent(name, bundle)
        
        val logMsg = "Event: $name, Params: $params"
        crashlytics?.log(logMsg)
        Log.d("AnalyticsLogger", logMsg)
    }

    fun logScreenView(screenName: String, params: Map<String, String>? = null) {
        val bundle = Bundle().apply {
            putString(FirebaseAnalytics.Param.SCREEN_NAME, screenName)
            putString(FirebaseAnalytics.Param.SCREEN_CLASS, screenName)
            params?.forEach { (key, value) -> putString(key, value) }
        }
        firebaseAnalytics?.logEvent(FirebaseAnalytics.Event.SCREEN_VIEW, bundle)
        
        val logMsg = "Screen opened: $screenName${params?.let { " $it" } ?: ""}"
        crashlytics?.log(logMsg)
        Log.d("AnalyticsLogger", logMsg)
    }
}
