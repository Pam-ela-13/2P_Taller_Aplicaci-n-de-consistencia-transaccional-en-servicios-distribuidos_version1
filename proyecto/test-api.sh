#!/bin/bash
# Script para probar la aplicación Bar Distribuido

BASE_URL="http://localhost:8080"

echo "========================================"
echo "Testing Bar Distribuido API"
echo "========================================"

# 1. Test Login
echo -e "\n1️⃣  Probando Login..."
curl -c cookies.txt -X POST "$BASE_URL/login" \
  -H "Content-Type: application/x-www-form-urlencoded" \
  -d "email=cliente@inst.com&contraseña=pass123" \
  -v

# 2. Crear Pedido
echo -e "\n\n2️⃣  Creando Pedido..."
curl -b cookies.txt -X POST "$BASE_URL/pedidos/crear" \
  -H "Content-Type: application/x-www-form-urlencoded" \
  -d "usuarioId=1&detalles=Café Espresso,Croissant&total=4.50" \
  -v

# 3. Ver Pedidos
echo -e "\n\n3️⃣  Obteniendo lista de pedidos..."
curl -b cookies.txt "$BASE_URL/pedidos" \
  -H "Accept: application/json" \
  -v

# 4. Procesar Pedido (Async)
echo -e "\n\n4️⃣  Procesando Pedido (con Threading)..."
curl -b cookies.txt -X POST "$BASE_URL/pedidos/procesar/1" \
  -H "Content-Type: application/x-www-form-urlencoded" \
  -v

# 5. Enviar Mensaje
echo -e "\n\n5️⃣  Enviando Mensaje por Chat..."
curl -b cookies.txt -X POST "$BASE_URL/chat/enviar" \
  -H "Content-Type: application/x-www-form-urlencoded" \
  -d "usuarioId=1&contenido=Hola, ¿todavía hay almuerzos?" \
  -v

echo -e "\n\n========================================"
echo "✅ Tests completados"
echo "========================================"

# Limpiar cookies
rm -f cookies.txt
