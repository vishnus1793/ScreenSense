package com.screensense.data.usage

import android.content.Context
import android.content.Intent
import android.provider.Settings
import androidx.core.app.NotificationManagerCompat
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NotificationAccess @Inject constructor(@ApplicationContext private val ctx: Context) {
    /** True on every API level: pre-33 it reflects the user's per-app notification switch. */
    fun enabled(): Boolean = NotificationManagerCompat.from(ctx).areNotificationsEnabled()

    /** Used after the system dialog can no longer be shown (user denied it). */
    fun settingsIntent() = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
        .putExtra(Settings.EXTRA_APP_PACKAGE, ctx.packageName).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
}
