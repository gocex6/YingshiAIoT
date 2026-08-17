import { useEffect, useState } from 'react';
import { Camera, Search, Upload, Flame, Shield, HardHat } from 'lucide-react';
import { cloudAiApi, detectApi } from '../lib/api';
import { formatDateTime, statusName, statusTone } from '../lib/runtime';
import type { AiDetectionResponse, CloudAiEventResponse, DetectionRecordItem } from '../types';
import { Button, DataTable, ErrorBanner, Field, Input, Panel, SectionTitle, Select, Tag, Tabs, Toolbar } from '../components/ui';

type AiTab = 'events' | 'detect' | 'history';

const detectTypeItems = [
  { value: 'helmet', label: '⛑️ 安全帽检测' },
  { value: 'person', label: '🧑 人员检测' },
  { value: 'fire', label: '🔥 烟火检测' },
  { value: 'vest', label: '🦺 反光衣检测' },
];

export default function CloudAiEventsPage() {
  const [tab, setTab] = useState<AiTab>('events');
  const [eventType, setEventType] = useState('');
  const [events, setEvents] = useState<CloudAiEventResponse[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  // Detection inputs
  const [imageUrl, setImageUrl] = useState('');
  const [deviceSerial, setDeviceSerial] = useState('');
  const [detectType, setDetectType] = useState('helmet');
  const [detecting, setDetecting] = useState(false);
  const [detectResult, setDetectResult] = useState<AiDetectionResponse | CloudAiEventResponse | null>(null);

  // History
  const [historyType, setHistoryType] = useState('');
  const [records, setRecords] = useState<DetectionRecordItem[]>([]);
  const [historyLoading, setHistoryLoading] = useState(false);
  const [historyPage, setHistoryPage] = useState(0);
  const [historyTotalPages, setHistoryTotalPages] = useState(0);

  const loadEvents = async () => {
    setError('');
    setLoading(true);
    try {
      setEvents(await cloudAiApi.listEvents(1, eventType || undefined));
    } catch (e) {
      setError((e as Error).message);
    } finally {
      setLoading(false);
    }
  };

  const loadHistory = async (page = 0) => {
    setHistoryLoading(true);
    setError('');
    try {
      const res = await detectApi.records({ type: historyType || undefined, projectId: 1, page, size: 15 });
      setRecords(res.content);
      setHistoryPage(res.number);
      setHistoryTotalPages(res.totalPages);
    } catch (e) {
      setError((e as Error).message);
    } finally {
      setHistoryLoading(false);
    }
  };

  useEffect(() => { void loadEvents(); }, []);

  const handleDetect = async () => {
    if (!imageUrl.trim()) return;
    setDetecting(true);
    setError('');
    setDetectResult(null);
    try {
      const img = imageUrl.trim();
      if (detectType === 'helmet' || detectType === 'person') {
        const fn = detectType === 'helmet' ? cloudAiApi.detectHelmet : cloudAiApi.detectPerson;
        setDetectResult(await fn({ image: img, dataType: 0, ...(deviceSerial.trim() ? { deviceSerial: deviceSerial.trim() } : {}) }));
      } else if (detectType === 'fire') {
        setDetectResult(await detectApi.fire(img, 1, deviceSerial.trim() || undefined));
      } else if (detectType === 'vest') {
        setDetectResult(await detectApi.vest(img, 1, deviceSerial.trim() || undefined));
      }
    } catch (e) {
      setError((e as Error).message);
    } finally {
      setDetecting(false);
    }
  };

  const tabItems = [
    { key: 'events', label: 'Cloud AI 事件' },
    { key: 'detect', label: '图片检测' },
    { key: 'history', label: '检测历史' },
  ];

  const isAiDetection = (r: AiDetectionResponse | CloudAiEventResponse): r is AiDetectionResponse =>
    'targetCount' in r;

  return (
    <div className="space-y-5">
      <Toolbar>
        <SectionTitle title="Cloud AI 分析中心" desc="烟火检测、安全帽检测、反光衣检测、人员检测与历史记录查询。" />
      </Toolbar>
      <ErrorBanner message={error} />

      <Tabs value={tab} onChange={(v) => setTab(v as AiTab)} items={tabItems} />

      {/* ===== 事件列表 ===== */}
      {tab === 'events' && (
        <>
          <Toolbar>
            <Select value={eventType} onChange={(e) => setEventType(e.target.value)} className="w-48">
              <option value="">全部类型</option>
              <option value="helmet">安全帽检测</option>
              <option value="person">人员检测</option>
            </Select>
            <Button tone="secondary" icon={<Search size={16} />} onClick={() => void loadEvents()}>查询</Button>
          </Toolbar>
          {loading ? (
            <Panel className="p-12 text-center text-sm text-slate-400">正在加载 Cloud AI 事件...</Panel>
          ) : (
            <Panel className="p-5">
              <DataTable
                columns={['ID', '类型', '服务', '置信度', '时间', '状态', '设备ID']}
                rows={events.map((e) => [
                  e.id,
                  e.eventType,
                  e.serviceType,
                  e.confidence != null ? (Number(e.confidence) * 100).toFixed(1) + '%' : '-',
                  formatDateTime(e.eventTime),
                  <Tag tone={statusTone(e.normalizedStatus)}>{statusName(e.normalizedStatus)}</Tag>,
                  e.deviceId ?? '-',
                ])}
              />
            </Panel>
          )}
        </>
      )}

      {/* ===== 图片检测 ===== */}
      {tab === 'detect' && (
        <Panel className="p-5">
          <SectionTitle title="图片 AI 检测" desc="上传图片进行安全帽、人员、烟火或反光衣检测。" />
          <div className="mt-4 grid grid-cols-2 gap-6">
            <div className="space-y-4">
              <Field label="检测类型">
                <Select value={detectType} onChange={(e) => setDetectType(e.target.value)} className="w-full">
                  {detectTypeItems.map((item) => (
                    <option key={item.value} value={item.value}>{item.label}</option>
                  ))}
                </Select>
              </Field>
              <Field label="图片 URL">
                <Input
                  placeholder="https://example.com/construction.jpg"
                  value={imageUrl}
                  onChange={(e) => setImageUrl(e.target.value)}
                  className="w-full"
                />
              </Field>
              <Field label="设备序列号（可选）">
                <Input
                  placeholder="输入设备序列号关联检测结果"
                  value={deviceSerial}
                  onChange={(e) => setDeviceSerial(e.target.value)}
                  className="w-full"
                />
              </Field>
              <Button
                tone="primary"
                icon={<Camera size={16} />}
                loading={detecting}
                onClick={() => void handleDetect()}
              >
                开始检测
              </Button>
            </div>
            <div>
              {detectResult ? (
                <Panel className="p-5">
                  <SectionTitle title="检测结果" />
                  <div className="mt-4 space-y-3">
                    {isAiDetection(detectResult) ? (
                      <>
                        <Field label="检测类型"><Tag tone="info">{detectResult.detectionType}</Tag></Field>
                        <Field label="检测到目标数">
                          <span className="text-lg font-bold text-slate-900">{detectResult.targetCount}</span>
                        </Field>
                        <Field label="检测结果">
                          <Tag tone={detectResult.detected ? 'success' : 'warning'}>
                            {detectResult.detected ? '检测到目标' : '未检测到'}
                          </Tag>
                        </Field>
                        <Field label="记录ID"><div className="text-sm font-mono text-slate-500">{detectResult.recordId}</div></Field>
                        {detectResult.rawResultJson && (
                          <Field label="原始数据">
                            <pre className="mt-1 max-h-32 overflow-auto rounded-md bg-slate-50 p-2 text-xs text-slate-600">{detectResult.rawResultJson}</pre>
                          </Field>
                        )}
                      </>
                    ) : (
                      <>
                        <Field label="事件ID"><div className="text-sm text-slate-900">{detectResult.id}</div></Field>
                        <Field label="检测类型"><Tag tone="info">{detectResult.eventType}</Tag></Field>
                        <Field label="置信度">
                          <span className="text-sm font-bold text-slate-900">
                            {detectResult.confidence != null ? (Number(detectResult.confidence) * 100).toFixed(1) + '%' : '-'}
                          </span>
                        </Field>
                        <Field label="检测时间"><div className="text-sm text-slate-500">{formatDateTime(detectResult.eventTime)}</div></Field>
                        <Field label="状态"><Tag tone={statusTone(detectResult.normalizedStatus)}>{statusName(detectResult.normalizedStatus)}</Tag></Field>
                      </>
                    )}
                  </div>
                </Panel>
              ) : (
                <div className="flex h-full items-center justify-center rounded-lg border border-dashed border-slate-200 p-12 text-center text-sm text-slate-400">
                  <div>
                    <Upload size={32} className="mx-auto mb-2 text-slate-300" />
                    选择检测类型并输入图片 URL<br />结果将显示在此处
                  </div>
                </div>
              )}
            </div>
          </div>
        </Panel>
      )}

      {/* ===== 检测历史 ===== */}
      {tab === 'history' && (
        <>
          <Toolbar>
            <Select value={historyType} onChange={(e) => setHistoryType(e.target.value)} className="w-48">
              <option value="">全部类型</option>
              <option value="fire_smoke_detection">🔥 烟火检测</option>
              <option value="helmet_detection">⛑️ 安全帽检测</option>
              <option value="refectives_clothes_detection">🦺 反光衣检测</option>
            </Select>
            <Button tone="secondary" icon={<Search size={16} />} loading={historyLoading} onClick={() => { void loadHistory(0); }}>
              查询
            </Button>
            {historyTotalPages > 1 && (
              <div className="ml-auto flex items-center gap-2 text-sm text-slate-500">
                <Button tone="ghost" disabled={historyPage <= 0} onClick={() => { void loadHistory(historyPage - 1); }}>上一页</Button>
                <span>{historyPage + 1} / {historyTotalPages}</span>
                <Button tone="ghost" disabled={historyPage >= historyTotalPages - 1} onClick={() => { void loadHistory(historyPage + 1); }}>下一页</Button>
              </div>
            )}
          </Toolbar>
          <Panel className="p-5">
            <DataTable
              columns={['ID', '检测类型', '设备序列号', '违规数', '状态', '检测时间']}
              rows={records.map((r) => [
                r.id,
                r.detectionType,
                r.deviceSerial ?? '-',
                <Tag tone={r.violationCount > 0 ? 'danger' : 'success'}>{r.violationCount}</Tag>,
                <Tag tone={statusTone(r.status)}>{statusName(r.status)}</Tag>,
                formatDateTime(r.detectedAt),
              ])}
            />
          </Panel>
        </>
      )}
    </div>
  );
}
