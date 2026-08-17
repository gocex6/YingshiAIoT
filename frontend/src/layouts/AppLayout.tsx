import { useState } from 'react';
import type { PropsWithChildren } from 'react';
import { useLocation } from 'react-router-dom';
import { readStoredUser } from '../lib/runtime';
import { resolvePageTitle } from '../lib/routing';
import Sidebar from '../components/Sidebar';
import AppHeader from '../components/AppHeader';
import NotificationDrawer from '../components/NotificationDrawer';
import { useNotifications } from '../hooks/useNotifications';

export default function AppLayout({
  children,
  onLogout,
}: PropsWithChildren<{ onLogout: () => void }>) {
  const [drawerOpen, setDrawerOpen] = useState(false);
  const { pathname } = useLocation();
  const { notifications, unreadCount, error: notificationError, loadNotifications, markRead } = useNotifications();
  const user = readStoredUser();
  const title = resolvePageTitle(pathname);

  return (
    <div className="min-h-screen bg-[#F5F7FA] text-slate-900">
      <NotificationDrawer
        open={drawerOpen}
        onClose={() => setDrawerOpen(false)}
        notifications={notifications}
        unreadCount={unreadCount}
        onRead={markRead}
        onRefresh={loadNotifications}
      />
      <div className="grid min-h-screen grid-cols-[264px_1fr]">
        <Sidebar permissions={user?.permissions} />
        <main className="min-w-0">
          <AppHeader
            title={title}
            currentPath={pathname}
            unreadCount={unreadCount}
            notificationError={notificationError}
            onNotificationOpen={() => {
              setDrawerOpen(true);
              void loadNotifications();
            }}
            onLogout={onLogout}
            user={user}
          />
          <div className="p-6">{children}</div>
        </main>
      </div>
    </div>
  );
}
