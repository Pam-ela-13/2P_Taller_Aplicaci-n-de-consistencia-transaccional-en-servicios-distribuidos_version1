# 🚀 GUÍA DE INSTALACIÓN Y USO - React + Spring Boot

## 📁 Estructura Final

```
2P_Proyecto_ava1/
├── proyecto/                    (Backend Spring Boot)
│   ├── src/main/java/
│   │   └── com/proyecto/proyecto/
│   │       ├── controller/api/          (REST Controllers)
│   │       ├── service/                 (@Async Threading)
│   │       ├── model/                   (Entidades)
│   │       ├── websocket/               (WebSocket)
│   │       └── config/                  (Configuración)
│   ├── pom.xml
│   └── mvnw / mvnw.cmd
│
└── frontend/                    (Frontend React)
    ├── src/
    │   ├── pages/               (Login, Index, Chat, Pedidos)
    │   ├── components/          (Navbar)
    │   ├── context/             (AuthContext)
    │   ├── App.js               (Router principal)
    │   └── index.js             (Entry point)
    ├── package.json
    └── public/
        └── index.html
```

---

## 🎯 PASO 1: Preparar Backend (Spring Boot)

### 1.1 Abrir Terminal en la carpeta `proyecto/`

```bash
cd c:\Users\USER\Desktop\SEPTIMO\Aplicaciones\ distribuidas\2P\2P_Proyecto_ava1\proyecto
```

### 1.2 Limpiar y compilar

```bash
mvn clean compile
```

### 1.3 Ejecutar el servidor (MANTENLO CORRIENDO)

```bash
mvn spring-boot:run
```

**Deberías ver:**
```
Started ProyectoApplication in X seconds
```

**El backend está en:** `http://localhost:8080`

---

## 🎯 PASO 2: Preparar Frontend (React)

### 2.1 Abrir NUEVA terminal en la carpeta `frontend/`

**NO CIERRES la terminal del backend**

```bash
cd c:\Users\USER\Desktop\SEPTIMO\Aplicaciones\ distribuidas\2P\2P_Proyecto_ava1\frontend
```

### 2.2 Instalar dependencias

```bash
npm install
```

Espera a que termine (puede tomar 2-3 minutos)

### 2.3 Ejecutar React (en la misma terminal)

```bash
npm start
```

**Deberías ver:**
```
Compiled successfully!

You can now view bar-distribuido-frontend in the browser.

  http://localhost:3000
```

---

## 🌐 Paso 3: Usar la Aplicación

### 3.1 Abre el navegador

```
http://localhost:3000
```

### 3.2 Pantalla de Login

- **Usuario de prueba:**
  - Email: `cliente@inst.com`
  - Contraseña: `pass123`

- **O registra un nuevo usuario**

### 3.3 Navegar por las pantallas

1. **Inicio (/)** - Menú del bar + carrito
2. **Chat (/chat)** - WebSocket real-time
3. **Pedidos (/pedidos)** - Historial con estados
4. **Logout** - Salir

---

## 📡 PRUEBAS

### ✅ Test WebSocket

1. Abre 2 navegadores/pestañas
2. Login con:
   - Tab 1: `cliente@inst.com`
   - Tab 2: `cliente2@inst.com`
3. Ve a **/chat** en ambas
4. Escribe en una: "Hola"
5. **Aparece instantáneamente en la otra** ✨

**Demuestra:** Comunicación real-time bidireccional

### ✅ Test Threading

1. Ve a **Inicio**
2. Agrega 3 productos al carrito
3. Haz clic en "✅ Separar Pedido"
4. **Mira la CONSOLA del backend** (terminal donde corre Spring Boot)
5. Verás:
```
=== PROCESAMIENTO DE PEDIDO ===
Pedido #1 procesándose
Hilo: task-1
```

6. Crea 2 pedidos más rápidamente
7. Verás 3 hilos en paralelo:
```
Pedido #1 por task-1
Pedido #2 por task-2
Pedido #3 por task-3
```

**Demuestra:** Ejecución asincrónica en paralelo

### ✅ Test Estados de Pedido

1. Crea un pedido
2. Ve a **/pedidos**
3. Espera 3 segundos
4. Refresca (F5)
5. El estado cambió: `PENDIENTE` → `PREPARANDO` → `LISTO`

---

## 🔧 Troubleshooting

### Problema: "npm: command not found"

**Solución:** Instalar Node.js desde https://nodejs.org

### Problema: "Conexión rechazada en localhost:8080"

**Solución:** Verificar que el backend está corriendo:
1. En la terminal del backend, deberías ver: "Started ProyectoApplication"
2. Si no, corre: `mvn spring-boot:run`

### Problema: "Cannot GET /"

**Solución:** Verificar que React está corriendo en puerto 3000:
1. En la terminal de React, deberías ver: "Compiled successfully!"
2. Acceder a: `http://localhost:3000`

### Problema: WebSocket no conecta

**Solución:**
1. Abre DevTools (F12) en React
2. Ve a Console
3. Deberías ver: `✅ WebSocket conectado`
4. Si no, verifica que el backend está corriendo

### Problema: "Puerto 3000 en uso"

**Solución:** Cambia el puerto en React:
```bash
PORT=3001 npm start
```

Luego accede a: `http://localhost:3001`

---

## 🎮 ARQUITECTURA

### Backend (Spring Boot - Puerto 8080)

```
HTTP REST API:
├─ POST   /api/auth/login           → Autenticación
├─ POST   /api/auth/registro        → Registro
├─ GET    /api/productos            → Obtener menú
├─ GET    /api/recomendaciones      → Recomendaciones
├─ POST   /api/pedidos/crear        → Crear pedido
├─ POST   /api/pedidos/procesar/:id → Threading @Async
├─ GET    /api/pedidos/usuario/:id  → Mis pedidos
└─ WebSocket ws://*/ws/chat         → Chat real-time
```

### Frontend (React - Puerto 3000)

```
Routes:
├─ /login       → Login page
├─ /registro    → Registro page
├─ /            → Menú + Carrito
├─ /chat        → Chat WebSocket
└─ /pedidos     → Historial
```

### Comunicación

```
React (3000) ←→ Spring Boot (8080)

HTTP:
- React hace fetch a API REST
- Backend procesa y devuelve JSON

WebSocket:
- React conecta a ws://localhost:8080/ws/chat
- Comunicación bidireccional instantánea
```

---

## 📊 ARCHIVOS CLAVE

### Backend

| Archivo | Propósito |
|---------|----------|
| `PedidoService.java` | @Async procesarPedido() |
| `ChatWebSocketHandler.java` | WebSocket handler |
| `AuthRestController.java` | REST API login/registro |
| `PedidoRestController.java` | REST API pedidos |

### Frontend

| Archivo | Propósito |
|---------|----------|
| `App.js` | Router principal |
| `Login.js` | Pantalla login |
| `Index.js` | Menú principal |
| `Chat.js` | Chat WebSocket |
| `Pedidos.js` | Historial pedidos |
| `AuthContext.js` | Contexto autenticación |

---

## 🎯 SECUENCIA DE INICIO

### Terminal 1 (Backend)
```bash
cd proyecto
mvn clean compile
mvn spring-boot:run
```

### Terminal 2 (Frontend)
```bash
cd frontend
npm install  # (primera vez)
npm start
```

### Browser
```
http://localhost:3000/login
```

---

## 🚀 PARA LA PRESENTACIÓN

**Muestra esto:**

1. **WebSockets (2 min)**
   - 2 navegadores en `/chat`
   - Escribe en uno
   - Aparece al instante en el otro

2. **Threading (2 min)**
   - Crea 3 pedidos rápido
   - Muestra consola con 3 hilos en paralelo

3. **Aplicación Completa (2 min)**
   - Navigate todas las pantallas
   - Crea pedido
   - Ver en historial

**Total: ~6 minutos de demo** ✨

---

## 📝 USUARIOS DE PRUEBA

```
Email: cliente@inst.com        Contraseña: pass123  (CLIENTE)
Email: cliente2@inst.com       Contraseña: pass123  (CLIENTE)
Email: barista@inst.com        Contraseña: pass123  (BARISTA)
```

---

## 🔗 URLs ÚTILES

| Servicio | URL |
|----------|-----|
| Frontend React | http://localhost:3000 |
| Backend API | http://localhost:8080/api |
| WebSocket | ws://localhost:8080/ws/chat |
| H2 Console | http://localhost:8080/h2-console |

---

## ✅ Checklist

- [ ] Backend compilado y corriendo
- [ ] Frontend instalado y corriendo
- [ ] Pantalla login visible en http://localhost:3000
- [ ] Puedo login con cliente@inst.com
- [ ] Veo el menú de productos
- [ ] WebSocket conecta en Chat
- [ ] Puedo crear un pedido
- [ ] Ve hilos en consola del backend

**Si todos los checks están ✅ estás listo para presentar!**

---

**Fecha:** Mayo 31, 2026
**Stack:** React 18 + Spring Boot 3 + WebSocket + @Async Threading
**Estado:** ✅ Listo para usar
