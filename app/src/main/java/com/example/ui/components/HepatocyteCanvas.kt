package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.sp
import com.example.data.model.DrugEntity
import com.example.ui.theme.AmberEnzyme
import com.example.ui.theme.BioEmerald
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.NeuralIndigo
import com.example.ui.theme.OncologyViolet
import kotlin.math.hypot

enum class HepatocyteZone(val title: String, val subtitle: String) {
    UPTAKE("Captação Sinusoidal", "Transporte passivo e OATP1B1/OCT1 da veia porta"),
    PHASE1("Fase I — Retículo Liso (CYP450)", "Oxidação, redução e hidrólise via NADPH + O₂"),
    PHASE2("Fase II — Conjugação Citosólica", "UGT (UDPGA), SULT (PAPS), GST (GSH) e NAT2"),
    EFFLUX("Efluxo Biliar & Renal", "Excreção canalicular (P-gp/MRP2) vs sinusoidal (MRP3/4 -> Rim)")
}

@Composable
fun HepatocyteCanvas(
    drug: DrugEntity,
    selectedZone: HepatocyteZone,
    cypModulatorMode: String, // "NORMAL", "INHIBITOR", "INDUCER"
    onZoneSelected: (HepatocyteZone) -> Unit,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "hepFlow")
    val phaseState = infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "hepPhase"
    )
    val textMeasurer = rememberTextMeasurer(cacheSize = 16)
    val outlineColor = MaterialTheme.colorScheme.outline
    val surfaceColor = MaterialTheme.colorScheme.surface

    val zoneCoords = remember {
        listOf(
            HepatocyteZone.UPTAKE to Offset(0.16f, 0.50f),
            HepatocyteZone.PHASE1 to Offset(0.42f, 0.38f),
            HepatocyteZone.PHASE2 to Offset(0.62f, 0.62f),
            HepatocyteZone.EFFLUX to Offset(0.86f, 0.48f)
        )
    }

    val sinusoidLabel = remember(textMeasurer) {
        textMeasurer.measure(
            text = "Sinusóide\nPortal",
            style = TextStyle(color = CrimsonAlert, fontSize = 10.sp, fontWeight = FontWeight.Bold)
        )
    }
    val nucleusLabel = remember(textMeasurer) {
        textMeasurer.measure(
            text = "Núcleo\n(PXR/CAR)",
            style = TextStyle(color = NeuralIndigo, fontSize = 9.sp, fontWeight = FontWeight.Bold)
        )
    }
    val bileLabel = remember(textMeasurer) {
        textMeasurer.measure(
            text = "Bile / Rim\n(MRP2/OAT)",
            style = TextStyle(color = BioEmerald, fontSize = 10.sp, fontWeight = FontWeight.Bold)
        )
    }
    val station0Label = remember(textMeasurer) {
        textMeasurer.measure(
            text = "OATP1B1\nCaptação",
            style = TextStyle(color = Color.White, fontSize = 9.5.sp, fontWeight = FontWeight.Bold)
        )
    }
    val station1Label = remember(textMeasurer) {
        textMeasurer.measure(
            text = "FASE I\nCYP450 / REL",
            style = TextStyle(color = Color.White, fontSize = 9.5.sp, fontWeight = FontWeight.Bold)
        )
    }
    val station2Label = remember(textMeasurer) {
        textMeasurer.measure(
            text = "FASE II\nUGT/SULT/GSH",
            style = TextStyle(color = Color.White, fontSize = 9.5.sp, fontWeight = FontWeight.Bold)
        )
    }
    val station3Label = remember(textMeasurer, drug.biliaryRenalSplit) {
        textMeasurer.measure(
            text = "EFLUXO\n${drug.biliaryRenalSplit.take(16)}",
            style = TextStyle(color = Color.White, fontSize = 9.5.sp, fontWeight = FontWeight.Bold)
        )
    }

    val streamColor = when (cypModulatorMode) {
        "INHIBITOR" -> CrimsonAlert
        "INDUCER" -> BioEmerald
        else -> ElectricCyan
    }

    Spacer(
        modifier = modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectTapGestures { tap ->
                    val w = size.width.toFloat()
                    val h = size.height.toFloat()
                    val nearest = zoneCoords.minByOrNull { (_, rel) ->
                        hypot(tap.x - rel.x * w, tap.y - rel.y * h)
                    }
                    if (nearest != null) {
                        onZoneSelected(nearest.first)
                    }
                }
            }
            .drawWithCache {
                val w = size.width
                val h = size.height
                val p0 = Offset(w * 0.16f, h * 0.50f)
                val p1 = Offset(w * 0.42f, h * 0.38f)
                val p2 = Offset(w * 0.62f, h * 0.62f)
                val p3 = Offset(w * 0.86f, h * 0.48f)
                val track = Path().apply {
                    moveTo(p0.x, p0.y)
                    lineTo(p1.x, p1.y)
                    lineTo(p2.x, p2.y)
                    lineTo(p3.x, p3.y)
                }
                val hepRectLeft = w * 0.20f
                val hepRectWidth = w * 0.58f
                val nucleusRadius = minOf(w, h) * 0.13f
                val nucleusCenter = Offset(w * 0.36f, h * 0.72f)

                onDrawBehind {
                    // Left: Sinusoidal Blood Vessel
                    drawRoundRect(
                        color = CrimsonAlert.copy(alpha = 0.16f),
                        topLeft = Offset(8f, 12f),
                        size = Size(w * 0.15f, h - 24f),
                        cornerRadius = CornerRadius(14f, 14f)
                    )
                    drawText(textLayoutResult = sinusoidLabel, topLeft = Offset(14f, 22f))

                    // Center: Polygonal Hepatocyte Membrane
                    drawRoundRect(
                        color = surfaceColor.copy(alpha = 0.72f),
                        topLeft = Offset(hepRectLeft, 12f),
                        size = Size(hepRectWidth, h - 24f),
                        cornerRadius = CornerRadius(24f, 24f)
                    )
                    drawRoundRect(
                        color = outlineColor,
                        topLeft = Offset(hepRectLeft, 12f),
                        size = Size(hepRectWidth, h - 24f),
                        cornerRadius = CornerRadius(24f, 24f),
                        style = Stroke(3f)
                    )

                    // Hepatocyte Nucleus
                    drawCircle(
                        color = NeuralIndigo.copy(alpha = 0.22f),
                        radius = nucleusRadius,
                        center = nucleusCenter
                    )
                    drawCircle(
                        color = NeuralIndigo,
                        radius = nucleusRadius,
                        center = nucleusCenter,
                        style = Stroke(2f)
                    )
                    drawText(textLayoutResult = nucleusLabel, topLeft = Offset(w * 0.30f, h * 0.68f))

                    // Right: Bile Canaliculus & Renal Efflux
                    drawRoundRect(
                        color = BioEmerald.copy(alpha = 0.16f),
                        topLeft = Offset(w * 0.82f, 12f),
                        size = Size(w * 0.16f, h - 24f),
                        cornerRadius = CornerRadius(14f, 14f)
                    )
                    drawText(textLayoutResult = bileLabel, topLeft = Offset(w * 0.83f, 22f))

                    drawPath(track, streamColor.copy(alpha = 0.45f), style = Stroke(4f, cap = StrokeCap.Round))

                    // Moving drug/metabolite particle along P0 -> P1 -> P2 -> P3
                    val phase = phaseState.value
                    val seg = (phase * 3f).coerceAtMost(2.999f)
                    val localT = seg - seg.toInt()
                    val (a, b) = when (seg.toInt()) {
                        0 -> p0 to p1
                        1 -> p1 to p2
                        else -> p2 to p3
                    }
                    val mx = a.x + (b.x - a.x) * localT
                    val my = a.y + (b.y - a.y) * localT
                    drawCircle(streamColor.copy(alpha = 0.5f), 14f, Offset(mx, my))
                    drawCircle(Color.White, 6f, Offset(mx, my))

                    drawStationBox(station0Label, p0, ElectricCyan, selectedZone == HepatocyteZone.UPTAKE)
                    drawStationBox(station1Label, p1, AmberEnzyme, selectedZone == HepatocyteZone.PHASE1)
                    drawStationBox(station2Label, p2, OncologyViolet, selectedZone == HepatocyteZone.PHASE2)
                    drawStationBox(station3Label, p3, BioEmerald, selectedZone == HepatocyteZone.EFFLUX)
                }
            }
    )
}

private fun DrawScope.drawStationBox(
    textLayout: TextLayoutResult,
    center: Offset,
    color: Color,
    isSelected: Boolean
) {
    val boxW = 104f
    val boxH = 54f
    val tl = Offset(center.x - boxW / 2f, center.y - boxH / 2f)
    drawRoundRect(
        color = if (isSelected) color.copy(alpha = 0.35f) else Color(0xCC0B192C),
        topLeft = tl,
        size = Size(boxW, boxH),
        cornerRadius = CornerRadius(12f, 12f)
    )
    drawRoundRect(
        color = if (isSelected) Color.White else color,
        topLeft = tl,
        size = Size(boxW, boxH),
        cornerRadius = CornerRadius(12f, 12f),
        style = Stroke(width = if (isSelected) 3.5f else 2f)
    )
    drawText(
        textLayoutResult = textLayout,
        topLeft = Offset(tl.x + 8f, tl.y + 8f)
    )
}

