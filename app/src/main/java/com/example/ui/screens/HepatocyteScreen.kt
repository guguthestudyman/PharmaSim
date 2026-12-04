package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.DrugEntity
import com.example.ui.components.HepatocyteCanvas
import com.example.ui.components.HepatocyteZone
import com.example.ui.theme.AmberEnzyme
import com.example.ui.theme.BioEmerald
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.OncologyViolet

@Composable
fun HepatocyteScreen(
    selectedDrug: DrugEntity?,
    modifier: Modifier = Modifier
) {
    if (selectedDrug == null) return

    var selectedZone by remember { mutableStateOf(HepatocyteZone.PHASE1) }
    var cypModulatorMode by remember { mutableStateOf("NORMAL") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Hepatócito Bioquímico — ${selectedDrug.name}",
            style = MaterialTheme.typography.headlineSmall,
            color = AmberEnzyme
        )
        Text(
            text = "Toque nas estações metabólicas do diagrama para inspecionar reações bioquímicas de Fase I, Fase II e excreção.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        // Modulator Simulator Chips (CYP Inhibitor / Inducer / Baseline)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = cypModulatorMode == "NORMAL",
                onClick = { cypModulatorMode = "NORMAL" },
                label = { Text("Estado Basal") }
            )
            FilterChip(
                selected = cypModulatorMode == "INHIBITOR",
                onClick = { cypModulatorMode = "INHIBITOR" },
                label = { Text("+ Inibidor CYP (Claritromicina / Cetoconazol)") }
            )
            FilterChip(
                selected = cypModulatorMode == "INDUCER",
                onClick = { cypModulatorMode = "INDUCER" },
                label = { Text("+ Indutor CYP (Rifampicina / Carbamazepina)") }
            )
        }

        // Responsive Split Layout for Hepatocyte Diagram + Biochemical Reaction Cards
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val isWide = maxWidth >= 660.dp
            if (isWide) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    HepatocyteDiagramPanel(
                        drug = selectedDrug,
                        selectedZone = selectedZone,
                        cypModulatorMode = cypModulatorMode,
                        onZoneSelected = { selectedZone = it },
                        modifier = Modifier.weight(1.1f)
                    )
                    HepatocyteBiochemCards(
                        drug = selectedDrug,
                        selectedZone = selectedZone,
                        cypModulatorMode = cypModulatorMode,
                        modifier = Modifier.weight(1f)
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    HepatocyteDiagramPanel(
                        drug = selectedDrug,
                        selectedZone = selectedZone,
                        cypModulatorMode = cypModulatorMode,
                        onZoneSelected = { selectedZone = it },
                        modifier = Modifier.fillMaxWidth()
                    )
                    HepatocyteBiochemCards(
                        drug = selectedDrug,
                        selectedZone = selectedZone,
                        cypModulatorMode = cypModulatorMode,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
private fun HepatocyteDiagramPanel(
    drug: DrugEntity,
    selectedZone: HepatocyteZone,
    cypModulatorMode: String,
    onZoneSelected: (HepatocyteZone) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = MaterialTheme.shapes.large,
        modifier = modifier.border(1.dp, MaterialTheme.colorScheme.outline, MaterialTheme.shapes.large)
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(250.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.background)
            ) {
                HepatocyteCanvas(
                    drug = drug,
                    selectedZone = selectedZone,
                    cypModulatorMode = cypModulatorMode,
                    onZoneSelected = onZoneSelected
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                HepatocyteZone.entries.forEach { z ->
                    FilterChip(
                        selected = z == selectedZone,
                        onClick = { onZoneSelected(z) },
                        label = { Text(z.title, style = MaterialTheme.typography.labelSmall) }
                    )
                }
            }

            // Dynamic Interaction Simulator Banner
            if (cypModulatorMode != "NORMAL") {
                val isInhibitor = cypModulatorMode == "INHIBITOR"
                val alertColor = if (isInhibitor) CrimsonAlert else BioEmerald
                Surface(
                    color = alertColor.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, alertColor.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text(
                            text = if (isInhibitor) "Simulação: Inibição Enzimática" else "Simulação: Indução Transcricional (PXR/CAR)",
                            style = MaterialTheme.typography.labelLarge,
                            color = alertColor
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = if (isInhibitor) {
                                "Papel CYP de ${drug.name}: ${drug.cypRole}. Se for substrato CYP3A4/2D6, a AUC plasmática sobe e há risco de toxicidade; se for pró-fármaco, perde ativação!"
                            } else {
                                "Rifampicina/Carbamazepina aumentam síntese de CYP3A4/UGT no núcleo do hepatócito, reduzindo meia-vida de substratos como ${drug.name} (${drug.cypRole})."
                            },
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HepatocyteBiochemCards(
    drug: DrugEntity,
    selectedZone: HepatocyteZone,
    cypModulatorMode: String,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        // Active Zone Summary
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            shape = MaterialTheme.shapes.large,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(selectedZone.title, style = MaterialTheme.typography.titleSmall, color = ElectricCyan)
                Text(selectedZone.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        // Phase I Card
        BiochemReactionCard(
            badge = "FASE I • OXIDAÇÃO / REDUÇÃO / HIDRÓLISE",
            pathway = drug.phase1Pathway,
            equation = drug.phase1Reaction,
            accent = AmberEnzyme,
            highlighted = selectedZone == HepatocyteZone.PHASE1
        )

        // Phase II Card
        BiochemReactionCard(
            badge = "FASE II • CONJUGAÇÃO POLAR",
            pathway = drug.phase2Pathway,
            equation = drug.phase2Reaction,
            accent = OncologyViolet,
            highlighted = selectedZone == HepatocyteZone.PHASE2
        )

        // CYP Role, Active/Toxic Metabolites & Excretion
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = MaterialTheme.shapes.large,
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.outline, MaterialTheme.shapes.large)
        ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Perfil Enzimático & Metabólitos", style = MaterialTheme.typography.titleSmall, color = BioEmerald)
                Text("Papel CYP450 / Transportador: ${drug.cypRole}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                Text("Metabólitos Ativos/Tóxicos: ${drug.activeMetabolites}", style = MaterialTheme.typography.bodyMedium)
                Text("Excreção Biliar vs Renal: ${drug.biliaryRenalSplit}", style = MaterialTheme.typography.labelMedium, color = ElectricCyan)
                Text("Interações & Toxicidade: ${drug.interactionsAndToxicity}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun BiochemReactionCard(
    badge: String,
    pathway: String,
    equation: String,
    accent: Color,
    highlighted: Boolean
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = MaterialTheme.shapes.large,
        modifier = Modifier
            .fillMaxWidth()
            .border(if (highlighted) 2.dp else 1.dp, if (highlighted) accent else MaterialTheme.colorScheme.outline, MaterialTheme.shapes.large)
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(badge, style = MaterialTheme.typography.labelSmall, color = accent, fontWeight = FontWeight.Bold)
            Text(pathway, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
            Surface(
                color = MaterialTheme.colorScheme.background,
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = equation,
                    style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier.padding(8.dp)
                )
            }
        }
    }
}
