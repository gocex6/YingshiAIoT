import { useEffect, useRef, useState } from 'react';

const SDK_URL = '/sdk/ezviz-web-sdk/ezuikit.js';
const SDK_LOAD_TIMEOUT = 15000;

type SdkState = 'idle' | 'loading' | 'loaded' | 'error';

interface SdkPlayer {
  play?: (url: string) => void;
  stop?: () => void;
  destroy?: () => void;
  ptzControl?: {
    start: (params: { direction: string; speed: number }) => void;
    stop: () => void;
  };
  capturePicture?: (callback: (base64: string) => void) => void;
  startPlayback?: (url: string, startTime: string, endTime: string) => void;
  setQuality?: (quality: number) => void;
  openSound?: () => void;
  closeSound?: () => void;
}

declare global {
  interface Window {
    EZUIKit?: {
      EZUIKitPlayer?: new (config: Record<string, unknown>) => SdkPlayer;
    };
    EZUIPlayer?: new (config: Record<string, unknown>) => SdkPlayer;
  }
}

export function useEzvizSdk() {
  const [state, setState] = useState<SdkState>('idle');
  const playerRef = useRef<SdkPlayer | null>(null);

  useEffect(() => {
    return () => {
      try { playerRef.current?.destroy?.(); } catch { /* ignore */ }
    };
  }, []);

  const ensureSdk = (): Promise<void> => {
    if (state === 'loaded') return Promise.resolve();
    if (state === 'loading') {
      return new Promise((resolve, reject) => {
        const start = Date.now();
        const check = setInterval(() => {
          if (window.EZUIKit || (window as unknown as Record<string, unknown>).EZUIPlayer) {
            clearInterval(check);
            setState('loaded');
            resolve();
          } else if (Date.now() - start > SDK_LOAD_TIMEOUT) {
            clearInterval(check);
            reject(new Error('SDK load timeout'));
          }
        }, 200);
      });
    }

    setState('loading');
    return new Promise<void>((resolve, reject) => {
      if (window.EZUIKit || (window as unknown as Record<string, unknown>).EZUIPlayer) {
        setState('loaded');
        resolve();
        return;
      }

      const existing = document.querySelector(`script[src="${SDK_URL}"]`);
      if (existing) {
        setState('loaded');
        resolve();
        return;
      }

      const script = document.createElement('script');
      script.src = SDK_URL;
      script.async = true;

      const timeout = setTimeout(() => {
        setState('error');
        reject(new Error('SDK script load timeout'));
      }, SDK_LOAD_TIMEOUT);

      script.onload = () => {
        clearTimeout(timeout);
        setState('loaded');
        resolve();
      };

      script.onerror = () => {
        clearTimeout(timeout);
        setState('error');
        reject(new Error('Failed to load Ezviz Web SDK'));
      };

      document.head.appendChild(script);
    });
  };

  const createPlayer = (containerId: string, config: Record<string, unknown>): SdkPlayer => {
    const EZUIKit = window.EZUIKit;
    const EZUIPlayer = (window as unknown as Record<string, unknown>).EZUIPlayer as typeof window.EZUIPlayer;

    if (EZUIKit?.EZUIKitPlayer) {
      const player = new EZUIKit.EZUIKitPlayer({ id: containerId, ...config });
      playerRef.current = player;
      return player;
    }
    if (EZUIPlayer) {
      const player = new EZUIPlayer({ id: containerId, ...config });
      playerRef.current = player;
      return player;
    }
    throw new Error('EZUIKit or EZUIPlayer not found on window');
  };

  const destroyPlayer = () => {
    try { playerRef.current?.destroy?.(); } catch { /* ignore */ }
    playerRef.current = null;
  };

  return { state, playerRef, ensureSdk, createPlayer, destroyPlayer };
}
