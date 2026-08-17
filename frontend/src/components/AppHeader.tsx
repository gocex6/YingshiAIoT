import { useNavigate } from 'react-router-dom';
import { Bell, ChevronRight, LogOut } from 'lucide-react';
import type { AuthUser } from '../types';
import { appBrand, findSectionByPath, roleDisplayName } from '../lib/routing';
import { Button } from './ui';

export default function AppHeader({
  title,
  unreadCount,
  notificationError,
  onNotificationOpen,
  onLogout,
  user,
  currentPath,
}: {
  title: { section: string; page: string };
  unreadCount: number;
  notificationError: string;
  onNotificationOpen: () => void;
  onLogout: () => void;
  user: AuthUser | null;
  currentPath: string;
}) {
  const navigate = useNavigate();
  const section = findSectionByPath(currentPath);

  return (
    <header className="sticky top-0 z-30 flex h-16 items-center justify-between border-b border-slate-200 bg-white px-6 shadow-sm">
      <div className="flex items-center gap-2 text-sm text-slate-500">
        <button onClick={() => navigate('/dashboard')} className="transition hover:text-[#1F4E79]">{appBrand.fullTitle}</button>
        <ChevronRight size={14} />
        {section ? (
          <button onClick={() => navigate(section.path)} className="transition hover:text-[#1F4E79]">{title.section}</button>
        ) : (
          <span>{title.section}</span>
        )}
        {title.page !== title.section ? (
          <>
            <ChevronRight size={14} />
            <span className="font-semibold text-slate-900">{title.page}</span>
          </>
        ) : null}
      </div>
      <div className="flex items-center gap-3">
        {notificationError ? <span className="text-xs text-[#D93025]">{notificationError}</span> : null}
        <button
          onClick={onNotificationOpen}
          className="relative rounded-md border border-slate-200 p-2 text-slate-600 transition hover:bg-slate-50"
          title="通知中心"
        >
          <Bell size={18} />
          {unreadCount ? (
            <span className="absolute -right-1 -top-1 inline-flex min-w-5 items-center justify-center rounded-full bg-[#D93025] px-1.5 text-[10px] font-bold text-white">
              {unreadCount}
            </span>
          ) : null}
        </button>
        <div className="text-right">
          <div className="text-sm font-semibold text-slate-900">{user?.name ?? '-'}</div>
          <div className="text-xs text-slate-500">{roleDisplayName(user?.role)}</div>
        </div>
        <Button tone="secondary" icon={<LogOut size={16} />} onClick={onLogout}>
          退出登录
        </Button>
      </div>
    </header>
  );
}
