package com.brainsait.bilab

import com.brainsait.bilab.data.CoachEngine
import com.brainsait.bilab.data.Dialect
import com.brainsait.bilab.data.Lang
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CoachEngineTest {

    @Test
    fun greetingUsesTheLearnersName() {
        val en = CoachEngine.greeting(Lang.EN, Dialect.MSA, "Noura", 9)
        assertTrue(en.contains("Noura"))
    }

    @Test
    fun greetingFallsBackWhenNameIsBlank() {
        assertTrue(CoachEngine.greeting(Lang.EN, Dialect.MSA, "  ", 9).contains("builder"))
        assertTrue(CoachEngine.greeting(Lang.AR, Dialect.NAJDI, "", 9).contains("بطل"))
    }

    @Test
    fun dialectsProduceDifferentArabicGreetings() {
        val msa = CoachEngine.greeting(Lang.AR, Dialect.MSA, "سارة", 20)
        val najdi = CoachEngine.greeting(Lang.AR, Dialect.NAJDI, "سارة", 20)
        val hijazi = CoachEngine.greeting(Lang.AR, Dialect.HIJAZI, "سارة", 20)
        assertNotEquals(msa, najdi)
        assertNotEquals(najdi, hijazi)
    }

    @Test
    fun tipsRotateAndStayInRange() {
        val en = CoachEngine.tip(Lang.EN, Dialect.MSA, 0)
        val ar = CoachEngine.tip(Lang.AR, Dialect.NAJDI, 1)
        assertTrue(en.isNotBlank())
        assertTrue(ar.isNotBlank())
        assertNotEquals(en, ar)
    }
}
