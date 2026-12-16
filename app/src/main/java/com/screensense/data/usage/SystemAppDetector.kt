package com.screensense.data.usage

import android.content.Context
import android.content.Intent
import android.view.inputmethod.InputMethodManager
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

/** Packages that are plumbing, not screen time: system UI, home launchers and keyboards. */
class SystemAppDetector @Inject constructor(@ApplicationContext private val ctx: Context) {
    fun detect(): Set<String> {
        val out = mutableSetOf("com.android.systemui")
        runCatching {
            ctx.packageManager.queryIntentActivities(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME), 0).forEach { out += it.activityInfo.packageName }
        }
        runCatching { ctx.getSystemService(InputMethodManager::class.java)?.inputMethodList?.forEach { out += it.packageName } }
        out.remove(ctx.packageName)
        return out
    }
}
