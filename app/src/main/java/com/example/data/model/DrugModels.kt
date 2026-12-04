package com.example.data.model

import androidx.compose.runtime.Immutable
import androidx.room.Entity
import androidx.room.PrimaryKey

enum class TargetCellType(
    val displayName: String,
    val categoryLabel: String,
    val keyOrganelle: String
) {
    // Ilhotas Pancreáticas & Glândulas Endócrinas/Exócrinas
    CELULA_BETA_PANCREATICA(
        "Célula Beta (Pâncreas)",
        "Ilhota de Langerhans",
        "Canal K_ATP (SUR1/Kir6.2), GLP-1R & Grânulos de Insulina"
    ),
    CELULA_ALFA_PANCREATICA(
        "Célula Alfa (Pâncreas)",
        "Ilhota de Langerhans",
        "Receptores SSTR2/5, GLP-1R & Grânulos de Glucagon"
    ),
    CELULA_GAMA_PANCREATICA(
        "Célula Gama / PP (Pâncreas)",
        "Ilhota Pancreática (PP)",
        "Receptor M3 Vagal, SSTR & Polipeptídeo Pancreático"
    ),
    CELULA_HIPOFISARIA(
        "Célula Hipofisária",
        "Hipotálamo & Hipófise",
        "Receptores D2, GnRH-R, SSTR2/5 & Eixo V2/ACTH/GH"
    ),
    CELULA_PARATIREOIDE(
        "Célula Paratireoidiana",
        "Glândula Paratireoide",
        "Receptor Sensor Ca²⁺ (CaSR), Receptor Vit. D (VDR) & PTH"
    ),
    CELULA_ADRENOCORTICAL(
        "Célula Suprarrenal (Adrenal)",
        "Córtex & Medula Adrenal",
        "CYP11B1/CYP11B2, Receptor ACTH, Aldosterona & Cromafim"
    ),
    CELULA_ACINAR_EXOCRINA(
        "Célula Acinar Exócrina",
        "Salivar / Pâncreas / Suor",
        "Receptor M3 Muscarínico, Canal CFTR Cl⁻ & Zimogênio"
    ),
    CELULA_ESPLENICA_TIMOCITO(
        "Célula Esplênica / Timócito",
        "Baço & Timo (Linfóide)",
        "Macrófago Esplênico (SYK/FcγR), Linfócito T & Calcineurina"
    ),
    CELULA_GONADAL(
        "Célula Gonadal (Ovário/Test.)",
        "Gônadas Endócrinas",
        "Aromatase (CYP19A1), CYP17A1, Receptor FSH/LH & ERα/AR"
    ),

    // Células-Alvo Humanas (DrugBank)
    NEURONIO("Neurônio", "Sistema Nervoso", "Fenda Sináptica, Receptores GABA-A / D2 / NMDA"),
    CARDIOMIOCITO("Cardiomiócito", "Miocárdio", "Bomba Na⁺/K⁺-ATPase, Canal Ca²⁺-L & Retículo Sarcoplasmático"),
    ENDOTELIO_VASCULAR(
        "Endotélio & Vaso",
        "Sistema Vascular",
        "eNOS (NO-cGMP), AT1R, ECA, PDE5 & Canal Cav1.2 Vascular"
    ),
    PLAQUETA(
        "Plaqueta (Trombócito)",
        "Hemostasia & Sangue",
        "COX-1 (Ser530), Receptor P2Y12 & Integrina GPIIb/IIIa"
    ),
    CELULA_IMUNE_MASTOCITO(
        "Célula Imune / Mastócito",
        "Imunidade & Inflamação",
        "Receptor H1, CysLT1, Calcineurina/NFAT & CD20"
    ),
    CELULA_PARIETAL_GASTRICA(
        "Célula Parietal Gástrica",
        "Mucosa Gástrica",
        "Bomba H⁺/K⁺-ATPase (Canalículo Secretor), Receptor H2 & M3"
    ),
    HEPATOCITO("Hepatócito", "Parênquima Hepático", "Retículo Liso (CYP450), HMG-CoA, UGT & Canalículo Biliar"),
    ENTEROCITO("Enterócito", "Epitélio Intestinal", "Borda em Escova, Transportador OCT1/SGLT1 & P-gp"),
    NEFRON("Néfron", "Túbulo Renal", "Túbulo Proximal (SGLT2/OAT) & Ducto Coletor (ENaC/AQP2)"),
    EPITELIO_BRONQUICO("Epitélio Brônquico", "Via Aérea / Pulmão", "Cílios, Macrófago Alveolar & Receptor GR Nuclear"),
    MUSCULO_LISO_BRONQUICO(
        "Músculo Liso Brônquico",
        "Via Aérea / Brônquios",
        "Receptor β2-Adrenérgico (Gs/AMPc) & Receptor Muscarínico M3"
    ),
    ADIPOCITO_MUSCULO(
        "Adipócito & Músculo Esq.",
        "Tecido Metabólico",
        "Receptor Nuclear PPAR-γ, Vesícula GLUT4 & β3-Adrenoceptor"
    ),
    OSSO_OSTEOCLASTO(
        "Osteoclasto / Osso",
        "Remodelação Óssea",
        "Via RANKL/RANK, Farnesil Pirofosfato Sintase & Borda Franjada"
    ),
    TIREOCITO(
        "Tireócito (Tireoide)",
        "Glândula Tireoide",
        "Simportador NIS (Na⁺/I⁻), Tireoperoxidase (TPO) & Receptor TR"
    ),
    UROTELIO_PROSTATA(
        "Próstata & Urotélio",
        "Trato Geniturinário",
        "Receptor α1A-Adrenérgico, 5α-Redutase & Canal M3 Vesical"
    ),
    CELULA_TUMORAL("Célula Tumoral", "Oncologia", "Receptor HER2/EGFR, Via MAPK/PI3K & Núcleo Mitótico"),

    // Microrganismos & Parasitos (com subtipos específicos)
    BACTERIA("Bactéria", "Célula Procariótica", "M. tuberculosis (Ác. Micólicos/Ddn), Peptidoglicano, Urease (H. pylori) & 30S/50S"),
    PROTOZOARIO("Protozoário", "Parasito Unicelular", "Disco/Hidrogenossomo (Giardia), Hemozoína & Cinetoplasto"),
    FUNGO("Fungo", "Célula Fúngica", "Parede 1,3-β-glucana, Ergosterol & Esqualeno Epoxidase"),
    VIRUS("Vírus", "Agente Viral", "Capsídeo, Integrase, Neuraminidase, Protease Mpro & RdRp"),
    HELMINTO("Helminto", "Metazoário Parasito", "Cutícula/Tegumento, β-Tubulina, GluCl & Canais de Ca²⁺")
}

enum class TherapeuticArea(val displayName: String, val shortLabel: String) {
    AVANCADOS_DOC("Avaliação Avançada (Doc)", "Avançados"),
    TUBERCULOSE("Tuberculose & Adjuvantes", "Tuberculose"),
    ANTIMICROBIANOS("Antimicrobianos", "Antimicrob."),
    SNC("Sistema Nervoso Central", "SNC"),
    ENDOCRINOLOGIA("Endocrinologia & Metab.", "Endocrino"),
    ONCOLOGIA("Oncologia & Terapias Avançadas", "Oncologia"),
    TOXICOLOGIA("Toxicologia, Antídotos & CYP", "Toxicologia"),
    OUTROS_CLINICOS("Outros Fármacos Clínicos", "Clínicos")
}

enum class AntimicrobialSubtype(val displayName: String) {
    NONE("Não antimicrobiano"),
    ANTIBIOTICO("Antibióticos"),
    ANTIFUNGICO("Antifúngicos"),
    ANTIVIRAL("Antivirais"),
    ANTIPARASITARIO("Antiparasitários")
}

enum class VirtualOrgan(val displayName: String, val physiologicalRole: String) {
    CEREBRO("Encéfalo / SNC", "Barreira Hematoencefálica, Pineal & Sinapses"),
    HIPOTALAMO_HIPOFISE("Hipotálamo & Hipófise", "Eixo Endócrino Mestre (TSH, ACTH, GH, Prolactina, ADH)"),
    TIREOIDE("Tireoide & Paratireoides", "Síntese T3/T4 (Folículo) & Regulação do Ca²⁺ (PTH)"),
    GLANDULAS_EXOCRINAS("Glândulas Exócrinas", "Salivares (Parótida/Submand.), Lacrimais & Sudoríparas"),
    TIMO("Timo", "Maturação de Linfócitos T & Imunidade Mediastinal"),
    PULMAO("Pulmões / Brônquios", "Alvéolos, Músculo Liso, Macrófagos & Mucosa"),
    CORACAO("Coração", "Miocárdio, Nó AV, Peptídeo ANP & Débito Cardíaco"),
    FIGADO("Fígado (Hepatócito)", "Metabolismo Fase I/II, Bile Exócrina & IGF-1"),
    BACO("Baço", "Polpa Branca/Vermelha, Fagocitose Esplênica & Imunidade"),
    PANCREAS_TECIDO("Pâncreas (Endócrino/Exócrino)", "Ilhotas α/β/γ (Insulina/Glucagon) & Ácinos Digestivos"),
    SUPRARRENAIS("Suprarrenais (Adrenais)", "Córtex (Cortisol/Aldosterona) & Medula (Catecolaminas)"),
    RINS("Rins (Néfron)", "Filtração Glomerular, Secreção, EPO & Excreção"),
    INTESTINO("Trato GI (Estômago/Intestino)", "Mucosa Parietal Ácida, Absorção Portal & P-gp"),
    GONADAS_REPRODUTOR("Gônadas & Próstata", "Ovários, Testículos, Estroma Prostático & Esteroides"),
    MEDULA_SANGUE("Sangue / Medula / Linfa", "Ligação Proteica, Plaquetas, Imunidade & Ossos")
}

@Immutable
@Entity(tableName = "drugs")
data class DrugEntity(
    @PrimaryKey val id: String,
    val name: String,
    val drugBankId: String,
    val isFeaturedDocDrug: Boolean = false,
    val isAiGenerated: Boolean = false,
    val therapeuticArea: String,
    val antimicrobialSubtype: String,
    val drugClass: String,
    val primaryOrgan: String,
    val targetCellType: String,
    val route: String,
    val bioavailabilityPercent: Int,
    val tmaxHours: Double,
    val halfLifeHours: Double,
    val vdLiters: Double,
    val proteinBindingPercent: Int,
    val clearanceRoute: String,
    val molecularTarget: String,
    val mechanismOfAction: String,
    val chemicalReaction: String,
    val cellularEffect: String,
    val phase1Pathway: String,
    val phase1Reaction: String,
    val phase2Pathway: String,
    val phase2Reaction: String,
    val cypRole: String,
    val activeMetabolites: String,
    val biliaryRenalSplit: String,
    val clinicalIndications: String,
    val interactionsAndToxicity: String,
    val createdAtMillis: Long = 0L,
    val molecularFormula: String = "",
    val cellBiochemSteps: String = "",
    val drugBankSourceNote: String = ""
) {
    fun resolvedArea(): TherapeuticArea =
        TherapeuticArea.entries.firstOrNull { it.name == therapeuticArea }
            ?: TherapeuticArea.OUTROS_CLINICOS

    fun resolvedSubtype(): AntimicrobialSubtype =
        AntimicrobialSubtype.entries.firstOrNull { it.name == antimicrobialSubtype }
            ?: AntimicrobialSubtype.NONE

    fun resolvedCellType(): TargetCellType =
        TargetCellType.entries.firstOrNull { it.name == targetCellType }
            ?: TargetCellType.HEPATOCITO

    fun resolvedOrgan(): VirtualOrgan =
        VirtualOrgan.entries.firstOrNull { it.name == primaryOrgan }
            ?: VirtualOrgan.FIGADO

    fun resolvedCellSteps(): List<String> {
        val explicit = cellBiochemSteps.split("|").map { it.trim() }.filter { it.isNotEmpty() }
        if (explicit.size >= 3) return explicit.take(3)
        return listOf(
            "1. Ligação/Entrada em ${resolvedCellType().displayName}: $molecularTarget",
            "2. Reação Bioquímica: $chemicalReaction",
            "3. Desfecho Celular: $cellularEffect"
        )
    }
}
