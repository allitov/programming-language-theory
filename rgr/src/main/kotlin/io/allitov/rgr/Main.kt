package io.allitov.rgr

import io.allitov.rgr.ui.RgrFrame
import javax.swing.SwingUtilities
import javax.swing.UIManager

fun main() {
    SwingUtilities.invokeLater {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName())
        } catch (_: Exception) {
        }
        RgrFrame().isVisible = true
    }
}
