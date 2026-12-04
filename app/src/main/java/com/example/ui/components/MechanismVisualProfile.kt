package com.example.ui.components

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import com.example.data.model.DrugEntity
import com.example.data.model.TargetCellType
import com.example.ui.theme.AmberEnzyme
import com.example.ui.theme.BioEmerald
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.NeuralIndigo
import com.example.ui.theme.OncologyViolet

enum class MechanismArchetype {
    // Bactérias
    BACT_DDN_NO_MYCOLIC,
    BACT_KATG_INHA_MYCOLIC,
    BACT_EMBB_ARABINO,
    BACT_PNCA_POA_PH,
    BACT_RPOB_RNAP,
    BACT_ALR_DDL_PEPTIDO,
    BACT_FOLATE_PAS,
    BACT_NDH2_ROS,
    BACT_GYRASE_DNA,
    BACT_PBP_LYSIS,
    BACT_RIBOSOME_30S,
    BACT_RIBOSOME_50S,

    // Fungos, Vírus, Protozoário, Helminto
    FUNGO_CYP51_HEME,
    FUNGO_AMB_PORE,
    FUNGO_FKS1_GLUCAN,
    VIRUS_TK_CHAIN_TERM,
    VIRUS_NEURAMINIDASE_TRAP,
    VIRUS_INTEGRASE_MG2,
    PROTO_PRIMAQUINE_ROS,
    HELMINTO_TUBULIN,

    // Neurônio
    NEURO_GABAA_PAM,
    NEURO_FLUMAZENIL_ANTIDOTE,
    NEURO_GABAB_VGCC,
    NEURO_DOPAMINE_SYNTH_MAOB,
    NEURO_DOPAMINE_AGONIST,
    NEURO_ACHE_INHIBITOR,
    NEURO_PRALIDOXIME_RESCUE,
    NEURO_NMDA_BLOCK,
    NEURO_SERT_NET,
    NEURO_OPIOID_MOR,
    NEURO_NALOXONE_ANTIDOTE,
    NEURO_NAV_CLAMP,
    NEURO_MS_IMMUNE_BBB,

    // Célula Tumoral / Medula
    TUMOR_TKI_COVALENT_ATP,
    TUMOR_MAB_ADCC,
    TUMOR_CHECKPOINT_PD1,
    TUMOR_ADC_PAYLOAD,
    TUMOR_BITE_CART_SYNAPSE,
    TUMOR_CYTOTOXIC_DNA,
    TUMOR_GCSF_PROLIFERATION,

    // Cardiomiócito
    CARDIO_CCB_LTYPE,
    CARDIO_MUSCARINIC_M2,
    CARDIO_GIRK_S1P,
    CARDIO_GLUCAGON_AMPC,
    CARDIO_DIGOXIN_ATPASE,
    CARDIO_FAB_ANTIDIGOXIN,
    CARDIO_DOX_ROS_TOPO2,
    CARDIO_NAV_TRICYCLIC,

    // Néfron
    NEFRON_SGLT2_BLOCK,
    NEFRON_MEGALIN_AMINOGLYCOSIDE,
    NEFRON_LITIO_ENAC,

    // Hepatócito
    HEP_PARACETAMOL_NAPQI,
    HEP_NAC_GSH_RESCUE,
    HEP_ADH_BLOCK,
    HEP_VKORC1_CLOT,
    HEP_STATIN_LDLR,
    HEP_COMT_BLOCK,
    HEP_INSULIN_INCRETIN,
    HEP_DIRECT_ANTIDOTE,
    HEP_CYP_MODULATION,

    // Enterócito
    ENTERO_INCRETIN_GLP1,
    ENTERO_SUR1_KATP,
    ENTERO_METFORMIN_AMPK,
    ENTERO_DDC_PERIPHERAL,
    ENTERO_5HT3_BLOCK,
    ENTERO_COX1_ACETYL,

    // Epitélio Brônquico
    BRONC_GR_NFKB,
    BRONC_GMCSF_MACROPHAGE,

    // Ilhotas Pancreáticas (Beta, Alfa, Gama)
    PANCREAS_BETA_SECRETAGOGUE,
    PANCREAS_BETA_KATP_OPENER,
    PANCREAS_ALPHA_GLUCAGON_SUPPRESS,
    PANCREAS_GAMMA_PP_MODULATION,

    // Células Humanas Adicionais (DrugBank)
    VASC_RAAS_AT1_ECA,
    VASC_CAV_NO_CGMP,
    PLATELET_COX1_P2Y12_GPIIB,
    IMMUNE_HISTAMINE_LEUKOTRIENE,
    IMMUNE_CALCINEURIN_CD20,
    PARIETAL_PPI_H2_BLOCK,
    BRONC_SMOOTH_B2_M3,
    ADIPOCYTE_PPAR_BETA3,
    BONE_OSTEOCLAST_RANKL_FPPS,
    THYROID_TPO_TR_MODULATION,
    PROSTATE_ALPHA1A_5AR,

    // Patógenos Específicos Adicionais
    BACT_HPYLORI_UREASE,
    BACT_CDIFF_WALL_RNAP,
    PROTO_GIARDIA_PFOR_ROS,
    PROTO_HEME_KINETOPLAST_DHFR,
    FUNGO_SQUALENE_EPOXIDASE,
    VIRUS_MPRO_NS5B,
    HELMINTO_ION_CHANNEL_GUCL_CA,

    // Órgãos Endócrinos, Exócrinos, Baço, Timo & Gônadas
    PITUITARY_D2_GNRH_V2,
    PARATHYROID_CASR_VDR,
    ADRENAL_CYP11B1_MR_ALPHA,
    EXOCRINE_M3_CFTR_ZYMOGEN,
    SPLEEN_SYK_CALCINEURIN,
    GONADAL_AROMATASE_CYP17_ER
}

@Immutable
data class MechanismVisualProfile(
    val drugId: String = "",
    val archetype: MechanismArchetype,
    val title: String,
    val targetLabel: String,
    val reactantLabel: String,
    val outcomeBanner: String,
    val stageLabels: List<String>,
    val accentColor: Color,
    val secondaryColor: Color
)

internal fun prof(
    archetype: MechanismArchetype,
    title: String,
    target: String,
    reactant: String,
    outcome: String,
    stages: List<String>,
    accent: Color = ElectricCyan,
    secondary: Color = AmberEnzyme
) = MechanismVisualProfile(
    archetype = archetype,
    title = title,
    targetLabel = target,
    reactantLabel = reactant,
    outcomeBanner = outcome,
    stageLabels = stages,
    accentColor = accent,
    secondaryColor = secondary
)

fun resolveMechanismVisualProfile(drug: DrugEntity?): MechanismVisualProfile {
    if (drug == null) {
        return prof(
            MechanismArchetype.BACT_DDN_NO_MYCOLIC,
            "Ativação Ddn/F420 & Óxido Nítrico",
            "Ddn + Ácido Micólico",
            "NO• / RNS",
            "COLAPSO MICÓLICO & RESPIRATÓRIO",
            listOf("1. Captação", "2. Liberação NO•", "3. Lise ✓"),
            BioEmerald, AmberEnzyme
        ).copy(drugId = "pretomanid")
    }

    (BY_ID[drug.id] ?: EXPANDED_BY_ID[drug.id])?.let { return it.copy(drugId = drug.id) }
    return resolveFromDrugText(drug).copy(drugId = drug.id)
}

private val BY_ID: Map<String, MechanismVisualProfile> = mapOf(
    // === DESTAQUES & TUBERCULOSE ===
    "pretomanid" to prof(
        MechanismArchetype.BACT_DDN_NO_MYCOLIC,
        "Ativação Ddn (F420H₂) -> NO• + Bloqueio Micólico",
        "Ddn / Citocromo c",
        "NO• (Radicais RNS)",
        "COLAPSO MICÓLICO & HIPÓXICO",
        listOf("1. Difusão BAAR", "2. Clivagem Ddn→NO•", "3. Morte Bacilar ✓"),
        BioEmerald, CrimsonAlert
    ),
    "zongertinibe" to prof(
        MechanismArchetype.TUMOR_TKI_COVALENT_ATP,
        "Adição de Michael Covalente em HER2 (Cys805)",
        "HER2-Cys805 (ATP)",
        "Ligação Covalente S-C",
        "SILENCIAMENTO MAPK/PI3K → G1",
        listOf("1. Bolsão HER2", "2. Ligação Cys805", "3. Apoptose G1 ✓"),
        ElectricCyan, BioEmerald
    ),
    "zuranolona" to prof(
        MechanismArchetype.NEURO_GABAA_PAM,
        "Potenciação Neuroesteroidal GABA-A (γ2/δ)",
        "GABA-A (γ2 + δ)",
        "Influxo Cl⁻ (ΔVm -12mV)",
        "HIPERPOLARIZAÇÃO GABAÉRGICA",
        listOf("1. Sítio Esteroide", "2. Abertura Cl⁻", "3. Equilíbrio SNC ✓"),
        ElectricCyan, BioEmerald
    ),
    "rifampicina" to prof(
        MechanismArchetype.BACT_RPOB_RNAP,
        "Bloqueio Estérico da RNA Polimerase (rpoB)",
        "RNAP Subunidade β",
        "Parada mRNA (2-3 nt)",
        "TRANSCRIÇÃO BACTERIANA BLOQUEADA",
        listOf("1. Entrada BAAR", "2. Bloqueio rpoB", "3. Sem mRNA ✓"),
        AmberEnzyme, CrimsonAlert
    ),
    "rifabutina" to prof(
        MechanismArchetype.BACT_RPOB_RNAP,
        "Inibição da RNA Polimerase (rpoB) — Menor CYP3A4",
        "RNAP Subunidade β",
        "Bloqueio Nascente",
        "TRANSCRIÇÃO INIBIDA (BAIXO CYP)",
        listOf("1. Captação MAC/TB", "2. Trava rpoB", "3. Morte Bacilar ✓"),
        AmberEnzyme, ElectricCyan
    ),
    "rifapentina" to prof(
        MechanismArchetype.BACT_RPOB_RNAP,
        "Inibição Prolongada da RNA Polimerase (rpoB)",
        "RNAP Subunidade β",
        "Bloqueio RNAP Longa t½",
        "ESTERILIZAÇÃO LATENTE TB",
        listOf("1. Entrada Bacilar", "2. Complexo rpoB", "3. Sem mRNA ✓"),
        AmberEnzyme, BioEmerald
    ),
    "isoniazida" to prof(
        MechanismArchetype.BACT_KATG_INHA_MYCOLIC,
        "Ativação KatG -> Aducto InhA-NAD",
        "KatG -> InhA",
        "Radical Isonicotinoil",
        "PAREDE DE ÁC. MICÓLICO DESTRUÍDA",
        listOf("1. Pró-fármaco", "2. KatG→InhA-NAD", "3. Lise Micólica ✓"),
        BioEmerald, AmberEnzyme
    ),
    "etionamida" to prof(
        MechanismArchetype.BACT_KATG_INHA_MYCOLIC,
        "Ativação EthA -> Inibição InhA",
        "EthA -> InhA",
        "Aducto NAD+",
        "BIOSSÍNTESE MICÓLICA INTERROMPIDA",
        listOf("1. Entrada", "2. EthA→InhA", "3. Colapso Parede ✓"),
        BioEmerald, AmberEnzyme
    ),
    "tioacetazona" to prof(
        MechanismArchetype.BACT_KATG_INHA_MYCOLIC,
        "Ativação EthA -> Bloqueio Ciclopropanação (MmaA2)",
        "EthA -> MmaA2/HAD",
        "Sulfóxido Reativo",
        "MATURAÇÃO MICÓLICA BLOQUEADA",
        listOf("1. Entrada", "2. EthA→MmaA2", "3. Fragilidade BAAR ✓"),
        AmberEnzyme, BioEmerald
    ),
    "pirazinamida" to prof(
        MechanismArchetype.BACT_PNCA_POA_PH,
        "Hidrólise PncA -> Acidificação ΔpH por POA⁻",
        "PncA -> RpsA / ΔpH",
        "Influxo H⁺ (Acidose)",
        "COLAPSO ENERGÉTICO & ΔpH",
        listOf("1. Conversão PncA", "2. Acidose POA⁻/H⁺", "3. Colapso ATP ✓"),
        CrimsonAlert, AmberEnzyme
    ),
    "morfazinamida" to prof(
        MechanismArchetype.BACT_PNCA_POA_PH,
        "Pró-fármaco POA -> Acidificação Intracelular",
        "PncA / POA⁻",
        "Prótons H⁺",
        "ACIDOSE INTRACELULAR BACILAR",
        listOf("1. Hidrólise→POA", "2. Queda ΔpH", "3. Morte Persistente ✓"),
        CrimsonAlert, AmberEnzyme
    ),
    "etambutol" to prof(
        MechanismArchetype.BACT_EMBB_ARABINO,
        "Inibição EmbA/B/C da Arabinogalactana",
        "EmbB Transmembrana",
        "Âncora Arabinana",
        "DESPRENDIMENTO DA CAMADA MICÓLICA",
        listOf("1. Alvo EmbB", "2. Corte Arabinana", "3. Ruptura Parede ✓"),
        ElectricCyan, BioEmerald
    ),
    "estreptomicina" to prof(
        MechanismArchetype.BACT_RIBOSOME_30S,
        "Erro de Leitura na Subunidade 30S (S12)",
        "Ribossomo 30S (S12)",
        "Peptídeo Defeituoso",
        "TRADUÇÃO ABERRANTE & MEMBRANA",
        listOf("1. Ligação 30S", "2. Erro Códon mRNA", "3. Proteólise Letal ✓"),
        BioEmerald, CrimsonAlert
    ),
    "kanamicina" to prof(
        MechanismArchetype.BACT_RIBOSOME_30S,
        "Erro de Leitura no Sítio A (16S rRNA 30S)",
        "Ribossomo 30S (16S)",
        "Peptídeos Truncados",
        "COLAPSO PROTÉICO BACTERIANO",
        listOf("1. Entrada Ativa", "2. Trava 30S", "3. Morte Bacilar ✓"),
        BioEmerald, CrimsonAlert
    ),
    "doxiciclina" to prof(
        MechanismArchetype.BACT_RIBOSOME_30S,
        "Bloqueio aa-tRNA no Sítio A da Subunidade 30S",
        "30S (Sítio A)",
        "Bloqueio aa-tRNA",
        "SÍNTESE PROTEICA INTERROMPIDA",
        listOf("1. Quelato Mg²⁺", "2. Ocupa Sítio A", "3. Parada Tradução ✓"),
        AmberEnzyme, ElectricCyan
    ),
    "azitromicina" to prof(
        MechanismArchetype.BACT_RIBOSOME_50S,
        "Obstrução do Túnel Peptídico 50S (A2058)",
        "Subunidade 50S",
        "Túnel Bloqueado",
        "PARADA DO ALONGAMENTO PEPTÍDICO",
        listOf("1. Entrada Fagócito", "2. Trava Túnel 50S", "3. Bloqueio Síntese ✓"),
        ElectricCyan, BioEmerald
    ),
    "capreomicina" to prof(
        MechanismArchetype.BACT_RIBOSOME_50S,
        "Trava da Ponte Inter-subunidades 70S (TlyA)",
        "Ponte 30S-50S",
        "Congela Translocação",
        "RIBOSSOMO 70S CONGELADO",
        listOf("1. Alvo TlyA", "2. Ponte B2a 70S", "3. Morte TB-MDR ✓"),
        OncologyViolet, BioEmerald
    ),
    "viomicina" to prof(
        MechanismArchetype.BACT_RIBOSOME_50S,
        "Inibição da Translocação EF-G na Ponte 70S",
        "Ponte Ribossômica 70S",
        "Bloqueio EF-G",
        "TRADUÇÃO BACTERIANA CONGELADA",
        listOf("1. Captação", "2. Bloqueio EF-G", "3. Morte Bacilar ✓"),
        OncologyViolet, AmberEnzyme
    ),
    "cicloserina" to prof(
        MechanismArchetype.BACT_ALR_DDL_PEPTIDO,
        "Análogo D-Ala: Bloqueio Alr & Ddl",
        "Alr & Ddl Ligase",
        "Sem D-Ala-D-Ala",
        "FALHA NA SÍNTESE DE PEPTIDOGLICANO",
        listOf("1. Transporte CycA", "2. Inibe Alr/Ddl", "3. Ruptura Parede ✓"),
        AmberEnzyme, CrimsonAlert
    ),
    "terizidona" to prof(
        MechanismArchetype.BACT_ALR_DDL_PEPTIDO,
        "Pró-fármaco Dual de Cicloserina (Alr/Ddl)",
        "Alr & Ddl Ligase",
        "Dímero D-Ala Bloq.",
        "COLAPSO DO PEPTIDOGLICANO",
        listOf("1. Liberação Cyc", "2. Inibe Ddl", "3. Lise Celular ✓"),
        AmberEnzyme, CrimsonAlert
    ),
    "pas" to prof(
        MechanismArchetype.BACT_FOLATE_PAS,
        "Competição PABA -> Bloqueio Folato (DHPS/DHFR)",
        "DHPS & DHFR",
        "Depleção THF",
        "BLOQUEIO DE TIMIDILATO & DNA",
        listOf("1. Entra como PABA", "2. Trava DHFR", "3. Sem Síntese DNA ✓"),
        OncologyViolet, AmberEnzyme
    ),
    "clofazimina" to prof(
        MechanismArchetype.BACT_NDH2_ROS,
        "Ciclo Redox NDH-2 -> Explosão de ROS",
        "NDH-2 Respiratória",
        "O₂•⁻ / H₂O₂",
        "ESTRESSE OXIDATIVO & DESPOLARIZAÇÃO",
        listOf("1. Acúmulo Lipídico", "2. Sequestro NDH-2", "3. Morte por ROS ✓"),
        CrimsonAlert, AmberEnzyme
    ),
    "ofloxacino" to prof(
        MechanismArchetype.BACT_GYRASE_DNA,
        "Complexo Ternário DNA Girase + Quebra Fita Dupla",
        "DNA Girase (GyrA)",
        "Quebras DSB no DNA",
        "FRAGMENTAÇÃO CROMOSSÔMICA LETAL",
        listOf("1. Via Porinas", "2. Grampo GyrA-DNA", "3. Quebra DNA ✓"),
        OncologyViolet, CrimsonAlert
    ),
    "levofloxacino" to prof(
        MechanismArchetype.BACT_GYRASE_DNA,
        "Envenenamento S-Isômero de DNA Girase / Topo IV",
        "GyrA & ParC (Topo IV)",
        "Clivagem Irreversível",
        "FRAGMENTAÇÃO DO DNA BACILAR",
        listOf("1. Captação", "2. Complexo GyrA-DNA", "3. Lise DNA ✓"),
        OncologyViolet, CrimsonAlert
    ),
    "moxifloxacino" to prof(
        MechanismArchetype.BACT_GYRASE_DNA,
        "Bloqueio Dual DNA Girase & Topoisomerase IV",
        "GyrA + Topo IV",
        "Quebras Fita Dupla",
        "CLIVAGEM CROMOSSÔMICA BACTERICIDA",
        listOf("1. Penetração Alta", "2. Trava Dual GyrA/IV", "3. Fragmentação ✓"),
        OncologyViolet, CrimsonAlert
    ),
    "gatifloxacino" to prof(
        MechanismArchetype.BACT_GYRASE_DNA,
        "Estabilização do Complexo Girase-DNA (DSB)",
        "GyrA & Topo IV",
        "Bloqueio Religação",
        "RUPTURA DO CROMOSSOMO BACTERIANO",
        listOf("1. Entrada", "2. Clivagem GyrA", "3. Morte Bacilar ✓"),
        OncologyViolet, CrimsonAlert
    ),
    "ciprofloxacino" to prof(
        MechanismArchetype.BACT_GYRASE_DNA,
        "Trava de GyrA em Gram-Negativos (OmpF)",
        "Porinas + DNA Girase",
        "Quebras DSB DNA",
        "MORTE BACTERIANA RÁPIDA",
        listOf("1. Porinas OmpF", "2. Grampo GyrA-DNA", "3. Fragmentação ✓"),
        ElectricCyan, CrimsonAlert
    ),
    "amoxicilina" to prof(
        MechanismArchetype.BACT_PBP_LYSIS,
        "Acilação Irreversível das PBPs (Ser-OH)",
        "PBP Transpeptidase",
        "Éster Peniciloil",
        "LISE OSMÓTICA GRAM (+)",
        listOf("1. Anel β-Lactâmico", "2. Acilação PBP", "3. Burst Osmótico ✓"),
        OncologyViolet, BioEmerald
    ),
    "ceftriaxona" to prof(
        MechanismArchetype.BACT_PBP_LYSIS,
        "Acilação PBP1a/2/3 & Ativação de Autolisinas",
        "PBP1a / PBP2 / PBP3",
        "Autolisinas Ativadas",
        "RUPTURA DA PAREDE & LISE",
        listOf("1. Penetração SNC", "2. Complexo PBP", "3. Lise Osmótica ✓"),
        ElectricCyan, CrimsonAlert
    ),
    "meropenem" to prof(
        MechanismArchetype.BACT_PBP_LYSIS,
        "Passagem Porina OmpF + Acilação PBP2/3 (Anti-ESBL)",
        "Porina + PBP2/3",
        "Estável a β-Lactamase",
        "RUPTURA DO ENVOLTÓRIO GRAM (-)",
        listOf("1. Porina OmpF", "2. Acila PBP2/3", "3. Lise Periplasma ✓"),
        CrimsonAlert, BioEmerald
    ),

    // === ANTIFÚNGICOS ===
    "fluconazol" to prof(
        MechanismArchetype.FUNGO_CYP51_HEME,
        "Coordenação N-4 ao Ferro Heme da CYP51",
        "CYP51 (Lanosterol)",
        "Depleção Ergosterol",
        "MEMBRANA FÚNGICA INSTÁVEL",
        listOf("1. Difusão REL", "2. Trava Fe-CYP51", "3. Sem Ergosterol ✓"),
        AmberEnzyme, BioEmerald
    ),
    "cetoconazol" to prof(
        MechanismArchetype.FUNGO_CYP51_HEME,
        "Quelação Imidazólica do Heme CYP51 em Hifas",
        "CYP51 + Esteroides",
        "Acúmulo Lanosterol",
        "PARADA DO CRESCIMENTO HIFAL",
        listOf("1. Captação Hifal", "2. Trava CYP51-Fe", "3. Ruptura Membrana ✓"),
        AmberEnzyme, CrimsonAlert
    ),
    "anfotericina_b" to prof(
        MechanismArchetype.FUNGO_AMB_PORE,
        "Montagem de Poro Poliênico em Ergosterol",
        "Ergosterol Membrana",
        "Efluxo K⁺ / Mg²⁺",
        "PERDA ELETROLÍTICA & LISE FÚNGICA",
        listOf("1. Liga Ergosterol", "2. Poro Octamérico", "3. Efluxo Letal K⁺ ✓"),
        CrimsonAlert, AmberEnzyme
    ),
    "caspofungina" to prof(
        MechanismArchetype.FUNGO_FKS1_GLUCAN,
        "Inibição Fks1 da Síntese de 1,3-β-D-Glucana",
        "1,3-β-Glucana Sintase",
        "Fibrilas Rompidas",
        "EXPLOSÃO OSMÓTICA DA PAREDE",
        listOf("1. Alvo Fks1", "2. Corte β-Glucana", "3. Lise Fúngica ✓"),
        BioEmerald, AmberEnzyme
    ),

    // === ANTIVIRAIS, PROTOZOÁRIO & HELMINTO ===
    "aciclovir" to prof(
        MechanismArchetype.VIRUS_TK_CHAIN_TERM,
        "Trifosforilação Viral (TK) & Terminação de Cadeia",
        "TK Viral + DNA Pol",
        "ACV-TP (Sem 3'-OH)",
        "CADEIA DE DNA VIRAL TERMINADA",
        listOf("1. Fosforilação TK", "2. Incorpora ACV-TP", "3. Fim da Fita DNA ✓"),
        ElectricCyan, CrimsonAlert
    ),
    "valaciclovir" to prof(
        MechanismArchetype.VIRUS_TK_CHAIN_TERM,
        "Pró-fármaco L-Valil -> Terminador ACV-TP",
        "PEPT1 -> TK + DNA Pol",
        "ACV-TP Terminal",
        "BLOQUEIO DA REPLICAÇÃO HERPÉTICA",
        listOf("1. Conversão->ACV", "2. Ativação TK", "3. Cadeia Quebrada ✓"),
        ElectricCyan, BioEmerald
    ),
    "oseltamivir" to prof(
        MechanismArchetype.VIRUS_NEURAMINIDASE_TRAP,
        "Bloqueio da Neuraminidase (Ácido Siálico)",
        "Neuraminidase (NA)",
        "Vírus Preso na Célula",
        "BROTAMENTO & DISSEMINAÇÃO BLOQUEADOS",
        listOf("1. Carboxilato Ativo", "2. Trava Espícula NA", "3. Vírus Retido ✓"),
        AmberEnzyme, BioEmerald
    ),
    "dolutegravir" to prof(
        MechanismArchetype.VIRUS_INTEGRASE_MG2,
        "Quelação Dual de 2 Íons Mg²⁺ na Integrase HIV",
        "Integrase (2x Mg²⁺)",
        "Garras Quelantes",
        "INTEGRAÇÃO AO DNA HOSPEDEIRO BLOQUEADA",
        listOf("1. Sítio Intassoma", "2. Quela 2x Mg²⁺", "3. Sem Provírus HIV ✓"),
        OncologyViolet, BioEmerald
    ),
    "primaquina" to prof(
        MechanismArchetype.PROTO_PRIMAQUINE_ROS,
        "Ciclo Redox CYP2D6 -> O₂•⁻/H₂O₂ Letal ao Hipnozoíto",
        "Mitocôndria Hepática",
        "5-OH-Primaquina + ROS",
        "COLAPSO DO HIPNOZOÍTO & GAMETÓCITO",
        listOf("1. Bioativação 2D6", "2. Surto H₂O₂", "3. Lise Parasitária ✓"),
        CrimsonAlert, BioEmerald
    ),
    "albendazol" to prof(
        MechanismArchetype.HELMINTO_TUBULIN,
        "Ligação à β-Tubulina -> Despolimerização & Depleção ATP",
        "β-Tubulina (Colchicina)",
        "Corte de Microtúbulos",
        "PARALISIA FLÁCIDA & MORTE HELMÍNTICA",
        listOf("1. Sulfóxido Ativo", "2. Quebra Tubulina", "3. Paralisia & Sem ATP ✓"),
        BioEmerald, AmberEnzyme
    ),

    // === NEURÔNIO (SNC & ANTÍDOTOS NEUROLÓGICOS) ===
    "clonazepam" to prof(
        MechanismArchetype.NEURO_GABAA_PAM,
        "Modulador BZD GABA-A (↑ Frequência Abertura Cl⁻)",
        "GABA-A (Sítio α/γ2)",
        "Influxo Rápido Cl⁻",
        "SUPRESSÃO DE DESCARGAS EPILÉPTICAS",
        listOf("1. Bolsão BZD α/γ2", "2. Pulsos Cl⁻", "3. Hiperpolarização ✓"),
        ElectricCyan, NeuralIndigo
    ),
    "diazepam" to prof(
        MechanismArchetype.NEURO_GABAA_PAM,
        "Entrada Rápida BHE -> GABA-A Cl⁻ no Status Epiléptico",
        "GABA-A (Sítio α/γ2)",
        "Corrente Inibitória Cl⁻",
        "CESSAÇÃO DA CRISE CONVULSIVA",
        listOf("1. Lipofilia BHE", "2. Abre Canal Cl⁻", "3. Estabilização ✓"),
        ElectricCyan, BioEmerald
    ),
    "flumazenil" to prof(
        MechanismArchetype.NEURO_FLUMAZENIL_ANTIDOTE,
        "Deslocamento Competitivo de Benzodiazepínicos",
        "GABA-A (Sítio BZD)",
        "Expulsa Agonista BZD",
        "REVERSÃO DA SEDAÇÃO & DEPRESSÃO",
        listOf("1. Alta Afinidade α/γ", "2. Desloca BZD", "3. Despertar SNC ✓"),
        AmberEnzyme, BioEmerald
    ),
    "baclofeno" to prof(
        MechanismArchetype.NEURO_GABAB_VGCC,
        "Agonista GABA-B (Gi): ↓ Ca²⁺ Pré + ↑ K⁺ Pós",
        "GABA-B Pré/Pós",
        "Bloqueio Ca²⁺ / Saída K⁺",
        "RELAXAMENTO DA ESPASTICIDADE MEDULAR",
        listOf("1. Liga GABA-B", "2. Fecha Ca²⁺ / Abre K⁺", "3. Reduz Tônus ✓"),
        NeuralIndigo, BioEmerald
    ),
    "gabapentina" to prof(
        MechanismArchetype.NEURO_GABAB_VGCC,
        "Bloqueio α2δ de Canais Ca²⁺ Pré-Sinápticos",
        "Subunidade α2δ (VGCC)",
        "Retém Vesículas Glu",
        "SILENCIAMENTO DA DOR NEUROPÁTICA",
        listOf("1. Transporte LAT1", "2. Trava α2δ Ca²⁺", "3. Sem Glutamato ✓"),
        ElectricCyan, AmberEnzyme
    ),
    "levodopa" to prof(
        MechanismArchetype.NEURO_DOPAMINE_SYNTH_MAOB,
        "Transporte LAT1 -> AADC -> Reposição Dopaminérgica",
        "AADC Pré-Sináptica",
        "L-DOPA → Dopamina",
        "RESTAURAÇÃO DO TÔNUS ESTRIATAL D1/D2",
        listOf("1. Cruza BHE (LAT1)", "2. Descarboxila→DA", "3. Ativa Estriado ✓"),
        BioEmerald, AmberEnzyme
    ),
    "selegilina" to prof(
        MechanismArchetype.NEURO_DOPAMINE_SYNTH_MAOB,
        "Inibição Irreversível Suicida da MAO-B (FAD)",
        "MAO-B Mitocondrial",
        "Bloqueio Catabolismo DA",
        "MAIOR VIDA ÚTIL DA DOPAMINA SINÁPTICA",
        listOf("1. Propargil-FAD", "2. Trava MAO-B", "3. Acúmulo de DA ✓"),
        AmberEnzyme, BioEmerald
    ),
    "rasagilina" to prof(
        MechanismArchetype.NEURO_DOPAMINE_SYNTH_MAOB,
        "Inibição Seletiva de 2ª Geração da MAO-B (Sem Anfetamina)",
        "MAO-B (Covalente)",
        "Preserva Dopamina",
        "ESTIMULAÇÃO DOPAMINÉRGICA SUAVE",
        listOf("1. Aminoindano", "2. Inibe MAO-B", "3. Tônus DA Estável ✓"),
        AmberEnzyme, ElectricCyan
    ),
    "pramipexol" to prof(
        MechanismArchetype.NEURO_DOPAMINE_AGONIST,
        "Agonista Direto D2/D3 Pós-Sináptico (Gi)",
        "Receptores D2 / D3",
        "Dispensa AADC Pré",
        "CONTROLE MOTOR DIRETO NO PARKINSON",
        listOf("1. Ligação D3/D2", "2. Sinal Gi / ↓AMPc", "3. Resposta Motora ✓"),
        ElectricCyan, BioEmerald
    ),
    "ropinirol" to prof(
        MechanismArchetype.NEURO_DOPAMINE_AGONIST,
        "Agonista Não-Ergolínico Seletivo D2/D3",
        "Receptores D2 / D3",
        "Ativação Pós-Sináptica",
        "ESTÍMULO ESTRIATAL CONTÍNUO",
        listOf("1. Sítio D2/D3", "2. Ativa Proteína Gi", "3. Controle Motor ✓"),
        ElectricCyan, NeuralIndigo
    ),
    "rotigotina" to prof(
        MechanismArchetype.NEURO_DOPAMINE_AGONIST,
        "Liberação Transdérmica 24h em Receptores D1-D5",
        "D3 / D2 / D1 Pós",
        "Estímulo Tônico 24h",
        "REDUÇÃO DAS FLUTUAÇÕES OFF",
        listOf("1. Adesivo Contínuo", "2. Ocupação D2/D3", "3. Estabilidade Motora ✓"),
        BioEmerald, ElectricCyan
    ),
    "bromocriptina" to prof(
        MechanismArchetype.NEURO_DOPAMINE_AGONIST,
        "Agonista Ergolínico D2 (Parkinson & Prolactinoma)",
        "Receptor D2 (Gi)",
        "Inibe Adenilil Ciclase",
        "CONTROLE MOTOR & SUPRESSÃO PRL",
        listOf("1. Núcleo Ergot", "2. Ativa D2 (Gi)", "3. ↓ PRL / + Motor ✓"),
        OncologyViolet, AmberEnzyme
    ),
    "apomorfina" to prof(
        MechanismArchetype.NEURO_DOPAMINE_AGONIST,
        "Agonista Potente D1/D2 de Resgate Rápido (SC)",
        "D1 + D2 Pós-Sináptico",
        "Início em 5-15 min",
        "RESGATE IMEDIATO DE EPISÓDIO OFF",
        listOf("1. Absorção SC", "2. Acopla D1/D2", "3. Reversão OFF ✓"),
        CrimsonAlert, BioEmerald
    ),
    "donepezila" to prof(
        MechanismArchetype.NEURO_ACHE_INHIBITOR,
        "Inibição Reversível da Acetilcolinesterase (AChE)",
        "AChE Sináptica",
        "Acúmulo de ACh",
        "REFORÇO COLINÉRGICO CORTICAL (M1/nAChR)",
        listOf("1. Trava Sítio AChE", "2. ↑ Acetilcolina", "3. Ativa Pós-Sinapse ✓"),
        BioEmerald, ElectricCyan
    ),
    "rivastigmina" to prof(
        MechanismArchetype.NEURO_ACHE_INHIBITOR,
        "Inibição Pseudo-Irreversível Dual AChE + BuChE",
        "AChE + BuChE",
        "Carbamoilação Enzima",
        "PRESERVAÇÃO DE ACh CORTICAL & SUBCORTICAL",
        listOf("1. Transdérmica/VO", "2. Carbamoila AChE/Bu", "3. Sinal ACh Sustentado ✓"),
        BioEmerald, AmberEnzyme
    ),
    "galantamina" to prof(
        MechanismArchetype.NEURO_ACHE_INHIBITOR,
        "Inibição AChE + Modulação Alostérica α7-nAChR",
        "AChE + α7-nAChR",
        "↑ ACh + Sensibiliza nAChR",
        "DUPLO REFORÇO SINÁPTICO NA MEMÓRIA",
        listOf("1. Inibe AChE", "2. Potencia α7-nAChR", "3. Plasticidade ✓"),
        ElectricCyan, BioEmerald
    ),
    "pralidoxima" to prof(
        MechanismArchetype.NEURO_PRALIDOXIME_RESCUE,
        "Nucleófilo Oxima: Remove Organofosforado da AChE",
        "AChE-PO(OR)₂",
        "Forma Fosforil-Oxima",
        "AChE REATIVADA ANTES DO ENVELHECIMENTO",
        listOf("1. Ataque Oxima =NOH", "2. Arranca Fosfato", "3. AChE Restaurada ✓"),
        AmberEnzyme, BioEmerald
    ),
    "memantina" to prof(
        MechanismArchetype.NEURO_NMDA_BLOCK,
        "Bloqueio Aberto Dependente de Voltagem (NMDA)",
        "Canal NMDA (Glutamato)",
        "Bloqueia Ca²⁺ Tóxico",
        "NEUROPROTEÇÃO SEM BLOQUEAR LTP FISIOLÓGICO",
        listOf("1. Poro NMDA Aberto", "2. Plugue Tipo-Mg²⁺", "3. Corta Excitotoxidade ✓"),
        OncologyViolet, ElectricCyan
    ),
    "amantadina" to prof(
        MechanismArchetype.NEURO_NMDA_BLOCK,
        "Antagonista Fraco NMDA + Liberação Dopamina",
        "NMDA + Efluxo DA",
        "Modula Ca²⁺ / ↑ DA",
        "REDUÇÃO DE DISCINESIAS & FADIGA EM",
        listOf("1. Entra no Canal NMDA", "2. Modula Glutamato", "3. Menos Discinesia ✓"),
        ElectricCyan, AmberEnzyme
    ),
    "sertralina" to prof(
        MechanismArchetype.NEURO_SERT_NET,
        "Inibição Seletiva SERT (↑ 5-HT Sináptica)",
        "Transportador SERT",
        "Bloqueio Recaptação 5-HT",
        "NEUROPLASTICIDADE & EQUILÍBRIO SEROTONINÉRGICO",
        listOf("1. Bloqueia SERT", "2. ↑ 5-HT na Fenda", "3. Adaptação 5-HT1A ✓"),
        ElectricCyan, BioEmerald
    ),
    "tramadol" to prof(
        MechanismArchetype.NEURO_SERT_NET,
        "Dual: Agonista MOR (O-Desmetil M1) + SERT/NET",
        "MOR (M1) + SERT/NET",
        "Analgesia Descendente",
        "MODULAÇÃO MULTIMODAL DA DOR",
        listOf("1. O-Desmetil CYP2D6", "2. MOR + Bloq SERT/NET", "3. Analgesia Espinhal ✓"),
        AmberEnzyme, OncologyViolet
    ),
    "morfina" to prof(
        MechanismArchetype.NEURO_OPIOID_MOR,
        "Agonista μ-Opioide (Gi): ↓ Ca²⁺ Pré & ↑ K⁺ Pós",
        "Receptor MOR (Gi/o)",
        "Efluxo K⁺ / ↓ Subst. P",
        "ANALGESIA POTENTE SUPRA & ESPINHAL",
        listOf("1. Acopla MOR (Gi)", "2. ↓Ca²⁺ Pré + ↑K⁺ Pós", "3. Bloqueio Dor ✓"),
        OncologyViolet, ElectricCyan
    ),
    "naloxona" to prof(
        MechanismArchetype.NEURO_NALOXONE_ANTIDOTE,
        "Antagonista Competitivo Puro μ-Opioide (Resgate)",
        "Receptor MOR (Sítio μ)",
        "Expulsa Opioide",
        "RESTAURAÇÃO IMEDIATA DO DRIVE RESPIRATÓRIO",
        listOf("1. Afinidade μ > Morfina", "2. Desloca Opioide", "3. Ventilação Retoma ✓"),
        CrimsonAlert, BioEmerald
    ),
    "carbamazepina" to prof(
        MechanismArchetype.NEURO_NAV_CLAMP,
        "Estabilização do Estado Inativado de Canais Nav",
        "Canal Nav (Estado Inat.)",
        "Corta Disparos Na⁺",
        "SUPRESSÃO DE FOCOS EPILÉPTICOS & TRIGÊMEO",
        listOf("1. Nav Recém-Aberto", "2. Trava Estado Inat.", "3. Cessa Trem de Picos ✓"),
        AmberEnzyme, CrimsonAlert
    ),
    "fenitoina" to prof(
        MechanismArchetype.NEURO_NAV_CLAMP,
        "Bloqueio Uso-Dependente de Nav (Cinética Ordem 0)",
        "Canal Nav (Poro Interno)",
        "Bloqueio Influxo Na⁺",
        "CONTENÇÃO DE DESCARGAS DE ALTA FREQUÊNCIA",
        listOf("1. Alta Frequência", "2. Retarda Recuperação Nav", "3. Foco Estabilizado ✓"),
        AmberEnzyme, ElectricCyan
    ),
    "interferona_beta" to prof(
        MechanismArchetype.NEURO_MS_IMMUNE_BBB,
        "IFNAR1/2 JAK-STAT: Reduz MMP-9 & Sela a BHE",
        "BHE + IFNAR1/2",
        "↓ MMP-9 / ↑ IL-10",
        "PROTEÇÃO DA BHE & BAINHA DE MIELINA",
        listOf("1. Liga IFNAR1/2", "2. ↓ MMP-9 / VLA-4", "3. BHE Selada ✓"),
        ElectricCyan, BioEmerald
    ),
    "acetato_glatiramer" to prof(
        MechanismArchetype.NEURO_MS_IMMUNE_BBB,
        "Desvio Th1 -> Th2/Treg via MHC-II (Proteção Mielina)",
        "MHC-II APC + Mielina",
        "Células Treg + BDNF",
        "TOLERÂNCIA IMUNE À PROTEÍNA BÁSICA DA MIELINA",
        listOf("1. Compete MHC-II", "2. Desvio Th2/Treg", "3. Mielina Preservada ✓"),
        BioEmerald, NeuralIndigo
    ),

    // === CÉLULA TUMORAL / MEDULA ===
    "erlotinibe" to prof(
        MechanismArchetype.TUMOR_TKI_COVALENT_ATP,
        "Bloqueio Reversível do Bolsão ATP de EGFR (HER1)",
        "EGFR Tirosina Quinase",
        "Compete com ATP",
        "PARADA DE PROLIFERAÇÃO & APOPTOSE",
        listOf("1. Bolsão ATP EGFR", "2. Corta Autofosforilação", "3. Parada G1 ✓"),
        ElectricCyan, AmberEnzyme
    ),
    "imatinibe" to prof(
        MechanismArchetype.TUMOR_TKI_COVALENT_ATP,
        "Trava Conformacional DFG-out em BCR-ABL / c-KIT",
        "BCR-ABL (t9;22)",
        "Impede Fosforilação",
        "APOPTOSE DE CLONES LMC Ph+",
        listOf("1. Alvo BCR-ABL", "2. Trava DFG-out", "3. Remissão Clonal ✓"),
        AmberEnzyme, BioEmerald
    ),
    "trastuzumabe" to prof(
        MechanismArchetype.TUMOR_MAB_ADCC,
        "Bloqueio HER2 (IV) + Citotoxicidade NK (ADCC)",
        "HER2 Extracelular",
        "Célula NK (FcγRIIIa)",
        "LISE TUMORAL POR PERFORINA/GRANZIMA",
        listOf("1. IgG1 liga HER2", "2. Recruta Célula NK", "3. Lise ADCC ✓"),
        OncologyViolet, BioEmerald
    ),
    "nivolumabe" to prof(
        MechanismArchetype.TUMOR_CHECKPOINT_PD1,
        "Bloqueio PD-1 Reativando Linfócito T CD8⁺",
        "PD-1 / PD-L1",
        "Libera Freio T CD8⁺",
        "ATAQUE CITOTÓXICO IMUNOMEDIADO",
        listOf("1. Anti-PD-1 liga T", "2. Rompe PD-1/PD-L1", "3. T CD8⁺ Destrói Tumor ✓"),
        ElectricCyan, BioEmerald
    ),
    "pembrolizumabe" to prof(
        MechanismArchetype.TUMOR_CHECKPOINT_PD1,
        "Desbloqueio PD-1 de Alta Afinidade para T CD8⁺",
        "Eixo PD-1 / PD-L1",
        "Restaura T CD8⁺",
        "SINAPSE CITOTÓXICA ANTI-TUMORAL",
        listOf("1. Ocupa PD-1", "2. Reativa T Efetora", "3. Citólise Tumoral ✓"),
        ElectricCyan, BioEmerald
    ),
    "ipilimumabe" to prof(
        MechanismArchetype.TUMOR_CHECKPOINT_PD1,
        "Bloqueio CTLA-4 (CD28 Livre para Priming T)",
        "CTLA-4 / B7 (CD80)",
        "Expansão Clonal T",
        "RECRUTAMENTO DE LINFÓCITOS ANTI-TUMOR",
        listOf("1. Bloqueia CTLA-4", "2. Coestímulo CD28-B7", "3. Ataque T CD8⁺ ✓"),
        AmberEnzyme, BioEmerald
    ),
    "trastuzumabe_entansina" to prof(
        MechanismArchetype.TUMOR_ADC_PAYLOAD,
        "Endocitose HER2 -> Clivagem Lisossomal -> DM1",
        "HER2 -> Lisossomo",
        "Payload DM1 (Tubulina)",
        "COLAPSO MITÓTICO & APOPTOSE SELETIVA",
        listOf("1. Endocitose HER2", "2. Clivagem Lisossomo", "3. Tubulina Destruída ✓"),
        OncologyViolet, AmberEnzyme
    ),
    "trastuzumabe_deruxtecana" to prof(
        MechanismArchetype.TUMOR_ADC_PAYLOAD,
        "Clivagem Catepsina -> DXd (Topo I + Efeito Bystander)",
        "HER2 -> Catepsina",
        "DXd Inibe Topo I",
        "QUEBRA DE DNA TUMORAL & BYSTANDER",
        listOf("1. Internalização", "2. Clivagem → DXd", "3. Quebra DNA + Vizinha ✓"),
        OncologyViolet, CrimsonAlert
    ),
    "brentuximabe_vedotina" to prof(
        MechanismArchetype.TUMOR_ADC_PAYLOAD,
        "Endocitose CD30 -> Liberação de MMAE Anti-Tubulina",
        "CD30 -> Catepsina B",
        "MMAE Rompe Fuso",
        "PARADA EM G2/M & APOPTOSE LINFOMA",
        listOf("1. Liga CD30", "2. Cliva Val-Cit→MMAE", "3. Colapso Fuso G2/M ✓"),
        AmberEnzyme, OncologyViolet
    ),
    "blinatumomabe" to prof(
        MechanismArchetype.TUMOR_BITE_CART_SYNAPSE,
        "Ponte Biespecífica BiTE: CD19 (Tumor) ↔ CD3 (T)",
        "CD19 ↔ CD3 (BiTE)",
        "Sinapse Perforina",
        "CITÓLISE DIRECIONADA DE BLASTOS B",
        listOf("1. Ponte CD19-CD3", "2. Ativa Linfócito T", "3. Lise por Perforina ✓"),
        ElectricCyan, BioEmerald
    ),
    "teclistamabe" to prof(
        MechanismArchetype.TUMOR_BITE_CART_SYNAPSE,
        "Anticorpo Biespecífico BCMA ↔ CD3 no Mieloma",
        "BCMA ↔ CD3",
        "Granzima B / Perforina",
        "DESTRUIÇÃO DE PLASMÓCITOS MALIGNOS",
        listOf("1. Liga BCMA & CD3", "2. Sinapse Citolítica", "3. Lise de Mieloma ✓"),
        OncologyViolet, BioEmerald
    ),
    "epcoritamabe" to prof(
        MechanismArchetype.TUMOR_BITE_CART_SYNAPSE,
        "Ponte Biespecífica CD20 ↔ CD3 em Linfoma B",
        "CD20 ↔ CD3",
        "Ativação Policlonal T",
        "DEPLESÃO TUMORAL CD20+ POR PERFORINA",
        listOf("1. Subcutâneo → Tumor", "2. Ponte CD20-CD3", "3. Citólise Tumoral ✓"),
        ElectricCyan, OncologyViolet
    ),
    "tisagenlecleucel" to prof(
        MechanismArchetype.TUMOR_BITE_CART_SYNAPSE,
        "Célula CAR-T (4-1BB) contra Antígeno CD19",
        "CAR Anti-CD19 (4-1BB)",
        "Expansão & Citólise",
        "ERRADICAÇÃO PERSISTENTE DE CÉLULAS CD19+",
        listOf("1. Reconhece CD19", "2. Sinal 4-1BB/CD3ζ", "3. Lise + Memória T ✓"),
        BioEmerald, ElectricCyan
    ),
    "axicabtagene" to prof(
        MechanismArchetype.TUMOR_BITE_CART_SYNAPSE,
        "Célula CAR-T (CD28) de Explosão Rápida Anti-CD19",
        "CAR Anti-CD19 (CD28)",
        "Perforina & IFN-γ",
        "CITÓLISE ACELERADA EM LINFOMA DIFUSO",
        listOf("1. Acoplamento CD19", "2. Coestímulo CD28", "3. Lise Rápida ✓"),
        CrimsonAlert, ElectricCyan
    ),
    "lisocabtagene" to prof(
        MechanismArchetype.TUMOR_BITE_CART_SYNAPSE,
        "CAR-T CD4:CD8 1:1 (4-1BB) Anti-CD19",
        "CAR CD4/CD8 1:1",
        "Sinapse Controlada",
        "CITÓLISE EFICAZ COM MENOR TOXICIDADE",
        listOf("1. Dose 1:1 CD4/CD8", "2. Sinapse Anti-CD19", "3. Lise Tumoral ✓"),
        BioEmerald, OncologyViolet
    ),
    "ciclofosfamida" to prof(
        MechanismArchetype.TUMOR_CYTOTOXIC_DNA,
        "Mostarda Fosforamida -> Crosslink N7-Guanina no DNA",
        "DNA Nuclear (N7-G)",
        "Pontes Cruzadas DNA",
        "BLOQUEIO DE REPLICAÇÃO & APOPTOSE",
        listOf("1. Ativação CYP2B6", "2. Mostra Alquila DNA", "3. Apoptose Nuclear ✓"),
        CrimsonAlert, OncologyViolet
    ),
    "5_fluorouracil" to prof(
        MechanismArchetype.TUMOR_CYTOTOXIC_DNA,
        "FdUMP + Timidilato Sintase (TYMS) -> Morte Sem Timina",
        "Timidilato Sintase",
        "Complexo Ternário FdUMP",
        "CARÊNCIA DE dTTP & QUEBRA DE DNA",
        listOf("1. Converte em FdUMP", "2. Trava TYMS + Folato", "3. Morte Sem Timina ✓"),
        OncologyViolet, AmberEnzyme
    ),
    "metotrexato" to prof(
        MechanismArchetype.TUMOR_CYTOTOXIC_DNA,
        "Inibição 1000x da DHFR -> Depleção de THF",
        "Enzima DHFR",
        "Poliglutamatos MTX",
        "PARADA DE SÍNTESE DE PURINAS & DNA",
        listOf("1. Captação RFC1", "2. Trava DHFR", "3. Depleção DNA/Fase S ✓"),
        AmberEnzyme, CrimsonAlert
    ),
    "gcsf" to prof(
        MechanismArchetype.TUMOR_GCSF_PROLIFERATION,
        "Ativação G-CSFR (JAK2/STAT3) na Medula Óssea",
        "Receptor G-CSFR",
        "Maturação Mielóide",
        "EXPANSÃO ACELERADA DE NEUTRÓFILOS",
        listOf("1. Dimeriza G-CSFR", "2. Via JAK2-STAT3", "3. Burst Neutrófilos ✓"),
        BioEmerald, ElectricCyan
    ),

    // === CARDIOMIÓCITO ===
    "diltiazem" to prof(
        MechanismArchetype.CARDIO_CCB_LTYPE,
        "Bloqueio de Canal Ca²⁺ Tipo L (Cav1.2) Cardíaco/AV",
        "Canal Cav1.2",
        "↓ Influxo Ca²⁺",
        "CONTROLE DE FC & CONDUÇÃO NÓ AV",
        listOf("1. Entra no Poro Cav", "2. Reduz Ca²⁺ Sistólico", "3. Ritmo & PA Estáveis ✓"),
        ElectricCyan, BioEmerald
    ),
    "atropina" to prof(
        MechanismArchetype.CARDIO_MUSCARINIC_M2,
        "Antagonismo Muscarínico M2 (Retira Freio Vagal)",
        "Receptor M2 (ACh)",
        "Desbloqueia Nó SA/AV",
        "ELEVAÇÃO IMEDIATA DA FREQUÊNCIA CARDÍACA",
        listOf("1. Desloca ACh do M2", "2. Restaura AMPc SA/AV", "3. Taquicardia Resgate ✓"),
        BioEmerald, AmberEnzyme
    ),
    "fingolimode" to prof(
        MechanismArchetype.CARDIO_GIRK_S1P,
        "Agonismo Inicial S1P1 -> Abertura Canal GIRK (K⁺)",
        "S1P1 -> Canal GIRK",
        "Efluxo K⁺ (Bradicardia)",
        "INTERNALIZAÇÃO S1P1 & BLOQUEIO LINFONODO",
        listOf("1. Fosforilação SPHK2", "2. Efluxo K⁺ GIRK", "3. Adaptação S1P1 ✓"),
        AmberEnzyme, NeuralIndigo
    ),
    "glucagon" to prof(
        MechanismArchetype.CARDIO_GLUCAGON_AMPC,
        "Bypass de β-Bloqueio via GCGR -> Gs -> ↑ AMPc",
        "Receptor GCGR (Gs)",
        "Disparo AMPc / PKA",
        "RESGATE INOTRÓPICO E CRONOTRÓPICO",
        listOf("1. Liga GCGR (Sem β1)", "2. Aciona AC → ↑AMPc", "3. Força & Pulso Voltam ✓"),
        BioEmerald, ElectricCyan
    ),
    "digoxina" to prof(
        MechanismArchetype.CARDIO_DIGOXIN_ATPASE,
        "Inibição Na⁺/K⁺-ATPase -> ↓ NCX -> ↑ Ca²⁺ Reticular",
        "Na⁺/K⁺-ATPase + NCX",
        "↑ Ca²⁺ Sarcoplasmático",
        "INOTROPISMO POSITIVO & TÔNUS VAGAL AV",
        listOf("1. Bloqueia Na/K-ATPase", "2. ↑Na⁺i Freia NCX", "3. ↑Contração + ↓FC ✓"),
        AmberEnzyme, ElectricCyan
    ),
    "fab_antidigoxina" to prof(
        MechanismArchetype.CARDIO_FAB_ANTIDIGOXIN,
        "Sequestro 1:1 de Digoxina por Fragmentos Fab",
        "Digoxina-Na⁺/K⁺-ATPase",
        "Complexo Fab Inerte",
        "DESINTOXICAÇÃO & RESTAURAÇÃO DA BOMBA",
        listOf("1. Infusão Fab", "2. Arranca Digoxina", "3. Ritmo Sinusal Volta ✓"),
        BioEmerald, ElectricCyan
    ),
    "doxorrubicina" to prof(
        MechanismArchetype.CARDIO_DOX_ROS_TOPO2,
        "Intercalação Topo IIβ + Ciclo Fe²⁺/ROS Cardiotóxico",
        "Mitocôndria (Cardiolipina)",
        "Radicais OH• / O₂•⁻",
        "ESTRESSE OXIDATIVO & ALERTA CARDÍACO",
        listOf("1. Liga Cardiolipina", "2. Redução Quinona-Fe²⁺", "3. Alerta Cardiotóxico ✓"),
        CrimsonAlert, AmberEnzyme
    ),
    "amitriptilina" to prof(
        MechanismArchetype.CARDIO_NAV_TRICYCLIC,
        "Bloqueio de Canal Na⁺ Cardíaco (Nav1.5) -> QRS Largo",
        "Nav1.5 Sarcolemal",
        "Retardo Despolarização",
        "RISCO QRS > 100ms (TRATAR COM NaHCO₃)",
        listOf("1. Entra Nav Cardíaco", "2. Retarda Fase 0 Na⁺", "3. Alerta QRS / NaHCO₃ ✓"),
        CrimsonAlert, OncologyViolet
    ),

    // === NÉFRON ===
    "dapagliflozina" to prof(
        MechanismArchetype.NEFRON_SGLT2_BLOCK,
        "Bloqueio SGLT2 Proximal -> Glicosúria & Natriurese",
        "Cotransportador SGLT2",
        "Excreção Glicose + Na⁺",
        "PROTEÇÃO RENAL GLOMERULAR (TGF)",
        listOf("1. Lúmen S1/S2", "2. Bloqueia SGLT2", "3. Glicosúria + TGF ✓"),
        ElectricCyan, BioEmerald
    ),
    "amicacina" to prof(
        MechanismArchetype.NEFRON_MEGALIN_AMINOGLYCOSIDE,
        "Endocitose via Megalina -> Acúmulo Lisossomal",
        "Megalin + Lisossomos",
        "Fosfolipidose Tubular",
        "MONITORAR FUNÇÃO TUBULAR & VALE (TDM)",
        listOf("1. Filtrado Glomérulo", "2. Captação Megalina", "3. Alerta Tubular ✓"),
        AmberEnzyme, CrimsonAlert
    ),
    "gentamicina" to prof(
        MechanismArchetype.NEFRON_MEGALIN_AMINOGLYCOSIDE,
        "Captação Megalina -> Ruptura Lisossomal Tubular",
        "Megalin (Túbulo Prox.)",
        "Acúmulo Policatiônico",
        "RISCO DE NECROSE TUBULAR (DOSE ÚNICA DIÁRIA)",
        listOf("1. Liga Megalina", "2. Inchaço Lisossomal", "3. Alerta Nefrotóxico ✓"),
        AmberEnzyme, CrimsonAlert
    ),
    "litio" to prof(
        MechanismArchetype.NEFRON_LITIO_ENAC,
        "Entrada via Canal ENaC -> Bloqueio AQP2 (Ducto Coletor)",
        "ENaC & Aquaporina-2",
        "Íon Li⁺ Intracelular",
        "MODULAÇÃO IMPase & RESISTÊNCIA AO ADH",
        listOf("1. Filtração Livre", "2. Entra via ENaC", "3. ↓ AQP2 / Monitorar TDM ✓"),
        ElectricCyan, AmberEnzyme
    ),

    // === HEPATÓCITO ===
    "paracetamol" to prof(
        MechanismArchetype.HEP_PARACETAMOL_NAPQI,
        "Via UGT Saturada -> CYP2E1 Gera NAPQI Eletrofílico",
        "CYP2E1 -> Glutationa",
        "NAPQI Depleta GSH",
        "ESTRESSE MITOCONDRIAL (ANTÍDOTO: NAC)",
        listOf("1. Satura UGT/SULT", "2. CYP2E1 → NAPQI", "3. Alerta GSH / NAC ✓"),
        CrimsonAlert, AmberEnzyme
    ),
    "nac" to prof(
        MechanismArchetype.HEP_NAC_GSH_RESCUE,
        "Doação de L-Cisteína -> Reposição de Glutationa (GSH)",
        "Síntese GSH + NAPQI",
        "Ácido Mercaptúrico",
        "DETOXIFICAÇÃO HEPÁTICA & PROTEÇÃO CELULAR",
        listOf("1. Entrega Cisteína", "2. Regenera GSH", "3. Neutraliza NAPQI ✓"),
        BioEmerald, ElectricCyan
    ),
    "fomepizol" to prof(
        MechanismArchetype.HEP_ADH_BLOCK,
        "Inibição Potente da Álcool Desidrogenase (ADH)",
        "Enzima ADH Hepática",
        "Impede Ác. Fórmico/Oxálico",
        "PREVENÇÃO DE ACIDOSE & CEGUEIRA POR METANOL",
        listOf("1. Quelação Zn²⁺ ADH", "2. Para Oxidação Álcool", "3. Sem Metabólito Tóxico ✓"),
        BioEmerald, AmberEnzyme
    ),
    "etanol" to prof(
        MechanismArchetype.HEP_ADH_BLOCK,
        "Competição de Alta Afinidade pela ADH",
        "Enzima ADH (Zn²⁺)",
        "Saturação Competitiva",
        "BLOQUEIO DA FORMAÇÃO DE FORMALDEÍDO/OXALATO",
        listOf("1. Ocupa Sítio ADH", "2. Desloca Metanol", "3. Excreção Segura ✓"),
        AmberEnzyme, BioEmerald
    ),
    "vitamina_k" to prof(
        MechanismArchetype.HEP_VKORC1_CLOT,
        "Ciclo VKOR -> KH₂ -> γ-Carboxilação Fatores II/VII/IX/X",
        "GGCX + VKORC1",
        "Hidroquinona KH₂",
        "RESTAURAÇÃO DOS FATORES DE COAGULAÇÃO",
        listOf("1. Reduz para KH₂", "2. γ-Carboxila Gla", "3. Hemostasia Ativa ✓"),
        BioEmerald, AmberEnzyme
    ),
    "sinvastatina" to prof(
        MechanismArchetype.HEP_STATIN_LDLR,
        "Bloqueio HMG-CoA Redutase -> ↑ Receptores LDL-R",
        "HMG-CoA Redutase",
        "SREBP-2 → ↑ LDL-R",
        "DEPURAÇÃO ACELERADA DE LDL PLASMÁTICO",
        listOf("1. Captação OATP1B1", "2. Trava HMG-CoA", "3. ↑ LDL-R na Membrana ✓"),
        ElectricCyan, BioEmerald
    ),
    "entacapona" to prof(
        MechanismArchetype.HEP_COMT_BLOCK,
        "Bloqueio Periférico COMT -> Preserva L-DOPA",
        "Enzima COMT (Mg²⁺)",
        "Impede Metilação 3-OMD",
        "MAIS L-DOPA DISPONÍVEL PARA O CÉREBRO",
        listOf("1. Sítio Nitrocatecol", "2. Trava COMT Perif.", "3. Prolonga Levodopa ✓"),
        AmberEnzyme, BioEmerald
    ),
    "tolcapona" to prof(
        MechanismArchetype.HEP_COMT_BLOCK,
        "Bloqueio Dual Central & Periférico da COMT",
        "COMT Hepática & SNC",
        "↑ AUC da L-DOPA",
        "REDUÇÃO DO TEMPO OFF (MONITORAR TGO/TGP)",
        listOf("1. Cruza BHE & Fígado", "2. Inibe COMT Dual", "3. Prolonga L-DOPA ✓"),
        AmberEnzyme, CrimsonAlert
    ),
    "insulina" to prof(
        MechanismArchetype.HEP_INSULIN_INCRETIN,
        "Receptor Insulina (TK) -> IRS/AKT -> Glicogênio & GLUT4",
        "IR Tirosina Quinase",
        "↑ Glicogênio / ↓ Gliconeog.",
        "CAPTAÇÃO DE GLICOSE & ANABOLISMO",
        listOf("1. Dimeriza IR α/β", "2. Cascata PI3K-AKT", "3. Glicemia Normalizada ✓"),
        ElectricCyan, BioEmerald
    ),
    "tirzepatida" to prof(
        MechanismArchetype.HEP_INSULIN_INCRETIN,
        "Agonismo Dual GIPR + GLP-1R -> Sensibilidade Hepática",
        "GIPR + GLP-1R",
        "↓ Esteatose & Glucagon",
        "CONTROLE GLICÊMICO & PERDA PONDERAL POTENTE",
        listOf("1. Duplo Alvo GIP/GLP1", "2. ↑ AMPc + Insulina", "3. ↓ Glicemia & Peso ✓"),
        BioEmerald, ElectricCyan
    ),
    "idarucizumabe" to prof(
        MechanismArchetype.HEP_DIRECT_ANTIDOTE,
        "Anticorpo Fab Humanizado: Afinidade 350x por Dabigatrana",
        "Dabigatrana Livre",
        "Sequestro 1:1 (5 min)",
        "REVERSÃO IMEDIATA DA ANTICOAGULAÇÃO",
        listOf("1. Bolus IV Fab", "2. Captura Dabigatrana", "3. Trombina Livre ✓"),
        BioEmerald, ElectricCyan
    ),
    "protamina" to prof(
        MechanismArchetype.HEP_DIRECT_ANTIDOTE,
        "Neutralização Eletrostática (+ Arg) da Heparina (-)",
        "Heparina Não-Fracionada",
        "Sal Protamina-Heparina",
        "NEUTRALIZAÇÃO RÁPIDA DE SANGRAMENTO",
        listOf("1. Cargas Positivas (+)", "2. Complexo com HNF (-)", "3. Coagulação Volta ✓"),
        AmberEnzyme, BioEmerald
    ),
    "azul_metileno" to prof(
        MechanismArchetype.HEP_DIRECT_ANTIDOTE,
        "Redutor NADPH-MetHb Redutase: Fe³⁺ -> Fe²⁺ Hemoglobina",
        "Metemoglobina (Fe³⁺)",
        "Leucometileno Redutor",
        "TRANSPORTE NORMAL DE O₂ RESTAURADO",
        listOf("1. Reduz→Leucometileno", "2. Doa Elétron ao Fe³⁺", "3. Hb-Fe²⁺ Ativa ✓"),
        ElectricCyan, BioEmerald
    ),
    "leucovorina" to prof(
        MechanismArchetype.HEP_DIRECT_ANTIDOTE,
        "Resgate THF Direto (Bypass da DHFR Bloqueada pelo MTX)",
        "Via Folato Pós-DHFR",
        "5-Formil-THF",
        "SALVAMENTO DE CÉLULAS SAUDÁVEIS",
        listOf("1. Entra em Cél. Sãs", "2. Contorna DHFR", "3. Síntese DNA Salva ✓"),
        BioEmerald, AmberEnzyme
    ),
    "cimetidina" to prof(
        MechanismArchetype.HEP_CYP_MODULATION,
        "Coordenação Heme Ferro -> Inibição Pan-CYP450",
        "Fe²⁺/³⁺ CYP1A2/2C9/2D6/3A4",
        "Bloqueio Heme + OCT2",
        "INIBIÇÃO METABÓLICA SISTÊMICA & BLQ H2",
        listOf("1. Anel Imidazol", "2. Coordena Ferro CYP", "3. Reduz Depuração ✓"),
        AmberEnzyme, CrimsonAlert
    ),
    "claritromicina" to prof(
        MechanismArchetype.HEP_CYP_MODULATION,
        "Inibição Baseada em Mecanismo (MBI) do CYP3A4",
        "CYP3A4 (Complexo MI)",
        "Bloqueio Irreversível 3A4",
        "ELEVAÇÃO ACENTUADA DE SUBSTRATOS CYP3A4",
        listOf("1. Nitroso-Alcano", "2. Liga Heme CYP3A4", "3. Alerta Interações ✓"),
        CrimsonAlert, AmberEnzyme
    ),
    "efavirenz" to prof(
        MechanismArchetype.HEP_CYP_MODULATION,
        "Ativação Nuclear CAR/PXR -> Indução CYP2B6 / CYP3A4",
        "Receptor Nuclear CAR/PXR",
        "↑ Transcrição CYP",
        "ACELERAÇÃO DA DEPURAÇÃO DE CO-FÁRMACOS",
        listOf("1. Liga CAR/PXR Nuclear", "2. ↑ mRNA CYP2B6/3A4", "3. Indução Enzimática ✓"),
        ElectricCyan, OncologyViolet
    ),
    "dipirona" to prof(
        MechanismArchetype.HEP_CYP_MODULATION,
        "Hidrólise -> 4-MAA Ativo (COX Central / NO-cGMP-K_ATP)",
        "Hidrólise -> 4-MAA/4-AA",
        "↑ NO-cGMP + ↓ PGE2",
        "ANALGESIA & ANTIPIREXE SEM LESÃO GÁSTRICA",
        listOf("1. Hidrólise→4-MAA", "2. COX Central + CB1", "3. Analgesia/Antipirese ✓"),
        BioEmerald, ElectricCyan
    ),

    // === ENTERÓCITO ===
    "semaglutida" to prof(
        MechanismArchetype.ENTERO_INCRETIN_GLP1,
        "GLP-1R (Gs -> ↑ AMPc) + Absorção SNAC (Estômago)",
        "Receptor GLP-1R",
        "↑ Insulina / ↓ Glucagon",
        "SACIEDADE CENTRAL & CONTROLE GLICÊMICO",
        listOf("1. SNAC / Receptor GLP1", "2. ↑ AMPc Dependent-Glic.", "3. Saciedade + HbA1c ↓ ✓"),
        ElectricCyan, BioEmerald
    ),
    "liraglutida" to prof(
        MechanismArchetype.ENTERO_INCRETIN_GLP1,
        "Ligação C16 Albumina -> Ativação Sustentada GLP-1R",
        "GLP-1R + Hipotálamo",
        "Retardo Esvaziamento",
        "REDUÇÃO PONDERAL & PROTEÇÃO CARDIOVASCULAR",
        listOf("1. Cadeia Lipídica C16", "2. Ativa GLP-1R", "3. Saciedade & Glicemia ✓"),
        ElectricCyan, BioEmerald
    ),
    "dulaglutida" to prof(
        MechanismArchetype.ENTERO_INCRETIN_GLP1,
        "Fusão GLP-1-Fc -> Ativação Semanal de GLP-1R",
        "GLP-1R (Fc-IgG4)",
        "Secreção Glicose-Dep.",
        "CONTROLE GLICÊMICO SEM HIPOGLICEMIA",
        listOf("1. Protegida da DPP-4", "2. Sinal GLP-1R/AMPc", "3. Controle Semanal ✓"),
        BioEmerald, ElectricCyan
    ),
    "gliclazida" to prof(
        MechanismArchetype.ENTERO_SUR1_KATP,
        "Bloqueio Canal K_ATP (SUR1) -> Influxo Ca²⁺",
        "SUR1 (Canal K_ATP)",
        "Despolarização -> Ca²⁺",
        "SECREÇÃO DE INSULINA PELAS CÉLULAS β",
        listOf("1. Liga SUR1 Seletivo", "2. Fecha Saída K⁺", "3. Exocitose Insulina ✓"),
        AmberEnzyme, BioEmerald
    ),
    "glimepirida" to prof(
        MechanismArchetype.ENTERO_SUR1_KATP,
        "Fechamento SUR1/K_ATP + Sensibilização Periférica",
        "Complexo SUR1/Kir6.2",
        "Despolarização ΔVm+",
        "LIBERAÇÃO RÁPIDA DE INSULINA",
        listOf("1. Acopla SUR1 65kDa", "2. Abre Ca²⁺ Tipo L", "3. Insulina Liberada ✓"),
        AmberEnzyme, CrimsonAlert
    ),
    "metformina" to prof(
        MechanismArchetype.ENTERO_METFORMIN_AMPK,
        "Captação OCT1 -> Complexo I -> Ativação AMPK",
        "OCT1 + AMPK / GPD2",
        "↑ Razão AMP/ATP",
        "↓ GLICONEOGÊNESE & ↑ CAPTAÇÃO GLICOSE INTESTINAL",
        listOf("1. Entrada OCT1", "2. Ativa AMPK", "3. Reduz Produção Glicose ✓"),
        BioEmerald, ElectricCyan
    ),
    "carbidopa" to prof(
        MechanismArchetype.ENTERO_DDC_PERIPHERAL,
        "Aducto Hidrazona com PLP -> Bloqueia DDC Periférica",
        "DDC / AADC (PLP)",
        "Poupa L-DOPA na Mucosa",
        "↑ ENTREGA DE L-DOPA AO CÉREBRO & ↓ NÁUSEA",
        listOf("1. Não cruza BHE", "2. Captura Cofator PLP", "3. L-DOPA Intacta ✓"),
        BioEmerald, AmberEnzyme
    ),
    "benserazida" to prof(
        MechanismArchetype.ENTERO_DDC_PERIPHERAL,
        "Inibição Periférica da AADC sem Cruzar BHE",
        "AADC / DDC Entérica",
        "Trava Descarboxilação",
        "DISPONIBILIDADE CENTRAL MÁXIMA DE LEVODOPA",
        listOf("1. Mucosa / Fígado", "2. Bloqueia AADC", "3. L-DOPA Livre → BHE ✓"),
        BioEmerald, ElectricCyan
    ),
    "ondansetrona" to prof(
        MechanismArchetype.ENTERO_5HT3_BLOCK,
        "Bloqueio de Canal Catiônico 5-HT3 Vagal / Enterócito",
        "Receptor 5-HT3 Vagal",
        "Corta Influxo Na⁺/Ca²⁺",
        "SUPRESSÃO POTENTE DO REFLEXO EMÉTICO",
        listOf("1. Antagoniza 5-HT3", "2. Para Disparo Vagal", "3. Sem Náusea/Vômito ✓"),
        ElectricCyan, BioEmerald
    ),
    "aspirina" to prof(
        MechanismArchetype.ENTERO_COX1_ACETYL,
        "Acetilação Covalente Irreversível da COX-1 (Ser530)",
        "COX-1 (Ser530-OH)",
        "Ac. Salicílico + COX-Ac",
        "BLOQUEIO TXA2 PLAQUETÁRIO POR 7-10 DIAS",
        listOf("1. Veia Porta / COX-1", "2. Acetila Ser530", "3. Sem TXA2 Plaquetário ✓"),
        CrimsonAlert, AmberEnzyme
    ),

    // === EPITÉLIO BRÔNQUICO ===
    "prednisona" to prof(
        MechanismArchetype.BRONC_GR_NFKB,
        "Conversão 11β-HSD1 -> Prednisolona -> Transrepressão NF-κB",
        "Receptor GR Nuclear",
        "↓ NF-κB / Citocinas",
        "CONTROLE DE EDEMA & INFLAMAÇÃO AÉREA",
        listOf("1. Ativa Prednisolona", "2. Dímero GR no Núcleo", "3. Freia NF-κB ✓"),
        ElectricCyan, BioEmerald
    ),
    "dexametasona" to prof(
        MechanismArchetype.BRONC_GR_NFKB,
        "Potente Ligação ao GR -> Bloqueio NF-κB & AP-1",
        "GR Citosólico → Núcleo",
        "↓ COX-2 / IL-6 / Edema",
        "ANTI-INFLAMATÓRIO DE ALTA POTÊNCIA SEM RETENÇÃO Na⁺",
        listOf("1. Libera HSP90 do GR", "2. Transrepressão DNA", "3. Reduz Edema/Citocina ✓"),
        BioEmerald, ElectricCyan
    ),
    "gmcsf" to prof(
        MechanismArchetype.BRONC_GMCSF_MACROPHAGE,
        "Ativação GM-CSFRβ (JAK2/STAT5) no Macrófago Alveolar",
        "GM-CSFR Alveolar",
        "Limpeza Surfactante",
        "RECUPERAÇÃO DA DEFESA & TROCA ALVEOLAR",
        listOf("1. Liga GM-CSFR", "2. Sinal JAK2-STAT5", "3. Alvéolo Limpo ✓"),
        ElectricCyan, BioEmerald
    )
)

private fun resolveFromDrugText(drug: DrugEntity): MechanismVisualProfile {
    val text = "${drug.drugClass} ${drug.molecularTarget} ${drug.mechanismOfAction} ${drug.chemicalReaction}".lowercase()
    return when (drug.resolvedCellType()) {
        TargetCellType.BACTERIA -> when {
            "girase" in text || "gyra" in text || "topoisomerase" in text -> BY_ID.getValue("ciprofloxacino")
            "pbp" in text || "β-lactâm" in text || "peptidoglicano" in text -> BY_ID.getValue("amoxicilina")
            "50s" in text || "23s" in text -> BY_ID.getValue("azitromicina")
            "30s" in text || "16s" in text -> BY_ID.getValue("doxiciclina")
            "rpob" in text || "rna polimerase" in text -> BY_ID.getValue("rifampicina")
            "inha" in text || "katg" in text || "micólico" in text -> BY_ID.getValue("isoniazida")
            "ddn" in text || "f420" in text || "atp sintase" in text -> BY_ID.getValue("pretomanid")
            else -> prof(
                MechanismArchetype.BACT_PBP_LYSIS,
                "Ação Antimicrobiana: ${drug.molecularTarget.take(32)}",
                drug.molecularTarget.take(26),
                drug.drugClass.take(22),
                "ERRADICAÇÃO BACTERIANA",
                listOf("1. Captação", "2. Inibição Alvo", "3. Morte Bacilar ✓"),
                BioEmerald, AmberEnzyme
            )
        }
        TargetCellType.FUNGO -> when {
            "ergosterol" in text && "poro" in text -> BY_ID.getValue("anfotericina_b")
            "glucana" in text || "fks" in text -> BY_ID.getValue("caspofungina")
            else -> BY_ID.getValue("fluconazol")
        }
        TargetCellType.VIRUS -> when {
            "neuraminidase" in text || "siálico" in text -> BY_ID.getValue("oseltamivir")
            "integrase" in text || "mg" in text -> BY_ID.getValue("dolutegravir")
            else -> BY_ID.getValue("aciclovir")
        }
        TargetCellType.PROTOZOARIO -> BY_ID.getValue("primaquina")
        TargetCellType.HELMINTO -> BY_ID.getValue("albendazol")
        TargetCellType.NEURONIO -> when {
            "gaba-a" in text || "cl⁻" in text -> BY_ID.getValue("zuranolona")
            "nalox" in text -> BY_ID.getValue("naloxona")
            "opioid" in text || "mor" in text -> BY_ID.getValue("morfina")
            "nmda" in text -> BY_ID.getValue("memantina")
            "ache" in text || "colinesterase" in text -> BY_ID.getValue("donepezila")
            "mao" in text || "dopamina" in text -> BY_ID.getValue("levodopa")
            "sert" in text || "serotonina" in text -> BY_ID.getValue("sertralina")
            "nav" in text || "sódio" in text -> BY_ID.getValue("carbamazepina")
            else -> prof(
                MechanismArchetype.NEURO_GABAA_PAM,
                "Modulação Neuronal: ${drug.molecularTarget.take(30)}",
                drug.molecularTarget.take(26),
                "Modulação Iônica",
                "EQUILÍBRIO SINÁPTICO ESTABELECIDO",
                listOf("1. Ligação Receptor", "2. Sinal Sináptico", "3. Resposta SNC ✓"),
                ElectricCyan, BioEmerald
            )
        }
        TargetCellType.CELULA_TUMORAL -> when {
            "pd-1" in text || "pd-l1" in text || "ctla" in text -> BY_ID.getValue("nivolumabe")
            "adc" in text || "catepsina" in text -> BY_ID.getValue("trastuzumabe_deruxtecana")
            "car-t" in text || "biespecíf" in text || "cd3" in text -> BY_ID.getValue("blinatumomabe")
            "adcc" in text || "nk" in text -> BY_ID.getValue("trastuzumabe")
            "dna" in text || "dhfr" in text || "alquil" in text -> BY_ID.getValue("ciclofosfamida")
            else -> BY_ID.getValue("zongertinibe")
        }
        TargetCellType.CARDIOMIOCITO -> when {
            "atpase" in text -> BY_ID.getValue("digoxina")
            "muscarín" in text || "m2" in text -> BY_ID.getValue("atropina")
            "gcgr" in text || "ampc" in text -> BY_ID.getValue("glucagon")
            "nav" in text -> BY_ID.getValue("amitriptilina")
            else -> BY_ID.getValue("diltiazem")
        }
        TargetCellType.NEFRON -> when {
            "megalin" in text || "lisossom" in text -> BY_ID.getValue("gentamicina")
            "enac" in text || "aqp2" in text -> BY_ID.getValue("litio")
            else -> BY_ID.getValue("dapagliflozina")
        }
        TargetCellType.HEPATOCITO -> when {
            "hmg-coa" in text || "estatina" in text -> BY_ID.getValue("sinvastatina")
            "insulina" in text || "glp-1" in text -> BY_ID.getValue("insulina")
            "glutationa" in text || "gsh" in text -> BY_ID.getValue("nac")
            "napqi" in text -> BY_ID.getValue("paracetamol")
            "adh" in text -> BY_ID.getValue("fomepizol")
            "vitamina k" in text || "vkor" in text -> BY_ID.getValue("vitamina_k")
            "comt" in text -> BY_ID.getValue("entacapona")
            else -> BY_ID.getValue("efavirenz")
        }
        TargetCellType.ENTEROCITO -> when {
            "glp-1" in text -> BY_ID.getValue("semaglutida")
            "sur1" in text || "k_atp" in text -> BY_ID.getValue("gliclazida")
            "ampk" in text -> BY_ID.getValue("metformina")
            "5-ht3" in text -> BY_ID.getValue("ondansetrona")
            "cox" in text -> BY_ID.getValue("aspirina")
            else -> BY_ID.getValue("carbidopa")
        }
        TargetCellType.EPITELIO_BRONQUICO -> when {
            "gm-csf" in text -> BY_ID.getValue("gmcsf")
            else -> BY_ID.getValue("dexametasona")
        }
        TargetCellType.CELULA_BETA_PANCREATICA -> when {
            "diazóx" in text || "abridor" in text -> EXPANDED_BY_ID.getValue("diazoxido")
            "dpp-4" in text || "glp-1" in text -> EXPANDED_BY_ID.getValue("sitagliptina")
            else -> BY_ID.getValue("gliclazida")
        }
        TargetCellType.CELULA_ALFA_PANCREATICA -> when {
            "amilina" in text || "amy" in text -> EXPANDED_BY_ID.getValue("pramlintida")
            else -> EXPANDED_BY_ID.getValue("octreotida")
        }
        TargetCellType.CELULA_GAMA_PANCREATICA -> when {
            "muscarín" in text || "m3" in text -> EXPANDED_BY_ID.getValue("betanecol")
            else -> EXPANDED_BY_ID.getValue("lanreotida")
        }
        TargetCellType.ENDOTELIO_VASCULAR -> when {
            "pde5" in text || "nitrato" in text || "cav1.2" in text || "cálcio" in text -> EXPANDED_BY_ID.getValue("sildenafila")
            else -> EXPANDED_BY_ID.getValue("losartana")
        }
        TargetCellType.PLAQUETA -> when {
            "cox-1" in text || "ser530" in text -> BY_ID.getValue("aspirina")
            "gpiib" in text || "integrina" in text -> EXPANDED_BY_ID.getValue("tirofibana")
            else -> EXPANDED_BY_ID.getValue("clopidogrel")
        }
        TargetCellType.CELULA_IMUNE_MASTOCITO -> when {
            "calcineurin" in text || "cd20" in text -> EXPANDED_BY_ID.getValue("ciclosporina")
            else -> EXPANDED_BY_ID.getValue("loratadina")
        }
        TargetCellType.CELULA_PARIETAL_GASTRICA -> when {
            "h2" in text || "histam" in text -> EXPANDED_BY_ID.getValue("famotidina")
            else -> EXPANDED_BY_ID.getValue("omeprazol")
        }
        TargetCellType.MUSCULO_LISO_BRONQUICO -> when {
            "muscarín" in text || "m3" in text -> EXPANDED_BY_ID.getValue("tiotropio")
            else -> EXPANDED_BY_ID.getValue("salbutamol")
        }
        TargetCellType.ADIPOCITO_MUSCULO -> when {
            "β3" in text || "beta3" in text -> EXPANDED_BY_ID.getValue("mirabegrona")
            else -> EXPANDED_BY_ID.getValue("pioglitazona")
        }
        TargetCellType.OSSO_OSTEOCLASTO -> when {
            "rankl" in text -> EXPANDED_BY_ID.getValue("denosumabe")
            else -> EXPANDED_BY_ID.getValue("alendronato")
        }
        TargetCellType.TIREOCITO -> when {
            "tpo" in text || "peroxidase" in text -> EXPANDED_BY_ID.getValue("metimazol")
            else -> EXPANDED_BY_ID.getValue("levotiroxina")
        }
        TargetCellType.UROTELIO_PROSTATA -> when {
            "5α" in text || "redutase" in text -> EXPANDED_BY_ID.getValue("finasterida")
            else -> EXPANDED_BY_ID.getValue("tansulosina")
        }
        TargetCellType.CELULA_HIPOFISARIA -> when {
            "gnrh" in text || "lh" in text || "fsh" in text -> EXPANDED_BY_ID.getValue("leuprolida")
            "adh" in text || "vasopress" in text || "v2" in text -> EXPANDED_BY_ID.getValue("desmopressina")
            else -> EXPANDED_BY_ID.getValue("cabergolina")
        }
        TargetCellType.CELULA_PARATIREOIDE -> when {
            "vdr" in text || "vitamina d" in text || "calcitriol" in text -> EXPANDED_BY_ID.getValue("calcitriol")
            else -> EXPANDED_BY_ID.getValue("cinacalcete")
        }
        TargetCellType.CELULA_ADRENOCORTICAL -> when {
            "cyp11" in text || "cortisol" in text -> EXPANDED_BY_ID.getValue("metirapona")
            "feocrom" in text || "α1" in text || "catecolam" in text -> EXPANDED_BY_ID.getValue("fentolamina")
            else -> EXPANDED_BY_ID.getValue("fludrocortisona")
        }
        TargetCellType.CELULA_ACINAR_EXOCRINA -> when {
            "cftr" in text || "cl⁻" in text -> EXPANDED_BY_ID.getValue("ivacaftor")
            "lipase" in text || "zimog" in text || "amilase" in text -> EXPANDED_BY_ID.getValue("pancrelipase")
            else -> EXPANDED_BY_ID.getValue("pilocarpina")
        }
        TargetCellType.CELULA_ESPLENICA_TIMOCITO -> when {
            "calcineur" in text || "fkbp" in text || "nfat" in text -> EXPANDED_BY_ID.getValue("tacrolimo")
            else -> EXPANDED_BY_ID.getValue("fostamatinibe")
        }
        TargetCellType.CELULA_GONADAL -> when {
            "cyp17" in text || "testoster" in text || "andro" in text -> EXPANDED_BY_ID.getValue("abiraterona")
            "erα" in text || ("estrog" in text && "serm" in text) -> EXPANDED_BY_ID.getValue("tamoxifeno")
            else -> EXPANDED_BY_ID.getValue("anastrozol")
        }
    }
}
