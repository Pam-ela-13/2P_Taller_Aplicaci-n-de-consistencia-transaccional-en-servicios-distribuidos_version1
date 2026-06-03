import React, { useEffect, useMemo, useState } from 'react';
import { useLocation } from 'react-router-dom';
import Navbar from '../components/Navbar';
import './Chat.css';

const API_URL = 'http://localhost:8080';
const WS_URL = 'ws://localhost:8080/ws/chat';

const CLIENTES = {
  '1': { id: 1, nombre: 'Cliente 1' },
  '2': { id: 2, nombre: 'Cliente 2' }
};

export default function Chat() {
  const location = useLocation();
  const params = useMemo(() => new URLSearchParams(location.search), [location.search]);
  const esBar = params.get('bar') === '1';
  const clienteId = params.get('cliente') || '1';
  const cliente = CLIENTES[clienteId] || CLIENTES['1'];
  const nombreUsuario = esBar ? 'Bar' : cliente.nombre;

  const [mensajes, setMensajes] = useState([]);
  const [inputMensaje, setInputMensaje] = useState('');
  const [ws, setWs] = useState(null);
  const [estado, setEstado] = useState('Conectando...');
  const [productos, setProductos] = useState([]);
  const [carrito, setCarrito] = useState([]);
  const [clienteRespuesta, setClienteRespuesta] = useState('1');

  const mensajesVisibles = esBar
    ? mensajes.filter(msg => String(msg.clienteId) === clienteRespuesta)
    : mensajes;

  useEffect(() => {
    fetch(`${API_URL}/api/productos`)
      .then(r => r.json())
      .then(data => setProductos(data))
      .catch(() => setProductos([]));
  }, []);

  useEffect(() => {
    const salaCliente = esBar ? 'bar' : clienteId;
    const websocket = new WebSocket(
      `${WS_URL}?usuario=${encodeURIComponent(nombreUsuario)}&cliente=${salaCliente}&rol=${esBar ? 'bar' : 'cliente'}`
    );

    websocket.onopen = () => {
      setEstado('En línea');
      setWs(websocket);
    };

    websocket.onmessage = (event) => {
      const data = JSON.parse(event.data);
      setMensajes(prev => [...prev, data]);
    };

    websocket.onerror = () => setEstado('Error');
    websocket.onclose = () => setEstado('Desconectado');

    return () => websocket.close();
  }, [clienteId, esBar, nombreUsuario]);

  const enviarPorSocket = (contenido, tipo = 'mensaje') => {
    if (!ws || ws.readyState !== WebSocket.OPEN || !contenido.trim()) {
      return;
    }

    ws.send(JSON.stringify({
      tipo,
      contenido,
      clienteId: esBar ? clienteRespuesta : clienteId
    }));
  };

  const enviarMensaje = () => {
    enviarPorSocket(inputMensaje);
    setInputMensaje('');
  };

  const enviarOpcion = (texto) => {
    enviarPorSocket(texto, 'opcion');
  };

  const actualizarUltimoPedidoCliente = async (estado) => {
    const response = await fetch(`${API_URL}/api/pedidos/dia`);
    const pedidos = await response.json();
    const pedidoCliente = pedidos.find(pedido => String(pedido.usuario?.id) === String(clienteRespuesta));

    if (!pedidoCliente) {
      enviarPorSocket(`No encontré pedidos activos para Cliente ${clienteRespuesta}.`, 'sistema');
      return false;
    }

    await fetch(`${API_URL}/api/pedidos/${pedidoCliente.id}/estado/${estado}`, {
      method: 'PUT'
    });

    return true;
  };

  const enviarRespuestaBar = async (texto, estado) => {
    if (estado) {
      await actualizarUltimoPedidoCliente(estado);
    }

    enviarOpcion(texto);
  };

  const agregarProducto = (producto) => {
    setCarrito(prev => [...prev, producto]);
    enviarPorSocket(`Agregué al pedido: ${producto.nombre}`, 'pedido');
  };

  const crearPedido = async () => {
    if (carrito.length === 0) {
      enviarPorSocket('Quiero hacer un pedido. Estoy eligiendo productos.', 'pedido');
      return;
    }

    const total = carrito.reduce((sum, p) => sum + Number(p.precio), 0);
    const detalles = carrito.map(p => p.nombre);

    const response = await fetch(`${API_URL}/api/pedidos/crear`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ usuarioId: cliente.id, detalles, total })
    });

    const pedido = await response.json();

    await fetch(`${API_URL}/api/pedidos/procesar/${pedido.id}`, {
      method: 'POST'
    });

    enviarPorSocket(
      `Pedido #${pedido.id} creado: ${detalles.join(', ')}. Total: $${total.toFixed(2)}. Se está procesando en un hilo.`,
      'pedido'
    );
    setCarrito([]);
  };

  const enviarComprobante = (event) => {
    const archivo = event.target.files?.[0];
    if (!archivo) {
      return;
    }

    enviarPorSocket(`Comprobante de pago enviado: ${archivo.name}`, 'comprobante');
    event.target.value = '';
  };

  return (
    <>
      <Navbar />
      <div className="chat-layout">
        <aside className="chat-panel">
          <h3>Modo demo</h3>
          <a href="/chat?cliente=1">Abrir Cliente 1</a>
          <a href="/chat?cliente=2">Abrir Cliente 2</a>
          <a href="/chat?bar=1">Abrir Bar</a>

          {esBar && (
            <>
            <h3>Responder a</h3>
              <select value={clienteRespuesta} onChange={(e) => setClienteRespuesta(e.target.value)}>
                <option value="1">Cliente 1</option>
                <option value="2">Cliente 2</option>
              </select>
              <p className="chat-help">La conversación mostrada abajo cambia según este cliente.</p>
            </>
          )}

          <h3>Opciones rápidas</h3>
          {esBar ? (
            <>
              <button onClick={() => enviarRespuestaBar('Estimado cliente, su pedido fue recibido y está siendo preparado.', 'PREPARANDO')}>
                Pedido recibido
              </button>
              <button onClick={() => enviarRespuestaBar('Estimado cliente, su pago fue verificado correctamente.')}>
                Pago verificado
              </button>
              <button onClick={() => enviarRespuestaBar('Estimado cliente, su pedido está listo para ser retirado.', 'LISTO')}>
                Pedido listo
              </button>
              <button onClick={() => enviarRespuestaBar('Estimado cliente, por favor envíe el comprobante de pago para continuar.')}>
                Solicitar comprobante
              </button>
            </>
          ) : (
            <>
              <button onClick={() => enviarOpcion('Hola, quiero hacer un pedido')}>Quiero hacer un pedido</button>
              <button onClick={() => enviarOpcion('¿Cuál es el total a pagar?')}>Consultar total</button>
              <button onClick={() => enviarOpcion('Ya realicé el pago')}>Ya pagué</button>
              <button onClick={() => enviarOpcion('¿Mi pedido ya está listo?')}>Estado del pedido</button>
            </>
          )}

          {!esBar && (
            <>
              <h3>Productos</h3>
              <div className="productos-chat">
                {productos.slice(0, 6).map(producto => (
                  <button key={producto.id} onClick={() => agregarProducto(producto)}>
                    {producto.nombre} - ${Number(producto.precio).toFixed(2)}
                  </button>
                ))}
              </div>
              <button className="primary-action" onClick={crearPedido}>Crear pedido en el chat</button>
              <label className="file-action">
                Enviar comprobante
                <input type="file" accept="image/*,.pdf" onChange={enviarComprobante} />
              </label>
            </>
          )}
        </aside>

        <main className="chat-container">
          <div className="chat-header">
            <div>
              <h2>{esBar ? 'Chat del Bar' : `Chat ${cliente.nombre} con el Bar`}</h2>
              <p>{esBar ? 'Recibe mensajes de Cliente 1 y Cliente 2' : 'Sala privada de este cliente'}</p>
            </div>
            <div className="status-indicator">
              <span className={`status-dot ${estado.includes('En línea') ? '' : 'offline'}`}></span>
              <span>{estado}</span>
            </div>
          </div>

          <div className="messages">
            {mensajesVisibles.length === 0 && (
              <div className="system-message">
                No hay mensajes para este cliente todavía.
              </div>
            )}

            {mensajesVisibles.map((msg, i) => {
              const propio = msg.usuario === nombreUsuario;
              return (
                <div key={i} className={msg.tipo === 'sistema' ? 'system-message' : `message ${propio ? 'own' : ''}`}>
                  {msg.tipo === 'sistema' ? (
                    msg.contenido
                  ) : (
                    <div className={`message-content tipo-${msg.tipo}`}>
                      <div className="message-user">
                        {msg.usuario} {msg.clienteId && msg.clienteId !== 'bar' ? `(Cliente ${msg.clienteId})` : ''}
                      </div>
                      <div>{msg.contenido}</div>
                      <div className="message-time">{msg.hora}</div>
                    </div>
                  )}
                </div>
              );
            })}
          </div>

          <div className="input-area">
            <input
              type="text"
              placeholder={esBar ? 'Responder al cliente...' : 'Escribe al bar...'}
              value={inputMensaje}
              onChange={(e) => setInputMensaje(e.target.value)}
              onKeyDown={(e) => e.key === 'Enter' && enviarMensaje()}
            />
            <button onClick={enviarMensaje}>Enviar</button>
          </div>
        </main>
      </div>
    </>
  );
}
