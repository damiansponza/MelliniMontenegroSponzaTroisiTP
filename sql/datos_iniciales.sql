-- =============================================================================
-- DAOS 2026 - TP Integrador Actividad 02 (Inmobiliaria HogarYA)
-- Spring Boot ejecuta este script después de que Hibernate crea las tablas.
-- Carga datos de ejemplo únicamente en una base vacía.
-- =============================================================================

START TRANSACTION;

SET @cargar_datos_iniciales = NOT (
    EXISTS (SELECT 1 FROM provincia)
    OR EXISTS (SELECT 1 FROM ciudad)
    OR EXISTS (SELECT 1 FROM persona)
    OR EXISTS (SELECT 1 FROM propiedad)
    OR EXISTS (SELECT 1 FROM publicacion)
    OR EXISTS (SELECT 1 FROM contrato)
    OR EXISTS (SELECT 1 FROM facturas)
    OR EXISTS (SELECT 1 FROM pagos)
    OR EXISTS (SELECT 1 FROM incidentes)
    OR EXISTS (SELECT 1 FROM producto)
);

-- 1. Provincias y Ciudades
INSERT INTO provincia (id, nombre)
SELECT 1, 'Santa Fe' FROM DUAL WHERE @cargar_datos_iniciales;

INSERT INTO ciudad (id, nombre, provincia_id)
SELECT 1, 'Santa Fe Capital', 1 FROM DUAL WHERE @cargar_datos_iniciales
UNION ALL
SELECT 2, 'Santo Tome', 1 FROM DUAL WHERE @cargar_datos_iniciales;

-- 2. Personas (Propietario e Inquilino)
INSERT INTO persona (dni, apellido, nombres, email, ciudad_id)
SELECT 25111222, 'Gomez', 'Carlos Alberto', 'carlos.gomez@hogarya.com', 1
FROM DUAL WHERE @cargar_datos_iniciales
UNION ALL
SELECT 40333444, 'Montenegro', 'Elian', 'elianmonte@gmail.com', 1
FROM DUAL WHERE @cargar_datos_iniciales
UNION ALL
SELECT 43647136, 'Melini', 'Pedro Antonio', 'pedromelini@hogarya.com', 1
FROM DUAL WHERE @cargar_datos_iniciales;

-- 3. Propiedades y publicación de ejemplo
INSERT INTO propiedad (id, direccion, barrio, ciudad_id, propietario_dni, tipo, cantidad_ambientes, metros_cuadrados, descripcion, comodidades, estado)
SELECT 1, 'Bv. Galvez 1550 Piso 3 Depto B', 'Candioti Sur', 1, 25111222, 'DEPARTAMENTO', 2, 58.00, 'Departamento de 2 ambientes con balcon al frente', 'Balcon, aire acondicionado, placard empotrado', 'ALQUILADA'
FROM DUAL WHERE @cargar_datos_iniciales
UNION ALL
SELECT 2, 'San Martin 2200', 'Centro', 1, 25111222, 'DEPARTAMENTO', 2, 52.00, 'Departamento disponible para alquiler', 'Balcon', 'DISPONIBLE'
FROM DUAL WHERE @cargar_datos_iniciales;

INSERT INTO publicacion (id, propiedad_id, precio_mensual, condiciones, fecha_publicacion, estado)
SELECT 1, 2, 320000.00, 'Un mes de deposito y garantia. Se aceptan mascotas.', '2026-11-01', 'ACTIVA'
FROM DUAL WHERE @cargar_datos_iniciales;

-- 4. Contrato activo (vigente por 24 meses desde 2026-06-01 hasta 2028-05-31)
INSERT INTO contrato (numero, fecha_inicio, duracion_meses, propiedad_id, inquilino_dni, propietario_dni, importe_mensual, dia_vencimiento, descripcion, estado, eliminado)
SELECT 1001, '2026-06-01', 24, 1, 40333444, 25111222, 350000.00, 10, 'Contrato de locacion habitacional - Depto Bv. Galvez 1550', 'ACTIVO', 0
FROM DUAL WHERE @cargar_datos_iniciales;

-- 5. Facturas de prueba para S01 y S02:
--    Factura 1: PAGADA (Septiembre 2026) -> tiene asociado el Pago 1
--    Factura 2: PENDIENTE (Noviembre 2026, vence en fecha futura) -> lista para registrar pago exitoso (Caso 1) y validar rechazos 400 (Caso 4)
--    Factura 3: VENCIDA (Octubre 2026, vencimiento superado) -> lista para probar pago con interes por mora
--    Factura 4: ANULADA (Agosto 2026) -> lista para probar rechazo 409 por factura anulada (Caso 6b)
INSERT INTO facturas (id, contrato_numero, periodo, concepto, fecha_emision, fecha_vencimiento, importe, estado, facturacion_mensual)
SELECT 1, 1001, '2026-09', 'Alquiler mensual Septiembre 2026', '2026-09-01', '2026-09-10', 350000.00, 'PAGADA', 1
FROM DUAL WHERE @cargar_datos_iniciales
UNION ALL
SELECT 2, 1001, '2026-11', 'Alquiler mensual Noviembre 2026', '2026-11-01', '2027-11-10', 350000.00, 'PENDIENTE', 1
FROM DUAL WHERE @cargar_datos_iniciales
UNION ALL
SELECT 3, 1001, '2026-10', 'Alquiler mensual Octubre 2026', '2026-10-01', '2026-10-10', 350000.00, 'PENDIENTE', 1
FROM DUAL WHERE @cargar_datos_iniciales
UNION ALL
SELECT 4, 1001, '2026-08', 'Factura anulada por ajuste administrativo', '2026-08-01', '2026-08-10', 350000.00, 'ANULADA', 0
FROM DUAL WHERE @cargar_datos_iniciales;

-- 6. Pago inicial asociado a la Factura 1 (para pruebas inmediatas de GET /pagos/1, GET /pagos?facturaId=1 y conflicto 409)
INSERT INTO pagos (id, factura_id, fecha_pago, medio_pago, importe_pagado, interes)
SELECT 1, 1, '2026-09-08', 'TRANSFERENCIA', 350000.00, 0.00
FROM DUAL WHERE @cargar_datos_iniciales;

-- 7. Incidentes e informe de ejemplo para los casos de S04.
INSERT INTO incidentes (id, contrato_numero, titulo, descripcion, categoria, fecha_hora_alta, prioridad, estado)
SELECT 101, 1001, 'Perdida bajo la pileta', 'Goteo continuo en la valvula de la cocina.', 'PLOMERIA', '2026-11-10 09:00:00', 'ALTA', 'EN_PROCESO'
FROM DUAL WHERE @cargar_datos_iniciales
UNION ALL
SELECT 102, 1001, 'Humedad en el bano', 'Se detecto humedad en la pared del bano.', 'PLOMERIA', '2026-11-10 10:00:00', 'MEDIA', 'EN_PROCESO'
FROM DUAL WHERE @cargar_datos_iniciales
UNION ALL
SELECT 103, 1001, 'Timbre averiado', 'El timbre del departamento no funcionaba.', 'ELECTRICIDAD', '2026-11-10 11:00:00', 'BAJA', 'RESUELTO'
FROM DUAL WHERE @cargar_datos_iniciales
UNION ALL
SELECT 104, 1001, 'Ventana que no cierra', 'La ventana del living no traba al cerrar.', 'GENERAL', '2026-11-10 12:00:00', 'MEDIA', 'ABIERTO'
FROM DUAL WHERE @cargar_datos_iniciales;

INSERT INTO historial_estado_incidente (incidente_id, estado_anterior, estado_nuevo, fecha_hora)
SELECT 101, NULL, 'ABIERTO', '2026-11-10 09:00:00' FROM DUAL WHERE @cargar_datos_iniciales
UNION ALL
SELECT 101, 'ABIERTO', 'EN_PROCESO', '2026-11-10 09:30:00' FROM DUAL WHERE @cargar_datos_iniciales
UNION ALL
SELECT 102, NULL, 'ABIERTO', '2026-11-10 10:00:00' FROM DUAL WHERE @cargar_datos_iniciales
UNION ALL
SELECT 102, 'ABIERTO', 'EN_PROCESO', '2026-11-10 10:30:00' FROM DUAL WHERE @cargar_datos_iniciales
UNION ALL
SELECT 103, NULL, 'ABIERTO', '2026-11-10 11:00:00' FROM DUAL WHERE @cargar_datos_iniciales
UNION ALL
SELECT 103, 'ABIERTO', 'EN_PROCESO', '2026-11-10 11:15:00' FROM DUAL WHERE @cargar_datos_iniciales
UNION ALL
SELECT 103, 'EN_PROCESO', 'RESUELTO', '2026-11-10 11:45:00' FROM DUAL WHERE @cargar_datos_iniciales
UNION ALL
SELECT 104, NULL, 'ABIERTO', '2026-11-10 12:00:00' FROM DUAL WHERE @cargar_datos_iniciales;

INSERT INTO informes_resolucion (id, incidente_id, trabajo_realizado, fecha_resolucion, costo, observaciones, responsable)
SELECT 1, 103, 'Se reemplazo el pulsador del timbre.', '2026-11-10', 18500.00, 'Se comprobo el funcionamiento del timbre.', 'Tecnico electricista'
FROM DUAL WHERE @cargar_datos_iniciales;

COMMIT;
