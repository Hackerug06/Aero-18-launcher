package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.FlashlightOff
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.BatteryTelemetry
import com.example.model.LauncherSettings
import com.example.system.IphoneNotificationItem
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.FrostedGlassDark
import com.example.ui.theme.GlassBorderDark
import com.example.ui.theme.SapphireBlue
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun LockScreenOverlay(
    timeMillis: Long,
    battery: BatteryTelemetry,
    settings: LauncherSettings,
    torchOn: Boolean,
    notifications: List<IphoneNotificationItem> = emptyList(),
    notificationAccessGranted: Boolean = true,
    onToggleTorch: () -> Unit,
    onOpenCamera: () -> Unit,
    onOpenNotification: (IphoneNotificationItem) -> Unit = {},
    onDismissNotification: (String) -> Unit = {},
    onClearAllNotifications: () -> Unit = {},
    onOpenNotificationSettings: () -> Unit = {},
    onUnlock: () -> Unit
) {
    BackHandler(onBack = onUnlock)

    val date = Date(timeMillis)
    val dateHeader = SimpleDateFormat("EEEE, MMMM d", Locale.getDefault()).format(date)
    val clockText = SimpleDateFormat("HH:mm", Locale.getDefault()).format(date)
    var dragUpOffset by remember { mutableFloatStateOf(0f) }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xF204060D), Color(0xEB0A1224), Color(0xF5030408))
                )
            )
            .windowInsetsPadding(WindowInsets.displayCutout)
            .pointerInput(Unit) {
                detectVerticalDragGestures(
                    onDragStart = { dragUpOffset = 0f },
                    onVerticalDrag = { _, dragAmount ->
                        dragUpOffset += dragAmount
                        if (dragUpOffset < -160f) {
                            dragUpOffset = 0f
                            onUnlock()
                        }
                    },
                    onDragEnd = { dragUpOffset = 0f }
                )
            }
            .padding(horizontal = 22.dp, vertical = 16.dp)
            .testTag("lock_screen_overlay"),
        contentAlignment = Alignment.Center
    ) {
        val compactHeight = maxHeight < 540.dp
        val clockSize = if (compactHeight) 56.sp else 84.sp

        Column(
            modifier = Modifier
                .widthIn(max = 580.dp)
                .fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Lock Icon + Date + Clock + Lock Widgets
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = if (compactHeight) 8.dp else 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Rounded.Lock,
                    contentDescription = "Locked",
                    tint = Color.White.copy(alpha = 0.78f),
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = dateHeader,
                    color = Color.White.copy(alpha = 0.85f),
                    style = MaterialTheme.typography.titleLarge
                )
                Text(
                    text = clockText,
                    color = Color.White.copy(alpha = 0.96f),
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontSize = clockSize,
                        lineHeight = if (compactHeight) 60.sp else 88.sp,
                        fontFeatureSettings = "tnum"
                    )
                )

                Spacer(Modifier.height(12.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LockMiniWidget(
                        icon = if (battery.isCharging) Icons.Rounded.BatteryChargingFull else Icons.Rounded.Eco,
                        text = "${battery.levelPercent}%",
                        tint = EmeraldGreen
                    )
                    if (settings.weatherTempC != null && settings.weatherCity.isNotBlank()) {
                        LockMiniWidget(
                            icon = Icons.Rounded.WbSunny,
                            text = "${settings.weatherTempC}° ${settings.weatherCity}",
                            tint = AmberGold
                        )
                    }
                }
            }

            // iPhone Notification Stack on Lock Screen
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(vertical = 12.dp)
            ) {
                if (!notificationAccessGranted) {
                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(22.dp))
                            .background(FrostedGlassDark)
                            .border(1.dp, CyanGlow.copy(alpha = 0.35f), RoundedCornerShape(22.dp))
                            .clickable(onClick = onOpenNotificationSettings)
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(SapphireBlue.copy(alpha = 0.25f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.NotificationsActive,
                                contentDescription = null,
                                tint = CyanGlow,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Show iPhone Lock Screen Notifications",
                                color = Color.White,
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "Tap to allow Notification Access so messages & alerts appear here",
                                color = Color.White.copy(alpha = 0.68f),
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }
                } else if (notifications.isNotEmpty()) {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("lock_notifications_list"),
                        verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.Bottom),
                        contentPadding = PaddingValues(vertical = 4.dp)
                    ) {
                        if (notifications.size > 1) {
                            item {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Notifications",
                                        color = Color.White.copy(alpha = 0.85f),
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    Text(
                                        text = "Clear All",
                                        color = CyanGlow,
                                        style = MaterialTheme.typography.labelMedium,
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(FrostedGlassDark)
                                            .clickable(onClick = onClearAllNotifications)
                                            .padding(horizontal = 12.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }

                        items(notifications, key = { it.key }) { item ->
                            IphoneNotificationCard(
                                item = item,
                                onOpen = { onOpenNotification(item) },
                                onDismiss = { onDismissNotification(item.key) }
                            )
                        }
                    }
                }
            }

            // Bottom Lock Screen Action Buttons & Swipe-Up Indicator
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onToggleTorch,
                        modifier = Modifier.testTag("lock_torch_button")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(if (torchOn) AmberGold.copy(alpha = 0.28f) else FrostedGlassDark)
                                .border(1.dp, GlassBorderDark, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (torchOn) Icons.Rounded.FlashlightOn else Icons.Rounded.FlashlightOff,
                                contentDescription = "Flashlight",
                                tint = if (torchOn) AmberGold else Color.White
                            )
                        }
                    }

                    Row(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(24.dp))
                            .background(FrostedGlassDark)
                            .border(1.dp, CyanGlow.copy(alpha = 0.4f), RoundedCornerShape(24.dp))
                            .clickable(onClick = onUnlock)
                            .padding(horizontal = 18.dp, vertical = 10.dp)
                            .testTag("lock_unlock_button"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LockOpen,
                            contentDescription = "Unlock",
                            tint = CyanGlow,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(7.dp))
                        Text(
                            text = "Swipe up or tap",
                            color = Color.White,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold)
                        )
                    }

                    IconButton(
                        onClick = {
                            onUnlock()
                            onOpenCamera()
                        },
                        modifier = Modifier.testTag("lock_camera_button")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(FrostedGlassDark)
                                .border(1.dp, GlassBorderDark, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CameraAlt,
                                contentDescription = "Open Camera",
                                tint = Color.White
                            )
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))

                // Authentic single white iPhone home indicator bar
                Box(
                    modifier = Modifier
                        .width(134.dp)
                        .height(5.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(Color.White.copy(alpha = 0.85f))
                )
            }
        }

        ChargingCartoonRunnerOverlay(
            isCharging = battery.isCharging,
            enabled = settings.chargingCartoonEnabled && !settings.ultraPowerSaver,
            batteryPercent = battery.levelPercent,
            ecoBatteryMode = settings.ecoBatteryMode
        )
    }
}

@Composable
fun IphoneNotificationCard(
    item: IphoneNotificationItem,
    onOpen: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(Color(0xD61C2232))
            .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(22.dp))
            .clickable(onClick = onOpen)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(11.dp))
                .background(SapphireBlue.copy(alpha = 0.28f)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = item.appName.take(1).uppercase(),
                color = CyanGlow,
                style = MaterialTheme.typography.titleMedium
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = item.appName,
                    color = Color.White.copy(alpha = 0.72f),
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = formatRelativeNotificationTime(item.postTimeMillis),
                    color = Color.White.copy(alpha = 0.55f),
                    style = MaterialTheme.typography.labelSmall
                )
            }
            Text(
                text = item.title,
                color = Color.White,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (item.text.isNotBlank()) {
                Text(
                    text = item.text,
                    color = Color.White.copy(alpha = 0.82f),
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        if (item.isClearable) {
            IconButton(onClick = onDismiss) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Dismiss Notification",
                    tint = Color.White.copy(alpha = 0.65f),
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

private fun formatRelativeNotificationTime(postTimeMillis: Long): String {
    val diffSec = ((System.currentTimeMillis() - postTimeMillis) / 1000L).coerceAtLeast(0L)
    return when {
        diffSec < 60L -> "now"
        diffSec < 3600L -> "${diffSec / 60L}m ago"
        diffSec < 86400L -> "${diffSec / 3600L}h ago"
        else -> SimpleDateFormat("MMM d", Locale.getDefault()).format(Date(postTimeMillis))
    }
}

@Composable
private fun LockMiniWidget(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String,
    tint: Color
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(18.dp))
            .background(FrostedGlassDark)
            .border(1.dp, GlassBorderDark, RoundedCornerShape(18.dp))
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(6.dp))
        Text(text = text, color = Color.White, style = MaterialTheme.typography.labelMedium)
    }
}
