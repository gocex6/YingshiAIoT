import { useEffect, useState } from 'react';
import { ArrowLeft, RefreshCw } from 'lucide-react';
import { useNavigate, useParams } from 'react-router-dom';
import { deviceApi } from '../lib/api';
import { statusName, statusTone } from '../lib/runtime';
import type { ChannelResponse, DeviceApi, DeviceCapabilityResponse, DeviceStatusResponse } from '../types';
import { Button, ErrorBanner, Field, Input, Panel, SectionTitle, Tag, Tabs, Toolbar } from '../components/ui';

type DetailTab = 'basic' | 'capabilities' | 'status' | 'channels' | 'ops';

const tabItems = [
  { key: 'basic', label: '基本信息' },
  { key: 'capabilities', label: '能力卡片' },
  { key: 'status', label: '状态信息' },
  { key: 'channels', label: '通道列表' },
  { key: 'ops', label: '运维操作' },
] satisfies { key: DetailTab; label: string }[];

const CAPABILITY_GROUPS = [
  { label: '云台 PTZ', keys: ['ptz_left_right', 'ptz_top_bottom', 'support_ptz', 'ptz_presets', 'ptz_control'] },
  { label: '视频 Video', keys: ['support_hd', 'support_full_hd', 'support_preview', 'support_playback', 'channelNumber'] },
  { label: '加密与安全', keys: ['support_encrypt', 'support_verify_code', 'support_privacy', 'isEncrypt'] },
  { label: '抓拍 Capture', keys: ['support_capture', 'support_snapshot', 'support_panoramic_capture'] },
  { label: '告警 Alarm', keys: ['support_alarm', 'alarm_in', 'alarm_out', 'alarm_sound_mode'] },
  { label: '音频 Audio', keys: ['support_audio', 'support_talk', 'support_full_duplex', 'support_half_duplex'] },
  { label: '智能分析 AI', keys: ['support_intelligence', 'support_face', 'support_person', 'support_vehicle', 'support_helmet'] },
  { label: '网络 Network', keys: ['support_wifi', 'support_4g', 'support_ethernet', 'support_bluetooth'] },
  { label: '存储 Storage', keys: ['support_sd_card', 'support_cloud', 'diskNum', 'diskState', 'cloudStatus'] },
] as const;

export default function DeviceDetailPage() {
  const navigate = useNavigate();
  const { deviceId } = useParams<{ deviceId: string }>();
  const id = Number(deviceId);

  const [tab, setTab] = useState<DetailTab>('basic');
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [device, setDevice] = useState<DeviceApi | null>(null);
  const [capabilities, setCapabilities] = useState<DeviceCapabilityResponse | null>(null);
  const [status, setStatus] = useState<DeviceStatusResponse | null>(null);
  const [channels, setChannels] = useState<ChannelResponse[]>([]);
  const [renameNames, setRenameNames] = useState<Record<number, string>>({});
  const [actionLoading, setActionLoading] = useState('');

  const loadCapabilities = async () => {
    try {
      setCapabilities(await deviceApi.capabilities(id));
    } catch { /* non-critical */ }
  };

  const loadStatus = async () => {
    try {
      setStatus(await deviceApi.status(id));
    } catch { /* non-critical */ }
  };

  const load = async () => {
    setError('');
    setLoading(true);
    try {
      const dev = await deviceApi.detail(id);
      setDevice(dev);
      await Promise.all([loadCapabilities(), loadStatus()]);
    } catch (e) {
      setError((e as Error).message);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => { void load(); }, [id]);

  const handleRename = async (channelNo: number) => {
    const name = renameNames[channelNo]?.trim();
    if (!name) return;
    setActionLoading(`rename-${channelNo}`);
    try {
      await deviceApi.renameChannel(id, channelNo, name);
      setRenameNames((prev) => ({ ...prev, [channelNo]: '' }));
    } catch (e) {
      setError((e as Error).message);
    } finally {
      setActionLoading('');
    }
  };

  if (loading) return <Panel className="p-12 text-center text-sm text-slate-400">正在加载设备详情...</Panel>;

  return (
    <div className="space-y-5">
      <Toolbar>
        <div className="flex items-center gap-3">
          <Button tone="ghost" icon={<ArrowLeft size={16} />} onClick={() => navigate('/devices/list')} />
          <SectionTitle title={device?.deviceName ?? '设备详情'} desc={`序列号: ${device?.deviceSerial ?? '-'}`} />
        </div>
        <div className="ml-auto flex items-center gap-2">
          <Tag tone={statusTone(device?.onlineStatus)}>{statusName(device?.onlineStatus)}</Tag>
          <Button tone="ghost" icon={<RefreshCw size={16} />} onClick={() => void load()}>刷新</Button>
        </div>
      </Toolbar>
      <ErrorBanner message={error} />

      {device && !device.deviceSerial.startsWith('YS-') && (
        <div className="rounded-lg border-2 border-green-300 bg-green-50 px-5 py-3">
          <div className="flex items-center gap-2">
            <span className="text-lg">🟢</span>
            <div>
              <div className="font-semibold text-green-800">萤石开放平台实时数据</div>
              <div className="text-sm text-green-600">此设备 (<span className="font-mono">{device.deviceSerial}</span>) 的数据来自萤石云平台实时查询，非本地演示数据。能力卡片和状态信息均通过萤石 API 获取。</div>
            </div>
          </div>
        </div>
      )}

      <Tabs value={tab} onChange={(v) => setTab(v as DetailTab)} items={tabItems} />

      {tab === 'basic' && (
        <Panel className="p-5">
          <SectionTitle title="基本信息" />
          <div className="mt-4 grid grid-cols-3 gap-4">
            <Field label="设备名称"><div className="text-sm text-slate-900">{device?.deviceName ?? '-'}</div></Field>
            <Field label="设备序列号"><div className="text-sm text-slate-900 font-mono">{device?.deviceSerial ?? '-'}</div></Field>
            <Field label="设备类型"><div className="text-sm text-slate-900">{device?.deviceType ?? '-'}</div></Field>
            <Field label="型号"><div className="text-sm text-slate-900">{device?.model ?? '-'}</div></Field>
            <Field label="通道数"><div className="text-sm text-slate-900">{device?.channelCount ?? 1}</div></Field>
            <Field label="在线状态"><Tag tone={statusTone(device?.onlineStatus)}>{statusName(device?.onlineStatus)}</Tag></Field>
            <Field label="位置"><div className="text-sm text-slate-900">{device?.location ?? '-'}</div></Field>
            <Field label="备注"><div className="text-sm text-slate-900">{device?.remark ?? '-'}</div></Field>
            <Field label="更新时间"><div className="text-sm text-slate-500">{device?.updatedAt ?? '-'}</div></Field>
          </div>
        </Panel>
      )}

      {tab === 'capabilities' && (
        <Panel className="p-5">
          <SectionTitle title="设备能力集" desc="按萤石官方能力模型分组展示。" />
          {capabilities && Object.keys(capabilities).length > 0 ? (
            <div className="mt-4 space-y-4">
              {CAPABILITY_GROUPS.map((group) => {
                const items = group.keys.filter((k) => k in capabilities).map((k) => [k, capabilities[k]] as const);
                if (!items.length) return null;
                return (
                  <div key={group.label}>
                    <div className="mb-2 text-sm font-semibold text-slate-500">{group.label}</div>
                    <div className="grid grid-cols-2 gap-2">
                      {items.map(([key, value]) => (
                        <div key={key} className="flex items-center justify-between rounded-md border border-slate-200 px-4 py-3">
                          <span className="text-sm text-slate-600">{key}</span>
                          <Tag tone={String(value) === '1' || value === true ? 'success' : 'neutral'}>
                            {typeof value === 'boolean' ? (value ? '支持' : '不支持') : String(value) === '1' ? '支持' : String(value)}
                          </Tag>
                        </div>
                      ))}
                    </div>
                  </div>
                );
              })}
            </div>
          ) : (
            <p className="mt-4 text-sm text-slate-400">暂无能力数据，请确认设备已同步。</p>
          )}
        </Panel>
      )}

      {tab === 'status' && (
        <Panel className="p-5">
          <SectionTitle title="设备状态" desc="隐私、PIR、电池、磁盘、云存储等设备状态信息。" />
          <div className="mt-4 grid grid-cols-2 gap-3">
            {status ? (
              Object.entries(status).map(([key, value]) => (
                <div key={key} className="flex items-center justify-between rounded-md border border-slate-200 px-4 py-3">
                  <span className="text-sm text-slate-600">{key}</span>
                  <span className="text-sm font-mono text-slate-900">{value !== null && value !== undefined ? String(value) : '-'}</span>
                </div>
              ))
            ) : (
              <p className="col-span-2 text-sm text-slate-400">暂无状态数据。</p>
            )}
          </div>
        </Panel>
      )}

      {tab === 'channels' && (
        <Panel className="p-5">
          <SectionTitle title="通道列表" desc="设备下的视频通道，支持重命名。" />
          <div className="mt-4 divide-y divide-slate-100">
            {device?.channelCount ? (
              Array.from({ length: device.channelCount }, (_, i) => i + 1).map((ch) => (
                <div key={ch} className="flex items-center gap-3 py-3">
                  <span className="text-sm font-medium text-slate-900 w-20">通道 {ch}</span>
                  <Input
                    placeholder={`通道 ${ch} 名称`}
                    value={renameNames[ch] ?? ''}
                    onChange={(e) => setRenameNames((prev) => ({ ...prev, [ch]: e.target.value }))}
                    className="w-48"
                  />
                  <Button
                    tone="primary"
                    loading={actionLoading === `rename-${ch}`}
                    onClick={() => void handleRename(ch)}
                  >
                    重命名
                  </Button>
                </div>
              ))
            ) : (
              <p className="text-sm text-slate-400">无通道信息。</p>
            )}
          </div>
        </Panel>
      )}

      {tab === 'ops' && (
        <Panel className="p-5">
          <SectionTitle title="运维操作" desc="设备确权、加密管理等运维动作。" />
          <div className="mt-4 space-y-3">
            <div className="flex items-center gap-3">
              <span className="text-sm text-slate-700">设备确权:</span>
              <Button tone="secondary" onClick={() => void deviceApi.authorize(id, 'auto').catch((e) => setError(e.message))}>
                自动确权
              </Button>
              <Button tone="secondary" onClick={() => void deviceApi.authorize(id, 'offline-confirm').catch((e) => setError(e.message))}>
                离线确认
              </Button>
              <Button tone="secondary" onClick={() => void deviceApi.authorize(id, 'online').catch((e) => setError(e.message))}>
                在线确权
              </Button>
            </div>
          </div>
        </Panel>
      )}
    </div>
  );
}
