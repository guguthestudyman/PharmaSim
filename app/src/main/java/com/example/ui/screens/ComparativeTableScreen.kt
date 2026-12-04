package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PlayCircleOutline
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.model.AntimicrobialSubtype
import com.example.data.model.DrugEntity
import com.example.data.model.TherapeuticArea
import com.example.ui.components.cleanSpokenDrugQuery
import com.example.ui.components.rememberVoiceInputController
import com.example.ui.theme.AmberEnzyme
import com.example.ui.theme.BioEmerald
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.OncologyViolet

@Composable
fun ComparativeTableScreen(
    drugs: List<DrugEntity>,
    selectedDrug: DrugEntity?,
    searchQuery: String,
    areaFilter: TherapeuticArea?,
    antimicrobialFilter: AntimicrobialSubtype?,
    onSearchChange: (String) -> Unit,
    onAreaFilterChange: (TherapeuticArea?) -> Unit,
    onAntimicrobialFilterChange: (AntimicrobialSubtype?) -> Unit,
    onSelectDrugForSimulation: (DrugEntity) -> Unit,
    onDeleteCustomDrug: (DrugEntity) -> Unit,
    onOpenAiDialog: () -> Unit,
    onOpenAiDialogWithQuery: (String) -> Unit = { onOpenAiDialog() },
    onVoiceFeedback: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val hScroll = rememberScrollState()
    val voiceController = rememberVoiceInputController(
        onResult = { spoken ->
            val cleaned = cleanSpokenDrugQuery(spoken)
            if (cleaned.isNotBlank()) {
                onSearchChange(cleaned)
            }
        },
        onError = onVoiceFeedback
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Tabela Comparativa Farmacoterapêutica",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "${drugs.size} fármacos exibidos • Toque para simular no Corpo PK",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            AssistChip(
                onClick = onOpenAiDialog,
                leadingIcon = {
                    Icon(
                        Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = ElectricCyan,
                        modifier = Modifier.size(16.dp)
                    )
                },
                label = { Text("+ IA") }
            )
        }

        // Search Bar with Voice Recognition
        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchChange,
            singleLine = true,
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Buscar") },
            trailingIcon = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchChange("") }) {
                            Icon(Icons.Default.Clear, contentDescription = "Limpar busca")
                        }
                    }
                    IconButton(
                        onClick = { voiceController.startListening() },
                        modifier = Modifier.testTag("voice_search_table_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Mic,
                            contentDescription = "Pesquisar fármaco por voz",
                            tint = if (voiceController.isListening) CrimsonAlert else ElectricCyan
                        )
                    }
                }
            },
            placeholder = { Text("Buscar ou falar fármaco, classe, DrugBank ID, alvo ou CYP...") },
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("table_search_input")
        )

        // Therapeutic Area Filters
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            FilterChip(
                selected = areaFilter == null && antimicrobialFilter == null,
                onClick = {
                    onAreaFilterChange(null)
                    onAntimicrobialFilterChange(null)
                },
                label = { Text("Todos") }
            )
            TherapeuticArea.entries.forEach { area ->
                FilterChip(
                    selected = areaFilter == area,
                    onClick = {
                        onAreaFilterChange(if (areaFilter == area) null else area)
                    },
                    label = { Text(area.shortLabel) }
                )
            }
        }

        // Explicit 4-way Antimicrobial Subdivision (Antibióticos, Antifúngicos, Antivirais, Antiparasitários)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Antimicrobianos:",
                style = MaterialTheme.typography.labelSmall,
                color = BioEmerald
            )
            listOf(
                AntimicrobialSubtype.ANTIBIOTICO,
                AntimicrobialSubtype.ANTIFUNGICO,
                AntimicrobialSubtype.ANTIVIRAL,
                AntimicrobialSubtype.ANTIPARASITARIO
            ).forEach { sub ->
                FilterChip(
                    selected = antimicrobialFilter == sub,
                    onClick = {
                        onAntimicrobialFilterChange(if (antimicrobialFilter == sub) null else sub)
                    },
                    modifier = Modifier.testTag("subfilter_${sub.name}"),
                    label = { Text(sub.displayName) }
                )
            }
        }

        // Comparative Data Table (Single Horizontal Scroll + Lazy Vertical Rows)
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(14.dp))
                .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(14.dp))
                .horizontalScroll(hScroll)
        ) {
            Column(modifier = Modifier.width(1329.dp).fillMaxSize()) {
                // Table Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            MaterialTheme.colorScheme.surfaceVariant,
                            RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp)
                        )
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TableHeaderCell("Fármaco / DB", 170.dp)
                    TableHeaderCell("Classe / Subtipo", 190.dp)
                    TableHeaderCell("Órgão & Célula-Alvo", 150.dp)
                    TableHeaderCell("PK (Via / F / Tmax / t½)", 175.dp)
                    TableHeaderCell("Alvo & Mecanismo", 250.dp)
                    TableHeaderCell("Hepatócito (Fase I / II / CYP)", 230.dp)
                    TableHeaderCell("Excreção & Ação", 140.dp)
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outline)

                if (drugs.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                text = if (searchQuery.isNotBlank()) {
                                    "Nenhum fármaco encontrado para \"${searchQuery.trim()}\"."
                                } else {
                                    "Nenhum fármaco corresponde aos filtros atuais."
                                },
                                style = MaterialTheme.typography.titleSmall
                            )
                            if (searchQuery.isNotBlank()) {
                                Button(
                                    onClick = { onOpenAiDialogWithQuery(searchQuery.trim()) },
                                    modifier = Modifier.testTag("table_empty_add_ai_btn")
                                ) {
                                    Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Adicionar \"${searchQuery.trim()}\" via DrugBank + IA")
                                }
                            }
                        }
                    }
                } else {
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    items(
                        items = drugs,
                        key = { it.id },
                        contentType = { "drug_row" }
                    ) { drug ->
                        val isSelected = drug.id == selectedDrug?.id
                        val resolvedInfo = remember(drug.id) {
                            val sub = drug.resolvedSubtype()
                            val subLabel = if (sub != AntimicrobialSubtype.NONE) {
                                sub.displayName
                            } else {
                                drug.resolvedArea().shortLabel
                            }
                            Triple(
                                subLabel,
                                drug.resolvedOrgan().displayName,
                                drug.resolvedCellType().displayName
                            )
                        }
                        val rowBg = if (isSelected) {
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.22f)
                        } else {
                            Color.Transparent
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(rowBg)
                                .clickable { onSelectDrugForSimulation(drug) }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // 1. Name & DrugBank
                            Column(modifier = Modifier.width(170.dp).padding(end = 8.dp)) {
                                Text(
                                    text = drug.name,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (drug.isFeaturedDocDrug) ElectricCyan else if (drug.isAiGenerated) OncologyViolet else MaterialTheme.colorScheme.onSurface,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = buildString {
                                        append(drug.drugBankId)
                                        if (drug.isFeaturedDocDrug) append(" • DOC")
                                        if (drug.isAiGenerated) append(" • IA")
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            // 2. Class & Antimicrobial subtype
                            Column(modifier = Modifier.width(190.dp).padding(end = 8.dp)) {
                                Text(
                                    text = drug.drugClass,
                                    style = MaterialTheme.typography.bodySmall,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = resolvedInfo.first,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = BioEmerald
                                )
                            }

                            // 3. Organ & Cell
                            Column(modifier = Modifier.width(150.dp).padding(end = 8.dp)) {
                                Text(
                                    text = resolvedInfo.second,
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = resolvedInfo.third,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ElectricCyan
                                )
                            }

                            // 4. PK summary
                            Column(modifier = Modifier.width(175.dp).padding(end = 8.dp)) {
                                Text(
                                    text = "${drug.route} • F: ${drug.bioavailabilityPercent}%",
                                    style = MaterialTheme.typography.labelSmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "Tmax ${drug.tmaxHours}h • t½ ${drug.halfLifeHours}h • Vd ${drug.vdLiters.toInt()}L",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = AmberEnzyme
                                )
                            }

                            // 5. Target & Mechanism
                            Column(modifier = Modifier.width(250.dp).padding(end = 8.dp)) {
                                Text(
                                    text = drug.molecularTarget,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = BioEmerald,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = drug.mechanismOfAction,
                                    style = MaterialTheme.typography.bodySmall,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            // 6. Hepatocyte metabolism
                            Column(modifier = Modifier.width(230.dp).padding(end = 8.dp)) {
                                Text(
                                    text = drug.cypRole,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = AmberEnzyme,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${drug.phase1Pathway} | ${drug.phase2Pathway}",
                                    style = MaterialTheme.typography.bodySmall,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            // 7. Clearance + Simulate/Delete action
                            Row(
                                modifier = Modifier.width(140.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = drug.biliaryRenalSplit,
                                    style = MaterialTheme.typography.labelSmall,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(
                                    onClick = { onSelectDrugForSimulation(drug) },
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Icon(
                                        Icons.Default.PlayCircleOutline,
                                        contentDescription = "Simular ${drug.name}",
                                        tint = ElectricCyan
                                    )
                                }
                                if (drug.isAiGenerated) {
                                    IconButton(
                                        onClick = { onDeleteCustomDrug(drug) },
                                        modifier = Modifier.size(36.dp)
                                    ) {
                                        Icon(
                                            Icons.Default.DeleteOutline,
                                            contentDescription = "Remover ${drug.name}",
                                            tint = MaterialTheme.colorScheme.error
                                        )
                                    }
                                }
                            }
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
                    }
                }
                }
            }
        }
    }
}

@Composable
private fun TableHeaderCell(title: String, width: Dp) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.Bold,
        color = ElectricCyan,
        modifier = Modifier
            .width(width)
            .padding(end = 8.dp)
    )
}
