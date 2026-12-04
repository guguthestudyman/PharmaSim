package com.example.ui.components

import com.example.ui.theme.AmberEnzyme
import com.example.ui.theme.BioEmerald
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.NeuralIndigo
import com.example.ui.theme.OncologyViolet

internal val EXPANDED_BY_ID: Map<String, MechanismVisualProfile> = mapOf(
    // === ILHOTAS PANCREÁTICAS (BETA, ALFA, GAMA) ===
    "sitagliptina" to prof(
        MechanismArchetype.PANCREAS_BETA_SECRETAGOGUE,
        "Inibe DPP-4 -> ↑ GLP-1 Endógeno em GLP-1R da Célula β",
        "DPP-4 → GLP-1R (Gs)",
        "↑ AMPc / EPAC2 (Glicose-Dep.)",
        "EXOCITOSE DE INSULINA SEM HIPOGLICEMIA",
        listOf("1. Bloqueia DPP-4", "2. Ativa GLP-1R (β)", "3. Libera Insulina ✓"),
        ElectricCyan, BioEmerald
    ),
    "diazoxido" to prof(
        MechanismArchetype.PANCREAS_BETA_KATP_OPENER,
        "Abertura Canal K_ATP (SUR1/Kir6.2) -> Hiperpolarização β",
        "SUR1 / Kir6.2 (Aberto)",
        "Efluxo K⁺ → Fecha Ca²⁺",
        "SUPRESSÃO DA SECREÇÃO DE INSULINA",
        listOf("1. Abre Poro K_ATP", "2. Efluxo K⁺ (-75mV)", "3. Insulina Retida ✓"),
        AmberEnzyme, ElectricCyan
    ),
    "octreotida" to prof(
        MechanismArchetype.PANCREAS_ALPHA_GLUCAGON_SUPPRESS,
        "Agonista SSTR2/5 (Gi) -> ↑ GIRK + ↓ Ca²⁺ na Célula α",
        "SSTR2 / SSTR5 (Gi)",
        "↓ AMPc + Fecha Cav",
        "SUPRESSÃO POTENTE DE GLUCAGON",
        listOf("1. Liga SSTR2/5", "2. Abre GIRK / ↓AMPc", "3. Glucagon Bloqueado ✓"),
        OncologyViolet, ElectricCyan
    ),
    "pramlintida" to prof(
        MechanismArchetype.PANCREAS_ALPHA_GLUCAGON_SUPPRESS,
        "Análogo Amilina (AMYR) -> Freio Pós-Prandial da Célula α",
        "Receptor AMYR / Célula α",
        "Freio Parácrino Glucagon",
        "REDUÇÃO DO PICO DE GLUCAGON PÓS-PRANDIAL",
        listOf("1. Acopla AMYR", "2. Inibe Célula α", "3. ↓ Glicemia Pós-Refeição ✓"),
        BioEmerald, AmberEnzyme
    ),
    "lanreotida" to prof(
        MechanismArchetype.PANCREAS_GAMMA_PP_MODULATION,
        "SSTR2/5 de Depósito -> Silenciamento da Célula Gama (PP)",
        "SSTR2/5 (Célula γ PP)",
        "↓ AMPc / ↓ Ca²⁺",
        "CONTROLE DE POLIPEPTÍDEO PANCREÁTICO (PP)",
        listOf("1. Depósito SSTR2/5", "2. Fecha Ca²⁺ (Gi)", "3. Suprime Exocitose PP ✓"),
        OncologyViolet, BioEmerald
    ),
    "betanecol" to prof(
        MechanismArchetype.PANCREAS_GAMMA_PP_MODULATION,
        "Agonista Muscarínico M3 Vagal (Gq -> IP3/Ca²⁺) na Célula γ",
        "Receptor M3 (Gq)",
        "PLCβ → IP3 → ↑ Ca²⁺",
        "SECREÇÃO VAGOMIMÉTICA DE POLIPEPTÍDEO PP",
        listOf("1. Estímulo M3", "2. IP3 Libera Ca²⁺", "3. Exocitose PP ✓"),
        BioEmerald, AmberEnzyme
    ),

    // === ENDOTÉLIO & MÚSCULO LISO VASCULAR ===
    "losartana" to prof(
        MechanismArchetype.VASC_RAAS_AT1_ECA,
        "EXP3174 Bloqueia Receptor AT1R Vascular (Gq)",
        "AT1R Vascular (Gq)",
        "↓ IP3/Ca²⁺ + ↑ NO",
        "VASODILATAÇÃO ARTERIOLAR & NEFROPROTEÇÃO",
        listOf("1. CYP2C9→EXP3174", "2. Bloqueia AT1R", "3. Vasodilatação ✓"),
        ElectricCyan, BioEmerald
    ),
    "enalapril" to prof(
        MechanismArchetype.VASC_RAAS_AT1_ECA,
        "Enalaprilato Quela Zn²⁺ da ECA -> ↓ Ang II & ↑ Bradicinina/NO",
        "ECA Endotelial (Zn²⁺)",
        "↑ Bradicinina → eNOS (NO)",
        "QUEDA DA PÓS-CARGA & PROTEÇÃO ENDOTELIAL",
        listOf("1. CES1→Enalaprilato", "2. Quela Zn²⁺ ECA", "3. ↑ NO Vasodilatador ✓"),
        BioEmerald, ElectricCyan
    ),
    "anlodipino" to prof(
        MechanismArchetype.VASC_CAV_NO_CGMP,
        "Bloqueio Seletivo de Canal Ca²⁺ Tipo L (Cav1.2) Arteriolar",
        "Cav1.2 Vascular",
        "↓ Influxo Ca²⁺ → ↓ MLCK",
        "RELAXAMENTO ARTERIOLAR SUSTENTADO",
        listOf("1. Sítio Diidropiridina", "2. Fecha Cav1.2", "3. Queda PA Suave ✓"),
        AmberEnzyme, BioEmerald
    ),
    "sildenafila" to prof(
        MechanismArchetype.VASC_CAV_NO_CGMP,
        "Inibição Seletiva da PDE5 -> Preserva GMPc Vascular",
        "Enzima PDE5 (GMPc)",
        "↑↑ GMPc → PKG",
        "VASODILATAÇÃO PULMONAR & CAVERNOSA",
        listOf("1. Eixo NO→sGC", "2. Bloqueia PDE5", "3. ↑GMPc / Relaxamento ✓"),
        ElectricCyan, OncologyViolet
    ),
    "nitroglicerina" to prof(
        MechanismArchetype.VASC_CAV_NO_CGMP,
        "Desnitração ALDH2 -> NO• -> Ativação sGC (GMPc)",
        "ALDH2 → sGC (Heme)",
        "Libera NO• → ↑ GMPc",
        "VENODILATAÇÃO RÁPIDA & ALÍVIO ANGINOSO",
        listOf("1. ALDH2→NO•", "2. Ativa sGC Heme", "3. Venodilatação ✓"),
        CrimsonAlert, ElectricCyan
    ),

    // === PLAQUETA ===
    "clopidogrel" to prof(
        MechanismArchetype.PLATELET_COX1_P2Y12_GPIIB,
        "Tiól CYP2C19 -> Ponte Dissulfeto Covalente no P2Y12 (Cys97)",
        "P2Y12 (Cys97-SH)",
        "Ponte S-S Irreversível",
        "ANTIAGREGAÇÃO PLAQUETÁRIA (7 DIAS)",
        listOf("1. Bioativa CYP2C19", "2. Ponte S-S P2Y12", "3. GPIIb/IIIa Fechada ✓"),
        AmberEnzyme, BioEmerald
    ),
    "ticagrelor" to prof(
        MechanismArchetype.PLATELET_COX1_P2Y12_GPIIB,
        "Bloqueio Alostérico Direto e Reversível do Receptor P2Y12",
        "P2Y12 (Alostérico)",
        "Mantém VASP-P / AMPc",
        "INIBIÇÃO RÁPIDA & POTENTE DA AGREGAÇÃO",
        listOf("1. Sem Pró-fármaco", "2. Trava P2Y12 Direto", "3. Sem Fibrinogênio ✓"),
        ElectricCyan, BioEmerald
    ),
    "tirofibana" to prof(
        MechanismArchetype.PLATELET_COX1_P2Y12_GPIIB,
        "Mimético RGD Bloqueia Integrina GPIIb/IIIa (αIIbβ3)",
        "Integrina GPIIb/IIIa",
        "Desloca Fibrinogênio",
        "BLOQUEIO DA VIA FINAL DE AGREGAÇÃO",
        listOf("1. Ocupa Sítio RGD", "2. Bloqueia Fibrinogênio", "3. Trombo Prevenido ✓"),
        CrimsonAlert, ElectricCyan
    ),

    // === CÉLULA IMUNE / MASTÓCITO ===
    "loratadina" to prof(
        MechanismArchetype.IMMUNE_HISTAMINE_LEUKOTRIENE,
        "Agonista Inverso Periférico Seletivo de H1 (Desloratadina)",
        "Receptor H1 (Gq)",
        "↓ IP3/Ca²⁺ Histamínico",
        "CONTROLE DE URTICÁRIA & RINITE SEM SEDAÇÃO",
        listOf("1. Excluída por P-gp", "2. Inativa H1 (Gq)", "3. Sem Prurido/Edema ✓"),
        ElectricCyan, BioEmerald
    ),
    "montelucaste" to prof(
        MechanismArchetype.IMMUNE_HISTAMINE_LEUKOTRIENE,
        "Antagonista CysLT1 -> Bloqueia LTD4 & Eosinófilos",
        "Receptor CysLT1",
        "↓ Quimiotaxia Eosinófilo",
        "REDUÇÃO DE INFLAMAÇÃO ALÉRGICA TARDIA",
        listOf("1. Bloqueia CysLT1", "2. Freia LTD4/E4", "3. Via Aérea Desinflamada ✓"),
        AmberEnzyme, BioEmerald
    ),
    "ciclosporina" to prof(
        MechanismArchetype.IMMUNE_CALCINEURIN_CD20,
        "Complexo Ciclofilina A ─┤ Calcineurina -> Retém NFAT",
        "Ciclofilina → Calcineurina",
        "Bloqueia NFAT / IL-2",
        "IMUNOSSUPRESSÃO DE LINFÓCITOS T",
        listOf("1. Liga Ciclofilina A", "2. Trava Calcineurina", "3. Sem IL-2 Nuclear ✓"),
        OncologyViolet, AmberEnzyme
    ),
    "rituximabe" to prof(
        MechanismArchetype.IMMUNE_CALCINEURIN_CD20,
        "Anticorpo Anti-CD20 -> Lise CDC (C1q) & ADCC (NK)",
        "CD20 Linfócito B",
        "C1q + FcγRIIIa (NK)",
        "DEPLEÇÃO SELETIVA DE CÉLULAS B CD20⁺",
        listOf("1. Liga CD20 (IgG1)", "2. Recruta C1q & NK", "3. Lise de Linfócito B ✓"),
        ElectricCyan, OncologyViolet
    ),

    // === CÉLULA PARIETAL GÁSTRICA ===
    "omeprazol" to prof(
        MechanismArchetype.PARIETAL_PPI_H2_BLOCK,
        "Aprisionamento Ácido -> Sulfenamida -> Ponte S-S Cys813",
        "H⁺/K⁺-ATPase (Cys813)",
        "Sulfenamida Covalente",
        "SUPRESSÃO >90% DA ACIDEZ GÁSTRICA",
        listOf("1. pH<1 → Sulfenamida", "2. Liga Cys813 (S-S)", "3. Bomba H⁺ Travada ✓"),
        AmberEnzyme, BioEmerald
    ),
    "famotidina" to prof(
        MechanismArchetype.PARIETAL_PPI_H2_BLOCK,
        "Bloqueio Seletivo Receptor H2 (Gs) Sem Inibir CYP450",
        "Receptor H2 (Gs)",
        "↓ AMPc → Retém Bomba",
        "CONTROLE ÁCIDO NOTURNO SEM INTERAÇÃO CYP",
        listOf("1. Compete Histamina", "2. ↓ AMPc / PKA", "3. ↓ Secreção HCl ✓"),
        ElectricCyan, BioEmerald
    ),

    // === MÚSCULO LISO BRÔNQUICO ===
    "salbutamol" to prof(
        MechanismArchetype.BRONC_SMOOTH_B2_M3,
        "Agonista β2 (Gs) -> ↑ AMPc/PKA -> Inativa MLCK",
        "Receptor β2-AR (Gs)",
        "↑ AMPc → ↓ MLCK",
        "BRONCODILATAÇÃO RÁPIDA EM MINUTOS",
        listOf("1. Liga β2-AR", "2. Dispara AMPc/PKA", "3. Brônquio Dilatado ✓"),
        BioEmerald, ElectricCyan
    ),
    "tiotropio" to prof(
        MechanismArchetype.BRONC_SMOOTH_B2_M3,
        "Bloqueio M3 Cinético Lento (34h) Contra Tônus Vagal",
        "Receptor M3 (Gq)",
        "Bloqueia ACh / IP3",
        "BRONCODILATAÇÃO SUSTENTADA 24H NA DPOC",
        listOf("1. Ocupa M3 (34h)", "2. Corta Sinal Gq/Ca²⁺", "3. Via Aérea Aberta 24h ✓"),
        ElectricCyan, OncologyViolet
    ),

    // === ADIPÓCITO & MÚSCULO ESQUELÉTICO ===
    "pioglitazona" to prof(
        MechanismArchetype.ADIPOCYTE_PPAR_BETA3,
        "Ativação Nuclear PPAR-γ/RXR -> ↑ GLUT4 & Adiponectina",
        "PPAR-γ / RXR Nuclear",
        "Transcrição GLUT4",
        "SENSIBILIZAÇÃO INSULÍNICA & ↓ ESTEATOSE",
        listOf("1. Liga PPAR-γ Nuclear", "2. ↑ Adiponectina", "3. Captação GLUT4 ↑ ✓"),
        AmberEnzyme, BioEmerald
    ),
    "mirabegrona" to prof(
        MechanismArchetype.ADIPOCYTE_PPAR_BETA3,
        "Agonista β3-Adrenérgico (Gs) -> ↑ AMPc / HSL / UCP1",
        "Receptor β3-AR (Gs)",
        "↑ AMPc → PKA/UCP1",
        "TERMOGÊNESE β3 & RELAXAMENTO DETRUSOR",
        listOf("1. Ativa β3-AR (Gs)", "2. ↑ AMPc / PKA", "3. UCP1 & Relaxamento ✓"),
        ElectricCyan, AmberEnzyme
    ),

    // === OSSO / OSTEOCLASTO ===
    "alendronato" to prof(
        MechanismArchetype.BONE_OSTEOCLAST_RANKL_FPPS,
        "Hidroxiapatita -> Endocitose Osteoclasto -> Inibe FPPS",
        "FPPS (Mevalonato)",
        "Bloqueia Prenilação Rho",
        "COLAPSO DA BORDA FRANJADA & ANTIRREABSORÇÃO",
        listOf("1. Liga Hidroxiapatita", "2. Trava FPPS", "3. Apoptose Osteoclasto ✓"),
        AmberEnzyme, CrimsonAlert
    ),
    "denosumabe" to prof(
        MechanismArchetype.BONE_OSTEOCLAST_RANKL_FPPS,
        "Neutralização de RANKL -> Impede Diferenciação via RANK",
        "RANKL ↔ Receptor RANK",
        "Bloqueia NF-κB / NFATc1",
        "BLOQUEIO DA OSTEOCLASTOGÊNESE (SEGURO DRC)",
        listOf("1. Sequestra RANKL", "2. Desliga Sinal RANK", "3. Osso Preservado ✓"),
        ElectricCyan, BioEmerald
    ),

    // === TIREÓCITO ===
    "levotiroxina" to prof(
        MechanismArchetype.THYROID_TPO_TR_MODULATION,
        "Desiodação DIO1/2 (T4 → T3) -> TR Nuclear & ↓ TSH",
        "DIO1/2 → TRα/TRβ",
        "T3 Ativo + ↓ TSH",
        "EUTIREOIDISMO & METABOLISMO RESTAURADO",
        listOf("1. 5'-Desiodação→T3", "2. Ativa Receptor TR", "3. Feedback TSH OK ✓"),
        ElectricCyan, BioEmerald
    ),
    "metimazol" to prof(
        MechanismArchetype.THYROID_TPO_TR_MODULATION,
        "Inibição da Tireoperoxidase (TPO) -> Bloqueia Iodinação",
        "TPO (Coloide Apical)",
        "Bloqueia I⁻ + MIT/DIT",
        "CONTROLE DA SÍNTESE DE T3/T4 NO HIPERTIREOIDISMO",
        listOf("1. Captação Folicular", "2. Trava Heme TPO", "3. ↓ Síntese T3/T4 ✓"),
        AmberEnzyme, BioEmerald
    ),

    // === PRÓSTATA & UROTÉLIO ===
    "tansulosina" to prof(
        MechanismArchetype.PROSTATE_ALPHA1A_5AR,
        "Antagonismo Urosseletivo α1A -> Relaxa Uretra Prostática",
        "Receptor α1A-AR (Gq)",
        "↓ IP3 / Ca²⁺ Estromal",
        "DESOBSTRUÇÃO RÁPIDA DO FLUXO URINÁRIO",
        listOf("1. Seletividade α1A", "2. ↓ Ca²⁺ Estroma", "3. Uretra Aberta ✓"),
        ElectricCyan, BioEmerald
    ),
    "finasterida" to prof(
        MechanismArchetype.PROSTATE_ALPHA1A_5AR,
        "Aduto NADPH-Finasterida na 5α-Redutase Tipo 2 -> ↓ DHT",
        "5α-Redutase Tipo 2",
        "Testosterona ─┤ DHT",
        "INVOLUÇÃO GLANDULAR PROSTÁTICA (-25% VOLUME)",
        listOf("1. Complexo NADP-Fin.", "2. Bloqueia DHT (-90%)", "3. Próstata Reduzida ✓"),
        OncologyViolet, BioEmerald
    ),

    // === MICRORGANISMOS ESPECÍFICOS ADICIONAIS ===
    "bedaquilina" to prof(
        MechanismArchetype.BACT_NDH2_ROS,
        "Bloqueio do Rotor c da F₀F₁ ATP Sintase de M. tuberculosis",
        "ATP Sintase F₀F₁ (Sub. c)",
        "ATP Intracelular ↓↓",
        "COLAPSO BIOENERGÉTICO EM M. TUBERCULOSIS MDR/XDR",
        listOf("1. Cruza Ác. Micólicos", "2. Trava Subunidade c", "3. Depleção Letal ATP ✓"),
        BioEmerald, ElectricCyan
    ),
    "delamanid" to prof(
        MechanismArchetype.BACT_DDN_NO_MYCOLIC,
        "Ativação Ddn/F420 -> Bloqueio Metoximicolato & NO• em M. tb",
        "Ddn (F420H₂) + Micolatos",
        "NO• + Sem Parede BAAR",
        "RUPTURA DA PAREDE DE M. TUBERCULOSIS",
        listOf("1. Entra Macrófago/M.tb", "2. Ddn/F420 Gera NO•", "3. Colapso Micólico ✓"),
        BioEmerald, CrimsonAlert
    ),
    "linezolida" to prof(
        MechanismArchetype.BACT_RIBOSOME_50S,
        "Bloqueio do Sítio P 50S/70S -> Para Iniciação em M. tuberculosis",
        "23S rRNA (50S Sítio P)",
        "Sem Complexo 70S-fMet",
        "PARADA DA SÍNTESE PROTEICA (ESQUEMA BPaL)",
        listOf("1. Sítio P da Sub. 50S", "2. Impede Junção 30S", "3. Sem Tradução ✓"),
        AmberEnzyme, BioEmerald
    ),
    "subsalicilato_bismuto" to prof(
        MechanismArchetype.BACT_HPYLORI_UREASE,
        "Bi³⁺ Bloqueia Urease (NH₃) & Rompe H. pylori no Muco",
        "Urease (Cys) H. pylori",
        "Sem Nuvem NH₃ -> pH↓",
        "ERRADICAÇÃO SINÉRGICA DE H. PYLORI",
        listOf("1. Penetra Mucina", "2. Inibe Urease Bi³⁺", "3. Lise Ácida H. pylori ✓"),
        AmberEnzyme, BioEmerald
    ),
    "vancomicina" to prof(
        MechanismArchetype.BACT_CDIFF_WALL_RNAP,
        "5 Pontes H em D-Ala-D-Ala -> Bloqueio Parede MRSA / C. diff",
        "Dipeptídeo D-Ala-D-Ala",
        "Capuz Estérico Lipídeo II",
        "LISE BACTERICIDA DE MRSA & C. DIFFICILE",
        listOf("1. Liga D-Ala-D-Ala", "2. Trava Transglicosil.", "3. Ruptura Parede ✓"),
        OncologyViolet, BioEmerald
    ),
    "fidaxomicina" to prof(
        MechanismArchetype.BACT_CDIFF_WALL_RNAP,
        "Trava Grampo RNAP Exclusiva de Clostridioides difficile",
        "RNAP (Subunidade σ/β)",
        "Sem Toxina & Esporos",
        "ERRADICAÇÃO SELETIVA DE C. DIFF (MENOR RECIDIVA)",
        listOf("1. Ação Luminal Cólon", "2. Trava RNAP C. diff", "3. Sem Esporo/Toxina ✓"),
        BioEmerald, AmberEnzyme
    ),
    "penicilina_g" to prof(
        MechanismArchetype.BACT_PBP_LYSIS,
        "Acilação Irreversível de PBPs de Treponema pallidum",
        "PBP Espiroqueta (Tp47)",
        "Éster Peniciloil",
        "LISE DEFINITIVA DE TREPONEMA PALLIDUM",
        listOf("1. Cruza Envelope Fino", "2. Acila PBP Treponema", "3. Lise Espiroqueta ✓"),
        ElectricCyan, BioEmerald
    ),
    "piperacilina_tazobactam" to prof(
        MechanismArchetype.BACT_PBP_LYSIS,
        "Tazobactam Destrói β-Lactamase + Piperacilina Acila PBP3",
        "β-Lactamase + PBP3",
        "Biofilme P. aeruginosa",
        "LISE DE PSEUDOMONAS AERUGINOSA",
        listOf("1. Porina / Biofilme", "2. Tazobactam Inibe βL", "3. Lise P. aeruginosa ✓"),
        CrimsonAlert, BioEmerald
    ),
    "metronidazol" to prof(
        MechanismArchetype.PROTO_GIARDIA_PFOR_ROS,
        "Redução PFOR/Ferredoxina em Giardia -> Radical Nitro R-NO₂•⁻",
        "PFOR Hidrogenossomo",
        "Radical R-NO₂•⁻ → DNA",
        "CLIVAGEM DO DNA DE GIARDIA LAMBLIA",
        listOf("1. Entra Trofozoíto", "2. PFOR Gera R-NO₂•⁻", "3. Colapso Binuclear ✓"),
        CrimsonAlert, BioEmerald
    ),
    "nitazoxanida" to prof(
        MechanismArchetype.PROTO_GIARDIA_PFOR_ROS,
        "Tizoxanida Bloqueia Cofator TPP da PFOR em Giardia",
        "PFOR (Cofator TPP)",
        "Sem ATP Anaeróbio",
        "DESCOLAMENTO & MORTE DE GIARDIA LAMBLIA",
        listOf("1. Tizoxanida Ativa", "2. Bloqueia PFOR-TPP", "3. Depleção ATP Giardia ✓"),
        AmberEnzyme, BioEmerald
    ),
    "cloroquina" to prof(
        MechanismArchetype.PROTO_HEME_KINETOPLAST_DHFR,
        "Aprisionamento Ácido -> Bloqueia Polimerização Hemozoína",
        "Vacúolo Digestivo",
        "Heme Livre Tóxico (FP-IX)",
        "LISE ERITROCITÁRIA DO PLASMODIUM",
        listOf("1. Trapping Ácido", "2. Bloqueia Hemozoína", "3. Heme Tóxico Mata ✓"),
        ElectricCyan, CrimsonAlert
    ),
    "artemeter" to prof(
        MechanismArchetype.PROTO_HEME_KINETOPLAST_DHFR,
        "Clivagem Endoperóxido por Fe²⁺-Heme -> Radicais Letais",
        "Fe²⁺-Heme + PfATP6",
        "Radicais Carbono•",
        "DEPURAÇÃO RÁPIDA DE P. FALCIPARUM",
        listOf("1. Ponte O-O + Fe²⁺", "2. Explosão Radicais", "3. Alquila PfATP6 ✓"),
        CrimsonAlert, AmberEnzyme
    ),
    "benznidazol" to prof(
        MechanismArchetype.PROTO_HEME_KINETOPLAST_DHFR,
        "Nitrorredutase NTR-I Cinetoplástica -> Aductos kDNA",
        "NTR-I (Cinetoplasto)",
        "Glioxal → Aducto kDNA",
        "MORTE DE TRYPANOSOMA CRUZI (CHAGAS)",
        listOf("1. Cinetoplasto NTR-I", "2. Gera Glioxal Reativo", "3. Destrói kDNA ✓"),
        AmberEnzyme, CrimsonAlert
    ),
    "pirimetamina" to prof(
        MechanismArchetype.PROTO_HEME_KINETOPLAST_DHFR,
        "Inibição 2000x da DHFR de Toxoplasma gondii",
        "DHFR Parasitária",
        "Depleção THF / dTMP",
        "BLOQUEIO DA REPLICAÇÃO DE TOXOPLASMA",
        listOf("1. Vacúolo Taquizoíto", "2. Trava DHFR 2000x", "3. Sem Síntese DNA ✓"),
        OncologyViolet, BioEmerald
    ),
    "terbinafina" to prof(
        MechanismArchetype.FUNGO_SQUALENE_EPOXIDASE,
        "Inibe Esqualeno Epoxidase -> Acúmulo Tóxico em Dermatófitos",
        "Esqualeno Epoxidase",
        "↑↑ Esqualeno Intracel.",
        "LISE FUNGICIDA DE DERMATÓFITOS",
        listOf("1. Liga Esqualeno Epox.", "2. Retém Esqualeno", "3. Ruptura Membrana ✓"),
        AmberEnzyme, CrimsonAlert
    ),
    "nirmatrelvir" to prof(
        MechanismArchetype.VIRUS_MPRO_NS5B,
        "Aduto Tioimidato Covalente em Cys145 da Protease Mpro",
        "Protease Mpro (Cys145)",
        "Ligação Covalente S-C",
        "BLOQUEIO DA CLIVAGEM DE POLIPROTEÍNAS VIRAIS",
        listOf("1. Grupo Nitrila→Mpro", "2. Aduto Cys145", "3. Sem Novos Vírions ✓"),
        ElectricCyan, BioEmerald
    ),
    "sofosbuvir" to prof(
        MechanismArchetype.VIRUS_MPRO_NS5B,
        "Trifosfato GS-461203 -> Terminação de Cadeia na NS5B HCV",
        "NS5B RdRp (HCV)",
        "GS-461203-TP",
        "PARADA DA REPLICAÇÃO & CURA DO HCV",
        listOf("1. ProTide → TP Ativo", "2. Entra na NS5B", "3. RNA HCV Terminado ✓"),
        BioEmerald, ElectricCyan
    ),
    "ivermectina" to prof(
        MechanismArchetype.HELMINTO_ION_CHANNEL_GUCL_CA,
        "Abertura Sustentada de Canais GluCl -> Influxo Cl⁻",
        "Canal GluCl (Faringe)",
        "Hiperpolarização Cl⁻",
        "PARALISIA FARÍNGEA & MORTE DE NEMATÓDEOS",
        listOf("1. Sítio GluCl Verme", "2. Influxo Maciço Cl⁻", "3. Paralisia Tônica ✓"),
        ElectricCyan, BioEmerald
    ),
    "praziquantel" to prof(
        MechanismArchetype.HELMINTO_ION_CHANNEL_GUCL_CA,
        "Abertura de Canais Ca²⁺ Tegumentares -> Espasmo & Vacúolos",
        "Canal Ca²⁺ Tegumento",
        "Influxo Súbito Ca²⁺",
        "PARALISIA ESPÁSTICA & EXPOSIÇÃO ANTIGÊNICA",
        listOf("1. Tegumento Platelm.", "2. Enxurrada Ca²⁺", "3. Espasmo & Ataque Imune ✓"),
        CrimsonAlert, AmberEnzyme
    ),

    // === HIPÓFISE, PARATIREOIDE, SUPRARRENAIS, EXÓCRINAS, BAÇO/TIMO & GÔNADAS ===
    "cabergolina" to prof(
        MechanismArchetype.PITUITARY_D2_GNRH_V2,
        "Agonismo Prolongado D2 (Gi/o) -> Supressão de Prolactina",
        "Receptor D2 (Lactotrofo)",
        "↓ AMPc / ↓ Ca²⁺",
        "SUPRESSÃO DA PROLACTINA & REGRESSÃO ADENOMA",
        listOf("1. Liga D2 Hipófise", "2. Gi Inibe AMPc", "3. Retém Prolactina ✓"),
        ElectricCyan, BioEmerald
    ),
    "desmopressina" to prof(
        MechanismArchetype.PITUITARY_D2_GNRH_V2,
        "Análogo ADH Seletivo V2 (Gs) -> Aquaporina-2 & vWF",
        "Eixo Neuro-Hipófise / V2",
        "↑ AMPc / PKA → AQP2",
        "CONCENTRAÇÃO URINÁRIA & HEMOSTASIA vWF",
        listOf("1. Repõe Eixo ADH", "2. Ativa V2 (Gs)", "3. AQP2 & vWF Ativos ✓"),
        ElectricCyan, BioEmerald
    ),
    "leuprolida" to prof(
        MechanismArchetype.PITUITARY_D2_GNRH_V2,
        "Superagonismo Contínuo GnRH -> Down-Regulation LH/FSH",
        "GnRH-R (Gonadotrofo)",
        "Endocitose GnRH-R",
        "BLOQUEIO DO EIXO HIPÓFISE-GONADAL (↓↓ LH/FSH)",
        listOf("1. Estímulo Tônico", "2. Dessensibiliza GnRH", "3. Supressão LH/FSH ✓"),
        OncologyViolet, BioEmerald
    ),
    "cinacalcete" to prof(
        MechanismArchetype.PARATHYROID_CASR_VDR,
        "Calcimimético Alostérico CaSR -> Supressão Imediata de PTH",
        "CaSR (Paratireoide)",
        "↑ Sensib. Ca²⁺ / ↓ AMPc",
        "REDUÇÃO PARALELA DE PTH & CÁLCIO SÉRICO",
        listOf("1. Sítio Alostérico CaSR", "2. Simula Hipercalcemia", "3. Bloqueia Exocitose PTH ✓"),
        AmberEnzyme, BioEmerald
    ),
    "calcitriol" to prof(
        MechanismArchetype.PARATHYROID_CASR_VDR,
        "Complexo Nuclear VDR-RXR -> Repressão Gênica de PTH",
        "VDR-RXR Nuclear",
        "Promotor VDRE PTH",
        "SUPRESSÃO GENÔMICA DO PTH & ABSORÇÃO Ca²⁺",
        listOf("1. Entra na Paratireoide", "2. Forma VDR-RXR", "3. Reprime Gene PTH ✓"),
        ElectricCyan, BioEmerald
    ),
    "fludrocortisona" to prof(
        MechanismArchetype.ADRENAL_CYP11B1_MR_ALPHA,
        "Reposição Mineralocorticoide (9α-F) no Receptor MR",
        "Eixo Adrenal / Receptor MR",
        "↑ SGK1 / ENaC / Na⁺K⁺",
        "ESTABILIZAÇÃO VOLÊMICA & ELETROLÍTICA ADRENAL",
        listOf("1. Supre Zona Glomerulosa", "2. Resiste 11β-HSD2", "3. Restaura Na⁺/PA ✓"),
        BioEmerald, AmberEnzyme
    ),
    "metirapona" to prof(
        MechanismArchetype.ADRENAL_CYP11B1_MR_ALPHA,
        "Bloqueio Mitocondrial CYP11B1 (11β-Hidroxilase) Adrenal",
        "CYP11B1 (Córtex Adrenal)",
        "11-Desoxicortisol Retido",
        "CONTROLE RÁPIDO DO HIPERCORTISOLISMO",
        listOf("1. Zona Fasciculada", "2. Trava Heme CYP11B1", "3. Queda do Cortisol ✓"),
        CrimsonAlert, AmberEnzyme
    ),
    "fentolamina" to prof(
        MechanismArchetype.ADRENAL_CYP11B1_MR_ALPHA,
        "Bloqueio Competitivo α1/α2 na Crise Adrenal (Feocromocitoma)",
        "α1/α2-AR (Catecolaminas)",
        "Desloca Adrenalina",
        "REVERSÃO DA CRISE ADRENÉRGICA & VASOSPASMO",
        listOf("1. Surto Medula Adrenal", "2. Bloqueia α1/α2-AR", "3. Perfusão Restaurada ✓"),
        CrimsonAlert, BioEmerald
    ),
    "pilocarpina" to prof(
        MechanismArchetype.EXOCRINE_M3_CFTR_ZYMOGEN,
        "Agonista Muscarínico M3 (Gq) -> AQP5 & Cl⁻ Salivar/Lacrimal",
        "Receptor M3 Exócrino",
        "↑ Ca²⁺ → AQP5 / TMEM16A",
        "SECREÇÃO SALIVAR, LACRIMAL & SUDORÍPARA",
        listOf("1. Acopla M3 Acinar", "2. IP3 / ↑ Ca²⁺ Citosol", "3. Fluxo Exócrino Ativo ✓"),
        BioEmerald, ElectricCyan
    ),
    "ivacaftor" to prof(
        MechanismArchetype.EXOCRINE_M3_CFTR_ZYMOGEN,
        "Potenciador Direto do Poro CFTR Mutado (Cl⁻/HCO₃⁻)",
        "Canal Apical CFTR",
        "Estabiliza Poro Aberto",
        "FLUIDIFICAÇÃO DE MUCO & NORMALIZAÇÃO DO SUOR",
        listOf("1. Ducto Exócrino", "2. Abre Poro CFTR", "3. Fluxo Cl⁻/HCO₃⁻ ✓"),
        ElectricCyan, BioEmerald
    ),
    "pancrelipase" to prof(
        MechanismArchetype.EXOCRINE_M3_CFTR_ZYMOGEN,
        "Reposição dos Grânulos de Zimogênio (Lipase/Amilase/Protease)",
        "Enzimas Ácinos Exócrinos",
        "Hidrólise Duodenal pH>5,5",
        "DIGESTÃO EXÓCRINA & FIM DA ESTEATORREIA",
        listOf("1. Microesfera Entérica", "2. Libera no Duodeno", "3. Hidrólise Nutrientes ✓"),
        AmberEnzyme, BioEmerald
    ),
    "fostamatinibe" to prof(
        MechanismArchetype.SPLEEN_SYK_CALCINEURIN,
        "Metabólito R406 Inibe Quinase SYK (FcγR) no Baço",
        "Quinase SYK (Macrófago)",
        "Desliga Fagocitose FcγR",
        "PLAQUETAS POUPADAS DA DESTRUIÇÃO ESPLÊNICA",
        listOf("1. Ativação→R406", "2. Bloqueia SYK Esplênica", "3. Plaquetas Sobem ✓"),
        OncologyViolet, BioEmerald
    ),
    "tacrolimo" to prof(
        MechanismArchetype.SPLEEN_SYK_CALCINEURIN,
        "Complexo FKBP12 -> Inibe Calcineurina em Timócitos/T",
        "FKBP12 + Calcineurina",
        "Retém NFAT Fora Núcleo",
        "BLOQUEIO SELETIVO DE IL-2 & TOLERÂNCIA IMUNE",
        listOf("1. Liga FKBP12 Timócito", "2. Trava Calcineurina", "3. Silencia Gene IL-2 ✓"),
        ElectricCyan, BioEmerald
    ),
    "anastrozol" to prof(
        MechanismArchetype.GONADAL_AROMATASE_CYP17_ER,
        "Coordenação Triazol ao Heme da Aromatase (CYP19A1)",
        "Aromatase CYP19A1",
        "Bloqueia E1 / E2 (>97%)",
        "DEPLEÇÃO ESTROGÊNICA EM TUMORES RE+",
        listOf("1. Célula Granulosa/Estroma", "2. Trava Heme CYP19A1", "3. Estradiol Zera ✓"),
        OncologyViolet, BioEmerald
    ),
    "abiraterona" to prof(
        MechanismArchetype.GONADAL_AROMATASE_CYP17_ER,
        "Inibição Seletiva CYP17A1 (17α-OH & C17,20-Liase)",
        "CYP17A1 (Leydig/Adrenal)",
        "Sem DHEA / Testosterona",
        "BLOQUEIO TOTAL DA SÍNTESE ANDROGÊNICA",
        listOf("1. Libera Abiraterona", "2. Trava Dupla CYP17A1", "3. Testosterona Zero ✓"),
        AmberEnzyme, CrimsonAlert
    ),
    "tamoxifeno" to prof(
        MechanismArchetype.GONADAL_AROMATASE_CYP17_ER,
        "Bioativação CYP2D6→Endoxifeno -> Dobra Inibitória H12 ERα",
        "ERα Nuclear (Hélice H12)",
        "Endoxifeno + NCoR",
        "ANTAGONISMO SELETIVO DO RECEPTOR DE ESTROGÊNIO",
        listOf("1. CYP2D6 → Endoxifeno", "2. Desloca Hélice H12", "3. Silencia Proliferação ✓"),
        ElectricCyan, OncologyViolet
    )
)

