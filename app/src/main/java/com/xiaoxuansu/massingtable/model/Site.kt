package com.xiaoxuansu.massingtable.model

data class Site(
    val name: String,
    val widthMeters: Float,
    val depthMeters: Float,
    val maxHeightMeters: Float,
    val minSetbackMeters: Float,
    val maxFloorAreaRatio: Float,
    val floorToFloorMeters: Float = 3.6f,
) {
    val areaSqm: Float get() = widthMeters * depthMeters

    companion object {
        val HARBOR_BLOCK = Site(
            name = "Harbor Block 12",
            widthMeters = 40f,
            depthMeters = 30f,
            maxHeightMeters = 24f,
            minSetbackMeters = 3f,
            maxFloorAreaRatio = 2.5f,
        )
    }
}
