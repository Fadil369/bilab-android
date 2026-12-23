package com.brainsait.bilab

import com.brainsait.bilab.data.BadgeLogic
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BadgeLogicTest {

    @Test
    fun currentBadgeStartsAtMaker() {
        assertEquals("maker", BadgeLogic.current(0).id)
    }

    @Test
    fun currentBadgeUnlocksAtThresholds() {
        assertEquals("maker", BadgeLogic.current(399).id)
        assertEquals("builder", BadgeLogic.current(400).id)
        assertEquals("clinical", BadgeLogic.current(1000).id)
        assertEquals("lead", BadgeLogic.current(1800).id)
        assertEquals("fellow", BadgeLogic.current(2800).id)
        assertEquals("fellow", BadgeLogic.current(3000).id)
    }

    @Test
    fun nextBadgeIsTheFirstLockedOne() {
        assertEquals("builder", BadgeLogic.next(0)?.id)
        assertEquals("clinical", BadgeLogic.next(400)?.id)
        assertEquals(null, BadgeLogic.next(2800))
    }

    @Test
    fun newlyEarnedReportsCrossedThresholdsOnly() {
        val earned = BadgeLogic.newlyEarned(300, 700)
        assertEquals(listOf("builder"), earned.map { it.id })

        val two = BadgeLogic.newlyEarned(350, 1100)
        assertEquals(listOf("builder", "clinical"), two.map { it.id })

        assertTrue(BadgeLogic.newlyEarned(500, 600).isEmpty())
    }

    @Test
    fun progressPercentTracksTheCurrentBand() {
        assertEquals(0, BadgeLogic.progressPercent(0))
        assertEquals(75, BadgeLogic.progressPercent(300)) // 300 of 400 to Builder
        assertEquals(0, BadgeLogic.progressPercent(400))   // start of Clinical Builder band
        assertEquals(100, BadgeLogic.progressPercent(2800))
        assertEquals(100, BadgeLogic.progressPercent(3000))
    }
}
