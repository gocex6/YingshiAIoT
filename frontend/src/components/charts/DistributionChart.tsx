import { Cell, Pie, PieChart, ResponsiveContainer, Tooltip } from 'recharts';
import type { Distribution } from '../../types';

const chartColors = ['#2F80ED', '#D93025', '#F2994A', '#27AE60', '#1F4E79'];

export default function DistributionChart({ data }: { data: Distribution[] }) {
  if (!data.length) {
    return <div className="flex h-full items-center justify-center text-sm text-slate-400">暂无分布数据</div>;
  }

  return (
    <>
      <ResponsiveContainer width="100%" height="100%">
        <PieChart>
          <Pie data={data} dataKey="count" nameKey="alarmTypeName" innerRadius={56} outerRadius={88}>
            {data.map((item, index) => (
              <Cell key={item.alarmType} fill={chartColors[index % chartColors.length]} />
            ))}
          </Pie>
          <Tooltip />
        </PieChart>
      </ResponsiveContainer>
    </>
  );
}

export function DistributionLegend({ data }: { data: Distribution[] }) {
  return (
    <div className="mt-4 space-y-2 text-sm">
      {data.map((item, index) => (
        <div key={item.alarmType} className="flex items-center justify-between">
          <div className="flex items-center gap-2 text-slate-600">
            <span className="inline-block h-2.5 w-2.5 rounded-full" style={{ background: chartColors[index % chartColors.length] }} />
            <span>{item.alarmTypeName}</span>
          </div>
          <span className="font-medium text-slate-900">
            {item.count} / {item.ratio.toFixed(2)}%
          </span>
        </div>
      ))}
    </div>
  );
}
