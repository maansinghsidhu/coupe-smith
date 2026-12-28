package com.northfield.coupesmith

import android.app.Application
import android.content.Intent
import androidx.core.content.pm.ShortcutInfoCompat
import androidx.core.content.pm.ShortcutManagerCompat
import androidx.core.graphics.drawable.IconCompat

class CoupesmithApp : Application() {

    override fun onCreate() {
        super.onCreate()
        publishDynamicShortcuts()
    }

    private fun publishDynamicShortcuts() {
        runCatching {
            val shortcuts = listOf(
                buildShortcut(
                    id = "dyn_acid_brix_lab",
                    shortLabel = getString(R.string.shortcut_acid_brix_short),
                    longLabel = getString(R.string.shortcut_acid_brix_long),
                    iconRes = R.drawable.ic_shortcut_lab,
                    tabValue = "SPEC_LAB",
                ),
                buildShortcut(
                    id = "dyn_bar_matcher",
                    shortLabel = getString(R.string.shortcut_bar_matcher_short),
                    longLabel = getString(R.string.shortcut_bar_matcher_long),
                    iconRes = R.drawable.ic_shortcut_bar,
                    tabValue = "BAR_MATRIX",
                ),
                buildShortcut(
                    id = "dyn_batch_scaler",
                    shortLabel = getString(R.string.shortcut_batch_scaler_short),
                    longLabel = getString(R.string.shortcut_batch_scaler_long),
                    iconRes = R.drawable.ic_shortcut_batch,
                    tabValue = "BATCH_PREP",
                ),
            )
            ShortcutManagerCompat.setDynamicShortcuts(this, shortcuts)
        }
    }

    private fun buildShortcut(
        id: String,
        shortLabel: String,
        longLabel: String,
        iconRes: Int,
        tabValue: String,
    ): ShortcutInfoCompat {
        val intent = Intent(this, MainActivity::class.java).apply {
            action = ACTION_OPEN_TAB
            putExtra(EXTRA_TAB, tabValue)
        }
        return ShortcutInfoCompat.Builder(this, id)
            .setShortLabel(shortLabel)
            .setLongLabel(longLabel)
            .setIcon(IconCompat.createWithResource(this, iconRes))
            .setIntent(intent)
            .build()
    }

    companion object {
        const val ACTION_OPEN_TAB = "com.northfield.coupesmith.ACTION_OPEN_TAB"
        const val EXTRA_TAB = "extra_tab"
    }
}
