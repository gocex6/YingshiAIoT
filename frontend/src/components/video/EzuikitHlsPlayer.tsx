import { useEffect, useRef, useState } from 'react';
import HlsVideoPlayer from './HlsVideoPlayer';

type PlayerInstance = {
  play: () => Promise<void>;
  pause: () => boolean;
  destroy: () => boolean;
  setVolume: (v: number) => void;
};

interface HlsPlayerOptions {
  id: string;
  url: string;
  isLive?: boolean;
  retry?: number;
  [key: string]: unknown;
}

type HlsPlayerConstructor = new (options: Partial<HlsPlayerOptions>) => PlayerInstance;

let CachedConstructor: HlsPlayerConstructor | null = null;

function loadConstructor(): Promise<HlsPlayerConstructor | null> {
  return new Promise((resolve) => {
    if (CachedConstructor) return resolve(CachedConstructor);
    import('@ezuikit/player-hls')
      .then((mod) => {
        CachedConstructor = mod.default as HlsPlayerConstructor;
        resolve(CachedConstructor);
      })
      .catch(() => resolve(null));
  });
}

interface EzuikitHlsPlayerProps {
  url: string;
  className?: string;
}

export default function EzuikitHlsPlayer({ url, className = '' }: EzuikitHlsPlayerProps) {
  const containerRef = useRef<HTMLDivElement>(null);
  const playerRef = useRef<PlayerInstance | null>(null);
  const containerId = useRef(`ezuikit-${Math.random().toString(36).slice(2)}`).current;
  const [sdkReady, setSdkReady] = useState<boolean | null>(null);

  useEffect(() => {
    if (!url) return;

    let cancelled = false;

    loadConstructor().then((Ctor) => {
      if (cancelled || !Ctor || !containerRef.current) {
        setSdkReady(false);
        return;
      }

      try {
        playerRef.current?.destroy();
        playerRef.current = new Ctor({
          id: containerId,
          url,
          isLive: true,
        });
        setSdkReady(true);
      } catch {
        setSdkReady(false);
      }
    });

    return () => {
      cancelled = true;
      try { playerRef.current?.destroy(); } catch { /* ignore */ }
      playerRef.current = null;
    };
  }, [url]);

  if (!url) {
    return <HlsVideoPlayer url="" />;
  }

  if (sdkReady === false) {
    return <HlsVideoPlayer url={url} />;
  }

  return (
    <div className={`relative ${className}`}>
      <div
        ref={containerRef}
        id={containerId}
        className="h-full w-full rounded-lg bg-black"
      />
      {sdkReady === null && (
        <div className="absolute inset-0 flex items-center justify-center rounded-lg bg-black/60">
          <span className="text-sm text-white/70">正在加载播放器...</span>
        </div>
      )}
    </div>
  );
}
