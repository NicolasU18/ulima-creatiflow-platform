// M-01. Acceso: registro (HU-01) e inicio de sesión (HU-02).
import { useState } from 'react';
import { Navigate, useLocation, useNavigate } from 'react-router-dom';
import Field from '../../shared/components/Field';
import Alert from '../../shared/components/Alert';
import { useAuth } from '../context/AuthContext';
import { authService } from '../services/authService';
import { validateSignIn, validateSignUp } from '../model/userRules';
import { hasErrors } from '../../shared/utils/validation';

const emptyRegister = { nombre: '', correo: '', password: '' };
const emptyLogin = { correo: '', password: '' };

export default function AuthPage() {
  const { user, login } = useAuth();
  const navigate = useNavigate();
  const location = useLocation();

  const [registerForm, setRegisterForm] = useState(emptyRegister);
  const [registerErrors, setRegisterErrors] = useState({});
  const [registerMessage, setRegisterMessage] = useState('');
  const [registerError, setRegisterError] = useState('');
  const [registering, setRegistering] = useState(false);

  const [loginForm, setLoginForm] = useState(emptyLogin);
  const [loginErrors, setLoginErrors] = useState({});
  const [loginError, setLoginError] = useState(
    location.state?.reason === 'auth' ? 'Debes iniciar sesión para acceder a esa página.' : '',
  );
  const [loggingIn, setLoggingIn] = useState(false);

  if (user) return <Navigate to="/clientes" replace />;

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
      setLoginForm({ correo: registerForm.correo.trim(), password: '' });
      setRegisterForm(emptyRegister);
    } catch (error) {
      setRegisterErrors(error.errors ?? {});
      setRegisterError(error.errors ? '' : error.message);
    } finally {
      setRegistering(false);
    }
  };

  const handleLogin = async (event) => {
    event.preventDefault();
    setLoginError('');
    const errors = validateSignIn(loginForm);
    setLoginErrors(errors);
    if (hasErrors(errors)) return;
    setLoggingIn(true);
    try {
      await login(loginForm);
      // Tras iniciar sesión se muestra la lista de clientes (HU-02 esc. 1).
      navigate('/clientes', { replace: true });
    } catch (error) {
      setLoginErrors(error.errors ?? {});
      setLoginError(error.message);
      setLoggingIn(false);
    }
  };

  const onRegisterChange = (e) => setRegisterForm({ ...registerForm, [e.target.name]: e.target.value });
  const onLoginChange = (e) => setLoginForm({ ...loginForm, [e.target.name]: e.target.value });

  return (
    <div className="auth-page">
      <header className="page-header">
        <h1>CreatiFlow | Acceso a la cuenta</h1>
        <p>Regístrate o inicia sesión para gestionar tu actividad profesional.</p>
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

        <section className="card auth-card">
          <h2>Iniciar sesión</h2>
          <form onSubmit={handleLogin} noValidate>
            <Field label="Correo electrónico" name="correo" id="login-correo" type="email" value={loginForm.correo}
              onChange={onLoginChange} error={loginErrors.correo} placeholder="ana@correo.com" autoComplete="username" />
            <Field label="Contraseña" name="password" id="login-password" type="password" value={loginForm.password}
              onChange={onLoginChange} error={loginErrors.password} autoComplete="current-password" />
            <Alert>{loginError}</Alert>
            <button type="submit" className="btn btn-block" disabled={loggingIn}>
              {loggingIn ? 'Ingresando…' : 'Entrar'}
            </button>
          </form>
          <button type="button" className="link-button" onClick={() => document.getElementById('f-nombre')?.focus()}>
            ¿No tienes cuenta? Regístrate.
          </button>
        </section>
      </div>
    </div>
  );
}
