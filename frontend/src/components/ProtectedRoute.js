import React, { useContext } from 'react';
import { Navigate } from 'react-router-dom';
import { AuthContext } from '../context/AuthContext';

export default function ProtectedRoute({ children }) {
  const { usuario, cargando } = useContext(AuthContext);

  if (cargando) {
    return <div style={{ padding: '20px', textAlign: 'center' }}>Cargando...</div>;
  }

  if (!usuario || !usuario.id) {
    return <Navigate to="/login" />;
  }

  return children;
}
