// M-04. Creación de proyectos (HU-09). El filtro por estado y el detalle (HU-10) se agregan después.
import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import Field from '../../shared/components/Field';
import Alert from '../../shared/components/Alert';
import { projectService } from '../services/projectService';
import { clientService } from '../../crm/services/clientService';
import { validateProject, projectStatusLabel } from '../model/projectRules';
import { hasErrors } from '../../shared/utils/validation';
import { formatDate } from '../../shared/utils/format';

const emptyProject = { nombre: '', clienteId: '', descripcion: '', fechaInicio: '', fechaFin: '' };

export default function ProjectsPage() {
  const [projects, setProjects] = useState([]);
  const [loading, setLoading] = useState(true);
  const [loadError, setLoadError] = useState('');
  const [reload, setReload] = useState(0);

  const [clients, setClients] = useState([]);
  const [showForm, setShowForm] = useState(false);
  const [form, setForm] = useState(emptyProject);
  const [errors, setErrors] = useState({});
  const [formError, setFormError] = useState('');
  const [success, setSuccess] = useState('');
  const [saving, setSaving] = useState(false);

  useEffect(() => {
    setLoading(true);
    projectService.getAll()
      .then((data) => { setProjects(data); setLoadError(''); })
      .catch((error) => setLoadError(error.message))
      .finally(() => setLoading(false));
  }, [reload]);

  useEffect(() => {
    clientService.getAll().then(setClients).catch(() => setClients([]));
  }, []);

  const openForm = () => { setShowForm(true); setSuccess(''); };
  const closeForm = () => { setShowForm(false); setForm(emptyProject); setErrors({}); setFormError(''); };

  const handleSubmit = async (event) => {
    event.preventDefault();
    setFormError('');
    const validation = validateProject(form);
    setErrors(validation);
    if (hasErrors(validation)) return;
    setSaving(true);
    try {
      const created = await projectService.create(form);
      setSuccess(`Proyecto "${created.nombre}" creado con estado ${projectStatusLabel(created.estado)}.`);
      closeForm();
      setReload((n) => n + 1);
    } catch (error) {
      setErrors(error.errors ?? {});
      setFormError(error.errors ? '' : error.message);
    } finally {
      setSaving(false);
    }
  };

  const onChange = (e) => setForm({ ...form, [e.target.name]: e.target.value });

  let emptyMessage = null;
  if (!loading && projects.length === 0) {
    emptyMessage = 'Aún no tienes proyectos registrados.';
  }

  return (
    <>
      <header className="page-header">
        <h1>Proyectos</h1>
        <p>Crea proyectos para clientes propios.</p>
      </header>

      <div className="toolbar">
        <div />
        <button type="button" className="btn" onClick={openForm}>Nuevo proyecto</button>
      </div>

      <Alert type="success">{success}</Alert>
      <Alert>{loadError}</Alert>

      <div className="table-wrap">
        <table>
          <thead>
            <tr><th>Proyecto</th><th>Cliente</th><th>Estado</th><th>Fecha fin</th></tr>
          </thead>
          <tbody>
            {projects.map((p) => (
              <tr key={p.id}>
                <td>{p.nombre}</td>
                <td>{p.clienteNombre}</td>
                <td><span className={`badge badge-${p.estado.toLowerCase()}`}>{projectStatusLabel(p.estado)}</span></td>
                <td>{formatDate(p.fechaFin)}</td>
              </tr>
            ))}
            {emptyMessage && <tr><td colSpan={4} className="empty">{emptyMessage}</td></tr>}
          </tbody>
        </table>
      </div>

      {showForm && (
        <section className="card form-card">
          <h2>Nuevo proyecto</h2>
          {clients.length === 0 ? (
            <p>Primero registra un cliente en <Link to="/clientes">Clientes</Link>: todo proyecto debe pertenecer a un cliente.</p>
          ) : (
            <form onSubmit={handleSubmit} noValidate>
              <div className="grid-2">
                <Field label="Nombre" name="nombre" required value={form.nombre} onChange={onChange} error={errors.nombre} placeholder="Identidad visual" autoFocus />
                <Field as="select" label="Cliente" name="clienteId" required value={form.clienteId} onChange={onChange} error={errors.clienteId}>
                  <option value="">Selecciona un cliente</option>
                  {clients.map((c) => <option key={c.id} value={c.id}>{c.nombre}</option>)}
                </Field>
              </div>
              <Field label="Descripción" name="descripcion" value={form.descripcion} onChange={onChange} placeholder="Logotipo, paleta y manual de marca" />
              <div className="grid-2">
                <Field label="Fecha de inicio" name="fechaInicio" type="date" required value={form.fechaInicio} onChange={onChange} error={errors.fechaInicio} />
                <Field label="Fecha estimada de fin" name="fechaFin" type="date" required value={form.fechaFin} onChange={onChange} error={errors.fechaFin} />
              </div>
              <Alert>{formError}</Alert>
              <div className="form-footer">
                <span>Estado inicial: Pendiente</span>
                <div className="actions">
                  <button type="button" className="btn btn-secondary" onClick={closeForm}>Cancelar</button>
                  <button type="submit" className="btn" disabled={saving}>{saving ? 'Guardando…' : 'Guardar'}</button>
                </div>
              </div>
            </form>
          )}
        </section>
      )}
    </>
  );
}
