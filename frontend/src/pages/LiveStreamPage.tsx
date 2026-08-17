import { useEffect, useState } from 'react';
import { Copy, Pause, Play, Plus, RefreshCw, Search, Trash2 } from 'lucide-react';
import { liveApi } from '../lib/api';
import { formatDateTime } from '../lib/runtime';
import { Button, DataTable, ErrorBanner, Field, Input, Panel, SectionTitle, Select, Tag, Toolbar } from '../components/ui';

type PushRecord = {
  client?: string;
  startTime: string;
  endTime: string;
};

export default function LiveStreamPage() {
  const [streams, setStreams] = useState<import('../lib/api').LiveStreamApi[]>([]);
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);
  const [createOpen, setCreateOpen] = useState(false);
  const [formSerial, setFormSerial] = useState('');
  const [formStart, setFormStart] = useState('');
  const [formEnd, setFormEnd] = useState('');
  const [formChannel, setFormChannel] = useState('1');
  const [formAccessType, setFormAccessType] = useState('1');
  const [addrStream, setAddrStream] = useState('');
  const [addrProtocol, setAddrProtocol] = useState('1');
  const [addrUrl, setAddrUrl] = useState('');
  const [recordStream, setRecordStream] = useState('');
  const [records, setRecords] = useState<PushRecord[]>([]);

  const loadStreams = async () => {
    setLoading(true);
    setError('');
    try {
      setStreams(await liveApi.streams());
    } catch (e) {
      setError((e as Error).message);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => { void loadStreams(); }, []);

  const createStream = async () => {
    if (!formSerial.trim() || !formStart || !formEnd) {
      setError('请填写设备序列号和时间范围。');
      return;
    }
    setError('');
    try {
      await liveApi.createStream({
        deviceSerial: formSerial.trim(),
        channelNo: Number(formChannel),
        startTime: `${formStart.replace('T', ' ')}:00`,
        endTime: `${formEnd.replace('T', ' ')}:00`,
        accessType: Number(formAccessType),
        enableRecord: false,
        recordDuration: 0,
        recordFormat: 0,
        delayTime: 0,
      });
      setCreateOpen(false);
      await loadStreams();
    } catch (e) {
      setError((e as Error).message);
    }
  };

  const toggleStatus = async (streamId: string, status: number) => {
    await liveApi.patchStatus(streamId, status === 1 ? 0 : 1);
    await loadStreams();
  };

  const deleteStream = async (streamId: string) => {
    if (!window.confirm(`确认删除直播流 ${streamId}？`)) return;
    await liveApi.deleteStream(streamId);
    await loadStreams();
  };

  const getAddress = async (streamId: string, protocol = Number(addrProtocol)) => {
    setAddrStream(streamId);
    setAddrUrl('');
    try {
      setAddrUrl(await liveApi.address(streamId, protocol));
    } catch (e) {
      setError((e as Error).message);
    }
  };

  const loadRecords = async (streamId: string) => {
    setRecordStream(streamId);
    setRecords([]);
    try {
      const data = await liveApi.pushRecords(streamId, '2025-01-01 00:00:00', '2099-01-01 00:00:00');
      setRecords(data.recordList ?? []);
    } catch (e) {
      setError((e as Error).message);
    }
  };

  return (
    <div className="space-y-5">
      <Toolbar>
        <SectionTitle title="直播流管理" desc="管理萤石云直播流：创建、启停、获取播放地址和查看推流记录。" />
        <div className="ml-auto">
          <Button icon={<Plus size={16} />} onClick={() => setCreateOpen(!createOpen)}>创建直播流</Button>
          <Button tone="secondary" icon={<RefreshCw size={16} />} onClick={() => void loadStreams()} className="ml-2">刷新</Button>
        </div>
      </Toolbar>
      <ErrorBanner message={error} />

      {createOpen ? (
        <Panel className="p-5">
          <SectionTitle title="创建直播流" desc="指定设备序列号、通道和时间范围创建直播流。" />
          <div className="mt-4 grid grid-cols-3 gap-4">
            <Field label="设备序列号 *"><Input value={formSerial} onChange={(e) => setFormSerial(e.target.value.toUpperCase())} placeholder="例如：427734888" /></Field>
            <Field label="通道号"><Input value={formChannel} onChange={(e) => setFormChannel(e.target.value)} /></Field>
            <Field label="接入类型"><Select value={formAccessType} onChange={(e) => setFormAccessType(e.target.value)}><option value="1">设备接入</option><option value="2">RTMP 接入</option></Select></Field>
            <Field label="开始时间 *"><Input type="datetime-local" value={formStart} onChange={(e) => setFormStart(e.target.value)} /></Field>
            <Field label="结束时间 *"><Input type="datetime-local" value={formEnd} onChange={(e) => setFormEnd(e.target.value)} /></Field>
          </div>
          <div className="mt-4 flex gap-3">
            <Button onClick={() => void createStream()}>创建</Button>
            <Button tone="secondary" onClick={() => setCreateOpen(false)}>取消</Button>
          </div>
        </Panel>
      ) : null}

      <Panel className="p-5">
        <DataTable
          columns={['Stream ID', '接入类型', '状态', '在线人数', '码率(kbps)', '带宽(kbps)', '最近推流', '操作']}
          rows={streams.map((s) => [
            <span className="text-xs font-mono">{s.streamId}</span>,
            s.accessType === 1 ? '设备接入' : 'RTMP',
            <Tag tone={s.status === 1 ? 'success' : 'danger'}>{s.status === 1 ? '启用' : '停用'}</Tag>,
            s.clientNum,
            s.bitrate?.toFixed(1) ?? '-',
            s.bandwidth?.toFixed(1) ?? '-',
            formatDateTime(s.latestPubTime),
            <div className="flex gap-1">
              <Button tone="ghost" onClick={() => void toggleStatus(s.streamId, s.status)} title={s.status === 1 ? '停用' : '启用'}>
                {s.status === 1 ? <Pause size={14} /> : <Play size={14} />}
              </Button>
              <Button tone="ghost" onClick={() => void getAddress(s.streamId)} title="获取播放地址"><Copy size={14} /></Button>
              <Button tone="ghost" onClick={() => void loadRecords(s.streamId)} title="推流记录"><Search size={14} /></Button>
              <Button tone="ghost" onClick={() => void deleteStream(s.streamId)} title="删除"><Trash2 size={14} className="text-red-500" /></Button>
            </div>,
          ])}
        />
        {loading ? <p className="mt-3 text-sm text-slate-500">加载中...</p> : null}
      </Panel>

      {addrStream ? (
        <Panel className="p-5">
          <SectionTitle title={`播放地址：${addrStream}`} />
          <div className="mt-3 flex items-center gap-3">
            <Select value={addrProtocol} onChange={(e) => { setAddrProtocol(e.target.value); setAddrUrl(''); }}>
              <option value="1">HLS</option>
              <option value="2">RTMP</option>
              <option value="3">FLV</option>
            </Select>
            <Button onClick={() => void getAddress(addrStream, Number(addrProtocol))}>获取地址</Button>
          </div>
          {addrUrl ? (
            <div className="mt-3 rounded-md bg-slate-100 p-3">
              <div className="flex items-center justify-between">
                <code className="break-all text-xs text-slate-700">{addrUrl}</code>
                <Button tone="ghost" onClick={() => void navigator.clipboard.writeText(addrUrl)}><Copy size={14} /></Button>
              </div>
            </div>
          ) : null}
          <div className="mt-2"><Button tone="secondary" onClick={() => setAddrStream('')}>关闭</Button></div>
        </Panel>
      ) : null}

      {recordStream ? (
        <Panel className="p-5">
          <SectionTitle title={`推流记录：${recordStream}`} />
          {records.length ? (
            <DataTable
              columns={['客户端', '开始时间', '结束时间']}
              rows={records.map((r) => [r.client ?? '-', formatDateTime(r.startTime), formatDateTime(r.endTime)])}
            />
          ) : (<p className="mt-3 text-sm text-slate-500">暂无推流记录</p>)}
          <div className="mt-2"><Button tone="secondary" onClick={() => setRecordStream('')}>关闭</Button></div>
        </Panel>
      ) : null}
    </div>
  );
}
