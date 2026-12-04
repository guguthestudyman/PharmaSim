package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Biotech
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.DrugEntity
import com.example.data.model.VirtualOrgan
import com.example.ui.components.PkCurveCanvas
import com.example.ui.components.VirtualHumanCanvas
import com.example.ui.components.cleanSpokenDrugQuery
import com.example.ui.components.computeNormalizedConcentration
import com.example.ui.components.rememberVoiceInputController
import com.example.ui.theme.AmberEnzyme
import com.example.ui.theme.BioEmerald
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.OncologyViolet
import java.util.Locale
import kotlinx.coroutines.flow.StateFlow

@Composable
fun VirtualBodyScreen(
    drugs: List<DrugEntity>,
    selectedDrug: DrugEntity?,
    selectedOrgan: VirtualOrgan,
    pkTimeHoursFlow: StateFlow<Float>,
    isPkPlaying: Boolean,
    doseFactor: Float,
    onSelectDrug: (DrugEntity) -> Unit,
    onSelectOrgan: (VirtualOrgan) -> Unit,
    onPkTimeChanged: (Float) -> Unit,
    onTogglePkPlay: () -> Unit,
    onDoseFactorChanged: (Float) -> Unit,
    onNavigateToCells: () -> Unit,
    onNavigateToHepatocyte: () -> Unit,
    onOpenAiDialog: () -> Unit,
    onOpenAiDialogWithQuery: (String) -> Unit = { onOpenAiDialog() },
    onVoiceFeedback: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    if (selectedDrug == null) return
    val context = LocalContext.current
    val featuredDrugs = remember(drugs) { drugs.filter { it.isFeaturedDocDrug || it.isAiGenerated } }
    var showDrugPicker by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Featured Document Drugs Bar + All Drugs Selector + AI Button
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Avaliação Avançada & Simulador PK",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            OutlinedButton(
                onClick = { showDrugPicker = true },
                modifier = Modifier.testTag("drug_picker_button"),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Icon(Icons.Default.SwapHoriz, contentDescription = "Trocar fármaco", modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Catálogo (${drugs.size})", style = MaterialTheme.typography.labelLarge)
            }
        }

        // Featured 3 Document Drugs + Custom AI Drugs + Quick Add CTA
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            featuredDrugs.forEach { d ->
                val isSelected = d.id == selectedDrug.id
                FilterChip(
                    selected = isSelected,
                    onClick = { onSelectDrug(d) },
                    modifier = Modifier.testTag("featured_chip_${d.id}"),
                    label = {
                        Text(
                            text = if (d.isAiGenerated) "IA: ${d.name}" else d.name,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                )
            }
            AssistChip(
                onClick = onOpenAiDialog,
                modifier = Modifier.testTag("open_ai_add_chip"),
                leadingIcon = {
                    Icon(
                        Icons.Default.AutoAwesome,
                        contentDescription = "Adicionar fármaco com IA",
                        tint = ElectricCyan,
                        modifier = Modifier.size(16.dp)
                    )
                },
                label = { Text("+ Adicionar com IA") }
            )
        }

        // Active Drug Header Banner
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            shape = MaterialTheme.shapes.large,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = selectedDrug.name,
                            style = MaterialTheme.typography.headlineSmall,
                            color = ElectricCyan
                        )
                        Text(
                            text = "${selectedDrug.drugClass} • ${selectedDrug.drugBankId}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.clickable {
                            val url = if (selectedDrug.drugBankId.startsWith("DB")) {
                                "https://go.drugbank.com/drugs/${selectedDrug.drugBankId}"
                            } else {
                                "https://go.drugbank.com/unearth/q?query=${Uri.encode(selectedDrug.name)}"
                            }
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                        }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "DrugBank",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Spacer(Modifier.width(4.dp))
                            Icon(
                                Icons.AutoMirrored.Filled.OpenInNew,
                                contentDescription = "Abrir DrugBank",
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                    }
                }

                // Key PK Pills
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PkStatPill("Via", selectedDrug.route, ElectricCyan)
                    PkStatPill("F", "${selectedDrug.bioavailabilityPercent}%", BioEmerald)
                    PkStatPill("Tmax", "${selectedDrug.tmaxHours}h", AmberEnzyme)
                    PkStatPill("t½", "${selectedDrug.halfLifeHours}h", OncologyViolet)
                    PkStatPill("Vd", "${selectedDrug.vdLiters.toInt()}L", ElectricCyan)
                    PkStatPill("Lig. Prot.", "${selectedDrug.proteinBindingPercent}%", BioEmerald)
                }
            }
        }

        // Responsive Split: Virtual Body + PK Simulator
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val isWide = maxWidth >= 640.dp
            if (isWide) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    VirtualBodyPanel(
                        selectedDrug = selectedDrug,
                        selectedOrgan = selectedOrgan,
                        doseFactor = doseFactor,
                        pkTimeHoursFlow = pkTimeHoursFlow,
                        onOrganSelected = onSelectOrgan,
                        modifier = Modifier.weight(1f)
                    )
                    PkSimulatorAndOrganPanel(
                        selectedDrug = selectedDrug,
                        selectedOrgan = selectedOrgan,
                        pkTimeHoursFlow = pkTimeHoursFlow,
                        isPkPlaying = isPkPlaying,
                        doseFactor = doseFactor,
                        onPkTimeChanged = onPkTimeChanged,
                        onTogglePkPlay = onTogglePkPlay,
                        onDoseFactorChanged = onDoseFactorChanged,
                        onNavigateToCells = onNavigateToCells,
                        onNavigateToHepatocyte = onNavigateToHepatocyte,
                        modifier = Modifier.weight(1f)
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    VirtualBodyPanel(
                        selectedDrug = selectedDrug,
                        selectedOrgan = selectedOrgan,
                        doseFactor = doseFactor,
                        pkTimeHoursFlow = pkTimeHoursFlow,
                        onOrganSelected = onSelectOrgan,
                        modifier = Modifier.fillMaxWidth()
                    )
                    PkSimulatorAndOrganPanel(
                        selectedDrug = selectedDrug,
                        selectedOrgan = selectedOrgan,
                        pkTimeHoursFlow = pkTimeHoursFlow,
                        isPkPlaying = isPkPlaying,
                        doseFactor = doseFactor,
                        onPkTimeChanged = onPkTimeChanged,
                        onTogglePkPlay = onTogglePkPlay,
                        onDoseFactorChanged = onDoseFactorChanged,
                        onNavigateToCells = onNavigateToCells,
                        onNavigateToHepatocyte = onNavigateToHepatocyte,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }

    if (showDrugPicker) {
        CatalogPickerDialog(
            drugs = drugs,
            selectedDrugId = selectedDrug.id,
            onSelectDrug = { d ->
                onSelectDrug(d)
                showDrugPicker = false
            },
            onOpenAiWithQuery = { spokenQuery ->
                showDrugPicker = false
                onOpenAiDialogWithQuery(spokenQuery)
            },
            onVoiceFeedback = onVoiceFeedback,
            onDismiss = { showDrugPicker = false }
        )
    }
}

@Composable
private fun CatalogPickerDialog(
    drugs: List<DrugEntity>,
    selectedDrugId: String,
    onSelectDrug: (DrugEntity) -> Unit,
    onOpenAiWithQuery: (String) -> Unit,
    onVoiceFeedback: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    val voiceController = rememberVoiceInputController(
        onResult = { spoken ->
            val cleaned = cleanSpokenDrugQuery(spoken)
            if (cleaned.isNotBlank()) query = cleaned
        },
        onError = onVoiceFeedback
    )
    val filtered = remember(drugs, query) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) drugs
        else drugs.filter {
            it.name.lowercase().contains(q) ||
                it.drugClass.lowercase().contains(q) ||
                it.drugBankId.lowercase().contains(q)
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Catálogo Farmacológico (${drugs.size})") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    singleLine = true,
                    placeholder = { Text("Filtrar ou falar fármaco...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    trailingIcon = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (query.isNotEmpty()) {
                                IconButton(onClick = { query = "" }) {
                                    Icon(Icons.Default.Clear, contentDescription = "Limpar")
                                }
                            }
                            IconButton(
                                onClick = { voiceController.startListening() },
                                modifier = Modifier.testTag("voice_picker_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Mic,
                                    contentDescription = "Buscar no catálogo por voz",
                                    tint = if (voiceController.isListening) CrimsonAlert else ElectricCyan
                                )
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
                if (filtered.isEmpty() && query.isNotBlank()) {
                    OutlinedButton(
                        onClick = { onOpenAiWithQuery(query.trim()) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("picker_add_ai_btn")
                    ) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Adicionar \"${query.trim()}\" via DrugBank + IA")
                    }
                }
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 340.dp)
                ) {
                    items(filtered, key = { it.id }, contentType = { "picker_drug" }) { d ->
                        val isCurrent = d.id == selectedDrugId
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSelectDrug(d) }
                                .padding(vertical = 8.dp, horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = d.name,
                                    fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.SemiBold,
                                    color = if (isCurrent) ElectricCyan else MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "${d.drugClass} • ${d.drugBankId}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            if (isCurrent) {
                                Icon(Icons.Default.Check, contentDescription = "Selecionado", tint = ElectricCyan)
                            }
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Fechar")
            }
        }
    )
}

@Composable
private fun VirtualBodyPanel(
    selectedDrug: DrugEntity,
    selectedOrgan: VirtualOrgan,
    doseFactor: Float,
    pkTimeHoursFlow: StateFlow<Float>,
    onOrganSelected: (VirtualOrgan) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = MaterialTheme.shapes.large,
        modifier = modifier.border(1.dp, MaterialTheme.colorScheme.outline, MaterialTheme.shapes.large)
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Atlas Anatômico Virtual (Toque no Órgão)",
                    style = MaterialTheme.typography.titleSmall
                )
                Text(
                    text = "Alvo: ${selectedDrug.resolvedOrgan().displayName}",
                    style = MaterialTheme.typography.labelMedium,
                    color = BioEmerald
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(480.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.background)
            ) {
                val pkTimeState = pkTimeHoursFlow.collectAsStateWithLifecycle()
                VirtualHumanCanvas(
                    drug = selectedDrug,
                    selectedOrgan = selectedOrgan,
                    doseFactor = doseFactor,
                    pkTimeHoursProvider = { pkTimeState.value },
                    onOrganSelected = onOrganSelected,
                    modifier = Modifier.testTag("virtual_human_canvas")
                )
            }

            // Accessible Quick Organ Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                VirtualOrgan.entries.forEach { organ ->
                    FilterChip(
                        selected = organ == selectedOrgan,
                        onClick = { onOrganSelected(organ) },
                        label = { Text(organ.displayName, style = MaterialTheme.typography.labelSmall) }
                    )
                }
            }
        }
    }
}

@Composable
private fun PkTimeReadoutText(
    selectedDrug: DrugEntity,
    doseFactor: Float,
    pkTimeHoursFlow: StateFlow<Float>
) {
    val pkTimeHours by pkTimeHoursFlow.collectAsStateWithLifecycle()
    val plasmaLevel = computeNormalizedConcentration(selectedDrug, pkTimeHours, doseFactor)
    Text(
        text = String.format(
            Locale.US,
            "t = %.1fh • Cp = %.0f%% Cmax • Dose %.1fx",
            pkTimeHours,
            plasmaLevel * 100f,
            doseFactor
        ),
        style = MaterialTheme.typography.labelMedium,
        color = ElectricCyan
    )
}

@Composable
private fun PkTimeSliderControl(
    pkTimeHoursFlow: StateFlow<Float>,
    onPkTimeChanged: (Float) -> Unit
) {
    val pkTimeHours by pkTimeHoursFlow.collectAsStateWithLifecycle()
    Slider(
        value = pkTimeHours,
        onValueChange = onPkTimeChanged,
        valueRange = 0f..24f,
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun PkSimulatorAndOrganPanel(
    selectedDrug: DrugEntity,
    selectedOrgan: VirtualOrgan,
    pkTimeHoursFlow: StateFlow<Float>,
    isPkPlaying: Boolean,
    doseFactor: Float,
    onPkTimeChanged: (Float) -> Unit,
    onTogglePkPlay: () -> Unit,
    onDoseFactorChanged: (Float) -> Unit,
    onNavigateToCells: () -> Unit,
    onNavigateToHepatocyte: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // PK Curve Card
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = MaterialTheme.shapes.large,
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.outline, MaterialTheme.shapes.large)
        ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Simulador PK (Cp vs Tempo)", style = MaterialTheme.typography.titleSmall)
                        PkTimeReadoutText(
                            selectedDrug = selectedDrug,
                            doseFactor = doseFactor,
                            pkTimeHoursFlow = pkTimeHoursFlow
                        )
                    }
                    IconButton(
                        onClick = onTogglePkPlay,
                        modifier = Modifier
                            .testTag("pk_play_pause_btn")
                            .size(48.dp)
                            .background(MaterialTheme.colorScheme.primaryContainer, CircleShape)
                    ) {
                        Icon(
                            imageVector = if (isPkPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = if (isPkPlaying) "Pausar PK" else "Reproduzir PK",
                            tint = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(175.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.background)
                ) {
                    val pkTimeState = pkTimeHoursFlow.collectAsStateWithLifecycle()
                    PkCurveCanvas(
                        drug = selectedDrug,
                        pkTimeHoursProvider = { pkTimeState.value },
                        doseFactor = doseFactor
                    )
                }

                PkTimeSliderControl(
                    pkTimeHoursFlow = pkTimeHoursFlow,
                    onPkTimeChanged = onPkTimeChanged
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Ajuste de Dose:", style = MaterialTheme.typography.labelSmall)
                    listOf(0.5f, 1.0f, 1.5f, 2.0f).forEach { factor ->
                        FilterChip(
                            selected = doseFactor == factor,
                            onClick = { onDoseFactorChanged(factor) },
                            label = { Text("${factor}x", fontFamily = JetBrainsMonoFontFamily) }
                        )
                    }
                }
            }
        }

        // Selected Organ Action + Chemical Reaction Card
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            shape = MaterialTheme.shapes.large,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Órgão Inspecionado: ${selectedOrgan.displayName}",
                    style = MaterialTheme.typography.titleSmall,
                    color = ElectricCyan
                )
                Text(
                    text = selectedOrgan.physiologicalRole,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                if (selectedOrgan == selectedDrug.resolvedOrgan()) {
                    Text(
                        text = "Local Primário de Ação: ${selectedDrug.molecularTarget}",
                        style = MaterialTheme.typography.labelLarge,
                        color = BioEmerald
                    )
                } else {
                    Text(
                        text = when (selectedOrgan) {
                            VirtualOrgan.FIGADO -> "Metabolismo Hepático: ${selectedDrug.phase1Pathway} / ${selectedDrug.phase2Pathway}"
                            VirtualOrgan.RINS -> "Depuração: ${selectedDrug.biliaryRenalSplit}"
                            VirtualOrgan.INTESTINO -> "Absorção (${selectedDrug.route}): F = ${selectedDrug.bioavailabilityPercent}%"
                            else -> "Alvo principal deste fármaco: ${selectedDrug.resolvedOrgan().displayName} (${selectedDrug.resolvedCellType().displayName})"
                        },
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                Text(
                    text = "Mecanismo de Ação",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(selectedDrug.mechanismOfAction, style = MaterialTheme.typography.bodyMedium)

                Surface(
                    color = MaterialTheme.colorScheme.background,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text(
                            "Reação Química / Molecular",
                            style = MaterialTheme.typography.labelSmall,
                            color = AmberEnzyme
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = selectedDrug.chemicalReaction,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onNavigateToCells,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("go_to_cells_btn")
                    ) {
                        Icon(Icons.Default.Biotech, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Célula: ${selectedDrug.resolvedCellType().displayName}", maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    Button(
                        onClick = onNavigateToHepatocyte,
                        colors = ButtonDefaults.buttonColors(containerColor = AmberEnzyme, contentColor = Color(0xFF07111C)),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("go_to_hepatocyte_btn")
                    ) {
                        Icon(Icons.Default.Science, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Hepatócito", maxLines = 1)
                    }
                }
            }
        }
    }
}

@Composable
private fun PkStatPill(label: String, value: String, accent: Color) {
    Surface(
        color = accent.copy(alpha = 0.14f),
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier.border(1.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(10.dp))
    ) {
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = accent)
            Text(value, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
        }
    }
}
