-- =============================================================================
-- DAOS 2026 - TP Integrador Actividad 02 (Inmobiliaria HogarYA)
-- Script de inicialización de datos (Data Only - las tablas las genera Hibernate)
-- Ejecutar luego de haber iniciado la aplicación al menos una vez (ddl-auto=update)
-- =============================================================================

USE Inmobiliariaya;

SET FOREIGN_KEY_CHECKS = 0;

DELETE FROM pagos;
DELETE FROM facturas;
DELETE FROM contrato;
DELETE FROM publicacion;
DELETE FROM propiedad_fotos;
DELETE FROM propiedad;
DELETE FROM persona_notas;
DELETE FROM persona;
DELETE FROM ciudad;
DELETE FROM provincia;

ALTER TABLE provincia AUTO_INCREMENT = 1;
ALTER TABLE ciudad AUTO_INCREMENT = 1;
ALTER TABLE propiedad AUTO_INCREMENT = 1;
ALTER TABLE publicacion AUTO_INCREMENT = 1;
ALTER TABLE facturas AUTO_INCREMENT = 1;
ALTER TABLE pagos AUTO_INCREMENT = 1;

SET FOREIGN_KEY_CHECKS = 1;

-- 1. Provincias y Ciudades
INSERT INTO provincia (id, nombre) VALUES
(1, 'Santa Fe');

INSERT INTO ciudad (id, nombre, provincia_id) VALUES
(1, 'Santa Fe Capital', 1),
(2, 'Santo Tome', 1);

-- 2. Personas (Propietario e Inquilino)
INSERT INTO persona (dni, apellido, nombres, email, ciudad_id) VALUES
(25111222, 'Gomez', 'Carlos Alberto', 'carlos.gomez@hogarya.com', 1),
(40333444, 'Montenegro', 'Elian', 'elianmonte@gmail.com', 1);

-- 3. Propiedad en alquiler
INSERT INTO propiedad (id, direccion, barrio, ciudad_id, propietario_dni, tipo, cantidad_ambientes, metros_cuadrados, descripcion, comodidades, estado) VALUES
(1, 'Bv. Galvez 1550 Piso 3 Depto B', 'Candioti Sur', 1, 25111222, 'DEPARTAMENTO', 2, 58.00, 'Departamento de 2 ambientes con balcon al frente', 'Balcon, aire acondicionado, placard empotrado', 'ALQUILADA');

-- 4. Contrato activo (vigente por 24 meses desde 2026-06-01 hasta 2028-05-31)
INSERT INTO contrato (numero, fecha_inicio, duracion_meses, propiedad_id, inquilino_dni, propietario_dni, importe_mensual, dia_vencimiento, descripcion, estado, eliminado) VALUES
(1001, '2026-06-01', 24, 1, 40333444, 25111222, 350000.00, 10, 'Contrato de locacion habitacional - Depto Bv. Galvez 1550', 'ACTIVO', 0);

-- 5. Facturas de prueba para S01 y S02:
--    Factura 1: PAGADA (Septiembre 2026) -> tiene asociado el Pago 1
--    Factura 2: PENDIENTE (Noviembre 2026, vence en fecha futura) -> lista para registrar pago exitoso (Caso 1) y validar rechazos 400 (Caso 4)
--    Factura 3: VENCIDA (Octubre 2026, vencimiento superado) -> lista para probar pago con interes por mora
--    Factura 4: ANULADA (Agosto 2026) -> lista para probar rechazo 409 por factura anulada (Caso 6b)
INSERT INTO facturas (id, contrato_numero, periodo, concepto, fecha_emision, fecha_vencimiento, importe, estado, facturacion_mensual) VALUES
(1, 1001, '2026-09', 'Alquiler mensual Septiembre 2026', '2026-09-01', '2026-09-10', 350000.00, 'PAGADA', 1),
(2, 1001, '2026-11', 'Alquiler mensual Noviembre 2026', '2026-11-01', '2027-11-10', 350000.00, 'PENDIENTE', 1),
(3, 1001, '2026-10', 'Alquiler mensual Octubre 2026', '2026-10-01', '2026-10-10', 350000.00, 'PENDIENTE', 1),
(4, 1001, '2026-08', 'Factura anulada por ajuste administrativo', '2026-08-01', '2026-08-10', 350000.00, 'ANULADA', 0);

-- 6. Pago inicial asociado a la Factura 1 (para pruebas inmediatas de GET /pagos/1, GET /pagos?facturaId=1 y conflicto 409)
INSERT INTO pagos (id, factura_id, fecha_pago, medio_pago, importe_pagado, interes) VALUES
(1, 1, '2026-09-08', 'TRANSFERENCIA', 350000.00, 0.00);
