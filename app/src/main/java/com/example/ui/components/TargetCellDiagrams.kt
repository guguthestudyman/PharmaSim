package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.sp
import com.example.data.model.TargetCellType
import com.example.ui.theme.AmberEnzyme
import com.example.ui.theme.BioEmerald
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.NeuralIndigo
import com.example.ui.theme.OncologyViolet
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

@Composable
fun TargetCellDiagramCanvas(
    cellType: TargetCellType,
    drugName: String,
    progressProvider: () -> Float,
    mechanismProfile: MechanismVisualProfile = resolveMechanismVisualProfile(null),
    molecularFormula: String = "",
    biochemSteps: List<String> = emptyList(),
    bacteriaSubtype: BacteriaSubtype = BacteriaSubtype.MICOBACTERIA,
    protozoaSubtype: ProtozoaSubtype = ProtozoaSubtype.GIARDIA_LAMBLIA,
    fungusSubtype: FungusSubtype = FungusSubtype.LEVEDURA,
    virusSubtype: VirusSubtype = VirusSubtype.INFLUENZA_CORONAVIRUS,
    helminthSubtype: HelminthSubtype = HelminthSubtype.NEMATODEO,
    onStageSelected: (Int) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val tm = rememberTextMeasurer(cacheSize = 32)
    val dashTrack = androidx.compose.runtime.remember { PathEffect.dashPathEffect(floatArrayOf(8f, 6f)) }
    val headerText = androidx.compose.runtime.remember(drugName, molecularFormula) {
        if (molecularFormula.isNotBlank()) "Fármaco: $drugName • $molecularFormula" else "Fármaco: $drugName"
    }

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectTapGestures { tapOffset ->
                    val w = size.width.toFloat()
                    val h = size.height.toFloat()
                    val nodeX = w * 0.08f
                    val nodeYs = listOf(h * 0.28f, h * 0.50f, h * 0.72f)
                    val bestIdx = nodeYs.indices.minByOrNull { idx ->
                        hypot(tapOffset.x - nodeX, tapOffset.y - nodeYs[idx])
                    }
                    if (bestIdx != null) {
                        val dist = hypot(tapOffset.x - nodeX, tapOffset.y - nodeYs[bestIdx])
                        if (dist <= minOf(w, h) * 0.22f) {
                            onStageSelected(bestIdx)
                        }
                    }
                }
            }
    ) {
        val clampedProgress = progressProvider().coerceIn(0f, 1f)
        val outcome = ((clampedProgress - 0.68f) / 0.32f).coerceIn(0f, 1f)
        val w = size.width
        val h = size.height
        val minD = minOf(w, h)

        when (cellType) {
            TargetCellType.CELULA_BETA_PANCREATICA -> drawBetaPancreaticaLayout(mechanismProfile, w, h, minD, clampedProgress, outcome, tm)
            TargetCellType.CELULA_ALFA_PANCREATICA -> drawAlfaPancreaticaLayout(mechanismProfile, w, h, minD, clampedProgress, outcome, tm)
            TargetCellType.CELULA_GAMA_PANCREATICA -> drawGamaPancreaticaLayout(mechanismProfile, w, h, minD, clampedProgress, outcome, tm)
            TargetCellType.CELULA_HIPOFISARIA -> drawHipofisariaLayout(mechanismProfile, w, h, minD, clampedProgress, outcome, tm)
            TargetCellType.CELULA_PARATIREOIDE -> drawParatireoideLayout(mechanismProfile, w, h, minD, clampedProgress, outcome, tm)
            TargetCellType.CELULA_ADRENOCORTICAL -> drawAdrenocorticalLayout(mechanismProfile, w, h, minD, clampedProgress, outcome, tm)
            TargetCellType.CELULA_ACINAR_EXOCRINA -> drawAcinarExocrinaLayout(mechanismProfile, w, h, minD, clampedProgress, outcome, tm)
            TargetCellType.CELULA_ESPLENICA_TIMOCITO -> drawEsplenicaTimocitoLayout(mechanismProfile, w, h, minD, clampedProgress, outcome, tm)
            TargetCellType.CELULA_GONADAL -> drawGonadalLayout(mechanismProfile, w, h, minD, clampedProgress, outcome, tm)
            TargetCellType.NEURONIO -> drawNeuronioLayout(mechanismProfile, w, h, minD, clampedProgress, outcome, tm)
            TargetCellType.CARDIOMIOCITO -> drawCardiomiocitoLayout(mechanismProfile, w, h, minD, clampedProgress, outcome, tm)
            TargetCellType.ENDOTELIO_VASCULAR -> drawEndotelioVascularLayout(mechanismProfile, w, h, minD, clampedProgress, outcome, tm)
            TargetCellType.PLAQUETA -> drawPlaquetaLayout(mechanismProfile, w, h, minD, clampedProgress, outcome, tm)
            TargetCellType.CELULA_IMUNE_MASTOCITO -> drawCelulaImuneLayout(mechanismProfile, w, h, minD, clampedProgress, outcome, tm)
            TargetCellType.CELULA_PARIETAL_GASTRICA -> drawParietalGastricaLayout(mechanismProfile, w, h, minD, clampedProgress, outcome, tm)
            TargetCellType.HEPATOCITO -> drawMiniHepatocyteLayout(mechanismProfile, w, h, minD, clampedProgress, outcome, tm)
            TargetCellType.ENTEROCITO -> drawEnterocitoLayout(mechanismProfile, w, h, minD, clampedProgress, outcome, tm)
            TargetCellType.NEFRON -> drawNefronLayout(mechanismProfile, w, h, minD, clampedProgress, outcome, tm)
            TargetCellType.EPITELIO_BRONQUICO -> drawEpitelioBronquicoLayout(mechanismProfile, w, h, minD, clampedProgress, outcome, tm)
            TargetCellType.MUSCULO_LISO_BRONQUICO -> drawMusculoLisoBronquicoLayout(mechanismProfile, w, h, minD, clampedProgress, outcome, tm)
            TargetCellType.ADIPOCITO_MUSCULO -> drawAdipocitoMusculoLayout(mechanismProfile, w, h, minD, clampedProgress, outcome, tm)
            TargetCellType.OSSO_OSTEOCLASTO -> drawOssoOsteoclastoLayout(mechanismProfile, w, h, minD, clampedProgress, outcome, tm)
            TargetCellType.TIREOCITO -> drawTireocitoLayout(mechanismProfile, w, h, minD, clampedProgress, outcome, tm)
            TargetCellType.UROTELIO_PROSTATA -> drawUrotelioProstataLayout(mechanismProfile, w, h, minD, clampedProgress, outcome, tm)
            TargetCellType.CELULA_TUMORAL -> drawTumorLayout(mechanismProfile, w, h, minD, clampedProgress, outcome, tm)
            TargetCellType.BACTERIA -> drawBacteriaBySubtype(bacteriaSubtype, mechanismProfile, w, h, minD, clampedProgress, outcome, tm)
            TargetCellType.PROTOZOARIO -> when (protozoaSubtype) {
                ProtozoaSubtype.GIARDIA_LAMBLIA -> drawProtozoaGiardia(mechanismProfile, w, h, minD, clampedProgress, outcome, tm)
                ProtozoaSubtype.LEISHMANIA_TRYPANOSOMA,
                ProtozoaSubtype.TOXOPLASMA_GONDII -> drawProtozoaKinetoplastOrApicoplast(protozoaSubtype, mechanismProfile, w, h, minD, clampedProgress, outcome, tm)
                ProtozoaSubtype.PLASMODIUM_FALCIPARUM -> drawProtozoarioLayout(mechanismProfile, w, h, minD, clampedProgress, outcome, tm)
            }
            TargetCellType.FUNGO -> drawFungoBySubtype(fungusSubtype, mechanismProfile, w, h, minD, clampedProgress, outcome, tm)
            TargetCellType.VIRUS -> {
                drawVirusLayout(mechanismProfile, w, h, minD, clampedProgress, outcome, tm)
                drawCellLabel(tm, "Tipo: ${virusSubtype.displayName}", Offset(w * 0.24f, h * 0.16f), ElectricCyan)
            }
            TargetCellType.HELMINTO -> if (helminthSubtype == HelminthSubtype.PLATELMINTO) {
                drawHelmintoPlatelminto(mechanismProfile, w, h, minD, clampedProgress, outcome, tm)
            } else {
                drawRealisticHelminto(mechanismProfile, w, h, minD, clampedProgress, outcome, tm)
            }
        }

        // Left-rail 3-stage trajectory (leaves the entire cell interior clean for drug-specific receptor interactions)
        val railX = w * 0.08f
        val step1Pos = Offset(railX, h * 0.28f)
        val step2Pos = Offset(railX, h * 0.50f)
        val step3Pos = Offset(railX, h * 0.72f)
        val activeStage = when {
            clampedProgress < 0.34f -> 0
            clampedProgress < 0.68f -> 1
            else -> 2
        }

        drawLine(
            color = ElectricCyan.copy(alpha = 0.28f),
            start = step1Pos,
            end = step3Pos,
            strokeWidth = 3f,
            pathEffect = dashTrack
        )
        drawLine(
            color = if (outcome > 0.7f) BioEmerald else mechanismProfile.accentColor,
            start = step1Pos,
            end = Offset(railX, h * (0.28f + 0.44f * clampedProgress)),
            strokeWidth = 3.6f,
            cap = StrokeCap.Round
        )

        listOf(step1Pos, step2Pos, step3Pos).forEachIndexed { idx, pos ->
            val nodeColor = when (idx) {
                0 -> ElectricCyan
                1 -> AmberEnzyme
                else -> BioEmerald
            }
            val isReached = clampedProgress >= idx * 0.34f
            val isActive = idx == activeStage
            drawCircle(
                color = nodeColor.copy(alpha = if (isActive) 0.48f else if (isReached) 0.28f else 0.12f),
                radius = if (isActive) 13f else 9f,
                center = pos
            )
            drawCircle(
                color = if (isReached) nodeColor else nodeColor.copy(alpha = 0.4f),
                radius = 5f,
                center = pos
            )
            drawCellLabel(
                tm,
                if (idx == 2 && clampedProgress >= 0.96f) "3 ✓" else "${idx + 1}",
                Offset(pos.x + 12f, pos.y - 7f),
                nodeColor
            )
        }

        val hitY = h * (0.28f + 0.44f * clampedProgress)
        val particleAccent = if (clampedProgress >= 0.96f) BioEmerald else mechanismProfile.accentColor
        drawCircle(color = particleAccent.copy(alpha = 0.45f), radius = minD * 0.036f, center = Offset(railX, hitY))
        drawCircle(color = Color.White, radius = minD * 0.015f, center = Offset(railX, hitY))

        drawCellLabel(tm, headerText, Offset(14f, 10f), ElectricCyan)

        if (biochemSteps.isNotEmpty()) {
            val currentStepText = biochemSteps[activeStage.coerceAtMost(biochemSteps.lastIndex)]
            val compactStep = if (currentStepText.length > 54) {
                currentStepText.take(51) + "..."
            } else {
                currentStepText
            }
            val stageColor = when (activeStage) {
                0 -> ElectricCyan
                1 -> AmberEnzyme
                else -> BioEmerald
            }
            val prefix = if (clampedProgress >= 0.96f) "✓ Desfecho: " else "Etapa ${activeStage + 1}/3: "
            drawCellLabel(
                tm,
                "$prefix$compactStep",
                Offset(14f, h - 22f),
                stageColor
            )
        }
    }
}

private fun DrawScope.drawCellLabel(
    tm: TextMeasurer,
    text: String,
    pos: Offset,
    color: Color
) {
    drawText(
        textMeasurer = tm,
        text = text,
        topLeft = Offset(
            pos.x.coerceIn(8f, (size.width - 120f).coerceAtLeast(8f)),
            pos.y.coerceIn(6f, (size.height - 18f).coerceAtLeast(6f))
        ),
        style = TextStyle(color = color, fontSize = 9.5.sp, fontWeight = FontWeight.Bold)
    )
}

// 1. VÍRUS: Bloqueio das espículas/neuraminidase + quebra do RNA/DNA viral
private fun DrawScope.drawVirusLayout(
    profile: MechanismVisualProfile,
    w: Float,
    h: Float,
    minD: Float,
    progress: Float,
    outcome: Float,
    tm: TextMeasurer
) {
    val cx = w * 0.56f
    val cy = h * 0.52f
    val r = minD * 0.27f
    drawCircle(color = OncologyViolet.copy(alpha = 0.16f * (1f - 0.35f * outcome)), radius = r * 1.15f, center = Offset(cx, cy))
    drawCircle(color = OncologyViolet.copy(alpha = 1f - 0.3f * outcome), radius = r * 1.15f, center = Offset(cx, cy), style = Stroke(3f))

    // Surface spikes transition from active Amber to locked BioEmerald inhibitors
    val spikeColor = if (progress > 0.5f) BioEmerald else AmberEnzyme
    for (i in 0 until 12) {
        val a = (i * 30.0) * PI / 180.0
        val sx = cx + (r * 1.15f) * cos(a).toFloat()
        val sy = cy + (r * 1.15f) * sin(a).toFloat()
        val ex = cx + (r * 1.40f) * cos(a).toFloat()
        val ey = cy + (r * 1.40f) * sin(a).toFloat()
        drawLine(spikeColor, Offset(sx, sy), Offset(ex, ey), strokeWidth = 3f)
        drawCircle(spikeColor, radius = 6f, center = Offset(ex, ey))
    }

    val hex = Path()
    for (i in 0..5) {
        val a = (i * 60.0 - 30.0) * PI / 180.0
        val px = cx + r * 0.78f * cos(a).toFloat()
        val py = cy + r * 0.78f * sin(a).toFloat()
        if (i == 0) hex.moveTo(px, py) else hex.lineTo(px, py)
    }
    hex.close()
    drawPath(hex, ElectricCyan.copy(alpha = 0.22f))
    drawPath(hex, ElectricCyan, style = Stroke(3f))

    // Viral RNA/DNA helix fragments/terminates at completion
    val wave = Path().apply {
        moveTo(cx - r * 0.45f, cy)
        cubicTo(cx - r * 0.15f, cy - 26f, cx + r * 0.15f, cy + 26f, cx + r * 0.45f * (1f - 0.35f * outcome), cy)
    }
    drawPath(
        wave,
        CrimsonAlert.copy(alpha = 1f - 0.4f * outcome),
        style = Stroke(
            width = 4f,
            cap = StrokeCap.Round,
            pathEffect = if (outcome > 0.2f) PathEffect.dashPathEffect(floatArrayOf(12f, 10f * outcome)) else null
        )
    )

    drawCellLabel(tm, profile.targetLabel, Offset(cx + r * 0.45f, cy - r * 1.35f), spikeColor)
    drawCellLabel(tm, profile.reactantLabel, Offset(cx - r * 0.85f, cy + r * 1.25f), ElectricCyan)
    drawMicrobeMechanismOverlay(profile, w, h, minD, progress, outcome, tm)
    drawOutcomeBanner(tm, profile.outcomeBanner, Offset(cx, cy), BioEmerald, outcome)
}

// 3. PROTOZOÁRIO: Explosão de ROS/H₂O₂ colapsando a mitocôndria parasitária
private fun DrawScope.drawProtozoarioLayout(
    profile: MechanismVisualProfile,
    w: Float,
    h: Float,
    minD: Float,
    progress: Float,
    outcome: Float,
    tm: TextMeasurer
) {
    val cx = w * 0.56f
    val cy = h * 0.52f
    val body = Path().apply {
        moveTo(cx - minD * 0.34f, cy)
        cubicTo(cx - minD * 0.20f, cy - minD * 0.28f, cx + minD * 0.28f, cy - minD * 0.25f, cx + minD * 0.34f, cy)
        cubicTo(cx + minD * 0.28f, cy + minD * 0.25f, cx - minD * 0.20f, cy + minD * 0.28f, cx - minD * 0.34f, cy)
        close()
    }
    drawPath(body, BioEmerald.copy(alpha = 0.16f * (1f - 0.45f * outcome)))
    drawPath(
        body,
        BioEmerald.copy(alpha = 1f - 0.3f * outcome),
        style = Stroke(3f, pathEffect = if (outcome > 0.35f) PathEffect.dashPathEffect(floatArrayOf(18f, 9f * outcome)) else null)
    )
    drawCircle(AmberEnzyme.copy(alpha = 0.32f), minD * 0.09f, Offset(cx - 26f, cy - 14f))

    // Mitochondrial ROS accumulation & collapse
    val mitoCenter = Offset(cx + 34f, cy + 16f)
    drawCircle(CrimsonAlert.copy(alpha = 0.25f + 0.55f * progress), minD * (0.08f + 0.07f * outcome), mitoCenter)
    drawCellLabel(tm, profile.targetLabel, Offset(cx - minD * 0.32f, cy - minD * 0.28f), AmberEnzyme)
    drawCellLabel(tm, profile.reactantLabel, Offset(cx - 10f, cy + minD * 0.22f), CrimsonAlert)
    drawMicrobeMechanismOverlay(profile, w, h, minD, progress, outcome, tm)
    drawOutcomeBanner(tm, profile.outcomeBanner, Offset(cx, cy), BioEmerald, outcome)
}

// 6. NEURÔNIO: Sinapse anatômica limpa + receptores e enzimas exclusivos por fármaco
private fun DrawScope.drawNeuronioLayout(
    profile: MechanismVisualProfile,
    w: Float,
    h: Float,
    minD: Float,
    progress: Float,
    outcome: Float,
    tm: TextMeasurer
) {
    val preCenter = Offset(w * 0.43f, h * 0.34f)
    drawCircle(NeuralIndigo.copy(alpha = 0.16f), minD * 0.21f, preCenter)
    drawCircle(NeuralIndigo, minD * 0.21f, preCenter, style = Stroke(3f))

    val postPath = Path().apply {
        moveTo(w * 0.24f, h * 0.65f)
        quadraticTo(w * 0.55f, h * 0.57f, w * 0.86f, h * 0.65f)
        lineTo(w * 0.86f, h * 0.87f)
        lineTo(w * 0.24f, h * 0.87f)
        close()
    }
    drawPath(postPath, ElectricCyan.copy(alpha = 0.12f + 0.14f * outcome))
    drawPath(postPath, if (outcome > 0.5f) BioEmerald else ElectricCyan, style = Stroke(3f))

    drawExclusiveNeuronScene(profile, w, h, progress, outcome, tm)
    drawOutcomeBanner(tm, profile.outcomeBanner, Offset(w * 0.55f, h * 0.47f), BioEmerald, outcome)
}

// 7. CARDIOMIÓCITO: Sarcômero limpo + receptores/canais cardíacos exclusivos por fármaco
private fun DrawScope.drawCardiomiocitoLayout(
    profile: MechanismVisualProfile,
    w: Float,
    h: Float,
    minD: Float,
    progress: Float,
    outcome: Float,
    tm: TextMeasurer
) {
    val left = w * 0.22f
    val top = h * 0.28f
    val cw = w * 0.66f
    val ch = h * 0.48f
    val borderAccent = if (outcome > 0.5f) BioEmerald else profile.accentColor
    drawRoundRect(borderAccent.copy(alpha = 0.11f), Offset(left, top), Size(cw, ch), CornerRadius(24f, 24f))
    drawRoundRect(borderAccent, Offset(left, top), Size(cw, ch), CornerRadius(24f, 24f), style = Stroke(3f))

    for (i in 1..4) {
        val zx = left + i * (cw / 5f)
        drawLine(Color.White.copy(alpha = 0.24f), Offset(zx, top + 16f), Offset(zx, top + ch - 16f), strokeWidth = 2.4f)
    }
    drawExclusiveCardioScene(profile, w, h, progress, outcome, tm)
    drawOutcomeBanner(tm, profile.outcomeBanner, Offset(left + cw * 0.5f, top + ch + 14f), BioEmerald, outcome)
}

// 8. CÉLULA TUMORAL / MEDULA: Membrana & núcleo + alvo exclusivo por fármaco
private fun DrawScope.drawTumorLayout(
    profile: MechanismVisualProfile,
    w: Float,
    h: Float,
    minD: Float,
    progress: Float,
    outcome: Float,
    tm: TextMeasurer
) {
    val cx = w * 0.56f
    val cy = h * 0.54f
    val isProliferative = profile.archetype == MechanismArchetype.TUMOR_GCSF_PROLIFERATION
    val r = minD * 0.31f * (if (isProliferative) 1f else 1f - 0.16f * outcome)
    drawCircle(OncologyViolet.copy(alpha = 0.13f * (1f - 0.35f * outcome)), r, Offset(cx, cy))
    drawCircle(
        if (isProliferative) BioEmerald else OncologyViolet.copy(alpha = 1f - 0.3f * outcome),
        r,
        Offset(cx, cy),
        style = Stroke(3f, pathEffect = if (!isProliferative && outcome > 0.3f) PathEffect.dashPathEffect(floatArrayOf(18f, 8f * outcome)) else null)
    )
    drawCircle(CrimsonAlert.copy(alpha = 0.18f), r * 0.38f, Offset(cx, cy + 12f))
    drawCircle(CrimsonAlert.copy(alpha = 0.65f), r * 0.38f, Offset(cx, cy + 12f), style = Stroke(2.2f))

    drawExclusiveTumorScene(profile, w, h, minD, progress, outcome, tm)
    drawOutcomeBanner(tm, profile.outcomeBanner, Offset(cx, cy), BioEmerald, outcome)
}

// 9. NÉFRON: Glomérulo + túbulo renal limpo + transportador/canal exclusivo por fármaco
private fun DrawScope.drawNefronLayout(
    profile: MechanismVisualProfile,
    w: Float,
    h: Float,
    minD: Float,
    progress: Float,
    outcome: Float,
    tm: TextMeasurer
) {
    val glom = Offset(w * 0.32f, h * 0.42f)
    drawCircle(CrimsonAlert.copy(alpha = 0.20f), minD * 0.13f, glom)
    drawCircle(CrimsonAlert, minD * 0.13f, glom, style = Stroke(3f))
    val tub = Path().apply {
        moveTo(glom.x + minD * 0.12f, glom.y)
        lineTo(w * 0.62f, h * 0.42f)
        lineTo(w * 0.62f, h * 0.78f)
        lineTo(w * 0.78f, h * 0.78f)
        lineTo(w * 0.78f, h * 0.36f)
    }
    drawPath(tub, Color(0xFF38BDF8).copy(alpha = 0.55f), style = Stroke(18f, cap = StrokeCap.Round))
    drawExclusiveNephronScene(profile, w, h, progress, outcome, tm)
    drawOutcomeBanner(tm, profile.outcomeBanner, Offset(w * 0.56f, h * 0.56f), BioEmerald, outcome)
}

// 10. HEPATÓCITO: Hexágono hepático limpo + reação bioquímica / antídoto exclusivo
private fun DrawScope.drawMiniHepatocyteLayout(
    profile: MechanismVisualProfile,
    w: Float,
    h: Float,
    minD: Float,
    progress: Float,
    outcome: Float,
    tm: TextMeasurer
) {
    val cx = w * 0.56f
    val cy = h * 0.52f
    val r = minD * 0.30f
    val poly = Path()
    for (i in 0..5) {
        val a = (i * 60.0) * PI / 180.0
        val px = cx + r * cos(a).toFloat()
        val py = cy + r * sin(a).toFloat()
        if (i == 0) poly.moveTo(px, py) else poly.lineTo(px, py)
    }
    poly.close()
    drawPath(poly, AmberEnzyme.copy(alpha = 0.12f))
    drawPath(poly, AmberEnzyme, style = Stroke(3f))
    drawCircle(NeuralIndigo.copy(alpha = 0.25f), r * 0.32f, Offset(cx, cy))

    drawExclusiveHepatocyteScene(profile, w, h, minD, progress, outcome, tm)
    drawOutcomeBanner(tm, profile.outcomeBanner, Offset(cx, cy + r * 0.85f), BioEmerald, outcome)
}

// 11. ENTERÓCITO: Borda em escova + núcleo + mecanismo exclusivo por fármaco
private fun DrawScope.drawEnterocitoLayout(
    profile: MechanismVisualProfile,
    w: Float,
    h: Float,
    minD: Float,
    progress: Float,
    outcome: Float,
    tm: TextMeasurer
) {
    val left = w * 0.28f
    val top = h * 0.32f
    val ew = w * 0.54f
    val eh = h * 0.46f
    for (i in 0..8) {
        val mx = left + 16f + i * ((ew - 32f) / 8f)
        drawLine(BioEmerald, Offset(mx, top), Offset(mx, top - 20f), strokeWidth = 5.5f, cap = StrokeCap.Round)
    }
    drawRoundRect(BioEmerald.copy(alpha = 0.12f + 0.10f * outcome), Offset(left, top), Size(ew, eh), CornerRadius(14f, 14f))
    drawRoundRect(BioEmerald, Offset(left, top), Size(ew, eh), CornerRadius(14f, 14f), style = Stroke(3f))
    drawCircle(NeuralIndigo.copy(alpha = 0.26f), minD * 0.08f, Offset(left + ew * 0.5f, top + eh * 0.68f))

    drawExclusiveEnterocyteScene(profile, w, h, progress, outcome, tm)
    drawOutcomeBanner(tm, profile.outcomeBanner, Offset(left + ew * 0.5f, top + eh + 14f), BioEmerald, outcome)
}

// 12. EPITÉLIO BRÔNQUICO: Cílios respiratórios + receptor exclusivo por fármaco
private fun DrawScope.drawEpitelioBronquicoLayout(
    profile: MechanismVisualProfile,
    w: Float,
    h: Float,
    minD: Float,
    progress: Float,
    outcome: Float,
    tm: TextMeasurer
) {
    val left = w * 0.25f
    val top = h * 0.34f
    val bw = w * 0.58f
    val bh = h * 0.44f
    for (i in 0..9) {
        val cx = left + 14f + i * ((bw - 28f) / 9f)
        val sway = sin(progress * 4.0 * PI + i * 0.6).toFloat() * 5f
        drawLine(if (outcome > 0.5f) BioEmerald else ElectricCyan, Offset(cx, top), Offset(cx + sway, top - 24f), strokeWidth = 3.2f, cap = StrokeCap.Round)
    }
    drawRoundRect(ElectricCyan.copy(alpha = 0.12f), Offset(left, top), Size(bw, bh), CornerRadius(16f, 16f))
    drawRoundRect(if (outcome > 0.5f) BioEmerald else ElectricCyan, Offset(left, top), Size(bw, bh), CornerRadius(16f, 16f), style = Stroke(3f))

    drawExclusiveBronchialScene(profile, w, h, progress, outcome, tm)
    drawOutcomeBanner(tm, profile.outcomeBanner, Offset(left + bw * 0.5f, top + bh + 14f), BioEmerald, outcome)
}
