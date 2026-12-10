package com.flipclock.open

import com.flipclock.open.model.HudEvent
import com.flipclock.open.model.HudState
import com.flipclock.open.model.reduceHudState
import org.junit.Assert.assertEquals
import org.junit.Test

class HudStateTest {

    @Test
    fun landscape_autoHidesVisibleHud_portraitDoesNot() {
        assertEquals(
            HudState.Hidden,
            reduceHudState(HudState.Visible, HudEvent.AutoHideTimeout, isLandscape = true)
        )
        assertEquals(
            HudState.Visible,
            reduceHudState(HudState.Visible, HudEvent.AutoHideTimeout, isLandscape = false)
        )
    }

    @Test
    fun fullscreen_locksOutSettingsAndOnlyTogglesExitButtonOnTap() {
        val fs = reduceHudState(HudState.Visible, HudEvent.EnterFullscreen, isLandscape = false)
        assertEquals(HudState.Fullscreen(showExitButton = false), fs)

        // Settings cannot open while locked in Fullscreen
        assertEquals(fs, reduceHudState(fs, HudEvent.OpenSettings, isLandscape = false))

        // Tapping reveals Exit Fullscreen button
        val revealed = reduceHudState(fs, HudEvent.ScreenTapped, isLandscape = false)
        assertEquals(HudState.Fullscreen(showExitButton = true), revealed)

        // Timeout hides Exit Fullscreen button again
        assertEquals(fs, reduceHudState(revealed, HudEvent.AutoHideTimeout, isLandscape = false))

        // Exiting returns cleanly to Visible
        assertEquals(HudState.Visible, reduceHudState(revealed, HudEvent.ExitFullscreen, isLandscape = false))
    }

    @Test
    fun rotatingToPortrait_revealsHiddenHud() {
        assertEquals(
            HudState.Visible,
            reduceHudState(HudState.Hidden, HudEvent.OrientationChanged(isLandscape = false), isLandscape = false)
        )
    }
}
