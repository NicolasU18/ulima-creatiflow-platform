import { Navigate, Outlet, useLocation } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

// Bloquea las pantallas internas si no hay sesión activa (HU-02 esc. 3).
export default function ProtectedRoute() {
  const { user, loading } = useAuth();
  const location = useLocation();
  if (loading) return <p className="loading">Cargando…</p>;
  if (!user) return <Navigate to="/login" replace state={{ from: location.pathname, reason: 'auth' }} />;
  return <Outlet />;
}
