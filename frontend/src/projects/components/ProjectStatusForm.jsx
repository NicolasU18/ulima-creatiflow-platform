// Cambio de estado del proyecto (HU-12, adelanto del Sprint 2).
// El estado solo avanza un paso: Pendiente → En curso → Finalizado.
// La regla está en model/projectRules.js y la API la vuelve a validar.
import { useState } from 'react';
import Alert from '../../shared/components/Alert';
import { projectService } from '../services/projectService';
import { nextProjectStatus, projectStatusLabel } from '../model/projectRules';

export default function ProjectStatusForm({ project, onChanged }) {
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');
  const [saving, setSaving] = useState(false);
  const next = nextProjectStatus(project.estado);

  const advance = async () => {
    setError('');
    setSuccess('');
    setSaving(true);
    try {
      const updated = await projectService.updateStatus(project.id, next);
      setSuccess(`Estado actualizado a ${projectStatusLabel(updated.estado)}.`);
      onChanged(updated);
    } catch (e) {
      setError(e.message); // el estado anterior se conserva
    } finally {
      setSaving(false);
    }
  };

  return (
    <div className="status-form">
      <p className="project-state">Estado del proyecto: {projectStatusLabel(project.estado)}</p>
      {next && (
        <button type="button" className="btn btn-secondary" onClick={advance} disabled={saving}>
          {saving ? 'Guardando…' : `Pasar a ${projectStatusLabel(next)}`}
        </button>
      )}
      <div className="status-messages">
        <Alert type="success">{success}</Alert>
        <Alert>{error}</Alert>
      </div>
    </div>
  );
}
