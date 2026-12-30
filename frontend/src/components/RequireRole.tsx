import type { ReactNode } from 'react';
import { Alert, Spinner } from 'react-bootstrap';
import { Navigate, useLocation } from 'react-router-dom';
import { useAuth } from '../hooks/useAuth';
import type { Role } from '../types';

// Guards a page: not logged in -> go to login; wrong role -> explain.
// (Again, the backend checks too; this just keeps the UI tidy.)
export default function RequireRole({ roles, children }: { roles?: Role[]; children: ReactNode }) {
  const { user, checking } = useAuth();
  const location = useLocation();

  if (checking) {
    return <Spinner animation="border" />;
  }
  if (!user) {
    return <Navigate to="/login" replace state={{ from: location.pathname }} />;
  }
  if (roles && !roles.includes(user.role)) {
    return <Alert variant="warning">You don't have access to this page.</Alert>;
  }
  return <>{children}</>;
}
