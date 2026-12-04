package com.example.ai

import android.util.Log
import com.example.backend.DrugBankLookupResult
import com.example.backend.DrugBankLookupService
import com.example.data.model.AntimicrobialSubtype
import com.example.data.model.DrugEntity
import com.example.data.model.TargetCellType
import com.example.data.model.TherapeuticArea
import com.example.data.model.VirtualOrgan
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject
import java.util.Locale

private const val TAG = "DrugBankAiService"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

sealed interface DrugSynthesisStage {
    data class LookingUpDrugBank(val query: String) : DrugSynthesisStage
    data class StreamingGeminiExtraction(
        val bytesReceived: Int,
        val sourceBadge: String
    ) : DrugSynthesisStage
}

class DrugBankAiService(
    private val lookupService: DrugBankLookupService = DrugBankLookupService()
) {

    private val drugSchema = Schema.obj(
        properties = mapOf(
            "name" to Schema.string(description = "Nome oficial do fármaco em português"),
            "drugBankId" to Schema.string(description = "Código DrugBank (ex: DB00316)"),
            "molecularFormula" to Schema.string(description = "Fórmula molecular química (ex: C14H12F3N3O5) ou 'Biológico (mAb/CAR-T)'"),
            "therapeuticArea" to Schema.enumeration(
                values = TherapeuticArea.entries.map { it.name },
                description = "Área terapêutica principal"
            ),
            "antimicrobialSubtype" to Schema.enumeration(
                values = AntimicrobialSubtype.entries.map { it.name },
                description = "Subtipo antimicrobiano ou NONE"
            ),
            "drugClass" to Schema.string(description = "Classe farmacológica concisa em português"),
            "primaryOrgan" to Schema.enumeration(
                values = VirtualOrgan.entries.map { it.name },
                description = "Órgão principal do local de ação no corpo humano virtual"
            ),
            "targetCellType" to Schema.enumeration(
                values = TargetCellType.entries.map { it.name },
                description = "Tipo de célula ou microrganismo-alvo entre os ${TargetCellType.entries.size} layouts disponíveis"
            ),
            "route" to Schema.string(description = "Via de administração principal (VO, IV, SC, etc)"),
            "bioavailabilityPercent" to Schema.integer(description = "Biodisponibilidade oral ou sistêmica (0 a 100)"),
            "tmaxHours" to Schema.double(description = "Tempo para concentração máxima Tmax em horas"),
            "halfLifeHours" to Schema.double(description = "Meia-vida de eliminação t1/2 em horas"),
            "vdLiters" to Schema.double(description = "Volume aparente de distribuição em litros (adulto 70kg)"),
            "proteinBindingPercent" to Schema.integer(description = "Ligação a proteínas plasmáticas (0 a 100)"),
            "clearanceRoute" to Schema.string(description = "Via principal de depuração"),
            "molecularTarget" to Schema.string(description = "Alvo molecular específico (receptor, enzima, canal)"),
            "mechanismOfAction" to Schema.string(description = "Mecanismo de ação celular e molecular detalhado em português"),
            "chemicalReaction" to Schema.string(description = "Equação ou reação química/bioquímica resumida da ação do fármaco"),
            "cellularEffect" to Schema.string(description = "Efeito fisiológico ou citotóxico resultante na célula-alvo"),
            "cellStep1Entry" to Schema.string(description = "Etapa 1 na célula-alvo: captação, transporte ou ligação ao receptor de membrana"),
            "cellStep2Reaction" to Schema.string(description = "Etapa 2 na célula-alvo: reação bioquímica intracelular ou inibição enzimática"),
            "cellStep3Outcome" to Schema.string(description = "Etapa 3 na célula-alvo: desfecho estrutural/metabólico final na organela"),
            "phase1Pathway" to Schema.string(description = "Via metabólica hepática de Fase I (CYP450, hidrólise, redução, ou sem Fase I)"),
            "phase1Reaction" to Schema.string(description = "Equação bioquímica da reação de Fase I no hepatócito"),
            "phase2Pathway" to Schema.string(description = "Via metabólica de Fase II (UGT, SULT, GST, NAT2, ou ausente)"),
            "phase2Reaction" to Schema.string(description = "Equação bioquímica da conjugação de Fase II"),
            "cypRole" to Schema.string(description = "Papel em enzimas CYP450/transportadores (substrato, inibidor, indutor)"),
            "activeMetabolites" to Schema.string(description = "Metabólitos ativos ou tóxicos relevantes"),
            "biliaryRenalSplit" to Schema.string(description = "Proporção de excreção renal vs biliar/fecal"),
            "clinicalIndications" to Schema.string(description = "Principais indicações clínicas"),
            "interactionsAndToxicity" to Schema.string(description = "Principais interações medicamentosas e toxicidades")
        )
    )

    private fun buildConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = drugSchema
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val systemPrompt = content {
        text(
            "Você é o motor farmacológico estruturado do PharmaSim, especialista sênior em Farmacologia Clínica, " +
                "Farmacocinética (PK), Farmacodinâmica (PD) e Bioquímica Hepática. " +
                "Sempre integre os dados reais recuperados do DrugBank (https://go.drugbank.com) e PubChem quando fornecidos, " +
                "classifique corretamente o órgão-alvo em primaryOrgan (${VirtualOrgan.entries.joinToString { it.name }}) e o layout celular exclusivo em targetCellType (${TargetCellType.entries.joinToString { it.name }}), " +
                "e detalhe a cascata bioquímica intracelular em 3 etapas além das reações de Fase I e Fase II nos hepatócitos. " +
                "Responda exclusivamente no esquema JSON em português técnico preciso."
        )
    }

    private val primaryModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = buildConfig(ThinkingLevel.LOW),
            systemInstruction = systemPrompt
        )
    }

    private val fallbackModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = buildConfig(ThinkingLevel.MINIMAL),
            systemInstruction = systemPrompt
        )
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { it in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(block: suspend (GenerativeModel) -> T): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out; failing over to flash-lite", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Primary model hit transient error; failing over to flash-lite", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    suspend fun synthesizeDrugWithDrugBankPipeline(
        drugQuery: String,
        onStageUpdate: (DrugSynthesisStage) -> Unit = {}
    ): DrugEntity {
        onStageUpdate(DrugSynthesisStage.LookingUpDrugBank(drugQuery))
        val lookupResult = lookupService.lookup(drugQuery)
        val sourceBadge = lookupResult.buildSourceBadge()
        onStageUpdate(DrugSynthesisStage.StreamingGeminiExtraction(0, sourceBadge))

        val prompt = buildExtractionPrompt(drugQuery, lookupResult)

        val jsonText = runWithFallback { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                    onStageUpdate(
                        DrugSynthesisStage.StreamingGeminiExtraction(
                            bytesReceived = buffer.length,
                            sourceBadge = sourceBadge
                        )
                    )
                }
            }
            buffer.toString()
        }

        if (jsonText.isBlank()) {
            throw IllegalStateException("O modelo Gemini retornou uma resposta JSON vazia.")
        }

        return mapJsonToDrugEntity(jsonText, lookupResult)
    }

    private fun buildExtractionPrompt(
        drugQuery: String,
        lookup: DrugBankLookupResult
    ): String = """
        Extraia e estruture a ficha farmacológica completa para o fármaco solicitado: "$drugQuery".

        ${lookup.toPromptContext()}

        REQUISITOS OBRIGATÓRIOS PARA PREENCHIMENTO DOS MODELOS DO SIMULADOR:
        1. Farmacocinética (PK): F%, Tmax (h), t1/2 (h), Vd (L/70kg), ligação proteica (%), via de depuração e via principal.
        2. Farmacodinâmica & Mecanismo de Ação: alvo molecular exato, equação química resumida e efeito celular.
        3. Preenchimento dos Layouts Celulares (${TargetCellType.entries.size} tipos, incluindo células alfa/beta/gama pancreáticas, endotélio, plaqueta, parede gástrica, osso, tireoide, imune e microrganismos): escolha o layout mais adequado em targetCellType e preencha
           cellStep1Entry (captação/ligação), cellStep2Reaction (reação bioquímica intracelular) e
           cellStep3Outcome (desfecho na organela) com verbos técnicos e reagentes específicos.
        4. Metabolismo Hepático nos Hepatócitos: vias e equações bioquímicas de Fase I (CYP450/redução/hidrólise) e
           Fase II (UGT/SULT/GST/NAT2), papel em CYP450, metabólitos ativos/tóxicos e proporção renal vs biliar.
    """.trimIndent()

    private fun mapJsonToDrugEntity(
        jsonText: String,
        lookup: DrugBankLookupResult
    ): DrugEntity {
        val json = JSONObject(jsonText)
        val rawName = json.getString("name").trim()
        val slug = rawName.lowercase(Locale.ROOT)
            .replace(Regex("[^a-z0-9]+"), "_")
            .trim('_')
            .ifBlank { "custom_drug" }

        val resolvedDrugBankId = json.optString("drugBankId", "")
            .trim()
            .ifBlank { lookup.drugBankId.ifBlank { "DrugBank" } }

        val resolvedFormula = json.optString("molecularFormula", "")
            .trim()
            .ifBlank { lookup.molecularFormula }

        val step1 = json.optString("cellStep1Entry", "").trim()
        val step2 = json.optString("cellStep2Reaction", "").trim()
        val step3 = json.optString("cellStep3Outcome", "").trim()
        val combinedSteps = listOf(step1, step2, step3)
            .filter { it.isNotBlank() }
            .joinToString(" | ")

        return DrugEntity(
            id = "ai_${slug}_${System.currentTimeMillis() % 100000}",
            name = rawName,
            drugBankId = resolvedDrugBankId,
            isFeaturedDocDrug = false,
            isAiGenerated = true,
            therapeuticArea = json.optString("therapeuticArea", TherapeuticArea.OUTROS_CLINICOS.name),
            antimicrobialSubtype = json.optString("antimicrobialSubtype", AntimicrobialSubtype.NONE.name),
            drugClass = json.optString("drugClass", "Fármaco Adicionado via IA"),
            primaryOrgan = json.optString("primaryOrgan", VirtualOrgan.FIGADO.name),
            targetCellType = json.optString("targetCellType", TargetCellType.HEPATOCITO.name),
            route = json.optString("route", "VO"),
            bioavailabilityPercent = json.optInt("bioavailabilityPercent", 75).coerceIn(0, 100),
            tmaxHours = json.optDouble("tmaxHours", 2.0).coerceAtLeast(0.05),
            halfLifeHours = json.optDouble("halfLifeHours", 8.0).coerceAtLeast(0.1),
            vdLiters = json.optDouble("vdLiters", 60.0).coerceAtLeast(1.0),
            proteinBindingPercent = json.optInt("proteinBindingPercent", 50).coerceIn(0, 100),
            clearanceRoute = json.optString("clearanceRoute", "Hepática + Renal"),
            molecularTarget = json.optString("molecularTarget", "Alvo molecular específico"),
            mechanismOfAction = json.optString("mechanismOfAction", ""),
            chemicalReaction = json.optString("chemicalReaction", ""),
            cellularEffect = json.optString("cellularEffect", ""),
            phase1Pathway = json.optString("phase1Pathway", "Oxidação CYP450"),
            phase1Reaction = json.optString("phase1Reaction", ""),
            phase2Pathway = json.optString("phase2Pathway", "Glicuronidação (UGT)"),
            phase2Reaction = json.optString("phase2Reaction", ""),
            cypRole = json.optString("cypRole", "Substrato CYP"),
            activeMetabolites = json.optString("activeMetabolites", "Metabólitos polares"),
            biliaryRenalSplit = json.optString("biliaryRenalSplit", "50% Renal / 50% Biliar"),
            clinicalIndications = json.optString("clinicalIndications", ""),
            interactionsAndToxicity = json.optString("interactionsAndToxicity", ""),
            createdAtMillis = System.currentTimeMillis(),
            molecularFormula = resolvedFormula,
            cellBiochemSteps = combinedSteps,
            drugBankSourceNote = lookup.buildSourceBadge()
        )
    }
}
