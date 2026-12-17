package com.xiaoxuansu.massingtable.content

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.pico.spatial.ui.foundation.content.SpatialView
import com.pico.spatial.ui.platform.LengthUnit
import com.pico.spatial.ui.platform.LocalPhysicalLengthConverter
import com.xiaoxuansu.massingtable.model.MassingState
import com.xiaoxuansu.massingtable.model.Site
import com.xiaoxuansu.massingtable.scene.MassingScene
import com.xiaoxuansu.massingtable.scene.SceneLayout
import com.xiaoxuansu.massingtable.ui.ControlPanel

@Composable
fun HomeVolume() {
    val state = remember { MassingState(Site.HARBOR_BLOCK) }
    Row(modifier = Modifier.fillMaxSize()) {
        ControlPanel(
            state = state,
            modifier = Modifier.width(380.dp).fillMaxHeight().padding(20.dp),
        )
        MassingView(state = state, modifier = Modifier.fillMaxHeight().weight(1f))
    }
}

@Composable
private fun MassingView(state: MassingState, modifier: Modifier = Modifier) {
    val converter = LocalPhysicalLengthConverter.current
    val scene = remember(state.site) { MassingScene(state.site) }
    BoxWithConstraints(modifier = modifier) {
        val widthMeters = converter.dpToLength(maxWidth, LengthUnit.Meters)
        val heightMeters = converter.dpToLength(maxHeight, LengthUnit.Meters)
        val layout = remember(widthMeters, heightMeters) { SceneLayout.fit(state.site, widthMeters, heightMeters) }
        SpatialView(
            modifier = Modifier.fillMaxSize(),
            update = { _, _ -> scene.apply(state.params, state.report, layout) },
        ) { content, _ ->
            content.addEntity(scene.root)
            scene.apply(state.params, state.report, layout)
        }
    }
}
