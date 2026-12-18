package com.example.system

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import com.example.MainActivity

/**
 * Launches Aero 18 immediately when the device switches on / restarts (or updates),
 * using Direct Boot device-protected storage so the preference is readable even before PIN unlock.
 */
class BootLaunchReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context?, intent: Intent?) {
        val ctx = context ?: return
        val action = intent?.action ?: return
        val supported = action == Intent.ACTION_LOCKED_BOOT_COMPLETED ||
            action == Intent.ACTION_BOOT_COMPLETED ||
            action == Intent.ACTION_USER_UNLOCKED ||
            action == Intent.ACTION_MY_PACKAGE_REPLACED
        if (!supported) return

        if (!isAutoStartEnabled(ctx)) return

        runCatching {
            val launchIntent = Intent(ctx, MainActivity::class.java).apply {
                addFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK or
                        Intent.FLAG_ACTIVITY_CLEAR_TOP or
                        Intent.FLAG_ACTIVITY_SINGLE_TOP or
                        Intent.FLAG_ACTIVITY_REORDER_TO_FRONT
                )
            }
            ctx.startActivity(launchIntent)
        }
    }

    companion object {
        private const val PREFS_NAME = "aero_boot_prefs"
        private const val KEY_AUTO_START = "auto_start_on_boot"

        private fun prefsContext(context: Context): Context {
            val appCtx = context.applicationContext ?: context
            return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                appCtx.createDeviceProtectedStorageContext()
            } else {
                appCtx
            }
        }

        fun setAutoStartEnabled(context: Context, enabled: Boolean) {
            runCatching {
                prefsContext(context)
                    .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                    .edit()
                    .putBoolean(KEY_AUTO_START, enabled)
                    .apply()
            }
        }

        fun isAutoStartEnabled(context: Context): Boolean {
            return runCatching {
                prefsContext(context)
                    .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                    .getBoolean(KEY_AUTO_START, true)
            }.getOrDefault(true)
        }
    }
}
