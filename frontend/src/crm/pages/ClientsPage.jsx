// M-03. Cartera de clientes: registro (HU-05) y consulta/búsqueda (HU-06).
import { useEffect, useState } from 'react';
import Field from '../../shared/components/Field';
import Alert from '../../shared/components/Alert';
import { clientService } from '../services/clientService';
import { validateClient } from '../model/clientRules';
import { hasErrors } from '../../shared/utils/validation';

const emptyClient = { nombre: '', empresa: '', correo: '', telefono: '', notas: '' };

export default function ClientsPage() {
  const [clients, setClients] = useState([]);
  const [search, setSearch] = useState('');
  const [loading, setLoading] = useState(true);
  const [loadError, setLoadError] = useState('');

  const [showForm, setShowForm] = useState(false);
  const [form, setForm] = useState(emptyClient);
  const [errors, setErrors] = useState({});
  const [formError, setFormError] = useState('');
  const [success, setSuccess] = useState('');
  const [saving, setSaving] = useState(false);

  const loadClients = (query) => {
    setLoading(true);
    clientService.getAll(query)
      .then((data) => { setClients(data); setLoadError(''); })
      .catch((error) => setLoadError(error.message))
      .finally(() => setLoading(false));
  };

  // Se vuelve a consultar cada vez que cambia el texto de búsqueda (con una pequeña espera).
  useEffect(() => {
    const timer = setTimeout(() => loadClients(search.trim()), 200);
    return () => clearTimeout(timer);
  }, [search]);

  const openForm = () => { setShowForm(true); setSuccess(''); };
  const closeForm = () => { setShowForm(false); setForm(emptyClient); setErrors({}); setFormError(''); };

  const handleSubmit = async (event) => {
    event.preventDefault();
    setFormError('');
    const validation = validateClient(form);
    setErrors(validation);
    if (hasErrors(validation)) return;
    setSaving(true);
    try {
      const created = await clientService.create(form);
      setSuccess(`Cliente "${created.nombre}" registrado correctamente.`);
      closeForm();
      loadClients(search.trim());
    } catch (error) {
      setErrors(error.errors ?? {});
      setFormError(error.errors ? '' : error.message);
    } finally {
      setSaving(false);
    }
  };

  const onChange = (e) => setForm({ ...form, [e.target.name]: e.target.value });

  let emptyMessage = null;
  if (!loading && clients.length === 0) {
    emptyMessage = search.trim()
      ? 'No existen clientes que coincidan con la búsqueda.'
      : 'Aún no tienes clientes registrados. Usa "Nuevo cliente" para agregar el primero.';
  }

  return (
    <>
      <header className="page-header">
        <h1>Clientes</h1>
        <p>Consulta y registra tu cartera de clientes.</p>
      </header>

      <div className="toolbar">
        <div className="field grow">
          <label htmlFor="buscar">Buscar por nombre o empresa</label>
          <input id="buscar" type="search" value={search} onChange={(e) => setSearch(e.target.value)} placeholder="Ej. Estudio Luna" />
        </div>
        <button type="button" className="btn" onClick={openForm}>Nuevo cliente</button>
      </div>

      <Alert type="success">{success}</Alert>
      <Alert>{loadError}</Alert>

      <div className="table-wrap">
        <table>
          <thead>
            <tr><th>Nombre</th><th>Empresa</th><th>Correo</th><th>Teléfono</th></tr>
          </thead>
          <tbody>
            {clients.map((c) => (
              <tr key={c.id}>
                <td>{c.nombre}</td>
                <td>{c.empresa || '—'}</td>
                <td>{c.correo || '—'}</td>
                <td>{c.telefono || '—'}</td>
              </tr>
            ))}
            {emptyMessage && <tr><td colSpan={4} className="empty">{emptyMessage}</td></tr>}
          </tbody>
        </table>
      </div>

      {showForm && (
        <section className="card form-card">
          <h2>Nuevo cliente</h2>
          <form onSubmit={handleSubmit} noValidate>
            <div className="grid-2">
              <Field label="Nombre" name="nombre" required value={form.nombre} onChange={onChange} error={errors.nombre} placeholder="Estudio Luna" autoFocus />
              <Field label="Empresa" name="empresa" value={form.empresa} onChange={onChange} error={errors.empresa} placeholder="Estudio Luna SAC" />
              <Field label="Correo" name="correo" type="email" value={form.correo} onChange={onChange} error={errors.correo} placeholder="contacto@estudioluna.pe" />
              <Field label="Teléfono" name="telefono" type="tel" value={form.telefono} onChange={onChange} error={errors.telefono} placeholder="987 654 321" />
            </div>
            {errors.contacto && <p className="field-error">{errors.contacto}</p>}
            <div className="form-row-end">
              <Field label="Notas" name="notas" value={form.notas} onChange={onChange} placeholder="Preferencia de contacto por correo" />
              <div className="actions">
                <button type="submit" className="btn" disabled={saving}>{saving ? 'Guardando…' : 'Guardar'}</button>
                <button type="button" className="btn" onClick={closeForm}>Cancelar</button>
              </div>
            </div>
            <Alert>{formError}</Alert>
            <p className="hint">Los campos con * son obligatorios. Ingresa al menos un correo o un teléfono.</p>
          </form>
        </section>
      )}
    </>
  );
}
