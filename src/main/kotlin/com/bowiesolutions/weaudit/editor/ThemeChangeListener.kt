package com.bowiesolutions.weaudit.editor

import com.intellij.ide.ui.LafManagerListener
import com.intellij.openapi.project.Project
import javax.swing.UIManager

/**
 * Recomputes weAudit highlights when the IDE look-and-feel (theme) changes.
 *
 * Port of the VS Code extension's `onDidChangeActiveColorTheme` handler in
 * `codeMarker.ts`, which called `updateDecorations()` to rebuild decoration
 * types using the new theme's background colors.
 *
 * The plugin stores two color sets — light and dark — in
 * [com.bowiesolutions.weaudit.settings.WeAuditSettingsState]. When
 * [com.bowiesolutions.weaudit.settings.ColorMode] is `Auto` (the default),
 * the colors are resolved against the *current* theme at highlight-build
 * time, so a full [reapplyAll] after a LAF change makes the highlights
 * switch automatically to the other color set. `Light`/`Dark` modes keep
 * their forced color set across theme changes.
 *
 * Registration in `plugin.xml`:
 * ```xml
 * <projectListeners>
 *   <listener class="com.bowiesolutions.weaudit.editor.ThemeChangeListener"
 *             topic="com.intellij.ide.ui.LafManagerListener"/>
 * </projectListeners>
 * ```
 */
class ThemeChangeListener(private val project: Project) : LafManagerListener {

    override fun lookAndFeelChanged(source: com.intellij.ide.ui.LafManager) {
        EditorHighlightManager.getInstance(project).reapplyAll()
    }
}
