import React, { useState, useEffect, useContext } from 'react';
import Navbar from '../components/Navbar';
import './Index.css';
import { AuthContext } from '../context/AuthContext';

export default function Index() {
  const [productos, setProductos] = useState([]);
  const [recomendaciones, setRecomendaciones] = useState([]);
  const [carrito, setCarrito] = useState([]);
  const [cargando, setCargando] = useState(true);
  const { usuario } = useContext(AuthContext);

  useEffect(() => {
    Promise.all([
      fetch('http://localhost:8080/api/productos').then(r => r.json()),
      fetch('http://localhost:8080/api/recomendaciones').then(r => r.json())
    ])
      .then(([prodData, recData]) => {
        setProductos(prodData || []);
        setRecomendaciones(recData || generarRecomendacionesSimuladas());
        setCargando(false);
      })
      .catch(() => {
        setProductos([]);
        setRecomendaciones(generarRecomendacionesSimuladas());
        setCargando(false);
      });
  }, []);

  const generarRecomendacionesSimuladas = () => {
    return [
      { id: 1, producto: 'Combo Saludable', razon: '⭐ Lo más vendido hoy' },
      { id: 2, producto: 'Jugo Natural', razon: '💪 Ideal para la mañana' },
      { id: 3, producto: 'Sandwich Integral', razon: '❤️ Recomendado para ti' }
    ];
  };

  const agregarAlCarrito = (producto) => {
    setCarrito([...carrito, producto]);
  };

  const eliminarDelCarrito = (index) => {
    setCarrito(carrito.filter((_, i) => i !== index));
  };

  const realizarPedido = async () => {
    if (carrito.length === 0) {
      alert('Agrega productos antes de hacer un pedido');
      return;
    }

    const detalles = carrito.map(p => p.nombre);
    const totalPedido = carrito.reduce((sum, p) => sum + parseFloat(p.precio || 0), 0);

    try {
      const response = await fetch('http://localhost:8080/api/pedidos/crear', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ usuarioId: usuario.id, detalles, total: totalPedido })
      });

      if (response.ok) {
        const pedido = await response.json();
        alert(`✅ Pedido creado. ID: ${pedido.id}`);

        fetch(`http://localhost:8080/api/pedidos/procesar/${pedido.id}`, {
          method: 'POST'
        });

        setCarrito([]);
      } else {
        alert('❌ Error al crear pedido');
      }
    } catch (err) {
      alert('❌ Error de conexión con el servidor');
    }
  };

  const total = carrito.reduce((sum, p) => sum + parseFloat(p.precio || 0), 0).toFixed(2);

  return (
    <>
      <Navbar />
      <div className="container">
        <div className="section">
          <h2>🍔 Menú del Bar</h2>
          {cargando ? (
            <div style={{ textAlign: 'center', padding: '20px' }}>Cargando productos...</div>
          ) : productos.length === 0 ? (
            <div style={{ textAlign: 'center', padding: '20px', color: '#666' }}>
              No hay productos disponibles
            </div>
          ) : (
            <div className="productos-grid">
              {productos.map(p => (
                <div key={p.id} className="producto">
                  <h3>{p.nombre}</h3>
                  <div className="producto-desc">{p.descripcion || 'Producto disponible'}</div>
                  <div className="producto-precio">${parseFloat(p.precio || 0).toFixed(2)}</div>
                  <div className="producto-stock">Stock: {p.cantidad || 'Disponible'}</div>
                  <button onClick={() => agregarAlCarrito(p)}>➕ Agregar</button>
                </div>
              ))}
            </div>
          )}
        </div>

        <div className="recomendaciones">
          <h3>🤖 Recomendado para ti</h3>
          {recomendaciones.map(rec => (
            <div key={rec.id} className="recomendacion-item">
              <strong>{rec.producto}</strong>
              <span>{rec.razon}</span>
            </div>
          ))}
          <p style={{ fontSize: '12px', marginTop: '15px', opacity: 0.8 }}>
            💡 Nuestro sistema inteligente analiza tus preferencias y te sugiere los mejores productos del día.
          </p>
        </div>

        <div className="section">
          <h2>🛒 Tu Pedido</h2>
          <div className="carrito">
            <h4>Productos seleccionados:</h4>
            <div className="carrito-items">
              {carrito.length === 0 ? (
                <p style={{ textAlign: 'center', color: '#999' }}>Ningún producto agregado</p>
              ) : (
                carrito.map((p, i) => (
                  <div key={i} className="carrito-item">
                    <span>{p.nombre}</span>
                    <span>${parseFloat(p.precio || 0).toFixed(2)} <button onClick={() => eliminarDelCarrito(i)}>✕</button></span>
                  </div>
                ))
              )}
            </div>
            <div className="carrito-total">💰 Total: ${total}</div>
            <button onClick={realizarPedido} className="btn-pedido">
              📤 Separar Pedido
            </button>
          </div>
        </div>

        <div className="section">
          <h2>📞 Soporte al Cliente</h2>
          <p>¿Necesitas ayuda? Contáctanos a través del chat.</p>
          <button onClick={() => window.location.href = '/chat'} className="btn-soporte">
            💬 Ir al Chat
          </button>
        </div>
      </div>
    </>
  );
}
