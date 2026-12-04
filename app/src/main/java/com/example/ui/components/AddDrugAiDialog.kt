package com.example.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.AiAddUiState
import com.example.ui.theme.AmberEnzyme
import com.example.ui.theme.BioEmerald
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.ElectricCyan

private val SUGGESTED_DRUGBANK_QUERIES = listOf(
    "Bedaquilina (DB08903)",
    "Linezolida (DB00601)",
    "Vancomicina (DB00512)",
    "Rivaroxabana (DB06228)",
    "Voriconazol (DB00582)"
)

@Composable
fun AddDrugAiDialog(
    uiState: AiAddUiState,
    initialQuery: String = "",
    onDismiss: () -> Unit,
    onGenerate: (String) -> Unit
) {
    var query by remember { mutableStateOf(initialQuery) }
    var voiceFeedback by remember { mutableStateOf<String?>(null) }
    val context = LocalContext.current

    LaunchedEffect(initialQuery) {
        if (initialQuery.isNotBlank()) {
            query = initialQuery
        }
    }

    val voiceController = rememberVoiceInputController(
        onResult = { spoken ->
            voiceFeedback = null
            query = cleanSpokenDrugQuery(spoken)
        },
        onError = { msg -> voiceFeedback = msg }
    )

    AlertDialog(
        onDismissRequest = {
            if (!uiState.isLoading) onDismiss()
        },
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = ElectricCyan)
                Spacer(Modifier.width(8.dp))
                Text("Módulo DrugBank + Gemini", style = MaterialTheme.typography.titleLarge)
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_pharma_banner),
                    contentDescription = "Ilustração molecular farmacológica",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(92.dp)
                        .clip(RoundedCornerShape(12.dp))
                )

                Text(
                    text = "Consulta estruturada ao DrugBank (go.drugbank.com) + PubChem integrada ao Gemini via Firebase AI Logic (autenticado automaticamente pelo App Check, sem necessidade de chave API manual) para preencher PK, PD, metabolismo hepático e todos os layouts de células humanas e microrganismos.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                OutlinedTextField(
                    value = query,
                    onValueChange = {
                        query = it
                        voiceFeedback = null
                    },
                    label = { Text("Nome do fármaco ou código DrugBank") },
                    placeholder = { Text("Ex: Bedaquilina, Semaglutida, DB08903...") },
                    singleLine = true,
                    enabled = !uiState.isLoading,
                    trailingIcon = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (query.isNotEmpty() && !uiState.isLoading) {
                                IconButton(onClick = { query = "" }) {
                                    Icon(Icons.Default.Clear, contentDescription = "Limpar campo")
                                }
                            }
                            IconButton(
                                onClick = {
                                    voiceFeedback = null
                                    voiceController.startListening()
                                },
                                enabled = !uiState.isLoading,
                                modifier = Modifier.testTag("voice_ai_dialog_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Mic,
                                    contentDescription = "Ditar nome do fármaco por voz",
                                    tint = if (voiceController.isListening) CrimsonAlert else ElectricCyan
                                )
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("ai_drug_query_input")
                )

                if (voiceController.isListening) {
                    Text(
                        text = "Ouvindo em Português... Diga o nome do fármaco.",
                        style = MaterialTheme.typography.labelSmall,
                        color = CrimsonAlert
                    )
                } else if (!voiceFeedback.isNullOrBlank()) {
                    Text(
                        text = voiceFeedback!!,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    SUGGESTED_DRUGBANK_QUERIES.forEach { suggestion ->
                        AssistChip(
                            onClick = { query = suggestion },
                            enabled = !uiState.isLoading,
                            label = { Text(suggestion, style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }

                OutlinedButton(
                    onClick = {
                        val url = if (query.isBlank()) {
                            "https://go.drugbank.com"
                        } else {
                            "https://go.drugbank.com/unearth/q?query=${Uri.encode(query.trim())}"
                        }
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Abrir ficha no go.drugbank.com")
                    Spacer(Modifier.width(6.dp))
                    Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(15.dp))
                }

                when (uiState) {
                    is AiAddUiState.LookingUpDrugBank -> {
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.padding(10.dp)
                            ) {
                                CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.5.dp)
                                Text(
                                    text = "Etapa 1/2: Consultando DrugBank e PubChem para \"${uiState.query}\"...",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = AmberEnzyme
                                )
                            }
                        }
                    }

                    is AiAddUiState.ExtractingWithGemini -> {
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.padding(10.dp)
                            ) {
                                CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.5.dp)
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = if (uiState.bytesReceived > 0) {
                                            "Etapa 2/2: Extraindo PK/PD, CYP450 e cascata celular (${uiState.bytesReceived} bytes)..."
                                        } else {
                                            "Etapa 2/2: Estruturando via Gemini (Firebase AI Logic)..."
                                        },
                                        style = MaterialTheme.typography.labelMedium,
                                        color = ElectricCyan
                                    )
                                    Text(
                                        text = uiState.sourceBadge,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }

                    is AiAddUiState.Success -> {
                        val added = uiState.addedDrug
                        Surface(
                            color = BioEmerald.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = BioEmerald)
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        "${added.name} (${added.drugBankId}) adicionado!",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = BioEmerald
                                    )
                                }
                                if (added.molecularFormula.isNotBlank()) {
                                    Text(
                                        "Fórmula: ${added.molecularFormula} • Layout: ${added.resolvedCellType().displayName}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ElectricCyan
                                    )
                                }
                                added.resolvedCellSteps().forEach { step ->
                                    Text(
                                        text = "• $step",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                            }
                        }
                    }

                    is AiAddUiState.Error -> {
                        Surface(
                            color = MaterialTheme.colorScheme.error.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = uiState.message,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }

                    AiAddUiState.Idle -> Unit
                }
            }
        },
        confirmButton = {
            if (uiState is AiAddUiState.Success) {
                Button(onClick = onDismiss) {
                    Text("Simular Agora")
                }
            } else {
                Button(
                    onClick = { onGenerate(query) },
                    enabled = query.isNotBlank() && !uiState.isLoading,
                    modifier = Modifier.testTag("ai_generate_confirm_btn")
                ) {
                    Text("Extrair via DrugBank + IA")
                }
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                enabled = !uiState.isLoading
            ) {
                Text("Fechar")
            }
        }
    )
}
