import { useCallback, useEffect, useState } from 'react';
import clsx from 'clsx';
import { Camera, RefreshCw, ScanFace } from 'lucide-react';
import { useNavigate } from 'react-router-dom';
import { faceLogApi, videoApi } from '../lib/api';
import { statusName, statusTone } from '../lib/runtime';
import type { FaceRecognitionLogItem, PointCapabilityResponse, PtzPresetResponse, VideoAddress, VideoPoint } from '../types';
import { Button, ErrorBanner, Field, Panel, SectionTitle, Tag, Toolbar } from '../components/ui';
import AccessCodePanel from '../components/video/AccessCodePanel';
import HlsVideoPlayer from '../components/video/HlsVideoPlayer';
import PtzPanel from '../components/video/PtzPanel';

export default function PreviewPage() {
  const navigate = useNavigate();
  const [points, setPoints] = useState<VideoPoint[]>([]);
  const [selectedPointId, setSelectedPointId] = useState<number>();
  const [address, setAddress] = useState<VideoAddress | null>(null);
  const [error, setError] = useState('');
  const [grid, setGrid] = useState(1);
  const [capability, setCapability] = useState<PointCapabilityResponse | null>(null);
  const [presets, setPresets] = useState<PtzPresetResponse[]>([]);
  const [captureUrl, setCaptureUrl] = useState('');
  const [captureLoading, setCaptureLoading] = useState(false);
  const [faceResult, setFaceResult] = useState<FaceRecognitionLogItem | null>(null);
  const [faceLoading, setFaceLoading] = useState(false);

  useEffect(() => {
    videoApi.points()
      .then((data) => {
        setPoints(data);
        if (data[0]) setSelectedPointId(data[0].pointId);
      })
      .catch((requestError) => setError((requestError as Error).message));
  }, []);

  const loadPreview = async (pointId = selectedPointId) => {
    if (!pointId) return;
    setError('');
    try {
      const addr = await videoApi.previewAddress(pointId, 1);
      // Use backend HLS proxy for reliable cross-browser playback
      setAddress({ ...addr, url: videoApi.streamUrl(pointId) });
    } catch (requestError) {
      setError((requestError as Error).message);
      setAddress(null);
    }
  };

  useEffect(() => {
    if (!selectedPointId) return;
    void loadPreview(selectedPointId);
    videoApi.capabilities(selectedPointId).then(setCapability).catch(() => setCapability(null));
    videoApi.ptzPresets(selectedPointId).then(setPresets).catch(() => setPresets([]));
  }, [selectedPointId]);

  const ptzStart = useCallback((command: string) => {
    if (!selectedPointId) return;
    void videoApi.ptzStart(selectedPointId, command).catch(() => {});
  }, [selectedPointId]);

  const ptzStop = useCallback(() => {
    if (!selectedPointId) return;
    void videoApi.ptzStop(selectedPointId).catch(() => {});
  }, [selectedPointId]);

  const ptzPreset = useCallback((presetId: number) => {
    if (!selectedPointId) return;
    void videoApi.ptzGotoPreset(selectedPointId, presetId).catch(() => {});
  }, [selectedPointId]);

  const recognizeFace = async () => {
    if (!captureUrl || !selectedPoint) return;
    setFaceLoading(true);
    setError('');
    setFaceResult(null);
    try {
      const result = await faceLogApi.captureRecognize({
        deviceSerial: selectedPoint.deviceSerial,
        image: captureUrl,
      });
      setFaceResult(result);
    } catch (requestError) {
      setError((requestError as Error).message);
    } finally {
      setFaceLoading(false);
    }
  };

  const captureDevice = async () => {
    if (!selectedPoint) return;
    setCaptureLoading(true);
    try {
      const result = await videoApi.capture(selectedPoint.deviceSerial, selectedPoint.channelNo, 1);
      setCaptureUrl(result.picUrl);
    } catch (requestError) {
      setError((requestError as Error).message);
    } finally {
      setCaptureLoading(false);
    }
  };

  const selectedPoint = points.find((item) => item.pointId === selectedPointId);
  const cells = Array.from({ length: grid }, (_, index) => index);

  return (
    <div className="space-y-5">
      <Toolbar>
        <SectionTitle title="实时预览" desc="从点位树进入实时画面，并查看云台能力、抓拍与接入状态。" />
        <div className="ml-auto flex items-center gap-2">
          {[1, 4, 9, 16].map((item) => (
            <Button key={item} tone={grid === item ? 'primary' : 'secondary'} onClick={() => setGrid(item)}>
              {item} 分屏
            </Button>
          ))}
          <Button tone="secondary" icon={<RefreshCw size={16} />} onClick={() => void loadPreview()}>
            刷新
          </Button>
        </div>
      </Toolbar>
      <ErrorBanner message={error} />
      <div className="grid grid-cols-[260px_1fr_320px] gap-4">
        <Panel className="p-4">
          <SectionTitle title="点位树" desc="按设备点位切换预览画面。" />
          <div className="mt-4 space-y-2">
            {points.map((point) => (
              <button
                key={point.pointId}
                onClick={() => setSelectedPointId(point.pointId)}
                className={clsx(
                  'w-full rounded-md border px-3 py-3 text-left text-sm transition',
                  selectedPointId === point.pointId ? 'border-[#2F80ED] bg-blue-50 text-[#1F4E79]' : 'border-slate-200 hover:bg-slate-50',
                )}
              >
                <div className="font-semibold">{point.pointName}</div>
                <div className="mt-1 text-xs text-slate-500">{point.deviceName}</div>
              </button>
            ))}
          </div>
        </Panel>
        <Panel className="p-4">
          <div className={clsx('grid gap-3', grid === 1 && 'grid-cols-1', grid === 4 && 'grid-cols-2', grid === 9 && 'grid-cols-3', grid === 16 && 'grid-cols-4')}>
            {cells.map((cell) => (
              <div key={cell} className="aspect-video overflow-hidden rounded-md border border-slate-200 bg-slate-950">
                {cell === 0 ? <HlsVideoPlayer url={address?.url ?? ''} /> : <div className="flex h-full items-center justify-center text-xs text-slate-500">空闲窗口</div>}
              </div>
            ))}
          </div>
        </Panel>
        <div className="space-y-4">
          <Panel className="p-4">
            <SectionTitle title="当前点位" />
            {selectedPoint ? (
              <div className="mt-4 space-y-3 text-sm text-slate-600">
                <div><div className="text-xs text-slate-400">点位</div><div className="font-semibold text-slate-900">{selectedPoint.pointName}</div></div>
                <div><div className="text-xs text-slate-400">设备</div><div>{selectedPoint.deviceName}</div></div>
                <div><div className="text-xs text-slate-400">通道号</div><div>{selectedPoint.channelNo}</div></div>
                <div><div className="text-xs text-slate-400">区域</div><div>{selectedPoint.areaName ?? '-'}</div></div>
                <div><div className="text-xs text-slate-400">设备状态</div><Tag tone={statusTone(selectedPoint.onlineStatus)}>{statusName(selectedPoint.onlineStatus)}</Tag></div>
              </div>
            ) : <p className="mt-4 text-sm text-slate-400">请选择点位。</p>}
            {capability ? (
              <div className="mt-4 flex flex-wrap gap-1.5">
                <Tag tone={capability.supportsPtz ? 'success' : 'neutral'}>PTZ{capability.supportsPtz ? '' : ' 不支持'}</Tag>
                <Tag tone={capability.requiresAccessCode ? 'warning' : 'info'}>加密{capability.requiresAccessCode ? '' : ' 无需'}</Tag>
                <Tag tone={capability.supportsSdkPlayback ? 'success' : 'neutral'}>回放{capability.supportsSdkPlayback ? '' : ' 不支持'}</Tag>
              </div>
            ) : null}
            <div className="mt-4 flex gap-2">
              <Button tone="secondary" icon={<Camera size={14} />} onClick={() => void captureDevice()} disabled={captureLoading}>{captureLoading ? '抓拍中...' : '设备抓拍'}</Button>
              {selectedPoint ? <Button tone="ghost" onClick={() => navigate(`/alarms?pointId=${selectedPoint.pointId}`)}>查看相关告警</Button> : null}
            </div>
            {captureUrl ? (
              <div className="mt-3">
                <img src={captureUrl} alt="设备抓拍" className="max-h-32 rounded border" />
                <div className="mt-1 text-xs text-slate-400">抓拍图有效期 2 小时</div>
                <Button tone="primary" icon={<ScanFace size={14} />} loading={faceLoading} onClick={() => { void recognizeFace(); }} className="mt-2 w-full">
                  人脸识别
                </Button>
              </div>
            ) : null}
          </Panel>
          {faceResult && (
            <Panel className="p-4">
              <SectionTitle title="人脸识别结果" desc="系统自动识别身份信息" />
              <div className="mt-3 space-y-2">
                {faceResult.recognizedName ? (
                  <>
                    <Field label="识别身份"><div className="text-base font-bold text-[#1F4E79]">{faceResult.recognizedName}</div></Field>
                    <Field label="相似度">
                      <Tag tone={faceResult.similarity >= 0.7 ? 'success' : 'warning'}>
                        {(faceResult.similarity * 100).toFixed(1)}%
                      </Tag>
                    </Field>
                    <Field label="Face ID"><div className="text-xs font-mono text-slate-500">{faceResult.faceId}</div></Field>
                  </>
                ) : (
                  <div className="space-y-2">
                    <div className="flex items-center gap-2 rounded-md border border-orange-100 bg-orange-50 px-3 py-2 text-sm text-orange-700">
                      ⚠ 未匹配到人脸，可能为陌生人或抓拍质量不佳
                    </div>
                    {faceResult.errorNote && (
                      <div className="rounded-md border border-red-100 bg-red-50 px-3 py-2 text-xs text-red-600">
                        {faceResult.errorNote}
                      </div>
                    )}
                  </div>
                )}
                <Field label="记录ID"><div className="text-xs text-slate-400">#{faceResult.id}</div></Field>
              </div>
            </Panel>
          )}
          {capability?.requiresAccessCode ? (
            <AccessCodePanel
              pointId={selectedPointId ?? 0}
              deviceSerial={selectedPoint?.deviceSerial ?? ''}
              accessCodeStatus={capability.accessCodeStatus}
              onSubmitCode={async (pid, code) => { await videoApi.submitAccessCode(pid, code); await loadPreview(pid); }}
              onClearCode={async (pid) => { await videoApi.clearAccessCode(pid); }}
              onEnableEncryption={async (serial) => { await videoApi.enableEncryption(serial); }}
              onDisableEncryption={async (serial) => { await videoApi.disableEncryption(serial); }}
              onSetPassword={async (serial, pwd) => { await videoApi.setEncryptionPassword(serial, pwd); }}
            />
          ) : null}
          {capability ? <PtzPanel enabled={capability.supportsPtz} presets={presets} reason={capability.supportsPtz ? undefined : '该设备不支持云台控制'} onStart={ptzStart} onStop={ptzStop} onPreset={ptzPreset} /> : null}
        </div>
      </div>
    </div>
  );
}
