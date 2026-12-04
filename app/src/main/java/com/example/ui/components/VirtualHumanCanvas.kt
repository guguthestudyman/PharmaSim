package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.sp
import com.example.data.model.DrugEntity
import com.example.data.model.VirtualOrgan
import com.example.ui.theme.AmberEnzyme
import com.example.ui.theme.BioEmerald
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.NeuralIndigo
import com.example.ui.theme.OncologyViolet
import kotlin.math.hypot

private data class OrganAtlasNode(
    val organ: VirtualOrgan,
    val anchorNx: Float,
    val anchorNy: Float,
    val isLeftCallout: Boolean,
    val calloutRelY: Float,
    val color: Color,
    val tag: String
)

private val ATLAS_NODES = listOf(
    // Coluna esquerda (7 callouts espaçados verticalmente)
    OrganAtlasNode(VirtualOrgan.CEREBRO, -0.055f, 0.082f, isLeftCallout = true, calloutRelY = 0.09f, NeuralIndigo, "Encéfalo"),
    OrganAtlasNode(VirtualOrgan.TIREOIDE, -0.035f, 0.212f, isLeftCallout = true, calloutRelY = 0.22f, Color(0xFFFB7185), "Tireoide"),
    OrganAtlasNode(VirtualOrgan.TIMO, -0.025f, 0.258f, isLeftCallout = true, calloutRelY = 0.35f, Color(0xFF2DD4BF), "Timo"),
    OrganAtlasNode(VirtualOrgan.PULMAO, -0.125f, 0.312f, isLeftCallout = true, calloutRelY = 0.48f, ElectricCyan, "Pulmões"),
    OrganAtlasNode(VirtualOrgan.FIGADO, -0.105f, 0.422f, isLeftCallout = true, calloutRelY = 0.61f, AmberEnzyme, "Fígado"),
    OrganAtlasNode(VirtualOrgan.SUPRARRENAIS, -0.105f, 0.460f, isLeftCallout = true, calloutRelY = 0.74f, AmberEnzyme, "Suprarrenais"),
    OrganAtlasNode(VirtualOrgan.MEDULA_SANGUE, -0.142f, 0.735f, isLeftCallout = true, calloutRelY = 0.87f, Color(0xFFF472B6), "Sangue/Med."),

    // Coluna direita (8 callouts espaçados verticalmente)
    OrganAtlasNode(VirtualOrgan.HIPOTALAMO_HIPOFISE, 0.005f, 0.130f, isLeftCallout = false, calloutRelY = 0.08f, Color(0xFF38BDF8), "Hipófise"),
    OrganAtlasNode(VirtualOrgan.GLANDULAS_EXOCRINAS, 0.088f, 0.156f, isLeftCallout = false, calloutRelY = 0.195f, BioEmerald, "Gl. Exócrinas"),
    OrganAtlasNode(VirtualOrgan.CORACAO, 0.042f, 0.326f, isLeftCallout = false, calloutRelY = 0.31f, CrimsonAlert, "Coração"),
    OrganAtlasNode(VirtualOrgan.BACO, 0.184f, 0.425f, isLeftCallout = false, calloutRelY = 0.425f, Color(0xFFC084FC), "Baço"),
    OrganAtlasNode(VirtualOrgan.PANCREAS_TECIDO, 0.088f, 0.472f, isLeftCallout = false, calloutRelY = 0.54f, OncologyViolet, "Pâncreas"),
    OrganAtlasNode(VirtualOrgan.RINS, 0.108f, 0.495f, isLeftCallout = false, calloutRelY = 0.655f, Color(0xFF38BDF8), "Rins"),
    OrganAtlasNode(VirtualOrgan.INTESTINO, 0.105f, 0.570f, isLeftCallout = false, calloutRelY = 0.77f, BioEmerald, "Trato GI"),
    OrganAtlasNode(VirtualOrgan.GONADAS_REPRODUTOR, 0.062f, 0.635f, isLeftCallout = false, calloutRelY = 0.885f, OncologyViolet, "Gônadas/Próst.")
)

private val ORGAN_DRAW_ORDER = listOf(
    VirtualOrgan.RINS,
    VirtualOrgan.SUPRARRENAIS,
    VirtualOrgan.MEDULA_SANGUE,
    VirtualOrgan.GONADAS_REPRODUTOR,
    VirtualOrgan.PANCREAS_TECIDO,
    VirtualOrgan.INTESTINO,
    VirtualOrgan.BACO,
    VirtualOrgan.PULMAO,
    VirtualOrgan.TIMO,
    VirtualOrgan.FIGADO,
    VirtualOrgan.CORACAO,
    VirtualOrgan.TIREOIDE,
    VirtualOrgan.GLANDULAS_EXOCRINAS,
    VirtualOrgan.CEREBRO,
    VirtualOrgan.HIPOTALAMO_HIPOFISE
)

private fun computeAtlasFrame(w: Float, h: Float): AtlasFrame {
    val bodyH = h * 0.92f
    val bodyW = minOf(w * 0.62f, bodyH * 0.56f)
    return AtlasFrame(
        cx = w * 0.50f,
        topY = h * 0.05f,
        bodyW = bodyW,
        bodyH = bodyH
    )
}

@Composable
fun VirtualHumanCanvas(
    drug: DrugEntity,
    selectedOrgan: VirtualOrgan,
    doseFactor: Float,
    pkTimeHoursProvider: () -> Float,
    onOrganSelected: (VirtualOrgan) -> Unit,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "bodyFlow")
    val flowPhaseState = infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "flowPhase"
    )
    val pulsePhaseState = infiniteTransition.animateFloat(
        initialValue = 0.75f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1050),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulsePhase"
    )

    val textMeasurer = rememberTextMeasurer(cacheSize = 32)
    val outlineColor = MaterialTheme.colorScheme.outline
    val surfaceColor = MaterialTheme.colorScheme.surface
    val textColor = MaterialTheme.colorScheme.onSurface
    val primaryTargetOrgan = remember(drug.id) { drug.resolvedOrgan() }

    val calloutLayoutsNormal = remember(textMeasurer, textColor) {
        ATLAS_NODES.associate { node ->
            node.organ to textMeasurer.measure(
                text = node.tag,
                style = TextStyle(
                    color = textColor.copy(alpha = 0.88f),
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.Medium
                )
            )
        }
    }
    val calloutLayoutsActive = remember(textMeasurer) {
        ATLAS_NODES.associate { node ->
            node.organ to textMeasurer.measure(
                text = node.tag,
                style = TextStyle(
                    color = Color.White,
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.Bold
                )
            )
        }
    }
    val phaseBadgeLayouts = remember(textMeasurer) {
        listOf(
            "ATLAS PK • Administração",
            "ATLAS PK • Absorção / Distribuição",
            "ATLAS PK • Pico Terapêutico (Cmax)",
            "ATLAS PK • Metabolismo & Depuração"
        ).map { label ->
            textMeasurer.measure(
                text = label,
                style = TextStyle(
                    color = ElectricCyan,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            )
        }
    }

    Spacer(
        modifier = modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectTapGestures { tapOffset ->
                    val w = size.width.toFloat()
                    val h = size.height.toFloat()
                    val frame = computeAtlasFrame(w, h)
                    val best = ATLAS_NODES.minByOrNull { node ->
                        val organPt = frame.pt(node.anchorNx, node.anchorNy)
                        val calloutX = if (node.isLeftCallout) w * 0.11f else w * 0.89f
                        val calloutPt = Offset(calloutX, node.calloutRelY * h)
                        minOf(
                            hypot(tapOffset.x - organPt.x, tapOffset.y - organPt.y),
                            hypot(tapOffset.x - calloutPt.x, tapOffset.y - calloutPt.y)
                        )
                    }
                    if (best != null) {
                        val organPt = frame.pt(best.anchorNx, best.anchorNy)
                        val calloutX = if (best.isLeftCallout) w * 0.11f else w * 0.89f
                        val calloutPt = Offset(calloutX, best.calloutRelY * h)
                        val minDist = minOf(
                            hypot(tapOffset.x - organPt.x, tapOffset.y - organPt.y),
                            hypot(tapOffset.x - calloutPt.x, tapOffset.y - calloutPt.y)
                        )
                        if (minDist <= w * 0.18f) {
                            onOrganSelected(best.organ)
                        }
                    }
                }
            }
            .drawWithCache {
                val w = size.width
                val h = size.height
                val minDim = minOf(w, h)
                val geom = CachedAtlasGeometry(w, h)
                val f = geom.f

                val giPt = f.pt(0f, 0.56f)
                val liverPt = f.pt(-0.075f, 0.425f)
                val heartPt = f.pt(0.025f, 0.326f)
                val kidneyPt = f.pt(0.105f, 0.490f)
                val targetNode = ATLAS_NODES.first { it.organ == primaryTargetOrgan }
                val targetPt = f.pt(targetNode.anchorNx, targetNode.anchorNy)
                val isOral = drug.route.contains("VO", ignoreCase = true)

                val flowTracks = buildList {
                    if (isOral) {
                        add(buildCurvedTrack(giPt, f.pt(-0.09f, 0.50f), liverPt, BioEmerald, 0f))
                        add(buildCurvedTrack(liverPt, f.pt(-0.02f, 0.36f), heartPt, AmberEnzyme, 0.33f))
                    } else {
                        add(buildCurvedTrack(f.pt(-0.348f, 0.440f), f.pt(-0.18f, 0.26f), heartPt, ElectricCyan, 0f))
                    }
                    if (targetNode.organ != VirtualOrgan.CORACAO) {
                        val ctrlPt = Offset(
                            x = (heartPt.x + targetPt.x) * 0.5f + if (targetPt.y < heartPt.y) -0.05f * f.bodyW else 0.04f * f.bodyW,
                            y = (heartPt.y + targetPt.y) * 0.5f
                        )
                        add(buildCurvedTrack(heartPt, ctrlPt, targetPt, targetNode.color, 0.55f))
                    }
                    add(buildCurvedTrack(heartPt, f.pt(0.01f, 0.44f), kidneyPt, Color(0xFF38BDF8), 0.78f))
                }

                val gridColorH = outlineColor.copy(alpha = 0.11f)
                val gridColorV = outlineColor.copy(alpha = 0.08f)

                onDrawBehind {
                    val pkTimeHours = pkTimeHoursProvider()
                    val plasmaLevel = computeNormalizedConcentration(drug, pkTimeHours, doseFactor)
                    val flowPhase = flowPhaseState.value
                    val pulsePhase = pulsePhaseState.value

                    // Subtle anatomical diagnostic grid
                    for (i in 1..9) {
                        drawLine(gridColorH, Offset(0f, i * (h / 10f)), Offset(w, i * (h / 10f)), strokeWidth = 1f)
                        drawLine(gridColorV, Offset(i * (w / 10f), 0f), Offset(i * (w / 10f), h), strokeWidth = 1f)
                    }

                    // 1. Cached Human Silhouette + Axial Skeleton & Diaphragm
                    drawCachedSilhouetteAndSkeleton(geom, surfaceColor, outlineColor)

                    // 2. Cached Systemic Arterial/Venous & Femoral Bone Marrow Background
                    drawCachedVascularAndMarrowBackground(geom)

                    // 3. Draw All 8 Anatomical Organs in Depth Order
                    ORGAN_DRAW_ORDER.forEach { organ ->
                        drawCachedAnatomicalOrgan(
                            organ = organ,
                            geom = geom,
                            isPrimary = organ == primaryTargetOrgan,
                            isSelected = organ == selectedOrgan,
                            plasmaLevel = plasmaLevel,
                            pulsePhase = pulsePhase
                        )
                    }

                    // 4. Cached Curved Physiological ADME Flow Pathways
                    val flowAlpha = (0.32f + 0.55f * plasmaLevel.coerceIn(0f, 1.2f)).coerceIn(0.28f, 0.95f)
                    flowTracks.forEach { track ->
                        drawCachedFlowTrack(track, flowAlpha, flowPhase, minDim)
                    }

                    // 5. Atlas Margin Callouts + Crisp Leader Lines (zero per-frame text measuring)
                    ATLAS_NODES.forEach { node ->
                        val isPrimary = node.organ == primaryTargetOrgan
                        val isSelected = node.organ == selectedOrgan
                        val isActive = isSelected || isPrimary
                        val measured = if (isActive) {
                            calloutLayoutsActive.getValue(node.organ)
                        } else {
                            calloutLayoutsNormal.getValue(node.organ)
                        }
                        drawAtlasCalloutCached(
                            measured = measured,
                            node = node,
                            frame = f,
                            w = w,
                            h = h,
                            isActive = isActive,
                            isSelected = isSelected
                        )
                    }

                    // 6. Live PK Clock Badge top-left
                    val phaseIdx = when {
                        pkTimeHours < 0.4f -> 0
                        pkTimeHours < drug.tmaxHours -> 1
                        pkTimeHours < drug.tmaxHours + drug.halfLifeHours * 0.6 -> 2
                        else -> 3
                    }
                    drawText(
                        textLayoutResult = phaseBadgeLayouts[phaseIdx],
                        topLeft = Offset(14f, 10f)
                    )
                }
            }
    )
}

private fun DrawScope.drawAtlasCalloutCached(
    measured: TextLayoutResult,
    node: OrganAtlasNode,
    frame: AtlasFrame,
    w: Float,
    h: Float,
    isActive: Boolean,
    isSelected: Boolean
) {
    val padX = 7f
    val padY = 3f
    val boxW = measured.size.width + padX * 2
    val boxH = measured.size.height + padY * 2

    val boxX = if (node.isLeftCallout) {
        8f
    } else {
        (w - boxW - 8f).coerceAtLeast(8f)
    }
    val boxY = (node.calloutRelY * h - boxH / 2f).coerceIn(26f, h - boxH - 6f)

    val anchorPt = frame.pt(node.anchorNx, node.anchorNy)
    val edgePt = Offset(
        x = if (node.isLeftCallout) boxX + boxW else boxX,
        y = boxY + boxH / 2f
    )
    val elbowPt = Offset(
        x = if (node.isLeftCallout) (edgePt.x + anchorPt.x) * 0.48f else (edgePt.x + anchorPt.x) * 0.52f,
        y = edgePt.y
    )

    val lineColor = node.color.copy(alpha = if (isActive) 0.90f else 0.42f)
    val lineStroke = if (isSelected) 2.2f else 1.2f
    drawLine(lineColor, edgePt, elbowPt, strokeWidth = lineStroke, cap = StrokeCap.Round)
    drawLine(lineColor, elbowPt, anchorPt, strokeWidth = lineStroke, cap = StrokeCap.Round)
    drawCircle(
        color = if (isSelected) Color.White else node.color,
        radius = if (isActive) 3.8f else 2.6f,
        center = anchorPt
    )

    drawRoundRect(
        color = if (isActive) node.color.copy(alpha = 0.86f) else Color(0xBF0A1524),
        topLeft = Offset(boxX, boxY),
        size = Size(boxW, boxH),
        cornerRadius = CornerRadius(7f, 7f)
    )
    if (isSelected) {
        drawRoundRect(
            color = Color.White.copy(alpha = 0.9f),
            topLeft = Offset(boxX, boxY),
            size = Size(boxW, boxH),
            cornerRadius = CornerRadius(7f, 7f),
            style = Stroke(1.5f)
        )
    }
    drawText(
        textLayoutResult = measured,
        topLeft = Offset(boxX + padX, boxY + padY)
    )
}

