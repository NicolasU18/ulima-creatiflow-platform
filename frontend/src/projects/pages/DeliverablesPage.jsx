// M-06. Consulta de entregables pendientes (HU-17).
import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import Alert from '../../shared/components/Alert';
import { deliverableService } from '../services/deliverableService';
import { formatDate } from '../../shared/utils/format';

export default function DeliverablesPage() {
  const [items, setItems] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    deliverableService.getPending()
      .then(setItems)
      .catch((e) => setError(e.message))
      .finally(() => setLoading(false));
  }, []);

  return (
    <>
      <header className="page-header">
        <h1>Entregables pendientes</h1>
        <p>Ordenados por fecha de entrega más próxima.</p>
      </header>
      <Alert>{error}</Alert>
      <div className="table-wrap">
        <table>
          <thead>
            <tr><th>Entregable</th><th>Proyecto</th><th>Cliente</th><th>Fecha</th></tr>
          </thead>
          <tbody>
            {items.map((e) => (
              <tr key={e.id}>
                <td>{e.titulo}</td>
                <td><Link to={`/proyectos/${e.proyectoId}`}>{e.proyectoNombre}</Link></td>
                <td>{e.clienteNombre}</td>
                <td>{formatDate(e.fechaEntrega)}</td>
              </tr>
            ))}
            {!loading && items.length === 0 && (
              <tr><td colSpan={4} className="empty">No hay entregables pendientes.</td></tr>
            )}
          </tbody>
        </table>
      </div>
    </>
  );
}
