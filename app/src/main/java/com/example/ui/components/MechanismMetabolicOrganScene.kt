package com.example.ui.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.text.TextMeasurer
import com.example.ui.theme.AmberEnzyme
import com.example.ui.theme.BioEmerald
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.NeuralIndigo
import com.example.ui.theme.OncologyViolet

internal fun DrawScope.drawExclusiveHepatocyteScene(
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
    val cy = h * 0.52f
    val r = minD * 0.30f

    when (profile.drugId) {
        "entacapona", "tolcapona" -> {
            val comt = Offset(cx - r * 0.30f, cy - 8f)
            drawEnzymePocket(tm, comt, if (profile.drugId == "tolcapona") "COMT Dual (BHE+Fíg.)" else "COMT Periférica", AmberEnzyme, locked = true, progress = progress)
            drawLigandOrb(tm, lerpOffset(Offset(cx - r * 0.9f, cy - 8f), comt, s1), profile.drugId.take(5).uppercase(), AmberEnzyme, 6f)
            if (s2 > 0.2f) drawLigandOrb(tm, lerpOffset(Offset(cx, cy + 16f), Offset(cx + r * 0.85f, cy - 16f), s2), "L-DOPA Intacta", BioEmerald, 6f)
        }
        "sinvastatina" -> {
            val oatp = Offset(cx - r * 0.72f, cy)
            val hmg = Offset(cx - 10f, cy + 8f)
            val ldlr = Offset(cx + r * 0.25f, cy - r * 0.80f)
            drawTransporterGate(tm, oatp, "OATP1B1", ElectricCyan)
            drawEnzymePocket(tm, hmg, "HMG-CoA Red.", AmberEnzyme, locked = true, progress = progress)
            drawReceptorCup(tm, ldlr, "LDL-R (↑SREBP2)", ElectricCyan, BioEmerald, outcome, "Depura LDL")
            drawLigandOrb(tm, lerpOffset(oatp, hmg, s1), "Sinv.-Ácido", ElectricCyan, 5.8f)
        }
        "insulina" -> {
            val ir = Offset(cx, cy - r * 0.76f)
            drawReceptorCup(tm, ir, "Receptor IR (α/β TK)", ElectricCyan, BioEmerald, s2, "PI3K → GLUT4")
            drawLigandOrb(tm, lerpOffset(Offset(cx - 54f, cy - r - 12f), Offset(ir.x, ir.y - 10f), s1), "INSULINA", ElectricCyan, 6.2f)
            if (s2 > 0.2f) drawSceneLabel(tm, "Síntese Glicogênio ↑ • Glicose ↓", Offset(cx - 48f, cy + 26f), BioEmerald)
        }
        "tirzepatida" -> {
            val gipr = Offset(cx - 32f, cy - r * 0.74f)
            val glp1r = Offset(cx + 32f, cy - r * 0.74f)
            drawReceptorCup(tm, gipr, "GIPR", BioEmerald, BioEmerald, s2)
            drawReceptorCup(tm, glp1r, "GLP-1R", ElectricCyan, BioEmerald, s2)
            drawLigandOrb(tm, lerpOffset(Offset(cx - 60f, cy - r - 16f), Offset(cx, cy - r * 0.84f), s1), "GIP+GLP1", BioEmerald, 6.2f)
        }
        "paracetamol" -> {
            val cyp2e1 = Offset(cx - 24f, cy - 8f)
            val gsh = Offset(cx + 28f, cy + 14f)
            drawEnzymePocket(tm, cyp2e1, "CYP2E1", CrimsonAlert)
            drawLigandOrb(tm, lerpOffset(Offset(cx - r, cy - 10f), cyp2e1, s1), "APAP", AmberEnzyme, 6f)
            if (s2 > 0.1f) {
                drawLigandOrb(tm, lerpOffset(cyp2e1, gsh, s2), "NAPQI Tóxico", CrimsonAlert, 6.4f)
                drawSceneLabel(tm, "Depleção GSH → Necrose (Dar NAC!)", Offset(cx - 56f, cy + 36f), CrimsonAlert)
            }
        }
        "nac" -> {
            val gshPool = Offset(cx, cy + 6f)
            drawCircle(BioEmerald.copy(alpha = 0.28f + 0.4f * outcome), 20f, gshPool)
            drawLigandOrb(tm, lerpOffset(Offset(cx - r, cy), gshPool, s1), "NAC (Cisteína)", ElectricCyan, 6f)
            drawLigandOrb(tm, lerpOffset(Offset(cx + 50f, cy - 26f), gshPool, s1), "NAPQI", CrimsonAlert, 5.5f)
            if (s2 > 0.35f) drawSceneLabel(tm, "GSH Regenerado → Ác. Mercaptúrico", Offset(cx - 58f, cy + 32f), BioEmerald)
        }
        "fomepizol", "etanol" -> {
            val adh = Offset(cx, cy)
            drawEnzymePocket(tm, adh, "ADH (Zn²⁺)", AmberEnzyme, locked = profile.drugId == "fomepizol", progress = progress)
            drawLigandOrb(tm, lerpOffset(Offset(cx - r, cy), adh, s1), if (profile.drugId == "fomepizol") "FOMEPIZOL" else "ETANOL", BioEmerald, 6f)
            drawLigandOrb(tm, lerpOffset(Offset(cx + 42f, cy - 26f), Offset(cx + 68f, cy - 36f), s2), "Metanol Bloq.", CrimsonAlert, 5.2f)
        }
        "vitamina_k" -> {
            val vkor = Offset(cx - 26f, cy)
            val ggcx = Offset(cx + 28f, cy)
            drawEnzymePocket(tm, vkor, "VKOR → KH₂", AmberEnzyme)
            drawEnzymePocket(tm, ggcx, "GGCX (II,VII,IX,X)", BioEmerald)
            drawLigandOrb(tm, lerpOffset(Offset(cx - r, cy), ggcx, progress), "Vit. K₁ (KH₂)", BioEmerald, 6f)
        }
        "idarucizumabe", "protamina", "azul_metileno", "leucovorina" -> {
            val center = Offset(cx, cy)
            val tag = when (profile.drugId) {
                "idarucizumabe" -> "Fab 1:1 + Dabigatrana"
                "protamina" -> "Arg(+) + Heparina(-)"
                "azul_metileno" -> "Leucometileno Fe³⁺→Fe²⁺"
                else -> "5-Formil-THF (Bypass DHFR)"
            }
            if (profile.drugId == "idarucizumabe") drawAntibodyShape(center, BioEmerald, 1.2f)
            drawLigandOrb(tm, lerpOffset(Offset(cx - r, cy), center, s1), profile.drugId.take(6).uppercase(), ElectricCyan, 6f)
            drawSceneLabel(tm, tag, Offset(cx - 48f, cy + 26f), BioEmerald)
        }
        "cimetidina", "claritromicina", "efavirenz", "dipirona" -> {
            val cypPos = Offset(cx - 10f, cy)
            val isInducer = profile.drugId == "efavirenz"
            val isProdrug = profile.drugId == "dipirona"
            drawEnzymePocket(tm, cypPos, profile.targetLabel.take(20), if (isInducer || isProdrug) BioEmerald else CrimsonAlert, locked = !isInducer && !isProdrug, progress = progress)
            drawLigandOrb(tm, lerpOffset(Offset(cx - r, cy), cypPos, s1), profile.drugId.take(6).uppercase(), profile.accentColor, 6f)
        }
        else -> {
            val enz = Offset(cx, cy)
            drawEnzymePocket(tm, enz, profile.targetLabel.take(18), profile.accentColor)
        }
    }
}

internal fun DrawScope.drawExclusiveEnterocyteScene(
    profile: MechanismVisualProfile,
    w: Float,
    h: Float,
    progress: Float,
    outcome: Float,
    tm: TextMeasurer
) {
    val s1 = (progress / 0.34f).coerceIn(0f, 1f)
    val s2 = ((progress - 0.30f) / 0.42f).coerceIn(0f, 1f)
    val left = w * 0.28f
    val top = h * 0.32f
    val ew = w * 0.54f
    val eh = h * 0.46f

    when (profile.drugId) {
        "semaglutida", "liraglutida", "dulaglutida" -> {
            val glp1r = Offset(left + ew * 0.48f, top + 6f)
            val note = when (profile.drugId) {
                "semaglutida" -> "GLP-1R (SNAC / Semanal)"
                "liraglutida" -> "GLP-1R (Albumina C16)"
                else -> "GLP-1R (Fc-IgG4)"
            }
            drawReceptorCup(tm, glp1r, note, ElectricCyan, BioEmerald, s2, "Gs → ↑AMPc")
            drawLigandOrb(tm, lerpOffset(Offset(left + 12f, top - 24f), Offset(glp1r.x, glp1r.y - 10f), s1), profile.drugId.take(4).uppercase(), ElectricCyan, 6f)
        }
        "gliclazida", "glimepirida" -> {
            val sur1 = Offset(left + ew * 0.36f, top + eh * 0.38f)
            val cav = Offset(left + ew * 0.72f, top + eh * 0.44f)
            drawIonChannel(tm, sur1, "SUR1 / K_ATP", AmberEnzyme, openAmount = 1f - s2, blocked = s2 > 0.25f)
            drawIonChannel(tm, cav, "Cav (Ca²⁺→Insulina)", BioEmerald, outcome)
            drawLigandOrb(tm, lerpOffset(Offset(left - 18f, top + 20f), sur1, s1), profile.drugId.take(5).uppercase(), AmberEnzyme, 6f)
        }
        "metformina" -> {
            val oct1 = Offset(left + ew * 0.32f, top + 4f)
            val ampk = Offset(left + ew * 0.56f, top + eh * 0.55f)
            drawTransporterGate(tm, oct1, "OCT1", BioEmerald)
            drawEnzymePocket(tm, ampk, "Complexo I → AMPK", BioEmerald)
            drawLigandOrb(tm, lerpOffset(Offset(left + 16f, top - 22f), ampk, progress), "METFORMINA", BioEmerald, 6f)
        }
        "carbidopa", "benserazida" -> {
            val ddc = Offset(left + ew * 0.52f, top + eh * 0.48f)
            drawEnzymePocket(tm, ddc, if (profile.drugId == "carbidopa") "DDC (PLP Hidrazona)" else "AADC Mucosa", AmberEnzyme, locked = true, progress = progress)
            drawLigandOrb(tm, lerpOffset(Offset(left, top + 16f), ddc, s1), profile.drugId.take(5).uppercase(), AmberEnzyme, 6f)
            if (s2 > 0.2f) drawLigandOrb(tm, lerpOffset(Offset(left + 20f, top + eh - 14f), Offset(left + ew * 0.84f, top + eh + 8f), s2), "L-DOPA → BHE", BioEmerald, 5.8f)
        }
        "ondansetrona" -> {
            val h5t3 = Offset(left + ew * 0.55f, top + eh)
            drawIonChannel(tm, h5t3, "5-HT3 Vagal", ElectricCyan, openAmount = 1f - s2, blocked = s2 > 0.25f)
            drawLigandOrb(tm, lerpOffset(Offset(left + 24f, top + eh * 0.5f), h5t3, s1), "ONDANS.", ElectricCyan, 6f)
        }
        "aspirina" -> {
            val cox1 = Offset(left + ew * 0.52f, top + eh * 0.48f)
            drawEnzymePocket(tm, cox1, "COX-1 (Ser530-OH)", CrimsonAlert, locked = true, progress = progress)
            drawLigandOrb(tm, lerpOffset(Offset(left, top + 16f), cox1, s1), "AAS (Acetila)", CrimsonAlert, 6f)
        }
        else -> {
            drawReceptorCup(tm, Offset(left + ew * 0.5f, top + 6f), profile.targetLabel.take(18), BioEmerald, ElectricCyan, outcome)
        }
    }
}

internal fun DrawScope.drawExclusiveNephronScene(
    profile: MechanismVisualProfile,
    w: Float,
    h: Float,
    progress: Float,
    outcome: Float,
    tm: TextMeasurer
) {
    val s1 = (progress / 0.34f).coerceIn(0f, 1f)
    val s2 = ((progress - 0.30f) / 0.42f).coerceIn(0f, 1f)
    when (profile.drugId) {
        "dapagliflozina" -> {
            val sglt2 = Offset(w * 0.50f, h * 0.42f)
            drawTransporterGate(tm, sglt2, "SGLT2 Proximal", ElectricCyan, blocked = s2 > 0.25f)
            drawLigandOrb(tm, lerpOffset(Offset(w * 0.32f, h * 0.42f), sglt2, s1), "DAPA", ElectricCyan, 6f)
            if (s2 > 0.2f) drawLigandOrb(tm, Offset(w * 0.78f, h * (0.76f - 0.34f * outcome)), "Glicose+Na⁺", AmberEnzyme, 5.5f)
        }
        "gentamicina", "amicacina" -> {
            val megalin = Offset(w * 0.50f, h * 0.42f)
            val lyso = Offset(w * 0.50f, h * 0.62f)
            drawReceptorCup(tm, megalin, "Receptor Megalina", AmberEnzyme, CrimsonAlert, s1)
            drawCircle(CrimsonAlert.copy(alpha = 0.28f + 0.45f * outcome), 16f, lyso)
            drawSceneLabel(tm, "Lisossomo Tubular (${profile.drugId.take(4).uppercase()})", Offset(lyso.x - 42f, lyso.y + 18f), CrimsonAlert)
            drawLigandOrb(tm, lerpOffset(megalin, lyso, s2), profile.drugId.take(4).uppercase(), AmberEnzyme, 5.8f)
        }
        "litio" -> {
            val enac = Offset(w * 0.78f, h * 0.56f)
            drawIonChannel(tm, enac, "ENaC Coletor", ElectricCyan, openAmount = 0.7f)
            drawLigandOrb(tm, lerpOffset(Offset(w * 0.62f, h * 0.56f), Offset(enac.x + 14f, enac.y), progress), "Li⁺ (↓AQP2)", ElectricCyan, 6f)
        }
        else -> {
            drawTransporterGate(tm, Offset(w * 0.50f, h * 0.42f), profile.targetLabel.take(16), BioEmerald)
        }
    }
}

internal fun DrawScope.drawExclusiveBronchialScene(
    profile: MechanismVisualProfile,
    w: Float,
    h: Float,
    progress: Float,
    outcome: Float,
    tm: TextMeasurer
) {
    val s1 = (progress / 0.34f).coerceIn(0f, 1f)
    val s2 = ((progress - 0.30f) / 0.42f).coerceIn(0f, 1f)
    val left = w * 0.25f
    val top = h * 0.34f
    val bw = w * 0.58f
    val bh = h * 0.44f

    when (profile.drugId) {
        "prednisona", "dexametasona" -> {
            val gr = Offset(left + bw * 0.34f, top + bh * 0.52f)
            val nfkb = Offset(left + bw * 0.68f, top + bh * 0.54f)
            drawReceptorCup(tm, gr, "GR Citosol", ElectricCyan, BioEmerald, s1)
            drawEnzymePocket(tm, nfkb, "NF-κB Nuclear", CrimsonAlert, locked = true, progress = progress)
            val label = if (profile.drugId == "prednisona") "Prednisolona" else "Dexametasona"
            drawLigandOrb(tm, lerpOffset(Offset(left + 12f, top + 16f), nfkb, progress), label.take(6), BioEmerald, 6f)
        }
        "gmcsf" -> {
            val gmcsfr = Offset(left + bw * 0.50f, top + 4f)
            drawReceptorCup(tm, gmcsfr, "GM-CSFRβ (JAK2)", ElectricCyan, BioEmerald, s2, "Limpa Alvéolo")
            drawLigandOrb(tm, lerpOffset(Offset(left + 18f, top - 22f), Offset(gmcsfr.x, gmcsfr.y - 10f), s1), "Sargramostim", ElectricCyan, 6f)
        }
        else -> Unit
    }
}
