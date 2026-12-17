package com.xiaoxuansu.massingtable.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pico.spatial.ui.design.Button
import com.pico.spatial.ui.design.PicoTheme
import com.pico.spatial.ui.design.Slider
import com.pico.spatial.ui.design.Text
import com.xiaoxuansu.massingtable.model.MassingParams
import com.xiaoxuansu.massingtable.model.MassingState
import com.xiaoxuansu.massingtable.model.RuleResult
import com.xiaoxuansu.massingtable.model.denormalize
import com.xiaoxuansu.massingtable.model.normalize

@Composable
fun ControlPanel(state: MassingState, modifier: Modifier = Modifier) {
    val params = state.params
    val report = state.report
    Column(
        modifier = modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(text = "Massing Table", style = PicoTheme.typography.titleLarge)
        Text(
            text = "${state.site.name}  ${state.site.widthMeters.toInt()} x ${state.site.depthMeters.toInt()} m",
            style = PicoTheme.typography.bodyLarge,
            color = MUTED,
        )

        ParameterSlider(
            label = "Footprint",
            valueText = "%.0f%% of buildable".format(params.footprintRatio * 100f),
            fraction = MassingParams.FOOTPRINT_RANGE.normalize(params.footprintRatio),
            onFraction = { state.setFootprintRatio(MassingParams.FOOTPRINT_RANGE.denormalize(it)) },
        )
        ParameterSlider(
            label = "Height",
            valueText = "%.1f m, %d floors".format(params.heightMeters, report.floors),
            fraction = MassingParams.HEIGHT_RANGE.normalize(params.heightMeters),
            onFraction = { state.setHeightMeters(MassingParams.HEIGHT_RANGE.denormalize(it)) },
        )
        ParameterSlider(
            label = "Setback",
            valueText = "%.1f m each side".format(params.setbackMeters),
            fraction = MassingParams.SETBACK_RANGE.normalize(params.setbackMeters),
            onFraction = { state.setSetbackMeters(MassingParams.SETBACK_RANGE.denormalize(it)) },
        )

        Spacer(Modifier.height(4.dp))
        Text(text = "Rules", style = PicoTheme.typography.titleLarge)
        report.results.forEach { RuleRow(it) }
        Text(
            text = "Footprint %.1f x %.1f m   GFA %.0f m2   FAR %.2f".format(
                report.footprint.widthMeters,
                report.footprint.depthMeters,
                report.grossFloorAreaSqm,
                report.floorAreaRatio,
            ),
            style = PicoTheme.typography.bodyLarge,
            color = MUTED,
            fontSize = 14.sp,
        )

        Spacer(Modifier.height(4.dp))
        Text(text = "Schemes", style = PicoTheme.typography.titleLarge)
        state.slots.forEachIndexed { index, slot ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                Button(onClick = { state.saveToSlot(index) }) { Text("Save ${slot.label}") }
                Button(onClick = { state.loadSlot(index) }, enabled = slot.isFilled) { Text("Load ${slot.label}") }
                Text(
                    text = slot.params?.let { p ->
                        "%.0f%%  %.1f m  FAR %.2f  %s".format(
                            p.footprintRatio * 100f, p.heightMeters, slot.floorAreaRatio ?: 0f,
                            if (slot.allPassed == true) "ok" else "fails",
                        )
                    } ?: "empty",
                    style = PicoTheme.typography.bodyLarge,
                    color = MUTED,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(top = 10.dp),
                )
            }
        }

        Spacer(Modifier.height(4.dp))
        Text(text = "Advisor", style = PicoTheme.typography.titleLarge)
        val proposal = state.proposal
        if (proposal == null) {
            Button(onClick = { state.askAdvisor() }) { Text("Ask advisor") }
            Text(
                text = "Rule-based for now: fixes failing rules first, then uses spare floor area.",
                style = PicoTheme.typography.bodyLarge,
                color = MUTED,
                fontSize = 13.sp,
            )
        } else {
            if (proposal.changesSomething) {
                proposal.rationale.forEach { line ->
                    Text(text = line, style = PicoTheme.typography.bodyLarge, fontSize = 14.sp)
                }
                Text(
                    text = "Proposed: %.0f%%  %.1f m  setback %.1f m".format(
                        proposal.params.footprintRatio * 100f,
                        proposal.params.heightMeters,
                        proposal.params.setbackMeters,
                    ),
                    style = PicoTheme.typography.bodyLarge,
                    color = MUTED,
                    fontSize = 13.sp,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = { state.applyProposal() }) { Text("Apply") }
                    Button(onClick = { state.dismissProposal() }) { Text("Keep mine") }
                }
            } else {
                Text(text = "Nothing to change: all rules pass and the floor area is used up.", style = PicoTheme.typography.bodyLarge, fontSize = 14.sp)
                Button(onClick = { state.dismissProposal() }) { Text("OK") }
            }
        }
    }
}

@Composable
private fun ParameterSlider(label: String, valueText: String, fraction: Float, onFraction: (Float) -> Unit) {
    Column {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(text = label, style = PicoTheme.typography.bodyLarge)
            Text(text = valueText, style = PicoTheme.typography.bodyLarge, color = MUTED)
        }
        Slider(value = fraction, onValueChange = onFraction, modifier = Modifier.fillMaxWidth())
    }
}

@Composable
private fun RuleRow(result: RuleResult) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(
            text = (if (result.passed) "PASS  " else "FAIL  ") + result.title,
            style = PicoTheme.typography.bodyLarge,
            color = if (result.passed) PASS else FAIL,
        )
        Text(text = result.detail, style = PicoTheme.typography.bodyLarge, color = MUTED, fontSize = 14.sp)
    }
}

private val MUTED = Color(0xB3FFFFFF)
private val PASS = Color(0xFF7FD4A0)
private val FAIL = Color(0xFFF08C7A)
