package com.example.ui.components

import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.BatterySaver
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.Brightness6
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DirectionsWalk
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.Gesture
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.IconStyleMode
import com.example.model.LauncherFontStyle
import com.example.model.LauncherSettings
import com.example.model.NavigationMode
import com.example.model.WallpaperPreset
import com.example.system.PermissionSummary
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.FrostedGlassDark
import com.example.ui.theme.GlassBorderDark
import com.example.ui.theme.IconTintPresets
import com.example.ui.theme.PureOledBlack
import com.example.ui.theme.SapphireBlue
import com.example.ui.theme.VioletIndigo
import com.example.ui.theme.fontFamilyPairFor

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AeroSettingsScreen(
    settings: LauncherSettings,
    permissions: PermissionSummary,
    onBack: () -> Unit,
    onSelectNavigationMode: (NavigationMode) -> Unit,
    onToggleFullscreenImmersive: () -> Unit,
    onToggleSystemNavTakeover: () -> Unit,
    onToggleControlLockScreen: () -> Unit,
    onToggleIphoneNotificationBanners: () -> Unit,
    onTestLockScreen: () -> Unit,
    onRequestAllRuntimePermissions: () -> Unit,
    onRequestDefaultHome: () -> Unit,
    onRequestAccessibilityNav: () -> Unit,
    onRequestNotificationListener: () -> Unit,
    onRequestNotifications: () -> Unit,
    onRequestBluetooth: () -> Unit,
    onRequestLocation: () -> Unit,
    onRequestActivityRecognition: () -> Unit,
    onRequestCameraAndAudio: () -> Unit,
    onRequestWriteSettings: () -> Unit,
    onOpenAndroidGestureSettings: () -> Unit,
    onOpenSystemSettings: (String) -> Unit,
    onSelectFontStyle: (LauncherFontStyle) -> Unit,
    onSelectIconStyle: (IconStyleMode) -> Unit,
    onToggleUseIphoneIcons: () -> Unit,
    onSelectTintColor: (Long) -> Unit,
    onSelectWallpaper: (WallpaperPreset) -> Unit,
    onPickCustomWallpaper: () -> Unit,
    onApplySystemWallpaper: () -> Unit,
    onToggleEcoMode: () -> Unit,
    onToggleUltraPowerSaver: () -> Unit,
    onToggleChargingCartoon: () -> Unit,
    onToggleAutoStartOnBoot: () -> Unit,
    onToggleDynamicIslandAlwaysShow: () -> Unit,
    onToggleHaptics: () -> Unit
) {
    BackHandler(onBack = onBack)

    val density = LocalDensity.current
    val hasStatusInset = WindowInsets.statusBars.getTop(density) > 0
    val hasNavInset = WindowInsets.navigationBars.getBottom(density) > 0

    val anyRuntimeMissing = !permissions.notificationsGranted ||
        !permissions.bluetoothConnectGranted ||
        !permissions.coarseLocationGranted ||
        !permissions.activityRecognitionGranted ||
        !permissions.cameraGranted ||
        !permissions.recordAudioGranted

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PureOledBlack)
            .then(
                if (hasStatusInset) Modifier.windowInsetsPadding(WindowInsets.statusBars)
                else Modifier.windowInsetsPadding(WindowInsets.displayCutout)
            )
            .then(if (hasNavInset) Modifier.windowInsetsPadding(WindowInsets.navigationBars) else Modifier)
            .testTag("aero_settings_screen"),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 720.dp)
                .fillMaxSize()
        ) {
            // Top Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("aero_settings_back")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = CyanGlow
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Aero 18 Settings",
                        color = Color.White,
                        style = MaterialTheme.typography.headlineMedium
                    )
                    Text(
                        text = "iPhone Takeover, Lock Screen, Fonts & Power",
                        color = Color.White.copy(alpha = 0.65f),
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 18.dp, end = 18.dp, bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Quick Setup Banner
                if (anyRuntimeMissing || !permissions.isDefaultHome || !permissions.accessibilityNavEnabled || !permissions.notificationListenerGranted) {
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(24.dp))
                                .background(SapphireBlue.copy(alpha = 0.16f))
                                .border(1.dp, CyanGlow.copy(alpha = 0.42f), RoundedCornerShape(24.dp))
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "Complete Phone Takeover",
                                color = Color.White,
                                style = MaterialTheme.typography.titleLarge
                            )
                            Text(
                                text = "Enable default launcher, iPhone navigation bar, lock screen control, and live notifications.",
                                color = Color.White.copy(alpha = 0.78f),
                                style = MaterialTheme.typography.bodyMedium
                            )
                            if (anyRuntimeMissing) {
                                Button(
                                    onClick = onRequestAllRuntimePermissions,
                                    colors = ButtonDefaults.buttonColors(containerColor = SapphireBlue),
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Allow Device Permissions", color = Color.White)
                                }
                            }
                        }
                    }
                }

                // Section 1: Launcher, Fullscreen & System Navigation
                item {
                    SettingsSectionTitle("Launcher & System Navigation")
                }

                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        SettingsActionCard(
                            icon = Icons.Rounded.Home,
                            title = "Default Home Launcher",
                            subtitle = if (permissions.isDefaultHome) "Aero 18 is active as your Home screen" else "Set Aero 18 as your default launcher",
                            granted = permissions.isDefaultHome,
                            accent = SapphireBlue,
                            onClick = onRequestDefaultHome
                        )
                        SettingsActionCard(
                            icon = Icons.Rounded.AccessibilityNew,
                            title = "Phone-Wide Navigation Service",
                            subtitle = "Take over Back, Home, Recents & Lock Screen across apps",
                            granted = permissions.accessibilityNavEnabled,
                            accent = CyanGlow,
                            onClick = onRequestAccessibilityNav
                        )
                        SettingsActionCard(
                            icon = Icons.Rounded.Gesture,
                            title = "Android Navigation Bar Mode",
                            subtitle = "Switch system bar to Gesture Navigation to avoid 3 buttons",
                            granted = false,
                            actionLabel = "Open",
                            accent = VioletIndigo,
                            onClick = onOpenAndroidGestureSettings
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            NavigationMode.entries.forEach { mode ->
                                val active = settings.navigationMode == mode
                                Row(
                                    modifier = Modifier
                                        .weight(1f)
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(18.dp))
                                        .background(if (active) SapphireBlue else FrostedGlassDark)
                                        .border(1.dp, if (active) CyanGlow else GlassBorderDark, RoundedCornerShape(18.dp))
                                        .clickable { onSelectNavigationMode(mode) }
                                        .padding(horizontal = 12.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Text(mode.label, color = Color.White, style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }

                        SettingsSwitchCard(
                            icon = Icons.Rounded.Fullscreen,
                            title = "True Fullscreen Mode",
                            subtitle = "Hide Android status & gesture bars inside Aero 18",
                            checked = settings.fullscreenImmersive,
                            accent = CyanGlow,
                            onToggle = onToggleFullscreenImmersive
                        )
                        SettingsSwitchCard(
                            icon = Icons.Rounded.Home,
                            title = "Launch Instantly on Restart",
                            subtitle = "Open Aero 18 automatically as soon as phone boots up",
                            checked = settings.autoStartOnBoot,
                            accent = EmeraldGreen,
                            onToggle = onToggleAutoStartOnBoot
                        )
                        SettingsSwitchCard(
                            icon = Icons.Rounded.Gesture,
                            title = "Floating Nav Pill in Other Apps",
                            subtitle = "Show single iPhone bottom pill outside Aero 18 (requires service)",
                            checked = settings.systemNavTakeover,
                            accent = SapphireBlue,
                            onToggle = onToggleSystemNavTakeover
                        )
                    }
                }

                // Section 2: iPhone Lock Screen & Notifications
                item {
                    SettingsSectionTitle("iPhone Lock Screen & Notifications")
                }

                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        SettingsSwitchCard(
                            icon = Icons.Rounded.Lock,
                            title = "iPhone Lock Screen Control",
                            subtitle = "Show iPhone Lock Screen when screen wakes (requires Nav Service)",
                            checked = settings.controlLockScreen,
                            accent = CyanGlow,
                            onToggle = onToggleControlLockScreen
                        )
                        SettingsActionCard(
                            icon = Icons.Rounded.NotificationsActive,
                            title = "iPhone Notification Access",
                            subtitle = "Display phone notifications on Lock Screen & top banners",
                            granted = permissions.notificationListenerGranted,
                            accent = AmberGold,
                            onClick = onRequestNotificationListener
                        )
                        SettingsSwitchCard(
                            icon = Icons.Rounded.NotificationsNone,
                            title = "iPhone Top Notification Banners",
                            subtitle = "Slide frosted notification alerts below Dynamic Island",
                            checked = settings.iphoneNotificationBanners,
                            accent = AmberGold,
                            onToggle = onToggleIphoneNotificationBanners
                        )
                        OutlinedButton(
                            onClick = onTestLockScreen,
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Preview iPhone Lock Screen", color = CyanGlow)
                        }
                    }
                }

                // Section 3: Typography & Fonts (including Postcard!)
                item {
                    SettingsSectionTitle("Typography & Fonts")
                }

                item {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        LauncherFontStyle.entries.forEach { font ->
                            val selected = settings.fontStyle == font
                            val fontFam = fontFamilyPairFor(font).first
                            Column(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(if (selected) SapphireBlue else FrostedGlassDark)
                                    .border(1.dp, if (selected) CyanGlow else GlassBorderDark, RoundedCornerShape(18.dp))
                                    .clickable { onSelectFontStyle(font) }
                                    .padding(horizontal = 14.dp, vertical = 10.dp)
                                    .testTag("settings_font_${font.name}")
                            ) {
                                Text(
                                    text = font.label,
                                    color = Color.White,
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontFamily = fontFam,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                )
                                Text(
                                    text = font.tagline,
                                    color = if (selected) Color.White.copy(alpha = 0.9f) else Color.White.copy(alpha = 0.62f),
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = fontFam)
                                )
                            }
                        }
                    }
                }

                // Section 4: Icons & Wallpapers
                item {
                    SettingsSectionTitle("iPhone Icons & Wallpaper")
                }

                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        SettingsSwitchCard(
                            icon = Icons.Rounded.Settings,
                            title = "iPhone App Icons",
                            subtitle = "Apply iOS 18 squircles to stock system apps",
                            checked = settings.useIphoneIcons,
                            accent = CyanGlow,
                            onToggle = onToggleUseIphoneIcons
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            IconStyleMode.entries.forEach { mode ->
                                val selected = settings.iconStyle == mode
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(if (selected) SapphireBlue else FrostedGlassDark)
                                        .border(1.dp, if (selected) CyanGlow else GlassBorderDark, RoundedCornerShape(14.dp))
                                        .clickable { onSelectIconStyle(mode) }
                                        .padding(vertical = 10.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(mode.label, color = Color.White, style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            IconTintPresets.forEach { hex ->
                                val selected = settings.tintColorHex == hex && settings.iconStyle == IconStyleMode.TINTED
                                Box(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(Color(hex))
                                        .border(
                                            width = if (selected) 3.dp else 1.dp,
                                            color = if (selected) Color.White else Color.White.copy(alpha = 0.25f),
                                            shape = CircleShape
                                        )
                                        .clickable { onSelectTintColor(hex) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (selected) {
                                        Icon(Icons.Rounded.Check, contentDescription = "Selected", tint = Color.Black, modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                        }
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            WallpaperPreset.entries.filter { it != WallpaperPreset.CUSTOM_PHOTO }.forEach { preset ->
                                val selected = settings.wallpaperPreset == preset
                                Box(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(if (selected) SapphireBlue else FrostedGlassDark)
                                        .border(1.dp, if (selected) CyanGlow else GlassBorderDark, RoundedCornerShape(16.dp))
                                        .clickable { onSelectWallpaper(preset) }
                                        .padding(horizontal = 14.dp, vertical = 10.dp)
                                ) {
                                    Text(preset.label, color = Color.White, style = MaterialTheme.typography.labelMedium)
                                }
                            }
                            Row(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(if (settings.wallpaperPreset == WallpaperPreset.CUSTOM_PHOTO) SapphireBlue else FrostedGlassDark)
                                    .border(1.dp, GlassBorderDark, RoundedCornerShape(16.dp))
                                    .clickable(onClick = onPickCustomWallpaper)
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, tint = CyanGlow, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("My Photo", color = Color.White, style = MaterialTheme.typography.labelMedium)
                            }
                        }
                        OutlinedButton(
                            onClick = onApplySystemWallpaper,
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Set as Phone Home & Lock Wallpaper", color = CyanGlow)
                        }
                    }
                }

                // Section 5: Battery & Power
                item {
                    SettingsSectionTitle("Battery & Dynamic Island")
                }

                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        SettingsSwitchCard(
                            icon = Icons.Rounded.Eco,
                            title = "Zero-Drain Power Engine",
                            subtitle = "Zero idle polling, event-driven clock & OLED dark dimming",
                            checked = settings.ecoBatteryMode,
                            accent = EmeraldGreen,
                            onToggle = onToggleEcoMode
                        )
                        SettingsSwitchCard(
                            icon = Icons.Rounded.BatterySaver,
                            title = "Ultra Power Saver",
                            subtitle = "Pitch-black minimal home with essential apps only",
                            checked = settings.ultraPowerSaver,
                            accent = EmeraldGreen,
                            onToggle = onToggleUltraPowerSaver
                        )
                        SettingsSwitchCard(
                            icon = Icons.Rounded.BatterySaver,
                            title = "Charging Cartoon Runner",
                            subtitle = "Animate an energetic cartoon mascot running when charging",
                            checked = settings.chargingCartoonEnabled,
                            accent = CyanGlow,
                            onToggle = onToggleChargingCartoon
                        )
                        SettingsSwitchCard(
                            icon = Icons.Rounded.Settings,
                            title = "Always Show Dynamic Island",
                            subtitle = "Keep compact pill visible at the top",
                            checked = settings.dynamicIslandAlwaysShow,
                            accent = CyanGlow,
                            onToggle = onToggleDynamicIslandAlwaysShow
                        )
                        SettingsSwitchCard(
                            icon = Icons.Rounded.Settings,
                            title = "Haptic Touch Feedback",
                            subtitle = "Subtle vibration on gestures and presses",
                            checked = settings.hapticsEnabled,
                            accent = SapphireBlue,
                            onToggle = onToggleHaptics
                        )
                    }
                }

                // Section 6: Device Permissions & System
                item {
                    SettingsSectionTitle("Device Permissions")
                }

                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        SettingsActionCard(
                            icon = Icons.Rounded.Brightness6,
                            title = "Modify System Brightness & Rotation",
                            subtitle = "Required by Control Center brightness & rotation lock",
                            granted = permissions.writeSettingsGranted,
                            accent = AmberGold,
                            onClick = onRequestWriteSettings
                        )
                        SettingsActionCard(
                            icon = Icons.Rounded.NotificationsActive,
                            title = "Post Timer Alerts",
                            subtitle = "Notify when Dynamic Island timer completes",
                            granted = permissions.notificationsGranted,
                            accent = AmberGold,
                            onClick = onRequestNotifications
                        )
                        SettingsActionCard(
                            icon = Icons.Rounded.Bluetooth,
                            title = "Bluetooth Status",
                            subtitle = "Display Bluetooth state in Control Center",
                            granted = permissions.bluetoothConnectGranted,
                            accent = CyanGlow,
                            onClick = onRequestBluetooth
                        )
                        SettingsActionCard(
                            icon = Icons.Rounded.LocationOn,
                            title = "Coarse Weather Location",
                            subtitle = "One-shot city forecast lookup",
                            granted = permissions.coarseLocationGranted,
                            accent = EmeraldGreen,
                            onClick = onRequestLocation
                        )
                        SettingsActionCard(
                            icon = Icons.Rounded.DirectionsWalk,
                            title = "Activity Step Sensor",
                            subtitle = "Track daily steps in Activity widget",
                            granted = permissions.activityRecognitionGranted,
                            accent = EmeraldGreen,
                            onClick = onRequestActivityRecognition
                        )
                        SettingsActionCard(
                            icon = Icons.Rounded.CameraAlt,
                            title = "Camera",
                            subtitle = "Capture photos & video in iPhone Camera",
                            granted = permissions.cameraGranted,
                            accent = CyanGlow,
                            onClick = onRequestCameraAndAudio
                        )
                        SettingsActionCard(
                            icon = Icons.Rounded.Mic,
                            title = "Microphone",
                            subtitle = "Audio for video capture",
                            granted = permissions.recordAudioGranted,
                            accent = VioletIndigo,
                            onClick = onRequestCameraAndAudio
                        )
                        SettingsActionCard(
                            icon = Icons.Rounded.Settings,
                            title = "Android System Settings",
                            subtitle = "Open full device Settings app",
                            granted = false,
                            actionLabel = "Open",
                            accent = Color.White,
                            onClick = { onOpenSystemSettings(Settings.ACTION_SETTINGS) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsSectionTitle(title: String) {
    Text(
        text = title.uppercase(),
        color = CyanGlow,
        style = MaterialTheme.typography.labelMedium,
        modifier = Modifier.padding(top = 6.dp, start = 4.dp)
    )
}

@Composable
private fun SettingsSwitchCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    accent: Color,
    onToggle: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(20.dp))
            .background(FrostedGlassDark)
            .border(1.dp, GlassBorderDark, RoundedCornerShape(20.dp))
            .clickable(onClick = onToggle)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column {
                Text(title, color = Color.White, style = MaterialTheme.typography.titleMedium)
                Text(subtitle, color = Color.White.copy(alpha = 0.65f), style = MaterialTheme.typography.labelSmall)
            }
        }
        Spacer(Modifier.width(8.dp))
        Switch(checked = checked, onCheckedChange = { onToggle() })
    }
}

@Composable
private fun SettingsActionCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    granted: Boolean,
    accent: Color,
    actionLabel: String = "Enable",
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(20.dp))
            .background(FrostedGlassDark)
            .border(
                1.dp,
                if (granted) EmeraldGreen.copy(alpha = 0.42f) else GlassBorderDark,
                RoundedCornerShape(20.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column {
                Text(title, color = Color.White, style = MaterialTheme.typography.titleMedium)
                Text(subtitle, color = Color.White.copy(alpha = 0.65f), style = MaterialTheme.typography.labelSmall)
            }
        }
        Spacer(Modifier.width(8.dp))
        if (granted) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(EmeraldGreen.copy(alpha = 0.18f))
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Icon(Icons.Rounded.CheckCircle, contentDescription = "Active", tint = EmeraldGreen, modifier = Modifier.size(14.dp))
                Spacer(Modifier.width(4.dp))
                Text("Active", color = EmeraldGreen, style = MaterialTheme.typography.labelSmall)
            }
        } else {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(SapphireBlue)
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text(actionLabel, color = Color.White, style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}
