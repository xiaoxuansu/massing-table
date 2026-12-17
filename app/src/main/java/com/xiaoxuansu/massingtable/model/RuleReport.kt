package com.xiaoxuansu.massingtable.model

enum class RuleId { HEIGHT, SETBACK, FLOOR_AREA_RATIO }

data class RuleResult(
    val id: RuleId,
    val title: String,
    val passed: Boolean,
    val detail: String,
)

data class Footprint(val widthMeters: Float, val depthMeters: Float) {
    val areaSqm: Float get() = widthMeters * depthMeters
}

data class RuleReport(
    val footprint: Footprint,
    val floors: Int,
    val grossFloorAreaSqm: Float,
    val floorAreaRatio: Float,
    val results: List<RuleResult>,
) {
    val allPassed: Boolean get() = results.all { it.passed }
    val failed: List<RuleResult> get() = results.filterNot { it.passed }
}
