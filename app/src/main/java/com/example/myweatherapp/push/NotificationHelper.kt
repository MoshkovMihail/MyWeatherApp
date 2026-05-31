package com.example.myweatherapp.push

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import com.example.myweatherapp.MainActivity
import com.example.myweatherapp.R
import com.example.myweatherapp.analytics.AnalyticsLogger
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NotificationHelper @Inject constructor(
    @ApplicationContext private val context: Context,
    private val analyticsLogger: AnalyticsLogger
) {
    private val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    companion object {
        const val CHANNEL_PROMO = "promo_channel"
        const val CHANNEL_AUTH = "auth_channel"
        const val CHANNEL_WEATHER = "weather_channel"
        const val CHANNEL_DEFAULT = "default_channel"
    }

    init {
        createNotificationChannels()
    }

    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channels = listOf(
                NotificationChannel(
                    CHANNEL_PROMO,
                    context.getString(R.string.channel_promo_name),
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply { description = context.getString(R.string.channel_promo_desc) },
                
                NotificationChannel(
                    CHANNEL_AUTH,
                    context.getString(R.string.channel_auth_name),
                    NotificationManager.IMPORTANCE_HIGH
                ).apply { description = context.getString(R.string.channel_auth_desc) },
                
                NotificationChannel(
                    CHANNEL_WEATHER,
                    context.getString(R.string.channel_weather_name),
                    NotificationManager.IMPORTANCE_LOW
                ).apply { description = context.getString(R.string.channel_weather_desc) },
                
                NotificationChannel(
                    CHANNEL_DEFAULT,
                    context.getString(R.string.channel_default_name),
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply { description = context.getString(R.string.channel_default_desc) }
            )
            notificationManager.createNotificationChannels(channels)
        }
    }

    fun showNotification(kind: String?, title: String?, message: String?) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ActivityCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                Log.w("NotificationHelper", "Permission POST_NOTIFICATIONS not granted")
                analyticsLogger.logEvent("notification_permission_missing", mapOf("kind" to kind.toString()))
                return
            }
        }

        val channelId = when (kind) {
            "promo" -> CHANNEL_PROMO
            "auth" -> CHANNEL_AUTH
            "weather" -> CHANNEL_WEATHER
            else -> CHANNEL_DEFAULT
        }

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        
        val pendingIntent = PendingIntent.getActivity(
            context, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title ?: context.getString(R.string.app_name))
            .setContentText(message ?: "")
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .setPriority(when(kind) {
                "auth" -> NotificationCompat.PRIORITY_HIGH
                "weather" -> NotificationCompat.PRIORITY_LOW
                else -> NotificationCompat.PRIORITY_DEFAULT
            })
            .build()

        notificationManager.notify(System.currentTimeMillis().toInt(), notification)
    }
}
