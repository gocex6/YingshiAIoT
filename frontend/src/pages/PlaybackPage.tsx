import { useEffect, useState } from 'react';
import { Search, Play } from 'lucide-react';
import { videoApi } from '../lib/api';
import { formatDateTime } from '../lib/runtime';
import type { PlaybackRecord, VideoAddress, VideoPoint } from '../types';
import { Button, ErrorBanner, Field, Input, Panel, SectionTitle, Select, Tag, Toolbar } from '../components/ui';
import HlsVideoPlayer from '../components/video/HlsVideoPlayer';

type CloudRecord = {
  startTime: number;
  endTime: number;
  deviceSerial: string;
  channelNo: number;
  fileSize: number;
  videoLong: number;
  coverPic?: string;
};

function formatDuration(ms: number) {
  const s = Math.floor(ms / 1000);
  const m = Math.floor(s / 60);
  return m > 0 ? `${m}分${s % 60}秒` : `${s}秒`;
}

function formatSize(bytes: number) {
  if (bytes > 1024 * 1024) return `${(bytes / 1024 / 1024).toFixed(1)} MB`;
  if (bytes > 1024) return `${(bytes / 1024).toFixed(1)} KB`;
  return `${bytes} B`;
}

function epochToLocal(epoch: number) {
  const d = new Date(epoch);
  const pad = (n: number) => String(n).padStart(2, '0');
  return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())} ${pad(d.getHours())}:${pad(d.getMinutes())}:${pad(d.getSeconds())}`;
}

export default function PlaybackPage() {
  const [points, setPoints] = useState<VideoPoint[]>([]);
  const [records, setRecords] = useState<PlaybackRecord[]>([]);
  const [selectedPointId, setSelectedPointId] = useState('');
  const [startTime, setStartTime] = useState('');
  const [endTime, setEndTime] = useState('');
  const [address, setAddress] = useState<VideoAddress | null>(null);
  const [recordType, setRecordType] = useState<'playback' | 'cloud' | 'local'>('playback');
  const [recordResults, setRecordResults] = useState<CloudRecord[]>([]);
  const [error, setError] = useState('');
  const [loadingRecords, setLoadingRecords] = useState(false);
  const [activeRecordIndex, setActiveRecordIndex] = useState(-1);

  useEffect(() => {
    Promise.all([videoApi.points(), videoApi.playbackRecords()])
      .then(([pointData, recordData]) => {
        setPoints(pointData);
        setRecords(recordData);
        if (pointData[0]) setSelectedPointId(String(pointData[0].pointId));
      })
      .catch((requestError) => setError((requestError as Error).message));
  }, []);

  const searchPlayback = async () => {
    setError('');
    setRecordResults([]);
    if (!selectedPointId || !startTime || !endTime) {
      setError('请选择点位并填写开始、结束时间。');
      return;
    }
    const pointId = Number(selectedPointId);
    const pt = points.find((item) => String(item.pointId) === selectedPointId);
    try {
      // Validate playback availability via backend (also saves record to DB)
      await videoApi.playbackAddress(pointId, startTime, endTime, 1);
      // Use HLS proxy to avoid 302 redirect / cross-origin issues
      setAddress({
        url: videoApi.streamPlaybackUrl(pointId, startTime, endTime, 1),
        protocol: 1,
        deviceSerial: pt?.deviceSerial ?? '',
        channelNo: pt?.channelNo ?? 1,
        startTime,
        endTime,
      });
      setRecords(await videoApi.playbackRecords(selectedPointId));
    } catch (requestError) {
      setError((requestError as Error).message);
      setAddress(null);
    }
  };

  const searchRecords = async () => {
    setError('');
    setAddress(null);
    setActiveRecordIndex(-1);
    if (!selectedPointId || !startTime || !endTime) {
      setError('请选择点位并填写时间范围。');
      return;
    }
    setLoadingRecords(true);
    const point = points.find((item) => String(item.pointId) === selectedPointId);
    if (!point) { setLoadingRecords(false); return; }
    try {
      const data = recordType === 'cloud'
        ? await videoApi.liveCloudRecords(point.deviceSerial, point.channelNo, startTime, endTime)
        : await videoApi.liveLocalRecords(point.deviceSerial, point.channelNo, startTime, endTime);
      const list = (Array.isArray(data) ? data : (data as Record<string, unknown>).records ?? []) as CloudRecord[];
      setRecordResults(list);
    } catch (requestError) {
      setError((requestError as Error).message);
    } finally {
      setLoadingRecords(false);
    }
  };

  const playRecord = async (record: CloudRecord, index: number) => {
    setActiveRecordIndex(index);
    const pointId = Number(selectedPointId);
    const st = epochToLocal(record.startTime);
    const et = epochToLocal(record.endTime);
    // Use HLS proxy for playback to avoid redirect/cross-origin issues
    setAddress({
      url: videoApi.streamPlaybackUrl(pointId, st, et, 1),
      protocol: 1,
      deviceSerial: record.deviceSerial,
      channelNo: record.channelNo,
      startTime: st,
      endTime: et,
    });
  };

  return (
    <div className="space-y-5">
      <Toolbar>
        <SectionTitle title="历史回放" desc="按点位和时间范围查询事件录像与回放记录。" />
      </Toolbar>
      <ErrorBanner message={error} />
      <Toolbar>
        <Field label="点位">
          <Select value={selectedPointId} onChange={(event) => setSelectedPointId(event.target.value)} className="w-64">
            <option value="">请选择</option>
            {points.map((point) => (
              <option key={point.pointId} value={point.pointId}>{point.pointName}</option>
            ))}
          </Select>
        </Field>
        <Field label="开始时间"><Input type="datetime-local" value={startTime} onChange={(event) => setStartTime(event.target.value)} /></Field>
        <Field label="结束时间"><Input type="datetime-local" value={endTime} onChange={(event) => setEndTime(event.target.value)} /></Field>
        <Field label="录像源">
          <Select value={recordType} onChange={(e) => setRecordType(e.target.value as 'playback' | 'cloud' | 'local')}>
            <option value="playback">标准回放</option>
            <option value="cloud">云存储录像</option>
            <option value="local">本地录像</option>
          </Select>
        </Field>
        <div className="self-end">
          <Button icon={<Search size={16} />} onClick={() => void (recordType === 'playback' ? searchPlayback() : searchRecords())}>
            {recordType === 'playback' ? '查询回放' : '查询录像'}
          </Button>
        </div>
      </Toolbar>
      <div className="grid grid-cols-[1.2fr_0.8fr] gap-4">
        <Panel className="p-4">
          <div className="aspect-video overflow-hidden rounded-md border border-slate-200 bg-slate-950">
            <HlsVideoPlayer url={address?.url || undefined} />
          </div>
          {address ? <div className="mt-3 text-sm text-slate-500">回放时间：{formatDateTime(address.startTime)} - {formatDateTime(address.endTime)}</div> : null}
        </Panel>
        <Panel className="p-4">
          {recordResults.length > 0 ? (
            <>
              <SectionTitle title={`${recordType === 'cloud' ? '云存储' : '本地'}录像片段`} desc={`共 ${recordResults.length} 段，点击播放`} />
              <div className="mt-4 space-y-2 max-h-[500px] overflow-auto">
                {recordResults.map((rec, i) => (
                  <button
                    key={`${rec.startTime}-${i}`}
                    onClick={() => void playRecord(rec, i)}
                    className={`w-full rounded-md border p-3 text-left text-sm transition hover:bg-slate-50 ${
                      activeRecordIndex === i ? 'border-blue-400 bg-blue-50 ring-1 ring-blue-400' : 'border-slate-200'
                    }`}
                  >
                    <div className="flex items-center justify-between">
                      <span className="font-semibold text-slate-900">
                        <Play size={12} className="mr-1 inline text-blue-500" />
                        {epochToLocal(rec.startTime)}
                      </span>
                      <Tag tone="info">{formatDuration(rec.videoLong)}</Tag>
                    </div>
                    <div className="mt-1 flex gap-4 text-xs text-slate-500">
                      <span>至 {epochToLocal(rec.endTime)}</span>
                      <span>{formatSize(rec.fileSize)}</span>
                    </div>
                  </button>
                ))}
              </div>
            </>
          ) : loadingRecords ? (
            <div className="rounded-lg border border-dashed border-slate-200 p-6 text-center text-sm text-slate-400">正在查询录像...</div>
          ) : (
            <>
              <SectionTitle title="回放记录" />
              <div className="mt-4 space-y-3">
                {records.map((record) => (
                  <button
                    key={record.id}
                    onClick={() =>
                      setAddress({
                        url: record.playbackUrl ?? '',
                        protocol: 2,
                        deviceSerial: record.deviceSerial,
                        channelNo: 1,
                        startTime: record.startedAt,
                        endTime: record.endedAt,
                      })
                    }
                    className="w-full rounded-md border border-slate-200 p-3 text-left text-sm hover:bg-slate-50"
                  >
                    <div className="font-semibold text-slate-900">{record.pointName ?? record.deviceName}</div>
                    <div className="mt-1 text-xs text-slate-500">{formatDateTime(record.startedAt)} - {formatDateTime(record.endedAt)}</div>
                  </button>
                ))}
                {records.length === 0 && !loadingRecords ? (
                  <div className="rounded-lg border border-dashed border-slate-200 p-6 text-center text-sm text-slate-400">
                    暂无回放记录
                  </div>
                ) : null}
              </div>
            </>
          )}
        </Panel>
      </div>
    </div>
  );
}
