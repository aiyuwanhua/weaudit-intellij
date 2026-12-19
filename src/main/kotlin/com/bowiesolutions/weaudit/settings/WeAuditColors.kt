package com.bowiesolutions.weaudit.settings

/**
 * Which color set the plugin uses for editor highlights.
 *
 * - [Auto]   — follow the IDE theme: dark colors on dark themes, light colors
 *              on light themes (default).
 * - [Light]  — always use the light color set.
 * - [Dark]   — always use the dark color set.
 */
enum class ColorMode {
    Auto, Light, Dark;

    companion object {
        /**
         * Parse a persisted mode string, falling back to [Auto] for
         * `null`, empty, unknown, or misspelled values.
         */
        fun fromString(value: String?): ColorMode =
            entries.firstOrNull { it.name.equals(value?.trim(), ignoreCase = true) } ?: Auto
    }
}

/**
 * Pure light/dark color-selection logic, kept free of IntelliJ platform
 * dependencies so it can be unit-tested without an application fixture
 * (same approach as [com.bowiesolutions.weaudit.model.TreeViewMode]).
 */
object WeAuditColors {

    /**
     * Select which color to use.
     *
     * - [ColorMode.Light]  → always [light].
     * - [ColorMode.Dark]   → always [dark].
     * - [ColorMode.Auto]   → [dark] when [isDarkTheme], otherwise [light].
     */
    fun resolve(
        mode:        ColorMode,
        isDarkTheme: Boolean,
        light:       String,
        dark:        String,
    ): String = when (mode) {
        ColorMode.Light -> light
        ColorMode.Dark  -> dark
        ColorMode.Auto  -> if (isDarkTheme) dark else light
    }
}
