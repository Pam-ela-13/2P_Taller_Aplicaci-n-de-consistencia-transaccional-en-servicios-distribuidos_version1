import React, { useEffect, useState } from 'react';
import Navbar from '../components/Navbar';
import './Pedidos.css';

const API_URL = 'http://localhost:8080/api/pedidos';

function nombreCliente(usuario) {
  if (!usuario) {
    return 'Cliente sin identificar';
  }

  if (usuario.id === 1) {
    return 'Cliente 1';
  }

  if (usuario.id === 2) {
    return 'Cliente 2';
  }

  return usuario.nombre || `Cliente ${usuario.id}`;
}

export default function Pedidos() {
  const [pedidos, setPedidos] = useState([]);

  const cargarPedidos = () => {
    fetch(`${API_URL}/dia`)
      .then(r => r.json())
      .then(data => setPedidos(data))
      .catch(() => setPedidos([]));
  };

  useEffect(() => {
    cargarPedidos();
    const interval = setInterval(cargarPedidos, 2000);
    return () => clearInterval(interval);
  }, []);

  const getEstadoClass = (estado) => {
    return `estado-${estado.toLowerCase()}`;
  };

  const marcarEntregado = async (pedidoId) => {
    await fetch(`${API_URL}/${pedidoId}/estado/ENTREGADO`, {
      method: 'PUT'
    });
    cargarPedidos();
  };

  return (
    <>
      <Navbar />
      <div className="pedidos-container">
        <div className="pedidos-section">
          <h2>Pedidos del día</h2>

          {pedidos.length === 0 ? (
            <div className="empty-state">
              <p>No hay pedidos registrados hoy.</p>
              <a href="/chat?cliente=1">Crear pedido desde el chat</a>
            </div>
          ) : (
            <div className="pedidos-grid">
              {pedidos.map(pedido => (
                <div key={pedido.id} className="pedido-card">
                  <div className="pedido-header">
                    <div>
                      <div className="pedido-id">Pedido #{pedido.id}</div>
                      <div className="pedido-cliente">{nombreCliente(pedido.usuario)}</div>
                    </div>
                    <div className={`pedido-estado ${getEstadoClass(pedido.estado)}`}>
                      {pedido.estado}
                    </div>
                  </div>

                  <div className="pedido-info">
                    <p>Fecha: <strong>{new Date(pedido.fechaCreacion).toLocaleString()}</strong></p>
                    <p>Cliente: <strong>{nombreCliente(pedido.usuario)}</strong></p>
                  </div>

                  <div className="pedido-detalles">
                    <strong>Productos:</strong>
                    {pedido.detalles.map((detalle, i) => (
                      <div key={i} style={{ padding: '5px 0' }}>
                        - {detalle}
                      </div>
                    ))}
                  </div>

                  <div className="pedido-total">
                    ${Number(pedido.total).toFixed(2)}
                  </div>

                  {pedido.numeroHilo && (
                    <div className="hilo-info">
                      Procesado por hilo: <strong>{pedido.numeroHilo}</strong>
                    </div>
                  )}

                  {pedido.estado !== 'ENTREGADO' && (
                    <button className="btn-entregado" onClick={() => marcarEntregado(pedido.id)}>
                      Marcar como entregado
                    </button>
                  )}
                </div>
              ))}
            </div>
          )}
        </div>
      </div>
    </>
  );
}
