import { Navigate, useLocation } from 'react-router-dom';
import type { PropsWithChildren } from 'react';
import { canAccessPath } from '../lib/routing';
import { readStoredUser } from '../lib/runtime';

export default function PermissionGuard({ children }: PropsWithChildren) {
  const { pathname } = useLocation();
  const user = readStoredUser();

  if (!user) {
    return <Navigate to="/login" replace />;
  }

  if (!canAccessPath(pathname, user.permissions)) {
    return <Navigate to="/dashboard" replace />;
  }

  return <>{children}</>;
}
