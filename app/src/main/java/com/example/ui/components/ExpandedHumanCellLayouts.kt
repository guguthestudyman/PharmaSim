package com.example.ui.components

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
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

// 1. CÉLULA BETA PANCREÁTICA (Ilhota de Langerhans): K_ATP, Cav1.2, GLP-1R & Grânulos de Insulina
internal fun DrawScope.drawBetaPancreaticaLayout(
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

    drawCircle(BioEmerald.copy(alpha = 0.12f), r, Offset(cx, cy))
    drawCircle(BioEmerald, r, Offset(cx, cy), style = Stroke(3f))
    drawCircle(NeuralIndigo.copy(alpha = 0.25f), r * 0.28f, Offset(cx - r * 0.32f, cy + r * 0.16f))

    val isOpener = profile.archetype == MechanismArchetype.PANCREAS_BETA_KATP_OPENER
    // Insulin secretory vesicles near apical pole
    val exocytosisShift = if (isOpener) 0f else outcome * 26f
    listOf(Offset(cx + r * 0.38f, cy - r * 0.15f), Offset(cx + r * 0.54f, cy + r * 0.18f)).forEach { gp ->
        val pos = Offset(gp.x + exocytosisShift, gp.y)
        drawCircle(AmberEnzyme.copy(alpha = 0.28f), 11f, pos)
        drawCircle(ElectricCyan, 5.5f, pos)
    }

    when (profile.drugId) {
        "gliclazida", "glimepirida" -> {
            val katp = Offset(cx - r * 0.78f, cy - r * 0.28f)
            val cav = Offset(cx + r * 0.10f, cy + r * 0.82f)
            drawIonChannel(tm, katp, "SUR1 / K_ATP", AmberEnzyme, openAmount = 1f - s2, blocked = s2 > 0.25f)
            drawIonChannel(tm, cav, "Cav1.2 (Ca²⁺)", BioEmerald, openAmount = s2)
            drawLigandOrb(tm, lerpOffset(Offset(cx - r * 1.25f, cy - r * 0.32f), katp, s1), profile.drugId.take(5).uppercase(), AmberEnzyme, 6f)
            if (s2 > 0.25f) drawSceneLabel(tm, "Insulina Liberada ↑", Offset(cx + r * 0.35f, cy - r * 0.50f), BioEmerald)
        }
        "sitagliptina" -> {
            val dpp4 = Offset(cx - r * 1.10f, cy - r * 0.45f)
            val glp1r = Offset(cx, cy - r * 0.88f)
            drawEnzymePocket(tm, dpp4, "DPP-4 Plasm.", CrimsonAlert, locked = true, progress = progress)
            drawReceptorCup(tm, glp1r, "GLP-1R (Gs)", ElectricCyan, BioEmerald, s2, "↑ AMPc / EPAC2")
            drawLigandOrb(tm, lerpOffset(Offset(cx - r * 1.35f, cy - r * 0.50f), dpp4, s1), "SITA", ElectricCyan, 5.8f)
            if (s2 > 0.15f) drawLigandOrb(tm, lerpOffset(Offset(dpp4.x + 20f, dpp4.y), glp1r, s2), "GLP-1 Ativo", BioEmerald, 5.6f)
        }
        "diazoxido" -> {
            val katp = Offset(cx - r * 0.78f, cy - r * 0.20f)
            drawIonChannel(tm, katp, "K_ATP ABERTO (K⁺ Out)", AmberEnzyme, openAmount = 0.9f * progress, blocked = false)
            drawLigandOrb(tm, lerpOffset(Offset(cx - r * 1.25f, cy - r * 0.22f), katp, s1), "DIAZÓXIDO", AmberEnzyme, 6f)
            if (s2 > 0.2f) {
                drawLigandOrb(tm, lerpOffset(katp, Offset(katp.x - 42f, katp.y - 16f), s2), "K⁺ Out (-75mV)", ElectricCyan, 5f)
                drawSceneLabel(tm, "Exocitose Insulina Retida", Offset(cx + r * 0.10f, cy + r * 0.45f), AmberEnzyme)
            }
        }
        else -> {
            drawIonChannel(tm, Offset(cx - r * 0.78f, cy), profile.targetLabel.take(18), BioEmerald, openAmount = outcome)
        }
    }

    drawSceneLabel(tm, "Ilhota: Célula Beta (β) Pancreática • Insulina", Offset(cx - r * 0.95f, cy - r - 22f), BioEmerald)
    drawOutcomeBanner(tm, profile.outcomeBanner, Offset(cx, cy + r + 14f), BioEmerald, outcome)
}

// 2. CÉLULA ALFA PANCREÁTICA (Ilhota de Langerhans): SSTR2/5, GIRK, AMYR & Grânulos de Glucagon
internal fun DrawScope.drawAlfaPancreaticaLayout(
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
    val r = minD * 0.30f

    drawCircle(OncologyViolet.copy(alpha = 0.13f), r, Offset(cx, cy))
    drawCircle(OncologyViolet, r, Offset(cx, cy), style = Stroke(3f))
    drawCircle(NeuralIndigo.copy(alpha = 0.26f), r * 0.26f, Offset(cx - r * 0.30f, cy + r * 0.16f))

    // Retained glucagon granules (suppression slows/halts exocytosis)
    listOf(Offset(cx + r * 0.32f, cy - r * 0.18f), Offset(cx + r * 0.42f, cy + r * 0.22f)).forEach { gp ->
        drawCircle(CrimsonAlert.copy(alpha = 0.24f), 10f, gp)
        drawCircle(AmberEnzyme, 5f, gp)
    }

    when (profile.drugId) {
        "octreotida" -> {
            val sstr = Offset(cx - r * 0.85f, cy - r * 0.22f)
            val girk = Offset(cx + r * 0.10f, cy - r * 0.86f)
            drawReceptorCup(tm, sstr, "SSTR2/5 (Gi)", OncologyViolet, BioEmerald, s1, "↓ AMPc")
            drawIonChannel(tm, girk, "GIRK K⁺ Out", ElectricCyan, openAmount = s2)
            drawLigandOrb(tm, lerpOffset(Offset(cx - r * 1.25f, cy - r * 0.30f), sstr, s1), "OCTREOT.", OncologyViolet, 6f)
            drawSceneLabel(tm, "Grânulos de Glucagon Retidos", Offset(cx - r * 0.10f, cy + r * 0.45f), BioEmerald)
        }
        else -> {
            val amyr = Offset(cx - r * 0.80f, cy - r * 0.20f)
            drawReceptorCup(tm, amyr, "Eixo AMYR / α-Freio", BioEmerald, AmberEnzyme, s1, "↓ Glucagon")
            drawLigandOrb(tm, lerpOffset(Offset(cx - r * 1.22f, cy - r * 0.26f), amyr, s1), "PRAMLINT.", BioEmerald, 6f)
            drawSceneLabel(tm, "Freio Pós-Prandial de Glucagon", Offset(cx - r * 0.15f, cy + r * 0.42f), AmberEnzyme)
        }
    }

    drawSceneLabel(tm, "Ilhota: Célula Alfa (α) Pancreática • Glucagon", Offset(cx - r * 0.95f, cy - r - 22f), OncologyViolet)
    drawOutcomeBanner(tm, profile.outcomeBanner, Offset(cx, cy + r + 14f), BioEmerald, outcome)
}

// 3. CÉLULA GAMA / PP PANCREÁTICA: Receptor M3 Vagal, SSTR2/5 & Grânulos de Polipeptídeo Pancreático
internal fun DrawScope.drawGamaPancreaticaLayout(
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
    val rx = minD * 0.33f
    val ry = minD * 0.26f

    drawOval(AmberEnzyme.copy(alpha = 0.12f), Offset(cx - rx, cy - ry), Size(rx * 2, ry * 2))
    drawOval(AmberEnzyme, Offset(cx - rx, cy - ry), Size(rx * 2, ry * 2), style = Stroke(3f))
    drawCircle(NeuralIndigo.copy(alpha = 0.26f), minD * 0.08f, Offset(cx - rx * 0.35f, cy + ry * 0.2f))

    val isSecretagogue = profile.drugId == "betanecol"
    val ppShift = if (isSecretagogue) outcome * 24f else 0f
    listOf(Offset(cx + rx * 0.36f, cy - ry * 0.22f), Offset(cx + rx * 0.48f, cy + ry * 0.18f)).forEach { gp ->
        val p = Offset(gp.x + ppShift, gp.y)
        drawCircle(AmberEnzyme.copy(alpha = 0.30f), 9.5f, p)
        drawCircle(BioEmerald, 4.8f, p)
    }

    if (isSecretagogue) {
        val m3 = Offset(cx - rx * 0.85f, cy - ry * 0.25f)
        val erCa = Offset(cx + rx * 0.05f, cy + ry * 0.20f)
        drawReceptorCup(tm, m3, "M3 Vagal (Gq)", BioEmerald, AmberEnzyme, s1, "PLCβ → IP3")
        drawEnzymePocket(tm, erCa, "RE Ca²⁺ → PP", AmberEnzyme)
        drawLigandOrb(tm, lerpOffset(Offset(cx - rx * 1.25f, cy - ry * 0.28f), m3, s1), "BETANEC.", BioEmerald, 6f)
    } else {
        val sstr = Offset(cx - rx * 0.85f, cy - ry * 0.25f)
        val cav = Offset(cx + rx * 0.05f, cy + ry * 0.82f)
        drawReceptorCup(tm, sstr, "SSTR2/5 (Gi)", OncologyViolet, BioEmerald, s1, "↓ AMPc")
        drawIonChannel(tm, cav, "Cav Fechado", CrimsonAlert, openAmount = 1f - s2, blocked = s2 > 0.25f)
        drawLigandOrb(tm, lerpOffset(Offset(cx - rx * 1.25f, cy - ry * 0.28f), sstr, s1), "LANREOT.", OncologyViolet, 6f)
    }

    drawSceneLabel(tm, "Ilhota: Célula Gama (γ / PP) • Polipeptídeo Pancreático", Offset(cx - rx, cy - ry - 22f), AmberEnzyme)
    drawOutcomeBanner(tm, profile.outcomeBanner, Offset(cx, cy + ry + 14f), BioEmerald, outcome)
}

// 4. ENDOTÉLIO & MÚSCULO LISO VASCULAR: eNOS, ECA, AT1R, Cav1.2, ALDH2 & PDE5
internal fun DrawScope.drawEndotelioVascularLayout(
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
    val lumenTop = h * 0.28f
    val vasodilationExpand = outcome * 14f
    val endoY = h * 0.48f + vasodilationExpand * 0.4f
    val smBottom = h * 0.78f + vasodilationExpand

    // Vascular lumen & endothelial layer + smooth muscle layer
    drawRoundRect(CrimsonAlert.copy(alpha = 0.08f), Offset(left, lumenTop), Size(right - left, endoY - lumenTop), CornerRadius(12f, 12f))
    drawLine(ElectricCyan, Offset(left, endoY), Offset(right, endoY), strokeWidth = 4f, cap = StrokeCap.Round)
    drawRoundRect(BioEmerald.copy(alpha = 0.12f), Offset(left, endoY + 4f), Size(right - left, smBottom - endoY), CornerRadius(14f, 14f))
    drawRoundRect(if (outcome > 0.5f) BioEmerald else OncologyViolet, Offset(left, endoY + 4f), Size(right - left, smBottom - endoY), CornerRadius(14f, 14f), style = Stroke(2.6f))

    when (profile.drugId) {
        "losartana" -> {
            val at1r = Offset(left + (right - left) * 0.35f, endoY + 8f)
            drawReceptorCup(tm, at1r, "AT1R (Gq)", ElectricCyan, BioEmerald, s2, "Vasodilatação")
            drawLigandOrb(tm, lerpOffset(Offset(left + 20f, lumenTop + 18f), at1r, s1), "EXP3174", ElectricCyan, 6f)
        }
        "enalapril" -> {
            val eca = Offset(left + (right - left) * 0.32f, endoY - 4f)
            val enos = Offset(left + (right - left) * 0.65f, endoY + 18f)
            drawEnzymePocket(tm, eca, "ECA (Zn²⁺)", AmberEnzyme, locked = true, progress = progress)
            drawEnzymePocket(tm, enos, "eNOS → NO•", BioEmerald)
            drawLigandOrb(tm, lerpOffset(Offset(left + 16f, lumenTop + 18f), eca, s1), "Enalaprilato", BioEmerald, 5.8f)
            if (s2 > 0.2f) drawLigandOrb(tm, lerpOffset(enos, Offset(enos.x, smBottom - 20f), s2), "NO•", ElectricCyan, 5.2f)
        }
        "anlodipino" -> {
            val cav = Offset(left + (right - left) * 0.45f, endoY + 10f)
            drawIonChannel(tm, cav, "Cav1.2 Vascular", AmberEnzyme, openAmount = 1f - s2, blocked = s2 > 0.25f)
            drawLigandOrb(tm, lerpOffset(Offset(left + 20f, lumenTop + 18f), cav, s1), "ANLOD.", AmberEnzyme, 6f)
        }
        "sildenafila" -> {
            val sgc = Offset(left + (right - left) * 0.32f, endoY + 42f)
            val pde5 = Offset(left + (right - left) * 0.64f, endoY + 42f)
            drawEnzymePocket(tm, sgc, "sGC (GMPc↑)", ElectricCyan)
            drawEnzymePocket(tm, pde5, "PDE5", OncologyViolet, locked = true, progress = progress)
            drawLigandOrb(tm, lerpOffset(Offset(left + 20f, lumenTop + 16f), pde5, s1), "SILDEN.", ElectricCyan, 6f)
            if (s2 > 0.2f) drawSceneLabel(tm, "GMPc → PKG → Relaxamento", Offset(sgc.x, smBottom - 24f), BioEmerald)
        }
        else -> {
            val aldh = Offset(left + (right - left) * 0.32f, endoY + 34f)
            val sgc = Offset(left + (right - left) * 0.64f, endoY + 34f)
            drawEnzymePocket(tm, aldh, "ALDH2 → NO•", CrimsonAlert)
            drawEnzymePocket(tm, sgc, "sGC (↑GMPc)", BioEmerald)
            drawLigandOrb(tm, lerpOffset(Offset(left + 18f, lumenTop + 18f), aldh, s1), "NTG", CrimsonAlert, 5.8f)
            if (s2 > 0.15f) drawLigandOrb(tm, lerpOffset(aldh, sgc, s2), "NO•", ElectricCyan, 5.5f)
        }
    }

    drawSceneLabel(tm, "Endotélio Vascular & Músculo Liso Arteriolar", Offset(left, lumenTop - 14f), ElectricCyan)
    drawOutcomeBanner(tm, profile.outcomeBanner, Offset((left + right) * 0.5f, smBottom + 14f), BioEmerald, outcome)
}

// 5. PLAQUETA (TROMBÓCITO): COX-1, P2Y12 & Integrina GPIIb/IIIa
internal fun DrawScope.drawPlaquetaLayout(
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
    val cy = h * 0.53f
    val rx = minD * 0.34f
    val ry = minD * 0.22f

    // Discoid stabilized platelet silhouette
    drawOval(CrimsonAlert.copy(alpha = 0.13f * (1f - 0.3f * outcome)), Offset(cx - rx, cy - ry), Size(rx * 2, ry * 2))
    drawOval(if (outcome > 0.5f) BioEmerald else CrimsonAlert, Offset(cx - rx, cy - ry), Size(rx * 2, ry * 2), style = Stroke(3.2f))
    // Open canalicular system + dense granules
    drawCircle(AmberEnzyme.copy(alpha = 0.4f), 8f, Offset(cx - rx * 0.4f, cy))
    drawCircle(AmberEnzyme.copy(alpha = 0.4f), 7f, Offset(cx + rx * 0.4f, cy + 6f))

    when (profile.drugId) {
        "aspirina" -> {
            val cox1 = Offset(cx, cy)
            drawEnzymePocket(tm, cox1, "COX-1 (Ser530)", CrimsonAlert, locked = true, progress = progress)
            drawLigandOrb(tm, lerpOffset(Offset(cx - rx * 1.15f, cy), cox1, s1), "AAS (Acetila)", CrimsonAlert, 6f)
            if (s2 > 0.2f) drawSceneLabel(tm, "TXA2 Bloqueado por 7-10 dias", Offset(cx - rx * 0.65f, cy + ry + 6f), BioEmerald)
        }
        "clopidogrel", "ticagrelor" -> {
            val p2y12 = Offset(cx - rx * 0.65f, cy - ry * 0.72f)
            val gpiib = Offset(cx + rx * 0.65f, cy - ry * 0.72f)
            val label = if (profile.drugId == "clopidogrel") "P2Y12 (Cys97 S-S)" else "P2Y12 (Alostérico)"
            drawReceptorCup(tm, p2y12, label, AmberEnzyme, BioEmerald, s2, "AMPc/VASP ↑")
            drawTransporterGate(tm, gpiib, "GPIIb/IIIa Fechada", BioEmerald, blocked = true)
            drawLigandOrb(tm, lerpOffset(Offset(cx - rx * 1.15f, cy - ry * 1.1f), p2y12, s1), profile.drugId.take(5).uppercase(), AmberEnzyme, 6f)
        }
        else -> {
            val gpiib = Offset(cx, cy - ry * 0.90f)
            drawTransporterGate(tm, gpiib, "GPIIb/IIIa (Sítio RGD)", CrimsonAlert, blocked = s2 > 0.2f)
            drawLigandOrb(tm, lerpOffset(Offset(cx - rx * 1.0f, cy - ry * 1.25f), gpiib, s1), "TIROFIBANA", ElectricCyan, 6f)
            if (s2 > 0.25f) drawSceneLabel(tm, "Fibrinogênio Deslocado", Offset(cx - 48f, cy + ry + 6f), BioEmerald)
        }
    }

    drawSceneLabel(tm, "Plaqueta (Trombócito) • Hemostasia Primária", Offset(cx - rx, cy - ry - 28f), CrimsonAlert)
    drawOutcomeBanner(tm, profile.outcomeBanner, Offset(cx, cy + ry + 18f), BioEmerald, outcome)
}

// 6. CÉLULA IMUNE / MASTÓCITO / LINFÓCITO: H1R, CysLT1, Calcineurina/NFAT & CD20
internal fun DrawScope.drawCelulaImuneLayout(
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

    drawCircle(OncologyViolet.copy(alpha = 0.14f), r, Offset(cx, cy))
    drawCircle(if (outcome > 0.5f) BioEmerald else OncologyViolet, r, Offset(cx, cy), style = Stroke(3f))
    drawCircle(NeuralIndigo.copy(alpha = 0.28f), r * 0.34f, Offset(cx, cy + 8f))

    when (profile.drugId) {
        "loratadina" -> {
            val h1 = Offset(cx - r * 0.80f, cy - r * 0.20f)
            drawReceptorCup(tm, h1, "Receptor H1 (Gq)", ElectricCyan, BioEmerald, s2, "Estado Inativo")
            drawLigandOrb(tm, lerpOffset(Offset(cx - r * 1.25f, cy - r * 0.25f), h1, s1), "DESLORAT.", ElectricCyan, 6f)
        }
        "montelucaste" -> {
            val cys = Offset(cx - r * 0.80f, cy - r * 0.20f)
            drawReceptorCup(tm, cys, "CysLT1 (Gq)", AmberEnzyme, BioEmerald, s2, "Bloq. LTD4")
            drawLigandOrb(tm, lerpOffset(Offset(cx - r * 1.25f, cy - r * 0.25f), cys, s1), "MONTEL.", AmberEnzyme, 6f)
        }
        "ciclosporina" -> {
            val cycA = Offset(cx - r * 0.38f, cy - 6f)
            val calc = Offset(cx + r * 0.28f, cy - 6f)
            drawEnzymePocket(tm, cycA, "Ciclofilina A", ElectricCyan)
            drawEnzymePocket(tm, calc, "Calcineurina ─┤ NFAT", OncologyViolet, locked = true, progress = progress)
            drawLigandOrb(tm, lerpOffset(Offset(cx - r * 1.05f, cy - 12f), calc, progress), "CsA", OncologyViolet, 6f)
        }
        else -> {
            val cd20 = Offset(cx - r * 0.85f, cy - r * 0.25f)
            val nk = Offset(cx + r * 0.85f, cy - r * 0.35f)
            drawReceptorCup(tm, cd20, "CD20", ElectricCyan, CrimsonAlert, s1)
            drawAntibodyShape(Offset(cd20.x - 16f * (1f - s1), cd20.y - 10f), ElectricCyan, 1.15f)
            drawEnzymePocket(tm, nk, "C1q + NK (ADCC)", CrimsonAlert)
        }
    }

    drawSceneLabel(tm, "Célula Imune / Mastócito / Linfócito", Offset(cx - r * 0.95f, cy - r - 22f), OncologyViolet)
    drawOutcomeBanner(tm, profile.outcomeBanner, Offset(cx, cy + r + 14f), BioEmerald, outcome)
}
