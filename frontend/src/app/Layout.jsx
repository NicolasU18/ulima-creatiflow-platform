import { NavLink, Outlet, useNavigate } from 'react-router-dom';
import { useAuth } from '../iam/context/AuthContext';

export default function Layout() {
  const { user, logout } = useAuth();
  const navigate = useNavigate();

  const handleLogout = async () => {
    await logout();
    navigate('/login', { replace: true });
  };

  return (
    <div className="app-shell">
      <aside className="sidebar">
        <div className="brand">CreatiFlow</div>
        <nav className="nav">
          <NavLink to="/clientes">Clientes</NavLink>
          <NavLink to="/proyectos">Proyectos</NavLink>
          <NavLink to="/entregables">Entregables</NavLink>
        </nav>
        <div className="sidebar-user">
          <strong>{user?.nombre}</strong>
          <button type="button" className="link-button light" onClick={handleLogout}>Cerrar sesión</button>
        </div>
      </aside>
      <main className="content">
        <Outlet />
      </main>
    </div>
  );
}
