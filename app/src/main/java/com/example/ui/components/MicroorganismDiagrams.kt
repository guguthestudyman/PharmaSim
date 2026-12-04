package com.example.ui.components

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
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
import com.example.data.model.TherapeuticArea
import com.example.ui.theme.AmberEnzyme
import com.example.ui.theme.BioEmerald
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.NeuralIndigo
import com.example.ui.theme.OncologyViolet
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

enum class BacteriaSubtype(val displayName: String, val shortDesc: String) {
    GRAM_POSITIVA("Gram-Positiva", "Peptidoglicano espesso sem membrana externa (MRSA/Streptococcus)"),
    GRAM_NEGATIVA("Gram-Negativa", "Membrana externa (LPS) + porinas OmpF + periplasma"),
    MICOBACTERIA(
        "Mycobacterium tuberculosis",
        "Bacilo Álcool-Ácido Resistente (BAAR): ácidos micólicos, Cord Factor, Ddn/F420 & ATP Sintase"
    ),
    HELICOBACTER_PYLORI("Helicobacter pylori", "Bacilo espiralado flagelado + Urease (escudo NH₃)"),
    CLOSTRIDIOIDES_DIFFICILE("Clostridioides difficile", "Anaeróbio formador de endósporos + toxinas TcdA/B"),
    TREPONEMA_PALLIDUM("Treponema pallidum", "Espiroqueta helicoidal com endoflagelos periplasmáticos"),
    PSEUDOMONAS_AERUGINOSA("Pseudomonas aeruginosa", "Biofilme alginato + porina OprD + bomba MexAB"),
    MYCOPLASMA_ATIPICA("Atípica (Mycoplasma)", "Sem parede de peptidoglicano (intrínseca anti-β-lactâmicos)")
}

enum class ProtozoaSubtype(val displayName: String, val shortDesc: String) {
    GIARDIA_LAMBLIA("Giardia lamblia", "Trofozoíto binucleado com 8 flagelos, disco ventral & PFOR"),
    PLASMODIUM_FALCIPARUM("Plasmodium falciparum", "Vacúolo digestivo ácido com cristal de hemozoína & Fe²⁺"),
    LEISHMANIA_TRYPANOSOMA("Trypanosoma / Leishmania", "Cinetoplasto (kDNA), membrana ondulante & NTR-I"),
    TOXOPLASMA_GONDII("Toxoplasma gondii", "Taquizoíto falciforme com conoide apical & DHFR")
}

enum class FungusSubtype(val displayName: String, val shortDesc: String) {
    LEVEDURA("Levedura (Candida)", "Célula ovóide gemulante com parede 1,3-β-glucana"),
    FILAMENTOSO("Filamentoso (Aspergillus)", "Hifa septada ramificada com Spitzenkörper apical"),
    DIMORFICO_DERMATOFITO("Dermatófito (Trichophyton)", "Hifa queratinofílica + via Esqualeno Epoxidase")
}

enum class VirusSubtype(val displayName: String, val shortDesc: String) {
    HERPESVIRUS("Herpesvírus (HSV/VZV)", "Envelope + capsídeo icosaédrico + Timidina Quinase viral"),
    INFLUENZA_CORONAVIRUS("Influenza / SARS-CoV-2", "RNA viral + espículas NA/Spike & Protease Mpro"),
    RETROVIRUS_HIV("Retrovírus (HIV)", "Envelope gp120 + capsídeo cônico + Integrase 2x Mg²⁺"),
    HEPATITE_HCV("Hepatite C (HCV)", "Flavivírus hepatotrópico + RNA Polimerase NS5B")
}

enum class HelminthSubtype(val displayName: String, val shortDesc: String) {
    NEMATODEO("Nematódeo (Ascaris/Strongyloides)", "Corpo cilíndrico anelado + β-tubulina & canais GluCl"),
    PLATELMINTO("Platelminto (Schistosoma/Taenia)", "Corpo achatado com ventosas & canais Ca²⁺ tegumentares")
}

fun resolveBacteriaSubtype(drug: DrugEntity?): BacteriaSubtype {
    if (drug == null) return BacteriaSubtype.MICOBACTERIA
    val primaryText = "${drug.id} ${drug.name} ${drug.drugClass} ${drug.molecularTarget}".lowercase()
    val fullText = "$primaryText ${drug.clinicalIndications}".lowercase()
    return when {
        "pylori" in primaryText || "urease" in primaryText || "bismuto" in primaryText || "helicobacter" in primaryText ->
            BacteriaSubtype.HELICOBACTER_PYLORI
        "difficile" in primaryText || "fidaxomicin" in primaryText || "d-ala-d-ala" in primaryText ->
            BacteriaSubtype.CLOSTRIDIOIDES_DIFFICILE
        "treponema" in primaryText || "sífilis" in primaryText || "espiroqueta" in primaryText || "penicilina_g" in primaryText ->
            BacteriaSubtype.TREPONEMA_PALLIDUM
        "pseudomonas" in primaryText || "piperacilina" in primaryText || "oprd" in primaryText || "biofilme" in primaryText ->
            BacteriaSubtype.PSEUDOMONAS_AERUGINOSA
        drug.resolvedArea() == TherapeuticArea.TUBERCULOSE ||
            "tuberculosis" in fullText || "micobacter" in fullText ||
            "micólico" in fullText || "ddn" in fullText || "katg" in fullText || "pretomanid" in fullText ||
            "bedaquil" in fullText || "delamanid" in fullText || "isoniazid" in fullText ||
            "rifamp" in fullText || "etambutol" in fullText || "pirazinamida" in fullText ->
            BacteriaSubtype.MICOBACTERIA
        "mycoplasma" in fullText || "atípica" in fullText || "azitromicina" in primaryText || "doxiciclina" in primaryText ->
            BacteriaSubtype.MYCOPLASMA_ATIPICA
        "gram-neg" in fullText || "porina" in fullText || "carbapen" in fullText ||
            "cefalosporina" in fullText || "fluoroquinolona" in fullText || "meropenem" in fullText ||
            "ciprofloxacino" in fullText || "ceftriaxona" in fullText -> BacteriaSubtype.GRAM_NEGATIVA
        else -> BacteriaSubtype.GRAM_POSITIVA
    }
}

fun resolveProtozoaSubtype(drug: DrugEntity?): ProtozoaSubtype {
    if (drug == null) return ProtozoaSubtype.GIARDIA_LAMBLIA
    val text = "${drug.id} ${drug.name} ${drug.molecularTarget} ${drug.clinicalIndications}".lowercase()
    return when {
        "giardia" in text || "pfor" in text || "metronidazol" in text || "nitazoxanida" in text -> ProtozoaSubtype.GIARDIA_LAMBLIA
        "trypanosoma" in text || "chagas" in text || "leishmania" in text || "cinetoplasto" in text -> ProtozoaSubtype.LEISHMANIA_TRYPANOSOMA
        "toxoplasm" in text || "pirimetamina" in text -> ProtozoaSubtype.TOXOPLASMA_GONDII
        else -> ProtozoaSubtype.PLASMODIUM_FALCIPARUM
    }
}

fun resolveFungusSubtype(drug: DrugEntity?): FungusSubtype {
    if (drug == null) return FungusSubtype.LEVEDURA
    val text = "${drug.id} ${drug.name} ${drug.drugClass} ${drug.molecularTarget} ${drug.clinicalIndications}".lowercase()
    return when {
        "terbinafina" in text || "esqualeno" in text || "trichophyton" in text || "onicomicose" in text ->
            FungusSubtype.DIMORFICO_DERMATOFITO
        "aspergil" in text || "mucor" in text ||
            "cetoconazol" in text || "voriconazol" in text || "itraconazol" in text ->
            FungusSubtype.FILAMENTOSO
        else -> FungusSubtype.LEVEDURA
    }
}

fun resolveVirusSubtype(drug: DrugEntity?): VirusSubtype {
    if (drug == null) return VirusSubtype.INFLUENZA_CORONAVIRUS
    val text = "${drug.id} ${drug.name} ${drug.molecularTarget} ${drug.clinicalIndications}".lowercase()
    return when {
        "sofosbuvir" in text || "ns5b" in text || "hepatite" in text -> VirusSubtype.HEPATITE_HCV
        "dolutegravir" in text || "integrase" in text || "hiv" in text -> VirusSubtype.RETROVIRUS_HIV
        "oseltamivir" in text || "nirmatrelvir" in text || "mpro" in text || "influenza" in text || "covid" in text -> VirusSubtype.INFLUENZA_CORONAVIRUS
        else -> VirusSubtype.HERPESVIRUS
    }
}

fun resolveHelminthSubtype(drug: DrugEntity?): HelminthSubtype {
    if (drug == null) return HelminthSubtype.NEMATODEO
    val text = "${drug.id} ${drug.name} ${drug.molecularTarget} ${drug.clinicalIndications}".lowercase()
    return if ("praziquantel" in text || "schistosoma" in text || "taenia" in text || "platelminto" in text) {
        HelminthSubtype.PLATELMINTO
    } else {
        HelminthSubtype.NEMATODEO
    }
}

internal fun DrawScope.drawOutcomeBanner(
    tm: TextMeasurer,
    text: String,
    center: Offset,
    accent: Color,
    intensity: Float
) {
    if (intensity <= 0.12f) return
    val measured = tm.measure(
        text = "✓ $text",
        style = TextStyle(color = Color.White.copy(alpha = intensity), fontSize = 9.5.sp, fontWeight = FontWeight.Bold)
    )
    val bw = measured.size.width + 16f
    val bh = measured.size.height + 8f
    val topLeft = Offset(
        x = (center.x - bw / 2f).coerceIn(8f, (size.width - bw - 8f).coerceAtLeast(8f)),
        y = (center.y - bh / 2f).coerceIn(24f, (size.height - bh - 24f).coerceAtLeast(24f))
    )
    drawRoundRect(
        color = Color(0xD906131F).copy(alpha = intensity * 0.92f),
        topLeft = topLeft,
        size = Size(bw, bh),
        cornerRadius = CornerRadius(8f, 8f)
    )
    drawRoundRect(
        color = accent.copy(alpha = intensity),
        topLeft = topLeft,
        size = Size(bw, bh),
        cornerRadius = CornerRadius(8f, 8f),
        style = Stroke(1.6f)
    )
    drawText(measured, topLeft = Offset(topLeft.x + 8f, topLeft.y + 4f))
}

private fun DrawScope.drawMicroLabel(
    tm: TextMeasurer,
    text: String,
    pos: Offset,
    color: Color
) {
    drawText(
        textMeasurer = tm,
        text = text,
        topLeft = Offset(pos.x.coerceIn(8f, (size.width - 140f).coerceAtLeast(8f)), pos.y.coerceIn(20f, size.height - 18f)),
        style = TextStyle(color = color, fontSize = 9.5.sp, fontWeight = FontWeight.Bold)
    )
}

internal fun DrawScope.drawBacteriaBySubtype(
    subtype: BacteriaSubtype,
    profile: MechanismVisualProfile,
    w: Float,
    h: Float,
    minD: Float,
    progress: Float,
    outcome: Float,
    tm: TextMeasurer
) {
    when (subtype) {
        BacteriaSubtype.GRAM_POSITIVA -> drawBacteriaGramPositiva(profile, w, h, minD, progress, outcome, tm)
        BacteriaSubtype.GRAM_NEGATIVA -> drawBacteriaGramNegativa(profile, w, h, minD, progress, outcome, tm)
        BacteriaSubtype.MICOBACTERIA -> drawBacteriaMicobacteria(profile, w, h, minD, progress, outcome, tm)
        BacteriaSubtype.HELICOBACTER_PYLORI -> drawBacteriaHelicobacterPylori(profile, w, h, minD, progress, outcome, tm)
        BacteriaSubtype.CLOSTRIDIOIDES_DIFFICILE -> drawBacteriaClostridioides(profile, w, h, minD, progress, outcome, tm)
        BacteriaSubtype.TREPONEMA_PALLIDUM -> drawBacteriaTreponema(profile, w, h, minD, progress, outcome, tm)
        BacteriaSubtype.PSEUDOMONAS_AERUGINOSA -> drawBacteriaPseudomonas(profile, w, h, minD, progress, outcome, tm)
        BacteriaSubtype.MYCOPLASMA_ATIPICA -> drawBacteriaMycoplasma(profile, w, h, minD, progress, outcome, tm)
    }
}

// BACTÉRIA 1: GRAM-POSITIVA — Lise osmótica da parede de peptidoglicano / bloqueio molecular
private fun DrawScope.drawBacteriaGramPositiva(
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
    val rx = minD * 0.34f * (1f + 0.05f * outcome)
    val ry = minD * 0.30f * (1f + 0.05f * outcome)
    val gramViolet = Color(0xFFA855F7)

    // Thick multilayer peptidoglycan cell wall (fades & fractures on osmotic lysis)
    drawOval(gramViolet.copy(alpha = 0.16f * (1f - 0.55f * outcome)), Offset(cx - rx, cy - ry), Size(rx * 2, ry * 2))
    drawOval(
        gramViolet.copy(alpha = 1f - 0.35f * outcome),
        Offset(cx - rx, cy - ry),
        Size(rx * 2, ry * 2),
        style = Stroke(
            width = 11f,
            pathEffect = if (outcome > 0.25f) PathEffect.dashPathEffect(floatArrayOf(22f, 12f * outcome)) else null
        )
    )

    for (i in 0 until 10) {
        val a = (i * 36.0) * PI / 180.0
        val sx = cx + rx * 0.88f * cos(a).toFloat()
        val sy = cy + ry * 0.88f * sin(a).toFloat()
        val ex = cx + rx * 1.10f * cos(a).toFloat()
        val ey = cy + ry * 1.10f * sin(a).toFloat()
        drawLine(AmberEnzyme.copy(alpha = 1f - 0.5f * outcome), Offset(sx, sy), Offset(ex, ey), strokeWidth = 2.4f, cap = StrokeCap.Round)
    }

    drawOval(
        ElectricCyan.copy(alpha = 1f - 0.45f * outcome),
        Offset(cx - rx * 0.80f, cy - ry * 0.80f),
        Size(rx * 1.6f, ry * 1.6f),
        style = Stroke(2.5f)
    )

    // PBP target capped by drug complex
    drawRoundRect(
        if (progress > 0.35f) BioEmerald else CrimsonAlert,
        Offset(cx - rx * 0.88f, cy - 12f),
        Size(16f, 24f),
        CornerRadius(4f, 4f)
    )
    drawOval(NeuralIndigo.copy(alpha = 1f - 0.4f * outcome), Offset(cx - rx * 0.35f, cy - ry * 0.30f), Size(rx * 0.70f, ry * 0.55f), style = Stroke(2.5f))
    drawCircle(BioEmerald, 8f, Offset(cx + rx * 0.42f, cy - 14f))
    drawCircle(BioEmerald, 8f, Offset(cx + rx * 0.36f, cy + 20f))

    // Osmotic lysis shockwave & intracellular leakage on successful completion
    if (outcome > 0.15f) {
        for (i in 0 until 6) {
            val a = (i * 60.0 + 15.0) * PI / 180.0
            val r0 = minD * 0.25f
            val r1 = r0 + minD * 0.18f * outcome
            drawLine(
                CrimsonAlert.copy(alpha = 0.85f * outcome),
                Offset(cx + r0 * cos(a).toFloat(), cy + r0 * sin(a).toFloat()),
                Offset(cx + r1 * cos(a).toFloat(), cy + r1 * sin(a).toFloat()),
                strokeWidth = 3f,
                cap = StrokeCap.Round
            )
        }
    }

    drawMicroLabel(tm, "Gram (+): Peptidoglicano Espesso + Ác. Teicoico", Offset(cx - rx, cy - ry - 22f), gramViolet)
    drawMicroLabel(tm, "${profile.targetLabel} • ${profile.reactantLabel}", Offset(cx - rx, cy + ry + 6f), AmberEnzyme)
    drawMicrobeMechanismOverlay(profile, w, h, minD, progress, outcome, tm)
    drawOutcomeBanner(tm, profile.outcomeBanner, Offset(cx, cy), BioEmerald, outcome)
}

// BACTÉRIA 2: GRAM-NEGATIVA — Entrada pelas porinas + ruptura periplasmática / alvo específico
private fun DrawScope.drawBacteriaGramNegativa(
    profile: MechanismVisualProfile,
    w: Float,
    h: Float,
    minD: Float,
    progress: Float,
    outcome: Float,
    tm: TextMeasurer
) {
    val bx = w * 0.24f
    val by = h * 0.29f
    val bw = w * 0.64f
    val bh = h * 0.44f
    val pinkGramNeg = Color(0xFFF43F5E)

    drawRoundRect(pinkGramNeg.copy(alpha = 0.12f * (1f - 0.5f * outcome)), Offset(bx, by), Size(bw, bh), CornerRadius(bh / 2f, bh / 2f))
    drawRoundRect(
        pinkGramNeg.copy(alpha = 1f - 0.35f * outcome),
        Offset(bx, by),
        Size(bw, bh),
        CornerRadius(bh / 2f, bh / 2f),
        style = Stroke(4.5f, pathEffect = if (outcome > 0.3f) PathEffect.dashPathEffect(floatArrayOf(24f, 10f * outcome)) else null)
    )

    for (i in 0..8) {
        val lx = bx + 28f + i * ((bw - 56f) / 8f)
        drawLine(pinkGramNeg, Offset(lx, by), Offset(lx, by - 11f), strokeWidth = 2f, cap = StrokeCap.Round)
    }

    val porinColor = if (progress > 0.30f) BioEmerald else ElectricCyan
    drawRoundRect(porinColor, Offset(bx + bw * 0.24f, by - 6f), Size(20f, 14f), CornerRadius(4f, 4f))
    drawRoundRect(porinColor, Offset(bx + bw * 0.64f, by - 6f), Size(20f, 14f), CornerRadius(4f, 4f))

    drawRoundRect(
        AmberEnzyme.copy(alpha = 1f - 0.5f * outcome),
        Offset(bx + 12f, by + 12f),
        Size(bw - 24f, bh - 24f),
        CornerRadius((bh - 24f) / 2f, (bh - 24f) / 2f),
        style = Stroke(2.2f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f)))
    )
    drawRoundRect(
        BioEmerald.copy(alpha = 1f - 0.4f * outcome),
        Offset(bx + 22f, by + 22f),
        Size(bw - 44f, bh - 44f),
        CornerRadius((bh - 44f) / 2f, (bh - 44f) / 2f),
        style = Stroke(2.5f)
    )

    // DNA Gyrase cleavage upon outcome
    drawOval(
        OncologyViolet,
        Offset(bx + bw * 0.22f, by + bh * 0.34f),
        Size(bw * 0.32f, bh * 0.32f),
        style = Stroke(2.8f, pathEffect = if (outcome > 0.2f) PathEffect.dashPathEffect(floatArrayOf(10f, 8f * outcome)) else null)
    )
    drawCircle(AmberEnzyme.copy(alpha = (0.4f + 0.5f * progress).coerceAtMost(1f)), 7f, Offset(bx + bw * 0.45f, by + 13f))

    drawMicroLabel(tm, "Gram (-): Memb. Externa (LPS) + Porinas OmpF", Offset(bx, by - 26f), pinkGramNeg)
    drawMicroLabel(tm, "${profile.targetLabel} • ${profile.reactantLabel}", Offset(bx, by + bh + 6f), ElectricCyan)
    drawMicrobeMechanismOverlay(profile, w, h, minD, progress, outcome, tm)
    drawOutcomeBanner(tm, profile.outcomeBanner, Offset(bx + bw * 0.52f, by + bh * 0.5f), BioEmerald, outcome)
}

// BACTÉRIA 3: MYCOBACTERIUM TUBERCULOSIS (BAAR) — Cord Factor, Ácidos Micólicos, Ddn/F420 & ATP Sintase F0F1
private fun DrawScope.drawBacteriaMicobacteria(
    profile: MechanismVisualProfile,
    w: Float,
    h: Float,
    minD: Float,
    progress: Float,
    outcome: Float,
    tm: TextMeasurer
) {
    val bx = w * 0.24f
    val by = h * 0.29f
    val bw = w * 0.64f
    val bh = h * 0.44f
    val mTbGreen = BioEmerald

    // Outer waxy Cord Factor (Trehalose Dimycolate) capsule halo
    drawRoundRect(
        mTbGreen.copy(alpha = 0.08f * (1f - 0.6f * outcome)),
        Offset(bx - 8f, by - 8f),
        Size(bw + 16f, bh + 16f),
        CornerRadius((bh + 16f) / 2f, (bh + 16f) / 2f),
        style = Stroke(2.2f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f)))
    )

    // Cord-like filamentous lipid protrusions (mycolic acid cord factor)
    for (i in 0..7) {
        val fx = bx + 26f + i * ((bw - 52f) / 7f)
        val wave = sin(progress * 3.0 + i * 0.9).toFloat() * 3f * (1f - outcome)
        drawLine(
            mTbGreen.copy(alpha = 0.55f * (1f - 0.5f * outcome)),
            Offset(fx, by),
            Offset(fx + wave, by - 9f),
            strokeWidth = 2f,
            cap = StrokeCap.Round
        )
        drawLine(
            mTbGreen.copy(alpha = 0.55f * (1f - 0.5f * outcome)),
            Offset(fx, by + bh),
            Offset(fx - wave, by + bh + 9f),
            strokeWidth = 2f,
            cap = StrokeCap.Round
        )
    }

    // Dense Mycolic Acid wall (fractures as Ddn/InhA/Emb inhibition completes)
    drawRoundRect(mTbGreen.copy(alpha = 0.14f * (1f - 0.5f * outcome)), Offset(bx, by), Size(bw, bh), CornerRadius(bh / 2f, bh / 2f))
    drawRoundRect(
        mTbGreen.copy(alpha = 1f - 0.35f * outcome),
        Offset(bx, by),
        Size(bw, bh),
        CornerRadius(bh / 2f, bh / 2f),
        style = Stroke(7.5f, pathEffect = if (outcome > 0.22f) PathEffect.dashPathEffect(floatArrayOf(24f, 12f * outcome)) else null)
    )

    // Arabinogalactan + Peptidoglycan layer
    drawRoundRect(
        AmberEnzyme.copy(alpha = 1f - 0.45f * outcome),
        Offset(bx + 12f, by + 12f),
        Size(bw - 24f, bh - 24f),
        CornerRadius((bh - 22f) / 2f, (bh - 22f) / 2f),
        style = Stroke(3f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(11f, 5f)))
    )

    // Inner cytoplasmic membrane
    drawRoundRect(
        ElectricCyan.copy(alpha = 1f - 0.35f * outcome),
        Offset(bx + 22f, by + 22f),
        Size(bw - 44f, bh - 44f),
        CornerRadius((bh - 42f) / 2f, (bh - 42f) / 2f),
        style = Stroke(2.2f)
    )

    // Circular chromosomal DNA / rpoB RNAP complex
    drawOval(OncologyViolet, Offset(bx + bw * 0.18f, by + bh * 0.30f), Size(bw * 0.32f, bh * 0.40f), style = Stroke(2.8f))

    // F0F1 ATP Synthase rotor subunit c embedded on membrane (bottom right)
    val atpCenter = Offset(bx + bw * 0.72f, by + bh - 22f)
    drawCircle(ElectricCyan.copy(alpha = 0.28f), 11f, atpCenter)
    drawCircle(if (outcome > 0.4f) CrimsonAlert else ElectricCyan, 11f, atpCenter, style = Stroke(2.4f))

    // Ddn/KatG nitric oxide / radical burst growing through stage 2 -> 3
    val burstCenter = Offset(bx + bw * 0.66f, by + bh * 0.47f)
    val burstScale = ((progress - 0.25f) / 0.75f).coerceIn(0f, 1f)
    drawCircle(CrimsonAlert.copy(alpha = 0.25f + 0.45f * burstScale), 11f + 15f * burstScale, burstCenter)
    drawCircle(AmberEnzyme, 7.5f, burstCenter)

    drawMicroLabel(tm, "Mycobacterium tuberculosis (BAAR): Ác. Micólicos + Cord Factor", Offset(bx, by - 25f), mTbGreen)
    drawMicroLabel(tm, "${profile.targetLabel} → ${profile.reactantLabel}", Offset(bx, by + bh + 11f), AmberEnzyme)
    drawMicrobeMechanismOverlay(profile, w, h, minD, progress, outcome, tm)
    drawOutcomeBanner(tm, profile.outcomeBanner, Offset(bx + bw * 0.5f, by + bh * 0.5f), BioEmerald, outcome)
}

internal fun DrawScope.drawFungoBySubtype(
    subtype: FungusSubtype,
    profile: MechanismVisualProfile,
    w: Float,
    h: Float,
    minD: Float,
    progress: Float,
    outcome: Float,
    tm: TextMeasurer
) {
    when (subtype) {
        FungusSubtype.LEVEDURA -> drawFungoLevedura(profile, w, h, minD, progress, outcome, tm)
        FungusSubtype.FILAMENTOSO -> drawFungoFilamentoso(profile, w, h, minD, progress, outcome, tm)
        FungusSubtype.DIMORFICO_DERMATOFITO -> drawFungoDermatofito(profile, w, h, minD, progress, outcome, tm)
    }
}

// FUNGO 1: LEVEDURA — Poros poliênicos / bloqueio CYP51 / ruptura de 1,3-β-glucana
private fun DrawScope.drawFungoLevedura(
    profile: MechanismVisualProfile,
    w: Float,
    h: Float,
    minD: Float,
    progress: Float,
    outcome: Float,
    tm: TextMeasurer
) {
    val cx = w * 0.50f
    val cy = h * 0.54f
    val rx = minD * 0.28f
    val ry = minD * 0.23f

    drawOval(AmberEnzyme.copy(alpha = 0.16f * (1f - 0.45f * outcome)), Offset(cx - rx, cy - ry), Size(rx * 2, ry * 2))
    drawOval(
        AmberEnzyme.copy(alpha = 1f - 0.35f * outcome),
        Offset(cx - rx, cy - ry),
        Size(rx * 2, ry * 2),
        style = Stroke(7.5f, pathEffect = if (outcome > 0.25f) PathEffect.dashPathEffect(floatArrayOf(22f, 10f * outcome)) else null)
    )

    // Budding daughter cell shrinks/arrests on outcome
    val budX = cx + rx * 0.98f
    val budY = cy - ry * 0.48f
    val budR = minD * 0.12f * (1f - 0.20f * outcome)
    drawCircle(AmberEnzyme.copy(alpha = 0.16f), budR, Offset(budX, budY))
    drawCircle(AmberEnzyme, budR, Offset(budX, budY), style = Stroke(5.5f))
    drawCircle(BioEmerald, budR * 0.78f, Offset(budX, budY), style = Stroke(2f))

    drawOval(BioEmerald, Offset(cx - rx * 0.83f, cy - ry * 0.83f), Size(rx * 1.66f, ry * 1.66f), style = Stroke(2.8f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(9f, 5f))))
    drawCircle(NeuralIndigo.copy(alpha = 0.35f), minD * 0.09f, Offset(cx - 10f, cy))
    drawCircle(NeuralIndigo, minD * 0.09f, Offset(cx - 10f, cy), style = Stroke(2.5f))

    // Polyene / membrane pore & K+ ion efflux droplets at completion
    val porePos = Offset(cx - rx * 0.83f, cy)
    drawCircle(CrimsonAlert, 7f + 5f * progress, porePos)
    if (outcome > 0.1f) {
        for (k in 0..2) {
            val dx = -18f * (k + 1) * outcome
            val dy = (k - 1) * 14f * outcome
            drawCircle(AmberEnzyme.copy(alpha = outcome), 4.5f, Offset(porePos.x + dx, porePos.y + dy))
        }
    }

    drawMicroLabel(tm, "Levedura: Parede 1,3-β-Glucana + Brotamento", Offset(cx - rx, cy - ry - 22f), AmberEnzyme)
    drawMicroLabel(tm, "${profile.targetLabel} • ${profile.reactantLabel}", Offset(cx - rx, cy + ry + 6f), BioEmerald)
    drawMicrobeMechanismOverlay(profile, w, h, minD, progress, outcome, tm)
    drawOutcomeBanner(tm, profile.outcomeBanner, Offset(cx, cy), BioEmerald, outcome)
}

// FUNGO 2: FILAMENTOSO — Colapso do Spitzenkörper apical e ruptura da hifa septada
private fun DrawScope.drawFungoFilamentoso(
    profile: MechanismVisualProfile,
    w: Float,
    h: Float,
    minD: Float,
    progress: Float,
    outcome: Float,
    tm: TextMeasurer
) {
    val startX = w * 0.18f
    val endX = w * 0.84f
    val midY = h * 0.56f
    val halfH = minD * 0.11f

    val hypha = Path().apply {
        moveTo(startX, midY - halfH)
        lineTo(endX - halfH, midY - halfH)
        cubicTo(endX + 10f, midY - halfH, endX + 10f, midY + halfH, endX - halfH, midY + halfH)
        lineTo(startX, midY + halfH)
        close()
    }
    drawPath(hypha, AmberEnzyme.copy(alpha = 0.16f * (1f - 0.5f * outcome)))
    drawPath(
        hypha,
        AmberEnzyme.copy(alpha = 1f - 0.35f * outcome),
        style = Stroke(
            5.5f,
            join = StrokeJoin.Round,
            pathEffect = if (outcome > 0.25f) PathEffect.dashPathEffect(floatArrayOf(20f, 10f * outcome)) else null
        )
    )

    val branch = Path().apply {
        moveTo(w * 0.45f, midY - halfH)
        cubicTo(w * 0.48f, midY - halfH * 2.2f, w * 0.56f, midY - halfH * 2.6f, w * 0.65f, midY - halfH * 2.4f)
        cubicTo(w * 0.67f, midY - halfH * 1.9f, w * 0.57f, midY - halfH * 1.7f, w * 0.53f, midY - halfH)
    }
    drawPath(branch, AmberEnzyme.copy(alpha = 0.14f))
    drawPath(branch, AmberEnzyme.copy(alpha = 1f - 0.4f * outcome), style = Stroke(4.5f, cap = StrokeCap.Round))

    drawLine(BioEmerald, Offset(startX + 10f, midY - halfH + 8f), Offset(endX - halfH, midY - halfH + 8f), strokeWidth = 2.2f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 5f)))
    drawLine(BioEmerald, Offset(startX + 10f, midY + halfH - 8f), Offset(endX - halfH, midY + halfH - 8f), strokeWidth = 2.2f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 5f)))

    listOf(w * 0.34f, w * 0.52f, w * 0.70f).forEachIndexed { idx, sx ->
        drawLine(AmberEnzyme, Offset(sx, midY - halfH), Offset(sx, midY - 6f), strokeWidth = 3f)
        drawLine(AmberEnzyme, Offset(sx, midY + 6f), Offset(sx, midY + halfH), strokeWidth = 3f)
        drawCircle(NeuralIndigo.copy(alpha = 0.75f * (1f - 0.4f * outcome)), 8f, Offset(sx - w * 0.08f, midY))
        if (idx == 1) drawCircle(NeuralIndigo.copy(alpha = 0.75f * (1f - 0.4f * outcome)), 7f, Offset(sx + w * 0.08f, midY - 4f))
    }

    // Spitzenkörper apical arrest: active glow diminishes into blocked cap
    val tipPos = Offset(endX - 12f, midY)
    drawCircle(CrimsonAlert.copy(alpha = (1f - 0.65f * outcome) * 0.75f), 14f * (1f - 0.45f * outcome), tipPos)
    drawCircle(if (outcome > 0.5f) BioEmerald else ElectricCyan, 6f, tipPos)

    drawMicroLabel(tm, "Hifa Septada Ramificada (Quitina / Glucana / CYP51)", Offset(startX, midY - halfH * 2.9f), AmberEnzyme)
    drawMicroLabel(tm, "${profile.targetLabel} • ${profile.reactantLabel}", Offset(startX, midY + halfH + 10f), ElectricCyan)
    drawMicrobeMechanismOverlay(profile, w, h, minD, progress, outcome, tm)
    drawOutcomeBanner(tm, profile.outcomeBanner, Offset((startX + endX) * 0.5f, midY), BioEmerald, outcome)
}

// 4. HELMINTO REALISTA — Movimento cessa progressivamente (paralisia flácida) + despolimerização β-tubulina
internal fun DrawScope.drawRealisticHelminto(
    profile: MechanismVisualProfile,
    w: Float,
    h: Float,
    minD: Float,
    progress: Float,
    outcome: Float,
    tm: TextMeasurer
) {
    // Motion dampens smoothly to 0 as paralysis completes!
    val motility = (1f - outcome).coerceIn(0f, 1f)
    val sway = sin(progress * 4.0 * PI).toFloat() * 11f * motility
    val head = Offset(w * 0.20f, h * 0.54f - sway * 0.4f)
    val mid1 = Offset(w * 0.38f, h * 0.36f + sway * 0.6f)
    val mid2 = Offset(w * 0.62f, h * 0.68f - sway * 0.6f)
    val tail = Offset(w * 0.84f, h * 0.44f + sway * 0.4f)

    val bodyContour = Path().apply {
        moveTo(head.x - 10f, head.y)
        cubicTo(head.x + 8f, head.y - 26f, mid1.x - 20f, mid1.y - 32f, mid1.x + 18f, mid1.y - 28f)
        cubicTo(w * 0.52f, h * 0.32f, mid2.x - 30f, mid2.y - 34f, mid2.x + 18f, mid2.y - 26f)
        cubicTo(w * 0.74f, h * 0.66f, tail.x - 28f, tail.y + 8f, tail.x + 10f, tail.y)
        cubicTo(tail.x - 26f, tail.y + 26f, mid2.x + 28f, mid2.y + 28f, mid2.x - 10f, mid2.y + 26f)
        cubicTo(w * 0.48f, h * 0.68f, mid1.x + 22f, mid1.y + 26f, mid1.x - 12f, mid1.y + 22f)
        cubicTo(head.x + 12f, head.y + 22f, head.x - 4f, head.y + 12f, head.x - 10f, head.y)
        close()
    }
    drawPath(bodyContour, BioEmerald.copy(alpha = 0.20f * (1f - 0.35f * outcome)))
    drawPath(bodyContour, BioEmerald.copy(alpha = 1f - 0.25f * outcome), style = Stroke(3.6f, join = StrokeJoin.Round))

    val spineSamples = 14
    for (i in 1 until spineSamples) {
        val t = i.toFloat() / spineSamples
        val omt = 1f - t
        val sx = omt * omt * omt * head.x + 3 * omt * omt * t * mid1.x + 3 * omt * t * t * mid2.x + t * t * t * tail.x
        val sy = omt * omt * omt * head.y + 3 * omt * omt * t * mid1.y + 3 * omt * t * t * mid2.y + t * t * t * tail.y
        val ringHalfH = (1f - abs(t - 0.45f) * 1.15f).coerceIn(0.28f, 1f) * 24f
        drawLine(BioEmerald.copy(alpha = 0.38f), Offset(sx - 3f, sy - ringHalfH), Offset(sx + 3f, sy + ringHalfH), strokeWidth = 1.6f, cap = StrokeCap.Round)
    }

    val gutPath = Path().apply {
        moveTo(head.x - 6f, head.y)
        cubicTo(mid1.x, mid1.y, mid2.x, mid2.y, tail.x - 10f, tail.y + 4f)
    }
    drawPath(gutPath, AmberEnzyme.copy(alpha = 0.85f * (1f - 0.45f * outcome)), style = Stroke(5.5f, cap = StrokeCap.Round))

    val nerveCord = Path().apply {
        moveTo(head.x + 14f, head.y + 9f)
        cubicTo(mid1.x, mid1.y + 12f, mid2.x, mid2.y + 12f, tail.x - 18f, tail.y + 10f)
    }
    drawPath(nerveCord, OncologyViolet, style = Stroke(2.4f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 4f))))
    drawOval(ElectricCyan, Offset(head.x + 12f, head.y - 12f), Size(14f, 24f), style = Stroke(2.5f))
    drawCircle(CrimsonAlert, 4.5f, Offset(head.x - 8f, head.y))

    // Microtubule β-tubulin polymer bundles depolymerize/fragment at outcome
    val bundleCenters = listOf(
        Offset(w * 0.42f, h * 0.44f + sway * 0.3f),
        Offset(w * 0.58f, h * 0.58f - sway * 0.3f)
    )
    bundleCenters.forEach { bc ->
        for (k in -1..1) {
            drawLine(
                color = if (outcome > 0.4f) CrimsonAlert.copy(alpha = 0.75f) else ElectricCyan,
                start = Offset(bc.x - 14f, bc.y + k * 5f - 4f),
                end = Offset(bc.x + 14f * (1f - 0.55f * outcome), bc.y + k * 5f + 4f),
                strokeWidth = 2.2f,
                cap = StrokeCap.Round
            )
        }
    }

    drawMicroLabel(tm, "Cutícula Anelada • Anel Nervoso & Microtúbulos β-Tubulina", Offset(w * 0.16f, h * 0.16f), ElectricCyan)
    drawMicroLabel(tm, "${profile.targetLabel} • ${profile.reactantLabel}", Offset(w * 0.18f, h * 0.82f), AmberEnzyme)
    drawMicrobeMechanismOverlay(profile, w, h, minD, progress, outcome, tm)
    drawOutcomeBanner(tm, profile.outcomeBanner, Offset(w * 0.54f, h * 0.52f), BioEmerald, outcome)
}
