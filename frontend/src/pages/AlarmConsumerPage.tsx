import { useState } from 'react';
import { PlusCircle, Radio } from 'lucide-react';
import { alarmApi } from '../lib/api';
import { Button, ErrorBanner, Panel, SectionTitle, Tag, Toolbar } from '../components/ui';

const GROUPS = ['group1', 'group2', 'group3', 'group4', 'group5'] as const;

export default function AlarmConsumerPage() {
  const [error, setError] = useState('');
  const [loading, setLoading] = useState('');
  const [results, setResults] = useState<Record<string, { consumerId: string; status: string }>>({});

  const createConsumer = async (consumerName: string) => {
    setError('');
    setLoading(consumerName);
    try {
      const result = await alarmApi.createConsumer(consumerName);
      setResults((prev) => ({ ...prev, [consumerName]: result as { consumerId: string; status: string } }));
    } catch (e) {
      setError((e as Error).message);
    } finally {
      setLoading('');
    }
  };

  return (
    <div className="space-y-5">
      <Toolbar>
        <SectionTitle title="云信令消费者" desc="管理萤石云信令消费者组，用于接收设备告警消息推送。消费者创建后 5 分钟未消费将自动删除。" />
      </Toolbar>
      <ErrorBanner message={error} />

      <Panel className="p-5">
        <SectionTitle title="消费者组列表" desc="每租户支持 group1-group5 五个消费者组。创建消费者后将获得 consumerId，用于消息消费。" />
        <div className="mt-4 space-y-3">
          {GROUPS.map((group) => {
            const result = results[group];
            return (
              <div key={group} className="flex items-center gap-3 rounded-md border border-slate-200 px-4 py-3">
                <Radio size={16} className="text-slate-400" />
                <span className="text-sm font-medium text-slate-900 w-20">{group}</span>
                {result ? (
                  <>
                    <Tag tone="success">已创建</Tag>
                    <span className="text-xs font-mono text-slate-500">ID: {result.consumerId}</span>
                  </>
                ) : (
                  <Tag tone="neutral">未创建</Tag>
                )}
                <div className="ml-auto">
                  <Button
                    tone="secondary"
                    icon={<PlusCircle size={14} />}
                    loading={loading === group}
                    onClick={() => void createConsumer(group)}
                  >
                    创建消费者
                  </Button>
                </div>
              </div>
            );
          })}
        </div>
        <div className="mt-4 rounded-md border border-blue-100 bg-blue-50 p-3 text-xs text-blue-700">
          提示：消费者创建后需在 5 分钟内开始消费消息。消息管道仅支持 At Least Once 模式，业务方需自行去重。
        </div>
      </Panel>
    </div>
  );
}
