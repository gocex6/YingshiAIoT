import { useEffect, useState } from 'react';
import { Search } from 'lucide-react';
import { aiEventApi } from '../lib/api';
import { eventTypeName, formatDateTime, statusName, statusTone } from '../lib/runtime';
import type { AiEventApi } from '../types';
import { Button, DataTable, ErrorBanner, Panel, SectionTitle, Select, Tag, Toolbar } from '../components/ui';

export default function AiEventsPage() {
  const [eventType, setEventType] = useState('');
  const [events, setEvents] = useState<AiEventApi[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  const load = async () => {
    setError('');
    setLoading(true);
    try {
      setEvents(await aiEventApi.list(eventType));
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
        <SectionTitle title="AI 事件中心" desc="查看标准化 AI 识别事件及其归一化状态。" />
      </Toolbar>
      <ErrorBanner message={error} />
      {loading ? (
        <Panel className="p-12 text-center text-sm text-slate-400">正在加载 AI 事件...</Panel>
      ) : (
        <>
          <Toolbar>
            <Select value={eventType} onChange={(event) => setEventType(event.target.value)} className="w-56">
              <option value="">全部类型</option>
              <option value="HELMET">安全帽</option>
              <option value="REFLECTIVE_VEST">反光衣</option>
              <option value="SMOKE_FIRE">烟火</option>
              <option value="AREA_INTRUSION">区域入侵</option>
              <option value="PERSON">人员检测</option>
            </Select>
            <Button tone="secondary" icon={<Search size={16} />} onClick={() => void load()}>查询</Button>
          </Toolbar>
          <Panel className="p-5">
            <DataTable
              columns={['事件编号', '类型', '置信度', '时间', '设备', '区域', '状态']}
              rows={events.map((event) => [
                event.eventNo,
                eventTypeName(event.eventType),
                typeof event.confidence === 'number' ? event.confidence.toFixed(2) : '-',
                formatDateTime(event.eventTime),
                event.deviceName,
                event.areaName ?? '-',
                <Tag tone={statusTone(event.normalizedStatus)}>{statusName(event.normalizedStatus)}</Tag>,
              ])}
            />
          </Panel>
        </>
      )}
    </div>
  );
}
