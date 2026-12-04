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

// 13. CÉLULA HIPOFISÁRIA: Lactotrofo / Gonadotrofo / Neuro-hipófise (D2, GnRH-R, V2)
internal fun DrawScope.drawHipofisariaLayout(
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
    val r = minD * 0.30f

    val pitAccent = Color(0xFF38BDF8)
    drawCircle(pitAccent.copy(alpha = 0.13f), r, Offset(cx, cy))
    drawCircle(if (outcome > 0.5f) BioEmerald else pitAccent, r, Offset(cx, cy), style = Stroke(3f))
    drawCircle(NeuralIndigo.copy(alpha = 0.25f), r * 0.30f, Offset(cx + r * 0.20f, cy - r * 0.14f))

    when (profile.drugId) {
        "cabergolina" -> {
            val d2 = Offset(cx - r, cy - r * 0.15f)
            val granules = Offset(cx + r * 0.22f, cy + r * 0.38f)
            drawReceptorCup(tm, d2, "Receptor D2 (Gi)", pitAccent, BioEmerald, s2, "↓ AMPc")
            drawLigandOrb(tm, lerpOffset(Offset(cx - r * 1.48f, d2.y), d2, s1), "CABERG.", pitAccent, 5.8f)
            drawCircle(AmberEnzyme.copy(alpha = (1f - 0.65f * outcome).coerceIn(0.25f, 1f)), 10f, granules)
            drawSceneLabel(tm, "Prolactina Retida", Offset(granules.x - 42f, granules.y + 14f), BioEmerald)
        }
        "leuprolida" -> {
            val gnrh = Offset(cx - r, cy)
            drawReceptorCup(tm, gnrh, "GnRH-R (Contínuo)", OncologyViolet, BioEmerald, s2, "Down-reg.")
            drawLigandOrb(tm, lerpOffset(Offset(cx - r * 1.48f, gnrh.y), gnrh, s1), "LEUPR.", OncologyViolet, 5.8f)
            if (s2 > 0.2f) {
                drawSceneLabel(tm, "↓↓ LH & ↓↓ FSH (Dessensibilizado)", Offset(cx - 60f, cy + r * 0.42f), BioEmerald)
            }
        }
        else -> {
            val v2 = Offset(cx - r, cy)
            drawReceptorCup(tm, v2, "Eixo ADH / V2 (Gs)", ElectricCyan, BioEmerald, s1, "↑ AMPc → AQP2")
            drawLigandOrb(tm, lerpOffset(Offset(cx - r * 1.48f, v2.y), v2, s1), "DDAVP", ElectricCyan, 5.8f)
        }
    }

    drawSceneLabel(tm, "Célula Hipofisária • Adeno/Neuro-Hipófise", Offset(cx - r, cy - r - 22f), pitAccent)
    drawOutcomeBanner(tm, profile.outcomeBanner, Offset(cx, cy + r + 18f), BioEmerald, outcome)
}

// 14. CÉLULA PARATIREOIDIANA: CaSR Dimer + Receptor Nuclear VDR + Vesículas PTH
internal fun DrawScope.drawParatireoideLayout(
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
    val r = minD * 0.29f

    drawCircle(AmberEnzyme.copy(alpha = 0.13f), r, Offset(cx, cy))
    drawCircle(if (outcome > 0.5f) BioEmerald else AmberEnzyme, r, Offset(cx, cy), style = Stroke(3f))
    drawCircle(NeuralIndigo.copy(alpha = 0.26f), r * 0.32f, Offset(cx + r * 0.18f, cy - r * 0.08f))

    // PTH vesicles shrinking/silenced
    val pthAlpha = (1f - 0.65f * outcome).coerceIn(0.25f, 1f)
    drawCircle(CrimsonAlert.copy(alpha = pthAlpha), 9f, Offset(cx + r * 0.35f, cy + r * 0.42f))
    drawCircle(CrimsonAlert.copy(alpha = pthAlpha), 8f, Offset(cx - r * 0.10f, cy + r * 0.48f))

    if (profile.drugId == "cinacalcete") {
        val casr = Offset(cx - r, cy - 10f)
        drawReceptorCup(tm, casr, "CaSR Alostérico (+Ca²⁺)", AmberEnzyme, BioEmerald, s2, "↓↓ Exocitose PTH")
        drawLigandOrb(tm, lerpOffset(Offset(cx - r * 1.48f, casr.y), casr, s1), "CINACALC.", AmberEnzyme, 5.8f)
    } else {
        val vdr = Offset(cx + r * 0.18f, cy - r * 0.08f)
        drawEnzymePocket(tm, vdr, "VDR-RXR Nuclear", ElectricCyan, locked = true, progress = progress)
        drawLigandOrb(tm, lerpOffset(Offset(cx - r * 1.35f, cy), vdr, s1), "CALCITR.", ElectricCyan, 5.8f)
    }

    drawSceneLabel(tm, "Célula Principal Paratireoide • Regulação de PTH", Offset(cx - r, cy - r - 22f), AmberEnzyme)
    drawOutcomeBanner(tm, profile.outcomeBanner, Offset(cx, cy + r + 18f), BioEmerald, outcome)
}

// 15. CÉLULA SUPRARRENAL (CÓRTEX & MEDULA): CYP11B1, MR & Catecolaminas Cromafins
internal fun DrawScope.drawAdrenocorticalLayout(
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
    val cw = w * 0.56f
    val ch = h * 0.46f
    val left = cx - cw / 2f
    val top = cy - ch / 2f

    drawRoundRect(AmberEnzyme.copy(alpha = 0.12f), Offset(left, top), Size(cw, ch), CornerRadius(20f, 20f))
    drawRoundRect(if (outcome > 0.5f) BioEmerald else AmberEnzyme, Offset(left, top), Size(cw, ch), CornerRadius(20f, 20f), style = Stroke(3f))
    // Steroidogenic mitochondria + lipid droplet
    drawOval(CrimsonAlert.copy(alpha = 0.24f), Offset(left + cw * 0.52f, top + ch * 0.22f), Size(cw * 0.30f, ch * 0.34f))
    drawOval(CrimsonAlert, Offset(left + cw * 0.52f, top + ch * 0.22f), Size(cw * 0.30f, ch * 0.34f), style = Stroke(2.2f))

    when (profile.drugId) {
        "metirapona" -> {
            val cyp11 = Offset(left + cw * 0.67f, top + ch * 0.39f)
            drawEnzymePocket(tm, cyp11, "CYP11B1 (11β-OH)", CrimsonAlert, locked = true, progress = progress)
            drawLigandOrb(tm, lerpOffset(Offset(left - 24f, cy), cyp11, s1), "METIRAP.", AmberEnzyme, 6f)
        }
        "fentolamina" -> {
            val aR = Offset(left + 4f, cy)
            drawReceptorCup(tm, aR, "α1/α2-AR (Crise Adrenal)", CrimsonAlert, BioEmerald, s2, "Vasodilatação")
            drawLigandOrb(tm, lerpOffset(Offset(left - 34f, cy), aR, s1), "FENTOL.", CrimsonAlert, 6f)
        }
        else -> {
            val mr = Offset(left + cw * 0.34f, top + ch * 0.56f)
            drawEnzymePocket(tm, mr, "MR Nuclear (Addison)", BioEmerald, locked = true, progress = s2)
            drawLigandOrb(tm, lerpOffset(Offset(left - 24f, mr.y), mr, s1), "FLUDRO.", BioEmerald, 6f)
        }
    }

    drawSceneLabel(tm, "Célula Suprarrenal (Córtex & Medula Cromafim)", Offset(left, top - 22f), AmberEnzyme)
    drawOutcomeBanner(tm, profile.outcomeBanner, Offset(cx, top + ch + 16f), BioEmerald, outcome)
}

// 16. CÉLULA ACINAR EXÓCRINA: Salivar / Pancreática / Suor (M3, Canal CFTR Cl⁻ & Zimogênio)
internal fun DrawScope.drawAcinarExocrinaLayout(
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
    val left = w * 0.26f
    val top = h * 0.30f
    val cw = w * 0.58f
    val ch = h * 0.46f

    // Polarized acinar gland pyramid + apical lumen duct on right
    val acinus = Path().apply {
        moveTo(left, top + 14f)
        lineTo(left + cw * 0.72f, top)
        lineTo(left + cw * 0.72f, top + ch)
        lineTo(left, top + ch - 14f)
        close()
    }
    drawPath(acinus, BioEmerald.copy(alpha = 0.12f))
    drawPath(acinus, if (outcome > 0.5f) BioEmerald else ElectricCyan, style = Stroke(3f))
    // Apical exocrine duct channel
    drawRoundRect(ElectricCyan.copy(alpha = 0.18f), Offset(left + cw * 0.76f, top + 8f), Size(cw * 0.22f, ch - 16f), CornerRadius(12f, 12f))
    drawRoundRect(ElectricCyan, Offset(left + cw * 0.76f, top + 8f), Size(cw * 0.22f, ch - 16f), CornerRadius(12f, 12f), style = Stroke(2.2f))

    when (profile.drugId) {
        "pilocarpina" -> {
            val m3 = Offset(left + 4f, top + ch * 0.5f)
            drawReceptorCup(tm, m3, "M3 Basolateral (Gq)", BioEmerald, ElectricCyan, s1, "↑ Ca²⁺ → Saliva")
            drawLigandOrb(tm, lerpOffset(Offset(left - 34f, m3.y), m3, s1), "PILOC.", BioEmerald, 6f)
            if (s2 > 0.2f) {
                drawLigandOrb(tm, lerpOffset(Offset(left + cw * 0.5f, top + ch * 0.5f), Offset(left + cw * 0.87f, top + ch * 0.4f), s2), "AQP5/H₂O", ElectricCyan, 5.5f)
            }
        }
        "ivacaftor" -> {
            val cftr = Offset(left + cw * 0.72f, top + ch * 0.48f)
            drawIonChannel(tm, cftr, "CFTR Apical (Cl⁻/HCO₃⁻)", ElectricCyan, openAmount = progress)
            drawLigandOrb(tm, lerpOffset(Offset(left + cw * 0.30f, cftr.y), cftr, s1), "IVACAF.", ElectricCyan, 6f)
            if (s2 > 0.2f) {
                drawLigandOrb(tm, lerpOffset(cftr, Offset(left + cw * 0.92f, cftr.y), s2), "Cl⁻ Out", BioEmerald, 5f)
            }
        }
        else -> {
            val zym = Offset(left + cw * 0.55f, top + ch * 0.48f)
            drawCircle(AmberEnzyme.copy(alpha = 0.35f), 14f, zym)
            drawLigandOrb(tm, lerpOffset(zym, Offset(left + cw * 0.87f, zym.y), progress), "Lipase/Amil.", AmberEnzyme, 6f)
        }
    }

    drawSceneLabel(tm, "Célula Acinar Exócrina • Ducto Secretor", Offset(left, top - 22f), BioEmerald)
    drawOutcomeBanner(tm, profile.outcomeBanner, Offset(left + cw * 0.5f, top + ch + 16f), BioEmerald, outcome)
}

// 17. CÉLULA ESPLÊNICA / TIMÓCITO: Polpa do Baço (SYK/FcγR) & Timócito (FKBP12-Calcineurina)
internal fun DrawScope.drawEsplenicaTimocitoLayout(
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
    val r = minD * 0.30f
    val spleenAccent = Color(0xFFC084FC)

    drawCircle(spleenAccent.copy(alpha = 0.14f), r, Offset(cx, cy))
    drawCircle(if (outcome > 0.5f) BioEmerald else spleenAccent, r, Offset(cx, cy), style = Stroke(3f))
    drawCircle(NeuralIndigo.copy(alpha = 0.25f), r * 0.30f, Offset(cx + 12f, cy + 6f))

    if (profile.drugId == "fostamatinibe") {
        val fcr = Offset(cx - r, cy - 8f)
        val syk = Offset(cx - r * 0.28f, cy - 8f)
        drawReceptorCup(tm, fcr, "FcγR (Macrófago Baço)", spleenAccent, BioEmerald, s2, "Sem Fagocitose")
        drawEnzymePocket(tm, syk, "Quinase SYK", CrimsonAlert, locked = true, progress = progress)
        drawLigandOrb(tm, lerpOffset(Offset(cx - r * 1.45f, cy), syk, s1), "R406", BioEmerald, 6f)
        drawSceneLabel(tm, "Plaqueta Poupada ✓", Offset(cx + r * 0.15f, cy - r * 0.65f), BioEmerald)
    } else {
        val calc = Offset(cx - r * 0.18f, cy)
        val nuc = Offset(cx + 12f, cy + 6f)
        drawEnzymePocket(tm, calc, "FKBP12-Calcineurina", ElectricCyan, locked = true, progress = progress)
        drawLigandOrb(tm, lerpOffset(Offset(cx - r * 1.40f, cy), calc, s1), "TAC", ElectricCyan, 6f)
        if (s2 > 0.25f) {
            drawSceneLabel(tm, "NFAT Bloq. → ↓↓ IL-2", Offset(nuc.x - 42f, nuc.y + 30f), BioEmerald)
        }
    }

    drawSceneLabel(tm, "Baço / Timo • Célula Esplênica & Linfócito T", Offset(cx - r, cy - r - 22f), spleenAccent)
    drawOutcomeBanner(tm, profile.outcomeBanner, Offset(cx, cy + r + 18f), BioEmerald, outcome)
}

// 18. CÉLULA GONADAL (GRANULOSA / LEYDIG): Aromatase CYP19A1, CYP17A1 & ERα/AR
internal fun DrawScope.drawGonadalLayout(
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
    val r = minD * 0.30f

    drawCircle(OncologyViolet.copy(alpha = 0.13f), r, Offset(cx, cy))
    drawCircle(if (outcome > 0.5f) BioEmerald else OncologyViolet, r, Offset(cx, cy), style = Stroke(3f))
    drawCircle(NeuralIndigo.copy(alpha = 0.26f), r * 0.32f, Offset(cx + r * 0.18f, cy))

    when (profile.drugId) {
        "anastrozol" -> {
            val aro = Offset(cx - r * 0.26f, cy - 10f)
            drawEnzymePocket(tm, aro, "CYP19A1 Aromatase", OncologyViolet, locked = true, progress = progress)
            drawLigandOrb(tm, lerpOffset(Offset(cx - r * 1.40f, cy - 10f), aro, s1), "ANASTR.", OncologyViolet, 6f)
            if (s2 > 0.25f) drawSceneLabel(tm, "↓↓ Estradiol (E2 -97%)", Offset(cx - 24f, cy + 36f), BioEmerald)
        }
        "abiraterona" -> {
            val cyp17 = Offset(cx - r * 0.26f, cy - 10f)
            drawEnzymePocket(tm, cyp17, "CYP17A1 (Leydig)", AmberEnzyme, locked = true, progress = progress)
            drawLigandOrb(tm, lerpOffset(Offset(cx - r * 1.40f, cy - 10f), cyp17, s1), "ABIRAT.", AmberEnzyme, 6f)
            if (s2 > 0.25f) drawSceneLabel(tm, "Zero DHEA / Testosterona", Offset(cx - 32f, cy + 36f), BioEmerald)
        }
        else -> {
            val er = Offset(cx + r * 0.18f, cy)
            drawEnzymePocket(tm, er, "ERα (Hélice H12)", ElectricCyan, locked = true, progress = progress)
            drawLigandOrb(tm, lerpOffset(Offset(cx - r * 1.40f, cy), er, s1), "ENDOXIF.", ElectricCyan, 6f)
        }
    }

    drawSceneLabel(tm, "Célula Gonadal (Granulosa / Leydig) • Esteroides", Offset(cx - r, cy - r - 22f), OncologyViolet)
    drawOutcomeBanner(tm, profile.outcomeBanner, Offset(cx, cy + r + 18f), BioEmerald, outcome)
}
