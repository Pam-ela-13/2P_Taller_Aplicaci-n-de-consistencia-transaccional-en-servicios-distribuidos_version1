import React, { useContext } from 'react';
import { useNavigate } from 'react-router-dom';
import Navbar from '../components/Navbar';
import './Perfil.css';
import { AuthContext } from '../context/AuthContext';

export default function Perfil() {
  const { usuario, logout } = useContext(AuthContext);
  const navigate = useNavigate();

  const handleLogout = () => {
    logout();
    navigate('/login');
  };

  return (
    <>
      <Navbar />
      <div className="perfil-container">
        <div className="perfil-card">
          <div className="perfil-header">
            <div className="perfil-avatar">
              {usuario?.nombre?.charAt(0).toUpperCase()}
            </div>
            <div className="perfil-info">
              <h1>{usuario?.nombre}</h1>
              <p className="perfil-rol">
                {usuario?.rol === 'CLIENTE' && '👥 Cliente'}
                {usuario?.rol === 'BARISTA' && '☕ Barista'}
                {usuario?.rol === 'ADMIN' && '⚙️ Admin'}
              </p>
            </div>
          </div>

          <div className="perfil-details">
            <div className="detail-item">
              <label>📧 Correo</label>
              <p>{usuario?.email}</p>
            </div>

            <div className="detail-item">
              <label>🆔 ID Usuario</label>
              <p>{usuario?.id}</p>
            </div>

            <div className="detail-item">
              <label>🔐 Rol</label>
              <p>
                {usuario?.rol === 'CLIENTE' && 'Cliente del Bar'}
                {usuario?.rol === 'BARISTA' && 'Encargado del Bar'}
                {usuario?.rol === 'ADMIN' && 'Administrador'}
              </p>
            </div>
          </div>

          <div className="perfil-actions">
            <button onClick={() => navigate('/')} className="btn-primary">
              ← Volver a Inicio
            </button>
            <button onClick={handleLogout} className="btn-danger">
              🚪 Cerrar Sesión
            </button>
          </div>
        </div>
      </div>
    </>
  );
}
