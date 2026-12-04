package com.example.ui.components

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat

private val VOICE_COMMAND_PREFIXES = listOf(
    "adicionar no catalogo ",
    "adicionar no catálogo ",
    "adicione no catalogo ",
    "adicione no catálogo ",
    "adicionar o farmaco ",
    "adicionar o fármaco ",
    "adicionar farmaco ",
    "adicionar fármaco ",
    "adicione o farmaco ",
    "adicione o fármaco ",
    "adicione farmaco ",
    "adicione fármaco ",
    "adicionar medicamento ",
    "adicione medicamento ",
    "adicionar ",
    "adicione ",
    "cadastrar o farmaco ",
    "cadastrar o fármaco ",
    "cadastrar farmaco ",
    "cadastrar fármaco ",
    "cadastrar ",
    "cadastre ",
    "pesquisar o farmaco ",
    "pesquisar o fármaco ",
    "pesquisar farmaco ",
    "pesquisar fármaco ",
    "pesquisar medicamento ",
    "pesquisar ",
    "pesquise ",
    "buscar o farmaco ",
    "buscar o fármaco ",
    "buscar farmaco ",
    "buscar fármaco ",
    "buscar medicamento ",
    "buscar ",
    "busque ",
    "procurar farmaco ",
    "procurar fármaco ",
    "procurar ",
    "procure ",
    "no catalogo ",
    "no catálogo ",
    "do catalogo ",
    "do catálogo ",
    "por voz ",
    "com ia ",
    "via ia ",
    "o farmaco ",
    "o fármaco ",
    "farmaco ",
    "fármaco ",
    "o medicamento ",
    "medicamento ",
    "remedio ",
    "remédio "
)

/**
 * Strips common Portuguese voice assistant prefixes so spoken commands like
 * "Adicionar Semaglutida" or "Pesquisar levotiroxina" resolve cleanly to the drug name.
 */
fun cleanSpokenDrugQuery(raw: String): String {
    var cleaned = raw.trim().trim(',', '.', ';', ':', '!', '?')
    var changed = true
    while (changed) {
        changed = false
        val lower = cleaned.lowercase()
        for (prefix in VOICE_COMMAND_PREFIXES) {
            if (lower.startsWith(prefix)) {
                cleaned = cleaned.substring(prefix.length).trim().trim(',', '.', ';', ':', '!', '?')
                changed = true
                break
            }
        }
    }
    return cleaned
}

@Stable
class VoiceInputController(
    val isListening: Boolean,
    private val launchAction: () -> Unit
) {
    fun startListening() {
        launchAction()
    }
}

@Composable
fun rememberVoiceInputController(
    onResult: (String) -> Unit,
    onError: (String) -> Unit
): VoiceInputController {
    val context = LocalContext.current
    val currentOnResult by rememberUpdatedState(onResult)
    val currentOnError by rememberUpdatedState(onError)
    var isListening by remember { mutableStateOf(false) }

    val activityFallbackLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        isListening = false
        val spokenList = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
        val firstMatch = spokenList?.firstOrNull()?.let(::cleanSpokenDrugQuery).orEmpty()
        if (firstMatch.isNotBlank()) {
            currentOnResult(firstMatch)
        } else if (result.resultCode != android.app.Activity.RESULT_CANCELED) {
            currentOnError("Não foi possível reconhecer o nome do fármaco pela voz.")
        }
    }

    val recognizer = remember(context) {
        if (SpeechRecognizer.isRecognitionAvailable(context)) {
            runCatching { SpeechRecognizer.createSpeechRecognizer(context) }.getOrNull()
        } else {
            null
        }
    }

    fun launchSystemSpeechDialog() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "pt-BR")
            putExtra(RecognizerIntent.EXTRA_PROMPT, "Diga o nome do fármaco (ex: Semaglutida, Pretomanid)")
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 3)
        }
        val canResolve = intent.resolveActivity(context.packageManager) != null
        if (!canResolve) {
            isListening = false
            currentOnError("Serviço de reconhecimento de voz indisponível neste dispositivo. Digite o fármaco manualmente.")
            return
        }
        try {
            isListening = true
            activityFallbackLauncher.launch(intent)
        } catch (_: ActivityNotFoundException) {
            isListening = false
            currentOnError("Reconhecimento de voz não encontrado neste dispositivo.")
        } catch (_: SecurityException) {
            isListening = false
            currentOnError("Permissão de microfone necessária para pesquisa por voz.")
        }
    }

    DisposableEffect(recognizer) {
        if (recognizer != null) {
            recognizer.setRecognitionListener(object : RecognitionListener {
                override fun onReadyForSpeech(params: Bundle?) {
                    isListening = true
                }

                override fun onBeginningOfSpeech() = Unit
                override fun onRmsChanged(rmsdB: Float) = Unit
                override fun onBufferReceived(buffer: ByteArray?) = Unit
                override fun onEndOfSpeech() {
                    isListening = false
                }

                override fun onError(error: Int) {
                    isListening = false
                    val msg = when (error) {
                        SpeechRecognizer.ERROR_AUDIO -> "Erro ao capturar áudio do microfone."
                        SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Permissão de áudio negada."
                        SpeechRecognizer.ERROR_NO_MATCH -> "Nenhuma palavra reconhecida. Tente falar novamente."
                        SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "Tempo esgotado sem fala detectada."
                        SpeechRecognizer.ERROR_NETWORK, SpeechRecognizer.ERROR_NETWORK_TIMEOUT ->
                            "Sem conexão para reconhecimento de voz online."
                        else -> {
                            launchSystemSpeechDialog()
                            return
                        }
                    }
                    currentOnError(msg)
                }

                override fun onResults(results: Bundle?) {
                    isListening = false
                    val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    val firstMatch = matches?.firstOrNull()?.let(::cleanSpokenDrugQuery).orEmpty()
                    if (firstMatch.isNotBlank()) {
                        currentOnResult(firstMatch)
                    } else {
                        currentOnError("Não foi possível identificar o fármaco falado.")
                    }
                }

                override fun onPartialResults(partialResults: Bundle?) = Unit
                override fun onEvent(eventType: Int, params: Bundle?) = Unit
            })
        }
        onDispose {
            runCatching { recognizer?.destroy() }
        }
    }

    fun startInlineOrFallback() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "pt-BR")
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 3)
        }
        if (recognizer != null) {
            try {
                isListening = true
                recognizer.startListening(intent)
                return
            } catch (_: SecurityException) {
                isListening = false
                currentOnError("Permissão de microfone necessária para falar.")
                return
            } catch (_: Exception) {
                isListening = false
            }
        }
        launchSystemSpeechDialog()
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            startInlineOrFallback()
        } else {
            isListening = false
            currentOnError("Permissão de microfone necessária para pesquisar ou adicionar fármacos por voz.")
        }
    }

    val launchVoice = {
        if (isListening && recognizer != null) {
            runCatching { recognizer.stopListening() }
            isListening = false
        } else {
            val hasMicPermission = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.RECORD_AUDIO
            ) == PackageManager.PERMISSION_GRANTED
            if (hasMicPermission) {
                startInlineOrFallback()
            } else {
                permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
            }
        }
    }

    return remember(isListening) {
        VoiceInputController(
            isListening = isListening,
            launchAction = launchVoice
        )
    }
}
