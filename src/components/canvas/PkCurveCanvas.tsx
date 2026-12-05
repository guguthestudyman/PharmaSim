import React, { useEffect, useRef } from 'react';
import type { DrugEntity } from '../../types/pharma';
import { computeNormalizedConcentration } from '../../utils/pkMath';
import { COLORS, withAlpha } from './canvasPrimitives';

interface PkCurveCanvasProps {
  drug: DrugEntity;
  pkTimeHours: number;
  doseFactor: number;
  isDark: boolean;
  className?: string;
}

export const PkCurveCanvas: React.FC<PkCurveCanvasProps> = ({
  drug,
  pkTimeHours,
  doseFactor,
  isDark,
  className = '',
}) => {
  const canvasRef = useRef<HTMLCanvasElement | null>(null);
  const propsRef = useRef({ drug, pkTimeHours, doseFactor, isDark });
  propsRef.current = { drug, pkTimeHours, doseFactor, isDark };

  useEffect(() => {
    const canvas = canvasRef.current;
    if (!canvas) return;
    const ctx = canvas.getContext('2d');
    if (!ctx) return;

    const draw = () => {
      const { drug: d, pkTimeHours: curT, doseFactor: df, isDark: dark } = propsRef.current;
      const rect = canvas.getBoundingClientRect();
      const w = Math.max(120, rect.width);
      const h = Math.max(100, rect.height);
      const dpr = window.devicePixelRatio || 1;
      if (canvas.width !== Math.round(w * dpr) || canvas.height !== Math.round(h * dpr)) {
        canvas.width = Math.round(w * dpr);
        canvas.height = Math.round(h * dpr);
      }
      ctx.setTransform(dpr, 0, 0, dpr, 0, 0);
      ctx.clearRect(0, 0, w, h);

      const outlineColor = dark ? '#334155' : '#CBD5E1';
      const labelColor = dark ? '#94A3B8' : '#475569';

      const padL = 40;
      const padR = 16;
      const padT = 16;
      const padB = 24;
      const plotW = Math.max(10, w - padL - padR);
      const plotH = Math.max(10, h - padT - padB);
      const maxY = 1.8;

      const mecY = padT + plotH * (1 - 0.35 / maxY);
      const mtcY = padT + plotH * (1 - 1.15 / maxY);

      // Therapeutic window band (0.35 .. 1.15)
      ctx.fillStyle = withAlpha(COLORS.BioEmerald, 0.12);
      ctx.fillRect(padL, mtcY, plotW, mecY - mtcY);

      // MTC dashed line
      ctx.save();
      ctx.setLineDash([6, 5]);
      ctx.strokeStyle = withAlpha(COLORS.CrimsonAlert, 0.65);
      ctx.lineWidth = 1.4;
      ctx.beginPath();
      ctx.moveTo(padL, mtcY);
      ctx.lineTo(padL + plotW, mtcY);
      ctx.stroke();

      // CME dashed line
      ctx.strokeStyle = withAlpha(COLORS.BioEmerald, 0.65);
      ctx.beginPath();
      ctx.moveTo(padL, mecY);
      ctx.lineTo(padL + plotW, mecY);
      ctx.stroke();
      ctx.restore();

      // Axes
      ctx.strokeStyle = outlineColor;
      ctx.lineWidth = 1.6;
      ctx.beginPath();
      ctx.moveTo(padL, padT);
      ctx.lineTo(padL, padT + plotH);
      ctx.lineTo(padL + plotW, padT + plotH);
      ctx.stroke();

      // Bateman PK curve + area fill
      const steps = 72;
      const points: { x: number; y: number }[] = [];
      for (let i = 0; i <= steps; i++) {
        const t = (i / steps) * 24;
        const c = Math.min(maxY, Math.max(0, computeNormalizedConcentration(d, t, df)));
        const x = padL + (t / 24) * plotW;
        const y = padT + plotH * (1 - c / maxY);
        points.push({ x, y });
      }

      const grad = ctx.createLinearGradient(0, padT, 0, padT + plotH);
      grad.addColorStop(0, withAlpha(COLORS.ElectricCyan, 0.34));
      grad.addColorStop(1, withAlpha(COLORS.ElectricCyan, 0));

      ctx.beginPath();
      ctx.moveTo(points[0].x, padT + plotH);
      for (const pt of points) ctx.lineTo(pt.x, pt.y);
      ctx.lineTo(points[points.length - 1].x, padT + plotH);
      ctx.closePath();
      ctx.fillStyle = grad;
      ctx.fill();

      ctx.beginPath();
      points.forEach((pt, idx) => {
        if (idx === 0) ctx.moveTo(pt.x, pt.y);
        else ctx.lineTo(pt.x, pt.y);
      });
      ctx.strokeStyle = COLORS.ElectricCyan;
      ctx.lineWidth = 3;
      ctx.lineCap = 'round';
      ctx.stroke();

      // Current time marker
      const curC = Math.min(maxY, Math.max(0, computeNormalizedConcentration(d, curT, df)));
      const curX = padL + (curT / 24) * plotW;
      const curY = padT + plotH * (1 - curC / maxY);

      ctx.strokeStyle = dark ? 'rgba(255,255,255,0.45)' : 'rgba(15,23,42,0.35)';
      ctx.lineWidth = 1.5;
      ctx.beginPath();
      ctx.moveTo(curX, padT);
      ctx.lineTo(curX, padT + plotH);
      ctx.stroke();

      ctx.beginPath();
      ctx.arc(curX, curY, 6.5, 0, Math.PI * 2);
      ctx.fillStyle = curC > 1.15 ? COLORS.CrimsonAlert : COLORS.ElectricCyan;
      ctx.fill();

      ctx.beginPath();
      ctx.arc(curX, curY, 3, 0, Math.PI * 2);
      ctx.fillStyle = '#FFFFFF';
      ctx.fill();

      // Labels
      ctx.font = '700 10px "Plus Jakarta Sans", system-ui, sans-serif';
      ctx.textBaseline = 'middle';
      ctx.fillStyle = COLORS.CrimsonAlert;
      ctx.fillText('MTC', 6, mtcY);
      ctx.fillStyle = COLORS.BioEmerald;
      ctx.fillText('CME', 6, mecY);

      ctx.font = '500 10px "JetBrains Mono", monospace';
      ctx.fillStyle = labelColor;
      ctx.textBaseline = 'top';
      for (const hr of [0, 6, 12, 18, 24]) {
        const lx = padL + (hr / 24) * plotW - 8;
        ctx.fillText(`${hr}h`, lx, padT + plotH + 5);
      }
    };

    draw();
    const ro = new ResizeObserver(draw);
    ro.observe(canvas);
    return () => ro.disconnect();
  }, [drug, pkTimeHours, doseFactor, isDark]);

  return (
    <canvas
      ref={canvasRef}
      className={`block w-full h-full ${className}`}
      aria-label={`Curva farmacocinética de ${drug.name}`}
    />
  );
};
