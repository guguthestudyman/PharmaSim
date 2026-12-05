import React, { createContext, useCallback, useContext, useEffect, useMemo, useState } from 'react';
import { SEED_DRUGS, sortCatalogDrugs } from '../data/catalog';
import {
  resolveArea,
  resolveCellType,
  resolveOrgan,
  resolveSubtype,
  type AiAddUiState,
  type AntimicrobialSubtypeId,
  type DrugEntity,
  type MainDestinationId,
  type TargetCellTypeId,
  type TherapeuticAreaId,
  type VirtualOrganId,
} from '../types/pharma';

const CUSTOM_DRUGS_STORAGE_KEY = 'pharmasim_custom_drugs_v1';
const THEME_STORAGE_KEY = 'pharmasim_theme_v1';

interface PharmaContextValue {
  activeTab: MainDestinationId;
  setActiveTab: (tab: MainDestinationId) => void;
  allDrugs: DrugEntity[];
  filteredDrugs: DrugEntity[];
  selectedDrug: DrugEntity | null;
  selectedOrgan: VirtualOrganId;
  selectedCellType: TargetCellTypeId;
  pkTimeHours: number;
  isPkPlaying: boolean;
  doseFactor: number;
  searchQuery: string;
  areaFilter: TherapeuticAreaId | null;
  antimicrobialFilter: AntimicrobialSubtypeId | null;
  isDarkTheme: boolean;
  showAiDialog: boolean;
  aiPrefillQuery: string;
  aiUiState: AiAddUiState;
  toastMessage: string | null;
  selectDrug: (drug: DrugEntity) => void;
  selectOrgan: (organ: VirtualOrganId) => void;
  selectCellType: (cellType: TargetCellTypeId) => void;
  setPkTimeHours: (hours: number) => void;
  togglePkPlay: () => void;
  setDoseFactor: (factor: number) => void;
  setSearchQuery: (q: string) => void;
  setAreaFilter: (area: TherapeuticAreaId | null) => void;
  setAntimicrobialFilter: (sub: AntimicrobialSubtypeId | null) => void;
  toggleTheme: () => void;
  openAiDialog: (prefill?: string) => void;
  openAiDialogAndSynthesize: (query: string) => void;
  closeAiDialog: () => void;
  addDrugWithAi: (query: string) => Promise<void>;
  deleteCustomDrug: (drug: DrugEntity) => void;
  showToast: (msg: string) => void;
}

const PharmaContext = createContext<PharmaContextValue | null>(null);

function loadStoredCustomDrugs(): DrugEntity[] {
  try {
    const raw = localStorage.getItem(CUSTOM_DRUGS_STORAGE_KEY);
    if (!raw) return [];
    const parsed = JSON.parse(raw);
    return Array.isArray(parsed) ? (parsed as DrugEntity[]) : [];
  } catch {
    return [];
  }
}

function loadStoredTheme(): boolean {
  try {
    const raw = localStorage.getItem(THEME_STORAGE_KEY);
    return raw === null ? true : raw === 'dark';
  } catch {
    return true;
  }
}

export const PharmaProvider: React.FC<{ children: React.ReactNode }> = ({ children }) => {
  const [activeTab, setActiveTab] = useState<MainDestinationId>('home');
  const [customDrugs, setCustomDrugs] = useState<DrugEntity[]>(loadStoredCustomDrugs);
  const [selectedDrugId, setSelectedDrugId] = useState<string>('pretomanid');
  const [selectedOrgan, setSelectedOrgan] = useState<VirtualOrganId>('PULMAO');
  const [selectedCellType, setSelectedCellType] = useState<TargetCellTypeId>('BACTERIA');

  const [pkTimeHours, setPkTimeHoursState] = useState<number>(4.5);
  const [isPkPlaying, setIsPkPlaying] = useState<boolean>(true);
  const [doseFactor, setDoseFactorState] = useState<number>(1.0);

  const [searchQuery, setSearchQuery] = useState<string>('');
  const [areaFilter, setAreaFilterState] = useState<TherapeuticAreaId | null>(null);
  const [antimicrobialFilter, setAntimicrobialFilterState] = useState<AntimicrobialSubtypeId | null>(null);

  const [isDarkTheme, setIsDarkTheme] = useState<boolean>(loadStoredTheme);
  const [showAiDialog, setShowAiDialog] = useState<boolean>(false);
  const [aiPrefillQuery, setAiPrefillQuery] = useState<string>('');
  const [aiUiState, setAiUiState] = useState<AiAddUiState>({ status: 'IDLE' });
  const [toastMessage, setToastMessage] = useState<string | null>(null);

  // Sync html.dark & theme-color meta tag
  useEffect(() => {
    const root = document.documentElement;
    root.classList.toggle('dark', isDarkTheme);
    try {
      localStorage.setItem(THEME_STORAGE_KEY, isDarkTheme ? 'dark' : 'light');
    } catch {
      // ignore storage errors
    }
    const metaTheme = document.querySelector('meta[name="theme-color"]');
    if (metaTheme) {
      metaTheme.setAttribute('content', isDarkTheme ? '#07111C' : '#F3F7FB');
    }
  }, [isDarkTheme]);

  // Persist custom AI drugs
  useEffect(() => {
    try {
      localStorage.setItem(CUSTOM_DRUGS_STORAGE_KEY, JSON.stringify(customDrugs));
    } catch {
      // ignore storage errors
    }
  }, [customDrugs]);

  // PK playback timer (runs only when simulator tab is active & playing)
  useEffect(() => {
    if (!isPkPlaying || activeTab !== 'simulator') return;
    const id = window.setInterval(() => {
      setPkTimeHoursState((prev) => {
        const next = prev + 0.18;
        return next > 24 ? 0 : next;
      });
    }, 90);
    return () => window.clearInterval(id);
  }, [isPkPlaying, activeTab]);

  // Auto-dismiss toast messages
  useEffect(() => {
    if (!toastMessage) return;
    const t = window.setTimeout(() => setToastMessage(null), 3500);
    return () => window.clearTimeout(t);
  }, [toastMessage]);

  const showToast = useCallback((msg: string) => {
    setToastMessage(msg);
  }, []);

  const allDrugs = useMemo(() => {
    return sortCatalogDrugs([...SEED_DRUGS, ...customDrugs]);
  }, [customDrugs]);

  const selectedDrug = useMemo(() => {
    return allDrugs.find((d) => d.id === selectedDrugId) ?? allDrugs[0] ?? null;
  }, [allDrugs, selectedDrugId]);

  const filteredDrugs = useMemo(() => {
    const q = searchQuery.trim().toLowerCase();
    return allDrugs.filter((drug) => {
      const areaOk = areaFilter === null || resolveArea(drug).id === areaFilter;
      const subOk = antimicrobialFilter === null || resolveSubtype(drug).id === antimicrobialFilter;
      const queryOk =
        !q ||
        drug.name.toLowerCase().includes(q) ||
        drug.drugClass.toLowerCase().includes(q) ||
        drug.drugBankId.toLowerCase().includes(q) ||
        drug.molecularTarget.toLowerCase().includes(q) ||
        drug.cypRole.toLowerCase().includes(q);
      return areaOk && subOk && queryOk;
    });
  }, [allDrugs, searchQuery, areaFilter, antimicrobialFilter]);

  const selectDrug = useCallback((drug: DrugEntity) => {
    setSelectedDrugId(drug.id);
    setSelectedOrgan(resolveOrgan(drug).id);
    setSelectedCellType(resolveCellType(drug).id);
    setPkTimeHoursState(Math.min(22, Math.max(0.5, drug.tmaxHours)));
  }, []);

  const setPkTimeHours = useCallback((hours: number) => {
    setIsPkPlaying(false);
    setPkTimeHoursState(Math.min(24, Math.max(0, hours)));
  }, []);

  const togglePkPlay = useCallback(() => {
    setIsPkPlaying((prev) => !prev);
  }, []);

  const setDoseFactor = useCallback((factor: number) => {
    setDoseFactorState(Math.min(2.0, Math.max(0.5, factor)));
  }, []);

  const setAreaFilter = useCallback((area: TherapeuticAreaId | null) => {
    setAreaFilterState(area);
    if (area !== 'ANTIMICROBIANOS') {
      setAntimicrobialFilterState(null);
    }
  }, []);

  const setAntimicrobialFilter = useCallback((sub: AntimicrobialSubtypeId | null) => {
    setAntimicrobialFilterState(sub);
    if (sub !== null) {
      setAreaFilterState('ANTIMICROBIANOS');
    }
  }, []);

  const toggleTheme = useCallback(() => {
    setIsDarkTheme((prev) => !prev);
  }, []);

  const openAiDialog = useCallback((prefill = '') => {
    setAiPrefillQuery(prefill.trim());
    setAiUiState({ status: 'IDLE' });
    setShowAiDialog(true);
  }, []);

  const addDrugWithAi = useCallback(
    async (query: string) => {
      const trimmed = query.trim();
      if (!trimmed) return;
      setAiUiState({ status: 'LOOKING_UP_DRUGBANK', query: trimmed });

      try {
        const res = await fetch('/api/drugs/synthesize', {
          method: 'POST',
          headers: { 'Content-Type': 'application/json' },
          body: JSON.stringify({ query: trimmed }),
        });

        if (!res.ok || !res.body) {
          let errMsg = `Erro HTTP ${res.status} ao consultar servidor.`;
          try {
            const j = (await res.json()) as { error?: string };
            if (j?.error) errMsg = j.error;
          } catch {
            // ignore
          }
          setAiUiState({ status: 'ERROR', message: errMsg });
          return;
        }

        const reader = res.body.getReader();
        const decoder = new TextDecoder();
        let buffer = '';
        let completed = false;

        const processChunkBlock = (block: string) => {
          const lines = block.split('\n');
          let eventName = 'message';
          const dataLines: string[] = [];
          for (const line of lines) {
            if (line.startsWith('event:')) {
              eventName = line.slice(6).trim();
            } else if (line.startsWith('data:')) {
              dataLines.push(line.slice(5).trim());
            }
          }
          if (dataLines.length === 0) return;
          const payload = JSON.parse(dataLines.join('\n')) as Record<string, unknown>;

          if (eventName === 'stage') {
            if (payload.stage === 'LOOKUP') {
              setAiUiState({
                status: 'LOOKING_UP_DRUGBANK',
                query: String(payload.query || trimmed),
              });
            } else if (payload.stage === 'STREAMING') {
              setAiUiState({
                status: 'STREAMING_AI',
                query: trimmed,
                bytesReceived: Number(payload.bytesReceived || 0),
                sourceBadge: String(payload.sourceBadge || 'DrugBank + Gemini AI'),
              });
            }
          } else if (eventName === 'complete' && payload.drug) {
            const added = payload.drug as DrugEntity;
            completed = true;
            setCustomDrugs((prev) => [added, ...prev.filter((d) => d.id !== added.id)]);
            selectDrug(added);
            setAiUiState({ status: 'SUCCESS', drug: added });
          } else if (eventName === 'error') {
            completed = true;
            setAiUiState({
              status: 'ERROR',
              message: String(payload.error || 'Falha desconhecida ao sintetizar fármaco.'),
            });
          }
        };

        while (true) {
          const { value, done } = await reader.read();
          if (done) break;
          buffer += decoder.decode(value, { stream: true });
          let sepIdx: number;
          while ((sepIdx = buffer.indexOf('\n\n')) !== -1) {
            const block = buffer.slice(0, sepIdx);
            buffer = buffer.slice(sepIdx + 2);
            if (block.trim()) {
              processChunkBlock(block);
            }
          }
        }
        if (buffer.trim()) {
          processChunkBlock(buffer);
        }
        if (!completed) {
          setAiUiState({
            status: 'ERROR',
            message: 'A conexão SSE foi encerrada antes de concluir a extração do fármaco.',
          });
        }
      } catch (err) {
        const msg =
          err instanceof Error
            ? err.message
            : 'Falha de conexão ao consultar DrugBank + Gemini. Verifique sua rede.';
        setAiUiState({ status: 'ERROR', message: msg });
      }
    },
    [selectDrug]
  );

  const openAiDialogAndSynthesize = useCallback(
    (query: string) => {
      const trimmed = query.trim();
      setAiPrefillQuery(trimmed);
      setShowAiDialog(true);
      if (trimmed) {
        void addDrugWithAi(trimmed);
      } else {
        setAiUiState({ status: 'IDLE' });
      }
    },
    [addDrugWithAi]
  );

  const closeAiDialog = useCallback(() => {
    setShowAiDialog(false);
  }, []);

  const deleteCustomDrug = useCallback(
    (drug: DrugEntity) => {
      if (!drug.isAiGenerated) return;
      setCustomDrugs((prev) => prev.filter((d) => d.id !== drug.id));
      if (selectedDrugId === drug.id) {
        setSelectedDrugId('pretomanid');
      }
      showToast(`${drug.name} removido do catálogo.`);
    },
    [selectedDrugId, showToast]
  );

  const value: PharmaContextValue = {
    activeTab,
    setActiveTab,
    allDrugs,
    filteredDrugs,
    selectedDrug,
    selectedOrgan,
    selectedCellType,
    pkTimeHours,
    isPkPlaying,
    doseFactor,
    searchQuery,
    areaFilter,
    antimicrobialFilter,
    isDarkTheme,
    showAiDialog,
    aiPrefillQuery,
    aiUiState,
    toastMessage,
    selectDrug,
    selectOrgan: setSelectedOrgan,
    selectCellType: setSelectedCellType,
    setPkTimeHours,
    togglePkPlay,
    setDoseFactor,
    setSearchQuery,
    setAreaFilter,
    setAntimicrobialFilter,
    toggleTheme,
    openAiDialog,
    openAiDialogAndSynthesize,
    closeAiDialog,
    addDrugWithAi,
    deleteCustomDrug,
    showToast,
  };

  return <PharmaContext.Provider value={value}>{children}</PharmaContext.Provider>;
};

export function usePharma(): PharmaContextValue {
  const ctx = useContext(PharmaContext);
  if (!ctx) throw new Error('usePharma deve ser usado dentro de PharmaProvider.');
  return ctx;
}
