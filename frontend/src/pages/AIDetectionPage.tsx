import { useCallback, useEffect, useRef, useState } from 'react';
import clsx from 'clsx';
import { Activity, AlertTriangle, Camera, HardHat, RefreshCw, Shield } from 'lucide-react';
import { aiModelApi, videoApi } from '../lib/api';
import { statusName, statusTone } from '../lib/runtime';
import type { AiModelDetection, PointCapabilityResponse, VideoPoint } from '../types';
import { Button, ErrorBanner, Panel, SectionTitle, Tag, Toolbar } from '../components/ui';
import AIDetectionOverlay from '../components/video/AIDetectionOverlay';
import HlsVideoPlayer from '../components/video/HlsVideoPlayer';

/** 检测帧间隔（毫秒） */
const DETECT_INTERVAL_MS = 1000;

export default function AIDetectionPage() {
  // 点位
  const [points, setPoints] = useState<VideoPoint[]>([]);
  const [selectedPointId, setSelectedPointId] = useState<number>();
  const [hlsUrl, setHlsUrl] = useState<string>('');

  // 检测状态
  const [detecting, setDetecting] = useState(false);
  const [detections, setDetections] = useState<AiModelDetection[]>([]);
  const [inferenceMs, setInferenceMs] = useState(0);
  const [modelOnline, setModelOnline] = useState(false);
  const [error, setError] = useState('');

  // 统计
  const [stats, setStats] = useState({ helmet: 0, noHelmet: 0, vest: 0, noVest: 0 });
  const [totalFrames, setTotalFrames] = useState(0);
  const [confThreshold, setConfThreshold] = useState(0.5);

  const detectTimerRef = useRef<ReturnType<typeof setInterval> | undefined>(undefined);

  // -----------------------------------------------------------------------
  // 加载点位 & 检查模型服务
  // -----------------------------------------------------------------------
  useEffect(() => {
    videoApi.points()
      .then((data) => {
        setPoints(data);
        if (data[0]) setSelectedPointId(data[0].pointId);
      })
      .catch((e) => setError((e as Error).message));

    aiModelApi.health()
      .then((res) => setModelOnline(res.model_loaded ?? false))
      .catch(() => setModelOnline(false));
  }, []);

  // -----------------------------------------------------------------------
  // 切换点位 → 加载 HLS 地址
  // -----------------------------------------------------------------------
  useEffect(() => {
    if (!selectedPointId) return;
    setError('');
    setDetections([]);
    stopDetection();

    const url = videoApi.streamUrl(selectedPointId);
    setHlsUrl(url);
  }, [selectedPointId]);

  // -----------------------------------------------------------------------
  // 使用萤石抓拍 API 获取帧（避免 Canvas CORS 黑屏问题）
  // -----------------------------------------------------------------------
  const runDetection = useCallback(async () => {
    const point = points.find((p) => p.pointId === selectedPointId);
    if (!point) return;

    try {
      // 调用后端抓拍 API 获取摄像头实时画面
      const capture = await videoApi.capture(point.deviceSerial, point.channelNo, 1);
      if (!capture.picUrl) return;

      // 将抓拍图片 URL 发送给 Python AI 服务进行检测
      const result = await aiModelApi.detect(undefined, capture.picUrl, confThreshold);
      setDetections(result.detections);
      setInferenceMs(result.inference_ms);
      setTotalFrames((n) => n + 1);

      let helmet = 0, noHelmet = 0, vest = 0, noVest = 0;
      for (const d of result.detections) {
        switch (d.class) {
          case 'helmet': helmet++; break;
          case 'no-helmet': noHelmet++; break;
          case 'vest': vest++; break;
          case 'no-vest': noVest++; break;
        }
      }
      setStats({ helmet, noHelmet, vest, noVest });
    } catch (e) {
      // 静默处理 — 单帧失败不影响循环
    }
  }, [points, selectedPointId]);

  // -----------------------------------------------------------------------
  // 启停检测循环
  // -----------------------------------------------------------------------
  const startDetection = useCallback(() => {
    if (!modelOnline) {
      setError('AI 模型服务未连接，请先启动 Python AI 推理服务 (端口 8000)');
      return;
    }
    setDetecting(true);
    setError('');
    // 立即执行一次
    void runDetection();
    detectTimerRef.current = setInterval(() => {
      void runDetection();
    }, DETECT_INTERVAL_MS);
  }, [modelOnline, runDetection]);

  const stopDetection = useCallback(() => {
    setDetecting(false);
    if (detectTimerRef.current) {
      clearInterval(detectTimerRef.current);
      detectTimerRef.current = undefined;
    }
  }, []);

  // 组件卸载时清理
  useEffect(() => {
    return () => {
      if (detectTimerRef.current) clearInterval(detectTimerRef.current);
    };
  }, []);


  // -----------------------------------------------------------------------
  const selectedPoint = points.find((p) => p.pointId === selectedPointId);
  const violationCount = stats.noHelmet + stats.noVest;
  const hasViolations = violationCount > 0;

  return (
    <div className="space-y-4">
      {/* 顶部工具栏 */}
      <Toolbar>
        <SectionTitle title="AI 实时检测" desc="使用本地 YOLO 模型对实时视频流进行安全帽和反光衣识别。" />
        <div className="ml-auto flex items-center gap-4">
          {/* 置信度滑块 */}
          <div className="flex items-center gap-2 rounded-md border border-slate-200 bg-white px-3 py-1.5 text-xs">
            <span className="text-slate-500 whitespace-nowrap">
              阈值: <span className="font-bold text-slate-800">{confThreshold.toFixed(2)}</span>
            </span>
            <input
              type="range"
              min="0.1"
              max="0.9"
              step="0.05"
              value={confThreshold}
              onChange={(e) => setConfThreshold(Number(e.target.value))}
              className="h-3 w-20 cursor-pointer accent-[#2F80ED]"
            />
            <span className="text-slate-400">低</span>
            <span className="text-slate-400">高</span>
          </div>
          <Tag tone={modelOnline ? 'success' : 'danger'}>
            {modelOnline ? '🟢 AI 模型在线' : '🔴 AI 模型离线'}
          </Tag>
          {!detecting ? (
            <Button icon={<Camera size={16} />} onClick={startDetection}>
              开始检测
            </Button>
          ) : (
            <Button tone="danger" icon={<Activity size={16} />} onClick={stopDetection}>
              停止检测
            </Button>
          )}
          <Button
            tone="secondary"
            icon={<RefreshCw size={16} />}
            onClick={() => aiModelApi.health().then((r) => setModelOnline(r.model_loaded ?? false)).catch(() => setModelOnline(false))}
          >
            刷新状态
          </Button>
        </div>
      </Toolbar>
      <ErrorBanner message={error} />

      {/* 主体：点位树 + 视频 + 检测面板 */}
      <div className="grid grid-cols-[220px_1fr_300px] gap-4">
        {/* 左侧：点位树 */}
        <Panel className="max-h-[calc(100vh-180px)] overflow-auto p-4">
          <SectionTitle title="视频点位" desc="选择检测点位" />
          <div className="mt-4 space-y-1.5">
            {points.map((point) => (
              <button
                key={point.pointId}
                onClick={() => setSelectedPointId(point.pointId)}
                className={clsx(
                  'w-full rounded-md border px-3 py-2.5 text-left text-sm transition',
                  selectedPointId === point.pointId
                    ? 'border-[#2F80ED] bg-blue-50 text-[#1F4E79]'
                    : 'border-slate-200 hover:bg-slate-50',
                )}
              >
                <div className="font-medium truncate">{point.pointName}</div>
                <div className="mt-0.5 truncate text-xs text-slate-400">{point.deviceName}</div>
              </button>
            ))}
          </div>
        </Panel>

        {/* 中央：视频 + 检测叠加层 */}
        <Panel className="overflow-hidden p-0">
          <div id="ai-detect-video" className="relative aspect-video w-full bg-black">
            {hlsUrl ? (
              <>
                <HlsVideoPlayer url={hlsUrl} />
                <AIDetectionOverlay detections={detections} />
                {/* 推理耗时 */}
                {detecting && inferenceMs > 0 && (
                  <div className="pointer-events-none absolute right-3 top-3 z-20 rounded-md bg-black/60 px-2.5 py-1.5 text-xs text-white">
                    推理: {inferenceMs.toFixed(0)} ms | 帧 #{totalFrames}
                  </div>
                )}
                {/* 违规闪烁警告 */}
                {hasViolations && detecting && (
                  <div className="pointer-events-none absolute left-3 top-3 z-20 flex items-center gap-2 rounded-md bg-red-600/90 px-3 py-1.5 text-sm font-bold text-white animate-pulse">
                    <AlertTriangle size={16} />
                    {violationCount} 处违规
                  </div>
                )}
              </>
            ) : (
              <div className="flex h-full items-center justify-center text-sm text-slate-400">
                请从左侧选择一个点位
              </div>
            )}
          </div>
        </Panel>

        {/* 右侧：检测统计面板 */}
        <div className="space-y-4">
          {/* 点位信息 */}
          <Panel className="p-4">
            <SectionTitle title="当前点位" />
            {selectedPoint ? (
              <div className="mt-3 space-y-2 text-sm">
                <div className="text-xs text-slate-400">点位名称</div>
                <div className="font-semibold text-slate-900">{selectedPoint.pointName}</div>
                <div className="text-xs text-slate-400 mt-1">设备</div>
                <div className="text-slate-600">{selectedPoint.deviceName}</div>
                <div className="text-xs text-slate-400 mt-1">状态</div>
                <Tag tone={statusTone(selectedPoint.onlineStatus)}>{statusName(selectedPoint.onlineStatus)}</Tag>
              </div>
            ) : (
              <p className="mt-3 text-sm text-slate-400">未选择点位</p>
            )}
          </Panel>

          {/* 实时检测统计 */}
          <Panel className="p-4">
            <SectionTitle title="实时检测统计" desc={detecting ? '检测中...' : '已停止'} />
            <div className="mt-4 grid grid-cols-2 gap-3">
              {/* 安全帽 */}
              <div className="rounded-md border border-green-200 bg-green-50 p-3 text-center">
                <div className="flex items-center justify-center gap-1 text-xs text-green-700">
                  <HardHat size={14} /> 安全帽
                </div>
                <div className="mt-1 text-2xl font-bold text-green-700">{stats.helmet}</div>
              </div>
              {/* 未戴安全帽 */}
              <div className="rounded-md border border-red-200 bg-red-50 p-3 text-center">
                <div className="flex items-center justify-center gap-1 text-xs text-red-700">
                  <AlertTriangle size={14} /> 未戴安全帽
                </div>
                <div className="mt-1 text-2xl font-bold text-red-700">{stats.noHelmet}</div>
              </div>
              {/* 反光衣 */}
              <div className="rounded-md border border-blue-200 bg-blue-50 p-3 text-center">
                <div className="flex items-center justify-center gap-1 text-xs text-blue-700">
                  <Shield size={14} /> 反光衣
                </div>
                <div className="mt-1 text-2xl font-bold text-blue-700">{stats.vest}</div>
              </div>
              {/* 未穿反光衣 */}
              <div className="rounded-md border border-orange-200 bg-orange-50 p-3 text-center">
                <div className="flex items-center justify-center gap-1 text-xs text-orange-700">
                  <AlertTriangle size={14} /> 未穿反光衣
                </div>
                <div className="mt-1 text-2xl font-bold text-orange-700">{stats.noVest}</div>
              </div>
            </div>
            {/* 汇总 */}
            <div className="mt-4 rounded-md bg-slate-50 p-3">
              <div className="flex items-center justify-between text-sm">
                <span className="text-slate-500">检测帧数</span>
                <span className="font-bold text-slate-900">{totalFrames}</span>
              </div>
              <div className="mt-1 flex items-center justify-between text-sm">
                <span className="text-slate-500">总检测数</span>
                <span className="font-bold text-slate-900">{detections.length}</span>
              </div>
              <div className="mt-1 flex items-center justify-between text-sm">
                <span className="text-slate-500">违规数</span>
                <span className={clsx('font-bold', hasViolations ? 'text-red-600' : 'text-green-600')}>
                  {violationCount}
                </span>
              </div>
              {inferenceMs > 0 && (
                <div className="mt-1 flex items-center justify-between text-sm">
                  <span className="text-slate-500">推理耗时</span>
                  <span className="text-slate-700">{inferenceMs.toFixed(0)} ms</span>
                </div>
              )}
            </div>
          </Panel>

          {/* 检测结果列表 */}
          <Panel className="max-h-48 overflow-auto p-4">
            <SectionTitle title="最近检测结果" />
            {detections.length > 0 ? (
              <div className="mt-3 space-y-2">
                {detections.map((det, i) => (
                  <div
                    key={i}
                    className="flex items-center justify-between rounded-md border border-slate-100 px-3 py-2 text-xs"
                  >
                    <span className="font-medium text-slate-700 truncate max-w-[140px]">
                      {det.class === 'helmet' ? '⛑️ 安全帽' :
                       det.class === 'no-helmet' ? '⚠️ 未戴安全帽' :
                       det.class === 'vest' ? '🦺 反光衣' :
                       det.class === 'no-vest' ? '⚠️ 未穿反光衣' : det.class}
                    </span>
                    <Tag tone={det.class.includes('no-') ? 'danger' : 'success'}>
                      {(det.conf * 100).toFixed(0)}%
                    </Tag>
                  </div>
                ))}
              </div>
            ) : (
              <p className="mt-3 text-sm text-slate-400">
                {detecting ? '等待检测结果...' : '点击"开始检测"启动 AI 识别'}
              </p>
            )}
          </Panel>
        </div>
      </div>
    </div>
  );
}
