package com.example.ui.components

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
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
import com.example.data.model.DrugEntity
import com.example.data.model.TargetCellType
import com.example.ui.theme.AmberEnzyme
import com.example.ui.theme.BioEmerald
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.NeuralIndigo
import com.example.ui.theme.OncologyViolet

data class ImmunologicalOutcomeInfo(
    val effectorCell: String,
    val immunePathway: String,
    val finalResolution: String,
    val isPathogenOrTumorClearance: Boolean
)

fun resolveImmunologicalOutcome(
    cellType: TargetCellType,
    drug: DrugEntity?
): ImmunologicalOutcomeInfo {
    val text = "${drug?.name.orEmpty()} ${drug?.drugClass.orEmpty()} ${drug?.molecularTarget.orEmpty()}".lowercase()
    return when (cellType) {
        TargetCellType.BACTERIA -> ImmunologicalOutcomeInfo(
            effectorCell = if ("tb" in text || "micól" in text || "pretomanid" in text || "rifamp" in text || "isoniaz" in text) {
                "Macrófago Alveolar (M1) + Linfócito Th1"
            } else {
                "Neutrófilo PMN + Complemento C3b/C5b-9 (MAC)"
            },
            immunePathway = "Opsonização IgG/C3b -> Fagossomo + Burst Oxidativo (ROS/NO•)",
            finalResolution = "Lise da parede bacteriana, fagocitose completa dos restos bacilares e resolução da infecção.",
            isPathogenOrTumorClearance = true
        )

        TargetCellType.VIRUS -> ImmunologicalOutcomeInfo(
            effectorCell = "Linfócito T CD8⁺ Citotóxico + Célula NK + IgG/IgA",
            immunePathway = "Anticorpos neutralizantes + IFN-α/β + Perforina/Granzima B",
            finalResolution = "Bloqueio de novos vírions, apoptose de células infectadas e depuração viral sistêmica.",
            isPathogenOrTumorClearance = true
        )

        TargetCellType.FUNGO -> ImmunologicalOutcomeInfo(
            effectorCell = "Neutrófilo (NETose) + Macrófago (Dectina-1)",
            immunePathway = "Exposição de β-glucana -> Armadilhas Extracelulares (NETs) + ROS",
            finalResolution = "Fragmentação da parede/membrana fúngica e erradicação por fagocitose e MPO.",
            isPathogenOrTumorClearance = true
        )

        TargetCellType.PROTOZOARIO -> ImmunologicalOutcomeInfo(
            effectorCell = "Macrófago Ativado por IFN-γ (Via Th1)",
            immunePathway = "Estresse oxidativo (H₂O₂/NO•) + Fagocitose esplênica/hepática",
            finalResolution = "Colapso de formas parasitárias (trofozoítos/hipnozoítos) e controle inflamatório.",
            isPathogenOrTumorClearance = true
        )

        TargetCellType.HELMINTO -> ImmunologicalOutcomeInfo(
            effectorCell = "Eosinófilo + Mastócito (Resposta Th2 / IgE)",
            immunePathway = "Ligação IgE-FcεRI -> Degranulação de MBP e ECP (IL-4/IL-5/IL-13)",
            finalResolution = "Paralisia neuromuscular do helminto, dano cuticular eosinofílico e expulsão luminal.",
            isPathogenOrTumorClearance = true
        )

        TargetCellType.CELULA_TUMORAL -> when {
            "car-t" in text || "biespecíf" in text || "blinatumomab" in text || "teclistamab" in text -> ImmunologicalOutcomeInfo(
                effectorCell = "Linfócito T CD8⁺ / CAR-T Citotóxico",
                immunePathway = "Sinapse Imunológica Direta -> Perforina + Granzima B + IFN-γ",
                finalResolution = "Citólise tumoral seletiva, corpos apoptóticos removidos por macrófagos e memória imune.",
                isPathogenOrTumorClearance = true
            )
            "pd-1" in text || "ctla-4" in text || "nivolum" in text || "pembroliz" in text || "ipilimum" in text -> ImmunologicalOutcomeInfo(
                effectorCell = "Linfócitos T Infiltrantes de Tumor (TILs CD8⁺)",
                immunePathway = "Bloqueio de Checkpoint -> Reativação TCR e Morte Tumoral Imunogênica",
                finalResolution = "Quebra da evasão tumoral, eliminação por T CD8⁺ e vigilância imunológica duradoura.",
                isPathogenOrTumorClearance = true
            )
            else -> ImmunologicalOutcomeInfo(
                effectorCell = "Célula NK (ADCC) + Macrófago (Eferocitose)",
                immunePathway = "Parada de sinal oncogênico/apoptose + Exposição de Fosfatidilserina (DAMP)",
                finalResolution = "Apoptose tumoral em G1/mitose e remoção limpa por macrófagos teciduais sem necrose.",
                isPathogenOrTumorClearance = true
            )
        }

        TargetCellType.NEURONIO -> ImmunologicalOutcomeInfo(
            effectorCell = "Micróglia M2 (Resolutiva) + Astrócitos",
            immunePathway = "Redução de IL-1β/TNF-α neuroinflamatórios & Estabilização GABA/Sináptica",
            finalResolution = "Homeostase neuroimune restaurada, neuroproteção sináptica e cessação da excitotoxicidade.",
            isPathogenOrTumorClearance = false
        )

        TargetCellType.CARDIOMIOCITO -> ImmunologicalOutcomeInfo(
            effectorCell = "Macrófago Cardíaco Residente + Treg",
            immunePathway = "Estabilização iônica (Ca²⁺/Na⁺) -> Redução de ROS e infiltrado inflamatório",
            finalResolution = "Preservação do sarcômero, menor estresse miocárdico e função contrátil em equilíbrio.",
            isPathogenOrTumorClearance = false
        )

        TargetCellType.NEFRON -> ImmunologicalOutcomeInfo(
            effectorCell = "Treg Renal + Macrófago Anti-inflamatório",
            immunePathway = "Modulação de NF-κB/TGF-β tubular -> Redução de fibrose e citocinas renais",
            finalResolution = "Preservação da barreira glomerular, clearance tubular seguro e homeostase hidroeletrolítica.",
            isPathogenOrTumorClearance = false
        )

        TargetCellType.HEPATOCITO -> ImmunologicalOutcomeInfo(
            effectorCell = "Célula de Kupffer (Tolerogênica) + Sistema GSH",
            immunePathway = "Conjugação polar (UGT/GST) -> Neutralização de metabólitos reativos (NAPQI/ROS)",
            finalResolution = "Detoxificação hepática concluída, ausência de lesão imune por haptenos e fluxo biliar estável.",
            isPathogenOrTumorClearance = false
        )

        TargetCellType.ENTEROCITO -> ImmunologicalOutcomeInfo(
            effectorCell = "IgA Secretora (sIgA) + Células T Reguladoras da Lâmina Própria",
            immunePathway = "Tolerância mucosa (IL-10/TGF-β) & Preservação das Tight Junctions",
            finalResolution = "Barreira epitelial íntegra, absorção fisiológica segura e equilíbrio com a microbiota.",
            isPathogenOrTumorClearance = false
        )

        TargetCellType.EPITELIO_BRONQUICO -> ImmunologicalOutcomeInfo(
            effectorCell = "Macrófago Alveolar + Regulação Th2/Eosinofílica",
            immunePathway = "Bloqueio de NF-κB/IL-5/Leucotrienos -> Restauração do batimento ciliar",
            finalResolution = "Desinflamação das vias aéreas, depuração mucociliar eficaz e troca gasosa preservada.",
            isPathogenOrTumorClearance = false
        )

        TargetCellType.CELULA_BETA_PANCREATICA -> ImmunologicalOutcomeInfo(
            effectorCell = "Macrófago Residente de Ilhota + Células Treg",
            immunePathway = "Secreção fisiológica de Insulina + Redução de estresse oxidativo de ilhotas",
            finalResolution = "Homeostase glicêmica restaurada com preservação da massa funcional de células β.",
            isPathogenOrTumorClearance = false
        )

        TargetCellType.CELULA_ALFA_PANCREATICA -> ImmunologicalOutcomeInfo(
            effectorCell = "Sinalização Parácrina Insulina/Somatostatina + Treg",
            immunePathway = "Freio SSTR2/Amilina sobre glucagon -> Redução de glicotoxicidade inflamatória",
            finalResolution = "Supressão do excesso de glucagon pós-prandial e redução da produção hepática de glicose.",
            isPathogenOrTumorClearance = false
        )

        TargetCellType.CELULA_GAMA_PANCREATICA -> ImmunologicalOutcomeInfo(
            effectorCell = "Eixo Neuroimune Vagal (Reflexo Colinérgico Anti-inflamatório)",
            immunePathway = "Modulação SSTR2/M3 do Polipeptídeo Pancreático (PP) & Equilíbrio Entérico",
            finalResolution = "Regulação da motilidade gastrointestinal, secreção exócrina e apetite modulada.",
            isPathogenOrTumorClearance = false
        )

        TargetCellType.ENDOTELIO_VASCULAR -> ImmunologicalOutcomeInfo(
            effectorCell = "Endotélio Produtor de NO + Glicocálix Vascular",
            immunePathway = "↑ NO / ↓ VCAM-1 / ↓ Adesão Monocitária -> Vasodilatação laminar protetora",
            finalResolution = "Pressão arterial controlada, endotélio não-trombogênico e remodelamento vascular atenuado.",
            isPathogenOrTumorClearance = false
        )

        TargetCellType.PLAQUETA -> ImmunologicalOutcomeInfo(
            effectorCell = "Homeostase Vascular (PGI2 Endotelial > TXA2)",
            immunePathway = "Bloqueio TXA2 / P2Y12 / GPIIb-IIIa -> ↓ Agregados Plaquetários-Leucocitários",
            finalResolution = "Prevenção eficaz de trombose arterial com redução de microinflamação plaquetária.",
            isPathogenOrTumorClearance = false
        )

        TargetCellType.CELULA_IMUNE_MASTOCITO -> ImmunologicalOutcomeInfo(
            effectorCell = if ("rituxim" in text || "cd20" in text) {
                "Célula NK (ADCC) + Complemento C1q (CDC)"
            } else {
                "Mastócito Estabilizado + Linfócito T Regulado"
            },
            immunePathway = if ("rituxim" in text) {
                "Depleção dirigida de clones B CD20⁺ patogênicos via FcγRIIIa/C1q"
            } else {
                "Bloqueio de H1 / CysLT1 / NFAT -> Queda de histamina, leucotrienos e IL-2"
            },
            finalResolution = if ("rituxim" in text) {
                "Depleção de linfócitos B autorreativos ou neoplásicos com remissão imune."
            } else {
                "Controle da cascata alérgica ou autoimune sem dano tecidual colateral."
            },
            isPathogenOrTumorClearance = "rituxim" in text
        )

        TargetCellType.CELULA_PARIETAL_GASTRICA -> ImmunologicalOutcomeInfo(
            effectorCell = "Mucosa Gástrica Protetora (Muco/HCO₃⁻ + IgA)",
            immunePathway = "Bloqueio ácido (H⁺/K⁺-ATPase ou H2) -> Cicatrização epitelial & ↓ infiltrado neutrofílico",
            finalResolution = "Elevação do pH gástrico permitindo regeneração mucosa e erradicação de H. pylori.",
            isPathogenOrTumorClearance = false
        )

        TargetCellType.MUSCULO_LISO_BRONQUICO -> ImmunologicalOutcomeInfo(
            effectorCell = "Epitélio-Músculo Brônquico Relaxado + Mucociliar",
            immunePathway = "↑ AMPc (β2) ou bloqueio M3 -> Menor broncoconstrição e menor secreção mucosa",
            finalResolution = "Fluxo aéreo restaurado, redução da resistência de vias aéreas e melhora ventilatória.",
            isPathogenOrTumorClearance = false
        )

        TargetCellType.ADIPOCITO_MUSCULO -> ImmunologicalOutcomeInfo(
            effectorCell = "Macrófago Tecidual M2 (Adiponectina ↑)",
            immunePathway = "PPAR-γ/β3 -> Polarização M2 no tecido adiposo + ↓ TNF-α/IL-6 metabólicos",
            finalResolution = "Menor inflamação metabólica, melhor sensibilidade à insulina e captação via GLUT4.",
            isPathogenOrTumorClearance = false
        )

        TargetCellType.OSSO_OSTEOCLASTO -> ImmunologicalOutcomeInfo(
            effectorCell = "Osteoblasto Protetor + Eixo OPG > RANKL",
            immunePathway = "Bloqueio de RANKL ou FPPS -> Redução da reabsorção osteoclástica inflamatória",
            finalResolution = "Balanço positivo de remodelação óssea e prevenção de fraturas por fragilidade.",
            isPathogenOrTumorClearance = false
        )

        TargetCellType.TIREOCITO -> ImmunologicalOutcomeInfo(
            effectorCell = "Folículo Tireoidiano em Homeostase (Regulação Treg)",
            immunePathway = "Normalização da organificação TPO ou reposição T4/T3 -> Equilíbrio do eixo TSH",
            finalResolution = "Estado eutireoidiano estável sem hiperestimulação autoimune do folículo.",
            isPathogenOrTumorClearance = false
        )

        TargetCellType.UROTELIO_PROSTATA -> ImmunologicalOutcomeInfo(
            effectorCell = "Estroma Prostático Relaxado + Barreira Urotelial",
            immunePathway = "Bloqueio α1A/5α-redutase -> Redução da congestão estromal e estase urinária",
            finalResolution = "Esvaziamento vesical completo reduzindo risco de ITU e hiperplasia sintomática.",
            isPathogenOrTumorClearance = false
        )

        TargetCellType.CELULA_HIPOFISARIA -> ImmunologicalOutcomeInfo(
            effectorCell = "Eixo Hipotálamo-Hipófise + Células Foliculoestreladas",
            immunePathway = "Estabilização D2/GnRH/V2 -> ↓ citocinas hipofisárias e feedback neuroendócrino",
            finalResolution = "Eixo hormonal (prolactina, LH/FSH ou ADH) normalizado sem hiperplasia ou adenoma ativo.",
            isPathogenOrTumorClearance = false
        )

        TargetCellType.CELULA_PARATIREOIDE -> ImmunologicalOutcomeInfo(
            effectorCell = "Microambiente Paratireoidiano + Eixo Cálcio-Vitamina D",
            immunePathway = "Modulação CaSR/VDR -> Supressão do PTH e redução de reabsorção osteo-inflamatória",
            finalResolution = "Calcemia e fosfatemia estabilizadas com preservação óssea e vascular.",
            isPathogenOrTumorClearance = false
        )

        TargetCellType.CELULA_ADRENOCORTICAL -> ImmunologicalOutcomeInfo(
            effectorCell = "Eixo HPA + Macrófagos Adrenais Moduladores",
            immunePathway = "Equilíbrio mineralocorticoide/cortisol/catecolaminas -> Modulação imune sistêmica",
            finalResolution = "Estabilidade hemodinâmica e eletrolítica restaurando tônus neuro-imuno-endócrino.",
            isPathogenOrTumorClearance = false
        )

        TargetCellType.CELULA_ACINAR_EXOCRINA -> ImmunologicalOutcomeInfo(
            effectorCell = "Epitélio Secretor Exócrino + IgA Secretora (sIgA)",
            immunePathway = "Hidratação ductal CFTR/AQP5 + enzimas exócrinas -> Lavagem mucosa anti-inflamatória",
            finalResolution = "Fluxo salivar, lacrimal, sudoríparo e pancreático exócrino restaurado sem estase.",
            isPathogenOrTumorClearance = false
        )

        TargetCellType.CELULA_ESPLENICA_TIMOCITO -> ImmunologicalOutcomeInfo(
            effectorCell = if ("fostamat" in text || "syk" in text) {
                "Macrófago Esplênico Regulado (Bloqueio FcγR-SYK)"
            } else {
                "Timócito & Linfócito T Tolerogênico (NFAT Inibido)"
            },
            immunePathway = if ("fostamat" in text || "syk" in text) {
                "Inibição SYK na polpa vermelha -> Interrupção da fagocitose esplênica de plaquetas"
            } else {
                "Complexo FKBP12-Calcineurina -> Bloqueio seletivo de IL-2 e expansão alorreativa T"
            },
            finalResolution = if ("fostamat" in text || "syk" in text) {
                "Plaquetas preservadas na circulação sistêmica com redução de autoanticorpos patogênicos."
            } else {
                "Prevenção eficaz de rejeição imune com preservação da viabilidade do enxerto."
            },
            isPathogenOrTumorClearance = false
        )

        TargetCellType.CELULA_GONADAL -> ImmunologicalOutcomeInfo(
            effectorCell = "Microambiente Gonadal & Imunovigilância Hormonal",
            immunePathway = "Bloqueio CYP19A1/CYP17A1/ERα -> Supressão de sinais proliferativos hormônio-dependentes",
            finalResolution = "Priva clones tumorais estrogênio/androgênio-dependentes com regressão tecidual.",
            isPathogenOrTumorClearance = "anastroz" in text || "abirater" in text || "tamoxif" in text
        )
    }
}

internal fun DrawScope.drawImmunologicalOutcomeOverlay(
    cellType: TargetCellType,
    outcome: ImmunologicalOutcomeInfo,
    immuneProgress: Float,
    w: Float,
    h: Float,
    minD: Float,
    tm: TextMeasurer
) {
    if (immuneProgress <= 0.02f) return

    val p = immuneProgress.coerceIn(0f, 1f)
    val accent = if (outcome.isPathogenOrTumorClearance) BioEmerald else ElectricCyan

    if (outcome.isPathogenOrTumorClearance) {
        // Immune effector cell (Macrophage / CD8+ / Eosinophil / Neutrophil) approaching from top-right
        val immuneStartX = w * 0.90f
        val immuneEndX = w * 0.78f
        val ix = immuneStartX + (immuneEndX - immuneStartX) * p
        val iy = h * 0.30f
        val ir = minD * 0.13f

        // Phagocyte / Lymphocyte aura
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(accent.copy(alpha = 0.40f * p), Color.Transparent),
                center = Offset(ix, iy),
                radius = ir * 2.1f
            ),
            radius = ir * 2.1f,
            center = Offset(ix, iy)
        )

        // Lobed / amoeboid immune cell body
        val effectorPath = Path().apply {
            moveTo(ix - ir, iy)
            cubicTo(ix - ir * 1.15f, iy - ir * 0.75f, ix - ir * 0.1f, iy - ir * 1.15f, ix + ir * 0.65f, iy - ir * 0.8f)
            cubicTo(ix + ir * 1.2f, iy - ir * 0.2f, ix + ir * 1.0f, iy + ir * 0.95f, ix + ir * 0.1f, iy + ir * 0.95f)
            cubicTo(ix - ir * 0.75f, iy + ir * 1.05f, ix - ir * 1.25f, iy + ir * 0.35f, ix - ir, iy)
            close()
        }
        drawPath(effectorPath, accent.copy(alpha = 0.28f * p))
        drawPath(effectorPath, accent.copy(alpha = 0.95f * p), style = Stroke(2.8f, join = StrokeJoin.Round))
        // Multi-lobed nucleus inside effector cell
        drawCircle(NeuralIndigo.copy(alpha = 0.85f * p), ir * 0.28f, Offset(ix + ir * 0.15f, iy - ir * 0.10f))
        drawCircle(NeuralIndigo.copy(alpha = 0.85f * p), ir * 0.22f, Offset(ix - ir * 0.18f, iy + ir * 0.20f))

        // Opsonizing Y-antibodies (IgG / IgE) docking onto the cleared target
        val antibodyOffsets = listOf(
            Offset(w * 0.64f, h * 0.35f),
            Offset(w * 0.68f, h * 0.46f)
        )
        antibodyOffsets.forEach { ab ->
            val abX = ab.x + (1f - p) * 28f
            val abY = ab.y - (1f - p) * 22f
            drawYAntibody(abX, abY, AmberEnzyme.copy(alpha = p))
        }

        // Lysis / Clearance ring around the target cell center when finishing
        val targetCenter = Offset(w * 0.55f, h * 0.53f)
        drawCircle(
            color = accent.copy(alpha = 0.75f * p),
            radius = minD * (0.28f + 0.08f * p),
            center = targetCenter,
            style = Stroke(2.4f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f)))
        )

        // Apoptotic / lysed clearance vesicles drifting toward immune cell
        if (p > 0.4f) {
            val fragP = (p - 0.4f) / 0.6f
            drawCircle(CrimsonAlert.copy(alpha = 0.85f * fragP), 5f, Offset(w * (0.58f + 0.12f * fragP), h * (0.48f - 0.12f * fragP)))
            drawCircle(AmberEnzyme.copy(alpha = 0.85f * fragP), 4f, Offset(w * (0.62f + 0.10f * fragP), h * (0.54f - 0.15f * fragP)))
        }

        drawText(
            textMeasurer = tm,
            text = outcome.effectorCell.substringBefore("+").trim(),
            topLeft = Offset((ix - ir * 1.1f).coerceAtLeast(8f), (iy - ir - 16f).coerceAtLeast(22f)),
            style = TextStyle(color = accent, fontSize = 9.sp, fontWeight = FontWeight.Bold)
        )
    } else {
        // Protective / Anti-inflammatory Immunological Homeostasis Shield
        val shieldCenter = Offset(w * 0.82f, h * 0.30f)
        val shieldR = minD * 0.12f
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(accent.copy(alpha = 0.35f * p), Color.Transparent),
                center = shieldCenter,
                radius = shieldR * 2.2f
            ),
            radius = shieldR * 2.2f,
            center = shieldCenter
        )
        // Medical Shield Icon
        val shield = Path().apply {
            moveTo(shieldCenter.x, shieldCenter.y - shieldR)
            lineTo(shieldCenter.x + shieldR * 0.85f, shieldCenter.y - shieldR * 0.55f)
            cubicTo(
                shieldCenter.x + shieldR * 0.85f, shieldCenter.y + shieldR * 0.30f,
                shieldCenter.x + shieldR * 0.25f, shieldCenter.y + shieldR * 0.85f,
                shieldCenter.x, shieldCenter.y + shieldR
            )
            cubicTo(
                shieldCenter.x - shieldR * 0.25f, shieldCenter.y + shieldR * 0.85f,
                shieldCenter.x - shieldR * 0.85f, shieldCenter.y + shieldR * 0.30f,
                shieldCenter.x - shieldR * 0.85f, shieldCenter.y - shieldR * 0.55f
            )
            close()
        }
        drawPath(shield, accent.copy(alpha = 0.26f * p))
        drawPath(shield, accent.copy(alpha = 0.95f * p), style = Stroke(2.6f, join = StrokeJoin.Round))
        // Checkmark inside shield
        drawLine(
            Color.White.copy(alpha = p),
            Offset(shieldCenter.x - shieldR * 0.32f, shieldCenter.y + 2f),
            Offset(shieldCenter.x - shieldR * 0.05f, shieldCenter.y + shieldR * 0.30f),
            strokeWidth = 2.6f,
            cap = StrokeCap.Round
        )
        drawLine(
            Color.White.copy(alpha = p),
            Offset(shieldCenter.x - shieldR * 0.05f, shieldCenter.y + shieldR * 0.30f),
            Offset(shieldCenter.x + shieldR * 0.38f, shieldCenter.y - shieldR * 0.24f),
            strokeWidth = 2.6f,
            cap = StrokeCap.Round
        )

        // Calming homeostasis wave encircling host cell
        drawCircle(
            color = accent.copy(alpha = 0.55f * p),
            radius = minD * (0.31f + 0.04f * p),
            center = Offset(w * 0.54f, h * 0.52f),
            style = Stroke(2.2f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f)))
        )

        drawText(
            textMeasurer = tm,
            text = "Homeostase Imune",
            topLeft = Offset((shieldCenter.x - shieldR * 1.4f).coerceAtLeast(8f), (shieldCenter.y - shieldR - 16f).coerceAtLeast(22f)),
            style = TextStyle(color = accent, fontSize = 9.sp, fontWeight = FontWeight.Bold)
        )
    }

    // Completed Badge top-right when animation finishes
    if (p >= 0.95f) {
        val badgeText = if (outcome.isPathogenOrTumorClearance) {
            "CLEARANCE IMUNE OK"
        } else {
            "RESOLUÇÃO IMUNE OK"
        }
        val measured = tm.measure(
            text = badgeText,
            style = TextStyle(color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
        )
        val bx = (w - measured.size.width - 22f).coerceAtLeast(8f)
        drawRoundRect(
            color = accent.copy(alpha = 0.88f),
            topLeft = Offset(bx, 6f),
            size = Size(measured.size.width + 14f, measured.size.height + 6f),
            cornerRadius = CornerRadius(6f, 6f)
        )
        drawText(
            textLayoutResult = measured,
            topLeft = Offset(bx + 7f, 9f)
        )
    }
}

private fun DrawScope.drawYAntibody(x: Float, y: Float, color: Color) {
    drawLine(color, Offset(x, y + 7f), Offset(x, y), strokeWidth = 2.4f, cap = StrokeCap.Round)
    drawLine(color, Offset(x, y), Offset(x - 6f, y - 6f), strokeWidth = 2.4f, cap = StrokeCap.Round)
    drawLine(color, Offset(x, y), Offset(x + 6f, y - 6f), strokeWidth = 2.4f, cap = StrokeCap.Round)
}
