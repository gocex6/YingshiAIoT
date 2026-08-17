import { useCallback, useEffect, useState } from 'react';
import type { NotificationApi } from '../types';
import { notificationApi } from '../lib/api';

export function useNotifications() {
  const [notifications, setNotifications] = useState<NotificationApi[]>([]);
  const [unreadCount, setUnreadCount] = useState(0);
  const [error, setError] = useState('');

  const loadNotifications = useCallback(async () => {
    setError('');
    try {
      const [notificationData, unreadData] = await Promise.all([
        notificationApi.list(),
        notificationApi.unreadCount(),
      ]);
      setNotifications(notificationData);
      setUnreadCount(unreadData.unreadCount);
    } catch (requestError) {
      setError((requestError as Error).message);
    }
  }, []);

  useEffect(() => {
    void loadNotifications();
  }, [loadNotifications]);

  const markRead = async (id: number) => {
    await notificationApi.read(id);
    await loadNotifications();
  };

  return { notifications, unreadCount, error, loadNotifications, markRead };
}
