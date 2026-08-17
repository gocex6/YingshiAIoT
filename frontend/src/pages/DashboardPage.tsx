import { lazy, Suspense, useCallback, useEffect, useRef, useState } from 'react';
import { AlertTriangle, CheckCircle2, Clock3, Key, RefreshCw, ScanFace, ShieldCheck, Siren, Wifi, WifiOff } from 'lucide-react';
import { useNavigate } from 'react-router-dom';
import { dashboardApi, ezvizApi, faceLogApi } from '../lib/api';
import { formatDateTime, formatPercent, levelName, statusTone } from '../lib/runtime';
import type { Distribution, FaceRecognitionLogItem, Ranking, Summary, Trend } from '../types';
import { Button, DataTable, ErrorBanner, Panel, SectionTitle, Tag, Toolbar } from '../components/ui';

const TrendChart = lazy(() => import('../components/charts/TrendChart'));
const DistributionChart = lazy(() => import('../components/charts/DistributionChart'));
const DistributionLegend = lazy(() =>
  import('../components/charts/DistributionChart').then((module) => ({ default: module.DistributionLegend })),
);

function ChartFallback() {
  return <div className="flex h-full items-center justify-center text-sm text-slate-400">图表加载中...</div>;
}

const REFRESH_INTERVAL = 30;

export default function DashboardPage() {
  const navigate = useNavigate();
  const [summary, setSummary] = useState<Summary>({
    todayAlarmCount: 0, pendingCount: 0, processedCount: 0, overdueCount: 0,
    deviceOnlineRate: 0, onlineDeviceCount: 0, totalDeviceCount: 0,
  });
  const [trend, setTrend] = useState<Trend[]>([]);
  const [distribution, setDistribution] = useState<Distribution[]>([]);
  const [ranking, setRanking] = useState<Ranking[]>([]);
  const [faceFeed, setFaceFeed] = useState<FaceRecognitionLogItem[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [now, setNow] = useState(new Date());
  const [countdown, setCountdown] = useState(REFRESH_INTERVAL);
  const [refreshing, setRefreshing] = useState(false);
  const [tokenRefreshing, setTokenRefreshing] = useState(false);
  const [tokenStatus, setTokenStatus] = useState<string>('');
  const timerRef = useRef<number | undefined>(undefined);

  const refreshToken = async () => {
    setTokenRefreshing(true);
    try {
      await ezvizApi.refreshToken();
      setTokenStatus('Token 已刷新，有效期 7 天');
    } catch {
      setTokenStatus('Token 刷新失败，请检查萤石账号');
    } finally {
      setTokenRefreshing(false);
    }
  };

  const loadAll = useCallback(async (showSpinner = false) => {
    if (showSpinner) setRefreshing(true);
    setError('');
    try {
      const [s, t, d, r, f] = await Promise.all([
        dashboardApi.summary(false),
        dashboardApi.trend(7, false),
        dashboardApi.distribution(false),
        dashboardApi.ranking(5, false),
        faceLogApi.list(1, 0).then((p) => p.content.slice(0, 6)).catch(() => []),
      ]);
      setSummary(s);
      setTrend(t);
      setDistribution(d);
      setRanking(r);
      setFaceFeed(f);
    } catch (e) {
      setError((e as Error).message);
    } finally {
      setLoading(false);
      setRefreshing(false);
    }
  }, []);

  useEffect(() => { void loadAll(); }, [loadAll]);

  useEffect(() => {
    timerRef.current = window.setInterval(() => {
      setNow(new Date());
      setCountdown((prev) => {
        if (prev <= 1) { void loadAll(); return REFRESH_INTERVAL; }
        return prev - 1;
      });
    }, 1000);
    return () => window.clearInterval(timerRef.current);
  }, [loadAll]);

  const deviceOnline = summary.onlineDeviceCount > 0;
  const cards = [
    { label: '今日告警', value: summary.todayAlarmCount, icon: Siren, tone: 'danger' as const, path: '/alarms' },
    { label: '待处理', value: summary.pendingCount, icon: Clock3, tone: 'warning' as const, path: '/workflow' },
    { label: '已闭环', value: summary.processedCount, icon: CheckCircle2, tone: 'success' as const, path: '/workflow' },
    { label: '已超时', value: summary.overdueCount, icon: AlertTriangle, tone: 'danger' as const, path: '/alarms' },
  ];

  return (
    <div className="space-y-4">
      {/* 状态栏 */}
      <div className="flex items-center justify-between rounded-lg border border-slate-200 bg-white px-5 py-2.5 shadow-sm">
        <div className="flex items-center gap-6">
          <div className="flex items-center gap-2 text-sm">
            <ShieldCheck size={18} className="text-[#2F80ED]" />
            <span className="font-semibold text-slate-700">智慧工地 AIoT 监控大屏</span>
          </div>
          <div className="text-xs text-slate-400">|</div>
          <div className="text-sm font-mono text-slate-600">{formatDateTime(now.toISOString())}</div>
        </div>
        <div className="flex items-center gap-5">
          <div className="flex items-center gap-2">
            {deviceOnline ? (
              <span className="flex items-center gap-1.5 text-xs font-medium text-emerald-600">
                <span className="h-2 w-2 rounded-full bg-emerald-500 animate-pulse" />
                设备在线 {summary.onlineDeviceCount}/{summary.totalDeviceCount}
              </span>
            ) : (
              <span className="flex items-center gap-1.5 text-xs font-medium text-slate-400">
                <span className="h-2 w-2 rounded-full bg-slate-300" />无在线设备
              </span>
            )}
          </div>
          <div className="flex items-center gap-3 text-xs text-slate-400">
            <button
              onClick={() => { void refreshToken(); }}
              disabled={tokenRefreshing}
              className="flex items-center gap-1 rounded-md px-2 py-1 hover:bg-slate-100 transition disabled:opacity-50"
              title="刷新萤石 Token"
            >
              <Key size={12} className={tokenRefreshing ? 'animate-pulse text-[#2F80ED]' : 'text-slate-400'} />
              <span>{tokenStatus || '刷新萤石Token'}</span>
            </button>
            <span>|</span>
            <span>{countdown}s 后自动刷新</span>
            <button
              onClick={() => { void loadAll(true); setCountdown(REFRESH_INTERVAL); }}
              disabled={refreshing}
              className="rounded-md p-1 hover:bg-slate-100 transition disabled:opacity-50"
              title="立即刷新"
            >
              <RefreshCw size={14} className={refreshing ? 'animate-spin text-[#2F80ED]' : 'text-slate-400'} />
            </button>
          </div>
        </div>
      </div>

      <ErrorBanner message={error} />

      {loading ? (
        <Panel className="p-12 text-center text-sm text-slate-400">正在加载监控数据...</Panel>
      ) : (
        <>
          {/* 核心指标卡片 */}
          <div className="grid grid-cols-5 gap-4">
            {cards.map((item) => (
              <button key={item.label} onClick={() => navigate(item.path)} className="text-left">
                <Panel className="h-full p-5 transition hover:-translate-y-0.5 hover:border-blue-200 hover:shadow-md">
                  <div className="flex items-center justify-between">
                    <div className="text-xs font-medium text-slate-500">{item.label}</div>
                    <item.icon size={18} className={item.tone === 'danger' ? 'text-red-500' : item.tone === 'warning' ? 'text-orange-500' : 'text-emerald-500'} />
                  </div>
                  <div className="mt-2 text-4xl font-bold text-slate-900 tabular-nums">{item.value}</div>
                  <div className="mt-2">
                    <Tag tone={item.tone}>{item.label}</Tag>
                  </div>
                </Panel>
              </button>
            ))}
            {/* 设备状态卡片 */}
            <Panel className="h-full p-5">
              <div className="flex items-center justify-between">
                <div className="text-xs font-medium text-slate-500">设备状态</div>
                {deviceOnline ? <Wifi size={18} className="text-emerald-500" /> : <WifiOff size={18} className="text-slate-300" />}
              </div>
              <div className="mt-2 text-4xl font-bold text-slate-900 tabular-nums">
                {summary.onlineDeviceCount}<span className="text-lg text-slate-400 font-normal">/{summary.totalDeviceCount}</span>
              </div>
              <div className="mt-2">
                <Tag tone={deviceOnline ? 'success' : 'neutral'}>
                  在线率 {formatPercent(summary.deviceOnlineRate)}
                </Tag>
              </div>
            </Panel>
          </div>

          {/* 图表 + 人脸识别动态 */}
          <div className="grid grid-cols-[1fr_1fr_320px] gap-4">
            <Panel className="p-5">
              <SectionTitle title="近 7 日告警趋势" desc="告警量、严重告警与当日完成量。" />
              <div className="mt-4 h-64">
                {trend.length > 0 ? (
                  <Suspense fallback={<ChartFallback />}><TrendChart data={trend} /></Suspense>
                ) : (
                  <div className="flex h-full flex-col items-center justify-center text-slate-400">
                    <Siren size={32} className="mb-2 text-slate-200" />
                    <span className="text-sm">暂无告警数据</span>
                    <span className="text-xs text-slate-300 mt-1">设备触发告警后将自动生成趋势图</span>
                  </div>
                )}
              </div>
            </Panel>
            <Panel className="p-5">
              <SectionTitle title="告警类型分布" desc="按标准化事件类型聚合数量与占比。" />
              <div className="mt-4 h-64">
                {distribution.length > 0 ? (
                  <>
                    <Suspense fallback={<ChartFallback />}><DistributionChart data={distribution} /></Suspense>
                    <Suspense fallback={null}><DistributionLegend data={distribution} /></Suspense>
                  </>
                ) : (
                  <div className="flex h-full flex-col items-center justify-center text-slate-400">
                    <Siren size={32} className="mb-2 text-slate-200" />
                    <span className="text-sm">暂无分类数据</span>
                  </div>
                )}
              </div>
            </Panel>
            {/* 最近人脸识别 */}
            <Panel className="p-5">
              <SectionTitle title="最近人脸识别" desc="实时抓拍识别记录" />
              <div className="mt-3 space-y-2">
                {faceFeed.length > 0 ? (
                  faceFeed.map((log) => (
                    <div key={log.id} className="flex items-center gap-3 rounded-md border border-slate-100 bg-slate-50 px-3 py-2.5">
                      {log.captureUrl ? (
                        <img src={log.captureUrl} alt="" className="h-9 w-9 rounded border object-cover flex-shrink-0" />
                      ) : (
                        <div className="flex h-9 w-9 flex-shrink-0 items-center justify-center rounded border bg-slate-200">
                          <ScanFace size={16} className="text-slate-400" />
                        </div>
                      )}
                      <div className="min-w-0 flex-1">
                        <div className="text-sm font-medium text-slate-800 truncate">
                          {log.recognizedName ?? '未识别'}
                        </div>
                        <div className="text-xs text-slate-400">
                          {log.similarity != null ? (log.similarity * 100).toFixed(1) + '%' : '-'}
                          {log.adminJudgment === 'CORRECT' && <span className="ml-1.5 text-emerald-500">✓ 正确</span>}
                          {log.adminJudgment === 'INCORRECT' && <span className="ml-1.5 text-red-500">✗ 错误</span>}
                        </div>
                      </div>
                    </div>
                  ))
                ) : (
                  <div className="flex flex-col items-center justify-center py-8 text-slate-400">
                    <ScanFace size={28} className="mb-2 text-slate-200" />
                    <span className="text-sm">暂无识别记录</span>
                    <span className="text-xs text-slate-300 mt-1">使用实时预览进行人脸抓拍</span>
                    <Button tone="ghost" className="mt-3" onClick={() => navigate('/video/preview')}>
                      前往实时预览
                    </Button>
                  </div>
                )}
                {faceFeed.length > 0 && (
                  <Button tone="ghost" className="w-full text-xs" onClick={() => navigate('/face-logs')}>
                    查看全部识别日志 →
                  </Button>
                )}
              </div>
            </Panel>
          </div>

          {/* 设备排行 */}
          <Panel className="p-5">
            <div className="mb-4 flex items-center justify-between">
              <SectionTitle title="设备风险排行" desc="按告警数量与待处理数量综合排序。" />
              <Button tone="secondary" onClick={() => navigate('/devices/list')}>查看设备中心</Button>
            </div>
            {ranking.length > 0 ? (
              <DataTable
                columns={['排名', '设备', '区域', '告警数', '待处理', '最高等级', '最近告警']}
                rows={ranking.map((item) => [
                  item.rank,
                  item.deviceName,
                  item.areaName,
                  item.alarmCount,
                  item.pendingCount,
                  <Tag tone={statusTone(item.highestLevel)}>{levelName(item.highestLevel)}</Tag>,
                  formatDateTime(item.lastAlarmTime),
                ])}
              />
            ) : (
              <div className="flex flex-col items-center justify-center py-10 text-slate-400">
                <ShieldCheck size={32} className="mb-2 text-slate-200" />
                <span className="text-sm">暂无设备告警数据</span>
                <span className="text-xs text-slate-300 mt-1">设备触发告警后将自动更新排行</span>
              </div>
            )}
          </Panel>
        </>
      )}
    </div>
  );
}
