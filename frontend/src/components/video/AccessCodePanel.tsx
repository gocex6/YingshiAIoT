import { useState } from 'react';
import { Key, Lock, Shield, Unlock } from 'lucide-react';
import { Button, ErrorBanner, Field, Input, Panel } from '../ui';

interface AccessCodePanelProps {
  pointId: number;
  deviceSerial: string;
  accessCodeStatus: string;
  onSubmitCode: (pointId: number, code: string) => Promise<void>;
  onClearCode: (pointId: number) => Promise<void>;
  onEnableEncryption?: (deviceSerial: string) => Promise<void>;
  onDisableEncryption?: (deviceSerial: string) => Promise<void>;
  onSetPassword?: (deviceSerial: string, password: string) => Promise<void>;
}

export default function AccessCodePanel({
  pointId,
  deviceSerial,
  accessCodeStatus,
  onSubmitCode,
  onClearCode,
  onEnableEncryption,
  onDisableEncryption,
  onSetPassword,
}: AccessCodePanelProps) {
  const [code, setCode] = useState('');
  const [password, setPassword] = useState('');
  const [loading, setLoading] = useState('');
  const [error, setError] = useState('');

  const handleSubmit = async () => {
    if (!code.trim()) return;
    setError('');
    setLoading('submit');
    try {
      await onSubmitCode(pointId, code.trim());
      setCode('');
    } catch (e) {
      setError((e as Error).message);
    } finally {
      setLoading('');
    }
  };

  const handleClear = async () => {
    setError('');
    setLoading('clear');
    try {
      await onClearCode(pointId);
    } catch (e) {
      setError((e as Error).message);
    } finally {
      setLoading('');
    }
  };

  const statusTone = accessCodeStatus === 'VALID' ? 'success' : accessCodeStatus === 'EXPIRED' ? 'warning' : accessCodeStatus === 'NOT_REQUIRED' ? 'info' : 'danger';
  const statusLabel = accessCodeStatus === 'VALID' ? '验证通过' : accessCodeStatus === 'EXPIRED' ? '已过期' : accessCodeStatus === 'NOT_REQUIRED' ? '无需验证' : '未设置';

  return (
    <div className="space-y-4">
      <ErrorBanner message={error} />

      {/* Access Code Session */}
      <Panel className="p-4">
        <div className="flex items-center gap-2 text-sm font-semibold text-slate-700">
          <Key size={16} />
          <span>播放验证码（会话级）</span>
          <span className={`ml-auto rounded-full px-2 py-0.5 text-xs border ${accessCodeStatus === 'VALID' ? 'border-green-200 bg-green-50 text-green-700' : accessCodeStatus === 'EXPIRED' ? 'border-orange-200 bg-orange-50 text-orange-700' : 'border-slate-200 bg-slate-50 text-slate-500'}`}>{statusLabel}</span>
        </div>
        <div className="mt-3 space-y-3">
          <Field label="接入码">
            <Input
              type="password"
              value={code}
              onChange={(e) => setCode(e.target.value)}
              placeholder="输入设备接入码"
            />
          </Field>
          <div className="flex gap-2">
            <Button loading={loading === 'submit'} onClick={() => void handleSubmit()} icon={<Lock size={14} />}>提交验证</Button>
            <Button tone="secondary" loading={loading === 'clear'} onClick={() => void handleClear()} icon={<Unlock size={14} />}>清除</Button>
          </div>
        </div>
      </Panel>

      {/* Device Encryption Management */}
      <Panel className="p-4">
        <div className="flex items-center gap-2 text-sm font-semibold text-slate-700">
          <Shield size={16} />
          <span>视频加密管理（设备级）</span>
        </div>
        <div className="mt-3 space-y-3">
          <Field label="加密密码">
            <Input
              type="password"
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              placeholder="设置新加密密码"
            />
          </Field>
          <div className="flex gap-2">
            {onEnableEncryption ? (
              <Button tone="secondary" onClick={() => void onEnableEncryption(deviceSerial).catch((e) => setError(e.message))}>开启加密</Button>
            ) : null}
            {onDisableEncryption ? (
              <Button tone="secondary" onClick={() => void onDisableEncryption(deviceSerial).catch((e) => setError(e.message))}>关闭加密</Button>
            ) : null}
            {onSetPassword ? (
              <Button onClick={() => { if (password.trim()) void onSetPassword(deviceSerial, password.trim()).catch((e) => setError(e.message)); }}>设置密码</Button>
            ) : null}
          </div>
        </div>
      </Panel>
    </div>
  );
}
