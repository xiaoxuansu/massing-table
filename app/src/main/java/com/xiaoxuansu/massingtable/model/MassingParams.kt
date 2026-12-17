package com.xiaoxuansu.massingtable.model

data class MassingParams(
    val footprintRatio: Float,
    val heightMeters: Float,
    val setbackMeters: Float,
) {
    fun coerced(): MassingParams = MassingParams(
        footprintRatio = footprintRatio.coerceIn(FOOTPRINT_RANGE),
        heightMeters = heightMeters.coerceIn(HEIGHT_RANGE),
        setbackMeters = setbackMeters.coerceIn(SETBACK_RANGE),
    )

    companion object {
        val FOOTPRINT_RANGE = 0.2f..0.9f
        val HEIGHT_RANGE = 3.6f..40f
        val SETBACK_RANGE = 0f..8f
        val DEFAULT = MassingParams(footprintRatio = 0.6f, heightMeters = 18f, setbackMeters = 3f)
    }
}

fun ClosedFloatingPointRange<Float>.normalize(value: Float): Float =
    ((value - start) / (endInclusive - start)).coerceIn(0f, 1f)

fun ClosedFloatingPointRange<Float>.denormalize(fraction: Float): Float =
    start + (endInclusive - start) * fraction.coerceIn(0f, 1f)
