import { Loader2 } from 'lucide-react';
import clsx from 'clsx';
import type React from 'react';

export function Panel({ children, className = '' }: { children: React.ReactNode; className?: string }) {
  return <section className={clsx('rounded-lg border border-slate-200 bg-white shadow-sm', className)}>{children}</section>;
}

export function Tag({
  children,
  tone = 'neutral',
}: {
  children: React.ReactNode;
  tone?: 'danger' | 'warning' | 'success' | 'info' | 'neutral';
}) {
  const toneMap = {
    danger: 'border-red-100 bg-red-50 text-[#D93025]',
    warning: 'border-orange-100 bg-orange-50 text-[#F2994A]',
    success: 'border-green-100 bg-green-50 text-[#27AE60]',
    info: 'border-blue-100 bg-blue-50 text-[#2F80ED]',
    neutral: 'border-slate-200 bg-slate-50 text-slate-600',
  };
  return <span className={clsx('inline-flex rounded-full border px-2.5 py-1 text-xs font-semibold', toneMap[tone])}>{children}</span>;
}

export function SectionTitle({ title, desc }: { title: string; desc?: string }) {
  return (
    <div>
      <h2 className="text-lg font-bold text-slate-900">{title}</h2>
      {desc ? <p className="mt-1 text-sm text-slate-500">{desc}</p> : null}
    </div>
  );
}

export function Toolbar({ children }: { children: React.ReactNode }) {
  return <div className="flex flex-wrap items-center gap-3 rounded-lg border border-slate-200 bg-white p-3 shadow-sm">{children}</div>;
}

export function Input(props: React.InputHTMLAttributes<HTMLInputElement>) {
  return (
    <input
      {...props}
      className={clsx(
        'h-10 rounded-md border border-slate-200 px-3 text-sm outline-none transition focus:border-[#2F80ED] focus:ring-2 focus:ring-blue-100',
        props.className,
      )}
    />
  );
}

export function Select(props: React.SelectHTMLAttributes<HTMLSelectElement>) {
  return (
    <select
      {...props}
      className={clsx(
        'h-10 rounded-md border border-slate-200 px-3 text-sm outline-none transition focus:border-[#2F80ED] focus:ring-2 focus:ring-blue-100',
        props.className,
      )}
    />
  );
}

export function Textarea(props: React.TextareaHTMLAttributes<HTMLTextAreaElement>) {
  return (
    <textarea
      {...props}
      className={clsx(
        'rounded-md border border-slate-200 px-3 py-2 text-sm outline-none transition focus:border-[#2F80ED] focus:ring-2 focus:ring-blue-100',
        props.className,
      )}
    />
  );
}

export function Field({ label, children }: { label: string; children: React.ReactNode }) {
  return (
    <label className="space-y-2 text-sm font-medium text-slate-700">
      <span>{label}</span>
      <div>{children}</div>
    </label>
  );
}

export function Tabs({
  value,
  items,
  onChange,
}: {
  value: string;
  items: { key: string; label: string }[];
  onChange: (value: string) => void;
}) {
  return (
    <div className="inline-flex rounded-md border border-slate-200 bg-slate-50 p-1">
      {items.map((item) => (
        <button
          key={item.key}
          onClick={() => onChange(item.key)}
          className={clsx(
            'rounded-md px-4 py-2 text-sm font-medium transition',
            value === item.key ? 'bg-white text-[#1F4E79] shadow-sm' : 'text-slate-500 hover:text-slate-700',
          )}
        >
          {item.label}
        </button>
      ))}
    </div>
  );
}

export function Button({
  children,
  tone = 'primary',
  icon,
  loading,
  ...props
}: React.ButtonHTMLAttributes<HTMLButtonElement> & {
  tone?: 'primary' | 'secondary' | 'ghost' | 'danger';
  icon?: React.ReactNode;
  loading?: boolean;
}) {
  const toneMap = {
    primary: 'bg-[#1F4E79] text-white hover:bg-[#173a5b]',
    secondary: 'border border-slate-200 bg-white text-slate-700 hover:bg-slate-50',
    ghost: 'text-slate-600 hover:bg-slate-100',
    danger: 'bg-[#D93025] text-white hover:bg-[#b71f17]',
  };
  return (
    <button
      {...props}
      disabled={props.disabled || loading}
      className={clsx(
        'inline-flex h-10 items-center justify-center gap-2 rounded-md px-4 text-sm font-semibold transition disabled:cursor-not-allowed disabled:opacity-50',
        toneMap[tone],
        props.className,
      )}
    >
      {loading ? <Loader2 size={16} className="animate-spin" /> : icon}
      {children}
    </button>
  );
}

export function DataTable({ columns, rows }: { columns: string[]; rows: React.ReactNode[][] }) {
  return (
    <div className="overflow-hidden rounded-lg border border-slate-200">
      <table className="w-full border-collapse text-left text-sm">
        <thead className="bg-slate-50 text-slate-500">
          <tr>
            {columns.map((column) => (
              <th key={column} className="px-4 py-3 font-semibold">
                {column}
              </th>
            ))}
          </tr>
        </thead>
        <tbody className="divide-y divide-slate-100">
          {rows.length ? (
            rows.map((row, index) => (
              <tr key={index} className="align-top hover:bg-slate-50">
                {row.map((cell, cellIndex) => (
                  <td key={cellIndex} className="px-4 py-3 text-slate-700">
                    {cell}
                  </td>
                ))}
              </tr>
            ))
          ) : (
            <tr>
              <td className="px-4 py-8 text-center text-slate-400" colSpan={columns.length}>
                暂无数据
              </td>
            </tr>
          )}
        </tbody>
      </table>
    </div>
  );
}

export function ErrorBanner({ message }: { message?: string }) {
  if (!message) return null;
  return <div className="rounded-md border border-red-100 bg-red-50 px-4 py-3 text-sm text-[#D93025]">{message}</div>;
}
