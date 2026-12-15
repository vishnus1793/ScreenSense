package com.screensense.data.usage

import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import com.screensense.domain.AppCategory
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

/** Local, deterministic default categorisation. User overrides (AppCategoryEntity) always win. */
class CategoryClassifier @Inject constructor(@ApplicationContext private val ctx: Context) {
    private val known = mapOf(
        "instagram" to AppCategory.SOCIAL, "facebook" to AppCategory.SOCIAL, "twitter" to AppCategory.SOCIAL,
        "snapchat" to AppCategory.SOCIAL, "reddit" to AppCategory.SOCIAL, "tiktok" to AppCategory.SOCIAL,
        "whatsapp" to AppCategory.COMMUNICATION, "telegram" to AppCategory.COMMUNICATION,
        "youtube" to AppCategory.ENTERTAINMENT, "netflix" to AppCategory.ENTERTAINMENT, "spotify" to AppCategory.ENTERTAINMENT,
        "amazon.mShop" to AppCategory.SHOPPING, "docs" to AppCategory.PRODUCTIVITY, "calendar" to AppCategory.PRODUCTIVITY,
    )

    fun classify(pkg: String): AppCategory {
        known.entries.firstOrNull { pkg.contains(it.key, ignoreCase = true) }?.let { return it.value }
        val cat = try { ctx.packageManager.getApplicationInfo(pkg, 0).category } catch (e: PackageManager.NameNotFoundException) { return AppCategory.OTHER }
        return when (cat) {
            ApplicationInfo.CATEGORY_GAME -> AppCategory.GAMING
            ApplicationInfo.CATEGORY_SOCIAL -> AppCategory.SOCIAL
            ApplicationInfo.CATEGORY_VIDEO, ApplicationInfo.CATEGORY_AUDIO, ApplicationInfo.CATEGORY_IMAGE -> AppCategory.ENTERTAINMENT
            ApplicationInfo.CATEGORY_PRODUCTIVITY -> AppCategory.PRODUCTIVITY
            ApplicationInfo.CATEGORY_MAPS -> AppCategory.UTILITIES
            else -> AppCategory.OTHER
        }
    }
}
