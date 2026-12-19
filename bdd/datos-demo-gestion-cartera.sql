-- BanQuito Loans
-- GestionCartera - datos de demostración
-- Solicitudes aprobadas y decisiones que simula Originación (mismas de simulacion/solicitudes-aprobadas.json).
-- GRUPO B
-- 11/12/2026

INSERT INTO "originacionCartera"."solicitudes" ("idSolicitud", "idCliente", "cedulaCliente", "montoSolicitado", "plazoMeses",
    "sistemaAmortizacion", "destinoCredito", "ingresosMensuales", "gastosMensuales", "teaReferencial", "teaAsignada",
    "uuidDictamenRiesgo", "estadoSolicitud", "fechaSolicitud", "cuotaEvaluacionReferencial", "cuotaEvaluacionDefinitiva",
    "fechaResolucion", "usuarioCreacion")
VALUES (1, 1, '1721001400', 10000.00, 12, 'FRANCES', 'CONSUMO', 3500.00, 1200.00, 0.1550, 0.1677, '5d000000-0000-4000-8000-000000000001', 'APROBADA', '2026-10-30', 911.44, 911.44, '2026-10-31', 'carga-inicial'),
       (2, 2, '1731001473', 10000.00, 12, 'ALEMAN', 'CONSUMO', 4000.00, 1200.00, 0.1550, 0.1677, '5d000000-0000-4000-8000-000000000002', 'APROBADA', '2026-10-30', 969.36, 969.36, '2026-10-31', 'carga-inicial'),
       (3, 3, '1741001547', 5000.00, 24, 'FRANCES', 'CONSUMO', 2000.00, 800.00, 0.1550, 0.1550, '5d000000-0000-4000-8000-000000000003', 'APROBADA', '2026-10-30', 248.10, 248.10, '2026-10-31', 'carga-inicial'),
       (4, 4, '1751001619', 20000.00, 36, 'ALEMAN', 'CONSUMO', 5000.00, 1500.00, 0.1550, 0.1600, '5d000000-0000-4000-8000-000000000004', 'APROBADA', '2026-10-30', 822.00, 822.00, '2026-10-31', 'carga-inicial'),
       (5, 5, '1701001685', 3000.00, 6, 'FRANCES', 'CONSUMO', 1500.00, 600.00, 0.1550, 0.1450, '5d000000-0000-4000-8000-000000000005', 'APROBADA', '2026-10-30', 527.00, 527.00, '2026-10-31', 'carga-inicial');

INSERT INTO "originacionCartera"."decisionesSolicitud" ("idSolicitud", "uuidDictamenRiesgo", "resultado", "origen", "teaAutorizada",
    "idAnalista", "uuidDecision", "usuarioCreacion")
VALUES (1, '5d000000-0000-4000-8000-000000000001', 'APROBADA', 'ANALISTA', 0.1677, 1, '7a1d0c4e-0001-4c55-9a6e-000000000001', 'carga-inicial'),
       (2, '5d000000-0000-4000-8000-000000000002', 'APROBADA', 'ANALISTA', 0.1677, 1, '7a1d0c4e-0002-4c55-9a6e-000000000002', 'carga-inicial'),
       (3, '5d000000-0000-4000-8000-000000000003', 'APROBADA', 'ANALISTA', 0.1550, 1, '7a1d0c4e-0003-4c55-9a6e-000000000003', 'carga-inicial'),
       (4, '5d000000-0000-4000-8000-000000000004', 'APROBADA', 'ANALISTA', 0.1600, 1, '7a1d0c4e-0004-4c55-9a6e-000000000004', 'carga-inicial'),
       (5, '5d000000-0000-4000-8000-000000000005', 'APROBADA', 'ANALISTA', 0.1450, 1, '7a1d0c4e-0005-4c55-9a6e-000000000005', 'carga-inicial');

SELECT setval(pg_get_serial_sequence('"originacionCartera"."solicitudes"', 'idSolicitud'), 5);
