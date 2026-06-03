package com.proyecto.proyecto.websocket;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class ChatWebSocketHandler extends TextWebSocketHandler {

    private static final Set<WebSocketSession> sessions = Collections.synchronizedSet(new HashSet<>());
    private static final Map<String, DatosSesion> sesiones = Collections.synchronizedMap(new HashMap<>());
    private static final Map<String, List<Map<String, Object>>> historialPorCliente = Collections.synchronizedMap(new HashMap<>());
    private static final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        // AQUI SE ESTABLECE LA CONEXION: Cuando un cliente se conecta a /ws/chat
        System.out.println(">>> USO DEL SOCKET: nueva conexion WebSocket establecida");

        // Se extraen los parametros del cliente (usuario, cliente, rol)
        DatosSesion datos = new DatosSesion(
            obtenerParametro(session, "usuario", "Usuario" + session.getId().substring(0, 5)),
            obtenerParametro(session, "cliente", "1"),
            obtenerParametro(session, "rol", "cliente")
        );

        // Se agrega la sesion a las colecciones sincronizadas (thread-safe)
        sessions.add(session);  // Agregar a Set de sesiones activas
        sesiones.put(session.getId(), datos);  // Mapear ID sesion a datos del usuario

        System.out.println("\n=== WEBSOCKET CONECTADO ===");
        System.out.println("Usuario: " + datos.usuario());
        System.out.println("Rol: " + datos.rol());
        System.out.println("Chat cliente: " + datos.clienteId());
        System.out.println("Sesiones activas: " + sessions.size());
        System.out.println("============================\n");

        enviarSistema(datos.usuario() + " se conectó", datos.clienteId());
        enviarHistorial(session, datos);
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        //  AQUÍ SE RECIBEN MENSAJES: Cuando un cliente envía un mensaje por WebSocket
        System.out.println(">>> USO DEL SOCKET: mensaje recibido y reenviado por WebSocket");

        DatosSesion datos = sesiones.get(session.getId());
        if (datos == null) {
            return;
        }

        Map<String, Object> entrada = leerMensaje(message.getPayload());
        String contenido = String.valueOf(entrada.getOrDefault("contenido", message.getPayload()));
        String tipo = String.valueOf(entrada.getOrDefault("tipo", "mensaje"));
        String clienteDestino = datos.esBar()
            ? String.valueOf(entrada.getOrDefault("clienteId", "bar"))
            : datos.clienteId();

        // Se construye un mapa con el mensaje a enviar a todos los clientes
        Map<String, Object> salida = new LinkedHashMap<>();
        salida.put("tipo", tipo);
        salida.put("usuario", datos.usuario());
        salida.put("clienteId", clienteDestino);
        salida.put("contenido", contenido);
        salida.put("hora", LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss")));

        System.out.println("\n=== MENSAJE CHAT ===");
        System.out.println("De: " + datos.usuario());
        System.out.println("Cliente: " + clienteDestino);
        System.out.println("Tipo: " + tipo);
        System.out.println("Contenido: " + contenido);
        System.out.println("====================\n");

        // Se guarda en historial y se envía a todos los clientes conectados
        guardarEnHistorial(clienteDestino, salida);
        enviarASala(clienteDestino, salida);
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws Exception {
        // AQUI MUERE EL SOCKET: Cuando un cliente se desconecta o cierra la conexion
        // Se eliminan sus datos de las colecciones sincronizadas
        sessions.remove(session);  // Remover de Set de sesiones activas
        DatosSesion datos = sesiones.remove(session.getId());  // Remover del mapa de usuarios

        // Se notifica a todos los clientes que alguien se desconecto
        if (datos != null) {
            enviarSistema(datos.usuario() + " se desconectó", datos.clienteId());
        }
    }

    private Map<String, Object> leerMensaje(String payload) {
        try {
            return objectMapper.readValue(payload, Map.class);
        } catch (Exception e) {
            Map<String, Object> mensaje = new HashMap<>();
            mensaje.put("contenido", payload);
            mensaje.put("tipo", "mensaje");
            return mensaje;
        }
    }

    private void enviarSistema(String contenido, String clienteId) throws Exception {
        Map<String, Object> salida = new LinkedHashMap<>();
        salida.put("tipo", "sistema");
        salida.put("usuario", "Sistema");
        salida.put("clienteId", clienteId);
        salida.put("contenido", contenido);
        salida.put("hora", LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss")));

        enviarASala(clienteId, salida);
    }

    private void guardarEnHistorial(String clienteId, Map<String, Object> mensaje) {
        historialPorCliente.computeIfAbsent(clienteId, key -> Collections.synchronizedList(new ArrayList<>())).add(mensaje);
    }

    private void enviarHistorial(WebSocketSession session, DatosSesion datos) throws Exception {
        if (!session.isOpen()) {
            return;
        }

        if (datos.esBar()) {
            synchronized (historialPorCliente) {
                for (List<Map<String, Object>> historial : historialPorCliente.values()) {
                    enviarMensajes(session, historial);
                }
            }
            return;
        }

        enviarMensajes(session, historialPorCliente.get(datos.clienteId()));
    }

    private void enviarMensajes(WebSocketSession session, List<Map<String, Object>> mensajes) throws Exception {
        if (mensajes == null) {
            return;
        }

        synchronized (mensajes) {
            for (Map<String, Object> mensaje : mensajes) {
                session.sendMessage(new TextMessage(objectMapper.writeValueAsString(mensaje)));
            }
        }
    }

    private void enviarASala(String clienteId, Map<String, Object> mensaje) throws Exception {
        // AQUI SE ENVIAN LOS MENSAJES A LOS CLIENTES CONECTADOS (BROADCASTING)
        String json = objectMapper.writeValueAsString(mensaje);

        // synchronized = Asegurar que no hay race conditions mientras se itera
        synchronized (sessions) {
            for (WebSocketSession session : sessions) {
                DatosSesion datos = sesiones.get(session.getId());
                // Solo se envia si: la sesion esta abierta Y (es Bar O es el cliente correcto)
                if (session.isOpen() && datos != null && (datos.esBar() || datos.clienteId().equals(clienteId))) {
                    session.sendMessage(new TextMessage(json));
                }
            }
        }
    }

    private String obtenerParametro(WebSocketSession session, String nombre, String defecto) {
        if (session.getUri() == null || session.getUri().getQuery() == null) {
            return defecto;
        }

        for (String parametro : session.getUri().getQuery().split("&")) {
            String[] partes = parametro.split("=", 2);
            if (partes.length == 2 && partes[0].equals(nombre)) {
                return URLDecoder.decode(partes[1], StandardCharsets.UTF_8);
            }
        }

        return defecto;
    }

    private record DatosSesion(String usuario, String clienteId, String rol) {
        boolean esBar() {
            return "bar".equalsIgnoreCase(rol);
        }
    }
}
