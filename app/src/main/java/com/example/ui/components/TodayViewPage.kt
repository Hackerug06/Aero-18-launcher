package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.model.BatteryTelemetry
import com.example.model.ConnectivitySnapshot
import com.example.model.LauncherSettings
import com.example.model.QuickNote
import com.example.model.WidgetItem
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.FrostedGlassDark
import com.example.ui.theme.GlassBorderDark
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun TodayViewPage(
    widgets: List<WidgetItem>,
    settings: LauncherSettings,
    battery: BatteryTelemetry,
    connectivity: ConnectivitySnapshot,
    timeMillis: Long,
    notes: List<QuickNote>,
    deviceSteps: Int,
    activityPermissionGranted: Boolean,
    torchOn: Boolean,
    isEditMode: Boolean,
    onOpenSearch: () -> Unit,
    onOpenAddWidget: () -> Unit,
    onOpenAeroSettings: () -> Unit,
    onOpenCustomize: () -> Unit,
    onToggleEcoMode: () -> Unit,
    onToggleUltraPowerSaver: () -> Unit,
    onRemoveWidget: (String) -> Unit,
    onCycleWidgetSize: (String) -> Unit,
    onOpenWeatherEditor: () -> Unit,
    onOpenNoteDialog: () -> Unit,
    onToggleNote: (String) -> Unit,
    onPickWidgetPhoto: () -> Unit,
    onLogMove: () -> Unit,
    onLogWater: () -> Unit,
    onRequestStepsPermission: () -> Unit,
    onToggleTorch: () -> Unit,
    onOpenSystemAction: (String) -> Unit,
    onOpenCamera: () -> Unit,
    onOpenBatteryIsland: () -> Unit,
    modifier: Modifier = Modifier
) {
    val dateHeader = SimpleDateFormat("EEEE, MMMM d", Locale.getDefault()).format(Date(timeMillis))

    BoxWithConstraints(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        val hPadding = if (maxWidth >= 600.dp) 24.dp else 18.dp
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 760.dp)
                .fillMaxSize()
                .testTag("today_view_page"),
            contentPadding = PaddingValues(start = hPadding, end = hPadding, top = 12.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(20.dp))
                    .background(FrostedGlassDark)
                    .border(1.dp, GlassBorderDark, RoundedCornerShape(20.dp))
                    .clickable(onClick = onOpenSearch)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = "Search",
                    tint = Color.White.copy(alpha = 0.72f),
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    text = "Search apps, widgets, math…",
                    color = Color.White.copy(alpha = 0.65f),
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = dateHeader.uppercase(),
                        color = CyanGlow,
                        style = MaterialTheme.typography.labelSmall
                    )
                    Text(
                        text = "Today",
                        color = Color.White,
                        style = MaterialTheme.typography.headlineMedium
                    )
                }
                Row(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(18.dp))
                        .background(FrostedGlassDark)
                        .border(1.dp, GlassBorderDark, RoundedCornerShape(18.dp))
                        .clickable(onClick = onOpenAeroSettings)
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                        .testTag("today_aero_settings_btn"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.Settings, contentDescription = "Aero Settings", tint = CyanGlow, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Settings", color = Color.White, style = MaterialTheme.typography.labelMedium)
                }
            }
        }

        // Dedicated Zero-Battery-Drain Power Efficiency Card
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(26.dp))
                    .background(FrostedGlassDark)
                    .border(1.dp, EmeraldGreen.copy(alpha = 0.35f), RoundedCornerShape(26.dp))
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(EmeraldGreen.copy(alpha = 0.18f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (battery.isCharging) Icons.Rounded.BatteryChargingFull else Icons.Rounded.Eco,
                                contentDescription = "Battery Efficiency",
                                tint = EmeraldGreen,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Zero-Drain Power Engine",
                                color = Color.White,
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "${battery.levelPercent}% • ${String.format(Locale.US, "%.1f", battery.temperatureC)}°C • 0% idle polling",
                                color = EmeraldGreen,
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }
                    Switch(
                        checked = settings.ecoBatteryMode,
                        onCheckedChange = { onToggleEcoMode() },
                        modifier = Modifier.testTag("today_eco_switch")
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Event-driven system clock, lifecycle-bound sensors, and OLED dark surfaces keep battery usage ultra-low.",
                    color = Color.White.copy(alpha = 0.72f),
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            if (settings.ultraPowerSaver) EmeraldGreen.copy(alpha = 0.2f)
                            else Color.White.copy(alpha = 0.06f)
                        )
                        .clickable(onClick = onToggleUltraPowerSaver)
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Ultra Power Saver",
                            color = Color.White,
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "Pitch-black minimal home with essential apps only",
                            color = if (settings.ultraPowerSaver) EmeraldGreen else Color.White.copy(alpha = 0.65f),
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                    Switch(
                        checked = settings.ultraPowerSaver,
                        onCheckedChange = { onToggleUltraPowerSaver() },
                        modifier = Modifier.testTag("today_ultra_power_switch")
                    )
                }
            }
        }

        items(widgets, key = { it.id }) { widget ->
            LauncherWidgetCard(
                widget = widget,
                settings = settings,
                battery = battery,
                connectivity = connectivity,
                timeMillis = timeMillis,
                notes = notes,
                deviceSteps = deviceSteps,
                activityPermissionGranted = activityPermissionGranted,
                torchOn = torchOn,
                isEditMode = isEditMode,
                onRemove = { onRemoveWidget(widget.id) },
                onCycleSize = { onCycleWidgetSize(widget.id) },
                onOpenWeatherEditor = onOpenWeatherEditor,
                onOpenNoteDialog = onOpenNoteDialog,
                onToggleNote = onToggleNote,
                onPickWidgetPhoto = onPickWidgetPhoto,
                onLogMove = onLogMove,
                onLogWater = onLogWater,
                onRequestStepsPermission = onRequestStepsPermission,
                onToggleTorch = onToggleTorch,
                onOpenSystemAction = onOpenSystemAction,
                onOpenCamera = onOpenCamera,
                onOpenBatteryIsland = onOpenBatteryIsland,
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(20.dp))
                        .background(FrostedGlassDark)
                        .border(1.dp, GlassBorderDark, RoundedCornerShape(20.dp))
                        .clickable(onClick = onOpenAddWidget)
                        .padding(vertical = 12.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Add Widget", color = Color.White, style = MaterialTheme.typography.labelMedium)
                }
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(20.dp))
                        .background(FrostedGlassDark)
                        .border(1.dp, GlassBorderDark, RoundedCornerShape(20.dp))
                        .clickable(onClick = onOpenAeroSettings)
                        .padding(vertical = 12.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.Settings, contentDescription = null, tint = CyanGlow, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Aero Settings", color = Color.White, style = MaterialTheme.typography.labelMedium)
                }
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(20.dp))
                        .background(FrostedGlassDark)
                        .border(1.dp, GlassBorderDark, RoundedCornerShape(20.dp))
                        .clickable(onClick = onOpenCustomize)
                        .padding(vertical = 12.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.Tune, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Customize", color = Color.White, style = MaterialTheme.typography.labelMedium)
                }
            }
        }
        }
    }
}
