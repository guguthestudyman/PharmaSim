package com.example.ui

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.BuildConfig
import com.example.ai.AppCheckDiagnostics
import com.example.ai.DrugBankAiService
import com.example.data.local.PharmaDatabase
import com.example.data.model.AntimicrobialSubtype
import com.example.data.model.DrugEntity
import com.example.data.model.TargetCellType
import com.example.data.model.TherapeuticArea
import com.example.data.model.VirtualOrgan
import com.example.data.repository.DrugRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

import com.example.ai.DrugSynthesisStage

private const val TAG = "PharmaViewModel"

sealed interface AiAddUiState {
    data object Idle : AiAddUiState
    data class LookingUpDrugBank(val query: String) : AiAddUiState
    data class ExtractingWithGemini(
        val bytesReceived: Int,
        val sourceBadge: String
    ) : AiAddUiState
    data class Success(val addedDrug: DrugEntity) : AiAddUiState
    data class Error(val message: String) : AiAddUiState

    val isLoading: Boolean
        get() = this is LookingUpDrugBank || this is ExtractingWithGemini
}

enum class MainDestination(val route: String, val label: String) {
    HOME("home", "Início"),
    SIMULATOR("simulator", "Corpo PK"),
    CELLS("cells", "Alvos"),
    HEPATOCYTE("hepatocyte", "Hepatócito"),
    TABLE("table", "Tabela")
}

class PharmaViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = DrugRepository(
        PharmaDatabase.getInstance(application).drugDao()
    )
    private val aiService = DrugBankAiService()

    val allDrugs: StateFlow<List<DrugEntity>> = repository.allDrugs
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    private val _selectedDrugId = MutableStateFlow("pretomanid")
    val selectedDrug: StateFlow<DrugEntity?> = combine(allDrugs, _selectedDrugId) { drugs, id ->
        drugs.firstOrNull { it.id == id } ?: drugs.firstOrNull()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    private val _selectedOrgan = MutableStateFlow(VirtualOrgan.PULMAO)
    val selectedOrgan: StateFlow<VirtualOrgan> = _selectedOrgan.asStateFlow()

    private val _selectedCellType = MutableStateFlow(TargetCellType.BACTERIA)
    val selectedCellType: StateFlow<TargetCellType> = _selectedCellType.asStateFlow()

    // PK Simulation controls (0h .. 24h)
    private val _pkTimeHours = MutableStateFlow(4.5f)
    val pkTimeHours: StateFlow<Float> = _pkTimeHours.asStateFlow()

    private val _isPkPlaying = MutableStateFlow(true)
    val isPkPlaying: StateFlow<Boolean> = _isPkPlaying.asStateFlow()

    private val _doseFactor = MutableStateFlow(1.0f)
    val doseFactor: StateFlow<Float> = _doseFactor.asStateFlow()

    // Comparative Table Filters
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _areaFilter = MutableStateFlow<TherapeuticArea?>(null)
    val areaFilter: StateFlow<TherapeuticArea?> = _areaFilter.asStateFlow()

    private val _antimicrobialFilter = MutableStateFlow<AntimicrobialSubtype?>(null)
    val antimicrobialFilter: StateFlow<AntimicrobialSubtype?> = _antimicrobialFilter.asStateFlow()

    val filteredDrugs: StateFlow<List<DrugEntity>> = combine(
        allDrugs,
        _searchQuery,
        _areaFilter,
        _antimicrobialFilter
    ) { drugs, query, area, antiSub ->
        val q = query.trim().lowercase()
        drugs.filter { drug ->
            val areaOk = area == null || drug.resolvedArea() == area
            val subOk = antiSub == null || drug.resolvedSubtype() == antiSub
            val queryOk = q.isEmpty() ||
                drug.name.lowercase().contains(q) ||
                drug.drugClass.lowercase().contains(q) ||
                drug.drugBankId.lowercase().contains(q) ||
                drug.molecularTarget.lowercase().contains(q) ||
                drug.cypRole.lowercase().contains(q)
            areaOk && subOk && queryOk
        }
    }.flowOn(Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    // AI DrugBank Dialog State
    private val _showAiDialog = MutableStateFlow(false)
    val showAiDialog: StateFlow<Boolean> = _showAiDialog.asStateFlow()

    private val _aiPrefillQuery = MutableStateFlow("")
    val aiPrefillQuery: StateFlow<String> = _aiPrefillQuery.asStateFlow()

    private val _aiUiState = MutableStateFlow<AiAddUiState>(AiAddUiState.Idle)
    val aiUiState: StateFlow<AiAddUiState> = _aiUiState.asStateFlow()

    // Theme toggle
    private val _isDarkTheme = MutableStateFlow(true)
    val isDarkTheme: StateFlow<Boolean> = _isDarkTheme.asStateFlow()

    // Track whether the Simulator tab is active so PK clock doesn't tick on other tabs
    private val _isSimulatorVisible = MutableStateFlow(true)

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
        viewModelScope.launch {
            while (true) {
                delay(90L)
                if (_isPkPlaying.value && _isSimulatorVisible.value) {
                    val next = _pkTimeHours.value + 0.18f
                    _pkTimeHours.value = if (next > 24f) 0f else next
                }
            }
        }
    }

    fun setSimulatorVisible(visible: Boolean) {
        _isSimulatorVisible.value = visible
    }

    fun selectDrug(drug: DrugEntity) {
        _selectedDrugId.value = drug.id
        _selectedOrgan.value = drug.resolvedOrgan()
        _selectedCellType.value = drug.resolvedCellType()
        _pkTimeHours.value = drug.tmaxHours.toFloat().coerceIn(0.5f, 22f)
    }

    fun selectOrgan(organ: VirtualOrgan) {
        _selectedOrgan.value = organ
    }

    fun selectCellType(cellType: TargetCellType) {
        _selectedCellType.value = cellType
    }

    fun setPkTimeHours(hours: Float) {
        _isPkPlaying.value = false
        _pkTimeHours.value = hours.coerceIn(0f, 24f)
    }

    fun togglePkPlay() {
        _isPkPlaying.value = !_isPkPlaying.value
    }

    fun setDoseFactor(factor: Float) {
        _doseFactor.value = factor.coerceIn(0.5f, 2.0f)
    }

    fun setSearchQuery(q: String) {
        _searchQuery.value = q
    }

    fun setAreaFilter(area: TherapeuticArea?) {
        _areaFilter.value = area
        if (area != TherapeuticArea.ANTIMICROBIANOS) {
            _antimicrobialFilter.value = null
        }
    }

    fun setAntimicrobialFilter(subtype: AntimicrobialSubtype?) {
        _antimicrobialFilter.value = subtype
        if (subtype != null) {
            _areaFilter.value = TherapeuticArea.ANTIMICROBIANOS
        }
    }

    fun toggleTheme() {
        _isDarkTheme.value = !_isDarkTheme.value
    }

    fun openAiDialog(prefillQuery: String = "") {
        _aiPrefillQuery.value = prefillQuery.trim()
        _aiUiState.value = AiAddUiState.Idle
        _showAiDialog.value = true
    }

    fun openAiDialogAndSynthesize(query: String) {
        val trimmed = query.trim()
        _aiPrefillQuery.value = trimmed
        _showAiDialog.value = true
        if (trimmed.isNotBlank()) {
            addDrugWithAi(trimmed)
        } else {
            _aiUiState.value = AiAddUiState.Idle
        }
    }

    fun closeAiDialog() {
        _showAiDialog.value = false
    }

    fun addDrugWithAi(query: String) {
        val trimmed = query.trim()
        if (trimmed.isBlank()) return
        viewModelScope.launch {
            _aiUiState.value = AiAddUiState.LookingUpDrugBank(trimmed)
            try {
                val created = aiService.synthesizeDrugWithDrugBankPipeline(trimmed) { stage ->
                    _aiUiState.value = when (stage) {
                        is DrugSynthesisStage.LookingUpDrugBank ->
                            AiAddUiState.LookingUpDrugBank(stage.query)
                        is DrugSynthesisStage.StreamingGeminiExtraction ->
                            AiAddUiState.ExtractingWithGemini(stage.bytesReceived, stage.sourceBadge)
                    }
                }
                repository.saveCustomDrug(created)
                selectDrug(created)
                _aiUiState.value = AiAddUiState.Success(created)
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI DrugBank synthesis timed out", e)
                _aiUiState.value = AiAddUiState.Error(
                    "Tempo esgotado ao consultar o Gemini. Verifique a conexão e tente novamente.\n" +
                        "[Build: ${BuildConfig.BUILD_TYPE} | ${AppCheckDiagnostics.statusSummary}]"
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI DrugBank synthesis failed", e)
                _aiUiState.value = AiAddUiState.Error(formatAiFailureMessage(e))
            }
        }
    }

    private fun formatAiFailureMessage(e: Exception): String {
        val rawMessage = buildString {
            append(e.localizedMessage ?: e::class.simpleName ?: "Erro desconhecido")
            val causeMsg = e.cause?.localizedMessage
            if (!causeMsg.isNullOrBlank() && causeMsg !in toString()) {
                append(" (").append(causeMsg).append(")")
            }
        }
        val lower = rawMessage.lowercase()
        val hint = when {
            "firebaseapp is not initialized" in lower || "initializeapp" in lower ->
                "O Firebase não foi inicializado neste APK porque o arquivo app/google-services.json não estava presente no build do GitHub."
            BuildConfig.DEBUG ->
                "Este APK foi compilado em modo Debug e o Firebase App Check bloqueia celulares físicos sem token de depuração. Gere e instale o APK Release."
            "403" in lower || "app check" in lower || "attestation" in lower || "recaptcha" in lower || "api key" in lower ->
                "Falha de autorização do Firebase App Check / assinatura SHA-256 ou reCAPTCHA no aparelho."
            else -> null
        }
        return buildString {
            if (hint != null) {
                appendLine(hint)
                appendLine()
            }
            appendLine("Detalhe: $rawMessage")
            append("[Build: ${BuildConfig.BUILD_TYPE} | ${AppCheckDiagnostics.statusSummary}]")
        }.trim()
    }

    fun deleteCustomDrug(drug: DrugEntity) {
        if (!drug.isAiGenerated) return
        viewModelScope.launch {
            repository.deleteCustomDrug(drug.id)
            if (_selectedDrugId.value == drug.id) {
                _selectedDrugId.value = "pretomanid"
            }
        }
    }
}
