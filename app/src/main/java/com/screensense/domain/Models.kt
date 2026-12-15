package com.screensense.domain

enum class AppCategory(val label: String) {
    SOCIAL("Social Media"), ENTERTAINMENT("Entertainment"), GAMING("Gaming"), PRODUCTIVITY("Productivity"),
    EDUCATION("Education"), COMMUNICATION("Communication"), SHOPPING("Shopping"), FINANCE("Finance"),
    HEALTH("Health & Fitness"), UTILITIES("Utilities"), OTHER("Other");
    companion object { fun fromLabel(l: String) = entries.firstOrNull { it.label == l } ?: OTHER }
}

enum class ProductivityType {
    PRODUCTIVE, NEUTRAL, DISTRACTING;
    companion object {
        /** Only a default; users can override per app. */
        fun defaultFor(c: AppCategory) = when (c) {
            AppCategory.PRODUCTIVITY, AppCategory.EDUCATION -> PRODUCTIVE
            AppCategory.SOCIAL, AppCategory.ENTERTAINMENT, AppCategory.GAMING, AppCategory.SHOPPING -> DISTRACTING
            else -> NEUTRAL
        }
    }
}

enum class RawType { RESUMED, PAUSED, SCREEN_OFF, SHUTDOWN }
data class RawEvent(val pkg: String, val type: RawType, val time: Long)

data class Session(val pkg: String, val start: Long, val end: Long, val estimated: Boolean) {
    val duration get() = end - start
}

data class AppAggregate(val pkg: String, val totalMs: Long, val launches: Int, val firstUsed: Long, val lastUsed: Long)
