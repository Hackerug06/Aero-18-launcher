package com.example.ui

import android.app.KeyguardManager
import android.content.Context
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.LauncherPersistedState
import com.example.data.LauncherPreferencesRepository
import com.example.system.AeroNavigationService
import com.example.system.AeroNotificationListenerService
import com.example.system.AeroNotificationStore
import com.example.system.PermissionAndDeviceHelper
import com.example.system.rememberBatteryTelemetry
import com.example.system.rememberSystemClockMillis
import com.example.system.rememberTorchState
import com.example.ui.components.LockScreenOverlay
import com.example.ui.theme.Aero18Theme

class LockScreenActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(false)
        } else {
            @Suppress("DEPRECATION")
            window.addFlags(WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED)
        }

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        PermissionAndDeviceHelper.applyIphoneSystemNavigationBars(this, true)

        val prefsRepo = LauncherPreferencesRepository(applicationContext)

        setContent {
            val persisted by prefsRepo.stateFlow.collectAsStateWithLifecycle(initialValue = LauncherPersistedState())
            val notifications by AeroNotificationStore.notifications.collectAsStateWithLifecycle()
            val battery by rememberBatteryTelemetry()
            val timeMillis by rememberSystemClockMillis()
            val (torchOn, setTorch) = rememberTorchState()
            val notifAccessEnabled = remember(notifications) {
                AeroNotificationListenerService.isEnabled(applicationContext)
            }

            Aero18Theme(
                darkTheme = true,
                oledBlack = persisted.settings.ecoBatteryMode || persisted.settings.ultraPowerSaver,
                fontStyle = persisted.settings.fontStyle
            ) {
                LockScreenOverlay(
                    timeMillis = timeMillis,
                    battery = battery,
                    settings = persisted.settings,
                    torchOn = torchOn,
                    notifications = notifications,
                    notificationAccessGranted = notifAccessEnabled,
                    onToggleTorch = { setTorch(!torchOn) },
                    onOpenCamera = {
                        unlockAndFinish {
                            runCatching {
                                startActivity(
                                    packageManager.getLaunchIntentForPackage(packageName)
                                )
                            }
                        }
                    },
                    onOpenNotification = { item ->
                        unlockAndFinish {
                            AeroNotificationListenerService.openNotification(this@LockScreenActivity, item)
                        }
                    },
                    onDismissNotification = { key ->
                        AeroNotificationListenerService.dismissNotification(key)
                    },
                    onClearAllNotifications = {
                        AeroNotificationListenerService.clearAllClearable()
                    },
                    onOpenNotificationSettings = {
                        unlockAndFinish {
                            AeroNotificationListenerService.openSettings(this@LockScreenActivity)
                        }
                    },
                    onUnlock = {
                        unlockAndFinish()
                    }
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        AeroNavigationService.updateRuntimeFlags(launcherForeground = true)
        PermissionAndDeviceHelper.applyIphoneSystemNavigationBars(this, true)
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {
            PermissionAndDeviceHelper.applyIphoneSystemNavigationBars(this, true)
        }
    }

    private fun unlockAndFinish(afterUnlock: (() -> Unit)? = null) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val km = getSystemService(Context.KEYGUARD_SERVICE) as? KeyguardManager
            if (km != null && km.isKeyguardLocked) {
                km.requestDismissKeyguard(
                    this,
                    object : KeyguardManager.KeyguardDismissCallback() {
                        override fun onDismissSucceeded() {
                            afterUnlock?.invoke()
                            finish()
                        }

                        override fun onDismissCancelled() {
                            // Keep lock screen visible if user cancelled biometric/PIN
                        }
                    }
                )
                return
            }
        }
        afterUnlock?.invoke()
        finish()
    }
}
