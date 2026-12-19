package com.bowiesolutions.weaudit.settings

import com.intellij.util.messages.Topic

/**
 * Message-bus topic fired when weAudit application settings change
 * (colors, color mode, highlighting toggle, ...).
 *
 * Published by [WeAuditSettingsConfigurable.apply] on the application
 * message bus so the editor layer rebuilds highlights immediately —
 * closing the former "Phase 2" TODO.
 *
 * Consumed by [com.bowiesolutions.weaudit.editor.SettingsChangeListener],
 * registered in `plugin.xml` as a project listener (project buses receive
 * messages published on the parent application bus):
 * ```xml
 * <projectListeners>
 *   <listener class="com.bowiesolutions.weaudit.editor.SettingsChangeListener"
 *             topic="com.bowiesolutions.weaudit.settings.WeAuditSettingsListener"/>
 * </projectListeners>
 * ```
 */
interface WeAuditSettingsListener {

    /** Called after settings have been persisted; subscribers should re-derive UI state. */
    fun settingsChanged()

    companion object {
        @JvmField
        val TOPIC = Topic.create("weAudit settings changed", WeAuditSettingsListener::class.java)
    }
}
