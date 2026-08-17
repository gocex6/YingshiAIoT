import { useCallback, useEffect, useState } from 'react';
import { RefreshCw } from 'lucide-react';
import { useNavigate } from 'react-router-dom';
import { alarmApi } from '../lib/api';
import { eventTypeName, formatDateTime, statusName, statusTone } from '../lib/runtime';
import type { AlarmSummary } from '../types';
import { Button, ErrorBanner, Panel, SectionTitle, Tag, Toolbar } from '../components/ui';

type LaneKey = 'PENDING_CONFIRM' | 'PROCESSING' | 'PENDING_REVIEW' | 'CLOSED';

type Lane = {
  key: LaneKey;
  title: string;
  desc: string;
  alarms: AlarmSummary[];
};

const LANE_CONFIGS: { key: LaneKey; title: string; desc: string }[] = [
  { key: 'PENDING_CONFIRM', title: '待确认', desc: '告警生成后等待安全员确认。' },
  { key: 'PROCESSING', title: '处理中', desc: '告警已派单，等待现场整改反馈。' },
  { key: 'PENDING_REVIEW', title: '待复核', desc: '整改提交后等待复核。' },
  { key: 'CLOSED', title: '已关闭', desc: '复核通过或误报关闭。' },
];

export default function WorkflowPage() {
  const navigate = useNavigate();
  const [lanes, setLanes] = useState<Lane[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [actionLoading, setActionLoading] = useState('');

  const load = useCallback(async () => {
    setError('');
    setLoading(true);
    try {
      const result = await Promise.all(
        LANE_CONFIGS.map(async (config) => {
          const query = new URLSearchParams({ projectId: '1', page: '0', size: '20', status: config.key });
          const data = await alarmApi.list(query);
          return { ...config, alarms: data.items };
        }),
      );
      setLanes(result);
    } catch (e) {
      setError((e as Error).message);
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => { void load(); }, [load]);

  const handleAction = async (alarmId: number, action: string, body?: unknown) => {
    setActionLoading(`${alarmId}-${action}`);
    try {
      await alarmApi.action(alarmId, action, body ?? {});
      await load();
    } catch (e) {
      setError((e as Error).message);
    } finally {
      setActionLoading('');
    }
  };

  const renderActions = (alarm: AlarmSummary) => {
    const loadingPrefix = `${alarm.id}-`;
    switch (alarm.alarmStatus) {
      case 'PENDING_CONFIRM':
        return (
          <div className="flex gap-2">
            <Button tone="primary" loading={actionLoading === `${loadingPrefix}confirm`} onClick={() => handleAction(alarm.id, 'confirm')}>确认</Button>
            <Button tone="danger" loading={actionLoading === `${loadingPrefix}close`} onClick={() => handleAction(alarm.id, 'close', { reason: '误报' })}>误报关闭</Button>
          </div>
        );
      case 'PROCESSING':
        return (
          <div className="flex gap-2">
            <Button tone="primary" loading={actionLoading === `${loadingPrefix}dispatch`} onClick={() => handleAction(alarm.id, 'dispatch')}>派单</Button>
            <Button tone="secondary" loading={actionLoading === `${loadingPrefix}rectify`} onClick={() => handleAction(alarm.id, 'rectify', { result: '已整改' })}>提交整改</Button>
          </div>
        );
      case 'PENDING_REVIEW':
        return (
          <div className="flex gap-2">
            <Button tone="primary" loading={actionLoading === `${loadingPrefix}close`} onClick={() => handleAction(alarm.id, 'close', { reason: '复核通过' })}>复核通过</Button>
            <Button tone="secondary" loading={actionLoading === `${loadingPrefix}dispatch`} onClick={() => handleAction(alarm.id, 'dispatch')}>重新派单</Button>
          </div>
        );
      case 'CLOSED':
        return null;
      default:
        return null;
    }
  };

  return (
    <div className="space-y-5">
      <Toolbar>
        <SectionTitle title="处置闭环" desc="按状态追踪告警从确认到关闭的全链路。" />
        <div className="ml-auto">
          <Button tone="secondary" icon={<RefreshCw size={16} />} onClick={() => void load()}>刷新</Button>
        </div>
      </Toolbar>
      <ErrorBanner message={error} />
      {loading ? (
        <Panel className="p-12 text-center text-sm text-slate-400">正在加载处置看板...</Panel>
      ) : (
        <div className="grid grid-cols-4 gap-4">
          {lanes.map((lane) => (
            <Panel key={lane.key} className="p-4">
              <SectionTitle title={lane.title} desc={lane.desc} />
              <div className="mt-4 max-h-[calc(100vh-300px)] space-y-3 overflow-y-auto">
                {lane.alarms.length ? (
                  lane.alarms.map((alarm) => (
                    <div key={alarm.id} className="rounded-lg border border-slate-200 p-4 hover:shadow-sm">
                      <div className="flex items-start justify-between gap-2">
                        <div>
                          <div className="font-semibold text-slate-900">{alarm.deviceName}</div>
                          <div className="mt-1 text-xs text-slate-500">{eventTypeName(alarm.alarmType)}</div>
                        </div>
                        <Tag tone={statusTone(alarm.alarmStatus)}>{statusName(alarm.alarmStatus)}</Tag>
                      </div>
                      <div className="mt-2 text-xs text-slate-500">{formatDateTime(alarm.occurredAt)}</div>
                      <div className="mt-1 text-xs text-slate-500">{alarm.location ?? alarm.areaName ?? '-'}</div>
                      <div className="mt-3 flex items-center justify-between gap-2">
                        <Button tone="ghost" onClick={() => navigate(`/alarms/${alarm.id}`)}>
                          详情
                        </Button>
                        {renderActions(alarm)}
                      </div>
                    </div>
                  ))
                ) : (
                  <div className="rounded-lg border border-dashed border-slate-200 p-6 text-center text-sm text-slate-400">
                    暂无数据
                  </div>
                )}
              </div>
            </Panel>
          ))}
        </div>
      )}
    </div>
  );
}
