package com.bowiesolutions.weaudit.editor

import com.bowiesolutions.weaudit.settings.WeAuditSettingsListener
import com.intellij.openapi.project.Project

/**
 * Rebuilds weAudit highlights immediately after the user applies new
 * settings (e.g. changed colors or [com.bowiesolutions.weaudit.settings.ColorMode]).
 *
 * Closes the former "Phase 2" TODO in [WeAuditSettingsConfigurable.apply]:
 * the configurable publishes [WeAuditSettingsListener.TOPIC] on the
 * application message bus, and this listener — connected to the project
 * message bus (a child of the application bus) — re-derives all
 * [com.intellij.openapi.editor.markup.TextAttributes] from the new state.
 *
 * Registered in `plugin.xml`:
 * ```xml
 * <projectListeners>
 *   <listener class="com.bowiesolutions.weaudit.editor.SettingsChangeListener"
 *             topic="com.bowiesolutions.weaudit.settings.WeAuditSettingsListener"/>
 * </projectListeners>
 * ```
 */
class SettingsChangeListener(private val project: Project) : WeAuditSettingsListener {

    override fun settingsChanged() {
        EditorHighlightManager.getInstance(project).reapplyAll()
    }
}
