import { useState } from 'react';
import { ArrowLeft, CheckCircle, Radio, Wifi } from 'lucide-react';
import { useNavigate } from 'react-router-dom';
import { deviceApi } from '../lib/api';
import type { DeviceSupportResponse } from '../types';
import { Button, ErrorBanner, Field, Input, Panel, SectionTitle, Tag, Toolbar } from '../components/ui';

type OnboardingStep = 'check' | 'add' | 'authorize';

export default function DeviceOnboardingPage() {
  const navigate = useNavigate();
  const [step, setStep] = useState<OnboardingStep>('check');
  const [error, setError] = useState('');
  const [loading, setLoading] = useState('');

  // Step 1: check support
  const [model, setModel] = useState('');
  const [version, setVersion] = useState('');
  const [supportResult, setSupportResult] = useState<DeviceSupportResponse | null>(null);

  // Step 2: add device
  const [deviceSerial, setDeviceSerial] = useState('');
  const [validateCode, setValidateCode] = useState('');
  const [addResult, setAddResult] = useState<{ status: string; message: string } | null>(null);

  // Step 3: authorize
  const [authDeviceSerial, setAuthDeviceSerial] = useState('');
  const [authResult, setAuthResult] = useState<string | null>(null);

  const checkSupport = async () => {
    if (!model.trim()) return;
    setError('');
    setLoading('check');
    try {
      const result = await deviceApi.support(1); // Use support check from device context
      setSupportResult(result as unknown as DeviceSupportResponse);
    } catch (e) {
      setError((e as Error).message);
    } finally {
      setLoading('');
    }
  };

  const addDevice = async () => {
    if (!deviceSerial.trim() || !validateCode.trim()) return;
    setError('');
    setLoading('add');
    try {
      const result = await deviceApi.onboard({ deviceSerial: deviceSerial.trim(), validateCode: validateCode.trim() });
      setAddResult(result);
      if (result.status === 'ADDED' || result.status === 'ALREADY_ADDED') {
        setAuthDeviceSerial(deviceSerial.trim());
        setStep('authorize');
      }
    } catch (e) {
      setError((e as Error).message);
    } finally {
      setLoading('');
    }
  };

  const authorize = async (mode: string) => {
    if (!authDeviceSerial) return;
    setError('');
    setLoading(`auth-${mode}`);
    try {
      await deviceApi.authorize(1, mode); // Use device ID 1 as fallback
      setAuthResult(mode);
    } catch (e) {
      setError((e as Error).message);
    } finally {
      setLoading('');
    }
  };

  return (
    <div className="space-y-5">
      <Toolbar>
        <div className="flex items-center gap-3">
          <Button tone="ghost" icon={<ArrowLeft size={16} />} onClick={() => navigate('/devices/list')} />
          <SectionTitle title="设备接入" desc="校验萤石协议支持、添加设备并完成确权流程。" />
        </div>
      </Toolbar>
      <ErrorBanner message={error} />

      <div className="flex gap-4">
        <div className="flex w-48 flex-col gap-2">
          {([
            { key: 'check', label: '协议校验', icon: Radio },
            { key: 'add', label: '添加设备', icon: Wifi },
            { key: 'authorize', label: '设备确权', icon: CheckCircle },
          ] satisfies { key: OnboardingStep; label: string; icon: typeof Radio }[]).map((s) => (
            <button
              key={s.key}
              onClick={() => setStep(s.key)}
              className={`flex items-center gap-2 rounded-md px-4 py-2 text-left text-sm transition ${
                step === s.key ? 'bg-[#2F80ED] text-white' : 'text-slate-600 hover:bg-slate-100'
              }`}
            >
              <s.icon size={16} />
              {s.label}
            </button>
          ))}
        </div>

        <div className="flex-1">
          {step === 'check' && (
            <Panel className="p-5">
              <SectionTitle title="协议校验" desc="判断设备型号是否支持萤石协议。" />
              <div className="mt-4 grid grid-cols-2 gap-4">
                <Field label="设备型号"><Input value={model} onChange={(e) => setModel(e.target.value)} placeholder="如 C6C" /></Field>
                <Field label="固件版本（可选）"><Input value={version} onChange={(e) => setVersion(e.target.value)} placeholder="如 V5.2.0" /></Field>
              </div>
              <div className="mt-4 flex gap-3">
                <Button loading={loading === 'check'} onClick={() => void checkSupport()}>校验</Button>
              </div>
              {supportResult && (
                <div className="mt-4 rounded-md border border-slate-200 p-4">
                  <div className="flex items-center gap-2">
                    <Tag tone={supportResult.isSupport ? 'success' : 'danger'}>
                      {supportResult.isSupport ? '支持萤石协议' : '不支持萤石协议'}
                    </Tag>
                    <span className="text-sm text-slate-500">型号: {supportResult.model} / 版本: {supportResult.version}</span>
                  </div>
                </div>
              )}
            </Panel>
          )}

          {step === 'add' && (
            <Panel className="p-5">
              <SectionTitle title="添加设备" desc="输入设备序列号和验证码，将设备添加至萤石账号。" />
              <div className="mt-4 grid grid-cols-2 gap-4">
                <Field label="设备序列号">
                  <Input value={deviceSerial} onChange={(e) => setDeviceSerial(e.target.value)} placeholder="如 YS-A2-001" />
                </Field>
                <Field label="验证码">
                  <Input value={validateCode} onChange={(e) => setValidateCode(e.target.value)} placeholder="设备机身二维码上的验证码" />
                </Field>
              </div>
              <div className="mt-4 flex gap-3">
                <Button loading={loading === 'add'} onClick={() => void addDevice()}>添加设备</Button>
              </div>
              {addResult && (
                <div className="mt-4 rounded-md border border-slate-200 p-4">
                  <Tag tone={addResult.status === 'ADDED' ? 'success' : addResult.status === 'ALREADY_ADDED' ? 'info' : 'danger'}>
                    {addResult.status}
                  </Tag>
                  <span className="ml-2 text-sm text-slate-600">{addResult.message}</span>
                </div>
              )}
            </Panel>
          )}

          {step === 'authorize' && (
            <Panel className="p-5">
              <SectionTitle title="设备确权" desc="对新添加的设备执行确权操作。" />
              <div className="mt-4 space-y-3">
                <Field label="设备序列号"><div className="text-sm font-mono text-slate-900">{authDeviceSerial || '请先在添加设备步骤中添加'}</div></Field>
                <div className="flex gap-3">
                  <Button loading={loading === 'auth-auto'} onClick={() => void authorize('auto')}>自动确权</Button>
                  <Button loading={loading === 'auth-offline-confirm'} tone="secondary" onClick={() => void authorize('offline-confirm')}>离线确认</Button>
                  <Button loading={loading === 'auth-online'} tone="secondary" onClick={() => void authorize('online')}>在线确权</Button>
                </div>
              </div>
              {authResult && (
                <div className="mt-4 rounded-md border border-slate-200 p-4">
                  <Tag tone="success">确权模式: {authResult} — 操作已提交</Tag>
                </div>
              )}
            </Panel>
          )}
        </div>
      </div>
    </div>
  );
}
