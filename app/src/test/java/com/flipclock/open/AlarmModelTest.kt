package com.flipclock.open

import com.flipclock.open.model.PomodoroPhase
import org.junit.Assert.assertEquals
import org.junit.Test

class AlarmModelTest {

    @Test
    fun pomodoroPhases_haveExpectedDurations() {
        assertEquals(25 * 60, PomodoroPhase.FOCUS.defaultSeconds)
        assertEquals(5 * 60, PomodoroPhase.SHORT_BREAK.defaultSeconds)
        assertEquals(15 * 60, PomodoroPhase.LONG_BREAK.defaultSeconds)
    }
}
