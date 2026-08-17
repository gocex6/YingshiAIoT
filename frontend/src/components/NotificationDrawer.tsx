import { RefreshCw, X } from 'lucide-react';
import clsx from 'clsx';
import { formatDateTime } from '../lib/runtime';
import type { NotificationApi } from '../types';
import { Button, Tag } from './ui';

export default function NotificationDrawer({
  open,
  onClose,
  notifications,
  unreadCount,
  onRead,
  onRefresh,
}: {
  open: boolean;
  onClose: () => void;
  notifications: NotificationApi[];
  unreadCount: number;
  onRead: (id: number) => void;
  onRefresh: () => void;
}) {
  return (
    <div className={clsx('fixed inset-0 z-40 transition', open ? 'pointer-events-auto' : 'pointer-events-none')}>
      <div className={clsx('absolute inset-0 bg-slate-950/30 transition', open ? 'opacity-100' : 'opacity-0')} onClick={onClose} />
      <aside
        className={clsx(
          'absolute right-0 top-0 h-full w-[380px] border-l border-slate-200 bg-white shadow-2xl transition',
          open ? 'translate-x-0' : 'translate-x-full',
        )}
      >
        <div className="flex items-center justify-between border-b border-slate-200 px-5 py-4">
          <div>
            <div className="text-lg font-bold text-slate-900">站内消息</div>
            <div className="text-sm text-slate-500">未读 {unreadCount}</div>
          </div>
          <div className="flex gap-2">
            <Button tone="ghost" icon={<RefreshCw size={16} />} onClick={onRefresh} />
            <Button tone="ghost" icon={<X size={16} />} onClick={onClose} />
          </div>
        </div>
        <div className="h-[calc(100%-80px)] overflow-auto p-4">
          <div className="space-y-3">
            {notifications.length ? (
              notifications.map((notification) => (
                <div key={notification.id} className="rounded-lg border border-slate-200 p-4">
                  <div className="flex items-start justify-between gap-3">
                    <div>
                      <div className="font-semibold text-slate-900">{notification.title}</div>
                      <div className="mt-1 text-sm leading-6 text-slate-600">{notification.content}</div>
                    </div>
                    <Tag tone={notification.readAt ? 'neutral' : 'warning'}>{notification.readAt ? '已读' : '未读'}</Tag>
                  </div>
                  <div className="mt-3 flex items-center justify-between text-xs text-slate-400">
                    <span>{formatDateTime(notification.sentAt)}</span>
                    {!notification.readAt ? (
                      <button className="font-semibold text-[#2F80ED]" onClick={() => onRead(notification.id)}>
                        标记已读
                      </button>
                    ) : null}
                  </div>
                </div>
              ))
            ) : (
              <div className="rounded-lg border border-dashed border-slate-200 p-8 text-center text-sm text-slate-400">
                暂无消息
              </div>
            )}
          </div>
        </div>
      </aside>
    </div>
  );
}
