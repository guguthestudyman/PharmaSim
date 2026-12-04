package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import com.example.data.model.DrugEntity
import com.example.data.model.TargetCellType
import com.example.ui.components.BacteriaSubtype
import com.example.ui.components.FungusSubtype
import com.example.ui.components.HelminthSubtype
import com.example.ui.components.ProtozoaSubtype
import com.example.ui.components.TargetCellDiagramCanvas
import com.example.ui.components.VirusSubtype
import com.example.ui.components.resolveBacteriaSubtype
import com.example.ui.components.resolveFungusSubtype
import com.example.ui.components.resolveHelminthSubtype
import com.example.ui.components.resolveMechanismVisualProfile
import com.example.ui.components.resolveProtozoaSubtype
import com.example.ui.components.resolveVirusSubtype
import com.example.ui.theme.AmberEnzyme
import com.example.ui.theme.BioEmerald
import com.example.ui.theme.ElectricCyan

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TargetCellsScreen(
    drugs: List<DrugEntity>,
    selectedDrug: DrugEntity?,
    selectedCellType: TargetCellType,
    onSelectCellType: (TargetCellType) -> Unit,
    onSelectDrug: (DrugEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val drugsForCell = remember(drugs, selectedCellType) {
        drugs.filter { it.resolvedCellType() == selectedCellType }
    }
    val activeDrug = if (selectedDrug?.resolvedCellType() == selectedCellType) {
        selectedDrug
    } else {
        drugsForCell.firstOrNull() ?: selectedDrug
    }

    var bacteriaSubtype by remember { mutableStateOf(resolveBacteriaSubtype(activeDrug)) }
    var protozoaSubtype by remember { mutableStateOf(resolveProtozoaSubtype(activeDrug)) }
    var fungusSubtype by remember { mutableStateOf(resolveFungusSubtype(activeDrug)) }
    var virusSubtype by remember { mutableStateOf(resolveVirusSubtype(activeDrug)) }
    var helminthSubtype by remember { mutableStateOf(resolveHelminthSubtype(activeDrug)) }

    LaunchedEffect(activeDrug?.id, selectedCellType) {
        when (selectedCellType) {
            TargetCellType.BACTERIA -> bacteriaSubtype = resolveBacteriaSubtype(activeDrug)
            TargetCellType.PROTOZOARIO -> protozoaSubtype = resolveProtozoaSubtype(activeDrug)
            TargetCellType.FUNGO -> fungusSubtype = resolveFungusSubtype(activeDrug)
            TargetCellType.VIRUS -> virusSubtype = resolveVirusSubtype(activeDrug)
            TargetCellType.HELMINTO -> helminthSubtype = resolveHelminthSubtype(activeDrug)
            else -> Unit
        }
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isWide = maxWidth >= 600.dp
        val diagramHeight = if (isWide) {
            320.dp
        } else {
            (maxWidth * 0.66f).coerceIn(245.dp, 305.dp)
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "${TargetCellType.entries.size} Layouts Exclusivos de Células Humanas, Pâncreas & Microrganismos",
                style = MaterialTheme.typography.titleMedium
            )

            // Responsive Cell Selector: wraps on wide screens, smooth scroll on compact phones
            if (isWide) {
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    TargetCellType.entries.forEach { cell ->
                        FilterChip(
                            selected = cell == selectedCellType,
                            onClick = { onSelectCellType(cell) },
                            modifier = Modifier.testTag("cell_chip_${cell.name}"),
                            label = { Text(cell.displayName) }
                        )
                    }
                }
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TargetCellType.entries.forEach { cell ->
                        FilterChip(
                            selected = cell == selectedCellType,
                            onClick = { onSelectCellType(cell) },
                            modifier = Modifier.testTag("cell_chip_${cell.name}"),
                            label = { Text(cell.displayName) }
                        )
                    }
                }
            }

            if (isWide) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Column(
                        modifier = Modifier.weight(1.08f),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CellDiagramCard(
                            selectedCellType = selectedCellType,
                            drugsForCell = drugsForCell,
                            activeDrug = activeDrug,
                            bacteriaSubtype = bacteriaSubtype,
                            protozoaSubtype = protozoaSubtype,
                            fungusSubtype = fungusSubtype,
                            virusSubtype = virusSubtype,
                            helminthSubtype = helminthSubtype,
                            onSelectBacteriaSubtype = { bacteriaSubtype = it },
                            onSelectProtozoaSubtype = { protozoaSubtype = it },
                            onSelectFungusSubtype = { fungusSubtype = it },
                            onSelectVirusSubtype = { virusSubtype = it },
                            onSelectHelminthSubtype = { helminthSubtype = it },
                            diagramHeight = diagramHeight
                        )
                        CellDrugsSelectorBlock(
                            selectedCellType = selectedCellType,
                            drugsForCell = drugsForCell,
                            activeDrug = activeDrug,
                            onSelectDrug = onSelectDrug,
                            useFlowWrap = true
                        )
                    }
                    if (activeDrug != null) {
                        CellMechanismDetailsCard(
                            activeDrug = activeDrug,
                            selectedCellType = selectedCellType,
                            bacteriaSubtype = bacteriaSubtype,
                            protozoaSubtype = protozoaSubtype,
                            fungusSubtype = fungusSubtype,
                            virusSubtype = virusSubtype,
                            helminthSubtype = helminthSubtype,
                            modifier = Modifier.weight(0.92f)
                        )
                    }
                }
            } else {
                CellDiagramCard(
                    selectedCellType = selectedCellType,
                    drugsForCell = drugsForCell,
                    activeDrug = activeDrug,
                    bacteriaSubtype = bacteriaSubtype,
                    protozoaSubtype = protozoaSubtype,
                    fungusSubtype = fungusSubtype,
                    virusSubtype = virusSubtype,
                    helminthSubtype = helminthSubtype,
                    onSelectBacteriaSubtype = { bacteriaSubtype = it },
                    onSelectProtozoaSubtype = { protozoaSubtype = it },
                    onSelectFungusSubtype = { fungusSubtype = it },
                    onSelectVirusSubtype = { virusSubtype = it },
                    onSelectHelminthSubtype = { helminthSubtype = it },
                    diagramHeight = diagramHeight
                )
                CellDrugsSelectorBlock(
                    selectedCellType = selectedCellType,
                    drugsForCell = drugsForCell,
                    activeDrug = activeDrug,
                    onSelectDrug = onSelectDrug,
                    useFlowWrap = false
                )
                if (activeDrug != null) {
                    CellMechanismDetailsCard(
                        activeDrug = activeDrug,
                        selectedCellType = selectedCellType,
                        bacteriaSubtype = bacteriaSubtype,
                        protozoaSubtype = protozoaSubtype,
                        fungusSubtype = fungusSubtype,
                        virusSubtype = virusSubtype,
                        helminthSubtype = helminthSubtype,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CellDiagramCard(
    selectedCellType: TargetCellType,
    drugsForCell: List<DrugEntity>,
    activeDrug: DrugEntity?,
    bacteriaSubtype: BacteriaSubtype,
    protozoaSubtype: ProtozoaSubtype,
    fungusSubtype: FungusSubtype,
    virusSubtype: VirusSubtype,
    helminthSubtype: HelminthSubtype,
    onSelectBacteriaSubtype: (BacteriaSubtype) -> Unit,
    onSelectProtozoaSubtype: (ProtozoaSubtype) -> Unit,
    onSelectFungusSubtype: (FungusSubtype) -> Unit,
    onSelectVirusSubtype: (VirusSubtype) -> Unit,
    onSelectHelminthSubtype: (HelminthSubtype) -> Unit,
    diagramHeight: Dp
) {
    val scope = rememberCoroutineScope()
    val progressAnim = remember { Animatable(0f) }
    var isPlaying by remember { mutableStateOf(true) }
    var replayNonce by remember { mutableIntStateOf(0) }
    val mechanismProfile = remember(activeDrug) { resolveMechanismVisualProfile(activeDrug) }

    val animKey = "${activeDrug?.id}|${selectedCellType.name}|${bacteriaSubtype.name}|${protozoaSubtype.name}|${fungusSubtype.name}|${virusSubtype.name}|${helminthSubtype.name}|$replayNonce"
    var lastStartedKey by remember { mutableStateOf("") }

    LaunchedEffect(isPlaying, animKey) {
        if (lastStartedKey != animKey) {
            lastStartedKey = animKey
            progressAnim.snapTo(0f)
            if (!isPlaying) {
                isPlaying = true
                return@LaunchedEffect
            }
        }
        if (isPlaying) {
            if (progressAnim.value >= 0.99f) {
                progressAnim.snapTo(0f)
            }
            val remainingMs = ((1f - progressAnim.value) * 3200f).toInt().coerceAtLeast(250)
            progressAnim.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = remainingMs, easing = FastOutSlowInEasing)
            )
            isPlaying = false
        }
    }

    val isCompleted by remember { derivedStateOf { progressAnim.value >= 0.96f } }
    val activeStageIdx by remember {
        derivedStateOf {
            val p = progressAnim.value
            when {
                p < 0.34f -> 0
                p < 0.68f -> 1
                else -> 2
            }
        }
    }

    fun jumpToStage(stageIndex: Int) {
        val target = when (stageIndex) {
            0 -> 0.18f
            1 -> 0.52f
            else -> 1.0f
        }
        isPlaying = false
        scope.launch {
            progressAnim.animateTo(
                targetValue = target,
                animationSpec = spring(dampingRatio = 0.80f, stiffness = Spring.StiffnessMedium)
            )
        }
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = MaterialTheme.shapes.large,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outline, MaterialTheme.shapes.large)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = selectedCellType.displayName,
                        style = MaterialTheme.typography.headlineSmall,
                        color = ElectricCyan
                    )
                    Text(
                        text = "${selectedCellType.categoryLabel} • ${selectedCellType.keyOrganelle}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Surface(
                    color = BioEmerald.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "${drugsForCell.size} fármacos",
                        style = MaterialTheme.typography.labelMedium,
                        color = BioEmerald,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            when (selectedCellType) {
                TargetCellType.BACTERIA -> MicrobeSubtypeChipRow(
                    items = BacteriaSubtype.entries,
                    selected = bacteriaSubtype,
                    label = { it.displayName },
                    desc = bacteriaSubtype.shortDesc,
                    accent = BioEmerald,
                    tagPrefix = "bacteria_subtype_",
                    onSelect = onSelectBacteriaSubtype
                )
                TargetCellType.PROTOZOARIO -> MicrobeSubtypeChipRow(
                    items = ProtozoaSubtype.entries,
                    selected = protozoaSubtype,
                    label = { it.displayName },
                    desc = protozoaSubtype.shortDesc,
                    accent = ElectricCyan,
                    tagPrefix = "protozoa_subtype_",
                    onSelect = onSelectProtozoaSubtype
                )
                TargetCellType.FUNGO -> MicrobeSubtypeChipRow(
                    items = FungusSubtype.entries,
                    selected = fungusSubtype,
                    label = { it.displayName },
                    desc = fungusSubtype.shortDesc,
                    accent = AmberEnzyme,
                    tagPrefix = "fungus_subtype_",
                    onSelect = onSelectFungusSubtype
                )
                TargetCellType.VIRUS -> MicrobeSubtypeChipRow(
                    items = VirusSubtype.entries,
                    selected = virusSubtype,
                    label = { it.displayName },
                    desc = virusSubtype.shortDesc,
                    accent = ElectricCyan,
                    tagPrefix = "virus_subtype_",
                    onSelect = onSelectVirusSubtype
                )
                TargetCellType.HELMINTO -> MicrobeSubtypeChipRow(
                    items = HelminthSubtype.entries,
                    selected = helminthSubtype,
                    label = { it.displayName },
                    desc = helminthSubtype.shortDesc,
                    accent = BioEmerald,
                    tagPrefix = "helminth_subtype_",
                    onSelect = onSelectHelminthSubtype
                )
                else -> Unit
            }

            Surface(
                color = mechanismProfile.accentColor.copy(alpha = 0.12f),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, mechanismProfile.accentColor.copy(alpha = 0.35f), RoundedCornerShape(10.dp))
                    .testTag("active_mechanism_badge")
            ) {
                Text(
                    text = "Mecanismo Animado: ${mechanismProfile.title}",
                    style = MaterialTheme.typography.labelMedium,
                    color = mechanismProfile.accentColor,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(diagramHeight)
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.background)
            ) {
                val biochemSteps = remember(activeDrug) { activeDrug?.resolvedCellSteps().orEmpty() }
                TargetCellDiagramCanvas(
                    cellType = selectedCellType,
                    drugName = activeDrug?.name ?: selectedCellType.displayName,
                    progressProvider = { progressAnim.value },
                    mechanismProfile = mechanismProfile,
                    molecularFormula = activeDrug?.molecularFormula.orEmpty(),
                    biochemSteps = biochemSteps,
                    bacteriaSubtype = bacteriaSubtype,
                    protozoaSubtype = protozoaSubtype,
                    fungusSubtype = fungusSubtype,
                    virusSubtype = virusSubtype,
                    helminthSubtype = helminthSubtype,
                    onStageSelected = { idx -> jumpToStage(idx) }
                )
            }

            // Responsive animation controls: Play/Pause, Replay, Slider & Stage Chips
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(
                    onClick = {
                        if (isCompleted && !isPlaying) {
                            replayNonce++
                        } else {
                            isPlaying = !isPlaying
                        }
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .background(MaterialTheme.colorScheme.primaryContainer, CircleShape)
                        .testTag("cell_anim_play_pause_btn")
                ) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = if (isPlaying) "Pausar mecanismo" else "Reproduzir mecanismo",
                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }

                IconButton(
                    onClick = { replayNonce++ },
                    modifier = Modifier
                        .size(48.dp)
                        .background(MaterialTheme.colorScheme.surfaceVariant, CircleShape)
                        .testTag("cell_anim_replay_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.Replay,
                        contentDescription = "Repetir ação farmacológica",
                        tint = ElectricCyan
                    )
                }

                CellAnimSliderLeaf(
                    progressProvider = { progressAnim.value },
                    onScrub = { next ->
                        isPlaying = false
                        scope.launch { progressAnim.snapTo(next.coerceIn(0f, 1f)) }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("cell_anim_slider")
                )
            }

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                mechanismProfile.stageLabels.forEachIndexed { idx, label ->
                    FilterChip(
                        selected = activeStageIdx == idx,
                        onClick = { jumpToStage(idx) },
                        modifier = Modifier.testTag("cell_stage_chip_$idx"),
                        label = { Text(label, style = MaterialTheme.typography.labelSmall) }
                    )
                }
            }

            AnimatedVisibility(visible = isCompleted && activeDrug != null) {
                Surface(
                    color = BioEmerald.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, BioEmerald.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = "Desfecho concluído",
                            tint = BioEmerald,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Desfecho bem-sucedido: ${activeDrug?.cellularEffect.orEmpty()}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CellAnimSliderLeaf(
    progressProvider: () -> Float,
    onScrub: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    Slider(
        value = progressProvider(),
        onValueChange = onScrub,
        valueRange = 0f..1f,
        modifier = modifier
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CellDrugsSelectorBlock(
    selectedCellType: TargetCellType,
    drugsForCell: List<DrugEntity>,
    activeDrug: DrugEntity?,
    onSelectDrug: (DrugEntity) -> Unit,
    useFlowWrap: Boolean
) {
    if (drugsForCell.isEmpty()) return
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = "Fármacos atuantes em ${selectedCellType.displayName}",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary
        )
        if (useFlowWrap) {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                drugsForCell.forEach { d ->
                    FilterChip(
                        selected = d.id == activeDrug?.id,
                        onClick = { onSelectDrug(d) },
                        label = { Text(d.name) }
                    )
                }
            }
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                drugsForCell.forEach { d ->
                    FilterChip(
                        selected = d.id == activeDrug?.id,
                        onClick = { onSelectDrug(d) },
                        label = { Text(d.name) }
                    )
                }
            }
        }
    }
}

@Composable
private fun <T : Enum<T>> MicrobeSubtypeChipRow(
    items: List<T>,
    selected: T,
    label: (T) -> String,
    desc: String,
    accent: androidx.compose.ui.graphics.Color,
    tagPrefix: String,
    onSelect: (T) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items.forEach { sub ->
                FilterChip(
                    selected = sub == selected,
                    onClick = { onSelect(sub) },
                    modifier = Modifier.testTag("$tagPrefix${sub.name}"),
                    label = { Text(label(sub), style = MaterialTheme.typography.labelSmall) }
                )
            }
        }
        Text(text = desc, style = MaterialTheme.typography.labelSmall, color = accent)
    }
}

@Composable
private fun CellMechanismDetailsCard(
    activeDrug: DrugEntity,
    selectedCellType: TargetCellType,
    bacteriaSubtype: BacteriaSubtype,
    protozoaSubtype: ProtozoaSubtype,
    fungusSubtype: FungusSubtype,
    virusSubtype: VirusSubtype,
    helminthSubtype: HelminthSubtype,
    modifier: Modifier = Modifier
) {
    val steps = remember(activeDrug) { activeDrug.resolvedCellSteps() }
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        shape = MaterialTheme.shapes.large,
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${activeDrug.name} (${activeDrug.drugBankId})",
                    style = MaterialTheme.typography.titleMedium,
                    color = ElectricCyan,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                if (activeDrug.molecularFormula.isNotBlank()) {
                    Surface(
                        color = ElectricCyan.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = activeDrug.molecularFormula,
                            style = MaterialTheme.typography.labelSmall,
                            color = ElectricCyan,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            when (selectedCellType) {
                TargetCellType.BACTERIA -> Text(
                    text = "Morfologia: ${bacteriaSubtype.displayName} — ${bacteriaSubtype.shortDesc}",
                    style = MaterialTheme.typography.labelSmall,
                    color = BioEmerald
                )
                TargetCellType.PROTOZOARIO -> Text(
                    text = "Espécie: ${protozoaSubtype.displayName} — ${protozoaSubtype.shortDesc}",
                    style = MaterialTheme.typography.labelSmall,
                    color = ElectricCyan
                )
                TargetCellType.FUNGO -> Text(
                    text = "Morfologia: ${fungusSubtype.displayName} — ${fungusSubtype.shortDesc}",
                    style = MaterialTheme.typography.labelSmall,
                    color = AmberEnzyme
                )
                TargetCellType.VIRUS -> Text(
                    text = "Família Viral: ${virusSubtype.displayName} — ${virusSubtype.shortDesc}",
                    style = MaterialTheme.typography.labelSmall,
                    color = ElectricCyan
                )
                TargetCellType.HELMINTO -> Text(
                    text = "Classe: ${helminthSubtype.displayName} — ${helminthSubtype.shortDesc}",
                    style = MaterialTheme.typography.labelSmall,
                    color = BioEmerald
                )
                else -> Unit
            }

            if (activeDrug.drugBankSourceNote.isNotBlank()) {
                Text(
                    text = "Origem: ${activeDrug.drugBankSourceNote}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Text("Alvo Molecular: ${activeDrug.molecularTarget}", style = MaterialTheme.typography.labelLarge, color = BioEmerald)
            Text(activeDrug.mechanismOfAction, style = MaterialTheme.typography.bodyMedium)

            Surface(
                color = MaterialTheme.colorScheme.background,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text(
                        "Cascata Bioquímica Intracelular (${selectedCellType.displayName})",
                        style = MaterialTheme.typography.labelSmall,
                        color = ElectricCyan
                    )
                    steps.forEachIndexed { idx, stepText ->
                        Text(
                            text = "${idx + 1}. ${stepText.removePrefix("${idx + 1}.").trim()}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            Surface(
                color = MaterialTheme.colorScheme.background,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Text("Reação Química no Alvo", style = MaterialTheme.typography.labelSmall, color = AmberEnzyme)
                    Spacer(Modifier.height(4.dp))
                    Text(activeDrug.chemicalReaction, style = MaterialTheme.typography.labelMedium)
                }
            }

            Text(
                text = "Efeito Celular: ${activeDrug.cellularEffect}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
