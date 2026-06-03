# 🗂️ MAPA VISUAL DEL PROYECTO

## 📍 Ubicación del Proyecto

```
C:\Users\USER\Desktop\SEPTIMO\Aplicaciones distribuidas\2P\2P_Proyecto_ava1\
```

---

## 📁 Estructura Completa

```
2P_Proyecto_ava1/                                  (RAÍZ)
│
├── 📄 README.md                                   ← LEER ESTO PRIMERO
├── 📄 RESUMEN_FINAL.md
├── 📄 GUIA_REACT_BACKEND.md
├── 📄 CAMBIOS_REACT.md
├── 📄 LISTA_ARCHIVOS.md
│
├── 📦 proyecto/                                   (BACKEND SPRING BOOT)
│   ├── 📄 pom.xml
│   ├── 📄 mvnw
│   ├── 📄 mvnw.cmd
│   │
│   └── src/
│       └── main/
│           ├── java/com/proyecto/proyecto/
│           │   │
│           │   ├── 🔒 controller/api/
│           │   │   ├── AuthRestController.java       ← POST /api/auth/login
│           │   │   ├── ProductoRestController.java   ← GET /api/productos
│           │   │   ├── PedidoRestController.java     ← CRUD pedidos
│           │   │   └── RecomendacionRestController.java
│           │   │
│           │   ├── 📦 service/
│           │   │   ├── PedidoService.java            ← @Async procesarPedido()
│           │   │   ├── UsuarioService.java
│           │   │   ├── ProductoService.java
│           │   │   ├── MensajeService.java
│           │   │   └── RecomendacionIAService.java
│           │   │
│           │   ├── 📊 model/
│           │   │   ├── Usuario.java
│           │   │   ├── Producto.java
│           │   │   ├── Pedido.java                   ← @Entity con numeroHilo
│           │   │   ├── Mensaje.java
│           │   │   ├── RecomendacionIA.java
│           │   │   ├── Comprobante.java
│           │   │   ├── RolUsuario.java               ← Enum
│           │   │   └── EstadoPedido.java             ← Enum
│           │   │
│           │   ├── 🗄️ repository/
│           │   │   ├── UsuarioRepository.java
│           │   │   ├── ProductoRepository.java
│           │   │   ├── PedidoRepository.java
│           │   │   ├── MensajeRepository.java
│           │   │   ├── RecomendacionIARepository.java
│           │   │   └── ComprobanteRepository.java
│           │   │
│           │   ├── 🔌 websocket/
│           │   │   └── ChatWebSocketHandler.java     ← Maneja ws://*/ws/chat
│           │   │
│           │   ├── ⚙️ config/
│           │   │   └── WebSocketConfig.java          ← @EnableWebSocket
│           │   │
│           │   └── 🚀 ProyectoApplication.java       ← @EnableAsync + main
│           │
│           └── resources/
│               ├── 📄 application.properties          ← H2, Async config
│               └── 📄 data.sql                        ← Datos iniciales
│
├── 🎨 frontend/                                   (FRONTEND REACT)
│   ├── 📄 package.json                           ← npm dependencies
│   ├── 📄 .gitignore
│   │
│   ├── public/
│   │   └── index.html                            ← HTML raíz
│   │
│   └── src/
│       │
│       ├── 📄 App.js                             ← Router principal
│       ├── 📄 App.css
│       ├── 📄 index.js                           ← Entry point
│       ├── 📄 index.css
│       │
│       ├── 📄 pages/                             ← PANTALLAS
│       │   ├── Login.js & Login.css              ← 🔐 Autenticación
│       │   ├── Registro.js & Registro.css        ← 📝 Crear cuenta
│       │   ├── Index.js & Index.css              ← ☕ Menú + carrito
│       │   ├── Chat.js & Chat.css                ← 💬 WebSocket real-time
│       │   └── Pedidos.js & Pedidos.css          ← 📦 Historial + threading
│       │
│       ├── 📄 components/                        ← COMPONENTES REUTILIZABLES
│       │   └── Navbar.js & Navbar.css            ← Navegación
│       │
│       └── 📄 context/                           ← CONTEXTO REACT
│           └── AuthContext.js                    ← Gestión usuario
```

---

## 🎯 ARCHIVOS MÁS IMPORTANTES

### Para EJECUTAR

```
✅ Backend: proyecto/mvnw.cmd        (Windows runner)
✅ Frontend: frontend/package.json   (npm install & npm start)
```

### Para ENTENDER LA ARQUITECTURA

```
📖 Backend: proyecto/src/.../controller/api/
📖 Frontend: frontend/src/pages/
📖 WebSocket: proyecto/src/.../websocket/ChatWebSocketHandler.java
📖 Threading: proyecto/src/.../service/PedidoService.java (@Async)
```

### Para DOCUMENTACIÓN

```
📚 README.md                    ← LEER ESTO PRIMERO
📚 GUIA_REACT_BACKEND.md       ← Cómo instalar y usar
📚 CAMBIOS_REACT.md            ← Qué cambió
📚 RESUMEN_FINAL.md            ← Resumen ejecutivo
```

---

## 🔄 FLUJO DE EJECUCIÓN

```
┌─ TERMINAL 1 ─────────────────────┐
│ cd proyecto                       │
│ mvn spring-boot:run               │
│                                   │
│ ✅ Backend en http://localhost:8080
└───────────────────────────────────┘

┌─ TERMINAL 2 ─────────────────────┐
│ cd frontend                       │
│ npm install  (primera vez)        │
│ npm start                         │
│                                   │
│ ✅ Frontend en http://localhost:3000
└───────────────────────────────────┘

┌─ BROWSER ────────────────────────┐
│ http://localhost:3000/login       │
│                                   │
│ ✅ Ver pantalla de login React
└───────────────────────────────────┘
```

---

## 📡 COMUNICACIÓN ENTRE CAPAS

```
                     REACT (3000)
                   ┌─────────────┐
        Login → │ AuthContext │ ← Contexto
                   └──────┬──────┘
                          │
       ┌────────HTTP───────┼───────WebSocket─────┐
       │                   │                      │
   Fetch("/api/auth/login")  │        WS://.../ws/chat
       │                   │                      │
       ▼                   ▼                      ▼
        SPRING BOOT (8080)
   ┌─────────────────────────────────┐
   │ AuthRestController              │
   │ PedidoRestController            │
   │ ChatWebSocketHandler ◄──────────┘
   └──────────┬──────────────────────┘
              │
              ▼
        H2 DATABASE
    ┌─────────────────┐
    │ Usuario         │
    │ Producto        │
    │ Pedido          │
    │ Mensaje         │
    └─────────────────┘
```

---

## 🧵 THREADING VISUALIZATION

```
Usuario A: Crea Pedido #1
    │
    └──► POST /api/pedidos/crear
           │
           └──► POST /api/pedidos/procesar/1
                  │
                  └──► @Async PedidoService.procesarPedido(1)
                         │
                         └──► HILO: task-1
                              ESTADO: PENDIENTE
                              sleep(3s)
                              ESTADO: PREPARANDO
                              sleep(2s)
                              ESTADO: LISTO

Usuario B: Crea Pedido #2 (mientras #1 sigue)
    │
    └──► POST /api/pedidos/procesar/2
           │
           └──► @Async
                  │
                  └──► HILO: task-2 (EN PARALELO)

Usuario C: Crea Pedido #3
    │
    └──► POST /api/pedidos/procesar/3
           │
           └──► @Async
                  │
                  └──► HILO: task-3 (EN PARALELO)

CONSOLA BACKEND:
Pedido #1 por task-1
Pedido #2 por task-2
Pedido #3 por task-3
```

---

## 💬 WEBSOCKET VISUALIZATION

```
Cliente A (Browser 1)              Cliente B (Browser 2)
────────────────────              ────────────────────

Login: cliente@inst.com            Login: cliente2@inst.com
        │                                  │
        └──► /chat                         └──► /chat
             │                                  │
             └──► WS Connect ─────┬──────────► WS Connect
                                  │
                              Spring Boot
                         ChatWebSocketHandler
                                  │
                  ┌───────────────┼───────────────┐
                  │               │               │
              (session A)  (session B) (others)
                  │               │
                  └──► "Usuario A en línea"
                                  │
                                  └──► Broadcast a todos
                                        │
                                  User A y B: ven notificación
                                  
Usuario A: "Hola B"
        │
        └──► ws.send("Hola B")
             │
             └──► Handler: broadcast({user: A, msg: "Hola B"})
                  │
                  ├──► Cliente A: ws.onmessage (recibe echo)
                  │
                  └──► Cliente B: ws.onmessage (INSTANTÁNEO!)
                       │
                       └──► Muestra mensaje en UI
```

---

## 📊 ENDPOINTS REST

### Autenticación
```
POST /api/auth/login
├─ Entrada: { email, contraseña }
└─ Salida: { usuario: { id, nombre, email, rol } }

POST /api/auth/registro
├─ Entrada: { email, nombre, contraseña, rol }
└─ Salida: { usuario: { ... } }
```

### Productos
```
GET /api/productos
├─ Entrada: ninguna
└─ Salida: [ { id, nombre, precio, descripcion }, ... ]

GET /api/productos/{id}
└─ Salida: { id, nombre, precio, descripcion }
```

### Pedidos
```
POST /api/pedidos/crear
├─ Entrada: { usuarioId, detalles, total }
└─ Salida: { id, usuarioId, estado, ... }

POST /api/pedidos/procesar/{id}
├─ Entrada: ninguna
├─ @Async en background
└─ Salida: { status: "procesando" }

GET /api/pedidos/usuario/{usuarioId}
└─ Salida: [ { id, estado, numeroHilo, ... }, ... ]

GET /api/pedidos/{id}
└─ Salida: { id, estado, numeroHilo, ... }
```

### Recomendaciones
```
GET /api/recomendaciones
└─ Salida: [ { id, producto, razon }, ... ]
```

### WebSocket
```
ws://localhost:8080/ws/chat?usuario=nombre
├─ Entrada: usuario se conecta
├─ Broadcast: { tipo: "conectado", usuario: "nombre", ... }
├─ Entrada: usuario escribe mensaje
├─ Broadcast: { tipo: "mensaje", usuario: "nombre", contenido: "..." }
└─ Salida: todos reciben el mensaje
```

---

## 🎯 PANTALLAS REACT (5)

### 1. Login.js
```
🔐 Formulario
├─ Email
├─ Contraseña
└─ Botón Login
    │
    └──► Fetch /api/auth/login
         │
         └──► AuthContext.login()
              │
              └──► Navigate a /
```

### 2. Registro.js
```
📝 Formulario
├─ Email
├─ Nombre
├─ Contraseña
├─ Rol (CLIENTE/BARISTA)
└─ Botón Registrar
```

### 3. Index.js (Menú)
```
☕ Pantalla Principal
├─ Navbar
├─ Productos Grid (8 items)
│  ├─ Nombre
│  ├─ Descripción
│  ├─ Precio
│  └─ Botón "Agregar"
├─ Recomendaciones (lado derecho)
│  ├─ 🤖 IA Recommendations
│  └─ Items sugeridos
└─ Carrito (lado derecho)
   ├─ Lista de items
   ├─ Total
   └─ Botón "Separar Pedido"
       │
       └──► POST /api/pedidos/crear
            │
            └──► POST /api/pedidos/procesar/{id}
                 │
                 └──► @Async en background
```

### 4. Chat.js (WebSocket)
```
💬 Chat Real-time
├─ Header (Estado: En línea/Desconectado)
├─ Mensajes (scrollable)
│  ├─ Propios (derecha, color)
│  ├─ Otros (izquierda, gris)
│  └─ Sistema (centro, amarillo)
├─ Input (escribir)
├─ Botón "Enviar"
└─ Contador usuarios conectados
    │
    └──► WS://localhost:8080/ws/chat
         │
         └──► ChatWebSocketHandler
```

### 5. Pedidos.js (Historial)
```
📦 Mis Pedidos
├─ Grid de tarjetas
│  ├─ ID Pedido
│  ├─ Estado (visual: colores)
│  ├─ Fecha/Hora
│  ├─ Productos
│  ├─ Total
│  └─ 🧵 Hilo que procesó (task-1, task-2, etc)
└─ GET /api/pedidos/usuario/{id}
```

---

## ✅ CHECKLIST DE VERIFICACIÓN

**Backend:**
- [ ] `mvn clean compile` ✓
- [ ] `mvn spring-boot:run` ✓
- [ ] `http://localhost:8080/api/productos` devuelve JSON ✓

**Frontend:**
- [ ] `npm install` ✓
- [ ] `npm start` ✓
- [ ] `http://localhost:3000` abre React ✓

**Integración:**
- [ ] Login funciona ✓
- [ ] Ver menú ✓
- [ ] Chat conecta ✓
- [ ] Crear pedido ✓
- [ ] Ver en historial ✓
- [ ] Ver hilos en consola ✓

---

## 🎮 DEMOSTRACIÓN RÁPIDA

```
Min 0-1:   Abrir 2 navegadores
Min 1-2:   Login ambos usuarios
Min 2-4:   Demo Chat (mensajes instantáneos)
Min 4-6:   Demo Pedidos + Threading (3 hilos)
Min 6-8:   Recorrer aplicación completa
```

---

## 📞 SOPORTE

### El frontend no conecta
```
1. Verificar: http://localhost:3000
2. F12 → Console
3. Buscar errores de conexión
4. Backend debe estar en 8080
```

### El backend no inicia
```
1. Puerto 8080 en uso
2. Java no instalado
3. Maven no instalado
4. Ejecutar: mvn spring-boot:run
```

### WebSocket no conecta
```
1. Backend debe estar corriendo
2. F12 → Console
3. Ver si: "✅ WebSocket conectado"
4. Verificar URL: ws://localhost:8080
```

---

**Estructura Completa del Proyecto**
**React 18 + Spring Boot 3 + WebSocket + @Async Threading**
**Estado: ✅ COMPLETAMENTE FUNCIONAL**
**Mayo 31, 2026**
