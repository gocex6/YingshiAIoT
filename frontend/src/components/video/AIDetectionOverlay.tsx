import { useEffect, useRef } from 'react';
import type { AiModelDetection } from '../../types';

// 类别颜色配置 (RGB)
const CLASS_COLORS: Record<string, string> = {
  helmet: '#22c55e',     // 绿色 — 佩戴安全帽
  'no-helmet': '#ef4444', // 红色 — 未戴安全帽
  vest: '#3b82f6',       // 蓝色 — 穿着反光衣
  'no-vest': '#f97316',  // 橙色 — 未穿反光衣
};

// 类别中文标签
const CLASS_LABELS: Record<string, string> = {
  helmet: '安全帽 ✓',
  'no-helmet': '未戴安全帽 ✗',
  vest: '反光衣 ✓',
  'no-vest': '未穿反光衣 ✗',
};

interface AIDetectionOverlayProps {
  detections: AiModelDetection[];
  className?: string;
}

export default function AIDetectionOverlay({ detections, className = '' }: AIDetectionOverlayProps) {
  const canvasRef = useRef<HTMLCanvasElement>(null);

  useEffect(() => {
    const canvas = canvasRef.current;
    if (!canvas) return;

    const ctx = canvas.getContext('2d');
    if (!ctx) return;

    // 匹配父容器尺寸
    const parent = canvas.parentElement;
    if (parent) {
      const rect = parent.getBoundingClientRect();
      canvas.width = rect.width;
      canvas.height = rect.height;
    }

    // 清除上一帧
    ctx.clearRect(0, 0, canvas.width, canvas.height);

    if (detections.length === 0) return;

    const { width, height } = canvas;

    // 绘制每个检测框
    for (const det of detections) {
      const [x1, y1, x2, y2] = det.bbox;
      const color = CLASS_COLORS[det.class] || '#a1a1aa';

      // 转换为画布绝对坐标（bbox 是 0-1 归一化值）
      const bx = x1 * width;
      const by = y1 * height;
      const bw = (x2 - x1) * width;
      const bh = (y2 - y1) * height;

      // 绘制矩形框
      ctx.strokeStyle = color;
      ctx.lineWidth = Math.max(2, Math.min(width, height) / 250);
      ctx.strokeRect(bx, by, bw, bh);

      // 绘制标签背景
      const label = CLASS_LABELS[det.class] || det.class;
      const labelText = `${label} ${(det.conf * 100).toFixed(0)}%`;
      ctx.font = `${Math.max(12, Math.min(width, height) / 45)}px "Microsoft YaHei", sans-serif`;
      const textMetrics = ctx.measureText(labelText);
      const textHeight = textMetrics.fontBoundingBoxAscent + textMetrics.fontBoundingBoxDescent || 18;
      const padX = 6;
      const padY = 3;

      ctx.fillStyle = color + 'CC'; // 80% 不透明度
      ctx.fillRect(bx, by - textHeight - padY * 2, textMetrics.width + padX * 2, textHeight + padY * 2);

      // 绘制标签文字
      ctx.fillStyle = '#ffffff';
      ctx.fillText(labelText, bx + padX, by - padY);
    }
  }, [detections]);

  return (
    <canvas
      ref={canvasRef}
      className={`pointer-events-none absolute inset-0 z-10 ${className}`}
    />
  );
}
