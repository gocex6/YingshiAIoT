import { useEffect, useState } from 'react';
import { CheckCircle, Search, XCircle } from 'lucide-react';
import { faceLogApi } from '../lib/api';
import { formatDateTime } from '../lib/runtime';
import type { AccuracySummary, FaceRecognitionLogItem } from '../types';
import { Button, DataTable, ErrorBanner, Panel, SectionTitle, Tag, Toolbar } from '../components/ui';

export default function FaceRecognitionLogPage() {
  const [logs, setLogs] = useState<FaceRecognitionLogItem[]>([]);
  const [accuracy, setAccuracy] = useState<AccuracySummary | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const [judging, setJudging] = useState<number | null>(null);

  const load = async (pg = 0) => {
    setError('');
    setLoading(true);
    try {
      const resLogs = await faceLogApi.list(1, pg);
      setLogs(resLogs.content);
      setPage(resLogs.number);
      setTotalPages(resLogs.totalPages);
      const acc = await faceLogApi.accuracy();
      setAccuracy(acc);
    } catch (e) {
      setError((e as Error).message);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => { void load(); }, []);

  const handleJudge = async (id: number, judgment: string) => {
    setJudging(id);
    setError('');
    try {
      await faceLogApi.judge(id, judgment);
      await load(page);
    } catch (e) {
      setError((e as Error).message);
    } finally {
      setJudging(null);
    }
  };

  const judgmentTone = (j: string) => j === 'CORRECT' ? 'success' : j === 'INCORRECT' ? 'danger' : 'neutral';

  return (
    <div className="space-y-5">
      <Toolbar>
        <SectionTitle title="人脸识别日志" desc="抓拍识别记录、管理员审核、准确率统计。Human-in-the-Loop 反馈闭环。" />
      </Toolbar>
      <ErrorBanner message={error} />

      {/* Accuracy summary cards */}
      {accuracy && (
        <div className="grid grid-cols-6 gap-4">
          {[
            { label: '总识别次数', value: accuracy.totalRecognitions, tone: '' },
            { label: '已审核', value: accuracy.reviewedCount, tone: 'info' },
            { label: '判定正确', value: accuracy.correctCount, tone: 'success' },
            { label: '判定错误', value: accuracy.incorrectCount, tone: 'danger' },
            { label: '待审核', value: accuracy.pendingCount, tone: 'warning' },
            { label: '系统准确率', value: accuracy.accuracyRate + '%', tone: accuracy.accuracyRate >= 90 ? 'success' : 'warning' },
          ].map((card) => (
            <Panel key={card.label} className="p-4 text-center">
              <div className="text-xs text-slate-400">{card.label}</div>
              <div className={`mt-1 text-2xl font-bold ${card.tone === 'success' ? 'text-emerald-600' : card.tone === 'danger' ? 'text-red-500' : card.tone === 'warning' ? 'text-orange-500' : card.tone === 'info' ? 'text-blue-600' : 'text-slate-800'}`}>
                {card.value}
              </div>
            </Panel>
          ))}
        </div>
      )}

      <Toolbar>
        <Button tone="secondary" icon={<Search size={16} />} loading={loading} onClick={() => { void load(0); }}>
          刷新
        </Button>
        {totalPages > 1 && (
          <div className="ml-auto flex items-center gap-2 text-sm text-slate-500">
            <Button tone="ghost" disabled={page <= 0} onClick={() => { void load(page - 1); }}>上一页</Button>
            <span>{page + 1} / {totalPages}</span>
            <Button tone="ghost" disabled={page >= totalPages - 1} onClick={() => { void load(page + 1); }}>下一页</Button>
          </div>
        )}
      </Toolbar>

      {loading ? (
        <Panel className="p-12 text-center text-sm text-slate-400">正在加载识别记录...</Panel>
      ) : (
        <Panel className="p-5">
          <DataTable
            columns={['ID', '设备', '抓拍照', '识别身份', '相似度', '系统判定', '管理员审核', '时间', '操作']}
            rows={logs.map((log) => [
              log.id,
              log.deviceSerial ?? '-',
              log.captureUrl ? (
                <a href={log.captureUrl} target="_blank" rel="noopener noreferrer">
                  <img src={log.captureUrl} alt="抓拍" className="h-10 w-10 rounded border object-cover" />
                </a>
              ) : <span className="text-slate-300">—</span>,
              log.recognizedName ?? <span className="text-slate-400">未识别</span>,
              log.similarity != null ? (log.similarity * 100).toFixed(1) + '%' : '-',
              <Tag tone={log.similarity != null && log.similarity >= 0.7 ? 'success' : 'warning'}>
                {log.similarity != null && log.similarity >= 0.7 ? '匹配成功' : '未匹配'}
              </Tag>,
              log.adminJudgment === 'PENDING' ? (
                <div className="flex gap-1">
                  <Button tone="ghost" icon={<CheckCircle size={13} />} loading={judging === log.id} onClick={() => { void handleJudge(log.id, 'CORRECT'); }}>
                    正确
                  </Button>
                  <Button tone="ghost" icon={<XCircle size={13} />} loading={judging === log.id} onClick={() => { void handleJudge(log.id, 'INCORRECT'); }}>
                    错误
                  </Button>
                </div>
              ) : (
                <Tag tone={judgmentTone(log.adminJudgment)}>
                  {log.adminJudgment === 'CORRECT' ? '✓ 正确' : '✗ 错误'}
                </Tag>
              ),
              formatDateTime(log.createdAt),
              log.rawResponseJson ? (
                <details className="text-xs">
                  <summary className="cursor-pointer text-slate-400 hover:text-slate-600">原始数据</summary>
                  <pre className="mt-1 max-h-24 overflow-auto rounded bg-slate-50 p-1 text-xs">{log.rawResponseJson}</pre>
                </details>
              ) : null,
            ])}
          />
        </Panel>
      )}
    </div>
  );
}
