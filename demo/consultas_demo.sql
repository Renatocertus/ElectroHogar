-- =====================================================================
-- CONSULTAS PARA LA DEMOSTRACIÓN EN MYSQL WORKBENCH (base ElectroHogar en TiDB Cloud)
-- Ejecuta cada bloque ANTES y DESPUÉS de la acción en la web para mostrar el cambio.
-- En Workbench: selecciona el bloque y pulsa Ctrl + Shift + Enter (o el rayo ⚡).
-- =====================================================================
USE ElectroHogar;

-- ---------------------------------------------------------------------
-- 0. La base en la nube y sus tablas
-- ---------------------------------------------------------------------
SELECT DATABASE() AS base_de_datos, VERSION() AS version_servidor;
SHOW TABLES;

-- ---------------------------------------------------------------------
-- 1. CREAR CUENTA (rol cliente): aparece en usuarios y en clientes
-- ---------------------------------------------------------------------
SELECT u.id, u.username AS correo, u.nombres, u.apellidos, r.nombre AS rol, u.estado
FROM usuarios u JOIN roles r ON r.id = u.rol_id
ORDER BY u.id DESC LIMIT 5;

SELECT id, tipo_documento, numero_documento, nombres, apellidos, correo, usuario_id
FROM clientes ORDER BY id DESC LIMIT 5;

-- ---------------------------------------------------------------------
-- 2. COMPRA: pedido, detalle, comprobante (herencia), stock y kardex
-- ---------------------------------------------------------------------
SELECT p.id, p.codigo, c.nombres AS cliente, p.metodo_entrega, p.subtotal, p.igv, p.costo_envio, p.total, p.estado, p.fecha_emision
FROM pedidos p JOIN clientes c ON c.id = p.cliente_id
ORDER BY p.id DESC LIMIT 5;

SELECT d.pedido_id, pr.nombre AS producto, d.cantidad, d.precio_unitario, d.subtotal
FROM pedido_detalles d JOIN productos pr ON pr.id = d.producto_id
ORDER BY d.id DESC LIMIT 10;

-- HERENCIA: Boleta y Factura se guardan en la MISMA tabla; la columna tipo_comprobante es el discriminador
SELECT id, tipo_comprobante, CONCAT(serie, '-', numero) AS comprobante, cliente_documento,
       cliente_razon_social, subtotal, igv, total, estado_sunat
FROM comprobantes ORDER BY id DESC LIMIT 10;

-- Stock actual de los productos (baja después de cada compra)
SELECT id, sku, nombre, precio, oferta, stock, stock_minimo, activo FROM productos ORDER BY id;

-- Kardex: cada venta o ajuste deja un movimiento con el stock anterior y posterior
SELECT m.id, pr.nombre AS producto, m.tipo, m.cantidad, m.stock_anterior, m.stock_posterior, m.motivo, m.usuario_responsable, m.fecha_movimiento
FROM movimientos_stock m JOIN productos pr ON pr.id = m.producto_id
ORDER BY m.id DESC LIMIT 10;

-- ---------------------------------------------------------------------
-- 3. PANEL DE ADMINISTRACIÓN: cambio de estado del pedido
-- ---------------------------------------------------------------------
SELECT codigo, estado FROM pedidos ORDER BY id DESC LIMIT 5;

-- ---------------------------------------------------------------------
-- 4. GESTIÓN SIN JAVASCRIPT (formularios Thymeleaf)
-- ---------------------------------------------------------------------
-- Categorías: código y descripción registrados desde /gestion/categorias
SELECT id, codigo, nombre, descripcion FROM categorias ORDER BY id DESC;

-- Clientes: nombre, apellido y sexo registrados desde /gestion/clientes
SELECT id, numero_documento, nombres, apellidos, sexo, correo FROM clientes ORDER BY id DESC LIMIT 5;

-- ---------------------------------------------------------------------
-- 5. Resumen (lo mismo que muestra el panel de administración)
-- ---------------------------------------------------------------------
SELECT
  (SELECT COUNT(*) FROM productos WHERE activo = TRUE)           AS productos_activos,
  (SELECT COUNT(*) FROM pedidos)                                 AS pedidos,
  (SELECT COALESCE(SUM(total), 0) FROM pedidos WHERE estado <> 'CANCELADO') AS ventas_totales,
  (SELECT COUNT(*) FROM clientes)                                AS clientes,
  (SELECT COUNT(*) FROM comprobantes WHERE tipo_comprobante = 'BOLETA')  AS boletas,
  (SELECT COUNT(*) FROM comprobantes WHERE tipo_comprobante = 'FACTURA') AS facturas;
