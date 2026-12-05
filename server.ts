import express from 'express';
import path from 'node:path';
import { fileURLToPath } from 'node:url';
import { GoogleGenAI, ThinkingLevel, Type } from '@google/genai';

const __filename = fileURLToPath(import.meta.url);
const __dirname = path.dirname(__filename);

const PORT = process.env.NGINX_PORT
  ? Number(process.env.DEFAULT_APP_PORT || 3000)
  : Number(process.env.PORT || 3000);
const isProduction = process.env.NODE_ENV === 'production';

const DRUGBANK_ID_REGEX = /\bDB\d{5}\b/i;
const META_DESC_REGEX =
  /<meta\s+(?:name|property)=["'](?:description|og:description)["']\s+content=["']([^"']+)["']/i;
const TITLE_REGEX = /<title[^>]*>([\s\S]*?)<\/title>/i;

interface LookupResult {
  originalQuery: string;
  normalizedNameQuery: string;
  drugBankId: string;
  molecularFormula: string;
  molecularWeight: string;
  iupacName: string;
  canonicalSmiles: string;
  pubChemCid: string;
  drugBankTitle: string;
  drugBankExcerpt: string;
  drugBankDirectReachable: boolean;
  pubChemReachable: boolean;
  sourceBadge: string;
  promptContext: string;
}

function extractDrugBankId(input: string): string {
  const m = input.match(DRUGBANK_ID_REGEX);
  return m ? m[0].toUpperCase() : '';
}

function stripDrugBankCodeFromQuery(input: string): string {
  const cleaned = input
    .replace(/\(\s*DB\d{5}\s*\)/gi, '')
    .replace(/\bDB\d{5}\b/gi, '')
    .replace(/\s+/g, ' ')
    .trim();
  return cleaned || input.trim();
}

async function fetchWithTimeout(url: string, timeoutMs = 6000): Promise<string | null> {
  const controller = new AbortController();
  const timer = setTimeout(() => controller.abort(), timeoutMs);
  try {
    const res = await fetch(url, {
      method: 'GET',
      signal: controller.signal,
      headers: {
        'User-Agent': 'PharmaSimWeb/1.0 (Academic Pharmacology Simulator)',
        Accept: 'application/json,text/html;q=0.9',
      },
    });
    if (!res.ok) return null;
    const text = await res.text();
    return text.slice(0, 120_000);
  } catch {
    return null;
  } finally {
    clearTimeout(timer);
  }
}

async function lookupDrugBankAndPubChem(rawQuery: string): Promise<LookupResult> {
  const trimmed = rawQuery.trim();
  const embeddedDbId = extractDrugBankId(trimmed);
  const cleanName = stripDrugBankCodeFromQuery(trimmed);

  const dbUrl = embeddedDbId
    ? `https://go.drugbank.com/drugs/${encodeURIComponent(embeddedDbId)}`
    : `https://go.drugbank.com/unearth/q?searcher=drugs&query=${encodeURIComponent(cleanName)}`;

  const pubChemUrl = cleanName
    ? `https://pubchem.ncbi.nlm.nih.gov/rest/pug/compound/name/${encodeURIComponent(
        cleanName
      )}/property/MolecularFormula,MolecularWeight,IUPACName,CanonicalSMILES/JSON`
    : '';

  const [dbHtml, pubChemJsonText] = await Promise.all([
    fetchWithTimeout(dbUrl, 5500),
    pubChemUrl ? fetchWithTimeout(pubChemUrl, 5500) : Promise.resolve(null),
  ]);

  let drugBankId = embeddedDbId;
  let drugBankTitle = '';
  let drugBankExcerpt = '';
  let drugBankDirectReachable = false;

  if (dbHtml) {
    const titleMatch = dbHtml.match(TITLE_REGEX);
    const title = titleMatch ? titleMatch[1].replace(/<[^>]+>/g, '').replace(/\s+/g, ' ').trim() : '';
    if (!/just a moment|attention required/i.test(title)) {
      drugBankTitle = title;
      const htmlId = extractDrugBankId(dbHtml);
      if (htmlId) drugBankId = htmlId;
      const descMatch = dbHtml.match(META_DESC_REGEX);
      if (descMatch) {
        drugBankExcerpt = descMatch[1]
          .replace(/&quot;/g, '"')
          .replace(/&amp;/g, '&')
          .replace(/&#39;/g, "'")
          .replace(/\s+/g, ' ')
          .trim();
      }
      drugBankDirectReachable = Boolean(drugBankExcerpt || drugBankId);
    }
  }

  let pubChemCid = '';
  let molecularFormula = '';
  let molecularWeight = '';
  let iupacName = '';
  let canonicalSmiles = '';
  let pubChemReachable = false;

  if (pubChemJsonText) {
    try {
      const parsed = JSON.parse(pubChemJsonText) as {
        PropertyTable?: { Properties?: Array<Record<string, unknown>> };
      };
      const prop = parsed?.PropertyTable?.Properties?.[0];
      if (prop) {
        pubChemCid = prop.CID ? String(prop.CID) : '';
        molecularFormula = prop.MolecularFormula ? String(prop.MolecularFormula) : '';
        molecularWeight = prop.MolecularWeight ? String(prop.MolecularWeight) : '';
        iupacName = prop.IUPACName ? String(prop.IUPACName) : '';
        canonicalSmiles = String(
          prop.CanonicalSMILES || prop.ConnectivitySMILES || prop.IsomericSMILES || ''
        );
        pubChemReachable = Boolean(molecularFormula || pubChemCid);
      }
    } catch {
      // ignore parse failure
    }
  }

  const badgeParts: string[] = [];
  if (drugBankDirectReachable && drugBankId) {
    badgeParts.push(`go.drugbank.com (${drugBankId})`);
  } else if (drugBankId) {
    badgeParts.push(`DrugBank ID ${drugBankId}`);
  }
  if (pubChemReachable && molecularFormula) {
    badgeParts.push(`PubChem (${molecularFormula})`);
  }
  const sourceBadge =
    badgeParts.length > 0
      ? `${badgeParts.join(' • ')} + Gemini AI`
      : 'Base estruturada DrugBank + Gemini AI';

  const lines: string[] = ['DADOS RECUPERADOS DO BACKEND (DrugBank & PubChem):'];
  if (drugBankId) lines.push(`- Código DrugBank detectado: ${drugBankId}`);
  if (drugBankTitle) lines.push(`- Título DrugBank: ${drugBankTitle}`);
  if (drugBankExcerpt) lines.push(`- Resumo DrugBank: ${drugBankExcerpt}`);
  if (molecularFormula) lines.push(`- Fórmula Molecular: ${molecularFormula}`);
  if (molecularWeight) lines.push(`- Massa Molar: ${molecularWeight} g/mol`);
  if (iupacName) lines.push(`- Nome IUPAC: ${iupacName}`);
  if (canonicalSmiles) lines.push(`- SMILES: ${canonicalSmiles}`);
  if (pubChemCid) lines.push(`- PubChem CID: ${pubChemCid}`);
  if (!drugBankDirectReachable && !pubChemReachable) {
    lines.push(
      '- Consulta HTTP direta indisponível/protegida no momento; utilize o conhecimento curado do catálogo DrugBank (https://go.drugbank.com) para preencher todos os campos com rigor científico.'
    );
  }

  return {
    originalQuery: trimmed,
    normalizedNameQuery: cleanName,
    drugBankId,
    molecularFormula,
    molecularWeight,
    iupacName,
    canonicalSmiles,
    pubChemCid,
    drugBankTitle,
    drugBankExcerpt,
    drugBankDirectReachable,
    pubChemReachable,
    sourceBadge,
    promptContext: lines.join('\n'),
  };
}

const THERAPEUTIC_AREAS = [
  'AVANCADOS_DOC',
  'TUBERCULOSE',
  'ANTIMICROBIANOS',
  'SNC',
  'ENDOCRINOLOGIA',
  'ONCOLOGIA',
  'TOXICOLOGIA',
  'OUTROS_CLINICOS',
];

const ANTIMICROBIAL_SUBTYPES = [
  'NONE',
  'ANTIBIOTICO',
  'ANTIFUNGICO',
  'ANTIVIRAL',
  'ANTIPARASITARIO',
];

const VIRTUAL_ORGANS = [
  'CEREBRO',
  'HIPOTALAMO_HIPOFISE',
  'TIREOIDE',
  'GLANDULAS_EXOCRINAS',
  'TIMO',
  'PULMAO',
  'CORACAO',
  'FIGADO',
  'BACO',
  'PANCREAS_TECIDO',
  'SUPRARRENAIS',
  'RINS',
  'INTESTINO',
  'GONADAS_REPRODUTOR',
  'MEDULA_SANGUE',
];

const TARGET_CELL_TYPES = [
  'CELULA_BETA_PANCREATICA',
  'CELULA_ALFA_PANCREATICA',
  'CELULA_GAMA_PANCREATICA',
  'CELULA_HIPOFISARIA',
  'CELULA_PARATIREOIDE',
  'CELULA_ADRENOCORTICAL',
  'CELULA_ACINAR_EXOCRINA',
  'CELULA_ESPLENICA_TIMOCITO',
  'CELULA_GONADAL',
  'NEURONIO',
  'CARDIOMIOCITO',
  'ENDOTELIO_VASCULAR',
  'PLAQUETA',
  'CELULA_IMUNE_MASTOCITO',
  'CELULA_PARIETAL_GASTRICA',
  'HEPATOCITO',
  'ENTEROCITO',
  'NEFRON',
  'EPITELIO_BRONQUICO',
  'MUSCULO_LISO_BRONQUICO',
  'ADIPOCITO_MUSCULO',
  'OSSO_OSTEOCLASTO',
  'TIREOCITO',
  'UROTELIO_PROSTATA',
  'CELULA_TUMORAL',
  'BACTERIA',
  'PROTOZOARIO',
  'FUNGO',
  'VIRUS',
  'HELMINTO',
];

const drugResponseSchema = {
  type: Type.OBJECT,
  properties: {
    name: { type: Type.STRING, description: 'Nome oficial do fármaco em português' },
    drugBankId: { type: Type.STRING, description: 'Código DrugBank (ex: DB00316)' },
    molecularFormula: {
      type: Type.STRING,
      description: "Fórmula molecular química (ex: C14H12F3N3O5) ou 'Biológico (mAb/CAR-T)'",
    },
    therapeuticArea: { type: Type.STRING, enum: THERAPEUTIC_AREAS, description: 'Área terapêutica principal' },
    antimicrobialSubtype: {
      type: Type.STRING,
      enum: ANTIMICROBIAL_SUBTYPES,
      description: 'Subtipo antimicrobiano ou NONE',
    },
    drugClass: { type: Type.STRING, description: 'Classe farmacológica concisa em português' },
    primaryOrgan: { type: Type.STRING, enum: VIRTUAL_ORGANS, description: 'Órgão principal do local de ação' },
    targetCellType: {
      type: Type.STRING,
      enum: TARGET_CELL_TYPES,
      description: 'Tipo de célula ou microrganismo-alvo entre os 30 layouts disponíveis',
    },
    route: { type: Type.STRING, description: 'Via de administração principal (VO, IV, SC, etc)' },
    bioavailabilityPercent: { type: Type.INTEGER, description: 'Biodisponibilidade oral ou sistêmica (0 a 100)' },
    tmaxHours: { type: Type.NUMBER, description: 'Tempo para concentração máxima Tmax em horas' },
    halfLifeHours: { type: Type.NUMBER, description: 'Meia-vida de eliminação t1/2 em horas' },
    vdLiters: { type: Type.NUMBER, description: 'Volume aparente de distribuição em litros (adulto 70kg)' },
    proteinBindingPercent: { type: Type.INTEGER, description: 'Ligação a proteínas plasmáticas (0 a 100)' },
    clearanceRoute: { type: Type.STRING, description: 'Via principal de depuração' },
    molecularTarget: { type: Type.STRING, description: 'Alvo molecular específico (receptor, enzima, canal)' },
    mechanismOfAction: { type: Type.STRING, description: 'Mecanismo de ação celular e molecular detalhado em português' },
    chemicalReaction: { type: Type.STRING, description: 'Equação ou reação química/bioquímica resumida da ação' },
    cellularEffect: { type: Type.STRING, description: 'Efeito fisiológico ou citotóxico resultante na célula-alvo' },
    cellStep1Entry: { type: Type.STRING, description: 'Etapa 1 na célula-alvo: captação ou ligação ao receptor' },
    cellStep2Reaction: { type: Type.STRING, description: 'Etapa 2 na célula-alvo: reação bioquímica intracelular' },
    cellStep3Outcome: { type: Type.STRING, description: 'Etapa 3 na célula-alvo: desfecho estrutural/metabólico final' },
    phase1Pathway: { type: Type.STRING, description: 'Via metabólica hepática de Fase I' },
    phase1Reaction: { type: Type.STRING, description: 'Equação bioquímica da reação de Fase I no hepatócito' },
    phase2Pathway: { type: Type.STRING, description: 'Via metabólica de Fase II (UGT, SULT, GST, NAT2, ou ausente)' },
    phase2Reaction: { type: Type.STRING, description: 'Equação bioquímica da conjugação de Fase II' },
    cypRole: { type: Type.STRING, description: 'Papel em enzimas CYP450/transportadores' },
    activeMetabolites: { type: Type.STRING, description: 'Metabólitos ativos ou tóxicos relevantes' },
    biliaryRenalSplit: { type: Type.STRING, description: 'Proporção de excreção renal vs biliar/fecal' },
    clinicalIndications: { type: Type.STRING, description: 'Principais indicações clínicas' },
    interactionsAndToxicity: { type: Type.STRING, description: 'Principais interações medicamentosas e toxicidades' },
  },
  required: [
    'name',
    'drugBankId',
    'therapeuticArea',
    'antimicrobialSubtype',
    'drugClass',
    'primaryOrgan',
    'targetCellType',
    'route',
    'bioavailabilityPercent',
    'tmaxHours',
    'halfLifeHours',
    'vdLiters',
    'proteinBindingPercent',
    'clearanceRoute',
    'molecularTarget',
    'mechanismOfAction',
    'chemicalReaction',
    'cellularEffect',
    'cellStep1Entry',
    'cellStep2Reaction',
    'cellStep3Outcome',
    'phase1Pathway',
    'phase1Reaction',
    'phase2Pathway',
    'phase2Reaction',
    'cypRole',
    'activeMetabolites',
    'biliaryRenalSplit',
    'clinicalIndications',
    'interactionsAndToxicity',
  ],
};

function getGeminiClient(): GoogleGenAI {
  const apiKey = process.env.GEMINI_API_KEY;
  if (!apiKey) {
    throw new Error('GEMINI_API_KEY não configurada no ambiente do servidor.');
  }
  return new GoogleGenAI({
    apiKey,
    httpOptions: {
      headers: {
        'User-Agent': 'aistudio-build',
      },
    },
  });
}

function sendSse(res: express.Response, event: string, data: unknown) {
  res.write(`event: ${event}\ndata: ${JSON.stringify(data)}\n\n`);
}

async function startServer() {
  const app = express();
  app.use(express.json({ limit: '1mb' }));

  app.get('/api/health', (_req, res) => {
    res.json({ ok: true, service: 'PharmaSim API' });
  });

  app.post('/api/drugs/synthesize', async (req, res) => {
    const query = typeof req.body?.query === 'string' ? req.body.query.trim() : '';
    if (query.length < 2 || query.length > 140) {
      res.status(400).json({ error: 'Informe um nome de fármaco ou código DrugBank válido (2 a 140 caracteres).' });
      return;
    }

    res.setHeader('Content-Type', 'text/event-stream; charset=utf-8');
    res.setHeader('Cache-Control', 'no-cache, no-transform');
    res.setHeader('Connection', 'keep-alive');
    res.flushHeaders?.();

    const sendStage = (payload: Record<string, unknown>) => sendSse(res, 'stage', payload);

    try {
      sendStage({ stage: 'LOOKUP', query, message: `Consultando DrugBank & PubChem para "${query}"...` });
      const lookup = await lookupDrugBankAndPubChem(query);

      sendStage({
        stage: 'STREAMING',
        bytesReceived: 0,
        sourceBadge: lookup.sourceBadge,
        message: `Sintetizando ficha PK/PD via IA (${lookup.sourceBadge})...`,
      });

      const ai = getGeminiClient();
      const systemInstruction = `Você é o motor farmacológico estruturado do PharmaSim, especialista sênior em Farmacologia Clínica, Farmacocinética (PK), Farmacodinâmica (PD) e Bioquímica Hepática.
Sempre integre os dados reais recuperados do DrugBank (https://go.drugbank.com) e PubChem quando fornecidos, classifique corretamente o órgão-alvo em primaryOrgan (${VIRTUAL_ORGANS.join(', ')}) e o layout celular exclusivo em targetCellType (${TARGET_CELL_TYPES.join(', ')}), e detalhe a cascata bioquímica intracelular em 3 etapas além das reações de Fase I e Fase II nos hepatócitos.
Responda exclusivamente no esquema JSON em português técnico preciso e conciso.`;

      const contents = `Extraia e estruture a ficha farmacológica completa para o fármaco solicitado: "${query}".

${lookup.promptContext}

REQUISITOS OBRIGATÓRIOS PARA PREENCHIMENTO DOS MODELOS DO SIMULADOR:
1. Farmacocinética (PK): F%, Tmax (h), t1/2 (h), Vd (L/70kg), ligação proteica (%), via de depuração e via principal.
2. Farmacodinâmica & Mecanismo de Ação: alvo molecular exato, equação química resumida e efeito celular.
3. Preenchimento dos Layouts Celulares (30 tipos disponíveis): escolha o layout mais adequado em targetCellType e preencha cellStep1Entry (captação/ligação), cellStep2Reaction (reação bioquímica intracelular) e cellStep3Outcome (desfecho na organela) com verbos técnicos e reagentes específicos.
4. Metabolismo Hepático nos Hepatócitos: vias e equações bioquímicas de Fase I e Fase II, papel em CYP450, metabólitos ativos/tóxicos e proporção renal vs biliar.`;

      let jsonText = '';
      const runStream = async (model: string, level: ThinkingLevel) => {
        let buf = '';
        const stream = await ai.models.generateContentStream({
          model,
          contents,
          config: {
            systemInstruction,
            responseMimeType: 'application/json',
            responseSchema: drugResponseSchema,
            thinkingConfig: { thinkingLevel: level },
          },
        });
        for await (const chunk of stream) {
          const delta = chunk.text;
          if (delta) {
            buf += delta;
            sendStage({
              stage: 'STREAMING',
              bytesReceived: buf.length,
              sourceBadge: lookup.sourceBadge,
            });
          }
        }
        return buf;
      };

      try {
        jsonText = await runStream('gemini-4-hydrogen', ThinkingLevel.LOW);
      } catch (err) {
        const msg = err instanceof Error ? err.message.toLowerCase() : '';
        if (msg.includes('401') || msg.includes('403') || msg.includes('api_key')) {
          throw err;
        }
        jsonText = await runStream('gemini-3.1-flash-lite', ThinkingLevel.MINIMAL);
      }

      if (!jsonText.trim()) {
        throw new Error('O modelo Gemini retornou uma resposta JSON vazia.');
      }

      const raw = JSON.parse(jsonText.trim()) as Record<string, unknown>;
      const rawName = String(raw.name || query).trim();
      const slug =
        rawName
          .toLowerCase()
          .replace(/[^a-z0-9]+/g, '_')
          .replace(/^_+|_+$/g, '') || 'custom_drug';

      const step1 = String(raw.cellStep1Entry || '').trim();
      const step2 = String(raw.cellStep2Reaction || '').trim();
      const step3 = String(raw.cellStep3Outcome || '').trim();
      const combinedSteps = [step1, step2, step3].filter(Boolean).join(' | ');

      const clampInt = (val: unknown, fallback: number, min: number, max: number) => {
        const n = Math.round(Number(val));
        return Number.isFinite(n) ? Math.min(max, Math.max(min, n)) : fallback;
      };
      const clampFloat = (val: unknown, fallback: number, min: number) => {
        const n = Number(val);
        return Number.isFinite(n) ? Math.max(min, n) : fallback;
      };

      const drug = {
        id: `ai_${slug}_${Date.now() % 100000}`,
        name: rawName,
        drugBankId: String(raw.drugBankId || '').trim() || lookup.drugBankId || 'DrugBank',
        isFeaturedDocDrug: false,
        isAiGenerated: true,
        therapeuticArea: THERAPEUTIC_AREAS.includes(String(raw.therapeuticArea))
          ? String(raw.therapeuticArea)
          : 'OUTROS_CLINICOS',
        antimicrobialSubtype: ANTIMICROBIAL_SUBTYPES.includes(String(raw.antimicrobialSubtype))
          ? String(raw.antimicrobialSubtype)
          : 'NONE',
        drugClass: String(raw.drugClass || 'Fármaco Adicionado via IA'),
        primaryOrgan: VIRTUAL_ORGANS.includes(String(raw.primaryOrgan))
          ? String(raw.primaryOrgan)
          : 'FIGADO',
        targetCellType: TARGET_CELL_TYPES.includes(String(raw.targetCellType))
          ? String(raw.targetCellType)
          : 'HEPATOCITO',
        route: String(raw.route || 'VO'),
        bioavailabilityPercent: clampInt(raw.bioavailabilityPercent, 75, 0, 100),
        tmaxHours: clampFloat(raw.tmaxHours, 2.0, 0.05),
        halfLifeHours: clampFloat(raw.halfLifeHours, 8.0, 0.1),
        vdLiters: clampFloat(raw.vdLiters, 60.0, 1.0),
        proteinBindingPercent: clampInt(raw.proteinBindingPercent, 50, 0, 100),
        clearanceRoute: String(raw.clearanceRoute || 'Hepática + Renal'),
        molecularTarget: String(raw.molecularTarget || 'Alvo molecular específico'),
        mechanismOfAction: String(raw.mechanismOfAction || ''),
        chemicalReaction: String(raw.chemicalReaction || ''),
        cellularEffect: String(raw.cellularEffect || ''),
        phase1Pathway: String(raw.phase1Pathway || 'Oxidação CYP450'),
        phase1Reaction: String(raw.phase1Reaction || ''),
        phase2Pathway: String(raw.phase2Pathway || 'Glicuronidação (UGT)'),
        phase2Reaction: String(raw.phase2Reaction || ''),
        cypRole: String(raw.cypRole || 'Substrato CYP'),
        activeMetabolites: String(raw.activeMetabolites || 'Metabólitos polares'),
        biliaryRenalSplit: String(raw.biliaryRenalSplit || '50% Renal / 50% Biliar'),
        clinicalIndications: String(raw.clinicalIndications || ''),
        interactionsAndToxicity: String(raw.interactionsAndToxicity || ''),
        createdAtMillis: Date.now(),
        molecularFormula: String(raw.molecularFormula || '').trim() || lookup.molecularFormula,
        cellBiochemSteps: combinedSteps,
        drugBankSourceNote: lookup.sourceBadge,
      };

      sendSse(res, 'complete', { drug });
    } catch (err) {
      const message =
        err instanceof Error ? err.message : 'Falha desconhecida ao sintetizar fármaco.';
      sendSse(res, 'error', { error: message });
    } finally {
      res.end();
    }
  });

  if (!isProduction) {
    const { createServer: createViteServer } = await import('vite');
    const vite = await createViteServer({
      server: { middlewareMode: true, hmr: false },
      appType: 'spa',
    });
    app.use(vite.middlewares);
  } else {
    const distDir = path.join(__dirname, 'dist');
    app.use(express.static(distDir));
    app.get('*', (_req, res) => {
      res.sendFile(path.join(distDir, 'index.html'));
    });
  }

  app.listen(PORT, '0.0.0.0', () => {
    console.log(`PharmaSim server listening on http://0.0.0.0:${PORT}`);
  });
}

startServer().catch((err) => {
  console.error('Failed to start PharmaSim server:', err);
  process.exit(1);
});
