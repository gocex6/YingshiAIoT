import { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { BarChart3, Radio, Users } from 'lucide-react';
import { liveApi, type LiveStreamApi } from '../lib/api';
import type { ConcurrencyConfigResponse, TrafficSummaryResponse } from '../types';
import { Button, ErrorBanner, Input, Panel, SectionTitle, Tag, Toolbar } from '../components/ui';

export default function LiveStreamDashboardPage() {
  const navigate = useNavigate();
  const [error, setError] = useState('');
  const [streams, setStreams] = useState<LiveStreamApi[]>([]);
  const [trafficSummary, setTrafficSummary] = useState<TrafficSummaryResponse | null>(null);
  const [concurrency, setConcurrency] = useState<ConcurrencyConfigResponse | null>(null);
  const [loading, setLoading] = useState(true);
  const [editingLimit, setEditingLimit] = useState(false);
  const [newLimit, setNewLimit] = useState('');
  const [savingLimit, setSavingLimit] = useState(false);

  const load = async () => {
    setError('');
    setLoading(true);
    try {
      const [streamData, traffic, concur] = await Promise.all([
        liveApi.streams(),
        liveApi.trafficSummary().catch(() => null),
        liveApi.getConcurrency().catch(() => null),
      ]);
      setStreams(streamData);
      setTrafficSummary(traffic as TrafficSummaryResponse | null);
      setConcurrency(concur as ConcurrencyConfigResponse | null);
    } catch (e) {
      setError((e as Error).message);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => { void load(); }, []);

  const handleSaveLimit = async () => {
    const val = parseInt(newLimit, 10);
    if (isNaN(val) || val < 1) return;
    setSavingLimit(true);
    try {
      await liveApi.updateConcurrency({ maxLiveCount: val });
      setEditingLimit(false);
      await load();
    } catch (e) {
      setError((e as Error).message);
    } finally {
      setSavingLimit(false);
    }
  };

  if (loading) return <Panel className="p-12 text-center text-sm text-slate-400">正在加载直播流 Dashboard...</Panel>;

  return (
    <div className="space-y-5">
      <Toolbar>
        <SectionTitle title="直播流 Dashboard" desc="直播流概览、流量统计与并发管理。" />
        <div className="ml-auto">
          <Button tone="secondary" onClick={() => void load()}>刷新</Button>
        </div>
      </Toolbar>
      <ErrorBanner message={error} />

      <div className="grid grid-cols-3 gap-4">
        <div className="cursor-pointer" onClick={() => navigate('/video/live-streams/manage')}>
          <Panel className="p-5 transition hover:shadow-md">
            <div className="flex items-center gap-2 text-sm text-slate-500">
              <Radio size={16} />
              活跃流数
            </div>
            <div className="mt-2 text-3xl font-bold text-slate-900">{streams.length}</div>
            <div className="mt-1 text-xs text-slate-400">点击查看推流管理</div>
          </Panel>
        </div>
        <div className="cursor-pointer" onClick={() => navigate('/video/traffic')}>
          <Panel className="p-5 transition hover:shadow-md">
          <div className="flex items-center gap-2 text-sm text-slate-500">
            <BarChart3 size={16} />
            今日流量
          </div>
          <div className="mt-2 text-3xl font-bold text-slate-900">
            {trafficSummary?.dailyTraffic != null ? `${(trafficSummary.dailyTraffic / 1024 / 1024).toFixed(1)} MB` : '-'}
          </div>
            <div className="mt-1 text-xs text-slate-400">点击查看流量分析</div>
          </Panel>
        </div>
        <Panel className="p-5">
          <div className="flex items-center gap-2 text-sm text-slate-500">
            <Users size={16} />
            并发限制
          </div>
          <div className="mt-2 text-3xl font-bold text-slate-900">
            {concurrency?.maxLiveCount != null ? `${concurrency.usedCount ?? 0} / ${concurrency.maxLiveCount}` : '-'}
          </div>
          {editingLimit ? (
            <div className="mt-3 flex items-center gap-2">
              <Input
                type="number"
                placeholder="新限制"
                value={newLimit}
                onChange={(e) => setNewLimit(e.target.value)}
                className="w-24"
              />
              <Button tone="primary" loading={savingLimit} onClick={() => void handleSaveLimit()}>保存</Button>
              <Button tone="ghost" onClick={() => setEditingLimit(false)}>取消</Button>
            </div>
          ) : (
            <div className="mt-3">
              <Button tone="secondary" onClick={() => { setNewLimit(String(concurrency?.maxLiveCount ?? 10)); setEditingLimit(true); }}>
                修改限制
              </Button>
            </div>
          )}
        </Panel>
      </div>

      <Panel className="p-5">
        <SectionTitle title="流列表" desc="当前所有直播流及状态。" />
        <div className="mt-4 space-y-3">
          {streams.length ? streams.map((stream) => (
            <div key={stream.streamId} className="flex items-center gap-3 rounded-md border border-slate-200 px-4 py-3">
              <span className="text-xs font-mono text-slate-500 w-28 truncate">{stream.streamId}</span>
              <Tag tone={stream.status === 1 ? 'success' : stream.status === 0 ? 'neutral' : 'warning'}>
                {stream.status === 1 ? '推流中' : stream.status === 0 ? '未推流' : `状态${stream.status}`}
              </Tag>
              <span className="text-xs text-slate-500">客户端: {stream.clientNum}</span>
              <span className="text-xs text-slate-500">码率: {stream.bitrate?.toFixed(0) ?? '-'} kbps</span>
              <span className="text-xs text-slate-500">带宽: {stream.bandwidth?.toFixed(0) ?? '-'} bps</span>
            </div>
          )) : (
            <div className="rounded-lg border border-dashed border-slate-200 p-6 text-center text-sm text-slate-400">
              暂无直播流数据
            </div>
          )}
        </div>
      </Panel>
    </div>
  );
}
