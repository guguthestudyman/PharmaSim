package com.example.ui.components

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AmberEnzyme
import com.example.ui.theme.BioEmerald
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.NeuralIndigo
import com.example.ui.theme.OncologyViolet
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private fun DrawScope.drawExpMicroLabel(tm: TextMeasurer, text: String, pos: Offset, color: Color) {
    drawText(
        textMeasurer = tm,
        text = text,
        topLeft = Offset(pos.x.coerceIn(8f, (size.width - 140f).coerceAtLeast(8f)), pos.y.coerceIn(20f, size.height - 18f)),
        style = TextStyle(color = color, fontSize = 9.3.sp, fontWeight = FontWeight.Bold)
    )
}

// === BACTÉRIA ESPECÍFICA 1: HELICOBACTER PYLORI ===
internal fun DrawScope.drawBacteriaHelicobacterPylori(
    profile: MechanismVisualProfile, w: Float, h: Float, minD: Float, progress: Float, outcome: Float, tm: TextMeasurer
) {
    val cx = w * 0.56f
    val cy = h * 0.52f
    val rx = minD * 0.28f
    val ry = minD * 0.14f

    // Alkaline NH3 cloud (shrinks as Bismuth/PPI/Clari eradicates it)
    drawCircle(AmberEnzyme.copy(alpha = 0.18f * (1f - 0.7f * outcome)), rx * 1.15f, Offset(cx, cy))
    // Curved spiral body
    val body = Path().apply {
        moveTo(cx - rx, cy)
        cubicTo(cx - rx * 0.35f, cy - ry * 1.4f, cx + rx * 0.35f, cy + ry * 0.8f, cx + rx, cy - ry * 0.2f)
        cubicTo(cx + rx * 0.85f, cy + ry * 1.1f, cx - rx * 0.25f, cy + ry * 1.4f, cx - rx, cy)
        close()
    }
    drawPath(body, CrimsonAlert.copy(alpha = 0.18f * (1f - 0.4f * outcome)))
    drawPath(body, if (outcome > 0.5f) BioEmerald else CrimsonAlert, style = Stroke(3.6f, join = StrokeJoin.Round))

    // Bundle of 4 polar sheathed flagella on the left
    for (f in -1..2) {
        val flagPath = Path().apply {
            val sx = cx - rx
            val sy = cy + f * 4f
            moveTo(sx, sy)
            val wave = sin(progress * 6.0 * PI + f).toFloat() * 8f * (1f - outcome)
            cubicTo(sx - 24f, sy - 10f + wave, sx - 46f, sy + 12f - wave, sx - 68f, sy + f * 6f)
        }
        drawPath(flagPath, ElectricCyan.copy(alpha = 1f - 0.35f * outcome), style = Stroke(2.2f, cap = StrokeCap.Round))
    }

    drawExpMicroLabel(tm, "Helicobacter pylori: Bacilo Espiralado + Flagelos + Urease (NH₃)", Offset(w * 0.18f, cy - ry * 2.1f), CrimsonAlert)
    drawExpMicroLabel(tm, "${profile.targetLabel} • ${profile.reactantLabel}", Offset(w * 0.20f, cy + ry * 1.8f), AmberEnzyme)
    drawMicrobeMechanismOverlay(profile, w, h, minD, progress, outcome, tm)
    drawOutcomeBanner(tm, profile.outcomeBanner, Offset(cx, cy), BioEmerald, outcome)
}

// === BACTÉRIA ESPECÍFICA 2: CLOSTRIDIOIDES DIFFICILE (com Endósporo) ===
internal fun DrawScope.drawBacteriaClostridioides(
    profile: MechanismVisualProfile, w: Float, h: Float, minD: Float, progress: Float, outcome: Float, tm: TextMeasurer
) {
    val bx = w * 0.24f
    val by = h * 0.33f
    val bw = w * 0.60f
    val bh = h * 0.38f

    drawRoundRect(OncologyViolet.copy(alpha = 0.14f * (1f - 0.4f * outcome)), Offset(bx, by), Size(bw, bh), CornerRadius(bh / 2f, bh / 2f))
    drawRoundRect(
        OncologyViolet.copy(alpha = 1f - 0.35f * outcome), Offset(bx, by), Size(bw, bh), CornerRadius(bh / 2f, bh / 2f),
        style = Stroke(6f, pathEffect = if (outcome > 0.25f) PathEffect.dashPathEffect(floatArrayOf(18f, 9f * outcome)) else null)
    )
    // Refractile terminal endospore (right pole)
    val sporeCenter = Offset(bx + bw - bh * 0.45f, by + bh * 0.5f)
    drawOval(AmberEnzyme.copy(alpha = 0.25f * (1f - 0.4f * outcome)), Offset(sporeCenter.x - 18f, sporeCenter.y - 14f), Size(36f, 28f))
    drawOval(AmberEnzyme, Offset(sporeCenter.x - 18f, sporeCenter.y - 14f), Size(36f, 28f), style = Stroke(2.6f))
    drawCircle(CrimsonAlert.copy(alpha = 0.65f * (1f - outcome)), 6f, Offset(bx + bw * 0.28f, by + bh * 0.36f))

    drawExpMicroLabel(tm, "Clostridioides difficile: Anaeróbio + Endósporo + Toxinas TcdA/B", Offset(bx, by - 22f), OncologyViolet)
    drawExpMicroLabel(tm, "${profile.targetLabel} • ${profile.reactantLabel}", Offset(bx, by + bh + 6f), AmberEnzyme)
    drawMicrobeMechanismOverlay(profile, w, h, minD, progress, outcome, tm)
    drawOutcomeBanner(tm, profile.outcomeBanner, Offset(bx + bw * 0.5f, by + bh * 0.5f), BioEmerald, outcome)
}

// === BACTÉRIA ESPECÍFICA 3: TREPONEMA PALLIDUM (Espiroqueta) ===
internal fun DrawScope.drawBacteriaTreponema(
    profile: MechanismVisualProfile, w: Float, h: Float, minD: Float, progress: Float, outcome: Float, tm: TextMeasurer
) {
    val startX = w * 0.22f
    val endX = w * 0.86f
    val midY = h * 0.52f
    val spiral = Path().apply {
        moveTo(startX, midY)
        val steps = 40
        for (i in 1..steps) {
            val t = i.toFloat() / steps
            val x = startX + (endX - startX) * t
            val y = midY + sin(t * 7.0 * PI).toFloat() * minD * 0.11f * (1f - 0.25f * outcome)
            lineTo(x, y)
        }
    }
    drawPath(spiral, ElectricCyan.copy(alpha = 1f - 0.35f * outcome), style = Stroke(9f, cap = StrokeCap.Round, join = StrokeJoin.Round,
        pathEffect = if (outcome > 0.35f) PathEffect.dashPathEffect(floatArrayOf(18f, 10f * outcome)) else null))
    drawPath(spiral, NeuralIndigo.copy(alpha = 0.7f), style = Stroke(2.4f, cap = StrokeCap.Round))

    drawExpMicroLabel(tm, "Treponema pallidum: Espiroqueta Helicoidal + Endoflagelos", Offset(startX, h * 0.24f), ElectricCyan)
    drawExpMicroLabel(tm, "${profile.targetLabel} • ${profile.reactantLabel}", Offset(startX, h * 0.78f), BioEmerald)
    drawMicrobeMechanismOverlay(profile, w, h, minD, progress, outcome, tm)
    drawOutcomeBanner(tm, profile.outcomeBanner, Offset((startX + endX) * 0.5f, midY), BioEmerald, outcome)
}

// === BACTÉRIA ESPECÍFICA 4: PSEUDOMONAS AERUGINOSA (Biofilme + Porina OprD + Flagelo) ===
internal fun DrawScope.drawBacteriaPseudomonas(
    profile: MechanismVisualProfile, w: Float, h: Float, minD: Float, progress: Float, outcome: Float, tm: TextMeasurer
) {
    val bx = w * 0.25f
    val by = h * 0.32f
    val bw = w * 0.58f
    val bh = h * 0.38f
    // Alginate biofilm slime aura
    drawRoundRect(BioEmerald.copy(alpha = 0.12f * (1f - 0.5f * outcome)), Offset(bx - 12f, by - 12f), Size(bw + 24f, bh + 24f), CornerRadius(bh * 0.7f, bh * 0.7f))
    drawRoundRect(Color(0xFF10B981).copy(alpha = 0.20f), Offset(bx, by), Size(bw, bh), CornerRadius(bh / 2f, bh / 2f))
    drawRoundRect(if (outcome > 0.5f) CrimsonAlert else ElectricCyan, Offset(bx, by), Size(bw, bh), CornerRadius(bh / 2f, bh / 2f), style = Stroke(4f))

    // Single polar flagellum
    val flag = Path().apply {
        moveTo(bx + bw, by + bh * 0.5f)
        cubicTo(bx + bw + 26f, by + bh * 0.2f, bx + bw + 44f, by + bh * 0.8f, bx + bw + 66f, by + bh * 0.45f)
    }
    drawPath(flag, AmberEnzyme, style = Stroke(2.6f, cap = StrokeCap.Round))
    drawTransporterGate(tm, Offset(bx + bw * 0.30f, by), "OprD", ElectricCyan)
    drawTransporterGate(tm, Offset(bx + bw * 0.70f, by + bh), "MexAB", AmberEnzyme, blocked = outcome > 0.4f)

    drawExpMicroLabel(tm, "Pseudomonas aeruginosa: Biofilme Alginato + Porina OprD + Flagelo", Offset(bx - 8f, by - 28f), ElectricCyan)
    drawMicrobeMechanismOverlay(profile, w, h, minD, progress, outcome, tm)
    drawOutcomeBanner(tm, profile.outcomeBanner, Offset(bx + bw * 0.5f, by + bh * 0.5f), BioEmerald, outcome)
}

// === BACTÉRIA ESPECÍFICA 5: MYCOPLASMA / CHLAMYDIA (Sem Parede de Peptidoglicano!) ===
internal fun DrawScope.drawBacteriaMycoplasma(
    profile: MechanismVisualProfile, w: Float, h: Float, minD: Float, progress: Float, outcome: Float, tm: TextMeasurer
) {
    val cx = w * 0.56f
    val cy = h * 0.52f
    val r = minD * 0.26f
    // Pleomorphic soft sterol membrane (dashed thin border — NO peptidoglycan wall!)
    val pleo = Path().apply {
        moveTo(cx - r * 1.15f, cy)
        cubicTo(cx - r * 0.9f, cy - r * 0.9f, cx + r * 0.2f, cy - r * 1.05f, cx + r, cy - r * 0.35f)
        cubicTo(cx + r * 1.25f, cy + r * 0.5f, cx + r * 0.1f, cy + r * 1.05f, cx - r * 0.95f, cy + r * 0.65f)
        close()
    }
    drawPath(pleo, AmberEnzyme.copy(alpha = 0.14f))
    drawPath(pleo, AmberEnzyme, style = Stroke(2.5f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 5f))))
    drawExpMicroLabel(tm, "Atípica (Mycoplasma): SEM Parede Peptidoglicano (Esterois)", Offset(w * 0.20f, cy - r * 1.25f), AmberEnzyme)
    drawMicrobeMechanismOverlay(profile, w, h, minD, progress, outcome, tm)
    drawOutcomeBanner(tm, profile.outcomeBanner, Offset(cx, cy), BioEmerald, outcome)
}

// === PROTOZOÁRIO ESPECÍFICO 1: GIARDIA LAMBLIA (Trofozoíto Binucleado com 4 pares de flagelos & Disco Ventral) ===
internal fun DrawScope.drawProtozoaGiardia(
    profile: MechanismVisualProfile, w: Float, h: Float, minD: Float, progress: Float, outcome: Float, tm: TextMeasurer
) {
    val cx = w * 0.56f
    val cy = h * 0.49f
    val rx = minD * 0.24f
    val ry = minD * 0.31f

    // Pear-shaped trophozoite contour (wider rounded anterior, tapered posterior tail)
    val pear = Path().apply {
        moveTo(cx, cy - ry)
        cubicTo(cx + rx * 1.25f, cy - ry * 0.95f, cx + rx * 1.1f, cy + ry * 0.25f, cx, cy + ry)
        cubicTo(cx - rx * 1.1f, cy + ry * 0.25f, cx - rx * 1.25f, cy - ry * 0.95f, cx, cy - ry)
        close()
    }
    drawPath(pear, ElectricCyan.copy(alpha = 0.14f * (1f - 0.45f * outcome)))
    drawPath(pear, if (outcome > 0.5f) CrimsonAlert else ElectricCyan, style = Stroke(3.2f,
        pathEffect = if (outcome > 0.3f) PathEffect.dashPathEffect(floatArrayOf(18f, 9f * outcome)) else null))

    // Ventral sucking disc (dotted oval on anterior)
    drawOval(AmberEnzyme.copy(alpha = 0.55f), Offset(cx - rx * 0.66f, cy - ry * 0.72f), Size(rx * 1.32f, ry * 0.62f), style = Stroke(2f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(5f, 4f))))
    // Two characteristic symmetric nuclei ("owl eyes" of Giardia!)
    drawCircle(NeuralIndigo.copy(alpha = 0.40f), minD * 0.055f, Offset(cx - rx * 0.32f, cy - ry * 0.40f))
    drawCircle(NeuralIndigo, minD * 0.055f, Offset(cx - rx * 0.32f, cy - ry * 0.40f), style = Stroke(2f))
    drawCircle(NeuralIndigo.copy(alpha = 0.40f), minD * 0.055f, Offset(cx + rx * 0.32f, cy - ry * 0.40f))
    drawCircle(NeuralIndigo, minD * 0.055f, Offset(cx + rx * 0.32f, cy - ry * 0.40f), style = Stroke(2f))

    // 4 pairs of flagella (dampen as drug acts)
    val sway = sin(progress * 6.0 * PI).toFloat() * 7f * (1f - outcome)
    listOf(-1f, 1f).forEach { side ->
        drawLine(BioEmerald, Offset(cx + side * rx * 0.7f, cy - ry * 0.3f), Offset(cx + side * rx * 1.35f, cy - ry * 0.5f + sway), strokeWidth = 2f)
        drawLine(BioEmerald, Offset(cx + side * rx * 0.55f, cy + ry * 0.3f), Offset(cx + side * rx * 1.20f, cy + ry * 0.55f - sway), strokeWidth = 2f)
    }
    drawLine(BioEmerald, Offset(cx - 4f, cy + ry), Offset(cx - 12f, cy + ry + 26f + sway), strokeWidth = 2f)
    drawLine(BioEmerald, Offset(cx + 4f, cy + ry), Offset(cx + 12f, cy + ry + 26f - sway), strokeWidth = 2f)

    drawExpMicroLabel(tm, "Giardia lamblia: 2 Núcleos + Disco Suctorial + 8 Flagelos", Offset(w * 0.20f, cy - ry - 20f), ElectricCyan)
    drawMicrobeMechanismOverlay(profile, w, h, minD, progress, outcome, tm)
    drawOutcomeBanner(tm, profile.outcomeBanner, Offset(cx, cy + 8f), BioEmerald, outcome)
}

// === PROTOZOÁRIO ESPECÍFICO 2 & 3: TRYPANOSOMA/LEISHMANIA & TOXOPLASMA ===
internal fun DrawScope.drawProtozoaKinetoplastOrApicoplast(
    subtype: ProtozoaSubtype, profile: MechanismVisualProfile, w: Float, h: Float, minD: Float, progress: Float, outcome: Float, tm: TextMeasurer
) {
    val cx = w * 0.56f
    val cy = h * 0.52f
    val rx = minD * 0.34f
    val ry = minD * 0.14f

    val body = Path().apply {
        moveTo(cx - rx, cy + 8f)
        cubicTo(cx - rx * 0.3f, cy - ry * 1.6f, cx + rx * 0.4f, cy - ry * 1.1f, cx + rx, cy - 6f)
        cubicTo(cx + rx * 0.4f, cy + ry * 1.3f, cx - rx * 0.3f, cy + ry * 1.4f, cx - rx, cy + 8f)
        close()
    }
    drawPath(body, AmberEnzyme.copy(alpha = 0.15f * (1f - 0.4f * outcome)))
    drawPath(body, if (outcome > 0.5f) CrimsonAlert else AmberEnzyme, style = Stroke(3f))
    drawCircle(NeuralIndigo.copy(alpha = 0.4f), minD * 0.06f, Offset(cx, cy))

    if (subtype == ProtozoaSubtype.LEISHMANIA_TRYPANOSOMA) {
        // Kinetoplast (kDNA disc) + undulating flagellum
        drawOval(CrimsonAlert, Offset(cx - rx * 0.65f, cy - 4f), Size(14f, 9f))
        val und = Path().apply {
            moveTo(cx - rx * 0.55f, cy)
            cubicTo(cx - rx * 0.1f, cy - ry * 1.9f, cx + rx * 0.4f, cy - ry * 1.4f, cx + rx * 1.18f, cy - ry)
        }
        drawPath(und, ElectricCyan, style = Stroke(2.2f))
        drawExpMicroLabel(tm, "Trypanosoma / Leishmania: Cinetoplasto (kDNA) + Membrana Ondulante", Offset(w * 0.18f, cy - ry * 2.1f), AmberEnzyme)
    } else {
        // Apical conoid & rhoptries (Toxoplasma gondii)
        drawCircle(BioEmerald, 7f, Offset(cx - rx * 0.85f, cy + 4f))
        drawExpMicroLabel(tm, "Toxoplasma gondii: Taquizoíto + Conoide Apical + DHFR", Offset(w * 0.18f, cy - ry * 2.1f), OncologyViolet)
    }
    drawMicrobeMechanismOverlay(profile, w, h, minD, progress, outcome, tm)
    drawOutcomeBanner(tm, profile.outcomeBanner, Offset(cx, cy + ry * 1.5f), BioEmerald, outcome)
}

// === FUNGO DERMATÓFITO (Esqualeno Epoxidase + Artroconídios) ===
internal fun DrawScope.drawFungoDermatofito(
    profile: MechanismVisualProfile, w: Float, h: Float, minD: Float, progress: Float, outcome: Float, tm: TextMeasurer
) {
    val startX = w * 0.22f
    val endX = w * 0.84f
    val midY = h * 0.53f
    val halfH = minD * 0.10f
    drawRoundRect(AmberEnzyme.copy(alpha = 0.15f), Offset(startX, midY - halfH), Size(endX - startX, halfH * 2f), CornerRadius(halfH, halfH))
    drawRoundRect(AmberEnzyme, Offset(startX, midY - halfH), Size(endX - startX, halfH * 2f), CornerRadius(halfH, halfH), style = Stroke(3.6f))
    // Toxic squalene droplets accumulating
    for (i in 0..3) {
        val sx = startX + 36f + i * 48f
        drawCircle(CrimsonAlert.copy(alpha = 0.25f + 0.65f * progress), 5f + 7f * outcome, Offset(sx, midY))
    }
    drawExpMicroLabel(tm, "Dermatófito (Trichophyton): Queratina + Acúmulo Esqualeno", Offset(startX, midY - halfH - 22f), AmberEnzyme)
    drawMicrobeMechanismOverlay(profile, w, h, minD, progress, outcome, tm)
    drawOutcomeBanner(tm, profile.outcomeBanner, Offset((startX + endX) * 0.5f, midY + halfH + 18f), BioEmerald, outcome)
}

// === HELMINTO PLATELMINTO (Schistosoma / Taenia — ventosas + canais Ca2+ tegumento) ===
internal fun DrawScope.drawHelmintoPlatelminto(
    profile: MechanismVisualProfile, w: Float, h: Float, minD: Float, progress: Float, outcome: Float, tm: TextMeasurer
) {
    val cx = w * 0.56f
    val cy = h * 0.53f
    val rx = minD * 0.34f
    val ry = minD * 0.20f

    // Leaf-like flattened trematode body
    drawOval(OncologyViolet.copy(alpha = 0.16f), Offset(cx - rx, cy - ry), Size(rx * 2, ry * 2))
    drawOval(if (outcome > 0.4f) CrimsonAlert else OncologyViolet, Offset(cx - rx, cy - ry), Size(rx * 2, ry * 2), style = Stroke(3.6f))
    // Oral sucker & ventral acetabulum sucker
    drawCircle(AmberEnzyme, 11f, Offset(cx - rx * 0.80f, cy), style = Stroke(2.8f))
    drawCircle(AmberEnzyme, 13f, Offset(cx - rx * 0.32f, cy - ry * 0.25f), style = Stroke(2.8f))

    drawExpMicroLabel(tm, "Platelminto (Schistosoma/Taenia): Ventosas + Tegumento Ca²⁺", Offset(cx - rx, cy - ry - 22f), OncologyViolet)
    drawMicrobeMechanismOverlay(profile, w, h, minD, progress, outcome, tm)
    drawOutcomeBanner(tm, profile.outcomeBanner, Offset(cx, cy + ry + 14f), BioEmerald, outcome)
}
