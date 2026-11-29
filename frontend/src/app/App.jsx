import { Navigate, Route, Routes } from 'react-router-dom';
import ProtectedRoute from '../iam/components/ProtectedRoute';
import Layout from './Layout';
import AuthPage from '../iam/pages/AuthPage';
import ClientsPage from '../crm/pages/ClientsPage';
import ProjectsPage from '../projects/pages/ProjectsPage';
import ProjectDetailPage from '../projects/pages/ProjectDetailPage';
import DeliverablesPage from '../projects/pages/DeliverablesPage';

export default function App() {
  return (
    <Routes>
      <Route path="/" element={<Navigate to="/login" replace />} />
      <Route path="/login" element={<AuthPage />} />
      <Route element={<ProtectedRoute />}>
        <Route element={<Layout />}>
          <Route path="/clientes" element={<ClientsPage />} />
          <Route path="/proyectos" element={<ProjectsPage />} />
          <Route path="/proyectos/:id" element={<ProjectDetailPage />} />
          <Route path="/entregables" element={<DeliverablesPage />} />
        </Route>
      </Route>
      <Route path="*" element={<Navigate to="/clientes" replace />} />
    </Routes>
  );
}
