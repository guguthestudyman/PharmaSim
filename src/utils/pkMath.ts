import type { DrugEntity } from '../types/pharma';

export function computeNormalizedConcentration(
  drug: DrugEntity,
  tHours: number,
  doseFactor: number
): number {
  const t = Math.max(0, tHours);
  const ke = Math.log(2) / Math.max(0.25, drug.halfLifeHours);
  const isIv = drug.route.toUpperCase().includes('IV') || drug.tmaxHours <= 0.15;

  const rawConc = isIv
    ? Math.exp(-ke * t)
    : (() => {
        const ka = Math.max(
          ke + 0.25,
          1.4 / Math.max(0.15, drug.tmaxHours)
        );
        const factor = ka / Math.max(0.05, ka - ke);
        const raw = factor * (Math.exp(-ke * t) - Math.exp(-ka * t));
        const tPeak = Math.log(ka / ke) / (ka - ke);
        const peak = Math.max(0.01, factor * (Math.exp(-ke * tPeak) - Math.exp(-ka * tPeak)));
        return Math.max(0, Math.min(1, raw / peak));
      })();

  return Math.max(0, Math.min(2.2, rawConc * doseFactor));
}
