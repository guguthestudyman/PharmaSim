package com.example.ui.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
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

internal fun DrawScope.drawExclusiveTumorScene(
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
    val r = minD * 0.31f * (1f - 0.16f * outcome)
    val topMembraneY = cy - r

    when (profile.drugId) {
        "zongertinibe" -> {
            drawReceptorCup(tm, Offset(cx - 26f, topMembraneY), "HER2 (Cys805)", ElectricCyan, BioEmerald, s2, "Tioéter S-C")
            drawReceptorCup(tm, Offset(cx + 34f, topMembraneY), "EGFR (Poupado)", Color.Gray, Color.Gray, 0f)
            val pocket = Offset(cx - 26f, topMembraneY + 26f)
            drawEnzymePocket(tm, pocket, "Bolsão ATP", BioEmerald, locked = true, progress = progress)
            drawLigandOrb(tm, lerpOffset(Offset(w * 0.16f, cy), pocket, s1), "ZONG", BioEmerald, 6.2f)
            if (s2 > 0.25f) drawSceneLabel(tm, "Sem MAPK/PI3K → Apoptose G1", Offset(cx - 46f, cy + r + 10f), BioEmerald)
        }

        "erlotinibe" -> {
            drawReceptorCup(tm, Offset(cx, topMembraneY), "EGFR (HER1)", ElectricCyan, AmberEnzyme, s2, "Bloq. ATP Rev.")
            val tk = Offset(cx, topMembraneY + 26f)
            drawEnzymePocket(tm, tk, "TK EGFR", AmberEnzyme, locked = true, progress = progress)
            drawLigandOrb(tm, lerpOffset(Offset(w * 0.18f, cy), tk, s1), "ERLOT.", ElectricCyan, 6f)
        }

        "imatinibe" -> {
            val bcrAbl = Offset(cx, cy - 12f)
            drawEnzymePocket(tm, bcrAbl, "BCR-ABL (t9;22)", AmberEnzyme, locked = true, progress = progress)
            drawLigandOrb(tm, lerpOffset(Offset(w * 0.18f, cy - 12f), bcrAbl, s1), "IMATINIBE", AmberEnzyme, 6.2f)
            if (s2 > 0.25f) drawSceneLabel(tm, "Trava DFG-Out • Clone Ph+ ↓", Offset(cx - 48f, cy + 28f), BioEmerald)
        }

        "trastuzumabe" -> {
            val her2 = Offset(cx - 22f, topMembraneY)
            val nk = Offset(w * 0.20f + (cx - r - w * 0.20f - 18f) * s2, cy - 18f)
            drawReceptorCup(tm, her2, "HER2 (Sub IV)", OncologyViolet, BioEmerald, s1)
            drawAntibodyShape(Offset(her2.x, her2.y - 14f), ElectricCyan, 1.15f)
            drawCircle(BioEmerald.copy(alpha = 0.28f), 20f, nk)
            drawCircle(BioEmerald, 20f, nk, style = Stroke(2.4f))
            drawSceneLabel(tm, "Célula NK (FcγRIIIa)", Offset(nk.x - 36f, nk.y - 34f), BioEmerald)
            if (s2 > 0.35f) drawSceneArrow(nk, Offset(her2.x - 6f, her2.y - 8f), CrimsonAlert, s2)
        }

        "nivolumabe", "pembrolizumabe", "ipilimumabe" -> {
            val tCell = Offset(w * 0.20f + 42f * s2, cy - 12f)
            val ligandPos = Offset(cx - r, cy - 12f)
            val targetTag = if (profile.drugId == "ipilimumabe") "CTLA-4 / B7" else "PD-1 / PD-L1"
            val mAbTag = profile.drugId.take(4).uppercase()
            drawCircle(ElectricCyan.copy(alpha = 0.28f), 21f, tCell)
            drawCircle(ElectricCyan, 21f, tCell, style = Stroke(2.4f))
            drawSceneLabel(tm, "T CD8⁺", Offset(tCell.x - 16f, tCell.y - 34f), ElectricCyan)
            drawReceptorCup(tm, ligandPos, targetTag, AmberEnzyme, BioEmerald, s2)
            drawAntibodyShape(Offset((tCell.x + ligandPos.x) * 0.5f, cy - 22f), BioEmerald, 1.1f)
            drawLigandOrb(tm, lerpOffset(Offset(w * 0.16f, cy + 28f), Offset(ligandPos.x, cy - 20f), s1), mAbTag, BioEmerald, 5.8f)
            if (s2 > 0.3f) drawSceneArrow(tCell, Offset(cx - 10f, cy), BioEmerald, s2)
        }

        "trastuzumabe_entansina", "trastuzumabe_deruxtecana", "brentuximabe_vedotina" -> {
            val surfaceR = if (profile.drugId == "brentuximabe_vedotina") "CD30" else "HER2"
            val payload = when (profile.drugId) {
                "trastuzumabe_deruxtecana" -> "DXd (Topo I)"
                "brentuximabe_vedotina" -> "MMAE (Fuso)"
                else -> "DM1 (Tubulina)"
            }
            val receptor = Offset(cx + 18f, topMembraneY)
            drawReceptorCup(tm, receptor, surfaceR, OncologyViolet, ElectricCyan, s1)
            drawAntibodyShape(Offset(receptor.x, receptor.y - 12f), OncologyViolet, 1f)
            val lyso = Offset(cx + 22f, cy - 6f)
            drawCircle(AmberEnzyme.copy(alpha = 0.35f), 14f, lyso)
            drawSceneLabel(tm, "Lisossomo", Offset(lyso.x + 16f, lyso.y - 6f), AmberEnzyme)
            drawLigandOrb(tm, lerpOffset(Offset(receptor.x, receptor.y - 10f), lyso, s1), "ADC", OncologyViolet, 5.8f)
            if (s2 > 0.25f) {
                drawLigandOrb(tm, lerpOffset(lyso, Offset(cx, cy + 16f), s2), payload, CrimsonAlert, 6f)
                if (profile.drugId == "trastuzumabe_deruxtecana" && outcome > 0.2f) {
                    drawSceneArrow(Offset(cx + 20f, cy + 16f), Offset(cx + r + 26f, cy + 20f), CrimsonAlert, outcome)
                    drawSceneLabel(tm, "Efeito Bystander", Offset(cx + r - 8f, cy + 28f), CrimsonAlert)
                }
            }
        }

        "blinatumomabe", "teclistamabe", "epcoritamabe" -> {
            val tumorAg = when (profile.drugId) {
                "blinatumomabe" -> "CD19"
                "teclistamabe" -> "BCMA"
                else -> "CD20"
            }
            val tCell = Offset(w * 0.20f + 36f * s2, cy)
            val agPos = Offset(cx - r, cy)
            drawCircle(BioEmerald.copy(alpha = 0.26f), 21f, tCell)
            drawCircle(BioEmerald, 21f, tCell, style = Stroke(2.4f))
            drawSceneLabel(tm, "T CD3+", Offset(tCell.x - 16f, tCell.y - 34f), BioEmerald)
            drawReceptorCup(tm, agPos, "$tumorAg ↔ CD3", ElectricCyan, BioEmerald, s2)
            drawLine(ElectricCyan, Offset(tCell.x + 18f, tCell.y), agPos, strokeWidth = 4.5f, cap = StrokeCap.Round)
            if (s2 > 0.3f) {
                drawLigandOrb(tm, lerpOffset(tCell, Offset(cx, cy), s2), "Perforina", CrimsonAlert, 5.5f)
            }
        }

        "tisagenlecleucel", "axicabtagene", "lisocabtagene" -> {
            val carDomain = when (profile.drugId) {
                "tisagenlecleucel" -> "CAR 4-1BB (CD19)"
                "axicabtagene" -> "CAR CD28 (Rápido)"
                else -> "CAR CD4:CD8 1:1"
            }
            val carT = Offset(w * 0.20f + 44f * s2, cy)
            drawCircle(BioEmerald.copy(alpha = 0.30f), 23f, carT)
            drawCircle(BioEmerald, 23f, carT, style = Stroke(2.8f))
            drawSceneLabel(tm, carDomain, Offset(carT.x - 36f, carT.y - 36f), BioEmerald)
            drawReceptorCup(tm, Offset(cx - r, cy), "CD19 Tumor", ElectricCyan, CrimsonAlert, s2)
            if (s2 > 0.25f) {
                drawSceneArrow(Offset(carT.x + 20f, cy - 8f), Offset(cx - 12f, cy - 6f), CrimsonAlert, s2)
                drawSceneArrow(Offset(carT.x + 20f, cy + 8f), Offset(cx - 12f, cy + 6f), AmberEnzyme, s2)
                drawSceneLabel(tm, "Granzima B / Perforina", Offset(cx - r - 12f, cy + 24f), CrimsonAlert)
            }
        }

        "ciclofosfamida" -> {
            val nuc = Offset(cx, cy + 12f)
            drawEnzymePocket(tm, nuc, "DNA N7-Guanina", CrimsonAlert, locked = true, progress = progress)
            drawLigandOrb(tm, lerpOffset(Offset(w * 0.18f, cy), nuc, s1), "Mostarda PM", CrimsonAlert, 6f)
            if (s2 > 0.25f) drawSceneLabel(tm, "Crosslink Interfitas", Offset(cx - 40f, cy + 36f), CrimsonAlert)
        }

        "5_fluorouracil" -> {
            val tyms = Offset(cx, cy + 10f)
            drawEnzymePocket(tm, tyms, "Timidilato Sintase", OncologyViolet, locked = true, progress = progress)
            drawLigandOrb(tm, lerpOffset(Offset(w * 0.18f, cy), tyms, s1), "FdUMP + THF", OncologyViolet, 6f)
            if (s2 > 0.25f) drawSceneLabel(tm, "Sem dTTP (Morte Sem Timina)", Offset(cx - 52f, cy + 34f), AmberEnzyme)
        }

        "metotrexato" -> {
            val rfc = Offset(cx - r, cy)
            val dhfr = Offset(cx, cy + 10f)
            drawTransporterGate(tm, rfc, "RFC1", ElectricCyan)
            drawEnzymePocket(tm, dhfr, "DHFR (Poliglut.)", AmberEnzyme, locked = true, progress = progress)
            drawLigandOrb(tm, lerpOffset(Offset(w * 0.16f, cy), dhfr, s1), "MTX-(Glu)n", AmberEnzyme, 6f)
        }

        "gcsf" -> {
            val gcsfr = Offset(cx, topMembraneY)
            drawReceptorCup(tm, gcsfr, "G-CSFR (Dímero)", BioEmerald, ElectricCyan, s2, "JAK2-STAT3")
            drawLigandOrb(tm, lerpOffset(Offset(w * 0.18f, topMembraneY), Offset(gcsfr.x, gcsfr.y - 10f), s1), "Filgrastim", BioEmerald, 6f)
            for (n in 0..3) {
                val a = (n * 90.0 + 30.0) * PI / 180.0
                val dist = minD * (0.14f + 0.20f * outcome)
                drawCircle(BioEmerald.copy(alpha = 0.85f * s2.coerceAtLeast(0.25f)), 7.5f, Offset(cx + dist * cos(a).toFloat(), cy + dist * sin(a).toFloat()))
            }
            drawSceneLabel(tm, "Neutrófilos Maduros ↑", Offset(cx - 42f, cy + r + 10f), BioEmerald)
        }

        else -> {
            val tk = Offset(cx, topMembraneY + 18f)
            drawReceptorCup(tm, Offset(cx, topMembraneY), profile.targetLabel.take(18), ElectricCyan, BioEmerald, s2)
            drawLigandOrb(tm, lerpOffset(Offset(w * 0.18f, cy), tk, s1), profile.drugId.take(6).uppercase(), profile.accentColor, 6f)
        }
    }
}

internal fun DrawScope.drawExclusiveCardioScene(
    profile: MechanismVisualProfile,
    w: Float,
    h: Float,
    progress: Float,
    outcome: Float,
    tm: TextMeasurer
) {
    val s1 = (progress / 0.34f).coerceIn(0f, 1f)
    val s2 = ((progress - 0.30f) / 0.42f).coerceIn(0f, 1f)
    val left = w * 0.22f
    val top = h * 0.28f
    val cw = w * 0.66f
    val ch = h * 0.48f

    when (profile.drugId) {
        "diltiazem" -> {
            val cav = Offset(left + cw * 0.32f, top)
            drawIonChannel(tm, cav, "Cav1.2 (Ca²⁺ Tipo L)", ElectricCyan, openAmount = 1f - s2, blocked = s2 > 0.3f)
            drawLigandOrb(tm, lerpOffset(Offset(left - 24f, top - 20f), cav, s1), "DILT.", ElectricCyan, 6f)
            drawSceneLabel(tm, "↓ Influxo Ca²⁺ • Condução AV Suave", Offset(left + 12f, top + ch * 0.55f), BioEmerald)
        }
        "atropina" -> {
            val m2 = Offset(left + cw * 0.45f, top)
            drawReceptorCup(tm, m2, "Muscarínico M2", BioEmerald, BioEmerald, outcome, "Freio Vagal OFF")
            drawLigandOrb(tm, lerpOffset(m2, Offset(left + cw * 0.78f, top - 28f), s2), "ACh Expulsa", AmberEnzyme, 5.5f)
            drawLigandOrb(tm, lerpOffset(Offset(left - 20f, top - 18f), Offset(m2.x, m2.y - 10f), s1), "ATROPINA", BioEmerald, 6f)
        }
        "fingolimode" -> {
            val s1p = Offset(left + cw * 0.30f, top)
            val girk = Offset(left + cw * 0.65f, top)
            drawReceptorCup(tm, s1p, "S1P1 (Gi)", AmberEnzyme, AmberEnzyme, s1)
            drawIonChannel(tm, girk, "GIRK K⁺", AmberEnzyme, outcome)
            drawLigandOrb(tm, lerpOffset(Offset(left - 20f, top - 16f), s1p, s1), "FTY720-P", AmberEnzyme, 6f)
            if (s2 > 0.2f) drawLigandOrb(tm, lerpOffset(girk, Offset(girk.x, girk.y - 28f), s2), "K⁺ Out (↓FC)", AmberEnzyme, 5.2f)
        }
        "glucagon" -> {
            val b1 = Offset(left + cw * 0.28f, top)
            val gcgr = Offset(left + cw * 0.66f, top)
            drawReceptorCup(tm, b1, "β1 (Bloqueado)", CrimsonAlert, CrimsonAlert, 0f)
            drawBlockX(b1, 9f, CrimsonAlert)
            drawReceptorCup(tm, gcgr, "Receptor GCGR (Gs)", BioEmerald, BioEmerald, s2, "↑↑ AMPc / Ca²⁺")
            drawLigandOrb(tm, lerpOffset(Offset(left + cw * 0.45f, top - 34f), Offset(gcgr.x, gcgr.y - 10f), s1), "GLUCAGON", BioEmerald, 6.2f)
        }
        "digoxina" -> {
            val atpase = Offset(left + cw * 0.28f, top)
            val ncx = Offset(left + cw * 0.66f, top)
            drawTransporterGate(tm, atpase, "Na⁺/K⁺-ATPase", AmberEnzyme, blocked = s1 > 0.4f)
            drawTransporterGate(tm, ncx, "Trocador NCX", ElectricCyan)
            drawLigandOrb(tm, lerpOffset(Offset(left - 18f, top - 16f), atpase, s1), "DIGOXINA", AmberEnzyme, 6f)
            drawCircle(BioEmerald.copy(alpha = 0.25f + 0.45f * outcome), 18f, Offset(left + cw * 0.5f, top + ch * 0.55f))
            drawSceneLabel(tm, "↑[Na⁺]i → ↓NCX → ↑Ca²⁺ Reticular", Offset(left + 16f, top + ch * 0.55f), AmberEnzyme)
        }
        "fab_antidigoxina" -> {
            val atpase = Offset(left + cw * 0.34f, top)
            val fab = lerpOffset(Offset(left + cw * 0.85f, top - 28f), Offset(left + cw * 0.52f, top - 18f), s1)
            val complex = lerpOffset(Offset(atpase.x, atpase.y - 10f), Offset(left + cw * 0.82f, top - 28f), s2)
            drawTransporterGate(tm, atpase, "Na⁺/K⁺-ATPase", if (outcome > 0.3f) BioEmerald else CrimsonAlert)
            drawAntibodyShape(fab, BioEmerald, 1.1f)
            drawLigandOrb(tm, complex, "Fab+Digoxina", AmberEnzyme, 5.8f)
        }
        "doxorrubicina" -> {
            val mito = Offset(left + cw * 0.52f, top + ch * 0.52f)
            drawOval(CrimsonAlert.copy(alpha = 0.28f), Offset(mito.x - 30f, mito.y - 16f), Size(60f, 32f))
            drawSceneLabel(tm, "Cardiolipina + Topo IIβ", Offset(mito.x - 46f, mito.y - 30f), CrimsonAlert)
            drawLigandOrb(tm, lerpOffset(Offset(left, top + 12f), mito, s1), "DOX-Fe²⁺", CrimsonAlert, 6f)
            if (s2 > 0.2f) {
                for (i in 0..4) {
                    val a = (i * 72.0 + progress * 140.0) * PI / 180.0
                    drawCircle(AmberEnzyme, 4f, Offset(mito.x + 28f * s2 * cos(a).toFloat(), mito.y + 20f * s2 * sin(a).toFloat()))
                }
            }
        }
        "amitriptilina" -> {
            val nav = Offset(left + cw * 0.48f, top)
            drawIonChannel(tm, nav, "Nav1.5 Cardíaco", CrimsonAlert, openAmount = 1f - s2, blocked = s2 > 0.3f)
            drawLigandOrb(tm, lerpOffset(Offset(left - 20f, top - 16f), nav, s1), "AMI (QRS↑)", CrimsonAlert, 6f)
            drawSceneLabel(tm, "Retardo Despolarização • Antídoto NaHCO₃", Offset(left + 10f, top + ch * 0.55f), OncologyViolet)
        }
        else -> {
            val r = Offset(left + cw * 0.45f, top)
            drawIonChannel(tm, r, profile.targetLabel.take(18), profile.accentColor, outcome)
        }
    }
}
