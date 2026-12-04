package com.example.backend

import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.util.Locale

private const val TAG = "DrugBankLookupService"
private const val CONNECT_TIMEOUT_MS = 5_000
private const val READ_TIMEOUT_MS = 7_000
private val DRUGBANK_ID_REGEX = Regex("\\bDB\\d{5}\\b", RegexOption.IGNORE_CASE)
private val META_DESC_REGEX = Regex(
    """<meta\s+(?:name|property)=["'](?:description|og:description)["']\s+content=["']([^"']+)["']""",
    RegexOption.IGNORE_CASE
)
private val TITLE_REGEX = Regex("""<title[^>]*>(.*?)</title>""", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL))
private val HTML_TAG_REGEX = Regex("""<[^>]+>""")

data class DrugBankLookupResult(
    val originalQuery: String,
    val normalizedNameQuery: String,
    val drugBankId: String = "",
    val molecularFormula: String = "",
    val molecularWeight: String = "",
    val iupacName: String = "",
    val canonicalSmiles: String = "",
    val pubChemCid: String = "",
    val drugBankTitle: String = "",
    val drugBankExcerpt: String = "",
    val drugBankDirectReachable: Boolean = false,
    val pubChemReachable: Boolean = false
) {
    fun buildSourceBadge(): String {
        val parts = mutableListOf<String>()
        if (drugBankDirectReachable && drugBankId.isNotBlank()) {
            parts += "go.drugbank.com ($drugBankId)"
        } else if (drugBankId.isNotBlank()) {
            parts += "DrugBank ID $drugBankId"
        }
        if (pubChemReachable && molecularFormula.isNotBlank()) {
            parts += "PubChem ($molecularFormula)"
        }
        if (parts.isEmpty()) {
            return "Base estruturada DrugBank + Gemini (Firebase AI Logic)"
        }
        return parts.joinToString(" • ") + " + Gemini AI"
    }

    fun toPromptContext(): String {
        val sb = StringBuilder()
        sb.appendLine("DADOS RECUPERADOS DO BACKEND (DrugBank & PubChem):")
        if (drugBankId.isNotBlank()) sb.appendLine("- Código DrugBank detectado: $drugBankId")
        if (drugBankTitle.isNotBlank()) sb.appendLine("- Título DrugBank: $drugBankTitle")
        if (drugBankExcerpt.isNotBlank()) sb.appendLine("- Resumo DrugBank: $drugBankExcerpt")
        if (molecularFormula.isNotBlank()) sb.appendLine("- Fórmula Molecular: $molecularFormula")
        if (molecularWeight.isNotBlank()) sb.appendLine("- Massa Molar: $molecularWeight g/mol")
        if (iupacName.isNotBlank()) sb.appendLine("- Nome IUPAC: $iupacName")
        if (canonicalSmiles.isNotBlank()) sb.appendLine("- SMILES: $canonicalSmiles")
        if (pubChemCid.isNotBlank()) sb.appendLine("- PubChem CID: $pubChemCid")
        if (!drugBankDirectReachable && !pubChemReachable) {
            sb.appendLine("- Consulta HTTP direta indisponível/protegida no momento; utilize o conhecimento curado do catálogo DrugBank (https://go.drugbank.com) para preencher todos os campos com rigor científico.")
        }
        return sb.toString().trim()
    }
}

internal data class PubChemParsed(
    val cid: String = "",
    val molecularFormula: String = "",
    val molecularWeight: String = "",
    val iupacName: String = "",
    val canonicalSmiles: String = ""
)

internal data class DrugBankHtmlParsed(
    val drugBankId: String = "",
    val title: String = "",
    val excerpt: String = ""
)

class DrugBankLookupService {

    suspend fun lookup(rawQuery: String): DrugBankLookupResult = withContext(Dispatchers.IO) {
        val trimmed = rawQuery.trim()
        val embeddedDbId = extractDrugBankId(trimmed)
        val cleanName = stripDrugBankCodeFromQuery(trimmed)

        val dbHtmlResult = fetchDrugBankHtml(cleanName, embeddedDbId)
        val pubChemResult = fetchPubChemProperties(cleanName)

        val resolvedDbId = dbHtmlResult?.drugBankId?.takeIf { it.isNotBlank() } ?: embeddedDbId

        DrugBankLookupResult(
            originalQuery = trimmed,
            normalizedNameQuery = cleanName,
            drugBankId = resolvedDbId,
            molecularFormula = pubChemResult?.molecularFormula.orEmpty(),
            molecularWeight = pubChemResult?.molecularWeight.orEmpty(),
            iupacName = pubChemResult?.iupacName.orEmpty(),
            canonicalSmiles = pubChemResult?.canonicalSmiles.orEmpty(),
            pubChemCid = pubChemResult?.cid.orEmpty(),
            drugBankTitle = dbHtmlResult?.title.orEmpty(),
            drugBankExcerpt = dbHtmlResult?.excerpt.orEmpty(),
            drugBankDirectReachable = dbHtmlResult != null &&
                (dbHtmlResult.excerpt.isNotBlank() || dbHtmlResult.drugBankId.isNotBlank()),
            pubChemReachable = pubChemResult != null && pubChemResult.molecularFormula.isNotBlank()
        )
    }

    private fun fetchDrugBankHtml(nameQuery: String, knownDbId: String): DrugBankHtmlParsed? {
        val url = if (knownDbId.isNotBlank()) {
            "https://go.drugbank.com/drugs/${URLEncoder.encode(knownDbId, "UTF-8")}"
        } else {
            "https://go.drugbank.com/unearth/q?searcher=drugs&query=${URLEncoder.encode(nameQuery, "UTF-8")}"
        }
        val html = executeHttpGet(url) ?: return null
        val parsed = parseDrugBankHtml(html)
        if (parsed.title.contains("Just a moment", ignoreCase = true) ||
            parsed.title.contains("Attention Required", ignoreCase = true)
        ) {
            return null
        }
        return parsed
    }

    private fun fetchPubChemProperties(nameQuery: String): PubChemParsed? {
        if (nameQuery.isBlank()) return null
        val encoded = URLEncoder.encode(nameQuery, "UTF-8").replace("+", "%20")
        val url = "https://pubchem.ncbi.nlm.nih.gov/rest/pug/compound/name/$encoded" +
            "/property/MolecularFormula,MolecularWeight,IUPACName,CanonicalSMILES/JSON"
        val json = executeHttpGet(url) ?: return null
        return parsePubChemPropertyJson(json)
    }

    private fun executeHttpGet(urlString: String): String? {
        var connection: HttpURLConnection? = null
        return try {
            val url = URL(urlString)
            connection = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = CONNECT_TIMEOUT_MS
                readTimeout = READ_TIMEOUT_MS
                instanceFollowRedirects = true
                setRequestProperty("User-Agent", "PharmaSimAndroid/1.0 (Academic Pharmacology Simulator)")
                setRequestProperty("Accept", "application/json,text/html;q=0.9")
            }
            val code = connection.responseCode
            if (code !in 200..299) {
                Log.d(TAG, "HTTP $code from $urlString")
                return null
            }
            BufferedReader(InputStreamReader(connection.inputStream)).use { reader ->
                val sb = StringBuilder()
                val buf = CharArray(4096)
                var total = 0
                while (total < 120_000) {
                    val read = reader.read(buf)
                    if (read <= 0) break
                    sb.append(buf, 0, read)
                    total += read
                }
                sb.toString()
            }
        } catch (e: Exception) {
            Log.d(TAG, "Lookup skipped for $urlString: ${e.message}")
            null
        } finally {
            connection?.disconnect()
        }
    }

    companion object {
        fun extractDrugBankId(input: String): String {
            return DRUGBANK_ID_REGEX.find(input)?.value?.uppercase(Locale.ROOT).orEmpty()
        }

        fun stripDrugBankCodeFromQuery(input: String): String {
            return input
                .replace(Regex("""\(\s*DB\d{5}\s*\)""", RegexOption.IGNORE_CASE), "")
                .replace(DRUGBANK_ID_REGEX, "")
                .replace(Regex("""\s+"""), " ")
                .trim()
                .ifBlank { input.trim() }
        }

        private fun extractJsonStringField(json: String, field: String): String {
            val pattern = Regex(""""${Regex.escape(field)}"\s*:\s*"((?:\\.|[^"\\])*)"""")
            return pattern.find(json)?.groupValues?.getOrNull(1)
                ?.replace("\\\"", "\"")
                ?.replace("\\\\", "\\")
                ?.trim()
                .orEmpty()
        }

        private fun extractJsonNumberOrStringField(json: String, field: String): String {
            val str = extractJsonStringField(json, field)
            if (str.isNotBlank()) return str
            val numPattern = Regex(""""${Regex.escape(field)}"\s*:\s*([0-9]+(?:\.[0-9]+)?)""")
            return numPattern.find(json)?.groupValues?.getOrNull(1)?.trim().orEmpty()
        }

        internal fun parsePubChemPropertyJson(jsonText: String): PubChemParsed? {
            if (!jsonText.contains("PropertyTable") || !jsonText.contains("Properties")) return null
            val cid = extractJsonNumberOrStringField(jsonText, "CID")
            val formula = extractJsonStringField(jsonText, "MolecularFormula")
            val weight = extractJsonNumberOrStringField(jsonText, "MolecularWeight")
            val iupac = extractJsonStringField(jsonText, "IUPACName")
            val smiles = extractJsonStringField(jsonText, "CanonicalSMILES")
                .ifBlank { extractJsonStringField(jsonText, "ConnectivitySMILES") }
                .ifBlank { extractJsonStringField(jsonText, "IsomericSMILES") }
            if (cid.isBlank() && formula.isBlank() && weight.isBlank()) return null
            return PubChemParsed(
                cid = cid,
                molecularFormula = formula,
                molecularWeight = weight,
                iupacName = iupac,
                canonicalSmiles = smiles
            )
        }

        internal fun parseDrugBankHtml(html: String): DrugBankHtmlParsed {
            val dbId = extractDrugBankId(html)
            val title = TITLE_REGEX.find(html)
                ?.groupValues
                ?.getOrNull(1)
                ?.replace(HTML_TAG_REGEX, "")
                ?.replace(Regex("""\s+"""), " ")
                ?.trim()
                .orEmpty()
            val excerpt = META_DESC_REGEX.find(html)
                ?.groupValues
                ?.getOrNull(1)
                ?.replace("&quot;", "\"")
                ?.replace("&amp;", "&")
                ?.replace("&#39;", "'")
                ?.replace(Regex("""\s+"""), " ")
                ?.trim()
                .orEmpty()
            return DrugBankHtmlParsed(
                drugBankId = dbId,
                title = title,
                excerpt = excerpt
            )
        }
    }
}
