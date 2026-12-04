package com.example.ui.components

import androidx.compose.ui.geometry.CornerRadius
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

internal fun DrawScope.drawExclusiveNeuronScene(
    profile: MechanismVisualProfile,
    w: Float,
    h: Float,
    progress: Float,
    outcome: Float,
    tm: TextMeasurer
) {
    val s1 = (progress / 0.34f).coerceIn(0f, 1f)
    val s2 = ((progress - 0.30f) / 0.42f).coerceIn(0f, 1f)
    val preCenter = Offset(w * 0.42f, h * 0.34f)
    val postY = h * 0.61f

    when (profile.drugId) {
        "levodopa" -> {
            // 1. LAT1 transporter on BBB/presynaptic rim -> 2. AADC converts L-DOPA to DA -> 3. VMAT2 release & D1/D2 binding
            val lat1 = Offset(w * 0.28f, h * 0.30f)
            val aadc = Offset(w * 0.41f, h * 0.30f)
            val vmat = Offset(w * 0.48f, h * 0.43f)
            val d1 = Offset(w * 0.45f, postY)
            val d2 = Offset(w * 0.67f, postY)

            drawTransporterGate(tm, lat1, "LAT1 (BHE)", ElectricCyan)
            drawEnzymePocket(tm, aadc, "AADC (PLP)", AmberEnzyme)
            drawTransporterGate(tm, vmat, "VMAT2", BioEmerald)
            drawReceptorCup(tm, d1, "Receptor D1", NeuralIndigo, BioEmerald, outcome, "Gs → ↑AMPc")
            drawReceptorCup(tm, d2, "Receptor D2", ElectricCyan, BioEmerald, outcome, "Gi → Motor")

            // L-DOPA enters LAT1 -> AADC -> becomes glowing Dopamine vesicles -> docks D1 & D2
            val ldopaPos = lerpOffset(Offset(w * 0.16f, h * 0.30f), aadc, s1)
            if (s2 < 0.2f) drawLigandOrb(tm, ldopaPos, "L-DOPA", ElectricCyan, 6f)
            if (s2 > 0.05f) {
                val daMid = lerpOffset(aadc, vmat, (s2 * 1.4f).coerceIn(0f, 1f))
                drawLigandOrb(tm, daMid, "DA", BioEmerald, 6f)
            }
            val cleftProgress = ((progress - 0.50f) / 0.45f).coerceIn(0f, 1f)
            if (cleftProgress > 0f) {
                drawLigandOrb(tm, lerpOffset(vmat, Offset(d1.x, d1.y - 11f), cleftProgress), "DA", BioEmerald, 6.2f)
                drawLigandOrb(tm, lerpOffset(vmat, Offset(d2.x, d2.y - 11f), cleftProgress), "DA", BioEmerald, 6.2f)
            }
        }

        "selegilina" -> {
            val mito = Offset(w * 0.36f, h * 0.28f)
            val maob = Offset(w * 0.47f, h * 0.33f)
            val d1 = Offset(w * 0.46f, postY)
            val d2 = Offset(w * 0.67f, postY)
            drawOval(AmberEnzyme.copy(alpha = 0.22f), Offset(mito.x - 24f, mito.y - 12f), Size(48f, 24f))
            drawEnzymePocket(tm, maob, "MAO-B (FAD)", AmberEnzyme, locked = true, progress = progress)
            drawReceptorCup(tm, d1, "D1", NeuralIndigo, BioEmerald, outcome, "↑DA Sináptica")
            drawReceptorCup(tm, d2, "D2", ElectricCyan, BioEmerald, outcome, "Prolongada")
            drawLigandOrb(tm, lerpOffset(Offset(w * 0.20f, h * 0.34f), maob, s1), "Propargil", CrimsonAlert, 5.5f)
            if (s2 > 0.2f) {
                drawSceneLabel(tm, "Isômero L (Metab. Anfetamínico)", Offset(w * 0.20f, h * 0.19f), AmberEnzyme)
                drawLigandOrb(tm, lerpOffset(Offset(w * 0.48f, h * 0.46f), Offset(d1.x, d1.y - 10f), s2), "DA", BioEmerald, 6f)
                drawLigandOrb(tm, lerpOffset(Offset(w * 0.54f, h * 0.46f), Offset(d2.x, d2.y - 10f), s2), "DA", BioEmerald, 6f)
            }
        }

        "rasagilina" -> {
            val maob = Offset(w * 0.43f, h * 0.31f)
            val d1 = Offset(w * 0.46f, postY)
            val d2 = Offset(w * 0.67f, postY)
            drawEnzymePocket(tm, maob, "MAO-B (Covalente)", AmberEnzyme, locked = true, progress = progress)
            drawCircle(BioEmerald.copy(alpha = 0.26f + 0.35f * outcome), 14f, Offset(w * 0.30f, h * 0.31f))
            drawSceneLabel(tm, "Bcl-2 / BDNF+", Offset(w * 0.22f, h * 0.22f), BioEmerald)
            drawReceptorCup(tm, d1, "D1", ElectricCyan, BioEmerald, outcome, "Sem Anfetamina")
            drawReceptorCup(tm, d2, "D2", NeuralIndigo, BioEmerald, outcome, "Tônus Estável")
            drawLigandOrb(tm, lerpOffset(Offset(w * 0.18f, h * 0.31f), maob, s1), "Aminoindano", ElectricCyan, 5.5f)
            if (s2 > 0.15f) {
                drawLigandOrb(tm, lerpOffset(Offset(w * 0.48f, h * 0.46f), Offset(d1.x, d1.y - 10f), s2), "DA", BioEmerald, 6f)
                drawLigandOrb(tm, lerpOffset(Offset(w * 0.55f, h * 0.46f), Offset(d2.x, d2.y - 10f), s2), "DA", BioEmerald, 6f)
            }
        }

        "pramipexol", "ropinirol", "rotigotina", "bromocriptina", "apomorfina" -> {
            val rLeft = Offset(w * 0.43f, postY)
            val rMid = Offset(w * 0.57f, postY)
            val rRight = Offset(w * 0.72f, postY)
            val labelSet = when (profile.drugId) {
                "pramipexol" -> Triple("D3 (Alta Afin.)", "D2 (Gi)", "Sem AADC Pré")
                "ropinirol" -> Triple("D2 (Gi)", "D3 Estriatal", "Não-Ergot")
                "rotigotina" -> Triple("D1 (Gs)", "D2/D3 (24h)", "D4/D5 Tônico")
                "bromocriptina" -> Triple("D2 Estriado", "D2 Hipófise", "↓ Prolactina")
                else -> Triple("D1 Resgate", "D2 (5-15m)", "Fim do OFF")
            }
            // Dimmed degenerating presynaptic neuron shows why direct agonists bypass L-DOPA
            drawSceneLabel(tm, "Pré-sinapse degenerada (Bypass)", Offset(w * 0.28f, h * 0.26f), Color.Gray)
            drawReceptorCup(tm, rLeft, labelSet.first, ElectricCyan, BioEmerald, s2, "Ativo")
            drawReceptorCup(tm, rMid, labelSet.second, NeuralIndigo, BioEmerald, s2, labelSet.third)
            if (profile.drugId == "rotigotina") {
                drawReceptorCup(tm, rRight, "D5/D4", AmberEnzyme, BioEmerald, outcome, "24h Contínuo")
                drawLine(BioEmerald.copy(alpha = 0.6f), Offset(w * 0.22f, h * 0.43f), Offset(rMid.x, rMid.y - 14f), strokeWidth = 3f)
            }
            val startPt = Offset(w * 0.24f, h * 0.44f)
            drawLigandOrb(tm, lerpOffset(startPt, Offset(rLeft.x, rLeft.y - 10f), progress), profile.drugId.take(5).uppercase(), BioEmerald, 6.2f)
            drawLigandOrb(tm, lerpOffset(startPt, Offset(rMid.x, rMid.y - 10f), progress), "", ElectricCyan, 5.8f)
        }

        "zuranolona" -> {
            val synGaba = Offset(w * 0.45f, postY)
            val extGaba = Offset(w * 0.70f, postY)
            drawPentamerRing(synGaba, 19f, ElectricCyan, BioEmerald, outcome)
            drawPentamerRing(extGaba, 19f, OncologyViolet, BioEmerald, outcome)
            drawSceneLabel(tm, "GABA-A Sináptico (γ2)", Offset(synGaba.x - 42f, synGaba.y - 38f), ElectricCyan)
            drawSceneLabel(tm, "Extrassináptico (δ)", Offset(extGaba.x - 36f, extGaba.y - 38f), OncologyViolet)
            drawLigandOrb(tm, lerpOffset(Offset(w * 0.24f, h * 0.46f), synGaba, s1), "ZUR", AmberEnzyme, 6f)
            drawLigandOrb(tm, lerpOffset(Offset(w * 0.24f, h * 0.46f), extGaba, s1), "ZUR", AmberEnzyme, 6f)
            if (s2 > 0.1f) {
                for (i in 0..2) {
                    val cy = postY + 12f + 26f * ((s2 + i * 0.25f) % 1f)
                    drawCircle(ElectricCyan, 4f, Offset(synGaba.x + (i - 1) * 8f, cy))
                    drawCircle(BioEmerald, 4f, Offset(extGaba.x + (i - 1) * 8f, cy))
                }
                drawSceneLabel(tm, "Influxo Cl⁻ Fásico + Tônico (ΔVm -12mV)", Offset(w * 0.34f, h * 0.78f), BioEmerald)
            }
        }

        "clonazepam", "diazepam" -> {
            val gaba = Offset(w * 0.55f, postY)
            drawPentamerRing(gaba, 23f, ElectricCyan, AmberEnzyme, outcome)
            drawSceneLabel(tm, "GABA-A (Bolso α/γ2 BZD)", Offset(gaba.x - 48f, gaba.y - 40f), ElectricCyan)
            val drugTag = if (profile.drugId == "clonazepam") "CLZ" else "DZP→Nordiaz."
            drawLigandOrb(tm, lerpOffset(Offset(w * 0.24f, h * 0.46f), Offset(gaba.x - 14f, gaba.y - 14f), s1), drugTag, AmberEnzyme, 6f)
            if (s2 > 0.1f) {
                for (i in 0..3) {
                    drawCircle(ElectricCyan, 4.2f, Offset(gaba.x + (i - 1.5f) * 7f, postY + 14f + 22f * ((s2 + i * 0.2f) % 1f)))
                }
                val note = if (profile.drugId == "clonazepam") "↑ Frequência Cl⁻ (Anti-Crise)" else "Status Epiléptico (t½ ~100h)"
                drawSceneLabel(tm, note, Offset(gaba.x - 52f, h * 0.78f), BioEmerald)
            }
        }

        "flumazenil" -> {
            val gaba = Offset(w * 0.54f, postY)
            drawPentamerRing(gaba, 22f, ElectricCyan, BioEmerald, 1f - outcome * 0.65f)
            drawSceneLabel(tm, "GABA-A (Sítio BZD)", Offset(gaba.x - 42f, gaba.y - 40f), ElectricCyan)
            // Ejects orange BZD ligand off receptor pocket
            val ejectedBzd = lerpOffset(Offset(gaba.x + 12f, gaba.y - 14f), Offset(gaba.x + 76f, h * 0.42f), s2)
            drawLigandOrb(tm, ejectedBzd, "BZD Expulso", AmberEnzyme, 6f)
            drawLigandOrb(tm, lerpOffset(Offset(w * 0.24f, h * 0.46f), Offset(gaba.x - 12f, gaba.y - 12f), s1), "FLUMAZENIL", BioEmerald, 6.2f)
            drawSceneLabel(tm, "Cl⁻ Normalizado • Despertar", Offset(w * 0.38f, h * 0.78f), BioEmerald)
        }

        "baclofeno" -> {
            val gabaBPre = Offset(w * 0.45f, h * 0.45f)
            val girkPost = Offset(w * 0.62f, postY)
            drawReceptorCup(tm, gabaBPre, "GABA-B Pré (Gi)", NeuralIndigo, BioEmerald, s2, "↓ Ca²⁺ / ↓ Glu")
            drawIonChannel(tm, girkPost, "GIRK K⁺ Pós", BioEmerald, outcome)
            drawLigandOrb(tm, lerpOffset(Offset(w * 0.22f, h * 0.46f), Offset(gabaBPre.x, gabaBPre.y - 10f), s1), "BAC", BioEmerald, 6f)
            if (s2 > 0.2f) {
                drawLigandOrb(tm, lerpOffset(girkPost, Offset(girkPost.x, girkPost.y - 28f), s2), "K⁺ Out", BioEmerald, 5f)
            }
        }

        "gabapentina" -> {
            val lat1 = Offset(w * 0.30f, h * 0.34f)
            val cavAlpha2 = Offset(w * 0.48f, h * 0.45f)
            val gluPost = Offset(w * 0.62f, postY)
            drawTransporterGate(tm, lat1, "LAT1", ElectricCyan)
            drawIonChannel(tm, cavAlpha2, "Cav α2δ", AmberEnzyme, openAmount = 1f - s2, blocked = s2 > 0.35f)
            drawReceptorCup(tm, gluPost, "AMPA/NMDA (Sem Glu)", Color.Gray, Color.Gray, 0f)
            drawLigandOrb(tm, lerpOffset(Offset(w * 0.16f, h * 0.34f), cavAlpha2, s1), "GBP", ElectricCyan, 6f)
            drawSceneLabel(tm, "Vesículas Glutamato Retidas", Offset(w * 0.30f, h * 0.22f), AmberEnzyme)
        }

        "donepezila", "rivastigmina", "galantamina" -> {
            val ache = Offset(w * 0.50f, h * 0.47f)
            val m1 = Offset(w * 0.44f, postY)
            val nachr = Offset(w * 0.68f, postY)
            val enzName = if (profile.drugId == "rivastigmina") "AChE + BuChE" else "AChE Sináptica"
            drawEnzymePocket(tm, ache, enzName, AmberEnzyme, locked = true, progress = progress)
            drawReceptorCup(tm, m1, "Musc. M1", ElectricCyan, BioEmerald, outcome, "↑ Sinal")
            drawIonChannel(tm, nachr, if (profile.drugId == "galantamina") "α7-nAChR+" else "nAChR", BioEmerald, outcome)
            drawLigandOrb(tm, lerpOffset(Offset(w * 0.24f, h * 0.47f), ache, s1), profile.drugId.take(4).uppercase(), AmberEnzyme, 6f)
            if (s2 > 0.15f) {
                drawLigandOrb(tm, lerpOffset(preCenter, Offset(m1.x, m1.y - 11f), s2), "ACh", BioEmerald, 5.5f)
                drawLigandOrb(tm, lerpOffset(preCenter, Offset(nachr.x, nachr.y - 11f), s2), "ACh", BioEmerald, 5.5f)
            }
        }

        "pralidoxima" -> {
            val ache = Offset(w * 0.48f, h * 0.48f)
            val m1 = Offset(w * 0.66f, postY)
            val rescued = s2 > 0.45f
            drawEnzymePocket(tm, ache, if (rescued) "AChE-Ser-OH VIVA!" else "AChE-PO(OR)₂", if (rescued) BioEmerald else CrimsonAlert, locked = !rescued, progress = progress)
            drawReceptorCup(tm, m1, "M1 / nAChR", ElectricCyan, BioEmerald, outcome, "ACh Normal")
            drawLigandOrb(tm, lerpOffset(Offset(w * 0.22f, h * 0.48f), ache, s1), "2-PAM =NOH", ElectricCyan, 6f)
            val po = lerpOffset(ache, Offset(w * 0.72f, h * 0.34f), s2)
            drawLigandOrb(tm, po, "PO(OR)₂-Oxima", AmberEnzyme, 5.8f)
        }

        "memantina", "amantadina" -> {
            val nmda = Offset(w * 0.56f, postY)
            drawIonChannel(tm, nmda, "NMDA (GluN1/2B)", OncologyViolet, openAmount = 1f - 0.65f * s2, blocked = s2 > 0.3f)
            drawLigandOrb(tm, lerpOffset(Offset(w * 0.24f, h * 0.46f), nmda, s1), if (profile.drugId == "memantina") "MEM (Plug)" else "AMANT.", ElectricCyan, 6f)
            if (profile.drugId == "amantadina" && s2 > 0.2f) {
                val d2 = Offset(w * 0.74f, postY)
                drawReceptorCup(tm, d2, "D2 (DA↑)", BioEmerald, BioEmerald, outcome)
            }
            drawSceneLabel(tm, "Ca²⁺ Excitotóxico Contido • LTP Preservado", Offset(w * 0.30f, h * 0.78f), OncologyViolet)
        }

        "sertralina" -> {
            val sert = Offset(w * 0.33f, h * 0.43f)
            val ht1a = Offset(w * 0.48f, postY)
            val ht2a = Offset(w * 0.68f, postY)
            drawTransporterGate(tm, sert, "SERT", ElectricCyan, blocked = s1 > 0.4f)
            drawReceptorCup(tm, ht1a, "5-HT1A", BioEmerald, BioEmerald, outcome, "↑ Humor")
            drawReceptorCup(tm, ht2a, "5-HT2A", NeuralIndigo, BioEmerald, outcome)
            drawLigandOrb(tm, lerpOffset(Offset(w * 0.16f, h * 0.43f), sert, s1), "SER", AmberEnzyme, 6f)
            if (s2 > 0.15f) {
                drawLigandOrb(tm, lerpOffset(preCenter, Offset(ht1a.x, ht1a.y - 11f), s2), "5-HT", BioEmerald, 5.5f)
                drawLigandOrb(tm, lerpOffset(preCenter, Offset(ht2a.x, ht2a.y - 11f), s2), "5-HT", BioEmerald, 5.5f)
            }
        }

        "tramadol" -> {
            val sert = Offset(w * 0.32f, h * 0.43f)
            val net = Offset(w * 0.48f, h * 0.45f)
            val mor = Offset(w * 0.62f, postY)
            drawTransporterGate(tm, sert, "SERT", ElectricCyan, blocked = s2 > 0.25f)
            drawTransporterGate(tm, net, "NET", AmberEnzyme, blocked = s2 > 0.25f)
            drawReceptorCup(tm, mor, "MOR (M1 2D6)", OncologyViolet, BioEmerald, outcome, "↓ Dor")
            drawLigandOrb(tm, lerpOffset(Offset(w * 0.18f, h * 0.48f), Offset(mor.x, mor.y - 10f), progress), "M1 + Tramadol", OncologyViolet, 6f)
        }

        "morfina" -> {
            val morPre = Offset(w * 0.42f, h * 0.46f)
            val morPost = Offset(w * 0.54f, postY)
            val girk = Offset(w * 0.72f, postY)
            drawReceptorCup(tm, morPre, "MOR Pré (↓Ca²⁺)", OncologyViolet, BioEmerald, s2, "↓ Subst. P")
            drawReceptorCup(tm, morPost, "MOR Pós (Gi)", OncologyViolet, BioEmerald, outcome)
            drawIonChannel(tm, girk, "GIRK K⁺ Out", BioEmerald, outcome)
            drawLigandOrb(tm, lerpOffset(Offset(w * 0.22f, h * 0.50f), Offset(morPost.x, morPost.y - 10f), s1), "MORFINA", OncologyViolet, 6.2f)
            if (s2 > 0.2f) drawLigandOrb(tm, lerpOffset(girk, Offset(girk.x, girk.y - 26f), s2), "K⁺", BioEmerald, 5f)
        }

        "naloxona" -> {
            val mor = Offset(w * 0.54f, postY)
            drawReceptorCup(tm, mor, "Receptor μ-MOR", CrimsonAlert, BioEmerald, outcome, "Ventilação ↑")
            val kickedOpioid = lerpOffset(Offset(mor.x + 10f, mor.y - 12f), Offset(w * 0.78f, h * 0.36f), s2)
            drawLigandOrb(tm, kickedOpioid, "Opioide Expulso", OncologyViolet, 5.8f)
            drawLigandOrb(tm, lerpOffset(Offset(w * 0.22f, h * 0.52f), Offset(mor.x, mor.y - 10f), s1), "NALOXONA", CrimsonAlert, 6.5f)
        }

        "carbamazepina", "fenitoina" -> {
            val nav = Offset(w * 0.56f, postY)
            drawIonChannel(tm, nav, if (profile.drugId == "carbamazepina") "Nav1.1/1.2 (Inat.)" else "Nav (Ordem 0)", AmberEnzyme, openAmount = 1f - s2, blocked = s2 > 0.3f)
            drawLigandOrb(tm, lerpOffset(Offset(w * 0.24f, h * 0.50f), nav, s1), if (profile.drugId == "carbamazepina") "CBZ" else "FEN", AmberEnzyme, 6f)
            drawSceneLabel(tm, "Influxo Na⁺ & Trem de Picos Silenciados", Offset(w * 0.30f, h * 0.78f), CrimsonAlert)
        }

        "interferona_beta" -> {
            val ifnar = Offset(w * 0.45f, postY)
            drawReceptorCup(tm, ifnar, "IFNAR1/2 (JAK-STAT)", ElectricCyan, BioEmerald, outcome, "↓ MMP-9 / VLA-4")
            drawLine(BioEmerald, Offset(w * 0.26f, h * 0.50f), Offset(w * 0.84f, h * 0.50f), strokeWidth = 5f, cap = StrokeCap.Round)
            drawLigandOrb(tm, lerpOffset(Offset(w * 0.22f, h * 0.44f), Offset(ifnar.x, ifnar.y - 10f), s1), "IFN-β", ElectricCyan, 6.2f)
            drawSceneLabel(tm, "Barreira Hematoencefálica Selada", Offset(w * 0.34f, h * 0.42f), BioEmerald)
        }

        "acetato_glatiramer" -> {
            val mhc = Offset(w * 0.42f, h * 0.44f)
            val treg = Offset(w * 0.65f, postY)
            drawReceptorCup(tm, mhc, "MHC-II (APC)", NeuralIndigo, BioEmerald, s2, "Th1 → Th2/Treg")
            drawCircle(BioEmerald.copy(alpha = 0.28f + 0.4f * outcome), 18f, treg)
            drawSceneLabel(tm, "Treg + BDNF (Mielina Protegida)", Offset(treg.x - 56f, treg.y + 24f), BioEmerald)
            drawLigandOrb(tm, lerpOffset(Offset(w * 0.20f, h * 0.44f), Offset(mhc.x, mhc.y - 10f), s1), "Copaxone", BioEmerald, 6f)
        }

        else -> {
            val r = Offset(w * 0.54f, postY)
            drawReceptorCup(tm, r, profile.targetLabel.take(18), profile.accentColor, BioEmerald, outcome, profile.reactantLabel.take(18))
            drawLigandOrb(tm, lerpOffset(Offset(w * 0.24f, h * 0.48f), Offset(r.x, r.y - 10f), s1), profile.drugId.take(6).uppercase(), profile.accentColor, 6f)
        }
    }
}
