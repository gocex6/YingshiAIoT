import { useEffect, useState } from 'react';
import { BarChart3, Calendar, TrendingUp } from 'lucide-react';
import { CartesianGrid, Line, LineChart, ResponsiveContainer, Tooltip, XAxis, YAxis } from 'recharts';
import { liveApi } from '../lib/api';
import type { TrafficDetailResponse, TrafficSummaryResponse } from '../types';
import { Button, DataTable, ErrorBanner, Input, Panel, SectionTitle, Tag, Toolbar } from '../components/ui';

function formatBytes(bytes?: number) {
  if (bytes == null) return '-';
  if (bytes > 1024 * 1024 * 1024) return `${(bytes / 1024 / 1024 / 1024).toFixed(1)} GB`;
  if (bytes > 1024 * 1024) return `${(bytes / 1024 / 1024).toFixed(1)} MB`;
  if (bytes > 1024) return `${(bytes / 1024).toFixed(1)} KB`;
  return `${bytes} B`;
}

export default function TrafficAnalysisPage() {
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(true);
  const [summary, setSummary] = useState<TrafficSummaryResponse | null>(null);
  const [dailyData, setDailyData] = useState<TrafficDetailResponse[]>([]);
  const [deviceSerial, setDeviceSerial] = useState('');
  const [deviceTraffic, setDeviceTraffic] = useState<TrafficDetailResponse | null>(null);
  const [deviceLoading, setDeviceLoading] = useState(false);

  const today = new Date().toISOString().slice(0, 10);

  const load = async () => {
    setError('');
    setLoading(true);
    try {
      const startTime = `${today} 00:00:00`;
      const endTime = `${today} 23:59:59`;
      const [s, d] = await Promise.all([
        liveApi.trafficSummary().catch(() => null),
        liveApi.trafficDaily(startTime, endTime).catch(() => null),
      ]);
      setSummary(s as TrafficSummaryResponse | null);
      setDailyData(Array.isArray(d) ? (d as unknown as TrafficDetailResponse[]) : []);
    } catch (e) {
      setError((e as Error).message);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => { void load(); }, []);

  const handleDeviceQuery = async () => {
    if (!deviceSerial.trim()) return;
    setDeviceLoading(true);
    setError('');
    try {
      const startTime = `${today} 00:00:00`;
      const endTime = `${today} 23:59:59`;
      setDeviceTraffic(await liveApi.trafficDevice(deviceSerial.trim(), startTime, endTime));
    } catch (e) {
      setError((e as Error).message);
    } finally {
      setDeviceLoading(false);
    }
  };

  if (loading) return <Panel className="p-12 text-center text-sm text-slate-400">正在加载流量分析...</Panel>;

  return (
    <div className="space-y-5">
      <Toolbar>
        <SectionTitle title="流量分析" desc="直播流量统计、趋势与设备明细。" />
        <div className="ml-auto">
          <Button tone="secondary" onClick={() => void load()}>刷新</Button>
        </div>
      </Toolbar>
      <ErrorBanner message={error} />

      <div className="grid grid-cols-3 gap-4">
        <Panel className="p-5">
          <div className="flex items-center gap-2 text-sm text-slate-500">
            <TrendingUp size={16} />
            总流量
          </div>
          <div className="mt-2 text-3xl font-bold text-slate-900">{formatBytes(summary?.totalTraffic)}</div>
        </Panel>
        <Panel className="p-5">
          <div className="flex items-center gap-2 text-sm text-slate-500">
            <Calendar size={16} />
            今日流量
          </div>
          <div className="mt-2 text-3xl font-bold text-slate-900">{formatBytes(summary?.dailyTraffic)}</div>
        </Panel>
        <Panel className="p-5">
          <div className="flex items-center gap-2 text-sm text-slate-500">
            <BarChart3 size={16} />
            本月流量
          </div>
          <div className="mt-2 text-3xl font-bold text-slate-900">{formatBytes(summary?.monthlyTraffic)}</div>
        </Panel>
      </div>

      {dailyData.length > 0 && (
        <Panel className="p-5">
          <SectionTitle title="今日流量趋势" />
          <div className="mt-4" style={{ height: 300 }}>
            <ResponsiveContainer width="100%" height="100%">
              <LineChart data={dailyData}>
                <CartesianGrid strokeDasharray="3 3" />
                <XAxis dataKey="date" tick={{ fontSize: 12 }} />
                <YAxis tick={{ fontSize: 12 }} tickFormatter={(v: number) => formatBytes(v)} />
                <Tooltip formatter={(v) => [formatBytes(Number(v)), '流量']} />
                <Line type="monotone" dataKey="traffic" stroke="#2F80ED" strokeWidth={2} dot={false} />
              </LineChart>
            </ResponsiveContainer>
          </div>
        </Panel>
      )}

      <Panel className="p-5">
        <SectionTitle title="设备流量查询" desc="按设备序列号查询当日流量明细。" />
        <div className="mt-4 flex items-center gap-3">
          <Input
            placeholder="输入设备序列号"
            value={deviceSerial}
            onChange={(e) => setDeviceSerial(e.target.value)}
            className="w-64"
          />
          <Button tone="primary" loading={deviceLoading} onClick={() => void handleDeviceQuery()}>
            查询
          </Button>
        </div>
        {deviceTraffic && (
          <div className="mt-4">
            <DataTable
              columns={['日期', '流量', '设备数']}
              rows={[[
                deviceTraffic.date ?? '-',
                formatBytes(deviceTraffic.traffic),
                deviceTraffic.deviceCount ?? '-',
              ]]}
            />
          </div>
        )}
      </Panel>
    </div>
  );
}
