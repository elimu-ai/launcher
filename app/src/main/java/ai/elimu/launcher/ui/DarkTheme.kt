package ai.elimu.launcher.ui

import android.content.Context
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.content.edit

/** The light theme is used until the child presses the moon. The choice is remembered. */
object DarkTheme {

    private const val PREFERENCES_NAME = "theme"
    private const val KEY_ENABLED = "dark_theme_enabled"

    /** Applies the remembered theme. Any visible Activity is re-created if the theme changes. */
    fun apply(context: Context) {
        AppCompatDelegate.setDefaultNightMode(
            if (isEnabled(context)) AppCompatDelegate.MODE_NIGHT_YES
            else AppCompatDelegate.MODE_NIGHT_NO
        )
    }

    fun toggle(context: Context) {
        val enabled = !isEnabled(context)
        preferences(context).edit { putBoolean(KEY_ENABLED, enabled) }
        apply(context)
    }

    private fun isEnabled(context: Context) = preferences(context).getBoolean(KEY_ENABLED, false)

    private fun preferences(context: Context) =
        context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)
}
