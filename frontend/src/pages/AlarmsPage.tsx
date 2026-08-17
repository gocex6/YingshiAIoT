import { useEffect, useState } from 'react';
import { Eye, PlusCircle, Search } from 'lucide-react';
import { useNavigate } from 'react-router-dom';
import { alarmApi } from '../lib/api';
import { apiRequest } from '../lib/runtime';
import { eventTypeName, formatDateTime, levelName, statusName, statusTone, toApiDateTime } from '../lib/runtime';
import type { AlarmPage } from '../types';
import { Button, DataTable, ErrorBanner, Input, Panel, SectionTitle, Select, Tag, Toolbar } from '../components/ui';

export default function AlarmsPage() {
  const navigate = useNavigate();
  const [status, setStatus] = useState('');
  const [deviceKeyword, setDeviceKeyword] = useState('');
  const [startTime, setStartTime] = useState('');
  const [endTime, setEndTime] = useState('');
  const [pageData, setPageData] = useState<AlarmPage>({ items: [], page: 0, size: 20, total: 0 });
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [demoLoading, setDemoLoading] = useState(false);

  const handleDemo = async () => {
    setDemoLoading(true);
    setError('');
    try {
      const result = await apiRequest<{ alarmId: number; alarmNo: string; message: string }>('/alarms/demo', { method: 'POST' });
      await load();
      navigate(`/alarms/${result.alarmId}`);
    } catch (e) {
      setError((e as Error).message);
    } finally {
      setDemoLoading(false);
    }
  };

  const load = async () => {
    setError('');
    setLoading(true);
    try {
      const query = new URLSearchParams({ projectId: '1', page: '0', size: '20' });
      if (status) query.set('status', status);
      if (deviceKeyword.trim()) query.set('deviceKeyword', deviceKeyword.trim());
      if (startTime) query.set('startTime', toApiDateTime(startTime));
      if (endTime) query.set('endTime', toApiDateTime(endTime));
      setPageData(await alarmApi.list(query));
    } catch (requestError) {
      setError((requestError as Error).message);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => { void load(); }, []);

  return (
    <div className="space-y-5">
      <Toolbar>
        <SectionTitle title="告警中心" desc="按状态、设备和时间筛选告警，并进入详情页执行处置动作。" />
      </Toolbar>
      <ErrorBanner message={error} />
      {loading ? (
        <Panel className="p-12 text-center text-sm text-slate-400">正在加载告警列表...</Panel>
      ) : (
        <>
      <Toolbar>
        <Select value={status} onChange={(event) => setStatus(event.target.value)} className="w-52">
          <option value="">全部状态</option>
          <option value="PENDING_CONFIRM">待确认</option>
          <option value="PROCESSING">处理中</option>
          <option value="PENDING_REVIEW">待复核</option>
          <option value="CLOSED">已关闭</option>
          <option value="FALSE_POSITIVE">误报关闭</option>
        </Select>
        <Input placeholder="设备名称 / 序列号" value={deviceKeyword} onChange={(event) => setDeviceKeyword(event.target.value)} className="w-64" />
        <Input type="datetime-local" value={startTime} onChange={(event) => setStartTime(event.target.value)} />
        <Input type="datetime-local" value={endTime} onChange={(event) => setEndTime(event.target.value)} />
        <Button tone="secondary" icon={<Search size={16} />} onClick={() => void load()}>查询</Button>
        <Button tone="secondary" onClick={() => { setStatus(''); setDeviceKeyword(''); setStartTime(''); setEndTime(''); void load(); }}>重置</Button>
        <div className="ml-auto">
          <Button tone="primary" icon={<PlusCircle size={16} />} loading={demoLoading} onClick={() => { void handleDemo(); }}>
            生成演示告警
          </Button>
        </div>
      </Toolbar>
      <Panel className="p-5">
        <div className="mb-4 flex items-center justify-between">
          <SectionTitle title="告警列表" desc={`共 ${pageData.total} 条记录`} />
        </div>
        <DataTable
          columns={['告警时间', '设备', '位置', '类型', '等级', '状态', '操作']}
          rows={pageData.items.map((alarm) => [
            formatDateTime(alarm.occurredAt),
            `${alarm.deviceName} / ${alarm.deviceSerial}`,
            alarm.location ?? alarm.areaName ?? '-',
            eventTypeName(alarm.alarmType),
            <Tag tone={statusTone(alarm.alarmLevel)}>{levelName(alarm.alarmLevel)}</Tag>,
            <Tag tone={statusTone(alarm.alarmStatus)}>{statusName(alarm.alarmStatus)}</Tag>,
            <Button tone="ghost" icon={<Eye size={16} />} onClick={() => navigate(`/alarms/${alarm.id}`)}>查看详情</Button>,
          ])}
        />
      </Panel>
        </>
      )}
    </div>
  );
}
