package com.example.ui.components

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.sp
import com.example.data.model.DrugEntity
import com.example.ui.theme.BioEmerald
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.ElectricCyan

@Composable
fun PkCurveCanvas(
    drug: DrugEntity,
    pkTimeHoursProvider: () -> Float,
    doseFactor: Float,
    modifier: Modifier = Modifier
) {
    val textMeasurer = rememberTextMeasurer(cacheSize = 16)
    val outlineColor = MaterialTheme.colorScheme.outline
    val labelColor = MaterialTheme.colorScheme.onSurfaceVariant

    val mtcLabel = remember(textMeasurer) {
        textMeasurer.measure(
            text = "MTC",
            style = TextStyle(color = CrimsonAlert, fontSize = 9.sp, fontWeight = FontWeight.Bold)
        )
    }
    val cmeLabel = remember(textMeasurer) {
        textMeasurer.measure(
            text = "CME",
            style = TextStyle(color = BioEmerald, fontSize = 9.sp, fontWeight = FontWeight.Bold)
        )
    }
    val hourLabels = remember(textMeasurer, labelColor) {
        listOf(0, 6, 12, 18, 24).map { hr ->
            hr to textMeasurer.measure(
                text = "${hr}h",
                style = TextStyle(color = labelColor, fontSize = 9.sp)
            )
        }
    }

    Spacer(
        modifier = modifier
            .fillMaxSize()
            .drawWithCache {
                val w = size.width
                val h = size.height
                val padL = 42f
                val padR = 18f
                val padT = 22f
                val padB = 28f
                val plotW = (w - padL - padR).coerceAtLeast(10f)
                val plotH = (h - padT - padB).coerceAtLeast(10f)
                val maxY = 1.8f

                val mecY = padT + plotH * (1f - 0.35f / maxY)
                val mtcY = padT + plotH * (1f - 1.15f / maxY)
                val dashEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f))
                val fillBrush = Brush.verticalGradient(
                    colors = listOf(ElectricCyan.copy(alpha = 0.34f), Color.Transparent),
                    startY = padT,
                    endY = padT + plotH
                )
                val curveStroke = Stroke(width = 4f, cap = StrokeCap.Round)

                val steps = 72
                val curvePath = Path()
                val fillPath = Path()
                for (i in 0..steps) {
                    val t = (i.toFloat() / steps) * 24f
                    val c = computeNormalizedConcentration(drug, t, doseFactor).coerceIn(0f, maxY)
                    val x = padL + (t / 24f) * plotW
                    val y = padT + plotH * (1f - c / maxY)
                    if (i == 0) {
                        curvePath.moveTo(x, y)
                        fillPath.moveTo(x, padT + plotH)
                        fillPath.lineTo(x, y)
                    } else {
                        curvePath.lineTo(x, y)
                        fillPath.lineTo(x, y)
                    }
                }
                fillPath.lineTo(padL + plotW, padT + plotH)
                fillPath.close()

                onDrawBehind {
                    // Therapeutic window band (0.35 .. 1.15)
                    drawRect(
                        color = BioEmerald.copy(alpha = 0.12f),
                        topLeft = Offset(padL, mtcY),
                        size = Size(plotW, mecY - mtcY)
                    )
                    drawLine(
                        color = CrimsonAlert.copy(alpha = 0.55f),
                        start = Offset(padL, mtcY),
                        end = Offset(padL + plotW, mtcY),
                        strokeWidth = 1.6f,
                        pathEffect = dashEffect
                    )
                    drawLine(
                        color = BioEmerald.copy(alpha = 0.55f),
                        start = Offset(padL, mecY),
                        end = Offset(padL + plotW, mecY),
                        strokeWidth = 1.6f,
                        pathEffect = dashEffect
                    )

                    // Axes
                    drawLine(
                        color = outlineColor,
                        start = Offset(padL, padT),
                        end = Offset(padL, padT + plotH),
                        strokeWidth = 2f
                    )
                    drawLine(
                        color = outlineColor,
                        start = Offset(padL, padT + plotH),
                        end = Offset(padL + plotW, padT + plotH),
                        strokeWidth = 2f
                    )

                    // Cached Bateman curve
                    drawPath(path = fillPath, brush = fillBrush)
                    drawPath(path = curvePath, color = ElectricCyan, style = curveStroke)

                    // Current time marker (only per-frame dynamic element)
                    val curT = pkTimeHoursProvider()
                    val curC = computeNormalizedConcentration(drug, curT, doseFactor).coerceIn(0f, maxY)
                    val curX = padL + (curT / 24f) * plotW
                    val curY = padT + plotH * (1f - curC / maxY)

                    drawLine(
                        color = Color.White.copy(alpha = 0.45f),
                        start = Offset(curX, padT),
                        end = Offset(curX, padT + plotH),
                        strokeWidth = 1.8f
                    )
                    drawCircle(
                        color = if (curC > 1.15f) CrimsonAlert else ElectricCyan,
                        radius = 9f,
                        center = Offset(curX, curY)
                    )
                    drawCircle(
                        color = Color.White,
                        radius = 4f,
                        center = Offset(curX, curY)
                    )

                    // Pre-measured static labels
                    drawText(textLayoutResult = mtcLabel, topLeft = Offset(4f, mtcY - 8f))
                    drawText(textLayoutResult = cmeLabel, topLeft = Offset(4f, mecY - 8f))
                    hourLabels.forEach { (hr, layout) ->
                        val lx = padL + (hr / 24f) * plotW - 8f
                        drawText(textLayoutResult = layout, topLeft = Offset(lx, padT + plotH + 6f))
                    }
                }
            }
    )
}

