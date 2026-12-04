package com.example.ui.components

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextMeasurer
import com.example.ui.theme.AmberEnzyme
import com.example.ui.theme.BioEmerald
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.NeuralIndigo
import com.example.ui.theme.OncologyViolet
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

// 7. CÉLULA PARIETAL GÁSTRICA: Canalículo Secretor Ácido, Bomba H+/K+-ATPase & Receptor H2
internal fun DrawScope.drawParietalGastricaLayout(
    profile: MechanismVisualProfile,
    w: Float,
    h: Float,
    minD: Float,
    progress: Float,
    outcome: Float,
    tm: TextMeasurer
) {
    val s1 = (progress / 0.34f).coerceIn(0f, 1f)
    val s2 = ((progress - 0.30f) / 0.42f).coerceIn(0f, 1f)
    val left = w * 0.24f
    val top = h * 0.30f
    val cw = w * 0.60f
    val ch = h * 0.48f

    drawRoundRect(AmberEnzyme.copy(alpha = 0.11f), Offset(left, top), Size(cw, ch), CornerRadius(18f, 18f))
    drawRoundRect(if (outcome > 0.5f) BioEmerald else AmberEnzyme, Offset(left, top), Size(cw, ch), CornerRadius(18f, 18f), style = Stroke(3f))
    // Deep apical secretory canaliculus U-pocket
    val canal = Path().apply {
        moveTo(left + cw * 0.34f, top)
        lineTo(left + cw * 0.34f, top + ch * 0.46f)
        quadraticTo(left + cw * 0.50f, top + ch * 0.58f, left + cw * 0.66f, top + ch * 0.46f)
        lineTo(left + cw * 0.66f, top)
    }
    drawPath(canal, CrimsonAlert.copy(alpha = 1f - 0.55f * outcome), style = Stroke(3f, cap = StrokeCap.Round))

    if (profile.drugId == "omeprazol") {
        val pump = Offset(left + cw * 0.50f, top + ch * 0.52f)
        drawTransporterGate(tm, pump, "H⁺/K⁺-ATPase (Cys813)", AmberEnzyme, blocked = s2 > 0.25f)
        drawLigandOrb(tm, lerpOffset(Offset(left + 12f, top + ch * 0.65f), pump, s1), "Sulfenamida", CrimsonAlert, 6f)
        if (s2 > 0.25f) drawSceneLabel(tm, "pH Gástrico ↑ (Sem HCl)", Offset(left + cw * 0.22f, top - 14f), BioEmerald)
    } else {
        val h2 = Offset(left + 4f, top + ch * 0.52f)
        drawReceptorCup(tm, h2, "Receptor H2 (Gs)", ElectricCyan, BioEmerald, s2, "↓ AMPc / ↓ H⁺")
        drawLigandOrb(tm, lerpOffset(Offset(left - 34f, h2.y), h2, s1), "FAMOTID.", ElectricCyan, 6f)
    }

    drawSceneLabel(tm, "Célula Parietal Gástrica • Canalículo HCl", Offset(left, top - 24f), AmberEnzyme)
    drawOutcomeBanner(tm, profile.outcomeBanner, Offset(left + cw * 0.5f, top + ch + 14f), BioEmerald, outcome)
}

// 8. MÚSCULO LISO BRÔNQUICO: Filamentos Actina/Miosina, β2-AR (Gs) & M3 (Gq)
internal fun DrawScope.drawMusculoLisoBronquicoLayout(
    profile: MechanismVisualProfile,
    w: Float,
    h: Float,
    minD: Float,
    progress: Float,
    outcome: Float,
    tm: TextMeasurer
) {
    val s1 = (progress / 0.34f).coerceIn(0f, 1f)
    val s2 = ((progress - 0.30f) / 0.42f).coerceIn(0f, 1f)
    val cx = w * 0.56f
    val cy = h * 0.54f
    val rx = minD * 0.38f * (1f + 0.08f * outcome)
    val ry = minD * 0.20f

    // Spindle smooth muscle cell
    val spindle = Path().apply {
        moveTo(cx - rx, cy)
        quadraticTo(cx, cy - ry * 1.45f, cx + rx, cy)
        quadraticTo(cx, cy + ry * 1.45f, cx - rx, cy)
        close()
    }
    drawPath(spindle, BioEmerald.copy(alpha = 0.14f))
    drawPath(spindle, BioEmerald, style = Stroke(3f))
    for (k in -1..1) {
        drawLine(ElectricCyan.copy(alpha = 0.35f), Offset(cx - rx * 0.55f, cy + k * 11f), Offset(cx + rx * 0.55f, cy + k * 11f), strokeWidth = 2f)
    }

    if (profile.drugId == "salbutamol") {
        val b2 = Offset(cx - rx * 0.48f, cy - ry * 0.72f)
        val mlck = Offset(cx + rx * 0.25f, cy)
        drawReceptorCup(tm, b2, "β2-AR (Gs → AMPc)", BioEmerald, ElectricCyan, s1, "↑ PKA")
        drawEnzymePocket(tm, mlck, "MLCK Inativa", ElectricCyan, locked = true, progress = progress)
        drawLigandOrb(tm, lerpOffset(Offset(cx - rx * 0.85f, cy - ry * 1.25f), b2, s1), "SALBUT.", BioEmerald, 6f)
    } else {
        val m3 = Offset(cx - rx * 0.48f, cy - ry * 0.72f)
        drawReceptorCup(tm, m3, "M3 Vagal (34h)", OncologyViolet, BioEmerald, s2, "↓ IP3 / Ca²⁺")
        drawLigandOrb(tm, lerpOffset(Offset(cx - rx * 0.85f, cy - ry * 1.25f), m3, s1), "TIOTRÓP.", OncologyViolet, 6f)
    }

    drawSceneLabel(tm, "Músculo Liso Brônquico • Broncodilatação", Offset(cx - rx * 0.9f, cy - ry * 1.65f), BioEmerald)
    drawOutcomeBanner(tm, profile.outcomeBanner, Offset(cx, cy + ry * 1.55f), BioEmerald, outcome)
}

// 9. ADIPÓCITO & MÚSCULO ESQUELÉTICO: Gota Lipídica, PPAR-γ Nuclear, GLUT4 & β3-AR
internal fun DrawScope.drawAdipocitoMusculoLayout(
    profile: MechanismVisualProfile,
    w: Float,
    h: Float,
    minD: Float,
    progress: Float,
    outcome: Float,
    tm: TextMeasurer
) {
    val s1 = (progress / 0.34f).coerceIn(0f, 1f)
    val s2 = ((progress - 0.30f) / 0.42f).coerceIn(0f, 1f)
    val cx = w * 0.56f
    val cy = h * 0.54f
    val r = minD * 0.31f

    drawCircle(AmberEnzyme.copy(alpha = 0.13f), r, Offset(cx, cy))
    drawCircle(BioEmerald, r, Offset(cx, cy), style = Stroke(3f))
    // Large central lipid vacuole
    drawCircle(AmberEnzyme.copy(alpha = 0.24f), r * 0.52f, Offset(cx + r * 0.12f, cy))
    // Eccentric nucleus
    val nuc = Offset(cx - r * 0.52f, cy + r * 0.26f)
    drawCircle(NeuralIndigo.copy(alpha = 0.36f), r * 0.20f, nuc)

    if (profile.drugId == "pioglitazona") {
        val glut4 = Offset(cx + r * 0.55f, cy - r * 0.72f)
        drawEnzymePocket(tm, nuc, "PPAR-γ / RXR", AmberEnzyme)
        drawTransporterGate(tm, glut4, "GLUT4 ↑ (Glicose)", BioEmerald, blocked = false)
        drawLigandOrb(tm, lerpOffset(Offset(cx - r * 1.15f, cy), nuc, s1), "PIOGL.", AmberEnzyme, 6f)
        if (s2 > 0.2f) drawLigandOrb(tm, lerpOffset(Offset(glut4.x + 28f, glut4.y - 26f), Offset(cx + 12f, cy - 12f), s2), "Glicose In", ElectricCyan, 5.4f)
    } else {
        val b3 = Offset(cx - r * 0.78f, cy - r * 0.36f)
        drawReceptorCup(tm, b3, "β3-AR (Gs)", ElectricCyan, AmberEnzyme, s1, "↑ AMPc → UCP1")
        drawLigandOrb(tm, lerpOffset(Offset(cx - r * 1.2f, cy - r * 0.4f), b3, s1), "MIRABEG.", ElectricCyan, 6f)
    }

    drawSceneLabel(tm, "Adipócito & Músculo Esquelético (PPAR-γ / GLUT4 / β3)", Offset(cx - r, cy - r - 22f), AmberEnzyme)
    drawOutcomeBanner(tm, profile.outcomeBanner, Offset(cx, cy + r + 14f), BioEmerald, outcome)
}

// 10. OSSO / OSTEOCLASTO: Matriz Óssea Hidroxiapatita, Borda Franjada, FPPS & RANKL/RANK
internal fun DrawScope.drawOssoOsteoclastoLayout(
    profile: MechanismVisualProfile,
    w: Float,
    h: Float,
    minD: Float,
    progress: Float,
    outcome: Float,
    tm: TextMeasurer
) {
    val s1 = (progress / 0.34f).coerceIn(0f, 1f)
    val s2 = ((progress - 0.30f) / 0.42f).coerceIn(0f, 1f)
    val left = w * 0.22f
    val right = w * 0.88f
    val boneTop = h * 0.68f

    // Mineralized hydroxyapatite bone base
    drawRoundRect(AmberEnzyme.copy(alpha = 0.24f), Offset(left, boneTop), Size(right - left, h * 0.16f), CornerRadius(10f, 10f))
    drawLine(AmberEnzyme, Offset(left, boneTop), Offset(right, boneTop), strokeWidth = 3.5f)

    // Multinucleated dome-shaped osteoclast above bone
    val cx = (left + right) * 0.5f
    val cy = boneTop - minD * 0.16f
    val dome = Path().apply {
        moveTo(cx - minD * 0.28f, boneTop)
        cubicTo(cx - minD * 0.28f, boneTop - minD * 0.34f, cx + minD * 0.28f, boneTop - minD * 0.34f, cx + minD * 0.28f, boneTop)
        close()
    }
    drawPath(dome, OncologyViolet.copy(alpha = 0.15f * (1f - 0.35f * outcome)))
    drawPath(dome, if (outcome > 0.5f) BioEmerald else OncologyViolet, style = Stroke(3f))
    drawCircle(NeuralIndigo.copy(alpha = 0.35f), 9f, Offset(cx - 24f, cy))
    drawCircle(NeuralIndigo.copy(alpha = 0.35f), 9f, Offset(cx + 24f, cy))

    if (profile.drugId == "alendronato") {
        val fpps = Offset(cx, cy + 4f)
        drawEnzymePocket(tm, fpps, "FPPS (Mevalonato)", CrimsonAlert, locked = true, progress = progress)
        drawLigandOrb(tm, lerpOffset(Offset(cx - 60f, boneTop - 6f), fpps, s1), "ALENDR.", AmberEnzyme, 6f)
        if (s2 > 0.2f) drawSceneLabel(tm, "Borda Franjada Desmontada", Offset(cx - 50f, boneTop + 10f), BioEmerald)
    } else {
        val rank = Offset(cx - minD * 0.24f, cy - 12f)
        val ranklPos = Offset(left + 26f, boneTop - 44f)
        drawReceptorCup(tm, rank, "RANK", OncologyViolet, BioEmerald, 1f - s2)
        drawAntibodyShape(lerpOffset(Offset(left + 20f, h * 0.28f), ranklPos, s1), ElectricCyan, 1.15f)
        drawSceneLabel(tm, "Denosumabe Neutraliza RANKL", Offset(left, h * 0.26f), ElectricCyan)
    }

    drawSceneLabel(tm, "Osteoclasto & Matriz Óssea (Hidroxiapatita)", Offset(left, h * 0.18f), AmberEnzyme)
    drawOutcomeBanner(tm, profile.outcomeBanner, Offset(cx, boneTop + 26f), BioEmerald, outcome)
}

// 11. TIREÓCITO: Folículo Tireoidiano, Coloide, NIS (I⁻), TPO & Desiodinase DIO1/2
internal fun DrawScope.drawTireocitoLayout(
    profile: MechanismVisualProfile,
    w: Float,
    h: Float,
    minD: Float,
    progress: Float,
    outcome: Float,
    tm: TextMeasurer
) {
    val s1 = (progress / 0.34f).coerceIn(0f, 1f)
    val s2 = ((progress - 0.30f) / 0.42f).coerceIn(0f, 1f)
    val left = w * 0.24f
    val top = h * 0.32f
    val tw = w * 0.36f
    val th = h * 0.46f

    // Thyrocyte cuboidal cell + right colloid lumen
    drawRoundRect(ElectricCyan.copy(alpha = 0.12f), Offset(left, top), Size(tw, th), CornerRadius(14f, 14f))
    drawRoundRect(ElectricCyan, Offset(left, top), Size(tw, th), CornerRadius(14f, 14f), style = Stroke(3f))
    drawRoundRect(AmberEnzyme.copy(alpha = 0.14f), Offset(left + tw + 8f, top), Size(w * 0.24f, th), CornerRadius(14f, 14f))
    drawSceneLabel(tm, "Coloide", Offset(left + tw + 18f, top + 8f), AmberEnzyme)

    if (profile.drugId == "metimazol") {
        val nis = Offset(left, top + th * 0.48f)
        val tpo = Offset(left + tw + 2f, top + th * 0.48f)
        drawTransporterGate(tm, nis, "NIS I⁻", ElectricCyan)
        drawEnzymePocket(tm, tpo, "TPO (Heme)", CrimsonAlert, locked = true, progress = progress)
        drawLigandOrb(tm, lerpOffset(Offset(left - 24f, top + th * 0.48f), tpo, s1), "METIMAZ.", AmberEnzyme, 6f)
        if (s2 > 0.2f) drawSceneLabel(tm, "↓ Organificação MIT/DIT → ↓ T3/T4", Offset(left, top + th + 6f), BioEmerald)
    } else {
        val dio = Offset(left + tw * 0.45f, top + th * 0.46f)
        val tr = Offset(left + tw * 0.72f, top + th * 0.68f)
        drawEnzymePocket(tm, dio, "DIO1/2 (T4→T3)", BioEmerald)
        drawCircle(NeuralIndigo.copy(alpha = 0.32f), minD * 0.08f, tr)
        drawSceneLabel(tm, "TRα/β", Offset(tr.x - 12f, tr.y - 6f), ElectricCyan)
        drawLigandOrb(tm, lerpOffset(Offset(left - 24f, dio.y), tr, progress), "T4 → T3", ElectricCyan, 6f)
    }

    drawSceneLabel(tm, "Tireócito (Folículo Tireoidiano) • Síntese T3/T4", Offset(left, top - 22f), ElectricCyan)
    drawOutcomeBanner(tm, profile.outcomeBanner, Offset(w * 0.56f, top + th + 14f), BioEmerald, outcome)
}

// 12. PRÓSTATA & UROTÉLIO: Estroma Muscular α1A-AR & Epitélio 5α-Redutase (T -> DHT)
internal fun DrawScope.drawUrotelioProstataLayout(
    profile: MechanismVisualProfile,
    w: Float,
    h: Float,
    minD: Float,
    progress: Float,
    outcome: Float,
    tm: TextMeasurer
) {
    val s1 = (progress / 0.34f).coerceIn(0f, 1f)
    val s2 = ((progress - 0.30f) / 0.42f).coerceIn(0f, 1f)
    val left = w * 0.25f
    val top = h * 0.32f
    val pw = w * 0.58f
    val ph = h * 0.46f

    drawRoundRect(OncologyViolet.copy(alpha = 0.12f), Offset(left, top), Size(pw, ph), CornerRadius(18f, 18f))
    drawRoundRect(if (outcome > 0.5f) BioEmerald else OncologyViolet, Offset(left, top), Size(pw, ph), CornerRadius(18f, 18f), style = Stroke(3f))
    val nuc = Offset(left + pw * 0.62f, top + ph * 0.54f)
    drawCircle(NeuralIndigo.copy(alpha = 0.30f), minD * 0.09f, nuc)

    if (profile.drugId == "tansulosina") {
        val alpha1a = Offset(left + 4f, top + ph * 0.44f)
        drawReceptorCup(tm, alpha1a, "α1A-AR (Gq)", ElectricCyan, BioEmerald, s2, "Relaxa Estroma")
        drawLigandOrb(tm, lerpOffset(Offset(left - 34f, alpha1a.y), alpha1a, s1), "TANSUL.", ElectricCyan, 6f)
        if (s2 > 0.2f) drawSceneLabel(tm, "Uretra Prostática Aberta ↑ Fluxo", Offset(left + 20f, top + ph + 6f), BioEmerald)
    } else {
        drawEnzymePocket(tm, nuc, "5α-Redutase 2", OncologyViolet, locked = true, progress = progress)
        drawLigandOrb(tm, lerpOffset(Offset(left + 12f, nuc.y), nuc, s1), "FINAST.", OncologyViolet, 6f)
        if (s2 > 0.2f) drawSceneLabel(tm, "Testosterona ─┤ DHT (-90%)", Offset(left + 20f, top + ph + 6f), BioEmerald)
    }

    drawSceneLabel(tm, "Próstata & Urotélio • Tônus α1A & Androgênico", Offset(left, top - 22f), OncologyViolet)
    drawOutcomeBanner(tm, profile.outcomeBanner, Offset(left + pw * 0.5f, top + ph + 16f), BioEmerald, outcome)
}
