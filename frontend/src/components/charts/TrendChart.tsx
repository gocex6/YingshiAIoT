import { CartesianGrid, Line, LineChart, ResponsiveContainer, Tooltip, XAxis, YAxis } from 'recharts';
import type { Trend } from '../../types';

export default function TrendChart({ data }: { data: Trend[] }) {
  if (!data.length) {
    return <div className="flex h-full items-center justify-center text-sm text-slate-400">暂无趋势数据</div>;
  }

  return (
    <ResponsiveContainer width="100%" height="100%">
      <LineChart data={data}>
        <CartesianGrid strokeDasharray="3 3" stroke="#E2E8F0" />
        <XAxis dataKey="date" stroke="#64748B" tickLine={false} axisLine={false} />
        <YAxis stroke="#64748B" tickLine={false} axisLine={false} />
        <Tooltip />
        <Line type="monotone" dataKey="alarmCount" stroke="#2F80ED" strokeWidth={3} dot={false} />
        <Line type="monotone" dataKey="criticalCount" stroke="#D93025" strokeWidth={2} dot={false} />
        <Line type="monotone" dataKey="processedCount" stroke="#27AE60" strokeWidth={2} dot={false} />
      </LineChart>
    </ResponsiveContainer>
  );
}
