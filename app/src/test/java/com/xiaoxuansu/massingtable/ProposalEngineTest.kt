package com.xiaoxuansu.massingtable

import com.xiaoxuansu.massingtable.model.MassingEvaluator
import com.xiaoxuansu.massingtable.model.MassingParams
import com.xiaoxuansu.massingtable.model.ProposalEngine
import com.xiaoxuansu.massingtable.model.Site
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ProposalEngineTest {
    private val site = Site.HARBOR_BLOCK

    @Test
    fun proposalAlwaysSatisfiesEveryRule() {
        val starts = listOf(
            MassingParams(0.9f, 40f, 0f),
            MassingParams(0.9f, 24f, 3f),
            MassingParams(0.2f, 40f, 8f),
            MassingParams(0.6f, 18f, 1f),
            MassingParams.DEFAULT,
        )
        starts.forEach { start ->
            val proposal = ProposalEngine.propose(site, start)
            val report = MassingEvaluator.evaluate(site, proposal.params)
            assertTrue("from $start got ${proposal.params}: ${report.failed}", report.allPassed)
        }
    }

    @Test
    fun failingSetbackAndHeightAreExplained() {
        val proposal = ProposalEngine.propose(site, MassingParams(0.4f, 30f, 1f))
        assertEquals(site.minSetbackMeters, proposal.params.setbackMeters, 0.001f)
        assertEquals(site.maxHeightMeters, proposal.params.heightMeters, 0.001f)
        assertEquals(2, proposal.rationale.size)
    }

    @Test
    fun passingSchemeWithHeadroomIsRaisedNotShrunk() {
        val start = MassingParams(0.4f, 7.2f, 3f)
        val proposal = ProposalEngine.propose(site, start)
        assertTrue(proposal.params.heightMeters > start.heightMeters)
        assertEquals(start.footprintRatio, proposal.params.footprintRatio, 0.001f)
    }

    @Test
    fun maxedOutSchemeProposesNoChange() {
        val maxed = ProposalEngine.propose(site, MassingParams(0.4f, 7.2f, 3f)).params
        val again = ProposalEngine.propose(site, maxed)
        assertTrue(again.rationale.isEmpty())
        assertEquals(maxed, again.params)
    }
}
