import React, { useContext } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import './Navbar.css';
import { AuthContext } from '../context/AuthContext';

export default function Navbar() {
  const { usuario, logout } = useContext(AuthContext);
  const navigate = useNavigate();

  const handleLogout = () => {
    logout();
    navigate('/login');
  };

  return (
    <div className="navbar">
      <div>
        <h1>🍽️ Bar Distribuido</h1>
      </div>
      <div className="navbar-center">
        <span className="usuario-info">
          {usuario?.nombre} 
          {usuario?.rol === 'BARISTA' && ' (Barista)'}
          {usuario?.rol === 'CLIENTE' && ' (Cliente)'}
        </span>
      </div>
      <div className="navbar-links">
        <Link to="/">📍 Inicio</Link>
        <Link to="/chat">💬 Chat</Link>
        <Link to="/pedidos">📋 Pedidos</Link>
        <Link to="/perfil">👤 Perfil</Link>
        <button onClick={handleLogout} className="logout-btn">🚪 Salir</button>
      </div>
    </div>
  );
}
