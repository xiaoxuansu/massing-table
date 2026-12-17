package com.xiaoxuansu.massingtable.model

import kotlin.math.floor
import kotlin.math.sqrt

object MassingEvaluator {
    fun buildableWidth(site: Site, params: MassingParams): Float =
        (site.widthMeters - 2f * params.setbackMeters).coerceAtLeast(1f)

    fun buildableDepth(site: Site, params: MassingParams): Float =
        (site.depthMeters - 2f * params.setbackMeters).coerceAtLeast(1f)

    fun footprint(site: Site, params: MassingParams): Footprint {
        val width = buildableWidth(site, params)
        val depth = buildableDepth(site, params)
        val area = width * depth * params.footprintRatio
        val aspect = width / depth
        val footprintWidth = sqrt(area * aspect)
        return Footprint(footprintWidth, area / footprintWidth)
    }

    fun floors(site: Site, params: MassingParams): Int =
        floor(params.heightMeters / site.floorToFloorMeters).toInt().coerceAtLeast(1)

    fun evaluate(site: Site, params: MassingParams): RuleReport {
        val footprint = footprint(site, params)
        val floors = floors(site, params)
        val grossFloorArea = footprint.areaSqm * floors
        val far = grossFloorArea / site.areaSqm

        val height = RuleResult(
            id = RuleId.HEIGHT,
            title = "Height limit",
            passed = params.heightMeters <= site.maxHeightMeters + EPSILON,
            detail = "%.1f m of %.1f m allowed".format(params.heightMeters, site.maxHeightMeters),
        )
        val setback = RuleResult(
            id = RuleId.SETBACK,
            title = "Minimum setback",
            passed = params.setbackMeters + EPSILON >= site.minSetbackMeters,
            detail = "%.1f m, needs %.1f m".format(params.setbackMeters, site.minSetbackMeters),
        )
        val farRule = RuleResult(
            id = RuleId.FLOOR_AREA_RATIO,
            title = "Floor area ratio",
            passed = far <= site.maxFloorAreaRatio + EPSILON,
            detail = "%.2f of %.2f allowed".format(far, site.maxFloorAreaRatio),
        )
        return RuleReport(
            footprint = footprint,
            floors = floors,
            grossFloorAreaSqm = grossFloorArea,
            floorAreaRatio = far,
            results = listOf(height, setback, farRule),
        )
    }

    private const val EPSILON = 0.001f
}
