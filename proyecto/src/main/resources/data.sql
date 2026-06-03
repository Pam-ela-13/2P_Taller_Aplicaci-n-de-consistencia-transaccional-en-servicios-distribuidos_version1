-- Insertar Usuarios
INSERT INTO usuarios (email, contrasena, nombre, rol, conectado, fecha_creacion) VALUES
('cliente@inst.com', 'pass123', 'Juan Cliente', 'CLIENTE', false, CURRENT_TIMESTAMP),
('cliente2@inst.com', 'pass123', 'Maria Garcia', 'CLIENTE', false, CURRENT_TIMESTAMP),
('barista@inst.com', 'pass123', 'Carlos Barista', 'BARISTA', false, CURRENT_TIMESTAMP);

-- Insertar Productos
INSERT INTO productos (nombre, descripcion, precio, categoria, disponible, cantidad) VALUES
('Cafe Espresso', 'Cafe espresso clasico de 30ml', 2.50, 'Bebidas', true, 20),
('Cafe con Leche', 'Cafe con leche fria 200ml', 3.00, 'Bebidas', true, 15),
('Jugo Natural', 'Jugo natural de naranja recien exprimido', 3.50, 'Bebidas Saludables', true, 10),
('Sandwich Integral', 'Sandwich de pollo y vegetales', 5.50, 'Comida', true, 12),
('Combo Saludable', 'Jugo natural + Sandwich integral', 8.50, 'Combos', true, 8),
('Croissant', 'Croissant frances recien horneado', 2.00, 'Postres', true, 25),
('Muffin de Blueberry', 'Muffin casero de arandanos', 2.50, 'Postres', true, 18),
('Cappuccino', 'Cappuccino con espuma de leche', 3.50, 'Bebidas', true, 14);

-- Insertar Recomendaciones IA
INSERT INTO recomendaciones_ia (producto, razon, icono, orden) VALUES
('Combo Saludable', 'Perfecto para almuerzo rapido y saludable', '*', 1),
('Jugo Natural', 'Bebida natural sin conservantes', '*', 2),
('Sandwich Integral', 'Rico en proteina y fibra', '*', 3),
('Cappuccino', 'Para acompanar tus primeras horas del dia', '*', 4);
