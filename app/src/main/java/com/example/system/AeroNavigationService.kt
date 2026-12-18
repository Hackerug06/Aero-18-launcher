package com.example.system

import android.accessibilityservice.AccessibilityService
import android.annotation.SuppressLint
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.SystemClock
import android.provider.Settings
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.view.accessibility.AccessibilityEvent
import android.widget.FrameLayout
import com.example.MainActivity
import com.example.ui.LockScreenActivity
import java.lang.ref.WeakReference
import kotlin.math.abs

/**
 * Zero-polling AccessibilityService used exclusively for:
 * 1) User-triggered iPhone system navigation actions (Home, Back, Recents, Lock Screen, Notifications).
 * 2) Optional system-wide bottom iPhone gesture pill when inside other apps (never duplicated inside Aero 18).
 * 3) Screen-on event broadcast to present the iPhone Lock Screen when Lock Screen Control is active.
 */
class AeroNavigationService : AccessibilityService() {

    private var screenReceiver: BroadcastReceiver? = null
    private var windowManager: WindowManager? = null
    private var bottomGestureOverlay: View? = null

    override fun onServiceConnected() {
        super.onServiceConnected()
        instanceRef = WeakReference(this)
        windowManager = getSystemService(Context.WINDOW_SERVICE) as? WindowManager

        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_SCREEN_ON)
        }
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context?, intent: Intent?) {
                if (intent?.action == Intent.ACTION_SCREEN_ON && controlLockScreenEnabled) {
                    launchIphoneLockScreen(this@AeroNavigationService)
                }
            }
        }
        screenReceiver = receiver
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(receiver, filter, Context.RECEIVER_NOT_EXPORTED)
        } else {
            registerReceiver(receiver, filter)
        }
        syncSystemGestureOverlay()

        // If the device just booted and auto-start is enabled, bring Aero 18 up right away
        if (autoStartOnBootEnabled &&
            BootLaunchReceiver.isAutoStartEnabled(this) &&
            !hasLaunchedForCurrentBoot &&
            SystemClock.elapsedRealtime() < 180_000L
        ) {
            hasLaunchedForCurrentBoot = true
            runCatching {
                startActivity(
                    Intent(this, MainActivity::class.java).apply {
                        addFlags(
                            Intent.FLAG_ACTIVITY_NEW_TASK or
                                Intent.FLAG_ACTIVITY_CLEAR_TOP or
                                Intent.FLAG_ACTIVITY_SINGLE_TOP
                        )
                    }
                )
            }
        }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        // Intentionally no-op: zero background event processing for 0% battery drain.
    }

    override fun onInterrupt() {
        removeOverlay()
    }

    override fun onUnbind(intent: Intent?): Boolean {
        removeOverlay()
        screenReceiver?.let { runCatching { unregisterReceiver(it) } }
        screenReceiver = null
        instanceRef = null
        return super.onUnbind(intent)
    }

    private fun syncSystemGestureOverlay() {
        val shouldShow = systemNavTakeoverEnabled && !isLauncherInForeground
        if (shouldShow) {
            attachOverlayIfNeeded()
        } else {
            removeOverlay()
        }
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun attachOverlayIfNeeded() {
        if (bottomGestureOverlay != null) return
        val wm = windowManager ?: return
        val density = resources.displayMetrics.density

        val pill = View(this).apply {
            background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = 4f * density
                setColor(Color.argb(180, 255, 255, 255))
            }
        }

        val container = FrameLayout(this).apply {
            addView(
                pill,
                FrameLayout.LayoutParams((128 * density).toInt(), (4.5f * density).toInt()).apply {
                    gravity = Gravity.CENTER_HORIZONTAL or Gravity.BOTTOM
                    bottomMargin = (6 * density).toInt()
                }
            )
            var downX = 0f
            var downY = 0f
            var downTime = 0L
            setOnTouchListener { _, event ->
                when (event.action) {
                    MotionEvent.ACTION_DOWN -> {
                        downX = event.rawX
                        downY = event.rawY
                        downTime = System.currentTimeMillis()
                        true
                    }
                    MotionEvent.ACTION_UP -> {
                        val dx = event.rawX - downX
                        val dy = event.rawY - downY
                        val dt = System.currentTimeMillis() - downTime
                        val threshold = 32 * density
                        when {
                            dy < -threshold && dt >= 320 -> performRecents()
                            dy < -threshold -> performHome()
                            abs(dx) > threshold -> performBack()
                            dt < 260 -> performHome()
                        }
                        true
                    }
                    else -> false
                }
            }
        }

        val params = WindowManager.LayoutParams(
            (180 * density).toInt(),
            (24 * density).toInt(),
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL
            y = (2 * density).toInt()
        }

        runCatching {
            wm.addView(container, params)
            bottomGestureOverlay = container
        }
    }

    private fun removeOverlay() {
        val view = bottomGestureOverlay ?: return
        runCatching { windowManager?.removeViewImmediate(view) }
        bottomGestureOverlay = null
    }

    companion object {
        @Volatile
        private var instanceRef: WeakReference<AeroNavigationService>? = null

        @Volatile
        private var isLauncherInForeground: Boolean = true

        @Volatile
        private var controlLockScreenEnabled: Boolean = true

        @Volatile
        private var systemNavTakeoverEnabled: Boolean = true

        @Volatile
        private var autoStartOnBootEnabled: Boolean = true

        @Volatile
        private var hasLaunchedForCurrentBoot: Boolean = false

        fun updateRuntimeFlags(
            launcherForeground: Boolean = isLauncherInForeground,
            controlLockScreen: Boolean = controlLockScreenEnabled,
            systemNavTakeover: Boolean = systemNavTakeoverEnabled,
            autoStartOnBoot: Boolean = autoStartOnBootEnabled
        ) {
            isLauncherInForeground = launcherForeground
            controlLockScreenEnabled = controlLockScreen
            systemNavTakeoverEnabled = systemNavTakeover
            autoStartOnBootEnabled = autoStartOnBoot
            instanceRef?.get()?.syncSystemGestureOverlay()
        }

        fun launchIphoneLockScreen(context: Context) {
            runCatching {
                val intent = Intent(context, LockScreenActivity::class.java).apply {
                    addFlags(
                        Intent.FLAG_ACTIVITY_NEW_TASK or
                            Intent.FLAG_ACTIVITY_SINGLE_TOP or
                            Intent.FLAG_ACTIVITY_NO_ANIMATION
                    )
                }
                context.startActivity(intent)
            }
        }

        fun isConnected(): Boolean = instanceRef?.get() != null

        fun isEnabledInSettings(context: Context): Boolean {
            if (isConnected()) return true
            val expected = ComponentName(context, AeroNavigationService::class.java).flattenToString()
            val enabledServices = Settings.Secure.getString(
                context.contentResolver,
                Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
            ) ?: return false
            return enabledServices.split(':').any { it.equals(expected, ignoreCase = true) }
        }

        fun openAccessibilitySettings(context: Context) {
            runCatching {
                context.startActivity(
                    Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS).apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                )
            }
        }

        fun performHome(): Boolean =
            instanceRef?.get()?.performGlobalAction(GLOBAL_ACTION_HOME) == true

        fun performBack(): Boolean =
            instanceRef?.get()?.performGlobalAction(GLOBAL_ACTION_BACK) == true

        fun performRecents(): Boolean =
            instanceRef?.get()?.performGlobalAction(GLOBAL_ACTION_RECENTS) == true

        fun performNotifications(): Boolean =
            instanceRef?.get()?.performGlobalAction(GLOBAL_ACTION_NOTIFICATIONS) == true

        fun performQuickSettings(): Boolean =
            instanceRef?.get()?.performGlobalAction(GLOBAL_ACTION_QUICK_SETTINGS) == true

        fun performLockScreen(): Boolean {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                return instanceRef?.get()?.performGlobalAction(GLOBAL_ACTION_LOCK_SCREEN) == true
            }
            return false
        }
    }
}
