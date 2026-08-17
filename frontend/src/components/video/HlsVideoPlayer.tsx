import { useEffect, useRef, useState } from 'react';

type HlsModule = typeof import('hls.js');

export default function HlsVideoPlayer({ url }: { url?: string }) {
  const videoRef = useRef<HTMLVideoElement | null>(null);
  const [status, setStatus] = useState<string>('');
  const stallTimer = useRef<number | undefined>(undefined);

  useEffect(() => {
    const video = videoRef.current;
    if (!video || !url) return;
    let destroyed = false;
    let hlsInstance: { destroy: () => void } | undefined;
    let stallRecoveryAttempts = 0;

    const attach = async () => {
      setStatus('loading');
      if (video.canPlayType('application/vnd.apple.mpegurl')) {
        video.src = url;
        setStatus('');
        return;
      }
      try {
        const mod: HlsModule = await import('hls.js');
        const Hls = mod.default;
        if (destroyed) return;
        if (Hls.isSupported()) {
          const hls = new Hls({
            // Live stream configuration for EZVIZ low-latency streams
            liveSyncDurationCount: 2,
            liveMaxLatencyDurationCount: 5,
            liveDurationInfinity: true,
            // Network resilience
            manifestLoadingTimeOut: 15000,
            manifestLoadingMaxRetry: 4,
            manifestLoadingRetryDelay: 1000,
            levelLoadingTimeOut: 15000,
            levelLoadingMaxRetry: 4,
            levelLoadingRetryDelay: 1000,
            // Start position: live edge
            startPosition: -1,
            // More lenient for low-segment-count live streams
            maxBufferLength: 30,
            maxMaxBufferLength: 60,
            // Reduce playlist refresh interval
            manifestLoadingMaxRetryTimeout: 64000,
          });

          hls.on(Hls.Events.ERROR, (_event, data) => {
            if (data.fatal) {
              switch (data.type) {
                case Hls.ErrorTypes.NETWORK_ERROR:
                  setStatus('网络错误，请检查设备加密是否已关闭，或尝试重新提交验证码后刷新页面');
                  break;
                case Hls.ErrorTypes.MEDIA_ERROR:
                  setStatus('媒体解码失败，正在尝试恢复...');
                  hls.recoverMediaError();
                  break;
                default:
                  setStatus(`播放失败: ${data.type} - ${data.details}`);
              }
            } else if (data.type === Hls.ErrorTypes.NETWORK_ERROR) {
              // Non-fatal network error — segment load failed, will retry
              if (stallRecoveryAttempts > 10) {
                setStatus('直播流中断，正在重连...');
                // Force reload the stream source after too many failures
                hls.stopLoad();
                window.setTimeout(() => {
                  if (!destroyed) hls.loadSource(url);
                }, 2000);
                stallRecoveryAttempts = 0;
              }
              stallRecoveryAttempts++;
            }
          });

          hls.loadSource(url);
          hls.attachMedia(video);

          hls.on(Hls.Events.MANIFEST_PARSED, () => {
            setStatus('');
            stallRecoveryAttempts = 0;
            video.play().catch(() => {});
          });

          // Stall detection: if video stops for >8s, reload stream
          const checkStall = () => {
            if (destroyed) return;
            if (!video.paused && video.readyState < 3) {
              stallRecoveryAttempts++;
              if (stallRecoveryAttempts > 4) {
                setStatus('直播流卡顿，正在刷新...');
                hls.stopLoad();
                window.setTimeout(() => {
                  if (!destroyed) hls.loadSource(url);
                }, 1500);
                stallRecoveryAttempts = 0;
              }
            } else {
              stallRecoveryAttempts = 0;
            }
            stallTimer.current = window.setTimeout(checkStall, 2000);
          };
          stallTimer.current = window.setTimeout(checkStall, 3000);

          hlsInstance = hls;
        } else {
          video.src = url;
          setStatus('');
        }
      } catch (e) {
        if (!destroyed) setStatus(`加载播放器失败: ${(e as Error).message}`);
      }
    };

    void attach();
    return () => {
      destroyed = true;
      window.clearTimeout(stallTimer.current);
      hlsInstance?.destroy();
      video.removeAttribute('src');
    };
  }, [url]);

  if (!url) {
    return <div className="flex h-full items-center justify-center text-sm text-slate-400">未加载视频地址</div>;
  }

  return (
    <div className="relative h-full w-full">
      {status && (
        <div className="absolute inset-0 z-10 flex items-center justify-center bg-black/70 text-sm text-yellow-400">
          {status}
        </div>
      )}
      <video ref={videoRef} className="h-full w-full rounded-md bg-black object-cover" controls autoPlay muted playsInline />
    </div>
  );
}
