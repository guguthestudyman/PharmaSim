package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material.icons.filled.AccessibilityNew
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Biotech
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.DrugEntity
import com.example.data.model.TargetCellType
import com.example.data.model.VirtualOrgan
import com.example.ui.MainDestination
import com.example.ui.components.cleanSpokenDrugQuery
import com.example.ui.components.rememberVoiceInputController
import com.example.ui.theme.AmberEnzyme
import com.example.ui.theme.BioEmerald
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.OncologyViolet

private enum class HomeVoiceAction { SEARCH, ADD_AI }

@Composable
fun HomeScreen(
    drugs: List<DrugEntity>,
    selectedDrug: DrugEntity?,
    onSelectDrugAndOpenAtlas: (DrugEntity) -> Unit,
    onSelectOrganAndOpenAtlas: (VirtualOrgan) -> Unit,
    onNavigate: (MainDestination) -> Unit,
    onVoiceSearchCatalog: (String) -> Unit,
    onVoiceAddDrugWithAi: (String) -> Unit,
    onOpenAiDialog: () -> Unit,
    onVoiceFeedback: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var quickQuery by remember { mutableStateOf("") }
    var pendingVoiceAction by remember { mutableStateOf(HomeVoiceAction.SEARCH) }
    val featuredDrugs = remember(drugs) { drugs.filter { it.isFeaturedDocDrug }.take(3) }
    val endocrineOrgs = remember {
        listOf(
            VirtualOrgan.HIPOTALAMO_HIPOFISE,
            VirtualOrgan.TIREOIDE,
            VirtualOrgan.GLANDULAS_EXOCRINAS,
            VirtualOrgan.TIMO,
            VirtualOrgan.BACO,
            VirtualOrgan.SUPRARRENAIS,
            VirtualOrgan.PANCREAS_TECIDO,
            VirtualOrgan.GONADAS_REPRODUTOR
        )
    }

    val voiceController = rememberVoiceInputController(
        onResult = { spoken ->
            val cleaned = cleanSpokenDrugQuery(spoken)
            quickQuery = cleaned
            if (cleaned.isNotBlank()) {
                when (pendingVoiceAction) {
                    HomeVoiceAction.SEARCH -> {
                        val exact = drugs.firstOrNull {
                            it.name.equals(cleaned, ignoreCase = true) ||
                                it.drugBankId.equals(cleaned, ignoreCase = true)
                        }
                        if (exact != null) {
                            onVoiceFeedback("Abrindo ${exact.name} no Atlas PK")
                            onSelectDrugAndOpenAtlas(exact)
                        } else {
                            onVoiceSearchCatalog(cleaned)
                        }
                    }
                    HomeVoiceAction.ADD_AI -> {
                        onVoiceFeedback("Buscando \"$cleaned\" no DrugBank + Gemini...")
                        onVoiceAddDrugWithAi(cleaned)
                    }
                }
            }
        },
        onError = { msg -> onVoiceFeedback(msg) }
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Hero Banner Card with generated anatomical/molecular illustration
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, ElectricCyan.copy(alpha = 0.4f), RoundedCornerShape(20.dp))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_home_hero_1796398257813),
                    contentDescription = "Atlas anatômico e farmacologia molecular PharmaSim",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color(0x66060D1A),
                                    Color(0xCC060D1A),
                                    Color(0xF2060D1A)
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        HomeStatBadge("${drugs.size} Fármacos", ElectricCyan)
                        HomeStatBadge("${VirtualOrgan.entries.size} Órgãos", BioEmerald)
                        HomeStatBadge("${TargetCellType.entries.size} Células", AmberEnzyme)
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "PharmaSim • Atlas Endócrino, Exócrino & Molecular",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = "Explore farmacocinética em ${VirtualOrgan.entries.size} órgãos (incluindo tireoide, baço, timo, suprarrenais, hipófise e gônadas) e ${TargetCellType.entries.size} alvos celulares animados.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.88f),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Button(
                                onClick = { onNavigate(MainDestination.SIMULATOR) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = ElectricCyan,
                                    contentColor = Color(0xFF06101C)
                                ),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                                modifier = Modifier.testTag("home_open_atlas_btn")
                            ) {
                                Icon(
                                    Icons.Default.PlayArrow,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text("Abrir Atlas PK", fontWeight = FontWeight.Bold)
                            }
                            if (selectedDrug != null) {
                                Text(
                                    text = "Ativo: ${selectedDrug.name}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = BioEmerald,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }

        // Quick Search & Voice Control Hub
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Busca & Adição por Voz (DrugBank + Gemini)",
                    style = MaterialTheme.typography.titleSmall,
                    color = ElectricCyan,
                    fontWeight = FontWeight.Bold
                )
                OutlinedTextField(
                    value = quickQuery,
                    onValueChange = { quickQuery = it },
                    singleLine = true,
                    placeholder = { Text("Diga ou digite um fármaco (ex: Levotiroxina, Semaglutida)...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    trailingIcon = {
                        if (quickQuery.isNotEmpty()) {
                            IconButton(onClick = { quickQuery = "" }) {
                                Icon(Icons.Default.Clear, contentDescription = "Limpar texto")
                            }
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_search_input")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            if (quickQuery.isNotBlank()) {
                                onVoiceSearchCatalog(cleanSpokenDrugQuery(quickQuery))
                            } else {
                                pendingVoiceAction = HomeVoiceAction.SEARCH
                                voiceController.startListening()
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("voice_home_search_btn"),
                        contentPadding = PaddingValues(horizontal = 10.dp)
                    ) {
                        Icon(
                            imageVector = if (voiceController.isListening && pendingVoiceAction == HomeVoiceAction.SEARCH) {
                                Icons.Default.Mic
                            } else {
                                Icons.Default.Mic
                            },
                            contentDescription = "Pesquisar fármaco por voz",
                            tint = if (voiceController.isListening && pendingVoiceAction == HomeVoiceAction.SEARCH) {
                                CrimsonAlert
                            } else {
                                ElectricCyan
                            },
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (quickQuery.isNotBlank()) "Buscar Catálogo" else "Pesquisar por Voz",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Button(
                        onClick = {
                            if (quickQuery.isNotBlank()) {
                                onVoiceAddDrugWithAi(cleanSpokenDrugQuery(quickQuery))
                            } else {
                                pendingVoiceAction = HomeVoiceAction.ADD_AI
                                voiceController.startListening()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BioEmerald,
                            contentColor = Color(0xFF061510)
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("voice_home_add_ai_btn"),
                        contentPadding = PaddingValues(horizontal = 10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Mic,
                            contentDescription = "Adicionar novo fármaco por voz com IA",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (quickQuery.isNotBlank()) "+ Adicionar IA" else "Adicionar por Voz",
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                if (voiceController.isListening) {
                    Surface(
                        color = CrimsonAlert.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(CrimsonAlert)
                            )
                            Text(
                                text = "Ouvindo em Português... Diga o nome do fármaco (toque novamente para parar).",
                                style = MaterialTheme.typography.labelMedium,
                                color = CrimsonAlert
                            )
                        }
                    }
                }
            }
        }

        // Featured 3 Reference Drugs
        if (featuredDrugs.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Fármacos de Referência (Início Rápido)",
                    style = MaterialTheme.typography.titleSmall
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    featuredDrugs.forEach { drug ->
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            modifier = Modifier
                                .width(205.dp)
                                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(14.dp))
                                .clickable { onSelectDrugAndOpenAtlas(drug) }
                                .testTag("home_featured_${drug.id}")
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = drug.name,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = ElectricCyan,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = drug.drugBankId,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = AmberEnzyme
                                )
                                Text(
                                    text = "${drug.resolvedOrgan().displayName} • ${drug.resolvedCellType().displayName}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }

        // Quick shortcuts for the new Endocrine / Exocrine / Lymphoid organs in the Atlas
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Órgãos Endócrinos, Exócrinos & Linfoides no Atlas",
                style = MaterialTheme.typography.titleSmall
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                endocrineOrgs.forEach { organ ->
                    FilterChip(
                        selected = false,
                        onClick = { onSelectOrganAndOpenAtlas(organ) },
                        label = { Text(organ.displayName, style = MaterialTheme.typography.labelMedium) },
                        modifier = Modifier.testTag("home_organ_${organ.name}")
                    )
                }
            }
        }

        // Module Cards Grid (2x2)
        Text(
            text = "Módulos do Simulador",
            style = MaterialTheme.typography.titleSmall
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            HomeModuleCard(
                title = "Corpo PK",
                subtitle = "${VirtualOrgan.entries.size} órgãos anatômicos & Cp(t)",
                icon = Icons.Default.AccessibilityNew,
                accent = ElectricCyan,
                onClick = { onNavigate(MainDestination.SIMULATOR) },
                modifier = Modifier.weight(1f).testTag("home_module_simulator")
            )
            HomeModuleCard(
                title = "${TargetCellType.entries.size} Células-Alvo",
                subtitle = "Mecanismos & desfecho imune",
                icon = Icons.Default.Biotech,
                accent = BioEmerald,
                onClick = { onNavigate(MainDestination.CELLS) },
                modifier = Modifier.weight(1f).testTag("home_module_cells")
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            HomeModuleCard(
                title = "Hepatócito CYP",
                subtitle = "Fase I, Fase II & depuração",
                icon = Icons.Default.Science,
                accent = AmberEnzyme,
                onClick = { onNavigate(MainDestination.HEPATOCYTE) },
                modifier = Modifier.weight(1f).testTag("home_module_hepatocyte")
            )
            HomeModuleCard(
                title = "Tabela & IA",
                subtitle = "${drugs.size} fichas + DrugBank IA",
                icon = Icons.Default.TableChart,
                accent = OncologyViolet,
                onClick = { onNavigate(MainDestination.TABLE) },
                modifier = Modifier.weight(1f).testTag("home_module_table")
            )
        }

        OutlinedButton(
            onClick = onOpenAiDialog,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("home_open_ai_dialog_btn")
        ) {
            Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = ElectricCyan, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text("Extrair Novo Fármaco via DrugBank + Gemini")
        }
    }
}

@Composable
private fun HomeStatBadge(text: String, accent: Color) {
    Surface(
        color = accent.copy(alpha = 0.22f),
        shape = RoundedCornerShape(8.dp),
        modifier = Modifier.border(1.dp, accent.copy(alpha = 0.65f), RoundedCornerShape(8.dp))
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Composable
private fun HomeModuleCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = modifier
            .border(1.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = accent,
                modifier = Modifier.size(22.dp)
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
