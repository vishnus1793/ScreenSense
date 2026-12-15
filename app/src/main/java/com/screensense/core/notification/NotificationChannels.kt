package com.screensense.core.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context

object NotificationChannels {
    const val REMINDERS = "reminders"
    const val FOCUS = "focus"
    fun create(ctx: Context) {
        val nm = ctx.getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(NotificationChannel(REMINDERS, "Usage reminders", NotificationManager.IMPORTANCE_DEFAULT)
            .apply { description = "Goal and break reminders" })
        nm.createNotificationChannel(NotificationChannel(FOCUS, "Focus sessions", NotificationManager.IMPORTANCE_LOW)
            .apply { description = "Focus session status" })
    }
}
