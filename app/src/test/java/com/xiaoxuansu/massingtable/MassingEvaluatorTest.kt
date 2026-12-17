package com.xiaoxuansu.massingtable

import com.xiaoxuansu.massingtable.model.MassingEvaluator
import com.xiaoxuansu.massingtable.model.MassingParams
import com.xiaoxuansu.massingtable.model.RuleId
import com.xiaoxuansu.massingtable.model.Site
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MassingEvaluatorTest {
    private val site = Site.HARBOR_BLOCK

    @Test
    fun defaultSchemePassesEveryRule() {
        val report = MassingEvaluator.evaluate(site, MassingParams.DEFAULT)
        assertTrue(report.results.joinToString { "${it.id}=${it.passed}" }, report.allPassed)
    }

    @Test
    fun footprintKeepsBuildableAspectAndRatio() {
        val params = MassingParams(footprintRatio = 0.5f, heightMeters = 18f, setbackMeters = 3f)
        val footprint = MassingEvaluator.footprint(site, params)
        val buildable = (40f - 6f) * (30f - 6f)
        assertEquals(buildable * 0.5f, footprint.areaSqm, 0.01f)
        assertEquals((40f - 6f) / (30f - 6f), footprint.widthMeters / footprint.depthMeters, 0.001f)
    }

    @Test
    fun heightAboveLimitFailsOnlyHeightRule() {
        val report = MassingEvaluator.evaluate(site, MassingParams(0.4f, 30f, 3f))
        assertEquals(listOf(RuleId.HEIGHT), report.failed.map { it.id })
    }

    @Test
    fun setbackBelowMinimumFails() {
        val report = MassingEvaluator.evaluate(site, MassingParams(0.4f, 18f, 1f))
        assertFalse(report.results.first { it.id == RuleId.SETBACK }.passed)
    }

    @Test
    fun denseTallSchemeExceedsFloorAreaRatio() {
        val report = MassingEvaluator.evaluate(site, MassingParams(0.9f, 24f, 3f))
        assertTrue(report.floorAreaRatio > site.maxFloorAreaRatio)
        assertFalse(report.results.first { it.id == RuleId.FLOOR_AREA_RATIO }.passed)
    }

    @Test
    fun floorsRoundDownWithAtLeastOne() {
        assertEquals(5, MassingEvaluator.floors(site, MassingParams(0.5f, 18f, 3f)))
        assertEquals(1, MassingEvaluator.floors(site, MassingParams(0.5f, 3.6f, 3f)))
        assertEquals(1, MassingEvaluator.floors(site, MassingParams(0.5f, 2f, 3f)))
    }
}
