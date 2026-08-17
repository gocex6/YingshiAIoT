import { useEffect, useState } from 'react';
import { useNavigate, useParams } from 'react-router-dom';
import { alarmApi } from '../lib/api';
import { eventTypeName, formatDateTime, levelName, statusName, statusTone } from '../lib/runtime';
import type { AlarmDetailData, EventClipResponse } from '../types';
import { Button, ErrorBanner, Field, Input, Panel, SectionTitle, Tag, Tabs, Textarea, Toolbar } from '../components/ui';

type DetailTab = 'basic' | 'evidence' | 'payload' | 'playback' | 'disposal';

const tabItems = [
  { key: 'basic', label: '基本信息' },
  { key: 'evidence', label: '证据' },
  { key: 'payload', label: '原始 Payload' },
  { key: 'playback', label: '事件回放' },
  { key: 'disposal', label: '处置审计' },
] satisfies { key: DetailTab; label: string }[];

export default function AlarmDetailPage() {
  const navigate = useNavigate();
  const params = useParams();
  const alarmId = params.alarmId ? Number(params.alarmId) : undefined;

  const [tab, setTab] = useState<DetailTab>('basic');
  const [detail, setDetail] = useState<AlarmDetailData | null>(null);
  const [error, setError] = useState('');
  const [actionNote, setActionNote] = useState('');
  const [dispatchTeamId, setDispatchTeamId] = useState('');
  const [dispatchUserId, setDispatchUserId] = useState('');
  const [rectifyAttachment, setRectifyAttachment] = useState('');
  const [playback, setPlayback] = useState<EventClipResponse | null>(null);
  const [playbackLoading, setPlaybackLoading] = useState(false);

  const load = async () => {
    if (!alarmId) return;
    setError('');
    try {
      setDetail(await alarmApi.detail(alarmId));
    } catch (requestError) {
      setError((requestError as Error).message);
    }
  };

  useEffect(() => { void load(); }, [alarmId]);

  const callAction = async (path: string, body: unknown) => {
    if (!alarmId) return;
    try {
      await alarmApi.action(alarmId, path, body);
      setActionNote('');
      setRectifyAttachment('');
      await load();
    } catch (requestError) {
      setError((requestError as Error).message);
    }
  };

  const loadPlayback = async () => {
    if (!alarmId) return;
    setPlaybackLoading(true);
    try {
      setPlayback(await alarmApi.eventPlayback(alarmId));
    } catch (e) {
      setError((e as Error).message);
    } finally {
      setPlaybackLoading(false);
    }
  };

  useEffect(() => {
    if (tab === 'playback' && !playback) void loadPlayback();
  }, [tab]);

  if (!alarmId) {
    return <Panel className="p-6 text-sm text-slate-500">未选择告警。</Panel>;
  }

  const formattedPayload = (() => {
    if (!detail?.rawPayload) return null;
    try {
      return JSON.stringify(JSON.parse(detail.rawPayload), null, 2);
    } catch {
      return detail.rawPayload;
    }
  })();

  return (
    <div className="space-y-5">
      <Toolbar>
        <SectionTitle title={detail?.alarmTitle ?? '告警详情'} desc={`${detail ? eventTypeName(detail.alarmType) : ''} / ${detail?.deviceName ?? '-'}`} />
        <div className="ml-auto flex items-center gap-2">
          {detail ? <Tag tone={statusTone(detail.alarmStatus)}>{statusName(detail.alarmStatus)}</Tag> : null}
          <Button tone="secondary" onClick={() => navigate('/alarms')}>返回列表</Button>
        </div>
      </Toolbar>
      <ErrorBanner message={error} />

      {!detail ? (
        <Panel className="p-12 text-center text-sm text-slate-400">正在加载告警详情...</Panel>
      ) : (
        <>
          <Tabs value={tab} onChange={(v) => setTab(v as DetailTab)} items={tabItems} />

          {tab === 'basic' && (
            <Panel className="p-5">
              <div className="grid grid-cols-3 gap-4 text-sm text-slate-600">
                <div><div className="text-xs text-slate-400">告警编号</div><div className="font-mono">{detail.alarmNo}</div></div>
                <div><div className="text-xs text-slate-400">发生时间</div><div>{formatDateTime(detail.occurredAt)}</div></div>
                <div><div className="text-xs text-slate-400">等级</div><Tag tone={statusTone(detail.alarmLevel)}>{levelName(detail.alarmLevel)}</Tag></div>
                <div><div className="text-xs text-slate-400">类型</div><div>{eventTypeName(detail.alarmType)}</div></div>
                <div><div className="text-xs text-slate-400">设备</div><div>{detail.deviceName} / {detail.deviceSerial}</div></div>
                <div><div className="text-xs text-slate-400">点位</div><div>{detail.pointName ?? '-'}</div></div>
                <div><div className="text-xs text-slate-400">区域</div><div>{detail.areaName ?? '-'}</div></div>
                <div><div className="text-xs text-slate-400">位置</div><div>{detail.location ?? '-'}</div></div>
                <div><div className="text-xs text-slate-400">置信度</div><div>{detail.confidence != null ? detail.confidence.toFixed(2) : '-'}</div></div>
              </div>
            </Panel>
          )}

          {tab === 'evidence' && (
            <Panel className="p-5">
              {detail.evidences.length ? (
                <div className="grid grid-cols-2 gap-4">
                  {detail.evidences.map((evidence) => (
                    <div key={evidence.id} className="overflow-hidden rounded-lg border border-slate-200">
                      {evidence.thumbnailUrl || evidence.evidenceUrl ? (
                        <img src={evidence.thumbnailUrl ?? evidence.evidenceUrl} alt={evidence.evidenceType} className="h-48 w-full object-cover" />
                      ) : (
                        <div className="flex h-48 items-center justify-center bg-slate-100 text-sm text-slate-400">无可展示证据</div>
                      )}
                      <div className="space-y-1 p-3 text-xs text-slate-500">
                        <div>类型：{evidence.evidenceType}</div>
                        <div>来源：{evidence.source}</div>
                        {evidence.evidenceUrl ? <a className="text-[#2F80ED]" href={evidence.evidenceUrl} target="_blank" rel="noreferrer">打开原始证据</a> : null}
                      </div>
                    </div>
                  ))}
                </div>
              ) : (
                <div className="rounded-lg border border-dashed border-slate-200 p-8 text-center text-sm text-slate-400">
                  当前告警没有可展示的图片或视频证据。
                </div>
              )}
            </Panel>
          )}

          {tab === 'payload' && (
            <Panel className="p-5">
              {formattedPayload ? (
                <pre className="overflow-auto rounded-md bg-slate-950 p-4 text-xs text-slate-100 max-h-96">{formattedPayload}</pre>
              ) : (
                <div className="rounded-lg border border-dashed border-slate-200 p-8 text-center text-sm text-slate-400">
                  无原始告警数据。
                </div>
              )}
            </Panel>
          )}

          {tab === 'playback' && (
            <Panel className="p-5">
              {playbackLoading ? (
                <p className="text-sm text-slate-400">正在查询事件回放...</p>
              ) : playback?.url ? (
                <div className="space-y-3">
                  <div className="flex items-center gap-3 text-sm text-slate-600">
                    <Tag tone="info">{playback.sourceType}</Tag>
                    <span>时间窗: {playback.startTime} ~ {playback.endTime}</span>
                    {playback.cached ? <Tag tone="success">已缓存</Tag> : null}
                  </div>
                  <video src={playback.url} controls className="w-full rounded-lg border border-slate-200" />
                </div>
              ) : (
                <div className="rounded-lg border border-dashed border-slate-200 p-8 text-center text-sm text-slate-400">
                  {playback?.url === '' ? '该时间窗口无可用录像。' : '暂无事件回放数据。'}
                </div>
              )}
            </Panel>
          )}

          {tab === 'disposal' && (
            <div className="grid grid-cols-[1fr_360px] gap-4">
              <Panel className="p-5">
                <SectionTitle title="处置时间线" />
                <div className="mt-4 space-y-4">
                  {detail.disposalLogs.length ? (
                    detail.disposalLogs.map((log) => (
                      <div key={log.id} className="flex gap-3">
                        <div className="mt-1 h-2.5 w-2.5 rounded-full bg-[#2F80ED]" />
                        <div>
                          <div className="text-sm font-semibold text-slate-800">{log.actionType}</div>
                          <div className="text-xs text-slate-500">{formatDateTime(log.operatedAt)} / {log.operatorName ?? '系统'}</div>
                          {log.actionNote ? <div className="mt-1 text-sm text-slate-600">{log.actionNote}</div> : null}
                        </div>
                      </div>
                    ))
                  ) : <div className="text-sm text-slate-400">暂无处置记录。</div>}
                </div>
              </Panel>
              <div className="space-y-4">
                <Panel className="p-5">
                  <SectionTitle title="处置动作" />
                  <div className="mt-4 space-y-4">
                    <Field label="说明"><Textarea rows={3} value={actionNote} onChange={(event) => setActionNote(event.target.value)} /></Field>
                    <div className="grid grid-cols-2 gap-3">
                      <Button onClick={() => void callAction('confirm', { note: actionNote })}>确认告警</Button>
                      <Button tone="secondary" onClick={() => void callAction('close', { result: 'FALSE_POSITIVE', note: actionNote })}>标记误报</Button>
                    </div>
                    <Field label="派单班组 ID"><Input value={dispatchTeamId} onChange={(event) => setDispatchTeamId(event.target.value)} /></Field>
                    <Field label="处理人用户 ID"><Input value={dispatchUserId} onChange={(event) => setDispatchUserId(event.target.value)} /></Field>
                    <Button tone="secondary" onClick={() => void callAction('dispatch', { assignedTeamId: dispatchTeamId ? Number(dispatchTeamId) : null, assigneeUserId: dispatchUserId ? Number(dispatchUserId) : null, note: actionNote })}>派发任务</Button>
                    <Field label="整改附件 URL"><Input value={rectifyAttachment} onChange={(event) => setRectifyAttachment(event.target.value)} /></Field>
                    <Button tone="secondary" onClick={() => void callAction('rectify', { note: actionNote, attachments: rectifyAttachment ? [rectifyAttachment] : [] })}>提交整改</Button>
                    <Button tone="danger" onClick={() => void callAction('close', { result: 'CLOSED', note: actionNote })}>复核关闭</Button>
                  </div>
                </Panel>
              </div>
            </div>
          )}
        </>
      )}
    </div>
  );
}
