package com.flipclock.open

import com.flipclock.open.model.HudEvent
import com.flipclock.open.model.HudState
import com.flipclock.open.model.reduceHudState
import org.junit.Assert.assertEquals
import org.junit.Test

class HudStateTest {

    @Test
    fun visibleHud_autoHidesAndTogglesOnTap() {
        assertEquals(
            HudState.Hidden,
            reduceHudState(HudState.Visible, HudEvent.AutoHideTimeout)
        )
        assertEquals(
            HudState.Hidden,
            reduceHudState(HudState.Visible, HudEvent.ScreenTapped)
        )
        assertEquals(
            HudState.Visible,
            reduceHudState(HudState.Hidden, HudEvent.ScreenTapped)
        )
    }

    @Test
    fun fullscreen_locksOutSettingsAndOnlyTogglesExitButtonOnTap() {
        val fs = reduceHudState(HudState.Visible, HudEvent.EnterFullscreen)
        assertEquals(HudState.Fullscreen(showExitButton = false), fs)

        // Settings cannot open while locked in Fullscreen
        assertEquals(fs, reduceHudState(fs, HudEvent.OpenSettings))
        // PageChanged cannot exit or unlock Fullscreen
        assertEquals(fs, reduceHudState(fs, HudEvent.PageChanged))

        // Tapping reveals Exit Fullscreen button
        val revealed = reduceHudState(fs, HudEvent.ScreenTapped)
        assertEquals(HudState.Fullscreen(showExitButton = true), revealed)

        // Timeout hides Exit Fullscreen button again
        assertEquals(fs, reduceHudState(revealed, HudEvent.AutoHideTimeout))

        // Exiting returns cleanly to Visible
        assertEquals(HudState.Visible, reduceHudState(revealed, HudEvent.ExitFullscreen))
    }

    @Test
    fun settingsOpen_ignoresAutoHideTimeout() {
        assertEquals(
            HudState.SettingsOpen,
            reduceHudState(HudState.SettingsOpen, HudEvent.AutoHideTimeout)
        )
        assertEquals(
            HudState.Visible,
            reduceHudState(HudState.SettingsOpen, HudEvent.CloseSettings)
        )
    }
}
