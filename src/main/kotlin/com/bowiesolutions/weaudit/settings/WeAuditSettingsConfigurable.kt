package com.bowiesolutions.weaudit.settings

import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.options.Configurable
import com.intellij.ui.ColorPanel
import com.intellij.ui.components.JBLabel
import com.intellij.ui.components.JBTextField
import com.intellij.util.ui.FormBuilder
import java.awt.Color
import java.awt.Font
import javax.swing.JComponent
import javax.swing.JPanel

/**
 * Settings page under **Settings → Tools → weAudit**.
 *
 * This is the IntelliJ equivalent of VS Code's `contributes.configuration` block
 * in `package.json`, which declared user-configurable settings for colors, username,
 * and GitHub org.
 *
 * ## Color modes
 * Colors come in two sets — **light theme** and **dark theme** — selected by
 * [ColorMode]:
 *  - `Auto` (default): follows the IDE theme, switching automatically.
 *  - `Light` / `Dark`: forces one set regardless of the active theme.
 *
 * The configurable is registered in `plugin.xml`:
 * ```xml
 * <extensions defaultExtensionNs="com.intellij">
 *   <applicationConfigurable
 *       parentId="tools"
 *       instance="com.bowiesolutions.weaudit.settings.WeAuditSettingsConfigurable"
 *       id="weaudit.settings"
 *       displayName="weAudit"/>
 * </extensions>
 * ```
 *
 * After the user clicks Apply, [apply] publishes [WeAuditSettingsListener.TOPIC]
 * on the application message bus so the editor layer immediately recomputes
 * highlight [com.intellij.openapi.editor.markup.TextAttributes] from the new
 * color strings.
 */
class WeAuditSettingsConfigurable : Configurable {

    // ── UI components ─────────────────────────────────────────────────────────

    private val usernameField      = JBTextField()

    private val colorModeLabel     = JBLabel("Color mode:")
    private val colorModeCombo     = javax.swing.JComboBox(arrayOf("Auto", "Light", "Dark"))

    // Light theme colors
    private val findingColorPanel  = ColorPanel()
    private val noteColorPanel     = ColorPanel()
    private val auditedColorPanel  = ColorPanel()
    private val otherFindingPanel  = ColorPanel()
    private val otherNotePanel     = ColorPanel()

    // Dark theme colors
    private val darkFindingPanel   = ColorPanel()
    private val darkNotePanel      = ColorPanel()
    private val darkAuditedPanel   = ColorPanel()
    private val darkOtherFindingPanel = ColorPanel()
    private val darkOtherNotePanel = ColorPanel()

    private val gitOrgField        = JBTextField()
    private val gitRemoteField     = JBTextField()

    private var panel: JPanel? = null

    // ── Configurable ─────────────────────────────────────────────────────────

    override fun getDisplayName(): String = "weAudit"

    override fun createComponent(): JComponent {
        panel = FormBuilder.createFormBuilder()
            // Add Identity Separator
            .addSeparator(10)
            .addLabeledComponent(JBLabel("Username:"), usernameField, 1, false)
            .addTooltip("Used as the .weaudit filename and author field on new entries.")

            // Add Colors Separator
            .addSeparator(10)
            .addLabeledComponent(colorModeLabel, colorModeCombo, 1, false)
            .addTooltip(
                "Auto follows the IDE theme: dark colors on dark themes, light colors on " +
                "light themes. Light/Dark forces one color set."
            )

            // ── Light theme colors ──
            .addComponent(sectionLabel("Light theme colors"))
            .addLabeledComponent(JBLabel("Finding highlight:"),    findingColorPanel,  1, false)
            .addLabeledComponent(JBLabel("Note highlight:"),       noteColorPanel,     1, false)
            .addLabeledComponent(JBLabel("Audited file:"),         auditedColorPanel,  1, false)
            .addLabeledComponent(JBLabel("Other user's finding:"), otherFindingPanel,  1, false)
            .addLabeledComponent(JBLabel("Other user's note:"),    otherNotePanel,     1, false)

            // ── Dark theme colors ──
            .addComponent(sectionLabel("Dark theme colors"))
            .addLabeledComponent(JBLabel("Finding highlight:"),    darkFindingPanel,       1, false)
            .addLabeledComponent(JBLabel("Note highlight:"),       darkNotePanel,          1, false)
            .addLabeledComponent(JBLabel("Audited file:"),         darkAuditedPanel,       1, false)
            .addLabeledComponent(JBLabel("Other user's finding:"), darkOtherFindingPanel,  1, false)
            .addLabeledComponent(JBLabel("Other user's note:"),    darkOtherNotePanel,     1, false)

            // Add GitHub / GitLab Integration Separator
            .addSeparator(10)
            .addLabeledComponent(JBLabel("Organisation:"), gitOrgField,    1, false)
            .addLabeledComponent(JBLabel("Remote URL:"),   gitRemoteField, 1, false)
            .addTooltip("e.g. https://github.com/bowiesolutions/vscode-weaudit")

            .addComponentFillVertically(JPanel(), 0)
            .panel

        reset()
        return panel!!
    }

    override fun isModified(): Boolean {
        val s = WeAuditSettingsState.getInstance()
        return usernameField.text        != s.username          ||
               colorModeCombo.selectedItem as String != s.colorMode          ||
               findingColorPanel.toHex() != s.findingColor       ||
               noteColorPanel.toHex()    != s.noteColor          ||
               auditedColorPanel.toHex() != s.auditedFileColor   ||
               otherFindingPanel.toHex() != s.otherFindingColor  ||
               otherNotePanel.toHex()    != s.otherNoteColor     ||
               darkFindingPanel.toHex()       != s.darkFindingColor       ||
               darkNotePanel.toHex()          != s.darkNoteColor          ||
               darkAuditedPanel.toHex()       != s.darkAuditedFileColor   ||
               darkOtherFindingPanel.toHex()  != s.darkOtherFindingColor  ||
               darkOtherNotePanel.toHex()     != s.darkOtherNoteColor     ||
               gitOrgField.text          != s.gitOrg             ||
               gitRemoteField.text       != s.gitRemote
    }

    override fun apply() {
        val s = WeAuditSettingsState.getInstance()
        s.username         = usernameField.text.trim()
        s.colorMode        = colorModeCombo.selectedItem as String
        s.findingColor     = findingColorPanel.toHex()
        s.noteColor        = noteColorPanel.toHex()
        s.auditedFileColor = auditedColorPanel.toHex()
        s.otherFindingColor= otherFindingPanel.toHex()
        s.otherNoteColor   = otherNotePanel.toHex()
        s.darkFindingColor      = darkFindingPanel.toHex()
        s.darkNoteColor         = darkNotePanel.toHex()
        s.darkAuditedFileColor  = darkAuditedPanel.toHex()
        s.darkOtherFindingColor = darkOtherFindingPanel.toHex()
        s.darkOtherNoteColor    = darkOtherNotePanel.toHex()
        s.gitOrg           = gitOrgField.text.trim()
        s.gitRemote        = gitRemoteField.text.trim()

        // Notify the editor layer so it recomputes TextAttributes from the
        // new colors (handles theme changes via ThemeChangeListener).
        ApplicationManager.getApplication().messageBus
            .syncPublisher(WeAuditSettingsListener.TOPIC)
            .settingsChanged()
    }

    override fun reset() {
        val s = WeAuditSettingsState.getInstance()
        usernameField.text   = s.username
        colorModeCombo.selectedItem = s.colorMode
        findingColorPanel.setSelectedColor(hexToColor(s.findingColor))
        noteColorPanel.setSelectedColor(hexToColor(s.noteColor))
        auditedColorPanel.setSelectedColor(hexToColor(s.auditedFileColor))
        otherFindingPanel.setSelectedColor(hexToColor(s.otherFindingColor))
        otherNotePanel.setSelectedColor(hexToColor(s.otherNoteColor))
        darkFindingPanel.setSelectedColor(hexToColor(s.darkFindingColor))
        darkNotePanel.setSelectedColor(hexToColor(s.darkNoteColor))
        darkAuditedPanel.setSelectedColor(hexToColor(s.darkAuditedFileColor))
        darkOtherFindingPanel.setSelectedColor(hexToColor(s.darkOtherFindingColor))
        darkOtherNotePanel.setSelectedColor(hexToColor(s.darkOtherNoteColor))
        gitOrgField.text     = s.gitOrg
        gitRemoteField.text  = s.gitRemote
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    /** Bold section heading used to split the light/dark color groups. */
    private fun sectionLabel(text: String): JBLabel = JBLabel(text).apply {
        font = font.deriveFont(Font.BOLD)
    }

    private fun ColorPanel.toHex(): String {
        val c = selectedColor ?: return "#000000"
        return "#%02X%02X%02X".format(c.red, c.green, c.blue)
    }

    private fun hexToColor(hex: String): Color = try {
        Color.decode(hex)
    } catch (_: NumberFormatException) {
        Color.LIGHT_GRAY
    }
}
