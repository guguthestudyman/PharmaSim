package com.example

import com.example.backend.DrugBankLookupService
import com.example.data.model.TargetCellType
import com.example.data.model.VirtualOrgan
import com.example.data.seed.AntimicrobialDrugs
import com.example.data.seed.CnsDrugs
import com.example.data.seed.EndoOncoDrugs
import com.example.data.seed.EndocrineExocrineDrugs
import com.example.data.seed.ExpandedHumanCellDrugs
import com.example.data.seed.ExpandedMicrobeDrugs
import com.example.data.seed.FeaturedAndTbDrugs
import com.example.data.seed.ToxAndClinicalDrugs
import com.example.ui.components.BacteriaSubtype
import com.example.ui.components.FungusSubtype
import com.example.ui.components.HelminthSubtype
import com.example.ui.components.MechanismArchetype
import com.example.ui.components.ProtozoaSubtype
import com.example.ui.components.VirusSubtype
import com.example.ui.components.cleanSpokenDrugQuery
import com.example.ui.components.computeNormalizedConcentration
import com.example.ui.components.resolveBacteriaSubtype
import com.example.ui.components.resolveFungusSubtype
import com.example.ui.components.resolveHelminthSubtype
import com.example.ui.components.resolveMechanismVisualProfile
import com.example.ui.components.resolveProtozoaSubtype
import com.example.ui.components.resolveVirusSubtype
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PharmaCatalogAndPkTest {

    private val allSeedDrugs = FeaturedAndTbDrugs.items +
        AntimicrobialDrugs.items +
        CnsDrugs.items +
        EndoOncoDrugs.items +
        ToxAndClinicalDrugs.items +
        ExpandedHumanCellDrugs.items +
        ExpandedMicrobeDrugs.items +
        EndocrineExocrineDrugs.items

    @Test
    fun allSeedDrugIdsAreUniqueAndIncludeFeaturedThree() {
        val ids = allSeedDrugs.map { it.id }
        assertEquals(ids.size, ids.toSet().size)
        assertTrue(ids.containsAll(listOf("pretomanid", "zongertinibe", "zuranolona")))
        assertTrue(allSeedDrugs.size >= 175)
    }

    @Test
    fun allThirtyTargetCellLayoutsAndFifteenOrgansAreCovered() {
        val coveredCells = allSeedDrugs.map { it.resolvedCellType() }.toSet()
        assertEquals(30, TargetCellType.entries.size)
        assertEquals(TargetCellType.entries.toSet(), coveredCells)
        assertTrue(coveredCells.containsAll(listOf(
            TargetCellType.CELULA_BETA_PANCREATICA,
            TargetCellType.CELULA_ALFA_PANCREATICA,
            TargetCellType.CELULA_GAMA_PANCREATICA,
            TargetCellType.CELULA_HIPOFISARIA,
            TargetCellType.CELULA_PARATIREOIDE,
            TargetCellType.CELULA_ADRENOCORTICAL,
            TargetCellType.CELULA_ACINAR_EXOCRINA,
            TargetCellType.CELULA_ESPLENICA_TIMOCITO,
            TargetCellType.CELULA_GONADAL,
            TargetCellType.TIREOCITO,
            TargetCellType.UROTELIO_PROSTATA
        )))

        val coveredOrgans = allSeedDrugs.map { it.resolvedOrgan() }.toSet()
        assertEquals(15, VirtualOrgan.entries.size)
        assertEquals(VirtualOrgan.entries.toSet(), coveredOrgans)
    }

    @Test
    fun pkCurveComputesNonNegativePeakAndElimination() {
        val pretomanid = FeaturedAndTbDrugs.items.first { it.id == "pretomanid" }
        val c0 = computeNormalizedConcentration(pretomanid, 0f, 1.0f)
        val cTmax = computeNormalizedConcentration(pretomanid, pretomanid.tmaxHours.toFloat(), 1.0f)
        val cLate = computeNormalizedConcentration(pretomanid, 24f, 1.0f)

        assertEquals(0f, c0, 0.001f)
        assertTrue(cTmax > 0.6f)
        assertTrue(cTmax > cLate)
    }

    @Test
    fun featuredDrugsProvideMolecularFormulaAndThreeCellSteps() {
        val featured = FeaturedAndTbDrugs.items.filter { it.isFeaturedDocDrug }
        assertEquals(3, featured.size)
        featured.forEach { drug ->
            assertTrue("Missing formula for ${drug.name}", drug.molecularFormula.isNotBlank())
            assertEquals("Expected 3 cell steps for ${drug.name}", 3, drug.resolvedCellSteps().size)
        }
    }

    @Test
    fun drugBankParsersExtractIdsPubChemPropertiesAndHtmlMetadata() {
        assertEquals("DB08903", DrugBankLookupService.extractDrugBankId("Bedaquilina (DB08903)"))
        assertEquals("Bedaquilina", DrugBankLookupService.stripDrugBankCodeFromQuery("Bedaquilina (DB08903)"))

        val pubChemSample = """
            {
              "PropertyTable": {
                "Properties": [
                  {
                    "CID": 5388906,
                    "MolecularFormula": "C32H31BrN2O2",
                    "MolecularWeight": "555.5",
                    "IUPACName": "example-iupac",
                    "CanonicalSMILES": "COC1=NC2=C(C=C1)C=C(C=C2)C(C(C3=CC=CC=C3)C(C4=CC=CC=C4)CCN(C)C)O"
                  }
                ]
              }
            }
        """.trimIndent()
        val parsedPubChem = DrugBankLookupService.parsePubChemPropertyJson(pubChemSample)
        assertNotNull(parsedPubChem)
        assertEquals("5388906", parsedPubChem?.cid)
        assertEquals("C32H31BrN2O2", parsedPubChem?.molecularFormula)
        assertEquals("555.5", parsedPubChem?.molecularWeight)

        val htmlSample = """
            <html><head>
            <title>Bedaquiline: Uses, Interactions, Mechanism of Action | DrugBank Online</title>
            <meta name="description" content="Bedaquiline (DB08903) is a diarylquinoline antimycobacterial targeting ATP synthase." />
            </head><body></body></html>
        """.trimIndent()
        val parsedHtml = DrugBankLookupService.parseDrugBankHtml(htmlSample)
        assertEquals("DB08903", parsedHtml.drugBankId)
        assertTrue(parsedHtml.excerpt.contains("ATP synthase"))
    }

    @Test
    fun microorganismSubtypesDifferentiateSpecificSpeciesAccurately() {
        val pretomanid = allSeedDrugs.first { it.id == "pretomanid" }
        val bedaquilina = allSeedDrugs.first { it.id == "bedaquilina" }
        val delamanid = allSeedDrugs.first { it.id == "delamanid" }
        val linezolida = allSeedDrugs.first { it.id == "linezolida" }
        val meropenem = allSeedDrugs.first { it.id == "meropenem" }
        val amoxicilina = allSeedDrugs.first { it.id == "amoxicilina" }
        val bismuto = allSeedDrugs.first { it.id == "subsalicilato_bismuto" }
        val fidaxomicina = allSeedDrugs.first { it.id == "fidaxomicina" }
        val penicilinaG = allSeedDrugs.first { it.id == "penicilina_g" }
        val piperacilina = allSeedDrugs.first { it.id == "piperacilina_tazobactam" }
        val azitromicina = allSeedDrugs.first { it.id == "azitromicina" }

        assertEquals("Mycobacterium tuberculosis", BacteriaSubtype.MICOBACTERIA.displayName)
        assertEquals(BacteriaSubtype.MICOBACTERIA, resolveBacteriaSubtype(pretomanid))
        assertEquals(BacteriaSubtype.MICOBACTERIA, resolveBacteriaSubtype(bedaquilina))
        assertEquals(BacteriaSubtype.MICOBACTERIA, resolveBacteriaSubtype(delamanid))
        assertEquals(BacteriaSubtype.MICOBACTERIA, resolveBacteriaSubtype(linezolida))
        assertEquals(BacteriaSubtype.GRAM_NEGATIVA, resolveBacteriaSubtype(meropenem))
        assertEquals(BacteriaSubtype.GRAM_POSITIVA, resolveBacteriaSubtype(amoxicilina))
        assertEquals(BacteriaSubtype.HELICOBACTER_PYLORI, resolveBacteriaSubtype(bismuto))
        assertEquals(BacteriaSubtype.CLOSTRIDIOIDES_DIFFICILE, resolveBacteriaSubtype(fidaxomicina))
        assertEquals(BacteriaSubtype.TREPONEMA_PALLIDUM, resolveBacteriaSubtype(penicilinaG))
        assertEquals(BacteriaSubtype.PSEUDOMONAS_AERUGINOSA, resolveBacteriaSubtype(piperacilina))
        assertEquals(BacteriaSubtype.MYCOPLASMA_ATIPICA, resolveBacteriaSubtype(azitromicina))

        val metronidazol = allSeedDrugs.first { it.id == "metronidazol" }
        val cloroquina = allSeedDrugs.first { it.id == "cloroquina" }
        val benznidazol = allSeedDrugs.first { it.id == "benznidazol" }
        val pirimetamina = allSeedDrugs.first { it.id == "pirimetamina" }
        assertEquals(ProtozoaSubtype.GIARDIA_LAMBLIA, resolveProtozoaSubtype(metronidazol))
        assertEquals(ProtozoaSubtype.PLASMODIUM_FALCIPARUM, resolveProtozoaSubtype(cloroquina))
        assertEquals(ProtozoaSubtype.LEISHMANIA_TRYPANOSOMA, resolveProtozoaSubtype(benznidazol))
        assertEquals(ProtozoaSubtype.TOXOPLASMA_GONDII, resolveProtozoaSubtype(pirimetamina))

        val fluconazol = allSeedDrugs.first { it.id == "fluconazol" }
        val cetoconazol = allSeedDrugs.first { it.id == "cetoconazol" }
        val terbinafina = allSeedDrugs.first { it.id == "terbinafina" }
        assertEquals(FungusSubtype.LEVEDURA, resolveFungusSubtype(fluconazol))
        assertEquals(FungusSubtype.FILAMENTOSO, resolveFungusSubtype(cetoconazol))
        assertEquals(FungusSubtype.DIMORFICO_DERMATOFITO, resolveFungusSubtype(terbinafina))

        val aciclovir = allSeedDrugs.first { it.id == "aciclovir" }
        val nirmatrelvir = allSeedDrugs.first { it.id == "nirmatrelvir" }
        val dolutegravir = allSeedDrugs.first { it.id == "dolutegravir" }
        val sofosbuvir = allSeedDrugs.first { it.id == "sofosbuvir" }
        assertEquals(VirusSubtype.HERPESVIRUS, resolveVirusSubtype(aciclovir))
        assertEquals(VirusSubtype.INFLUENZA_CORONAVIRUS, resolveVirusSubtype(nirmatrelvir))
        assertEquals(VirusSubtype.RETROVIRUS_HIV, resolveVirusSubtype(dolutegravir))
        assertEquals(VirusSubtype.HEPATITE_HCV, resolveVirusSubtype(sofosbuvir))

        val ivermectina = allSeedDrugs.first { it.id == "ivermectina" }
        val praziquantel = allSeedDrugs.first { it.id == "praziquantel" }
        assertEquals(HelminthSubtype.NEMATODEO, resolveHelminthSubtype(ivermectina))
        assertEquals(HelminthSubtype.PLATELMINTO, resolveHelminthSubtype(praziquantel))
    }

    @Test
    fun everySeedDrugResolvesSpecificMechanismVisualProfile() {
        allSeedDrugs.forEach { drug ->
            val profile = resolveMechanismVisualProfile(drug)
            assertEquals("Expected exact drugId for ${drug.id}", drug.id, profile.drugId)
            assertTrue("Missing mechanism title for ${drug.id}", profile.title.isNotBlank())
            assertTrue("Missing targetLabel for ${drug.id}", profile.targetLabel.isNotBlank())
            assertTrue("Missing reactantLabel for ${drug.id}", profile.reactantLabel.isNotBlank())
            assertTrue("Missing outcomeBanner for ${drug.id}", profile.outcomeBanner.isNotBlank())
            assertEquals("Expected 3 stage labels for ${drug.id}", 3, profile.stageLabels.size)
        }

        // Verify distinct mechanisms within shared target cell types
        val zuranolona = resolveMechanismVisualProfile(allSeedDrugs.first { it.id == "zuranolona" })
        val flumazenil = resolveMechanismVisualProfile(allSeedDrugs.first { it.id == "flumazenil" })
        val pralidoxima = resolveMechanismVisualProfile(allSeedDrugs.first { it.id == "pralidoxima" })
        val naloxona = resolveMechanismVisualProfile(allSeedDrugs.first { it.id == "naloxona" })
        assertEquals(MechanismArchetype.NEURO_GABAA_PAM, zuranolona.archetype)
        assertEquals(MechanismArchetype.NEURO_FLUMAZENIL_ANTIDOTE, flumazenil.archetype)
        assertEquals(MechanismArchetype.NEURO_PRALIDOXIME_RESCUE, pralidoxima.archetype)
        assertEquals(MechanismArchetype.NEURO_NALOXONE_ANTIDOTE, naloxona.archetype)

        val zongertinibe = resolveMechanismVisualProfile(allSeedDrugs.first { it.id == "zongertinibe" })
        val nivolumabe = resolveMechanismVisualProfile(allSeedDrugs.first { it.id == "nivolumabe" })
        val gcsf = resolveMechanismVisualProfile(allSeedDrugs.first { it.id == "gcsf" })
        assertNotEquals(zongertinibe.archetype, nivolumabe.archetype)
        assertEquals(MechanismArchetype.TUMOR_GCSF_PROLIFERATION, gcsf.archetype)
    }

    @Test
    fun voiceQueryCleanerStripsPortugueseCommandPrefixes() {
        assertEquals("Semaglutida", cleanSpokenDrugQuery("adicionar Semaglutida"))
        assertEquals("levotiroxina", cleanSpokenDrugQuery("pesquisar o fármaco levotiroxina"))
        assertEquals("Fostamatinibe", cleanSpokenDrugQuery("Cadastrar no catálogo Fostamatinibe!"))
        assertEquals("Metirapona", cleanSpokenDrugQuery("  buscar medicamento Metirapona  "))
    }
}
