package io.github.anvilhawk.mediccalc

import io.github.anvilhawk.mediccalc.domain.YsiteMath
import io.github.anvilhawk.mediccalc.domain.YsiteStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class YsiteMathTest {

    @Test
    fun `critical EMS incompatibilities are flagged accurately`() {
        assertEquals(
            YsiteStatus.INCOMPATIBLE,
            YsiteMath.checkPair("sodium_bicarb", "norepinephrine").status
        )
        assertEquals(
            YsiteStatus.INCOMPATIBLE,
            YsiteMath.checkPair("ceftriaxone", "lr").status
        )
        assertEquals(
            YsiteStatus.INCOMPATIBLE,
            YsiteMath.checkPair("ceftriaxone", "calcium").status
        )
        assertEquals(
            YsiteStatus.INCOMPATIBLE,
            YsiteMath.checkPair("amiodarone", "heparin").status
        )
        assertEquals(
            YsiteStatus.INCOMPATIBLE,
            YsiteMath.checkPair("furosemide", "milrinone").status
        )
        assertEquals(
            YsiteStatus.INCOMPATIBLE,
            YsiteMath.checkPair("blood", "lr").status
        )
        assertEquals(
            YsiteStatus.INCOMPATIBLE,
            YsiteMath.checkPair("blood", "txa").status
        )
        assertEquals(
            YsiteStatus.INCOMPATIBLE,
            YsiteMath.checkPair("dobutamine", "heparin").status
        )
        assertEquals(
            YsiteStatus.INCOMPATIBLE,
            YsiteMath.checkPair("nicardipine", "lr").status
        )
    }

    @Test
    fun `standard compatible EMS co-infusions and blood with NS return compatible`() {
        assertEquals(
            YsiteStatus.COMPATIBLE,
            YsiteMath.checkPair("blood", "ns").status
        )
        assertEquals(
            YsiteStatus.COMPATIBLE,
            YsiteMath.checkPair("norepinephrine", "vasopressin").status
        )
        assertEquals(
            YsiteStatus.COMPATIBLE,
            YsiteMath.checkPair("fentanyl", "midazolam").status
        )
        assertEquals(
            YsiteStatus.COMPATIBLE,
            YsiteMath.checkPair("amiodarone", "d5w").status
        )
    }

    @Test
    fun `multi-drug lumen check flags single conflict among compatible drips`() {
        val result = YsiteMath.evaluateSelection(
            listOf("norepinephrine", "vasopressin", "sodium_bicarb")
        )
        assertEquals(YsiteStatus.INCOMPATIBLE, result.overallStatus)
        assertEquals(3, result.pairs.size)
        assertTrue(result.headline.contains("DO NOT MIX"))
        assertEquals(YsiteStatus.INCOMPATIBLE, YsiteMath.statusAgainstSelection("heparin", listOf("amiodarone")))
    }
}
