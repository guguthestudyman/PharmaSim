package com.example.ui.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.data.model.VirtualOrgan
import com.example.ui.theme.AmberEnzyme
import com.example.ui.theme.BioEmerald
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.NeuralIndigo
import com.example.ui.theme.OncologyViolet

/**
 * Defines normalized anatomical bounding frame so the human atlas preserves
 * realistic proportions regardless of portrait/landscape/tablet container width.
 */
internal data class AtlasFrame(
    val cx: Float,
    val topY: Float,
    val bodyW: Float,
    val bodyH: Float
) {
    fun pt(nx: Float, ny: Float): Offset = Offset(
        x = cx + nx * bodyW,
        y = topY + ny * bodyH
    )
}

internal class CachedFlowTrack(
    val path: Path,
    val color: Color,
    val phaseOffset: Float
) {
    val measure = PathMeasure().apply { setPath(path, false) }
    val length: Float = measure.length
}

internal fun buildCurvedTrack(
    start: Offset,
    control: Offset,
    end: Offset,
    color: Color,
    phaseOffset: Float
): CachedFlowTrack {
    val trackPath = Path().apply {
        moveTo(start.x, start.y)
        quadraticTo(control.x, control.y, end.x, end.y)
    }
    return CachedFlowTrack(trackPath, color, phaseOffset)
}

internal class CachedAtlasGeometry(w: Float, h: Float) {
    val bodyH = h * 0.92f
    val bodyW = minOf(w * 0.62f, bodyH * 0.56f)
    val f = AtlasFrame(cx = w * 0.50f, topY = h * 0.05f, bodyW = bodyW, bodyH = bodyH)

    val dash5 = PathEffect.dashPathEffect(floatArrayOf(5f, 5f))
    val dash6 = PathEffect.dashPathEffect(floatArrayOf(6f, 4f))

    val headPath = Path().apply {
        moveTo(f.cx, f.topY + 0.025f * f.bodyH)
        cubicTo(f.cx + 0.135f * f.bodyW, f.topY + 0.025f * f.bodyH, f.cx + 0.140f * f.bodyW, f.topY + 0.115f * f.bodyH, f.cx + 0.095f * f.bodyW, f.topY + 0.155f * f.bodyH)
        cubicTo(f.cx + 0.068f * f.bodyW, f.topY + 0.180f * f.bodyH, f.cx + 0.032f * f.bodyW, f.topY + 0.186f * f.bodyH, f.cx, f.topY + 0.186f * f.bodyH)
        cubicTo(f.cx - 0.032f * f.bodyW, f.topY + 0.186f * f.bodyH, f.cx - 0.068f * f.bodyW, f.topY + 0.180f * f.bodyH, f.cx - 0.095f * f.bodyW, f.topY + 0.155f * f.bodyH)
        cubicTo(f.cx - 0.140f * f.bodyW, f.topY + 0.115f * f.bodyH, f.cx - 0.135f * f.bodyW, f.topY + 0.025f * f.bodyH, f.cx, f.topY + 0.025f * f.bodyH)
        close()
    }

    val torsoPath = Path().apply {
        moveTo(f.cx - 0.065f * f.bodyW, f.topY + 0.172f * f.bodyH)
        cubicTo(f.cx - 0.072f * f.bodyW, f.topY + 0.212f * f.bodyH, f.cx - 0.145f * f.bodyW, f.topY + 0.222f * f.bodyH, f.cx - 0.280f * f.bodyW, f.topY + 0.245f * f.bodyH)
        cubicTo(f.cx - 0.360f * f.bodyW, f.topY + 0.262f * f.bodyH, f.cx - 0.382f * f.bodyW, f.topY + 0.360f * f.bodyH, f.cx - 0.398f * f.bodyW, f.topY + 0.460f * f.bodyH)
        cubicTo(f.cx - 0.415f * f.bodyW, f.topY + 0.530f * f.bodyH, f.cx - 0.422f * f.bodyW, f.topY + 0.595f * f.bodyH, f.cx - 0.395f * f.bodyW, f.topY + 0.618f * f.bodyH)
        cubicTo(f.cx - 0.365f * f.bodyW, f.topY + 0.625f * f.bodyH, f.cx - 0.345f * f.bodyW, f.topY + 0.565f * f.bodyH, f.cx - 0.332f * f.bodyW, f.topY + 0.475f * f.bodyH)
        lineTo(f.cx - 0.262f * f.bodyW, f.topY + 0.350f * f.bodyH)
        cubicTo(f.cx - 0.252f * f.bodyW, f.topY + 0.440f * f.bodyH, f.cx - 0.218f * f.bodyW, f.topY + 0.495f * f.bodyH, f.cx - 0.236f * f.bodyW, f.topY + 0.568f * f.bodyH)
        cubicTo(f.cx - 0.252f * f.bodyW, f.topY + 0.630f * f.bodyH, f.cx - 0.232f * f.bodyW, f.topY + 0.725f * f.bodyH, f.cx - 0.205f * f.bodyW, f.topY + 0.790f * f.bodyH)
        cubicTo(f.cx - 0.205f * f.bodyW, f.topY + 0.855f * f.bodyH, f.cx - 0.192f * f.bodyW, f.topY + 0.920f * f.bodyH, f.cx - 0.175f * f.bodyW, f.topY + 0.962f * f.bodyH)
        lineTo(f.cx - 0.088f * f.bodyW, f.topY + 0.962f * f.bodyH)
        cubicTo(f.cx - 0.085f * f.bodyW, f.topY + 0.865f * f.bodyH, f.cx - 0.062f * f.bodyW, f.topY + 0.745f * f.bodyH, f.cx - 0.020f * f.bodyW, f.topY + 0.648f * f.bodyH)
        lineTo(f.cx + 0.020f * f.bodyW, f.topY + 0.648f * f.bodyH)
        cubicTo(f.cx + 0.062f * f.bodyW, f.topY + 0.745f * f.bodyH, f.cx + 0.085f * f.bodyW, f.topY + 0.865f * f.bodyH, f.cx + 0.088f * f.bodyW, f.topY + 0.962f * f.bodyH)
        lineTo(f.cx + 0.175f * f.bodyW, f.topY + 0.962f * f.bodyH)
        cubicTo(f.cx + 0.192f * f.bodyW, f.topY + 0.920f * f.bodyH, f.cx + 0.205f * f.bodyW, f.topY + 0.855f * f.bodyH, f.cx + 0.205f * f.bodyW, f.topY + 0.790f * f.bodyH)
        cubicTo(f.cx + 0.232f * f.bodyW, f.topY + 0.725f * f.bodyH, f.cx + 0.252f * f.bodyW, f.topY + 0.630f * f.bodyH, f.cx + 0.236f * f.bodyW, f.topY + 0.568f * f.bodyH)
        cubicTo(f.cx + 0.218f * f.bodyW, f.topY + 0.495f * f.bodyH, f.cx + 0.252f * f.bodyW, f.topY + 0.440f * f.bodyH, f.cx + 0.262f * f.bodyW, f.topY + 0.350f * f.bodyH)
        lineTo(f.cx + 0.332f * f.bodyW, f.topY + 0.475f * f.bodyH)
        cubicTo(f.cx + 0.345f * f.bodyW, f.topY + 0.565f * f.bodyH, f.cx + 0.365f * f.bodyW, f.topY + 0.625f * f.bodyH, f.cx + 0.395f * f.bodyW, f.topY + 0.618f * f.bodyH)
        cubicTo(f.cx + 0.422f * f.bodyW, f.topY + 0.595f * f.bodyH, f.cx + 0.415f * f.bodyW, f.topY + 0.530f * f.bodyH, f.cx + 0.398f * f.bodyW, f.topY + 0.460f * f.bodyH)
        cubicTo(f.cx + 0.382f * f.bodyW, f.topY + 0.360f * f.bodyH, f.cx + 0.360f * f.bodyW, f.topY + 0.262f * f.bodyH, f.cx + 0.280f * f.bodyW, f.topY + 0.245f * f.bodyH)
        cubicTo(f.cx + 0.145f * f.bodyW, f.topY + 0.222f * f.bodyH, f.cx + 0.072f * f.bodyW, f.topY + 0.212f * f.bodyH, f.cx + 0.065f * f.bodyW, f.topY + 0.172f * f.bodyH)
        close()
    }

    val clavicles: List<Path> = listOf(-1f, 1f).map { sign ->
        Path().apply {
            moveTo(f.cx + sign * 0.02f * f.bodyW, f.topY + 0.228f * f.bodyH)
            cubicTo(f.cx + sign * 0.10f * f.bodyW, f.topY + 0.216f * f.bodyH, f.cx + sign * 0.19f * f.bodyW, f.topY + 0.232f * f.bodyH, f.cx + sign * 0.26f * f.bodyW, f.topY + 0.244f * f.bodyH)
        }
    }

    val ribs: List<Path> = buildList {
        for (i in 0..4) {
            val ry = 0.258f + i * 0.029f
            val rw = 0.185f + (if (i < 3) i * 0.015f else (4 - i) * 0.012f)
            for (sign in listOf(-1f, 1f)) {
                add(
                    Path().apply {
                        moveTo(f.cx + sign * 0.018f * f.bodyW, f.topY + ry * f.bodyH)
                        quadraticTo(f.cx + sign * (rw * 0.85f) * f.bodyW, f.topY + (ry + 0.004f) * f.bodyH, f.cx + sign * rw * f.bodyW, f.topY + (ry + 0.024f) * f.bodyH)
                    }
                )
            }
        }
    }

    val diaphragm = Path().apply {
        moveTo(f.cx - 0.21f * f.bodyW, f.topY + 0.405f * f.bodyH)
        cubicTo(f.cx - 0.09f * f.bodyW, f.topY + 0.375f * f.bodyH, f.cx + 0.09f * f.bodyW, f.topY + 0.382f * f.bodyH, f.cx + 0.21f * f.bodyW, f.topY + 0.410f * f.bodyH)
    }

    val aorta = Path().apply {
        moveTo(f.cx + 0.025f * f.bodyW, f.topY + 0.315f * f.bodyH)
        cubicTo(f.cx + 0.035f * f.bodyW, f.topY + 0.258f * f.bodyH, f.cx - 0.015f * f.bodyW, f.topY + 0.255f * f.bodyH, f.cx - 0.012f * f.bodyW, f.topY + 0.335f * f.bodyH)
        lineTo(f.cx - 0.010f * f.bodyW, f.topY + 0.615f * f.bodyH)
        lineTo(f.cx - 0.115f * f.bodyW, f.topY + 0.785f * f.bodyH)
    }

    val rightIliac = Path().apply {
        moveTo(f.cx - 0.010f * f.bodyW, f.topY + 0.615f * f.bodyH)
        lineTo(f.cx + 0.115f * f.bodyW, f.topY + 0.785f * f.bodyH)
    }

    val armVessels: List<Path> = listOf(-1f, 1f).map { sign ->
        Path().apply {
            moveTo(f.cx + sign * 0.015f * f.bodyW, f.topY + 0.265f * f.bodyH)
            quadraticTo(f.cx + sign * 0.28f * f.bodyW, f.topY + 0.275f * f.bodyH, f.cx + sign * 0.365f * f.bodyW, f.topY + 0.515f * f.bodyH)
        }
    }

    // Pre-computed organ paths
    val brainCenter = f.pt(0f, 0.088f)
    val brainRx = 0.095f * f.bodyW
    val brainRy = 0.056f * f.bodyH
    val brainHemispheres: List<Path> = listOf(-1f, 1f).map { sign ->
        Path().apply {
            moveTo(brainCenter.x, brainCenter.y - brainRy * 0.85f)
            cubicTo(brainCenter.x + sign * brainRx * 1.05f, brainCenter.y - brainRy * 0.90f, brainCenter.x + sign * brainRx * 1.12f, brainCenter.y + brainRy * 0.55f, brainCenter.x + sign * brainRx * 0.25f, brainCenter.y + brainRy * 0.72f)
            lineTo(brainCenter.x, brainCenter.y + brainRy * 0.45f)
            close()
        }
    }

    val rightLung = Path().apply {
        moveTo(f.cx - 0.032f * f.bodyW, f.topY + 0.245f * f.bodyH)
        cubicTo(f.cx - 0.165f * f.bodyW, f.topY + 0.248f * f.bodyH, f.cx - 0.215f * f.bodyW, f.topY + 0.325f * f.bodyH, f.cx - 0.195f * f.bodyW, f.topY + 0.382f * f.bodyH)
        quadraticTo(f.cx - 0.105f * f.bodyW, f.topY + 0.368f * f.bodyH, f.cx - 0.030f * f.bodyW, f.topY + 0.368f * f.bodyH)
        close()
    }

    val leftLung = Path().apply {
        moveTo(f.cx + 0.032f * f.bodyW, f.topY + 0.245f * f.bodyH)
        cubicTo(f.cx + 0.165f * f.bodyW, f.topY + 0.248f * f.bodyH, f.cx + 0.215f * f.bodyW, f.topY + 0.325f * f.bodyH, f.cx + 0.195f * f.bodyW, f.topY + 0.386f * f.bodyH)
        quadraticTo(f.cx + 0.115f * f.bodyW, f.topY + 0.372f * f.bodyH, f.cx + 0.075f * f.bodyW, f.topY + 0.358f * f.bodyH)
        quadraticTo(f.cx + 0.045f * f.bodyW, f.topY + 0.328f * f.bodyH, f.cx + 0.032f * f.bodyW, f.topY + 0.285f * f.bodyH)
        close()
    }

    val heartCenter = f.pt(0.025f, 0.326f)
    val heartBase = Path().apply {
        val wH = 0.068f * f.bodyW
        val hH = 0.048f * f.bodyH
        moveTo(heartCenter.x - wH * 0.45f, heartCenter.y - hH * 0.72f)
        cubicTo(heartCenter.x + wH * 0.25f, heartCenter.y - hH * 0.95f, heartCenter.x + wH * 1.1f, heartCenter.y - hH * 0.10f, heartCenter.x + wH * 0.65f, heartCenter.y + hH * 0.85f)
        cubicTo(heartCenter.x + wH * 0.05f, heartCenter.y + hH * 0.92f, heartCenter.x - wH * 0.85f, heartCenter.y + hH * 0.25f, heartCenter.x - wH * 0.45f, heartCenter.y - hH * 0.72f)
        close()
    }

    val liver = Path().apply {
        moveTo(f.cx - 0.188f * f.bodyW, f.topY + 0.402f * f.bodyH)
        cubicTo(f.cx - 0.110f * f.bodyW, f.topY + 0.382f * f.bodyH, f.cx + 0.025f * f.bodyW, f.topY + 0.390f * f.bodyH, f.cx + 0.088f * f.bodyW, f.topY + 0.412f * f.bodyH)
        cubicTo(f.cx + 0.030f * f.bodyW, f.topY + 0.440f * f.bodyH, f.cx - 0.080f * f.bodyW, f.topY + 0.456f * f.bodyH, f.cx - 0.175f * f.bodyW, f.topY + 0.478f * f.bodyH)
        cubicTo(f.cx - 0.198f * f.bodyW, f.topY + 0.452f * f.bodyH, f.cx - 0.198f * f.bodyW, f.topY + 0.422f * f.bodyH, f.cx - 0.188f * f.bodyW, f.topY + 0.402f * f.bodyH)
        close()
    }

    val stomach = Path().apply {
        moveTo(f.cx + 0.025f * f.bodyW, f.topY + 0.408f * f.bodyH)
        cubicTo(f.cx + 0.135f * f.bodyW, f.topY + 0.398f * f.bodyH, f.cx + 0.165f * f.bodyW, f.topY + 0.458f * f.bodyH, f.cx + 0.055f * f.bodyW, f.topY + 0.468f * f.bodyH)
        quadraticTo(f.cx + 0.005f * f.bodyW, f.topY + 0.462f * f.bodyH, f.cx + 0.025f * f.bodyW, f.topY + 0.408f * f.bodyH)
        close()
    }

    val pancreas = Path().apply {
        moveTo(f.cx - 0.035f * f.bodyW, f.topY + 0.482f * f.bodyH)
        cubicTo(f.cx + 0.015f * f.bodyW, f.topY + 0.462f * f.bodyH, f.cx + 0.105f * f.bodyW, f.topY + 0.456f * f.bodyH, f.cx + 0.155f * f.bodyW, f.topY + 0.452f * f.bodyH)
        cubicTo(f.cx + 0.110f * f.bodyW, f.topY + 0.478f * f.bodyH, f.cx + 0.018f * f.bodyW, f.topY + 0.492f * f.bodyH, f.cx - 0.035f * f.bodyW, f.topY + 0.495f * f.bodyH)
        close()
    }

    val leftKidneyCenter = f.pt(-0.105f, 0.500f)
    val rightKidneyCenter = f.pt(0.105f, 0.488f)
    val kidneyBeans: List<Triple<Offset, Float, Path>> = listOf(leftKidneyCenter to -1f, rightKidneyCenter to 1f).map { (kc, sign) ->
        val kw = 0.045f * f.bodyW
        val kh = 0.030f * f.bodyH
        val bean = Path().apply {
            moveTo(kc.x, kc.y - kh)
            cubicTo(kc.x + sign * kw * 1.15f, kc.y - kh, kc.x + sign * kw * 1.15f, kc.y + kh, kc.x, kc.y + kh)
            cubicTo(kc.x - sign * kw * 0.45f, kc.y + kh * 0.6f, kc.x - sign * kw * 0.45f, kc.y - kh * 0.6f, kc.x, kc.y - kh)
            close()
        }
        Triple(kc, sign, bean)
    }

    val colon = Path().apply {
        moveTo(f.cx - 0.145f * f.bodyW, f.topY + 0.605f * f.bodyH)
        lineTo(f.cx - 0.148f * f.bodyW, f.topY + 0.512f * f.bodyH)
        quadraticTo(f.cx, f.topY + 0.502f * f.bodyH, f.cx + 0.148f * f.bodyW, f.topY + 0.512f * f.bodyH)
        lineTo(f.cx + 0.145f * f.bodyW, f.topY + 0.602f * f.bodyH)
        quadraticTo(f.cx + 0.055f * f.bodyW, f.topY + 0.628f * f.bodyH, f.cx, f.topY + 0.635f * f.bodyH)
    }

    val jejunum = Path().apply {
        moveTo(f.cx - 0.095f * f.bodyW, f.topY + 0.532f * f.bodyH)
        cubicTo(f.cx + 0.095f * f.bodyW, f.topY + 0.530f * f.bodyH, f.cx - 0.095f * f.bodyW, f.topY + 0.562f * f.bodyH, f.cx + 0.095f * f.bodyW, f.topY + 0.560f * f.bodyH)
        cubicTo(f.cx - 0.095f * f.bodyW, f.topY + 0.592f * f.bodyH, f.cx + 0.085f * f.bodyW, f.topY + 0.594f * f.bodyH, f.cx - 0.045f * f.bodyW, f.topY + 0.606f * f.bodyH)
    }

    // Endocrine & Exocrine Organs
    val pituitaryCenter = f.pt(0f, 0.130f)
    val parotidLeft = f.pt(-0.088f, 0.156f)
    val parotidRight = f.pt(0.088f, 0.156f)
    val lacrimalRight = f.pt(0.068f, 0.088f)

    val thyroidButterfly = Path().apply {
        val ty = f.topY + 0.212f * f.bodyH
        val lobeH = 0.024f * f.bodyH
        moveTo(f.cx - 0.014f * f.bodyW, ty - lobeH * 0.35f)
        cubicTo(f.cx - 0.052f * f.bodyW, ty - lobeH * 1.15f, f.cx - 0.060f * f.bodyW, ty + lobeH * 1.15f, f.cx - 0.012f * f.bodyW, ty + lobeH * 0.45f)
        lineTo(f.cx + 0.012f * f.bodyW, ty + lobeH * 0.45f)
        cubicTo(f.cx + 0.060f * f.bodyW, ty + lobeH * 1.15f, f.cx + 0.052f * f.bodyW, ty - lobeH * 1.15f, f.cx + 0.014f * f.bodyW, ty - lobeH * 0.35f)
        close()
    }
    val parathyroidDots: List<Offset> = listOf(
        f.pt(-0.036f, 0.205f),
        f.pt(-0.036f, 0.220f),
        f.pt(0.036f, 0.205f),
        f.pt(0.036f, 0.220f)
    )

    val thymusPath = Path().apply {
        val ty = f.topY + 0.258f * f.bodyH
        moveTo(f.cx, ty - 0.018f * f.bodyH)
        cubicTo(f.cx - 0.042f * f.bodyW, ty - 0.015f * f.bodyH, f.cx - 0.048f * f.bodyW, ty + 0.025f * f.bodyH, f.cx, ty + 0.020f * f.bodyH)
        cubicTo(f.cx + 0.048f * f.bodyW, ty + 0.025f * f.bodyH, f.cx + 0.042f * f.bodyW, ty - 0.015f * f.bodyH, f.cx, ty - 0.018f * f.bodyH)
        close()
    }

    // Spleen (Baço): anatomical left side (viewer's right), lateral to stomach/fundus
    val spleenCenter = f.pt(0.184f, 0.425f)
    val spleenPath = Path().apply {
        moveTo(f.cx + 0.168f * f.bodyW, f.topY + 0.396f * f.bodyH)
        cubicTo(f.cx + 0.220f * f.bodyW, f.topY + 0.402f * f.bodyH, f.cx + 0.218f * f.bodyW, f.topY + 0.456f * f.bodyH, f.cx + 0.164f * f.bodyW, f.topY + 0.456f * f.bodyH)
        cubicTo(f.cx + 0.152f * f.bodyW, f.topY + 0.434f * f.bodyH, f.cx + 0.155f * f.bodyW, f.topY + 0.410f * f.bodyH, f.cx + 0.168f * f.bodyW, f.topY + 0.396f * f.bodyH)
        close()
    }

    // Suprarenals (Adrenal Glands) perched directly on top of BOTH kidneys
    val adrenalCaps: List<Pair<Offset, Path>> = listOf(
        Offset(leftKidneyCenter.x, leftKidneyCenter.y - 0.036f * f.bodyH),
        Offset(rightKidneyCenter.x, rightKidneyCenter.y - 0.036f * f.bodyH)
    ).map { capTop ->
        val aw = 0.038f * f.bodyW
        val ah = 0.018f * f.bodyH
        val capPath = Path().apply {
            moveTo(capTop.x, capTop.y - ah * 0.7f)
            lineTo(capTop.x + aw, capTop.y + ah * 0.55f)
            quadraticTo(capTop.x, capTop.y + ah * 0.25f, capTop.x - aw, capTop.y + ah * 0.55f)
            close()
        }
        capTop to capPath
    }

    val gonadLeft = f.pt(-0.062f, 0.632f)
    val gonadRight = f.pt(0.062f, 0.632f)
    val prostateCenter = f.pt(0f, 0.654f)
}

internal fun DrawScope.drawCachedSilhouetteAndSkeleton(
    geom: CachedAtlasGeometry,
    bodyFill: Color,
    outlineColor: Color
) {
    val f = geom.f
    drawPath(geom.headPath, bodyFill.copy(alpha = 0.65f))
    drawPath(geom.headPath, outlineColor.copy(alpha = 0.70f), style = Stroke(2.2f, join = StrokeJoin.Round))

    drawPath(geom.torsoPath, bodyFill.copy(alpha = 0.56f))
    drawPath(geom.torsoPath, outlineColor.copy(alpha = 0.68f), style = Stroke(2.2f, join = StrokeJoin.Round))

    val landmarkColor = outlineColor.copy(alpha = 0.22f)
    drawLine(
        color = landmarkColor,
        start = f.pt(0f, 0.19f),
        end = f.pt(0f, 0.62f),
        strokeWidth = 2f,
        pathEffect = geom.dash5
    )
    geom.clavicles.forEach { clavicle ->
        drawPath(clavicle, landmarkColor, style = Stroke(2f, cap = StrokeCap.Round))
    }
    geom.ribs.forEach { rib ->
        drawPath(rib, outlineColor.copy(alpha = 0.15f), style = Stroke(1.4f, cap = StrokeCap.Round))
    }
    drawPath(geom.diaphragm, outlineColor.copy(alpha = 0.24f), style = Stroke(1.6f, pathEffect = geom.dash6))
}

internal fun DrawScope.drawCachedVascularAndMarrowBackground(geom: CachedAtlasGeometry) {
    val f = geom.f
    val vesselColor = Color(0xFFF472B6).copy(alpha = 0.26f)
    drawPath(geom.aorta, vesselColor, style = Stroke(3.2f, cap = StrokeCap.Round))
    drawPath(geom.rightIliac, vesselColor, style = Stroke(2.8f, cap = StrokeCap.Round))

    geom.armVessels.forEach { armVessel ->
        drawPath(armVessel, vesselColor, style = Stroke(2.2f, cap = StrokeCap.Round))
    }
    for (sign in listOf(-1f, 1f)) {
        drawLine(
            color = Color(0xFFF472B6).copy(alpha = 0.28f),
            start = f.pt(sign * 0.145f, 0.665f),
            end = f.pt(sign * 0.140f, 0.805f),
            strokeWidth = 6f,
            cap = StrokeCap.Round
        )
    }
}

internal fun DrawScope.drawCachedAnatomicalOrgan(
    organ: VirtualOrgan,
    geom: CachedAtlasGeometry,
    isPrimary: Boolean,
    isSelected: Boolean,
    plasmaLevel: Float,
    pulsePhase: Float
) {
    val f = geom.f
    val fillAlpha = when {
        isSelected -> 0.56f
        isPrimary -> (0.36f + 0.32f * plasmaLevel.coerceIn(0f, 1f))
        else -> 0.24f
    }
    val strokeWidth = if (isSelected) 2.8f else if (isPrimary) 2.3f else 1.6f

    when (organ) {
        VirtualOrgan.CEREBRO -> {
            val c = geom.brainCenter
            val rx = geom.brainRx
            val ry = geom.brainRy
            if (isPrimary || isSelected) {
                drawOrganGlow(c, rx * 1.8f, NeuralIndigo, pulsePhase)
            }
            geom.brainHemispheres.forEach { hemi ->
                drawPath(hemi, NeuralIndigo.copy(alpha = fillAlpha))
                drawPath(hemi, if (isSelected) Color.White else NeuralIndigo, style = Stroke(strokeWidth))
            }
            drawLine(NeuralIndigo, Offset(c.x, c.y + ry * 0.45f), Offset(c.x, c.y + ry * 1.15f), strokeWidth = 4f, cap = StrokeCap.Round)
            drawArc(
                color = Color.White.copy(alpha = 0.38f),
                startAngle = 200f,
                sweepAngle = 140f,
                useCenter = false,
                topLeft = Offset(c.x - rx * 0.65f, c.y - ry * 0.45f),
                size = Size(rx * 1.3f, ry * 0.7f),
                style = Stroke(1.3f)
            )
        }

        VirtualOrgan.PULMAO -> {
            if (isPrimary || isSelected) {
                drawOrganGlow(f.pt(-0.10f, 0.310f), 0.16f * f.bodyW, ElectricCyan, pulsePhase)
            }
            drawLine(ElectricCyan.copy(alpha = 0.75f), f.pt(0f, 0.195f), f.pt(0f, 0.268f), strokeWidth = 4f)
            drawLine(ElectricCyan.copy(alpha = 0.75f), f.pt(0f, 0.268f), f.pt(-0.085f, 0.300f), strokeWidth = 2.6f)
            drawLine(ElectricCyan.copy(alpha = 0.75f), f.pt(0f, 0.268f), f.pt(0.085f, 0.300f), strokeWidth = 2.6f)

            drawPath(geom.rightLung, ElectricCyan.copy(alpha = fillAlpha))
            drawPath(geom.rightLung, if (isSelected) Color.White else ElectricCyan, style = Stroke(strokeWidth))
            drawPath(geom.leftLung, ElectricCyan.copy(alpha = fillAlpha))
            drawPath(geom.leftLung, if (isSelected) Color.White else ElectricCyan, style = Stroke(strokeWidth))
            drawLine(ElectricCyan.copy(alpha = 0.55f), f.pt(-0.17f, 0.315f), f.pt(-0.04f, 0.328f), strokeWidth = 1.2f)
            drawLine(ElectricCyan.copy(alpha = 0.55f), f.pt(0.06f, 0.310f), f.pt(0.18f, 0.338f), strokeWidth = 1.2f)
        }

        VirtualOrgan.CORACAO -> {
            val c = geom.heartCenter
            if (isPrimary || isSelected) {
                drawOrganGlow(c, 0.12f * f.bodyW, CrimsonAlert, pulsePhase)
            }
            drawPath(geom.heartBase, CrimsonAlert.copy(alpha = (fillAlpha + 0.15f).coerceAtMost(0.85f)))
            drawPath(geom.heartBase, if (isSelected) Color.White else CrimsonAlert, style = Stroke(strokeWidth))
            val wH = 0.068f * f.bodyW
            val hH = 0.048f * f.bodyH
            drawLine(Color.White.copy(alpha = 0.45f), Offset(c.x - wH * 0.2f, c.y - hH * 0.2f), Offset(c.x + wH * 0.45f, c.y + hH * 0.45f), strokeWidth = 1.4f)
        }

        VirtualOrgan.FIGADO -> {
            val c = f.pt(-0.070f, 0.422f)
            if (isPrimary || isSelected) {
                drawOrganGlow(c, 0.16f * f.bodyW, AmberEnzyme, pulsePhase)
            }
            drawPath(geom.liver, AmberEnzyme.copy(alpha = fillAlpha))
            drawPath(geom.liver, if (isSelected) Color.White else AmberEnzyme, style = Stroke(strokeWidth))
            drawLine(AmberEnzyme.copy(alpha = 0.65f), f.pt(-0.03f, 0.392f), f.pt(-0.03f, 0.435f), strokeWidth = 1.5f)
            drawOval(
                color = BioEmerald.copy(alpha = 0.70f),
                topLeft = f.pt(-0.115f, 0.452f),
                size = Size(0.036f * f.bodyW, 0.018f * f.bodyH)
            )
        }

        VirtualOrgan.PANCREAS_TECIDO -> {
            val c = f.pt(0.055f, 0.468f)
            if (isPrimary || isSelected) {
                drawOrganGlow(c, 0.13f * f.bodyW, OncologyViolet, pulsePhase)
            }
            drawPath(geom.stomach, OncologyViolet.copy(alpha = fillAlpha * 0.45f))
            drawPath(geom.stomach, OncologyViolet.copy(alpha = 0.45f), style = Stroke(1.3f))
            drawPath(geom.pancreas, OncologyViolet.copy(alpha = (fillAlpha + 0.14f).coerceAtMost(0.85f)))
            drawPath(geom.pancreas, if (isSelected) Color.White else OncologyViolet, style = Stroke(strokeWidth))
        }

        VirtualOrgan.RINS -> {
            val kidneyColor = Color(0xFF38BDF8)
            if (isPrimary || isSelected) {
                drawOrganGlow(geom.rightKidneyCenter, 0.10f * f.bodyW, kidneyColor, pulsePhase)
                drawOrganGlow(geom.leftKidneyCenter, 0.10f * f.bodyW, kidneyColor, pulsePhase)
            }
            val kh = 0.030f * f.bodyH
            geom.kidneyBeans.forEach { (kc, sign, bean) ->
                drawPath(bean, kidneyColor.copy(alpha = fillAlpha + 0.12f))
                drawPath(bean, if (isSelected) Color.White else kidneyColor, style = Stroke(strokeWidth))
                drawLine(kidneyColor.copy(alpha = 0.55f), Offset(kc.x - sign * 3f, kc.y + kh * 0.3f), f.pt(sign * 0.025f, 0.625f), strokeWidth = 1.6f)
            }
        }

        VirtualOrgan.INTESTINO -> {
            val c = f.pt(0f, 0.556f)
            if (isPrimary || isSelected) {
                drawOrganGlow(c, 0.18f * f.bodyW, BioEmerald, pulsePhase)
            }
            drawPath(geom.colon, BioEmerald.copy(alpha = fillAlpha + 0.10f), style = Stroke(11f, cap = StrokeCap.Round, join = StrokeJoin.Round))
            drawPath(geom.colon, if (isSelected) Color.White else BioEmerald, style = Stroke(strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round))
            drawPath(geom.jejunum, BioEmerald.copy(alpha = if (isSelected) 0.90f else 0.55f), style = Stroke(4.5f, cap = StrokeCap.Round))
        }

        VirtualOrgan.MEDULA_SANGUE -> {
            val marrowColor = Color(0xFFF472B6)
            val leftArm = f.pt(-0.348f, 0.440f)
            val femurNode = f.pt(-0.142f, 0.735f)
            if (isPrimary || isSelected) {
                drawOrganGlow(leftArm, 0.10f * f.bodyW, marrowColor, pulsePhase)
                drawOrganGlow(femurNode, 0.11f * f.bodyW, marrowColor, pulsePhase)
            }
            drawCircle(marrowColor.copy(alpha = fillAlpha + 0.25f), 0.032f * f.bodyW, leftArm)
            drawCircle(if (isSelected) Color.White else marrowColor, 0.032f * f.bodyW, leftArm, style = Stroke(strokeWidth))
            drawCircle(marrowColor.copy(alpha = fillAlpha + 0.25f), 0.036f * f.bodyW, femurNode)
            drawCircle(if (isSelected) Color.White else marrowColor, 0.036f * f.bodyW, femurNode, style = Stroke(strokeWidth))
        }

        VirtualOrgan.HIPOTALAMO_HIPOFISE -> {
            val pitColor = Color(0xFF38BDF8)
            val c = geom.pituitaryCenter
            if (isPrimary || isSelected) {
                drawOrganGlow(c, 0.08f * f.bodyW, pitColor, pulsePhase)
            }
            drawLine(pitColor, f.pt(0f, 0.112f), c, strokeWidth = 2f)
            drawCircle(pitColor.copy(alpha = fillAlpha + 0.25f), 0.017f * f.bodyW, Offset(c.x - 3.5f, c.y))
            drawCircle(pitColor.copy(alpha = fillAlpha + 0.25f), 0.014f * f.bodyW, Offset(c.x + 3.5f, c.y))
            drawCircle(if (isSelected) Color.White else pitColor, 0.022f * f.bodyW, c, style = Stroke(strokeWidth))
        }

        VirtualOrgan.TIREOIDE -> {
            val thColor = Color(0xFFFB7185)
            val c = f.pt(0f, 0.212f)
            if (isPrimary || isSelected) {
                drawOrganGlow(c, 0.10f * f.bodyW, thColor, pulsePhase)
            }
            drawPath(geom.thyroidButterfly, thColor.copy(alpha = (fillAlpha + 0.22f).coerceAtMost(0.88f)))
            drawPath(geom.thyroidButterfly, if (isSelected) Color.White else thColor, style = Stroke(strokeWidth))
            geom.parathyroidDots.forEach { pt ->
                drawCircle(AmberEnzyme, 2.8f, pt)
            }
        }

        VirtualOrgan.GLANDULAS_EXOCRINAS -> {
            val exoColor = BioEmerald
            if (isPrimary || isSelected) {
                drawOrganGlow(geom.parotidLeft, 0.07f * f.bodyW, exoColor, pulsePhase)
                drawOrganGlow(geom.parotidRight, 0.07f * f.bodyW, exoColor, pulsePhase)
            }
            listOf(geom.parotidLeft, geom.parotidRight).forEach { gland ->
                drawCircle(exoColor.copy(alpha = fillAlpha + 0.22f), 0.022f * f.bodyW, gland)
                drawCircle(if (isSelected) Color.White else exoColor, 0.022f * f.bodyW, gland, style = Stroke(strokeWidth))
            }
            drawCircle(ElectricCyan.copy(alpha = 0.85f), 0.013f * f.bodyW, geom.lacrimalRight)
        }

        VirtualOrgan.TIMO -> {
            val timoColor = Color(0xFF2DD4BF)
            val c = f.pt(0f, 0.258f)
            if (isPrimary || isSelected) {
                drawOrganGlow(c, 0.09f * f.bodyW, timoColor, pulsePhase)
            }
            drawPath(geom.thymusPath, timoColor.copy(alpha = (fillAlpha + 0.20f).coerceAtMost(0.85f)))
            drawPath(geom.thymusPath, if (isSelected) Color.White else timoColor, style = Stroke(strokeWidth))
        }

        VirtualOrgan.BACO -> {
            val bacoColor = Color(0xFFC084FC)
            if (isPrimary || isSelected) {
                drawOrganGlow(geom.spleenCenter, 0.10f * f.bodyW, bacoColor, pulsePhase)
            }
            drawPath(geom.spleenPath, bacoColor.copy(alpha = (fillAlpha + 0.22f).coerceAtMost(0.88f)))
            drawPath(geom.spleenPath, if (isSelected) Color.White else bacoColor, style = Stroke(strokeWidth))
            drawLine(Color.White.copy(alpha = 0.45f), f.pt(0.162f, 0.422f), f.pt(0.196f, 0.428f), strokeWidth = 1.4f)
        }

        VirtualOrgan.SUPRARRENAIS -> {
            val adrColor = AmberEnzyme
            geom.adrenalCaps.forEach { (capPos, capPath) ->
                if (isPrimary || isSelected) {
                    drawOrganGlow(capPos, 0.08f * f.bodyW, adrColor, pulsePhase)
                }
                drawPath(capPath, adrColor.copy(alpha = (fillAlpha + 0.30f).coerceAtMost(0.92f)))
                drawPath(capPath, if (isSelected) Color.White else adrColor, style = Stroke(strokeWidth))
                drawCircle(CrimsonAlert.copy(alpha = 0.78f), 2.8f, Offset(capPos.x, capPos.y + 1.5f))
            }
        }

        VirtualOrgan.GONADAS_REPRODUTOR -> {
            val gonColor = OncologyViolet
            if (isPrimary || isSelected) {
                drawOrganGlow(geom.gonadLeft, 0.07f * f.bodyW, gonColor, pulsePhase)
                drawOrganGlow(geom.gonadRight, 0.07f * f.bodyW, gonColor, pulsePhase)
                drawOrganGlow(geom.prostateCenter, 0.07f * f.bodyW, gonColor, pulsePhase)
            }
            listOf(geom.gonadLeft, geom.gonadRight).forEach { g ->
                drawCircle(gonColor.copy(alpha = fillAlpha + 0.25f), 0.022f * f.bodyW, g)
                drawCircle(if (isSelected) Color.White else gonColor, 0.022f * f.bodyW, g, style = Stroke(strokeWidth))
            }
            drawCircle(AmberEnzyme.copy(alpha = fillAlpha + 0.22f), 0.024f * f.bodyW, geom.prostateCenter)
            drawCircle(if (isSelected) Color.White else AmberEnzyme, 0.024f * f.bodyW, geom.prostateCenter, style = Stroke(strokeWidth))
        }
    }
}

private fun DrawScope.drawOrganGlow(
    center: Offset,
    radius: Float,
    color: Color,
    pulsePhase: Float
) {
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(color.copy(alpha = (0.40f * pulsePhase).coerceIn(0.1f, 0.65f)), Color.Transparent),
            center = center,
            radius = radius
        ),
        radius = radius,
        center = center
    )
}

internal fun DrawScope.drawCachedFlowTrack(
    track: CachedFlowTrack,
    flowAlpha: Float,
    flowPhase: Float,
    minDim: Float
) {
    val activeColor = track.color.copy(alpha = flowAlpha)
    drawPath(
        path = track.path,
        color = activeColor.copy(alpha = 0.38f),
        style = Stroke(width = 2.6f, cap = StrokeCap.Round)
    )
    val len = track.length
    if (len <= 0f) return
    val phase = (flowPhase + track.phaseOffset) % 1f
    for (offset in listOf(0f, 0.5f)) {
        val dist = ((phase + offset) % 1f) * len
        val pos = track.measure.getPosition(dist)
        drawCircle(
            color = activeColor.copy(alpha = 0.50f),
            radius = minDim * 0.015f,
            center = pos
        )
        drawCircle(
            color = Color.White,
            radius = minDim * 0.007f,
            center = pos
        )
    }
}

