// M-05. Detalle del proyecto (HU-09/HU-10) con su panel de entregables (HU-15)
// y el cambio de estado (HU-12, adelanto del Sprint 2). Las tareas son del Sprint 2 (HU-13 y HU-14).
import { useEffect, useState } from 'react';
import { Link, useParams } from 'react-router-dom';
import Alert from '../../shared/components/Alert';
import DeliverablesPanel from '../components/DeliverablesPanel';
import ProjectStatusForm from '../components/ProjectStatusForm';
import { projectService } from '../services/projectService';
import { projectStatusLabel } from '../model/projectRules';
import { formatDate } from '../../shared/utils/format';

export default function ProjectDetailPage() {
  const { id } = useParams();
  const [project, setProject] = useState(null);
  const [loadError, setLoadError] = useState('');
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    projectService.getById(id)
      .then((data) => { setProject(data); setLoadError(''); })
      .catch((error) => setLoadError(error.message))
      .finally(() => setLoading(false));
  }, [id]);

  if (loading) return <p className="loading">Cargando…</p>;
  if (loadError) {
    return (
      <>
        <Alert>{loadError}</Alert>
        <Link to="/proyectos">Volver a proyectos</Link>
      </>
    );
  }

  return (
    <>
      <header className="page-header">
        <Link to="/proyectos" className="back-link">← Proyectos</Link>
        <h1>{project.nombre} | {project.clienteNombre}</h1>
        <p>Cliente: {project.clienteNombre} · {formatDate(project.fechaInicio)} al {formatDate(project.fechaFin)}</p>
      </header>

      <ProjectStatusForm project={project} onChanged={setProject} />

      <div className="grid-2 detail-grid">
        <DeliverablesPanel project={project} />

        <section className="card">
          <h2>Datos del proyecto</h2>
          <dl className="details">
            <dt>Cliente</dt><dd>{project.clienteNombre}</dd>
            <dt>Descripción</dt><dd>{project.descripcion || '—'}</dd>
            <dt>Fecha de inicio</dt><dd>{formatDate(project.fechaInicio)}</dd>
            <dt>Fecha estimada de fin</dt><dd>{formatDate(project.fechaFin)}</dd>
            <dt>Estado</dt><dd>{projectStatusLabel(project.estado)}</dd>
          </dl>
        </section>
      </div>
    </>
  );
}
