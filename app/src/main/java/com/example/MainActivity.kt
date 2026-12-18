package com.example

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.NavigationMode
import com.example.system.AeroNavigationService
import com.example.system.BootLaunchReceiver
import com.example.system.PermissionAndDeviceHelper
import com.example.ui.Aero18HomeScreen
import com.example.ui.theme.Aero18Theme
import com.example.viewmodel.LauncherViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: LauncherViewModel by viewModels()
    private var hideSystemBars: Boolean = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        PermissionAndDeviceHelper.applyIphoneSystemNavigationBars(this, true)

        setContent {
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val context = LocalContext.current
            val lifecycleOwner = LocalLifecycleOwner.current

            val shouldHide = uiState.settings.navigationMode == NavigationMode.IPHONE_GESTURES &&
                uiState.settings.fullscreenImmersive
            hideSystemBars = shouldHide

            LaunchedEffect(
                shouldHide,
                uiState.settings.controlLockScreen,
                uiState.settings.systemNavTakeover,
                uiState.settings.autoStartOnBoot
            ) {
                PermissionAndDeviceHelper.applyIphoneSystemNavigationBars(this@MainActivity, shouldHide)
                BootLaunchReceiver.setAutoStartEnabled(context, uiState.settings.autoStartOnBoot)
                AeroNavigationService.updateRuntimeFlags(
                    controlLockScreen = uiState.settings.controlLockScreen,
                    systemNavTakeover = uiState.settings.systemNavTakeover,
                    autoStartOnBoot = uiState.settings.autoStartOnBoot
                )
            }

            // Refresh installed apps & permissions only on lifecycle resume / package broadcasts
            DisposableEffect(context, lifecycleOwner) {
                val packageReceiver = object : BroadcastReceiver() {
                    override fun onReceive(ctx: Context?, intent: Intent?) {
                        viewModel.refreshInstalledApps()
                    }
                }
                val filter = IntentFilter().apply {
                    addAction(Intent.ACTION_PACKAGE_ADDED)
                    addAction(Intent.ACTION_PACKAGE_REMOVED)
                    addAction(Intent.ACTION_PACKAGE_CHANGED)
                    addDataScheme("package")
                }
                var registered = false
                val observer = LifecycleEventObserver { _, event ->
                    when (event) {
                        Lifecycle.Event.ON_START -> {
                            viewModel.refreshDefaultLauncherStatus()
                            if (!registered) {
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                    context.registerReceiver(packageReceiver, filter, Context.RECEIVER_EXPORTED)
                                } else {
                                    context.registerReceiver(packageReceiver, filter)
                                }
                                registered = true
                            }
                        }
                        Lifecycle.Event.ON_RESUME -> {
                            viewModel.refreshDefaultLauncherStatus()
                            AeroNavigationService.updateRuntimeFlags(launcherForeground = true)
                            PermissionAndDeviceHelper.applyIphoneSystemNavigationBars(this@MainActivity, hideSystemBars)
                        }
                        Lifecycle.Event.ON_PAUSE -> {
                            AeroNavigationService.updateRuntimeFlags(launcherForeground = false)
                        }
                        Lifecycle.Event.ON_STOP -> {
                            if (registered) {
                                runCatching { context.unregisterReceiver(packageReceiver) }
                                registered = false
                            }
                        }
                        else -> Unit
                    }
                }
                lifecycleOwner.lifecycle.addObserver(observer)
                onDispose {
                    lifecycleOwner.lifecycle.removeObserver(observer)
                    if (registered) {
                        runCatching { context.unregisterReceiver(packageReceiver) }
                    }
                }
            }

            Aero18Theme(
                darkTheme = true,
                oledBlack = uiState.settings.ecoBatteryMode || uiState.settings.ultraPowerSaver,
                fontStyle = uiState.settings.fontStyle
            ) {
                Aero18HomeScreen(viewModel = viewModel)
            }
        }
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {
            PermissionAndDeviceHelper.applyIphoneSystemNavigationBars(this, hideSystemBars)
        }
    }
}
