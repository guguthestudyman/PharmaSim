package com.example.ui.components

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.ui.theme.BioEmerald
import com.example.ui.theme.CrimsonAlert

internal fun lerpOffset(a: Offset, b: Offset, t: Float): Offset {
    val ct = t.coerceIn(0f, 1f)
    return Offset(a.x + (b.x - a.x) * ct, a.y + (b.y - a.y) * ct)
}

/**
 * Draws a Y/cup-shaped transmembrane receptor (e.g. D1, D2, MOR, 5-HT, HER2, IR, GLP-1R)
 * with glowing intracellular effector coupling when activation > 0.
 */
internal fun DrawScope.drawReceptorCup(
    tm: TextMeasurer,
    center: Offset,
    label: String,
    baseColor: Color,
    activeColor: Color,
    activation: Float,
    effectTag: String = ""
) {
    val act = activation.coerceIn(0f, 1f)
    val tone = if (act > 0.35f) activeColor else baseColor
    if (act > 0.15f) {
        drawCircle(tone.copy(alpha = 0.22f * act), radius = 22f, center = center)
    }
    // Transmembrane stalk
    drawRoundRect(
        color = tone.copy(alpha = 0.25f),
        topLeft = Offset(center.x - 10f, center.y - 6f),
        size = Size(20f, 22f),
        cornerRadius = CornerRadius(4f, 4f)
    )
    drawRoundRect(
        color = tone,
        topLeft = Offset(center.x - 10f, center.y - 6f),
        size = Size(20f, 22f),
        cornerRadius = CornerRadius(4f, 4f),
        style = Stroke(2.2f)
    )
    // Extracellular binding cup
    drawLine(tone, Offset(center.x - 12f, center.y - 16f), Offset(center.x - 6f, center.y - 6f), strokeWidth = 3f, cap = StrokeCap.Round)
    drawLine(tone, Offset(center.x + 12f, center.y - 16f), Offset(center.x + 6f, center.y - 6f), strokeWidth = 3f, cap = StrokeCap.Round)
    drawSceneLabel(tm, label, Offset(center.x - 18f, center.y - 31f), tone)
    if (effectTag.isNotEmpty() && act > 0.3f) {
        drawSceneLabel(tm, effectTag, Offset(center.x - 20f, center.y + 18f), activeColor.copy(alpha = act))
    }
}

/**
 * Draws a gated transmembrane ion channel (e.g. GABA-A, NMDA, Nav, Cav1.2, ENaC, GIRK, K_ATP, 5-HT3).
 */
internal fun DrawScope.drawIonChannel(
    tm: TextMeasurer,
    center: Offset,
    label: String,
    color: Color,
    openAmount: Float,
    blocked: Boolean = false
) {
    val gap = 4f + 7f * openAmount.coerceIn(0f, 1f)
    drawRoundRect(color.copy(alpha = 0.28f), Offset(center.x - gap - 8f, center.y - 15f), Size(8f, 30f), CornerRadius(3f, 3f))
    drawRoundRect(color, Offset(center.x - gap - 8f, center.y - 15f), Size(8f, 30f), CornerRadius(3f, 3f), style = Stroke(2f))
    drawRoundRect(color.copy(alpha = 0.28f), Offset(center.x + gap, center.y - 15f), Size(8f, 30f), CornerRadius(3f, 3f))
    drawRoundRect(color, Offset(center.x + gap, center.y - 15f), Size(8f, 30f), CornerRadius(3f, 3f), style = Stroke(2f))
    if (blocked) {
        drawCircle(CrimsonAlert, 5.5f, center)
        drawBlockX(center, 9f, CrimsonAlert)
    }
    drawSceneLabel(tm, label, Offset(center.x - 24f, center.y - 31f), color)
}

/**
 * Draws a catalytic enzyme pocket with notch (e.g. AADC, MAO-B, AChE, Ddn, KatG, InhA, rpoB, CYP51, HMG-CoA, ADH, COMT).
 */
internal fun DrawScope.drawEnzymePocket(
    tm: TextMeasurer,
    center: Offset,
    label: String,
    color: Color,
    locked: Boolean = false,
    progress: Float = 1f
) {
    val r = 15f
    drawCircle(color.copy(alpha = 0.22f), r, center)
    drawCircle(color, r, center, style = Stroke(2.4f))
    if (locked && progress > 0.25f) {
        drawBlockX(center, 8f, CrimsonAlert)
    } else {
        drawCircle(color.copy(alpha = 0.75f), 4.5f, center)
    }
    drawSceneLabel(tm, label, Offset(center.x - 24f, center.y - 30f), color)
}

/**
 * Draws a membrane transporter / pump (e.g. LAT1, SERT, NET, VMAT2, SGLT2, OAT, OCT1, P-gp, Na+/K+-ATPase).
 */
internal fun DrawScope.drawTransporterGate(
    tm: TextMeasurer,
    center: Offset,
    label: String,
    color: Color,
    blocked: Boolean = false
) {
    drawRoundRect(color.copy(alpha = 0.22f), Offset(center.x - 14f, center.y - 9f), Size(28f, 18f), CornerRadius(7f, 7f))
    drawRoundRect(color, Offset(center.x - 14f, center.y - 9f), Size(28f, 18f), CornerRadius(7f, 7f), style = Stroke(2.2f))
    if (blocked) {
        drawBlockX(center, 8f, CrimsonAlert)
    } else {
        drawLine(color, Offset(center.x - 6f, center.y), Offset(center.x + 6f, center.y), strokeWidth = 2f, cap = StrokeCap.Round)
    }
    drawSceneLabel(tm, label, Offset(center.x - 20f, center.y - 24f), color)
}

internal fun DrawScope.drawLigandOrb(
    tm: TextMeasurer,
    center: Offset,
    tag: String,
    color: Color,
    radius: Float = 6.5f
) {
    drawCircle(color.copy(alpha = 0.30f), radius * 1.65f, center)
    drawCircle(color, radius, center)
    drawCircle(Color.White.copy(alpha = 0.85f), radius * 0.36f, center)
    if (tag.isNotEmpty()) {
        drawSceneLabel(tm, tag, Offset(center.x - 14f, center.y - radius - 14f), color)
    }
}

internal fun DrawScope.drawAntibodyShape(
    base: Offset,
    color: Color,
    scale: Float = 1f
) {
    val s = scale
    drawLine(color, Offset(base.x, base.y + 11f * s), base, strokeWidth = 3f, cap = StrokeCap.Round)
    drawLine(color, base, Offset(base.x - 8.5f * s, base.y - 9f * s), strokeWidth = 3f, cap = StrokeCap.Round)
    drawLine(color, base, Offset(base.x + 8.5f * s, base.y - 9f * s), strokeWidth = 3f, cap = StrokeCap.Round)
}

internal fun DrawScope.drawBlockX(center: Offset, r: Float, color: Color) {
    drawLine(color, Offset(center.x - r, center.y - r), Offset(center.x + r, center.y + r), strokeWidth = 2.8f, cap = StrokeCap.Round)
    drawLine(color, Offset(center.x + r, center.y - r), Offset(center.x - r, center.y + r), strokeWidth = 2.8f, cap = StrokeCap.Round)
}

internal fun DrawScope.drawSceneArrow(
    start: Offset,
    end: Offset,
    color: Color,
    progress: Float = 1f
) {
    val tip = lerpOffset(start, end, progress.coerceIn(0f, 1f))
    drawLine(color, start, tip, strokeWidth = 2.4f, cap = StrokeCap.Round)
    if (progress > 0.2f) {
        drawCircle(color, 3.6f, tip)
    }
}

internal fun DrawScope.drawPentamerRing(
    center: Offset,
    radius: Float,
    color: Color,
    highlightSubunitColor: Color,
    poreOpenFactor: Float
) {
    for (i in 0 until 5) {
        val a = (i * 72.0 - 90.0) * kotlin.math.PI / 180.0
        val subCenter = Offset(
            center.x + radius * kotlin.math.cos(a).toFloat(),
            center.y + radius * kotlin.math.sin(a).toFloat()
        )
        val c = if (i == 0 || i == 2) highlightSubunitColor else color
        drawCircle(c.copy(alpha = 0.34f), 8.5f, subCenter)
        drawCircle(c, 8.5f, subCenter, style = Stroke(2f))
    }
    val poreR = 4.5f + 5.5f * poreOpenFactor.coerceIn(0f, 1f)
    drawCircle(BioEmerald.copy(alpha = 0.25f + 0.35f * poreOpenFactor), poreR, center)
}

internal fun DrawScope.drawSceneLabel(
    tm: TextMeasurer,
    text: String,
    pos: Offset,
    color: Color
) {
    drawText(
        textMeasurer = tm,
        text = text,
        topLeft = Offset(
            pos.x.coerceIn(8f, (size.width - 135f).coerceAtLeast(8f)),
            pos.y.coerceIn(22f, (size.height - 20f).coerceAtLeast(22f))
        ),
        style = TextStyle(color = color, fontSize = 8.6.sp, fontWeight = FontWeight.Bold)
    )
}
