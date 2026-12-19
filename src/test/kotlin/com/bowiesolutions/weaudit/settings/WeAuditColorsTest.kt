package com.bowiesolutions.weaudit.settings

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

/**
 * Unit tests for the pure [ColorMode] / [WeAuditColors] selection logic.
 *
 * Runs without an IntelliJ platform fixture (same approach as
 * [com.bowiesolutions.weaudit.boundary.BoundaryEditSessionTest]).
 */
class WeAuditColorsTest {

    private val light = "#FFD6D6"
    private val dark  = "#5A3232"

    // ── Auto mode: follows the theme ────────────────────────────────────────

    @Test
    fun `auto mode uses dark colors on a dark theme`() {
        assertEquals(
            dark,
            WeAuditColors.resolve(ColorMode.Auto, isDarkTheme = true, light = light, dark = dark)
        )
    }

    @Test
    fun `auto mode uses light colors on a light theme`() {
        assertEquals(
            light,
            WeAuditColors.resolve(ColorMode.Auto, isDarkTheme = false, light = light, dark = dark)
        )
    }

    // ── Forced modes: ignore the theme ──────────────────────────────────────

    @Test
    fun `light mode forces light colors even on a dark theme`() {
        assertEquals(
            light,
            WeAuditColors.resolve(ColorMode.Light, isDarkTheme = true, light = light, dark = dark)
        )
    }

    @Test
    fun `dark mode forces dark colors even on a light theme`() {
        assertEquals(
            dark,
            WeAuditColors.resolve(ColorMode.Dark, isDarkTheme = false, light = light, dark = dark)
        )
    }

    // ── Parsing robustness ──────────────────────────────────────────────────

    @Test
    fun `invalid mode strings fall back to auto`() {
        for (bad in listOf(null, "", "bogus", "AUTO ", "darkroom")) {
            assertEquals(ColorMode.Auto, ColorMode.fromString(bad), "input: $bad")
        }
    }

    @Test
    fun `mode strings parse case-insensitively`() {
        assertEquals(ColorMode.Auto,  ColorMode.fromString("auto"))
        assertEquals(ColorMode.Light, ColorMode.fromString("LIGHT"))
        assertEquals(ColorMode.Dark,  ColorMode.fromString("Dark"))
    }
}
