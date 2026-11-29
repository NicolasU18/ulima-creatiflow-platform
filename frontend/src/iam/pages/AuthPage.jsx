// M-01. Acceso: registro (HU-01). El inicio de sesión (HU-02) se agrega en el siguiente paquete.
import { useState } from 'react';
import Field from '../../shared/components/Field';
import Alert from '../../shared/components/Alert';
import { authService } from '../services/authService';
import { validateSignUp } from '../model/userRules';
import { hasErrors } from '../../shared/utils/validation';

const emptyRegister = { nombre: '', correo: '', password: '' };

export default function AuthPage() {
  const [registerForm, setRegisterForm] = useState(emptyRegister);
  const [registerErrors, setRegisterErrors] = useState({});
  const [registerMessage, setRegisterMessage] = useState('');
  const [registerError, setRegisterError] = useState('');
  const [registering, setRegistering] = useState(false);

  const handleRegister = async (event) => {
    event.preventDefault();
    setRegisterMessage('');
    setRegisterError('');
    const errors = validateSignUp(registerForm);
    setRegisterErrors(errors);
    if (hasErrors(errors)) return;
    setRegistering(true);
    try {
      await authService.signUp(registerForm);
      // Registro exitoso: se pide iniciar sesión (HU-01 esc. 1).
      setRegisterMessage('Cuenta creada correctamente. Ahora inicia sesión.');
      setRegisterForm(emptyRegister);
    } catch (error) {
      setRegisterErrors(error.errors ?? {});
      setRegisterError(error.errors ? '' : error.message);
    } finally {
      setRegistering(false);
    }
  };

  const onRegisterChange = (e) => setRegisterForm({ ...registerForm, [e.target.name]: e.target.value });

  return (
    <div className="auth-page">
      <header className="page-header">
        <h1>CreatiFlow | Acceso a la cuenta</h1>
        <p>Regístrate para gestionar tu actividad profesional.</p>
      </header>

      <div className="auth-grid">
        <section className="card auth-card">
          <h2>Crear cuenta</h2>
          <form onSubmit={handleRegister} noValidate>
            <Field label="Nombre completo" name="nombre" required value={registerForm.nombre}
              onChange={onRegisterChange} error={registerErrors.nombre} placeholder="Ana Torres" autoComplete="name" />
            <Field label="Correo electrónico" name="correo" type="email" required value={registerForm.correo}
              onChange={onRegisterChange} error={registerErrors.correo} placeholder="ana@correo.com" autoComplete="email" />
            <Field label="Contraseña" name="password" type="password" required value={registerForm.password}
              onChange={onRegisterChange} error={registerErrors.password} autoComplete="new-password" />
            <p className="hint">Mínimo 8 caracteres, letras y números.</p>
            <Alert type="success">{registerMessage}</Alert>
            <Alert>{registerError}</Alert>
            <button type="submit" className="btn btn-block" disabled={registering}>
              {registering ? 'Registrando…' : 'Registrarme'}
            </button>
          </form>
        </section>

      </div>
    </div>
  );
}
