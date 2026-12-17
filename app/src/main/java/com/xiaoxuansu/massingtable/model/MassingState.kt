package com.xiaoxuansu.massingtable.model

import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

data class SchemeSlot(
    val label: String,
    val params: MassingParams? = null,
    val floorAreaRatio: Float? = null,
    val allPassed: Boolean? = null,
) {
    val isFilled: Boolean get() = params != null
}

@Stable
class MassingState(val site: Site) {
    var params by mutableStateOf(MassingParams.DEFAULT)
        private set

    val report: RuleReport by derivedStateOf { MassingEvaluator.evaluate(site, params) }

    var slots by mutableStateOf(listOf(SchemeSlot("A"), SchemeSlot("B")))
        private set

    var proposal by mutableStateOf<Proposal?>(null)
        private set

    fun setFootprintRatio(value: Float) = update(params.copy(footprintRatio = value))

    fun setHeightMeters(value: Float) = update(params.copy(heightMeters = value))

    fun setSetbackMeters(value: Float) = update(params.copy(setbackMeters = value))

    fun saveToSlot(index: Int) {
        val current = report
        slots = slots.mapIndexed { i, slot ->
            if (i == index) slot.copy(params = params, floorAreaRatio = current.floorAreaRatio, allPassed = current.allPassed) else slot
        }
    }

    fun loadSlot(index: Int) {
        slots.getOrNull(index)?.params?.let { update(it) }
    }

    fun askAdvisor() {
        proposal = ProposalEngine.propose(site, params)
    }

    fun applyProposal() {
        proposal?.let { update(it.params) }
        proposal = null
    }

    fun dismissProposal() {
        proposal = null
    }

    private fun update(next: MassingParams) {
        params = next.coerced()
    }
}
