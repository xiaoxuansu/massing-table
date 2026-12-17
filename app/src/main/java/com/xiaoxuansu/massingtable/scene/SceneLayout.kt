package com.xiaoxuansu.massingtable.scene

import com.xiaoxuansu.massingtable.model.MassingParams
import com.xiaoxuansu.massingtable.model.Site

data class SceneLayout(
    val metersPerSiteMeter: Float,
    val plateTopY: Float,
) {
    fun length(siteMeters: Float): Float = siteMeters * metersPerSiteMeter

    companion object {
        fun fit(site: Site, viewWidthMeters: Float, viewHeightMeters: Float): SceneLayout {
            val byWidth = viewWidthMeters * 0.72f / site.widthMeters
            val byDepth = viewWidthMeters * 0.72f / site.depthMeters
            val byHeight = viewHeightMeters * 0.78f / MassingParams.HEIGHT_RANGE.endInclusive
            val scale = minOf(byWidth, byDepth, byHeight).coerceAtLeast(0.0005f)
            return SceneLayout(
                metersPerSiteMeter = scale,
                plateTopY = -viewHeightMeters * 0.42f,
            )
        }
    }
}
