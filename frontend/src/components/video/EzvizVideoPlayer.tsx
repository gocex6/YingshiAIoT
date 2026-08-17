import { useEffect, useRef, useState } from 'react';
import HlsVideoPlayer from './HlsVideoPlayer';

interface EzvizVideoPlayerProps {
  containerId: string;
  deviceSerial: string;
  channelNo: number;
  accessToken: string;
  mode: 'live' | 'playback';
  quality?: number;
  playbackStartTime?: string;
  playbackEndTime?: string;
  hlsUrl?: string;
  className?: string;
  onReady?: () => void;
  onError?: (error: string) => void;
}

export default function EzvizVideoPlayer({
  containerId,
  deviceSerial,
  channelNo,
  accessToken,
  mode,
  quality = 1,
  playbackStartTime,
  playbackEndTime,
  hlsUrl,
  className = '',
  onReady,
  onError,
}: EzvizVideoPlayerProps) {
  const containerRef = useRef<HTMLDivElement>(null);
  const [sdkError, setSdkError] = useState(false);

  useEffect(() => {
    if (sdkError) return;

    const SdkPlayer = window.EZUIKit?.EZUIKitPlayer;
    if (!SdkPlayer) {
      setSdkError(true);
      return;
    }

    try {
      let url: string;
      if (mode === 'live') {
        url = `ezopen://open.ys7.com/${deviceSerial}/${channelNo}.live`;
      } else {
        const begin = playbackStartTime?.replace(/[-:T]/g, '').slice(0, 14) ?? '';
        const end = playbackEndTime?.replace(/[-:T]/g, '').slice(0, 14) ?? '';
        url = `ezopen://open.ys7.com/${deviceSerial}/${channelNo}.rec?begin=${begin}&end=${end}`;
      }

      const player = new SdkPlayer({
        id: containerId,
        accessToken,
        url,
        quality,
        width: '100%',
        height: '100%',
        header: ['capturePicture', 'zoom'],
        handleSuccess: () => onReady?.(),
        handleError: (err: unknown) => {
          const msg = typeof err === 'string' ? err : (err as Error)?.message ?? 'SDK player error';
          setSdkError(true);
          onError?.(msg);
        },
      });

      return () => {
        try { (player as { destroy?: () => void })?.destroy?.(); } catch { /* ignore */ }
      };
    } catch (e) {
      setSdkError(true);
      onError?.((e as Error).message);
    }
  }, [sdkError]);

  if (sdkError && hlsUrl) {
    return <HlsVideoPlayer url={hlsUrl} />;
  }

  if (sdkError) {
    return (
      <div className={`flex items-center justify-center rounded-lg border border-dashed border-slate-300 bg-slate-50 ${className}`}>
        <span className="text-sm text-slate-400">SDK 不可用，且无 HLS 回退地址</span>
      </div>
    );
  }

  return (
    <div
      ref={containerRef}
      id={containerId}
      className={`rounded-lg bg-black ${className}`}
    />
  );
}
