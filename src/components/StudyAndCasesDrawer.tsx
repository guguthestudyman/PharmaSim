import React, { useEffect, useMemo, useState } from 'react';
import {
  Activity,
  BookOpen,
  CheckCircle2,
  ClipboardCheck,
  PlayCircle,
  Save,
  Star,
  Trash2,
  X,
} from 'lucide-react';
import { usePharma } from '../context/PharmaContext';
import type { StudyMasteryStatus } from '../types/pharma';

interface ClinicalCaseSpec {
  id: string;
  title: string;
  specialty: string;
  drugId: string;
  vignette: string;
  question: string;
  options: string[];
  correctIndex: number;
  rationale: string;
}

const CLINICAL_CASES: ClinicalCaseSpec[] = [
  {
    id: 'case_tb_mdr_pretomanid',
    title: 'Caso 1 · Tuberculose MDR (Esquema BPaL)',
    specialty: 'Infectologia / Pneumologia',
    drugId: 'pretomanid',
    vignette:
      'Paciente de 34 anos com tuberculose pulmonar multirresistente (MDR-TB) inicia esquema BPaL (Bedaquilina + Pretomanid + Linezolida).',
    question:
      'Qual é o duplo mecanismo exclusivo do Pretomanid tanto em bacilos replicantes quanto em hipóxicos latentes?',
    options: [
      'Bloqueia rpoB e induz CYP3A4 no macrófago',
      'Ativação via Ddn (F420H₂) inibindo ácidos micólicos e liberando NO• anaeróbio',
      'Acilação irreversível das PBPs com lise osmótica de parede Gram-positiva',
      'Inibição reversível da subunidade 30S impedindo ligação do aa-tRNA',
    ],
    correctIndex: 1,
    rationale:
      'O Pretomanid é bioativado pela nitrorredutase micobacteriana Ddn dependente de F420H₂: em aerobiose bloqueia a síntese de ácidos micólicos e em hipóxia libera óxido nítrico (NO•), colapsando bacilos dormentes.',
  },
  {
    id: 'case_paracetamol_nac',
    title: 'Caso 2 · Intoxicação Aguda por Paracetamol',
    specialty: 'Emergência / Toxicologia',
    drugId: 'nac',
    vignette:
      'Jovem de 22 anos admitida 6 horas após ingestão intencional de 18 g de paracetamol. TGO em elevação e nível sérico acima da linha de tratamento no nomograma de Rumack-Matthew.',
    question:
      'Qual o papel bioquímico preciso da N-acetilcisteína (NAC) no hepatócito?',
    options: [
      'Inibe competitivamente a enzima álcool desidrogenase (ADH)',
      'Fornece L-cisteína para regenerar Glutationa (GSH) e neutralizar o metabólito NAPQI',
      'Desloca diretamente o paracetamol das proteínas plasmáticas renais',
      'Induz glucuronidação UGT1A1 imediata sem alterar reservas celulares',
    ],
    correctIndex: 1,
    rationale:
      'Quando UGT e sulfotransferases saturam, o CYP2E1 converte o paracetamol em NAPQI eletrofílico. A NAC doa grupos sulfidrila (via L-cisteína) para ressintetizar GSH e conjugar o NAPQI em ácido mercaptúrico atóxico.',
  },
  {
    id: 'case_cyp_rifampicina_varfarina',
    title: 'Caso 3 · Politerapia & Indução CYP450',
    specialty: 'Clínica Médica',
    drugId: 'rifampicina',
    vignette:
      'Paciente anticoagulado com varfarina (INR estável em 2,5) inicia Rifampicina por infecção osteoarticular associada a prótese. Após 10 dias, o INR cai para 1,3.',
    question:
      'Qual mecanismo explica a perda abrupta do efeito anticoagulante da varfarina?',
    options: [
      'Inibição de CYP2C9 elevando a fração livre plasmática da S-varfarina',
      'Ativação de receptor nuclear PXR com forte indução transcricional de CYP2C9/CYP3A4',
      'Quelação intestinal irreversível impedindo absorção oral da varfarina',
      'Compensação renal por bloqueio de SGLT2 proximal',
    ],
    correctIndex: 1,
    rationale:
      'A Rifampicina é um potente indutor de CYP2C9, CYP3A4 e P-gp via PXR, acelerando a depuração da S-varfarina (substrato CYP2C9) e exigindo vigilância rigorosa do INR ao iniciar ou suspender o esquema.',
  },
  {
    id: 'case_dapa_ic_nefro',
    title: 'Caso 4 · Nefroproteção & Insuficiência Cardíaca',
    specialty: 'Cardiologia / Nefrologia',
    drugId: 'dapagliflozina',
    vignette:
      'Paciente de 64 anos com ICFEr e doença renal crônica estágio 3a (TFGe 48 mL/min/1,73m²) recebe dapagliflozina 10 mg/dia.',
    question:
      'Como o bloqueio de SGLT2 no túbulo proximal reduz a pressão intraglomerular a longo prazo?',
    options: [
      'Aumenta aporte de Na⁺ e glicose à mácula densa, restaurando o feedback tubuloglomerular',
      'Inibe diretamente os canais ENaC no ducto coletor induzindo retenção de K⁺',
      'Bloqueia receptores AT1R na arteríola eferente com vasodilatação seletiva',
      'Causa fosfolipidose lisossomal mediada por megalina',
    ],
    correctIndex: 0,
    rationale:
      'A inibição de SGLT2 em S1/S2 aumenta o NaCl que chega à mácula densa; a sinalização por adenosina promove vasoconstrição da arteríola aferente, normalizando a hiperfiltração glomerular.',
  },
  {
    id: 'case_status_epilepticus_gaba',
    title: 'Caso 5 · Estado de Mal Epiléptico',
    specialty: 'Neurologia / Emergência',
    drugId: 'diazepam',
    vignette:
      'Paciente em crise tônico-clônica generalizada contínua há 7 minutos recebe Diazepam EV em bolus com rápida passagem pela BHE.',
    question:
      'Qual alteração biofísica o Diazepam promove no receptor GABA-A pós-sináptico?',
    options: [
      'Aumenta a duração média de abertura do canal sem necessidade de GABA',
      'Aumenta a frequência de abertura do canal de Cl⁻ na presença de GABA endógeno (sítio α/γ2)',
      'Bloqueia o poro aberto do canal NMDA dependente de voltagem',
      'Inibe a acetilcolinesterase elevando ACh na fenda cortical',
    ],
    correctIndex: 1,
    rationale:
      'Benzodiazepínicos atuam como moduladores alostéricos positivos (PAM) na interface α/γ2 do GABA-A, elevando a frequência de abertura do canal de Cl⁻ e hiperpolarizando o neurônio (diferente dos barbitúricos, que aumentam a duração).',
  },
  {
    id: 'case_sepsis_pseudomonas',
    title: 'Caso 6 · Pneumonia Hospitalar por Pseudomonas',
    specialty: 'Terapia Intensiva',
    drugId: 'piperacilina_tazobactam',
    vignette:
      'Paciente em ventilação mecânica desenvolve PAV por Pseudomonas aeruginosa. Optou-se por Piperacilina-Tazobactam em infusão estendida.',
    question:
      'Qual vantagem farmacodinâmica justifica a associação de Tazobactam + infusão estendida (T > CIM)?',
    options: [
      'Tazobactam inibe β-lactamases permitindo que a piperacilina acile PBP3 por maior tempo acima da CIM',
      'Tazobactam bloqueia bombas de efluxo MexAB por ligação covalente ao DNA bacteriano',
      'Piperacilina liga-se à subunidade ribossômica 50S com efeito pós-antibiótico de 24h',
      'O composto atua exclusivamente por quelação de íons Mg²⁺ externos',
    ],
    correctIndex: 0,
    rationale:
      'β-lactâmicos exibem atividade tempo-dependente (fT > CIM). O Tazobactam protege a ureidopenicilina contra β-lactamases para manter a acilação de PBP3 e septação bacteriana.',
  },
];

const MASTERY_LABELS: { id: StudyMasteryStatus; label: string; colorClass: string }[] = [
  { id: 'REVISAR', label: 'Revisar', colorClass: 'border-amber-500/40 bg-amber-500/15 text-amber-500' },
  { id: 'EM_ESTUDO', label: 'Em Estudo', colorClass: 'border-cyan-500/40 bg-cyan-500/15 text-[var(--cyan-accent)]' },
  { id: 'DOMINADO', label: 'Dominado ✓', colorClass: 'border-emerald-500/40 bg-emerald-500/15 text-emerald-500' },
];

export const StudyAndCasesDrawer: React.FC = () => {
  const {
    showStudyDrawer,
    studyDrawerTab,
    openStudyDrawer,
    closeStudyDrawer,
    selectedDrug,
    allDrugs,
    selectDrug,
    setActiveTab,
    favoritesMap,
    toggleFavorite,
    notesMap,
    saveDrugNote,
    savedSimulations,
    loadSavedSimulation,
    deleteSavedSimulation,
    completedCaseIds,
    markCaseCompleted,
    authUser,
    openAuthModal,
  } = usePharma();

  const currentNote = selectedDrug ? notesMap[selectedDrug.id] : undefined;
  const [noteContent, setNoteContent] = useState(currentNote?.content || '');
  const [clinicalPearls, setClinicalPearls] = useState(currentNote?.clinicalPearls || '');
  const [mastery, setMastery] = useState<StudyMasteryStatus>(currentNote?.studyMastery || 'EM_ESTUDO');

  const [activeCaseIdx, setActiveCaseIdx] = useState(0);
  const [selectedAnswers, setSelectedAnswers] = useState<Record<string, number>>({});

  useEffect(() => {
    if (!selectedDrug) return;
    const existing = notesMap[selectedDrug.id];
    setNoteContent(existing?.content || '');
    setClinicalPearls(existing?.clinicalPearls || '');
    setMastery(existing?.studyMastery || 'EM_ESTUDO');
  }, [selectedDrug, notesMap]);

  const favoriteDrugs = useMemo(
    () => allDrugs.filter((d) => Boolean(favoritesMap[d.id])),
    [allDrugs, favoritesMap]
  );

  const notedDrugs = useMemo(
    () => allDrugs.filter((d) => Boolean(notesMap[d.id])),
    [allDrugs, notesMap]
  );

  if (!showStudyDrawer) return null;

  const activeCase = CLINICAL_CASES[activeCaseIdx] ?? CLINICAL_CASES[0];
  const chosenOpt = selectedAnswers[activeCase.id];
  const isAnswered = chosenOpt !== undefined;
  const isCorrect = chosenOpt === activeCase.correctIndex;

  return (
    <div className="fixed inset-0 z-50 flex justify-end bg-black/60 backdrop-blur-xs">
      <div className="flex h-full w-full max-w-xl flex-col border-l border-[var(--border-subtle)] bg-[var(--bg-surface)] shadow-2xl">
        {/* Header */}
        <div className="flex items-center justify-between border-b border-[var(--border-subtle)] px-5 py-3.5">
          <div className="flex items-center gap-2">
            <BookOpen className="h-5 w-5 text-[var(--cyan-accent)]" />
            <div>
              <h2 className="font-display text-base font-bold text-[var(--text-primary)]">
                Estudo Clínico & Favoritos
              </h2>
              <p className="text-[11px] text-[var(--text-muted)]">
                {authUser?.emailVerified
                  ? 'Sincronizado na sua conta privada Firestore'
                  : 'Modo local · Entre na sua conta para sincronizar na nuvem'}
              </p>
            </div>
          </div>
          <div className="flex items-center gap-1.5">
            {!authUser?.emailVerified && (
              <button
                type="button"
                onClick={openAuthModal}
                className="rounded-lg border border-cyan-500/40 bg-cyan-500/15 px-2.5 py-1 text-[11px] font-bold text-[var(--cyan-accent)]"
              >
                Conectar Nuvem
              </button>
            )}
            <button
              type="button"
              onClick={closeStudyDrawer}
              className="rounded-lg p-1.5 text-[var(--text-muted)] hover:bg-[var(--bg-surface-2)]"
              aria-label="Fechar painel de estudo"
            >
              <X className="h-4 w-4" />
            </button>
          </div>
        </div>

        {/* Tab Bar */}
        <div className="grid grid-cols-3 gap-1 border-b border-[var(--border-subtle)] bg-[var(--bg-void)] p-1.5">
          <button
            type="button"
            onClick={() => openStudyDrawer('notes')}
            className={`flex items-center justify-center gap-1.5 rounded-lg py-1.5 text-xs font-bold transition ${
              studyDrawerTab === 'notes'
                ? 'bg-[var(--bg-surface)] text-[var(--cyan-accent)] shadow-sm'
                : 'text-[var(--text-muted)]'
            }`}
          >
            <Star className="h-3.5 w-3.5" />
            <span>Notas & Fav. ({favoriteDrugs.length})</span>
          </button>
          <button
            type="button"
            onClick={() => openStudyDrawer('cases')}
            className={`flex items-center justify-center gap-1.5 rounded-lg py-1.5 text-xs font-bold transition ${
              studyDrawerTab === 'cases'
                ? 'bg-[var(--bg-surface)] text-emerald-500 shadow-sm'
                : 'text-[var(--text-muted)]'
            }`}
          >
            <ClipboardCheck className="h-3.5 w-3.5" />
            <span>
              Casos ({completedCaseIds.length}/{CLINICAL_CASES.length})
            </span>
          </button>
          <button
            type="button"
            onClick={() => openStudyDrawer('simulations')}
            className={`flex items-center justify-center gap-1.5 rounded-lg py-1.5 text-xs font-bold transition ${
              studyDrawerTab === 'simulations'
                ? 'bg-[var(--bg-surface)] text-amber-500 shadow-sm'
                : 'text-[var(--text-muted)]'
            }`}
          >
            <Activity className="h-3.5 w-3.5" />
            <span>Simulações ({savedSimulations.length})</span>
          </button>
        </div>

        {/* Body */}
        <div className="flex-1 space-y-4 overflow-y-auto px-5 py-4 text-xs">
          {studyDrawerTab === 'notes' && (
            <>
              {selectedDrug && (
                <div className="space-y-3 rounded-2xl border border-[var(--border-subtle)] bg-[var(--bg-surface-2)] p-4">
                  <div className="flex items-start justify-between gap-2">
                    <div>
                      <span className="text-[11px] font-bold uppercase tracking-wide text-[var(--cyan-accent)]">
                        Fármaco Selecionado
                      </span>
                      <h3 className="font-display text-sm font-bold text-[var(--text-primary)]">
                        {selectedDrug.name} · {selectedDrug.drugBankId}
                      </h3>
                    </div>
                    <button
                      type="button"
                      onClick={() => void toggleFavorite(selectedDrug)}
                      className={`inline-flex items-center gap-1 rounded-lg border px-2.5 py-1 text-[11px] font-bold transition ${
                        favoritesMap[selectedDrug.id]
                          ? 'border-amber-400 bg-amber-500/20 text-amber-500'
                          : 'border-[var(--border-subtle)] bg-[var(--bg-surface)] text-[var(--text-muted)]'
                      }`}
                    >
                      <Star
                        className={`h-3.5 w-3.5 ${
                          favoritesMap[selectedDrug.id] ? 'fill-current' : ''
                        }`}
                      />
                      <span>{favoritesMap[selectedDrug.id] ? 'Favorito' : 'Favoritar'}</span>
                    </button>
                  </div>

                  {/* Mastery Selector */}
                  <div className="flex flex-wrap gap-1.5">
                    {MASTERY_LABELS.map((m) => (
                      <button
                        key={m.id}
                        type="button"
                        onClick={() => setMastery(m.id)}
                        className={`rounded-lg border px-2.5 py-1 text-[11px] font-bold transition ${
                          mastery === m.id
                            ? m.colorClass
                            : 'border-[var(--border-subtle)] bg-[var(--bg-void)] text-[var(--text-muted)]'
                        }`}
                      >
                        {m.label}
                      </button>
                    ))}
                  </div>

                  <div className="space-y-1.5">
                    <label className="block text-[11px] font-semibold text-[var(--text-muted)]">
                      Anotações de Aula / Plantão / Residência
                    </label>
                    <textarea
                      rows={4}
                      value={noteContent}
                      onChange={(e) => setNoteContent(e.target.value)}
                      placeholder="Resuma dose clínica, ajustes na DRC/hepatopatia e diferenciais..."
                      className="w-full rounded-xl border border-[var(--border-subtle)] bg-[var(--bg-void)] p-2.5 text-xs text-[var(--text-primary)] focus:border-[var(--cyan-accent)] focus:outline-none"
                    />
                  </div>

                  <div className="space-y-1.5">
                    <label className="block text-[11px] font-semibold text-[var(--text-muted)]">
                      Pérolas Clínicas / Pegadinhas de Prova
                    </label>
                    <input
                      type="text"
                      value={clinicalPearls}
                      onChange={(e) => setClinicalPearls(e.target.value)}
                      placeholder="Ex: Exige monitorização de QTc e interação CYP3A4..."
                      className="w-full rounded-xl border border-[var(--border-subtle)] bg-[var(--bg-void)] px-2.5 py-2 text-xs text-[var(--text-primary)] focus:border-[var(--cyan-accent)] focus:outline-none"
                    />
                  </div>

                  <button
                    type="button"
                    onClick={() =>
                      void saveDrugNote(selectedDrug, noteContent, clinicalPearls, mastery)
                    }
                    className="inline-flex w-full items-center justify-center gap-1.5 rounded-xl bg-[var(--cyan-accent)] py-2 text-xs font-bold text-[#07111C] transition hover:brightness-110"
                  >
                    <Save className="h-3.5 w-3.5" />
                    <span>Salvar Anotação de {selectedDrug.name}</span>
                  </button>
                </div>
              )}

              {/* Favorites List */}
              <div className="space-y-2">
                <h4 className="font-display text-xs font-bold uppercase tracking-wide text-[var(--text-muted)]">
                  Fármacos Favoritos ({favoriteDrugs.length})
                </h4>
                {favoriteDrugs.length === 0 ? (
                  <p className="rounded-xl border border-[var(--border-subtle)] bg-[var(--bg-void)] p-3 text-[var(--text-muted)]">
                    Toque no ícone de estrela em qualquer fármaco para fixá-lo na sua lista de
                    revisão rápida.
                  </p>
                ) : (
                  <div className="space-y-1.5">
                    {favoriteDrugs.map((d) => (
                      <div
                        key={d.id}
                        className="flex items-center justify-between gap-2 rounded-xl border border-[var(--border-subtle)] bg-[var(--bg-void)] px-3 py-2"
                      >
                        <button
                          type="button"
                          onClick={() => {
                            selectDrug(d);
                            setActiveTab('simulator');
                            closeStudyDrawer();
                          }}
                          className="min-w-0 flex-1 text-left"
                        >
                          <p className="truncate font-bold text-[var(--cyan-accent)]">{d.name}</p>
                          <p className="truncate text-[11px] text-[var(--text-muted)]">
                            {d.drugClass} · {d.drugBankId}
                          </p>
                        </button>
                        <button
                          type="button"
                          onClick={() => void toggleFavorite(d)}
                          className="p-1 text-amber-500"
                          title="Remover favorito"
                        >
                          <Star className="h-4 w-4 fill-current" />
                        </button>
                      </div>
                    ))}
                  </div>
                )}
              </div>

              {/* Noted Drugs Summary */}
              {notedDrugs.length > 0 && (
                <div className="space-y-2">
                  <h4 className="font-display text-xs font-bold uppercase tracking-wide text-[var(--text-muted)]">
                    Fármacos com Anotações ({notedDrugs.length})
                  </h4>
                  <div className="space-y-1.5">
                    {notedDrugs.map((d) => {
                      const n = notesMap[d.id];
                      return (
                        <button
                          key={d.id}
                          type="button"
                          onClick={() => selectDrug(d)}
                          className="flex w-full items-center justify-between gap-2 rounded-xl border border-[var(--border-subtle)] bg-[var(--bg-void)] px-3 py-2 text-left hover:border-[var(--cyan-accent)]"
                        >
                          <div className="min-w-0">
                            <p className="truncate font-semibold text-[var(--text-primary)]">
                              {d.name}
                            </p>
                            <p className="truncate text-[11px] text-[var(--text-muted)]">
                              {n.clinicalPearls || n.content || 'Anotação salva'}
                            </p>
                          </div>
                          <span className="shrink-0 text-[10px] font-bold text-[var(--cyan-accent)]">
                            {n.studyMastery.replace('_', ' ')}
                          </span>
                        </button>
                      );
                    })}
                  </div>
                </div>
              )}
            </>
          )}

          {studyDrawerTab === 'cases' && (
            <div className="space-y-3">
              {/* Case Selector Chips */}
              <div className="flex gap-1.5 overflow-x-auto pb-1">
                {CLINICAL_CASES.map((c, idx) => {
                  const done = completedCaseIds.includes(c.id);
                  return (
                    <button
                      key={c.id}
                      type="button"
                      onClick={() => setActiveCaseIdx(idx)}
                      className={`shrink-0 rounded-lg border px-2.5 py-1 text-[11px] font-bold transition ${
                        idx === activeCaseIdx
                          ? 'border-[var(--cyan-accent)] bg-cyan-500/20 text-[var(--cyan-accent)]'
                          : done
                            ? 'border-emerald-500/40 bg-emerald-500/10 text-emerald-500'
                            : 'border-[var(--border-subtle)] bg-[var(--bg-void)] text-[var(--text-muted)]'
                      }`}
                    >
                      Caso {idx + 1} {done ? '✓' : ''}
                    </button>
                  );
                })}
              </div>

              {/* Active Case Card */}
              <div className="space-y-3 rounded-2xl border border-[var(--border-subtle)] bg-[var(--bg-surface-2)] p-4">
                <div>
                  <span className="text-[11px] font-bold uppercase tracking-wide text-emerald-500">
                    {activeCase.specialty}
                  </span>
                  <h3 className="font-display mt-0.5 text-sm font-bold text-[var(--text-primary)]">
                    {activeCase.title}
                  </h3>
                </div>

                <p className="leading-relaxed text-[var(--text-primary)]">{activeCase.vignette}</p>

                <div className="rounded-xl border border-[var(--border-subtle)] bg-[var(--bg-void)] p-3 font-semibold text-[var(--cyan-accent)]">
                  {activeCase.question}
                </div>

                <div className="space-y-2">
                  {activeCase.options.map((opt, idx) => {
                    const picked = chosenOpt === idx;
                    const right = idx === activeCase.correctIndex;
                    let cls =
                      'border-[var(--border-subtle)] bg-[var(--bg-surface)] text-[var(--text-primary)] hover:border-[var(--cyan-accent)]';
                    if (isAnswered) {
                      if (right) {
                        cls = 'border-emerald-500 bg-emerald-500/15 text-emerald-500 font-semibold';
                      } else if (picked && !right) {
                        cls = 'border-red-500 bg-red-500/15 text-red-500';
                      }
                    }
                    return (
                      <button
                        key={idx}
                        type="button"
                        onClick={() => {
                          setSelectedAnswers((prev) => ({ ...prev, [activeCase.id]: idx }));
                          if (idx === activeCase.correctIndex) {
                            void markCaseCompleted(activeCase.id);
                          }
                        }}
                        className={`w-full rounded-xl border p-2.5 text-left text-xs transition ${cls}`}
                      >
                        <span className="font-mono-code mr-2 font-bold">
                          {String.fromCharCode(65 + idx)})
                        </span>
                        {opt}
                      </button>
                    );
                  })}
                </div>

                {isAnswered && (
                  <div
                    className={`space-y-2 rounded-xl border p-3 ${
                      isCorrect
                        ? 'border-emerald-500/45 bg-emerald-500/10'
                        : 'border-amber-500/45 bg-amber-500/10'
                    }`}
                  >
                    <div className="flex items-center gap-1.5 font-bold">
                      <CheckCircle2
                        className={`h-4 w-4 ${isCorrect ? 'text-emerald-500' : 'text-amber-500'}`}
                      />
                      <span className={isCorrect ? 'text-emerald-500' : 'text-amber-500'}>
                        {isCorrect ? 'Raciocínio Correto!' : 'Comentário do Preceptor:'}
                      </span>
                    </div>
                    <p className="leading-relaxed text-[var(--text-primary)]">
                      {activeCase.rationale}
                    </p>
                  </div>
                )}

                <button
                  type="button"
                  onClick={() => {
                    const drug = allDrugs.find((d) => d.id === activeCase.drugId);
                    if (drug) {
                      selectDrug(drug);
                      setActiveTab('cells');
                      closeStudyDrawer();
                    }
                  }}
                  className="inline-flex w-full items-center justify-center gap-1.5 rounded-xl border border-cyan-500/40 bg-cyan-500/15 py-2 text-xs font-bold text-[var(--cyan-accent)] hover:bg-cyan-500/25"
                >
                  <PlayCircle className="h-4 w-4" />
                  <span>Simular Fármaco do Caso em Células Alvo</span>
                </button>
              </div>
            </div>
          )}

          {studyDrawerTab === 'simulations' && (
            <div className="space-y-2.5">
              <p className="text-[var(--text-muted)]">
                Salve cenários PK (dose única, múltiplas doses e co-administração) na aba{' '}
                <strong>Corpo PK</strong> para reabrir instantaneamente em revisões ou discussões
                clínicas.
              </p>

              {savedSimulations.length === 0 ? (
                <div className="rounded-xl border border-[var(--border-subtle)] bg-[var(--bg-void)] p-4 text-[var(--text-muted)]">
                  Nenhuma simulação salva ainda. Use o botão <strong>Salvar Simulação</strong> no
                  Simulador PK para registrar seu primeiro cenário.
                </div>
              ) : (
                <div className="space-y-2">
                  {savedSimulations.map((sim) => (
                    <div
                      key={sim.simId}
                      className="space-y-1.5 rounded-xl border border-[var(--border-subtle)] bg-[var(--bg-surface-2)] p-3"
                    >
                      <div className="flex items-start justify-between gap-2">
                        <div>
                          <p className="font-display text-sm font-bold text-[var(--cyan-accent)]">
                            {sim.title}
                          </p>
                          <p className="font-mono-code text-[11px] text-[var(--text-muted)]">
                            {sim.drugName} · Dose {sim.doseFactor.toFixed(1)}x ·{' '}
                            {sim.multiDose ? `Múltipla q${sim.intervalHours}h` : 'Dose Única'}
                          </p>
                        </div>
                        <button
                          type="button"
                          onClick={() => void deleteSavedSimulation(sim.simId)}
                          className="rounded-lg p-1 text-red-400 hover:bg-red-500/15"
                          title="Excluir simulação"
                        >
                          <Trash2 className="h-4 w-4" />
                        </button>
                      </div>
                      {sim.clinicalNote && (
                        <p className="text-[11px] text-[var(--text-primary)]">{sim.clinicalNote}</p>
                      )}
                      <button
                        type="button"
                        onClick={() => loadSavedSimulation(sim)}
                        className="inline-flex items-center gap-1.5 rounded-lg bg-[var(--cyan-accent)] px-3 py-1.5 text-[11px] font-bold text-[#07111C]"
                      >
                        <PlayCircle className="h-3.5 w-3.5" />
                        <span>Carregar no Corpo PK</span>
                      </button>
                    </div>
                  ))}
                </div>
              )}
            </div>
          )}
        </div>
      </div>
    </div>
  );
};
