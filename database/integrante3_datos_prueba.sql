/*
  CollectHub - Datos de prueba del integrante 3 (HU-18 carrito, HU-19 historial del cliente,
  HU-20 clientes para ventas).
  Ejecutar DESPUÉS de collecthub_bd.sql. Clave de los usuarios nuevos: Collect123*
*/
use collecthub;

-- Empleado de ventas y un segundo cliente en otaku-corner
INSERT INTO usuario (id_empresa, username, password, nombre, apellidos, correo, telefono, activo)
 SELECT e.id_empresa, u.username, '$2a$10$xTvZ5ZtFH3jfko8JF4OozOStBxhesB3uiVpfFjrl/gWDZQlmpEI8m', u.nombre, u.apellidos, u.correo, u.telefono, true
 FROM empresa e
 JOIN (
   SELECT 'otaku-corner' AS identificador, 'ventas.otaku' AS username, 'Marta' AS nombre, 'Ruiz Castro' AS apellidos, 'marta@otakucorner.test' AS correo, '6123-4567' AS telefono
   UNION ALL SELECT 'otaku-corner', 'cliente2.otaku', 'Diego', 'Araya Mora', 'diego@correo.test', '8456-1230'
 ) u ON u.identificador = e.identificador COLLATE utf8mb4_unicode_ci;

insert into usuario_rol (id_usuario, id_rol)
 SELECT u.id_usuario, r.id_rol FROM usuario u, rol r
 WHERE (u.username = 'ventas.otaku'   AND r.rol = 'VENTAS')
    OR (u.username = 'cliente2.otaku' AND r.rol = 'CLIENTE');

-- Pedidos de Diego: uno enviado y uno cancelado (el cancelado no suma al total comprado)
INSERT INTO pedido (id_empresa, id_usuario, fecha, estado, direccion_entrega, metodo_pago, subtotal, impuesto, costo_envio, total)
 SELECT u.id_empresa, u.id_usuario, '2026-11-12 09:45:00', 'ENVIADO', 'Heredia, Costa Rica', 'SINPE', 52000.00, 6760.00, 2500.00, 61260.00
 FROM usuario u WHERE u.username = 'cliente2.otaku';
SET @id_pedido = LAST_INSERT_ID();
INSERT INTO pedido_detalle (id_pedido, id_producto, precio_historico, cantidad)
 SELECT @id_pedido, p.id_producto, p.precio, 1 FROM producto p JOIN empresa e ON e.id_empresa = p.id_empresa
 WHERE e.identificador = 'otaku-corner' AND p.codigo = 'ANI-003';

INSERT INTO pedido (id_empresa, id_usuario, fecha, estado, direccion_entrega, metodo_pago, subtotal, impuesto, costo_envio, total)
 SELECT u.id_empresa, u.id_usuario, '2026-11-20 18:20:00', 'CANCELADO', 'Heredia, Costa Rica', 'TARJETA', 38000.00, 4940.00, 2500.00, 45440.00
 FROM usuario u WHERE u.username = 'cliente2.otaku';
SET @id_pedido = LAST_INSERT_ID();
INSERT INTO pedido_detalle (id_pedido, id_producto, precio_historico, cantidad)
 SELECT @id_pedido, p.id_producto, p.precio, 1 FROM producto p JOIN empresa e ON e.id_empresa = p.id_empresa
 WHERE e.identificador = 'otaku-corner' AND p.codigo = 'VID-002';

-- Carrito abierto de Carla con dos productos, para probar HU-18 sin tener que agregarlos
INSERT INTO carrito (id_empresa, id_usuario, activo)
 SELECT u.id_empresa, u.id_usuario, true FROM usuario u WHERE u.username = 'cliente.otaku';
SET @id_carrito = LAST_INSERT_ID();
INSERT INTO carrito_detalle (id_carrito, id_producto, cantidad)
 SELECT @id_carrito, p.id_producto, s.cantidad
 FROM producto p JOIN empresa e ON e.id_empresa = p.id_empresa
 JOIN (SELECT 'ANI-001' AS codigo, 2 AS cantidad UNION ALL SELECT 'VID-003', 1) s
   ON s.codigo = p.codigo COLLATE utf8mb4_unicode_ci
 WHERE e.identificador = 'otaku-corner';

-- Verificación rápida
SELECT u.username, COUNT(p.id_pedido) AS pedidos FROM usuario u
 LEFT JOIN pedido p ON p.id_usuario = u.id_usuario
 WHERE u.username IN ('cliente.otaku', 'cliente2.otaku') GROUP BY u.username;
