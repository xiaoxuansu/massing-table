package com.xiaoxuansu.massingtable.model

import kotlin.math.floor

data class Proposal(
    val params: MassingParams,
    val rationale: List<String>,
) {
    val changesSomething: Boolean get() = rationale.isNotEmpty()
}

object ProposalEngine {
    fun propose(site: Site, current: MassingParams): Proposal {
        val notes = mutableListOf<String>()
        var next = current.coerced()
        val report = MassingEvaluator.evaluate(site, next)

        if (!report.results.first { it.id == RuleId.SETBACK }.passed) {
            next = next.copy(setbackMeters = site.minSetbackMeters)
            notes += "Pushed the block back to the %.1f m setback line.".format(site.minSetbackMeters)
        }
        if (!report.results.first { it.id == RuleId.HEIGHT }.passed) {
            next = next.copy(heightMeters = site.maxHeightMeters)
            notes += "Capped height at the %.1f m limit.".format(site.maxHeightMeters)
        }
        next = fitFloorAreaRatio(site, next, notes)

        if (notes.isEmpty()) {
            val headroom = headroomHeight(site, next)
            if (headroom > next.heightMeters + site.floorToFloorMeters - 0.01f) {
                next = next.copy(heightMeters = headroom)
                notes += "All rules pass with room to spare; raised to %.1f m to use the allowed floor area.".format(headroom)
            }
        }
        return Proposal(next, notes)
    }

    private fun fitFloorAreaRatio(site: Site, params: MassingParams, notes: MutableList<String>): MassingParams {
        var next = params
        var report = MassingEvaluator.evaluate(site, next)
        if (report.floorAreaRatio <= site.maxFloorAreaRatio) return next

        val allowedGfa = site.maxFloorAreaRatio * site.areaSqm
        val buildableArea = MassingEvaluator.buildableWidth(site, next) * MassingEvaluator.buildableDepth(site, next)
        val targetRatio = allowedGfa / (buildableArea * report.floors)
        if (targetRatio >= MassingParams.FOOTPRINT_RANGE.start) {
            next = next.copy(footprintRatio = targetRatio.coerceIn(MassingParams.FOOTPRINT_RANGE))
            notes += "Trimmed the footprint to %.0f%% so the floor area ratio stays under %.2f.".format(
                next.footprintRatio * 100f, site.maxFloorAreaRatio,
            )
            return next
        }

        next = next.copy(footprintRatio = MassingParams.FOOTPRINT_RANGE.start)
        report = MassingEvaluator.evaluate(site, next)
        val allowedFloors = floor(allowedGfa / report.footprint.areaSqm).toInt().coerceAtLeast(1)
        next = next.copy(heightMeters = (allowedFloors * site.floorToFloorMeters).coerceIn(MassingParams.HEIGHT_RANGE))
        notes += "Footprint is already minimal; lowered to %d floors to meet the floor area ratio.".format(allowedFloors)
        return next
    }

    private fun headroomHeight(site: Site, params: MassingParams): Float {
        val footprintArea = MassingEvaluator.footprint(site, params).areaSqm
        val allowedGfa = site.maxFloorAreaRatio * site.areaSqm
        val floorsByFar = floor(allowedGfa / footprintArea).toInt()
        val floorsByHeight = floor(site.maxHeightMeters / site.floorToFloorMeters).toInt()
        val floors = minOf(floorsByFar, floorsByHeight).coerceAtLeast(1)
        return (floors * site.floorToFloorMeters).coerceIn(MassingParams.HEIGHT_RANGE)
    }
}
