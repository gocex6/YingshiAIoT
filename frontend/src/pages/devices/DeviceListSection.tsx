import { useEffect, useState } from 'react';
import { Camera, ExternalLink, Info, PlusCircle, RefreshCw, Save, Search, Trash2 } from 'lucide-react';
import { useNavigate } from 'react-router-dom';
import { deviceApi, organizationApi, videoApi } from '../../lib/api';
import { formatDateTime, statusName, statusTone } from '../../lib/runtime';
import type { AreaApi, DeviceApi, DeviceSyncResult } from '../../types';
import { Button, DataTable, ErrorBanner, Field, Input, Panel, SectionTitle, Select, Tag, Toolbar } from '../../components/ui';

export default function DeviceListSection() {
  const navigate = useNavigate();

  const [deviceKeyword, setDeviceKeyword] = useState('');
  const [devices, setDevices] = useState<DeviceApi[]>([]);
  const [areas, setAreas] = useState<AreaApi[]>([]);
  const [deviceError, setDeviceError] = useState('');
  const [deviceLoading, setDeviceLoading] = useState(false);
  const [editingDevice, setEditingDevice] = useState<DeviceApi | null>(null);
  const [deviceName, setDeviceName] = useState('');
  const [deviceLocation, setDeviceLocation] = useState('');
  const [deviceRemark, setDeviceRemark] = useState('');
  const [syncResult, setSyncResult] = useState<DeviceSyncResult | null>(null);
  const [onboardOpen, setOnboardOpen] = useState(false);
  const [onboardSerial, setOnboardSerial] = useState('');
  const [onboardCode, setOnboardCode] = useState('');
  const [onboardAreaId, setOnboardAreaId] = useState('');
  const [onboardLocation, setOnboardLocation] = useState('');
  const [onboardLoading, setOnboardLoading] = useState(false);
  const [onboardResult, setOnboardResult] = useState<{ status: string; message: string } | null>(null);
  const [detailDevice, setDetailDevice] = useState<DeviceApi | null>(null);
  const [captureUrl, setCaptureUrl] = useState('');
  const [captureLoading, setCaptureLoading] = useState(false);

  const loadDevices = async () => {
    setDeviceLoading(true);
    setDeviceError('');
    try {
      setDevices(await deviceApi.list(deviceKeyword));
    } catch (e) {
      setDeviceError((e as Error).message);
    } finally {
      setDeviceLoading(false);
    }
  };

  useEffect(() => {
    void loadDevices();
    void organizationApi.areas().then(setAreas).catch((e) => setDeviceError((e as Error).message));
  }, []);

  const resetDeviceForm = () => {
    setEditingDevice(null);
    setDeviceName('');
    setDeviceLocation('');
    setDeviceRemark('');
  };

  const startEditDevice = (device: DeviceApi) => {
    setEditingDevice(device);
    setDeviceName(device.deviceName);
    setDeviceLocation(device.location ?? '');
    setDeviceRemark(device.remark ?? '');
  };

  const submitDevice = async () => {
    if (!editingDevice) return;
    await deviceApi.update(editingDevice.id, { deviceName, location: deviceLocation, remark: deviceRemark });
    resetDeviceForm();
    await loadDevices();
  };

  const syncDevices = async () => {
    setDeviceError('');
    try {
      const result = await deviceApi.sync();
      setSyncResult(result);
      const nextDevices = await deviceApi.list(deviceKeyword);
      setDevices(nextDevices);
    } catch (e) {
      setDeviceError((e as Error).message);
    }
  };

  const onboardDevice = async () => {
    if (!onboardSerial.trim() || !onboardCode.trim()) {
      setOnboardResult({ status: 'FAILED', message: '请输入设备序列号和验证码。' });
      return;
    }
    setOnboardLoading(true);
    setOnboardResult(null);
    try {
      const result = await deviceApi.onboard({
        deviceSerial: onboardSerial.trim(),
        validateCode: onboardCode.trim(),
        areaId: onboardAreaId ? Number(onboardAreaId) : undefined,
        location: onboardLocation.trim() || undefined,
      });
      setOnboardResult({ status: result.status, message: result.message });
      if (result.status === 'ADDED') {
        setOnboardSerial('');
        setOnboardCode('');
        setOnboardAreaId('');
        setOnboardLocation('');
        await loadDevices();
      }
    } catch (e) {
      setOnboardResult({ status: 'FAILED', message: (e as Error).message });
    } finally {
      setOnboardLoading(false);
    }
  };

  const deleteDevice = async (device: DeviceApi) => {
    if (!window.confirm(`确认删除设备"${device.deviceName}"？此操作会从云端和本地数据中移除该设备。`)) return;
    try {
      await deviceApi.remove(device.id);
      await loadDevices();
    } catch (e) {
      setDeviceError((e as Error).message);
    }
  };

  const captureImage = async (device: DeviceApi) => {
    setCaptureLoading(true);
    setCaptureUrl('');
    try {
      const result = await videoApi.capture(device.deviceSerial, 1, 1);
      setCaptureUrl(result.picUrl);
    } catch (e) {
      setDeviceError((e as Error).message);
    } finally {
      setCaptureLoading(false);
    }
  };

  return (
    <>
      <ErrorBanner message={deviceError} />
      {syncResult ? (
        <Panel className="p-4">
          <div className="flex flex-wrap gap-5 text-sm text-slate-600">
            <span>新增设备 {syncResult.created}</span>
            <span>更新设备 {syncResult.updated}</span>
            <span>失败 {syncResult.failed}</span>
            <span>新增通道 {syncResult.channelCreated}</span>
            <span>更新通道 {syncResult.channelUpdated}</span>
            <span>通道失败 {syncResult.channelFailed}</span>
          </div>
        </Panel>
      ) : null}
      <Toolbar>
        <Input placeholder="搜索设备名称或序列号" value={deviceKeyword} onChange={(e) => setDeviceKeyword(e.target.value)} className="w-72" />
        <Button tone="secondary" icon={<Search size={16} />} onClick={() => void loadDevices()}>查询</Button>
        <Button tone="secondary" icon={<RefreshCw size={16} />} onClick={() => void syncDevices()}>同步设备与通道</Button>
        <Button tone="primary" icon={<PlusCircle size={16} />} onClick={() => { setOnboardOpen(!onboardOpen); setOnboardResult(null); }}>添加萤石设备</Button>
      </Toolbar>
      {onboardOpen ? (
        <Panel className="p-5">
          <SectionTitle title="添加萤石设备" desc="输入设备序列号和验证码，将设备接入到当前项目。" />
          <div className="mt-4 grid grid-cols-4 gap-4">
            <Field label="设备序列号 *"><Input value={onboardSerial} onChange={(e) => setOnboardSerial(e.target.value.toUpperCase())} /></Field>
            <Field label="验证码 *"><Input value={onboardCode} onChange={(e) => setOnboardCode(e.target.value.toUpperCase())} maxLength={6} /></Field>
            <Field label="所属区域">
              <Select value={onboardAreaId} onChange={(e) => setOnboardAreaId(e.target.value)}>
                <option value="">默认区域</option>
                {areas.map((area) => (<option key={area.id} value={area.id}>{area.areaName}</option>))}
              </Select>
            </Field>
            <Field label="安装位置"><Input value={onboardLocation} onChange={(e) => setOnboardLocation(e.target.value)} /></Field>
          </div>
          {onboardResult ? (
            <div className={`mt-4 rounded-md px-4 py-3 text-sm ${onboardResult.status === 'ADDED' || onboardResult.status === 'ALREADY_ADDED' ? 'border border-green-200 bg-green-50 text-green-800' : 'border border-red-200 bg-red-50 text-red-800'}`}>
              {onboardResult.message}
            </div>
          ) : null}
          <div className="mt-4 flex gap-3">
            <Button icon={<PlusCircle size={16} />} onClick={() => void onboardDevice()} disabled={onboardLoading}>{onboardLoading ? '正在添加...' : '添加设备'}</Button>
            <Button tone="secondary" onClick={() => { setOnboardOpen(false); setOnboardResult(null); }}>取消</Button>
          </div>
        </Panel>
      ) : null}
      <Panel className="p-5">
        <DataTable
          columns={['设备名称', '设备序列号', '来源', '状态', '通道数', '位置', '更新时间', '操作']}
          rows={devices.map((device) => {
            const isReal = !device.deviceSerial.startsWith('YS-');
            return [
            <span className="flex items-center gap-2">
              {device.deviceName}
              {isReal && <Tag tone="success">萤石云端</Tag>}
            </span>,
            <span className="font-mono text-xs">{device.deviceSerial}</span>,
            isReal
              ? <Tag tone="success">🟢 萤石实时</Tag>
              : <Tag tone="neutral">💻 本地演示</Tag>,
            <Tag tone={statusTone(device.onlineStatus)}>{statusName(device.onlineStatus)}</Tag>,
            device.channelCount ?? '-',
            device.location ?? '-',
            formatDateTime(device.updatedAt),
            <div className="flex gap-1">
              <Button tone="ghost" onClick={() => navigate(`/devices/detail/${device.id}`)} title="设备详情页"><Info size={14} /></Button>
              <Button tone="ghost" onClick={() => startEditDevice(device)}>编辑</Button>
              <Button tone="ghost" onClick={() => void captureImage(device)} disabled={captureLoading} title="设备抓拍"><Camera size={14} /></Button>
              <Button tone="ghost" onClick={() => void deleteDevice(device)} title="删除设备"><Trash2 size={14} className="text-red-500" /></Button>
            </div>,
          ];})}
        />
        {deviceLoading ? <p className="mt-3 text-sm text-slate-500">加载中...</p> : null}
      </Panel>
      {captureUrl ? (
        <Panel className="p-5">
          <SectionTitle title="设备抓拍" />
          <div className="mt-3"><img src={captureUrl} alt="设备抓拍" className="max-h-64 rounded-md border" /></div>
          <div className="mt-3 text-xs text-slate-400">图片有效期为 2 小时</div>
          <div className="mt-2"><Button tone="secondary" onClick={() => setCaptureUrl('')}>关闭</Button></div>
        </Panel>
      ) : null}
      {detailDevice ? (
        <Panel className="p-5">
          <SectionTitle title={`设备详情：${detailDevice.deviceName}`} />
          <div className="mt-4 grid grid-cols-4 gap-3 text-sm">
            <div><span className="text-slate-400">序列号</span><div className="font-semibold">{detailDevice.deviceSerial}</div></div>
            <div><span className="text-slate-400">型号</span><div>{detailDevice.model ?? '-'}</div></div>
            <div><span className="text-slate-400">类型</span><div>{detailDevice.deviceType ?? '-'}</div></div>
            <div><span className="text-slate-400">通道数</span><div>{detailDevice.channelCount ?? '-'}</div></div>
            <div><span className="text-slate-400">在线状态</span><div><Tag tone={statusTone(detailDevice.onlineStatus)}>{statusName(detailDevice.onlineStatus)}</Tag></div></div>
            <div><span className="text-slate-400">位置</span><div>{detailDevice.location ?? '-'}</div></div>
            <div><span className="text-slate-400">备注</span><div>{detailDevice.remark ?? '-'}</div></div>
            <div><span className="text-slate-400">更新时间</span><div>{formatDateTime(detailDevice.updatedAt)}</div></div>
          </div>
          <div className="mt-3"><Button tone="secondary" onClick={() => setDetailDevice(null)}>关闭</Button></div>
        </Panel>
      ) : null}
      {editingDevice ? (
        <Panel className="p-5">
          <SectionTitle title={`编辑设备：${editingDevice.deviceName}`} />
          <div className="mt-4 grid grid-cols-3 gap-4">
            <Field label="设备名称"><Input value={deviceName} onChange={(e) => setDeviceName(e.target.value)} /></Field>
            <Field label="位置"><Input value={deviceLocation} onChange={(e) => setDeviceLocation(e.target.value)} /></Field>
            <Field label="备注"><Input value={deviceRemark} onChange={(e) => setDeviceRemark(e.target.value)} /></Field>
          </div>
          <div className="mt-4 flex gap-3">
            <Button icon={<Save size={16} />} onClick={() => void submitDevice()}>保存</Button>
            <Button tone="secondary" onClick={resetDeviceForm}>取消</Button>
          </div>
        </Panel>
      ) : null}
    </>
  );
}
