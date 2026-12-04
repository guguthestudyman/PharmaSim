package com.example.ui.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextMeasurer
import com.example.ui.theme.AmberEnzyme
import com.example.ui.theme.BioEmerald
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.OncologyViolet
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

internal fun DrawScope.drawMicrobeMechanismOverlay(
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

    when (profile.drugId) {
        "pretomanid", "delamanid" -> {
            val ddn = Offset(cx + minD * 0.14f, cy - minD * 0.04f)
            val cytC = Offset(cx - minD * 0.12f, cy + minD * 0.12f)
            val orbName = if (profile.drugId == "delamanid") "DLM" else "PA-824"
            val targetName = if (profile.drugId == "delamanid") "Metoximicolato" else "Citocromo c"
            drawEnzymePocket(tm, ddn, "Ddn (F420H₂)", AmberEnzyme)
            drawEnzymePocket(tm, cytC, targetName, CrimsonAlert, locked = true, progress = progress)
            drawLigandOrb(tm, lerpOffset(Offset(cx - minD * 0.32f, cy - minD * 0.12f), ddn, s1), orbName, BioEmerald, 5.8f)
            if (s2 > 0.15f) {
                for (i in 0..4) {
                    val a = (i * 72.0 + progress * 120.0) * PI / 180.0
                    drawCircle(CrimsonAlert, 4.5f, Offset(ddn.x + 28f * s2 * cos(a).toFloat(), ddn.y + 24f * s2 * sin(a).toFloat()))
                }
                drawLigandOrb(tm, lerpOffset(ddn, cytC, s2), "NO• Letal", CrimsonAlert, 5.5f)
            }
        }

        "bedaquilina" -> {
            val atpRotor = Offset(w * 0.24f + w * 0.64f * 0.72f, h * 0.29f + h * 0.44f - 22f)
            drawEnzymePocket(tm, atpRotor, "F₀F₁ ATP Sint. (c)", ElectricCyan, locked = true, progress = progress)
            drawLigandOrb(tm, lerpOffset(Offset(cx - minD * 0.30f, cy), atpRotor, s1), "BDQ", BioEmerald, 6f)
            if (s2 > 0.2f) {
                drawSceneLabel(tm, "H⁺ Bloqueado • ATP ↓ 99%", Offset(atpRotor.x - 54f, atpRotor.y - 30f), CrimsonAlert)
            }
        }

        "linezolida" -> {
            val sub50 = Offset(cx + minD * 0.12f, cy - 6f)
            drawEnzymePocket(tm, sub50, "50S Sítio P (23S)", AmberEnzyme, locked = true, progress = progress)
            drawLigandOrb(tm, lerpOffset(Offset(cx - minD * 0.28f, cy), sub50, s1), "LZD", AmberEnzyme, 6f)
            if (s2 > 0.2f) {
                drawSceneLabel(tm, "Sem Complexo 70S-fMet", Offset(sub50.x - 48f, sub50.y + 24f), CrimsonAlert)
            }
        }

        "isoniazida", "etionamida", "tioacetazona" -> {
            val actPos = Offset(cx - minD * 0.14f, cy - minD * 0.04f)
            val targetPos = Offset(cx + minD * 0.16f, cy - minD * 0.10f)
            val actLabel = if (profile.drugId == "isoniazida") "KatG" else "EthA"
            val enzLabel = if (profile.drugId == "tioacetazona") "MmaA2" else "InhA-NAD"
            drawEnzymePocket(tm, actPos, actLabel, AmberEnzyme)
            drawEnzymePocket(tm, targetPos, enzLabel, BioEmerald, locked = true, progress = progress)
            drawLigandOrb(tm, lerpOffset(Offset(cx - minD * 0.32f, cy), actPos, s1), profile.drugId.take(3).uppercase(), ElectricCyan, 5.6f)
            if (s2 > 0.15f) drawLigandOrb(tm, lerpOffset(actPos, targetPos, s2), "Aduto", AmberEnzyme, 5.6f)
        }

        "pirazinamida", "morfazinamida" -> {
            val pnca = Offset(cx + minD * 0.14f, cy)
            drawEnzymePocket(tm, pnca, "PncA → POA⁻", CrimsonAlert)
            drawLigandOrb(tm, lerpOffset(Offset(cx - minD * 0.28f, cy), pnca, s1), profile.drugId.take(3).uppercase(), AmberEnzyme, 5.6f)
            if (s2 > 0.2f) {
                drawSceneLabel(tm, "H⁺ Acidose • RpsA Travada", Offset(cx - 46f, cy + 26f), CrimsonAlert)
            }
        }

        "etambutol" -> {
            val emb = Offset(cx, cy - minD * 0.20f)
            drawEnzymePocket(tm, emb, "EmbA/B/C Arab.", ElectricCyan, locked = true, progress = progress)
            drawLigandOrb(tm, lerpOffset(Offset(cx - minD * 0.28f, cy - minD * 0.20f), emb, s1), "EMB", BioEmerald, 5.8f)
        }

        "rifampicina", "rifabutina", "rifapentina" -> {
            val rnap = Offset(cx - minD * 0.08f, cy)
            val tag = when (profile.drugId) {
                "rifabutina" -> "rpoB (Baixo CYP)"
                "rifapentina" -> "rpoB (Longa t½)"
                else -> "rpoB RNAP"
            }
            drawEnzymePocket(tm, rnap, tag, AmberEnzyme, locked = true, progress = progress)
            drawLigandOrb(tm, lerpOffset(Offset(cx - minD * 0.30f, cy), rnap, s1), profile.drugId.take(4).uppercase(), AmberEnzyme, 5.8f)
            drawSceneLabel(tm, "mRNA Bloqueado (2-3 nt)", Offset(rnap.x - 36f, rnap.y + 22f), CrimsonAlert)
        }

        "amoxicilina", "ceftriaxona", "meropenem" -> {
            val porin = Offset(cx - minD * 0.16f, cy - minD * 0.22f)
            val pbp = Offset(cx - minD * 0.24f, cy)
            val pbpTag = when (profile.drugId) {
                "ceftriaxona" -> "PBP1a/2/3 (SNC)"
                "meropenem" -> "PBP2/3 Anti-ESBL"
                else -> "PBP-Ser-OH"
            }
            if (profile.drugId == "meropenem") drawTransporterGate(tm, porin, "OmpF", ElectricCyan)
            drawEnzymePocket(tm, pbp, pbpTag, BioEmerald, locked = true, progress = progress)
            drawLigandOrb(tm, lerpOffset(Offset(cx - minD * 0.40f, cy - 16f), pbp, s1), profile.drugId.take(4).uppercase(), ElectricCyan, 5.8f)
        }

        "ofloxacino", "levofloxacino", "moxifloxacino", "gatifloxacino", "ciprofloxacino" -> {
            val gyrA = Offset(cx - minD * 0.08f, cy - 6f)
            val topo = Offset(cx + minD * 0.16f, cy + 8f)
            drawEnzymePocket(tm, gyrA, "GyrA-DNA", OncologyViolet, locked = true, progress = progress)
            if (profile.drugId != "ofloxacino") {
                drawEnzymePocket(tm, topo, "Topo IV", CrimsonAlert, locked = true, progress = progress)
            }
            drawLigandOrb(tm, lerpOffset(Offset(cx - minD * 0.30f, cy), gyrA, s1), profile.drugId.take(4).uppercase(), ElectricCyan, 5.8f)
        }

        "estreptomicina", "kanamicina", "doxiciclina", "azitromicina", "capreomicina", "viomicina" -> {
            val is30S = profile.drugId in setOf("estreptomicina", "kanamicina", "doxiciclina")
            val subPos = Offset(cx + minD * 0.16f, cy)
            val subTag = when (profile.drugId) {
                "estreptomicina" -> "30S S12 (Erro)"
                "kanamicina" -> "30S 16S rRNA"
                "doxiciclina" -> "30S Sítio A (tRNA)"
                "azitromicina" -> "50S Túnel A2058"
                "capreomicina" -> "Ponte 70S (TlyA)"
                else -> "70S Transloc. EF-G"
            }
            drawEnzymePocket(tm, subPos, subTag, if (is30S) BioEmerald else OncologyViolet, locked = true, progress = progress)
            drawLigandOrb(tm, lerpOffset(Offset(cx - minD * 0.24f, cy), subPos, s1), profile.drugId.take(4).uppercase(), AmberEnzyme, 5.8f)
        }

        "cicloserina", "terizidona" -> {
            val alr = Offset(cx + minD * 0.14f, cy - 8f)
            drawEnzymePocket(tm, alr, if (profile.drugId == "terizidona") "Ddl (Dual Cyc)" else "Alr & Ddl", AmberEnzyme, locked = true, progress = progress)
            drawLigandOrb(tm, lerpOffset(Offset(cx - minD * 0.24f, cy), alr, s1), "D-Ala Mimic", AmberEnzyme, 5.5f)
        }

        "pas" -> {
            val dhfr = Offset(cx + minD * 0.14f, cy)
            drawEnzymePocket(tm, dhfr, "DHPS / DHFR", OncologyViolet, locked = true, progress = progress)
            drawLigandOrb(tm, lerpOffset(Offset(cx - minD * 0.24f, cy), dhfr, s1), "PAS (PABA)", AmberEnzyme, 5.5f)
        }

        "clofazimina" -> {
            val ndh = Offset(cx + minD * 0.18f, cy)
            drawEnzymePocket(tm, ndh, "NDH-2 Redox", CrimsonAlert)
            drawLigandOrb(tm, lerpOffset(Offset(cx - minD * 0.22f, cy), ndh, s1), "CLF → ROS", CrimsonAlert, 6f)
        }

        "fluconazol", "cetoconazol" -> {
            val cyp51 = Offset(cx + minD * 0.08f, cy)
            val tag = if (profile.drugId == "cetoconazol") "Fe-CYP51 (Hifa)" else "Fe²⁺ CYP51"
            drawEnzymePocket(tm, cyp51, tag, AmberEnzyme, locked = true, progress = progress)
            drawLigandOrb(tm, lerpOffset(Offset(cx - minD * 0.28f, cy), cyp51, s1), profile.drugId.take(4).uppercase(), ElectricCyan, 6f)
        }

        "anfotericina_b" -> {
            val porePos = Offset(cx - minD * 0.22f, cy)
            drawIonChannel(tm, porePos, "Poro Ergosterol", CrimsonAlert, outcome)
            drawLigandOrb(tm, lerpOffset(Offset(cx - minD * 0.42f, cy), porePos, s1), "AmB 8x", CrimsonAlert, 5.8f)
            if (s2 > 0.15f) {
                drawLigandOrb(tm, lerpOffset(porePos, Offset(porePos.x - 36f, porePos.y - 16f), s2), "K⁺ Out", AmberEnzyme, 5f)
            }
        }

        "caspofungina" -> {
            val fks1 = Offset(cx, cy - minD * 0.22f)
            drawEnzymePocket(tm, fks1, "Fks1 β-Glucana", BioEmerald, locked = true, progress = progress)
            drawLigandOrb(tm, lerpOffset(Offset(cx - minD * 0.28f, fks1.y), fks1, s1), "CASPO.", BioEmerald, 5.8f)
        }

        "aciclovir", "valaciclovir" -> {
            val tk = Offset(cx - 24f, cy - 16f)
            val pol = Offset(cx + 22f, cy)
            drawEnzymePocket(tm, tk, if (profile.drugId == "valaciclovir") "PEPT1 → TK" else "TK Viral", ElectricCyan)
            drawEnzymePocket(tm, pol, "DNA Pol (ACV-TP)", CrimsonAlert, locked = true, progress = progress)
            drawLigandOrb(tm, lerpOffset(tk, pol, s2.coerceAtLeast(s1 * 0.4f)), "ACV-TP", ElectricCyan, 5.8f)
        }

        "oseltamivir" -> {
            val na = Offset(cx, cy + minD * 0.24f)
            drawEnzymePocket(tm, na, "Neuraminidase", AmberEnzyme, locked = true, progress = progress)
            drawLigandOrb(tm, lerpOffset(Offset(cx - 46f, na.y), na, s1), "Oseltam.", BioEmerald, 5.8f)
            drawSceneLabel(tm, "Retido no Ác. Siálico", Offset(cx - 42f, na.y + 18f), AmberEnzyme)
        }

        "dolutegravir" -> {
            val mg = Offset(cx, cy)
            drawEnzymePocket(tm, mg, "Integrase (2x Mg²⁺)", OncologyViolet, locked = true, progress = progress)
            drawLigandOrb(tm, lerpOffset(Offset(cx - 48f, cy), mg, s1), "DTG (Quela Mg)", BioEmerald, 6f)
        }

        "primaquina" -> {
            val mito = Offset(cx + 32f, cy + 14f)
            drawEnzymePocket(tm, mito, "5-OH → H₂O₂", CrimsonAlert)
            drawLigandOrb(tm, lerpOffset(Offset(cx - 44f, cy), mito, s1), "PQ (CYP2D6)", AmberEnzyme, 6f)
        }

        "albendazol" -> {
            val tub = Offset(w * 0.42f, h * 0.44f)
            drawEnzymePocket(tm, tub, "β-Tubulina (ATP ↓)", AmberEnzyme, locked = true, progress = progress)
            drawLigandOrb(tm, lerpOffset(Offset(w * 0.22f, h * 0.44f), tub, s1), "ABZ-SO", BioEmerald, 5.8f)
        }

        "subsalicilato_bismuto" -> {
            val urease = Offset(cx, cy - 8f)
            drawEnzymePocket(tm, urease, "Urease H. pylori (Bi³⁺)", AmberEnzyme, locked = true, progress = progress)
            drawLigandOrb(tm, lerpOffset(Offset(cx - minD * 0.30f, cy - 12f), urease, s1), "Bi³⁺", AmberEnzyme, 6f)
        }

        "vancomicina" -> {
            val dala = Offset(cx - minD * 0.16f, cy - 6f)
            drawEnzymePocket(tm, dala, "D-Ala-D-Ala (5H)", OncologyViolet, locked = true, progress = progress)
            drawLigandOrb(tm, lerpOffset(Offset(cx - minD * 0.36f, cy), dala, s1), "VANCO", OncologyViolet, 6f)
        }

        "fidaxomicina" -> {
            val rnap = Offset(cx, cy)
            drawEnzymePocket(tm, rnap, "RNAP C. difficile", BioEmerald, locked = true, progress = progress)
            drawLigandOrb(tm, lerpOffset(Offset(cx - minD * 0.32f, cy), rnap, s1), "FIDAXO", BioEmerald, 6f)
        }

        "penicilina_g" -> {
            val pbp = Offset(cx, cy)
            drawEnzymePocket(tm, pbp, "PBP Treponema", ElectricCyan, locked = true, progress = progress)
            drawLigandOrb(tm, lerpOffset(Offset(cx - minD * 0.30f, cy), pbp, s1), "PEN-G", ElectricCyan, 5.8f)
        }

        "piperacilina_tazobactam" -> {
            val bLac = Offset(cx - minD * 0.14f, cy - 10f)
            val pbp3 = Offset(cx + minD * 0.16f, cy + 4f)
            drawEnzymePocket(tm, bLac, "Tazo ─┤ β-Lactamase", AmberEnzyme, locked = true, progress = progress)
            drawEnzymePocket(tm, pbp3, "PBP3 P. aerug.", CrimsonAlert, locked = true, progress = s2)
            drawLigandOrb(tm, lerpOffset(Offset(cx - minD * 0.34f, cy - 12f), pbp3, progress), "PIP+TAZ", CrimsonAlert, 5.8f)
        }

        "metronidazol", "nitazoxanida" -> {
            val pfor = Offset(cx, cy + minD * 0.05f)
            val tag = if (profile.drugId == "metronidazol") "PFOR → R-NO₂•⁻" else "PFOR (TPP)"
            drawEnzymePocket(tm, pfor, tag, CrimsonAlert, locked = profile.drugId == "nitazoxanida", progress = progress)
            drawLigandOrb(tm, lerpOffset(Offset(cx - minD * 0.28f, cy), pfor, s1), profile.drugId.take(5).uppercase(), AmberEnzyme, 6f)
            if (s2 > 0.25f) drawSceneLabel(tm, "Colapso Trofozoíto Giardia", Offset(cx - 46f, cy + minD * 0.24f), BioEmerald)
        }

        "cloroquina", "artemeter" -> {
            val vac = Offset(cx + 12f, cy)
            val tag = if (profile.drugId == "cloroquina") "Hemozoína Bloq." else "Fe²⁺-Heme + PfATP6"
            drawEnzymePocket(tm, vac, tag, CrimsonAlert, locked = true, progress = progress)
            drawLigandOrb(tm, lerpOffset(Offset(cx - minD * 0.30f, cy), vac, s1), profile.drugId.take(5).uppercase(), ElectricCyan, 6f)
        }

        "benznidazol", "pirimetamina" -> {
            val enz = Offset(cx - 10f, cy)
            val tag = if (profile.drugId == "benznidazol") "NTR-I (kDNA)" else "DHFR (2000x)"
            drawEnzymePocket(tm, enz, tag, OncologyViolet, locked = true, progress = progress)
            drawLigandOrb(tm, lerpOffset(Offset(cx - minD * 0.30f, cy), enz, s1), profile.drugId.take(5).uppercase(), AmberEnzyme, 6f)
        }

        "terbinafina" -> {
            val sq = Offset(cx, cy)
            drawEnzymePocket(tm, sq, "Esqualeno Epox.", AmberEnzyme, locked = true, progress = progress)
            drawLigandOrb(tm, lerpOffset(Offset(cx - minD * 0.30f, cy), sq, s1), "TERBIN.", AmberEnzyme, 6f)
        }

        "nirmatrelvir", "sofosbuvir" -> {
            val enz = Offset(cx, cy)
            val tag = if (profile.drugId == "nirmatrelvir") "Mpro Cys145" else "NS5B RdRp (HCV)"
            drawEnzymePocket(tm, enz, tag, ElectricCyan, locked = true, progress = progress)
            drawLigandOrb(tm, lerpOffset(Offset(cx - 46f, cy), enz, s1), profile.drugId.take(5).uppercase(), BioEmerald, 6f)
        }

        "ivermectina" -> {
            val glucl = Offset(w * 0.24f, h * 0.54f)
            drawIonChannel(tm, glucl, "GluCl (Cl⁻ In)", ElectricCyan, openAmount = progress)
            drawLigandOrb(tm, lerpOffset(Offset(w * 0.14f, h * 0.36f), glucl, s1), "IVERMEC.", ElectricCyan, 5.8f)
        }

        "praziquantel" -> {
            val ca = Offset(cx, cy - minD * 0.14f)
            drawIonChannel(tm, ca, "Ca²⁺ Tegumento", CrimsonAlert, openAmount = progress)
            drawLigandOrb(tm, lerpOffset(Offset(cx - minD * 0.28f, ca.y - 14f), ca, s1), "PRAZIQ.", CrimsonAlert, 5.8f)
        }

        else -> {
            drawEnzymePocket(tm, Offset(cx, cy), profile.targetLabel.take(18), profile.accentColor, locked = true, progress = progress)
        }
    }
}
