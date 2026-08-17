import { Minus, Plus, RotateCcw } from 'lucide-react';
import { Button, Panel, SectionTitle } from '../ui';
import type { PtzPresetResponse } from '../../types';

export default function PtzPanel({
  enabled,
  presets,
  reason,
  onStart,
  onStop,
  onPreset,
}: {
  enabled: boolean;
  presets: PtzPresetResponse[];
  reason?: string;
  onStart: (command: string) => void;
  onStop: () => void;
  onPreset: (presetId: number) => void;
}) {
  const actions = [
    { command: 'UP_LEFT', label: '左上' },
    { command: 'UP', label: '上' },
    { command: 'UP_RIGHT', label: '右上' },
    { command: 'LEFT', label: '左' },
    { command: 'STOP', label: '停' },
    { command: 'RIGHT', label: '右' },
    { command: 'DOWN_LEFT', label: '左下' },
    { command: 'DOWN', label: '下' },
    { command: 'DOWN_RIGHT', label: '右下' },
  ];

  return (
    <Panel className="mt-5 p-4">
      <SectionTitle title="PTZ 云台控制" desc={enabled ? '支持方向、变倍和预置位调用。' : reason ?? '当前点位不支持 PTZ 控制。'} />
      <div className="mt-4 grid grid-cols-3 gap-2">
        {actions.map((action) => (
          <Button
            key={action.command}
            tone={action.command === 'STOP' ? 'danger' : 'secondary'}
            disabled={!enabled}
            onMouseDown={() => action.command !== 'STOP' && onStart(action.command)}
            onMouseUp={() => action.command !== 'STOP' && onStop()}
            onMouseLeave={() => action.command !== 'STOP' && onStop()}
            onClick={() => action.command === 'STOP' && onStop()}
          >
            {action.label}
          </Button>
        ))}
      </div>
      <div className="mt-3 flex gap-2">
        <Button tone="secondary" disabled={!enabled} icon={<Plus size={16} />} onMouseDown={() => onStart('ZOOM_IN')} onMouseUp={onStop} onMouseLeave={onStop}>
          放大
        </Button>
        <Button tone="secondary" disabled={!enabled} icon={<Minus size={16} />} onMouseDown={() => onStart('ZOOM_OUT')} onMouseUp={onStop} onMouseLeave={onStop}>
          缩小
        </Button>
        <Button tone="secondary" disabled={!enabled} icon={<RotateCcw size={16} />} onClick={onStop}>
          停止
        </Button>
      </div>
      <div className="mt-4 space-y-2">
        <div className="text-sm font-medium text-slate-700">预置位</div>
        <div className="grid grid-cols-2 gap-2">
          {presets.length ? (
            presets.map((preset) => (
              <Button key={preset.presetId} tone="secondary" disabled={!enabled} onClick={() => onPreset(preset.presetId)}>
                {preset.presetName}
              </Button>
            ))
          ) : (
            <div className="col-span-2 rounded-md border border-dashed border-slate-200 px-3 py-4 text-sm text-slate-400">
              暂无预置位
            </div>
          )}
        </div>
      </div>
    </Panel>
  );
}
