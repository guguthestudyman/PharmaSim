import React, { useEffect, useRef, useState } from 'react';
import {
  AlertCircle,
  CheckCircle2,
  ClipboardEdit,
  ExternalLink,
  Loader2,
  Mic,
  Sparkles,
  X,
} from 'lucide-react';
import { usePharma, type ManualDrugInput } from '../context/PharmaContext';
import {
  ANTIMICROBIAL_SUBTYPES,
  TARGET_CELL_TYPES,
  THERAPEUTIC_AREAS,
  VIRTUAL_ORGANS,
  resolveCellSteps,
  resolveCellType,
  type AntimicrobialSubtypeId,
  type TargetCellTypeId,
  type TherapeuticAreaId,
  type VirtualOrganId,
} from '../types/pharma';
import { cleanSpokenDrugQuery, startPortugueseVoiceRecognition } from '../utils/voiceHelper';

const SUGGESTED_DRUGBANK_QUERIES = [
  'Bedaquilina (DB08903)',
  'Linezolida (DB00601)',
  'Vancomicina (DB00512)',
  'Rivaroxabana (DB06228)',
  'Voriconazol (DB00582)',
];

const INITIAL_MANUAL_FORM: ManualDrugInput = {
  name: '',
  drugBankId: '',
  molecularFormula: '',
  drugClass: '',
  therapeuticArea: 'OUTROS_CLINICOS',
  antimicrobialSubtype: 'NONE',
  primaryOrgan: 'CORACAO',
  targetCellType: 'CARDIOMIOCITO',
  route: 'VO',
  bioavailabilityPercent: 80,
  tmaxHours: 2,
  halfLifeHours: 8,
  vdLiters: 55,
  proteinBindingPercent: 75,
  clearanceRoute: 'Hepática / Renal',
  molecularTarget: '',
  mechanismOfAction: '',
  chemicalReaction: '',
  cellularEffect: '',
  cellStep1: '',
  cellStep2: '',
  cellStep3: '',
  phase1Pathway: 'Oxidação CYP3A4 / CYP2D6',
  phase1Reaction: 'Fármaco + O₂ + NADPH → Metabólito hidroxilado',
  phase2Pathway: 'Glicuronidação (UGT1A1)',
  phase2Reaction: 'Metabólito + UDPGA → Glicuronídeo polar',
  cypRole: 'Substrato CYP3A4',
  activeMetabolites: 'Metabólitos polares inativos',
  biliaryRenalSplit: '60% Renal / 40% Biliar',
  clinicalIndications: '',
  interactionsAndToxicity: '',
};

export const AddDrugAiDialog: React.FC = () => {
  const {
    showAiDialog,
    aiPrefillQuery,
    aiUiState,
    closeAiDialog,
    addDrugWithAi,
    addManualDrug,
    setActiveTab,
  } = usePharma();

  const [tab, setTab] = useState<'ai' | 'manual'>('ai');
  const [query, setQuery] = useState(aiPrefillQuery);
  const [isListening, setIsListening] = useState(false);
  const [voiceError, setVoiceError] = useState<string | null>(null);
  const stopVoiceRef = useRef<(() => void) | null>(null);

  const [manualForm, setManualForm] = useState<ManualDrugInput>(INITIAL_MANUAL_FORM);
  const [generateAiAnim, setGenerateAiAnim] = useState(true);
  const [manualSaving, setManualSaving] = useState(false);
  const [manualError, setManualError] = useState<string | null>(null);

  useEffect(() => {
    if (aiPrefillQuery) {
      setQuery(aiPrefillQuery);
      setTab('ai');
    }
  }, [aiPrefillQuery]);

  useEffect(() => {
    if (!showAiDialog) {
      stopVoiceRef.current?.();
      stopVoiceRef.current = null;
      setIsListening(false);
      setVoiceError(null);
      setManualError(null);
    }
  }, [showAiDialog]);

  if (!showAiDialog) return null;

  const isLoading =
    aiUiState.status === 'LOOKING_UP_DRUGBANK' ||
    aiUiState.status === 'STREAMING_AI' ||
    manualSaving;

  const handleToggleVoice = () => {
    if (isListening) {
      stopVoiceRef.current?.();
      stopVoiceRef.current = null;
      setIsListening(false);
      return;
    }
    setVoiceError(null);
    setIsListening(true);
    stopVoiceRef.current = startPortugueseVoiceRecognition(
      (cleaned) => {
        setQuery(cleanSpokenDrugQuery(cleaned) || cleaned);
      },
      (err) => {
        setVoiceError(err);
      },
      () => {
        setIsListening(false);
        stopVoiceRef.current = null;
      }
    );
  };

  const handleManualSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!manualForm.name.trim() || !manualForm.molecularTarget.trim()) {
      setManualError('Informe pelo menos o nome do fármaco e o alvo molecular específico.');
      return;
    }
    setManualError(null);
    setManualSaving(true);
    try {
      await addManualDrug(manualForm, generateAiAnim);
      setManualForm(INITIAL_MANUAL_FORM);
      closeAiDialog();
      setActiveTab('cells');
    } catch (err) {
      setManualError(err instanceof Error ? err.message : 'Erro ao salvar fármaco manual.');
    } finally {
      setManualSaving(false);
    }
  };

  const drugBankSearchUrl = query.trim()
    ? `https://go.drugbank.com/unearth/q?query=${encodeURIComponent(query.trim())}`
    : 'https://go.drugbank.com';

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/75 p-4 backdrop-blur-sm">
      <div className="flex max-h-[92vh] w-full max-w-2xl flex-col overflow-hidden rounded-2xl border border-[var(--border-subtle)] bg-[var(--bg-surface)] shadow-2xl">
        {/* Header */}
        <div className="flex items-center justify-between border-b border-[var(--border-subtle)] px-5 py-3.5">
          <div className="flex items-center gap-2">
            {tab === 'ai' ? (
              <Sparkles className="h-5 w-5 text-[var(--cyan-accent)]" />
            ) : (
              <ClipboardEdit className="h-5 w-5 text-emerald-400" />
            )}
            <h2 className="font-display text-base font-bold text-[var(--text-primary)] sm:text-lg">
              {tab === 'ai' ? 'Adicionar via DrugBank + IA' : 'Cadastro Manual de Fármaco'}
            </h2>
          </div>
          <button
            type="button"
            disabled={isLoading}
            onClick={closeAiDialog}
            className="rounded-lg p-1.5 text-[var(--text-muted)] transition hover:bg-[var(--bg-surface-2)] disabled:opacity-40"
            aria-label="Fechar diálogo"
          >
            <X className="h-5 w-5" />
          </button>
        </div>

        {/* Mode Switcher */}
        <div className="border-b border-[var(--border-subtle)] bg-[var(--bg-void)] px-5 py-2">
          <div className="grid grid-cols-2 gap-1.5 rounded-xl border border-[var(--border-subtle)] bg-[var(--bg-surface-2)] p-1">
            <button
              type="button"
              disabled={isLoading}
              onClick={() => setTab('ai')}
              className={`flex items-center justify-center gap-1.5 rounded-lg py-1.5 text-xs font-bold transition ${
                tab === 'ai'
                  ? 'bg-[var(--bg-surface)] text-[var(--cyan-accent)] shadow-sm'
                  : 'text-[var(--text-muted)]'
              }`}
            >
              <Sparkles className="h-3.5 w-3.5" />
              <span>DrugBank + IA</span>
            </button>
            <button
              type="button"
              disabled={isLoading}
              onClick={() => setTab('manual')}
              className={`flex items-center justify-center gap-1.5 rounded-lg py-1.5 text-xs font-bold transition ${
                tab === 'manual'
                  ? 'bg-[var(--bg-surface)] text-emerald-400 shadow-sm'
                  : 'text-[var(--text-muted)]'
              }`}
            >
              <ClipboardEdit className="h-3.5 w-3.5" />
              <span>Cadastro Manual</span>
            </button>
          </div>
        </div>

        {/* Content */}
        {tab === 'ai' ? (
          <>
            <div className="flex-1 space-y-3 overflow-y-auto px-5 py-4">
              <img
                src="/assets/img_pharma_banner.jpg"
                alt="Ilustração molecular farmacológica"
                className="h-24 w-full rounded-xl object-cover"
              />

              <p className="text-xs leading-relaxed text-[var(--text-muted)]">
                Consulta ao DrugBank + PubChem integrada ao Gemini para preencher PK, PD,
                metabolismo hepático e gerar uma <strong>simulação molecular exclusiva</strong> em
                Células Alvo (moldada ao alvo e cofator próprios do fármaco).
              </p>

              {/* Input with Clear + Voice Mic */}
              <div className="space-y-1.5">
                <label className="block text-xs font-semibold text-[var(--text-muted)]">
                  Nome do fármaco ou código DrugBank
                </label>
                <div className="relative flex items-center">
                  <input
                    type="text"
                    value={query}
                    disabled={isLoading}
                    onChange={(e) => {
                      setQuery(e.target.value);
                      setVoiceError(null);
                    }}
                    onKeyDown={(e) => {
                      if (e.key === 'Enter' && query.trim() && !isLoading) {
                        void addDrugWithAi(query);
                      }
                    }}
                    placeholder="Ex: Bedaquilina, Semaglutida, DB08903..."
                    className="w-full rounded-xl border border-[var(--border-subtle)] bg-[var(--bg-void)] py-2.5 pl-3.5 pr-20 text-sm text-[var(--text-primary)] placeholder:text-[var(--text-muted)]/60 focus:border-[var(--cyan-accent)] focus:outline-none disabled:opacity-60"
                  />
                  <div className="absolute right-1.5 flex items-center gap-1">
                    {query && !isLoading && (
                      <button
                        type="button"
                        onClick={() => setQuery('')}
                        className="rounded-lg p-1.5 text-[var(--text-muted)] hover:bg-[var(--bg-surface-2)]"
                        aria-label="Limpar campo"
                      >
                        <X className="h-4 w-4" />
                      </button>
                    )}
                    <button
                      type="button"
                      disabled={isLoading}
                      onClick={handleToggleVoice}
                      className={`rounded-lg p-1.5 transition ${
                        isListening
                          ? 'bg-red-500/20 text-red-400'
                          : 'text-[var(--cyan-accent)] hover:bg-[var(--bg-surface-2)]'
                      }`}
                      title="Ditar nome do fármaco por voz"
                    >
                      <Mic className="h-4 w-4" />
                    </button>
                  </div>
                </div>

                {isListening && (
                  <p className="text-xs font-medium text-red-400">
                    Ouvindo em Português... Diga o nome do fármaco.
                  </p>
                )}
                {voiceError && <p className="text-xs text-red-400">{voiceError}</p>}
              </div>

              {/* Suggested Chips */}
              <div className="flex gap-1.5 overflow-x-auto pb-1">
                {SUGGESTED_DRUGBANK_QUERIES.map((s) => (
                  <button
                    key={s}
                    type="button"
                    disabled={isLoading}
                    onClick={() => setQuery(s)}
                    className="shrink-0 rounded-lg border border-[var(--border-subtle)] bg-[var(--bg-surface-2)] px-2.5 py-1 text-xs font-medium text-[var(--text-primary)] transition hover:border-[var(--cyan-accent)] disabled:opacity-50"
                  >
                    {s}
                  </button>
                ))}
              </div>

              <a
                href={drugBankSearchUrl}
                target="_blank"
                rel="noopener noreferrer"
                className="flex w-full items-center justify-center gap-1.5 rounded-xl border border-[var(--border-subtle)] px-3 py-2 text-xs font-semibold text-[var(--cyan-accent)] transition hover:bg-[var(--bg-surface-2)]"
              >
                <span>Abrir ficha no go.drugbank.com</span>
                <ExternalLink className="h-3.5 w-3.5" />
              </a>

              {aiUiState.status === 'LOOKING_UP_DRUGBANK' && (
                <div className="flex items-center gap-3 rounded-xl bg-[var(--bg-surface-2)] p-3">
                  <Loader2 className="h-5 w-5 shrink-0 animate-spin text-amber-400" />
                  <span className="text-xs font-semibold text-amber-400">
                    Etapa 1/2: Consultando DrugBank e PubChem para "{aiUiState.query}"...
                  </span>
                </div>
              )}

              {aiUiState.status === 'STREAMING_AI' && (
                <div className="flex items-center gap-3 rounded-xl bg-[var(--bg-surface-2)] p-3">
                  <Loader2 className="h-5 w-5 shrink-0 animate-spin text-[var(--cyan-accent)]" />
                  <div className="space-y-0.5">
                    <p className="text-xs font-semibold text-[var(--cyan-accent)]">
                      {aiUiState.bytesReceived > 0
                        ? `Etapa 2/2: Estruturando PK/PD e simulação molecular exclusiva (${aiUiState.bytesReceived} bytes)...`
                        : 'Etapa 2/2: Estruturando via Gemini AI...'}
                    </p>
                    <p className="text-[11px] text-[var(--text-muted)]">{aiUiState.sourceBadge}</p>
                  </div>
                </div>
              )}

              {aiUiState.status === 'SUCCESS' && (
                <div className="space-y-1.5 rounded-xl border border-emerald-500/40 bg-emerald-500/15 p-3">
                  <div className="flex items-center gap-2">
                    <CheckCircle2 className="h-5 w-5 shrink-0 text-emerald-400" />
                    <span className="text-xs font-bold text-emerald-400">
                      {aiUiState.drug.name} ({aiUiState.drug.drugBankId}) adicionado!
                    </span>
                  </div>
                  <p className="text-[11px] font-semibold text-[var(--cyan-accent)]">
                    {aiUiState.drug.molecularFormula ? `${aiUiState.drug.molecularFormula} · ` : ''}
                    Célula: {resolveCellType(aiUiState.drug).displayName}
                    {aiUiState.drug.customSimulation
                      ? ` · Simulação Exclusiva (${aiUiState.drug.customSimulation.cofactorLabel})`
                      : ''}
                  </p>
                  <div className="space-y-1 text-xs text-[var(--text-primary)]">
                    {resolveCellSteps(aiUiState.drug).map((step, i) => (
                      <p key={i}>• {step}</p>
                    ))}
                  </div>
                </div>
              )}

              {aiUiState.status === 'ERROR' && (
                <div className="flex items-start gap-2 rounded-xl border border-red-500/40 bg-red-500/15 p-3 text-xs text-red-400">
                  <AlertCircle className="mt-0.5 h-4 w-4 shrink-0" />
                  <span>{aiUiState.message}</span>
                </div>
              )}
            </div>

            <div className="flex items-center justify-end gap-2 border-t border-[var(--border-subtle)] px-5 py-3">
              <button
                type="button"
                disabled={isLoading}
                onClick={closeAiDialog}
                className="rounded-xl px-4 py-2 text-xs font-semibold text-[var(--text-muted)] transition hover:bg-[var(--bg-surface-2)] disabled:opacity-40"
              >
                Fechar
              </button>
              {aiUiState.status === 'SUCCESS' ? (
                <button
                  type="button"
                  onClick={() => {
                    closeAiDialog();
                    setActiveTab('cells');
                  }}
                  className="rounded-xl bg-[var(--cyan-accent)] px-4 py-2 text-xs font-bold text-[#06111C]"
                >
                  Ver Célula Alvo
                </button>
              ) : (
                <button
                  type="button"
                  disabled={!query.trim() || isLoading}
                  onClick={() => void addDrugWithAi(query)}
                  className="rounded-xl bg-[var(--cyan-accent)] px-4 py-2 text-xs font-bold text-[#06111C] transition hover:brightness-110 disabled:opacity-40"
                >
                  Extrair via DrugBank + IA
                </button>
              )}
            </div>
          </>
        ) : (
          <form onSubmit={handleManualSubmit} className="flex min-h-0 flex-1 flex-col">
            <div className="flex-1 space-y-3 overflow-y-auto px-5 py-4 text-xs">
              <p className="text-[var(--text-muted)]">
                Cadastre um fármaco personalizado com seus próprios parâmetros PK/PD. Ao salvar, uma
                animação molecular exclusiva será gerada para seu alvo e cofator.
              </p>

              <div className="grid grid-cols-1 gap-2.5 sm:grid-cols-2">
                <Field label="Nome do fármaco *">
                  <input
                    required
                    value={manualForm.name}
                    onChange={(e) => setManualForm((f) => ({ ...f, name: e.target.value }))}
                    placeholder="Ex: Sacubitril / Valsartana"
                    className="w-full rounded-lg border border-[var(--border-subtle)] bg-[var(--bg-void)] px-2.5 py-1.5 text-xs text-[var(--text-primary)]"
                  />
                </Field>
                <Field label="Classe farmacológica">
                  <input
                    value={manualForm.drugClass}
                    onChange={(e) => setManualForm((f) => ({ ...f, drugClass: e.target.value }))}
                    placeholder="Ex: Inibidor da Neprilisina (ARNI)"
                    className="w-full rounded-lg border border-[var(--border-subtle)] bg-[var(--bg-void)] px-2.5 py-1.5 text-xs text-[var(--text-primary)]"
                  />
                </Field>
                <Field label="Código DrugBank (opcional)">
                  <input
                    value={manualForm.drugBankId}
                    onChange={(e) => setManualForm((f) => ({ ...f, drugBankId: e.target.value }))}
                    placeholder="Ex: DB09292"
                    className="w-full rounded-lg border border-[var(--border-subtle)] bg-[var(--bg-void)] px-2.5 py-1.5 text-xs text-[var(--text-primary)]"
                  />
                </Field>
                <Field label="Fórmula molecular (opcional)">
                  <input
                    value={manualForm.molecularFormula}
                    onChange={(e) =>
                      setManualForm((f) => ({ ...f, molecularFormula: e.target.value }))
                    }
                    placeholder="Ex: C24H29NO5"
                    className="w-full rounded-lg border border-[var(--border-subtle)] bg-[var(--bg-void)] px-2.5 py-1.5 text-xs text-[var(--text-primary)]"
                  />
                </Field>
              </div>

              <div className="grid grid-cols-1 gap-2.5 sm:grid-cols-3">
                <Field label="Área Terapêutica">
                  <select
                    value={manualForm.therapeuticArea}
                    onChange={(e) =>
                      setManualForm((f) => ({
                        ...f,
                        therapeuticArea: e.target.value as TherapeuticAreaId,
                      }))
                    }
                    className="w-full rounded-lg border border-[var(--border-subtle)] bg-[var(--bg-void)] px-2 py-1.5 text-xs text-[var(--text-primary)]"
                  >
                    {THERAPEUTIC_AREAS.map((a) => (
                      <option key={a.id} value={a.id}>
                        {a.displayName}
                      </option>
                    ))}
                  </select>
                </Field>

                <Field label="Órgão Primário">
                  <select
                    value={manualForm.primaryOrgan}
                    onChange={(e) =>
                      setManualForm((f) => ({
                        ...f,
                        primaryOrgan: e.target.value as VirtualOrganId,
                      }))
                    }
                    className="w-full rounded-lg border border-[var(--border-subtle)] bg-[var(--bg-void)] px-2 py-1.5 text-xs text-[var(--text-primary)]"
                  >
                    {VIRTUAL_ORGANS.map((o) => (
                      <option key={o.id} value={o.id}>
                        {o.displayName}
                      </option>
                    ))}
                  </select>
                </Field>

                <Field label="Célula-Alvo (30 layouts)">
                  <select
                    value={manualForm.targetCellType}
                    onChange={(e) =>
                      setManualForm((f) => ({
                        ...f,
                        targetCellType: e.target.value as TargetCellTypeId,
                      }))
                    }
                    className="w-full rounded-lg border border-[var(--border-subtle)] bg-[var(--bg-void)] px-2 py-1.5 text-xs text-[var(--text-primary)]"
                  >
                    {TARGET_CELL_TYPES.map((c) => (
                      <option key={c.id} value={c.id}>
                        {c.displayName}
                      </option>
                    ))}
                  </select>
                </Field>
              </div>

              {manualForm.therapeuticArea === 'ANTIMICROBIANOS' && (
                <Field label="Subtipo Antimicrobiano">
                  <select
                    value={manualForm.antimicrobialSubtype}
                    onChange={(e) =>
                      setManualForm((f) => ({
                        ...f,
                        antimicrobialSubtype: e.target.value as AntimicrobialSubtypeId,
                      }))
                    }
                    className="w-full rounded-lg border border-[var(--border-subtle)] bg-[var(--bg-void)] px-2 py-1.5 text-xs text-[var(--text-primary)]"
                  >
                    {ANTIMICROBIAL_SUBTYPES.map((s) => (
                      <option key={s.id} value={s.id}>
                        {s.displayName}
                      </option>
                    ))}
                  </select>
                </Field>
              )}

              {/* PK Numbers */}
              <div className="grid grid-cols-3 gap-2 sm:grid-cols-6">
                <Field label="Via">
                  <input
                    value={manualForm.route}
                    onChange={(e) => setManualForm((f) => ({ ...f, route: e.target.value }))}
                    className="w-full rounded-lg border border-[var(--border-subtle)] bg-[var(--bg-void)] px-2 py-1.5 text-xs text-[var(--text-primary)]"
                  />
                </Field>
                <Field label="F (%)">
                  <input
                    type="number"
                    min={0}
                    max={100}
                    value={manualForm.bioavailabilityPercent}
                    onChange={(e) =>
                      setManualForm((f) => ({
                        ...f,
                        bioavailabilityPercent: Number(e.target.value),
                      }))
                    }
                    className="font-mono-code w-full rounded-lg border border-[var(--border-subtle)] bg-[var(--bg-void)] px-2 py-1.5 text-xs text-[var(--text-primary)]"
                  />
                </Field>
                <Field label="Tmax (h)">
                  <input
                    type="number"
                    step="0.1"
                    min={0.05}
                    value={manualForm.tmaxHours}
                    onChange={(e) =>
                      setManualForm((f) => ({ ...f, tmaxHours: Number(e.target.value) }))
                    }
                    className="font-mono-code w-full rounded-lg border border-[var(--border-subtle)] bg-[var(--bg-void)] px-2 py-1.5 text-xs text-[var(--text-primary)]"
                  />
                </Field>
                <Field label="t½ (h)">
                  <input
                    type="number"
                    step="0.5"
                    min={0.1}
                    value={manualForm.halfLifeHours}
                    onChange={(e) =>
                      setManualForm((f) => ({ ...f, halfLifeHours: Number(e.target.value) }))
                    }
                    className="font-mono-code w-full rounded-lg border border-[var(--border-subtle)] bg-[var(--bg-void)] px-2 py-1.5 text-xs text-[var(--text-primary)]"
                  />
                </Field>
                <Field label="Vd (L)">
                  <input
                    type="number"
                    min={1}
                    value={manualForm.vdLiters}
                    onChange={(e) =>
                      setManualForm((f) => ({ ...f, vdLiters: Number(e.target.value) }))
                    }
                    className="font-mono-code w-full rounded-lg border border-[var(--border-subtle)] bg-[var(--bg-void)] px-2 py-1.5 text-xs text-[var(--text-primary)]"
                  />
                </Field>
                <Field label="Lig. Prot (%)">
                  <input
                    type="number"
                    min={0}
                    max={100}
                    value={manualForm.proteinBindingPercent}
                    onChange={(e) =>
                      setManualForm((f) => ({
                        ...f,
                        proteinBindingPercent: Number(e.target.value),
                      }))
                    }
                    className="font-mono-code w-full rounded-lg border border-[var(--border-subtle)] bg-[var(--bg-void)] px-2 py-1.5 text-xs text-[var(--text-primary)]"
                  />
                </Field>
              </div>

              <div className="grid grid-cols-1 gap-2.5 sm:grid-cols-2">
                <Field label="Alvo molecular específico *">
                  <input
                    required
                    value={manualForm.molecularTarget}
                    onChange={(e) =>
                      setManualForm((f) => ({ ...f, molecularTarget: e.target.value }))
                    }
                    placeholder="Ex: Neprilisina (NEP) + Receptor AT1R"
                    className="w-full rounded-lg border border-[var(--border-subtle)] bg-[var(--bg-void)] px-2.5 py-1.5 text-xs text-[var(--text-primary)]"
                  />
                </Field>
                <Field label="Reação química / cofator">
                  <input
                    value={manualForm.chemicalReaction}
                    onChange={(e) =>
                      setManualForm((f) => ({ ...f, chemicalReaction: e.target.value }))
                    }
                    placeholder="Ex: LBQ657 quela Zn²⁺ da NEP → ↑ BNP / GMPc"
                    className="w-full rounded-lg border border-[var(--border-subtle)] bg-[var(--bg-void)] px-2.5 py-1.5 text-xs text-[var(--text-primary)]"
                  />
                </Field>
              </div>

              <Field label="Mecanismo de ação e efeito celular">
                <textarea
                  rows={2}
                  value={manualForm.mechanismOfAction}
                  onChange={(e) =>
                    setManualForm((f) => ({ ...f, mechanismOfAction: e.target.value }))
                  }
                  placeholder="Descreva a ligação ao receptor/enzima, cascata intracelular e resultado fisiológico..."
                  className="w-full rounded-lg border border-[var(--border-subtle)] bg-[var(--bg-void)] px-2.5 py-1.5 text-xs text-[var(--text-primary)]"
                />
              </Field>

              <Field label="Efeito celular resumido (desfecho)">
                <input
                  value={manualForm.cellularEffect}
                  onChange={(e) =>
                    setManualForm((f) => ({ ...f, cellularEffect: e.target.value }))
                  }
                  placeholder="Ex: Natriurese, vasodilatação e redução da pós-carga cardíaca"
                  className="w-full rounded-lg border border-[var(--border-subtle)] bg-[var(--bg-void)] px-2.5 py-1.5 text-xs text-[var(--text-primary)]"
                />
              </Field>

              <div className="grid grid-cols-1 gap-2 sm:grid-cols-3">
                <Field label="Etapa 1 (Entrada/Alvo)">
                  <input
                    value={manualForm.cellStep1}
                    onChange={(e) => setManualForm((f) => ({ ...f, cellStep1: e.target.value }))}
                    placeholder="1. Ligação ao alvo"
                    className="w-full rounded-lg border border-[var(--border-subtle)] bg-[var(--bg-void)] px-2 py-1.5 text-xs text-[var(--text-primary)]"
                  />
                </Field>
                <Field label="Etapa 2 (Cofator/Reação)">
                  <input
                    value={manualForm.cellStep2}
                    onChange={(e) => setManualForm((f) => ({ ...f, cellStep2: e.target.value }))}
                    placeholder="2. Sinalização intracelular"
                    className="w-full rounded-lg border border-[var(--border-subtle)] bg-[var(--bg-void)] px-2 py-1.5 text-xs text-[var(--text-primary)]"
                  />
                </Field>
                <Field label="Etapa 3 (Desfecho)">
                  <input
                    value={manualForm.cellStep3}
                    onChange={(e) => setManualForm((f) => ({ ...f, cellStep3: e.target.value }))}
                    placeholder="3. Efeito tecidual final"
                    className="w-full rounded-lg border border-[var(--border-subtle)] bg-[var(--bg-void)] px-2 py-1.5 text-xs text-[var(--text-primary)]"
                  />
                </Field>
              </div>

              <div className="grid grid-cols-1 gap-2.5 sm:grid-cols-2">
                <Field label="Papel CYP450 / Transportadores">
                  <input
                    value={manualForm.cypRole}
                    onChange={(e) => setManualForm((f) => ({ ...f, cypRole: e.target.value }))}
                    placeholder="Ex: Substrato OATP1B1/CYP3A4"
                    className="w-full rounded-lg border border-[var(--border-subtle)] bg-[var(--bg-void)] px-2.5 py-1.5 text-xs text-[var(--text-primary)]"
                  />
                </Field>
                <Field label="Interações & Toxicidade">
                  <input
                    value={manualForm.interactionsAndToxicity}
                    onChange={(e) =>
                      setManualForm((f) => ({ ...f, interactionsAndToxicity: e.target.value }))
                    }
                    placeholder="Ex: Contraindicado com IECA (angioedema)"
                    className="w-full rounded-lg border border-[var(--border-subtle)] bg-[var(--bg-void)] px-2.5 py-1.5 text-xs text-[var(--text-primary)]"
                  />
                </Field>
              </div>

              <label className="flex cursor-pointer items-center gap-2 rounded-xl border border-emerald-500/35 bg-emerald-500/10 p-2.5">
                <input
                  type="checkbox"
                  checked={generateAiAnim}
                  onChange={(e) => setGenerateAiAnim(e.target.checked)}
                  className="h-4 w-4 accent-[#00E5FF]"
                />
                <span className="text-xs font-semibold text-[var(--text-primary)]">
                  Gerar simulação molecular exclusiva via IA ao salvar (moldada ao alvo e cofator)
                </span>
              </label>

              {manualError && (
                <div className="flex items-start gap-2 rounded-xl border border-red-500/40 bg-red-500/10 p-2.5 text-xs text-red-400">
                  <AlertCircle className="mt-0.5 h-4 w-4 shrink-0" />
                  <span>{manualError}</span>
                </div>
              )}
            </div>

            <div className="flex items-center justify-end gap-2 border-t border-[var(--border-subtle)] px-5 py-3">
              <button
                type="button"
                disabled={manualSaving}
                onClick={closeAiDialog}
                className="rounded-xl px-4 py-2 text-xs font-semibold text-[var(--text-muted)] transition hover:bg-[var(--bg-surface-2)]"
              >
                Cancelar
              </button>
              <button
                type="submit"
                disabled={manualSaving}
                className="inline-flex items-center gap-1.5 rounded-xl bg-emerald-500 px-4 py-2 text-xs font-bold text-[#061510] transition hover:bg-emerald-400 disabled:opacity-50"
              >
                {manualSaving && <Loader2 className="h-3.5 w-3.5 animate-spin" />}
                <span>Salvar Fármaco & Simulação</span>
              </button>
            </div>
          </form>
        )}
      </div>
    </div>
  );
};

const Field: React.FC<{ label: string; children: React.ReactNode }> = ({ label, children }) => (
  <label className="block space-y-1">
    <span className="block text-[11px] font-semibold text-[var(--text-muted)]">{label}</span>
    {children}
  </label>
);
