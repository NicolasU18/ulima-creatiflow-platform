// Panel de entregables del detalle de proyecto (M-05): lista y registro (HU-15).
// "Marcar entregado" corresponde al Sprint 2 (HU-16).
import { useCallback, useEffect, useState } from 'react';
import Field from '../../shared/components/Field';
import Alert from '../../shared/components/Alert';
import { deliverableService } from '../services/deliverableService';
import { validateDeliverable, deliverableStatusLabel } from '../model/deliverableRules';
import { hasErrors } from '../../shared/utils/validation';
import { formatDate } from '../../shared/utils/format';

const emptyDeliverable = { titulo: '', fechaEntrega: '' };

export default function DeliverablesPanel({ project }) {
  const [deliverables, setDeliverables] = useState([]);
  const [loadError, setLoadError] = useState('');
  const [form, setForm] = useState(emptyDeliverable);
  const [errors, setErrors] = useState({});
  const [formError, setFormError] = useState('');
  const [success, setSuccess] = useState('');
  const [saving, setSaving] = useState(false);

  const loadDeliverables = useCallback(() => {
    deliverableService.getByProject(project.id)
      .then((data) => { setDeliverables(data); setLoadError(''); })
      .catch((error) => setLoadError(error.message));
  }, [project.id]);

  useEffect(() => { loadDeliverables(); }, [loadDeliverables]);

  const handleSubmit = async (event) => {
    event.preventDefault();
    setFormError('');
    setSuccess('');
    const validation = validateDeliverable(form, project);
    setErrors(validation);
    if (hasErrors(validation)) return;
    setSaving(true);
    try {
      const created = await deliverableService.create(project.id, form);
      setSuccess(`Entregable "${created.titulo}" registrado como ${deliverableStatusLabel(created.estado)}.`);
      setForm(emptyDeliverable);
      loadDeliverables();
    } catch (error) {
      setErrors(error.errors ?? {});
      setFormError(error.errors ? '' : error.message);
    } finally {
      setSaving(false);
    }
  };

  const onChange = (e) => setForm({ ...form, [e.target.name]: e.target.value });

  return (
    <section className="card">
      <h2>Entregables</h2>
      <Alert>{loadError}</Alert>
      {deliverables.length === 0 ? (
        <p className="empty">Este proyecto aún no tiene entregables.</p>
      ) : (
        <ul className="item-list">
          {deliverables.map((e) => (
            <li key={e.id}>
              <span>{e.titulo}<small>{formatDate(e.fechaEntrega)}</small></span>
              <span className={`status status-${e.estado.toLowerCase()}`}>{deliverableStatusLabel(e.estado)}</span>
            </li>
          ))}
        </ul>
      )}

      <form onSubmit={handleSubmit} noValidate className="inline-form">
        <Field label="Nuevo entregable" name="titulo" required value={form.titulo} onChange={onChange} error={errors.titulo} placeholder="Manual de marca" />
        <Field label="Fecha de entrega" name="fechaEntrega" type="date" required value={form.fechaEntrega}
          min={project.fechaInicio} onChange={onChange} error={errors.fechaEntrega} />
        <Alert type="success">{success}</Alert>
        <Alert>{formError}</Alert>
        <button type="submit" className="btn" disabled={saving}>{saving ? 'Registrando…' : 'Registrar'}</button>
      </form>
    </section>
  );
}
