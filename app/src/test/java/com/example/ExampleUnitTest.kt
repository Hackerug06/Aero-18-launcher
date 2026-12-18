package com.example

import com.example.model.AppCategory
import com.example.model.InstalledApp
import com.example.model.IphoneIconType
import com.example.model.LauncherFontStyle
import com.example.model.LauncherSettings
import com.example.ui.components.resolveIphoneIconType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun postcardFontIsAvailable() {
        val fonts = LauncherFontStyle.entries
        assertTrue(fonts.any { it == LauncherFontStyle.POSTCARD && it.label == "Postcard" })
    }

    @Test
    fun thirdPartyCalculatorDoesNotDuplicateIphoneCalculatorIcon() {
        val calcEs = InstalledApp(
            packageName = "com.math.calces.free",
            activityName = "MainActivity",
            label = "CalcES",
            category = AppCategory.PRODUCTIVITY,
            isSystemApp = false
        )
        val stockCalc = InstalledApp(
            packageName = "com.google.android.calculator",
            activityName = "Calculator",
            label = "Calculator",
            category = AppCategory.UTILITIES,
            isSystemApp = true
        )

        assertNull(resolveIphoneIconType(calcEs, emptyMap(), useIphoneIcons = true))
        assertEquals(IphoneIconType.CALCULATOR, resolveIphoneIconType(stockCalc, emptyMap(), useIphoneIcons = true))
    }

    @Test
    fun defaultSettingsEnableFullscreenLockScreenAndNavTakeover() {
        val defaults = LauncherSettings()
        assertTrue(defaults.fullscreenImmersive)
        assertTrue(defaults.controlLockScreen)
        assertTrue(defaults.systemNavTakeover)
        assertTrue(defaults.iphoneNotificationBanners)
    }
}
