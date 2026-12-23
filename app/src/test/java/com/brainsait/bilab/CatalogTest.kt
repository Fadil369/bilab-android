package com.brainsait.bilab

import com.brainsait.bilab.data.Catalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CatalogTest {

    @Test
    fun catalogHasTenChallengesWithUniqueIds() {
        assertEquals(10, Catalog.challenges.size)
        assertEquals(10, Catalog.challenges.map { it.id }.toSet().size)
    }

    @Test
    fun everyChallengeHasCompleteBilingualContent() {
        Catalog.challenges.forEach { c ->
            assertTrue("title en ${c.id}", c.title.en.isNotBlank())
            assertTrue("title ar ${c.id}", c.title.ar.isNotBlank())
            assertTrue("summary ${c.id}", c.summary.en.isNotBlank() && c.summary.ar.isNotBlank())
            assertTrue("detail ${c.id}", c.detail.en.isNotBlank() && c.detail.ar.isNotBlank())
            assertEquals("outcomes ${c.id}", 3, c.outcomes.size)
            assertTrue("xp ${c.id}", c.xp > 0)
            assertTrue("weeks ${c.id}", c.weeks > 0)
            assertNotNull("track ${c.id}", Catalog.trackById(c.trackId))
        }
    }

    @Test
    fun badgesAreOrderedByThreshold() {
        val thresholds = Catalog.badges.map { it.xpNeeded }
        assertEquals(thresholds.sorted(), thresholds)
        assertEquals(0, thresholds.first())
        assertTrue(thresholds.last() <= Catalog.totalXp())
    }

    @Test
    fun allTracksAreUsed() {
        val used = Catalog.challenges.map { it.trackId }.toSet()
        assertEquals(Catalog.tracks.map { it.id }.toSet(), used)
    }
}
