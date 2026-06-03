import React, { useState, useContext } from 'react';
import { useNavigate } from 'react-router-dom';
import './Registro.css';
import { AuthContext } from '../context/AuthContext';

export default function Registro() {
  const [email, setEmail] = useState('');
  const [nombre, setNombre] = useState('');
  const [contraseña, setContraseña] = useState('');
  const [rol, setRol] = useState('CLIENTE');
  const [error, setError] = useState('');
  const navigate = useNavigate();
  const { login } = useContext(AuthContext);

  const handleRegistro = async (e) => {
    e.preventDefault();
    try {
      const response = await fetch('http://localhost:8080/api/auth/registro', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ email, nombre, contraseña, rol })
      });

      if (response.ok) {
        const data = await response.json();
        login(data.usuario);
        navigate('/');
      } else {
        setError('Error al registrar');
      }
    } catch (err) {
      setError('Error de conexión');
    }
  };

  return (
    <div className="registro-container">
      <div className="registro-box">
        <h1>📝 Registro</h1>
        {error && <div className="error">{error}</div>}

        <form onSubmit={handleRegistro}>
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
            <label>👤 Nombre Completo</label>
            <input
              type="text"
              placeholder="Tu nombre"
              value={nombre}
              onChange={(e) => setNombre(e.target.value)}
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

          <div className="form-group">
            <label>👥 Tipo de Usuario</label>
            <select value={rol} onChange={(e) => setRol(e.target.value)}>
              <option value="CLIENTE">Cliente</option>
              <option value="BARISTA">Barista</option>
            </select>
          </div>

          <button type="submit">Crear Cuenta</button>
        </form>

        <div className="links">
          ¿Ya tienes cuenta? <a href="/login">Inicia sesión aquí</a>
        </div>
      </div>
    </div>
  );
}
