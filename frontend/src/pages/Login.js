import React, { useState, useContext } from 'react';
import { useNavigate } from 'react-router-dom';
import './Login.css';
import { AuthContext } from '../context/AuthContext';

export default function Login() {
  const [email, setEmail] = useState('');
  const [contraseña, setContraseña] = useState('');
  const [error, setError] = useState('');
  const navigate = useNavigate();
  const { login } = useContext(AuthContext);

  const handleLogin = async (e) => {
    e.preventDefault();
    try {
      const response = await fetch('http://localhost:8080/api/auth/login', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ email, contraseña })
      });

      if (response.ok) {
        const data = await response.json();
        login(data.usuario);
        navigate('/');
      } else {
        setError('Credenciales inválidas');
      }
    } catch (err) {
      setError('Error de conexión');
    }
  };

  return (
    <div className="login-container">
      <div className="login-box">
        <h1>🔐 Login</h1>
        {error && <div className="error">{error}</div>}
        
        <form onSubmit={handleLogin}>
          <div className="form-group">
            <label>📧 Correo Institucional</label>
            <input
              type="email"
              placeholder="tu.email@institucion.com"
              value={email}
              onChange={(e) => setEmail(e.target.value)}
              required
            />
          </div>

          <div className="form-group">
            <label>🔑 Contraseña</label>
            <input
              type="password"
              placeholder="Tu contraseña"
              value={contraseña}
              onChange={(e) => setContraseña(e.target.value)}
              required
            />
          </div>

          <button type="submit">Ingresar</button>
        </form>

        <div className="links">
          ¿No tienes cuenta? <a href="/registro">Registrarse aquí</a>
        </div>
      </div>
    </div>
  );
}
