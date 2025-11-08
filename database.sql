-- -------------------------------------------------------------
-- TablePlus 6.7.3(640)
--
-- https://tableplus.com/
--
-- Database: clinicasonrisa
-- Generation Time: 2025-11-08 11:47:02.7650
-- -------------------------------------------------------------


DROP TABLE IF EXISTS "public"."notificaciones";
-- Table Definition
CREATE TABLE "public"."notificaciones" (
                                           "id" int8 NOT NULL,
                                           "accion_url" varchar(255),
                                           "entidad_relacionada_id" int8,
                                           "entidad_relacionada_tipo" varchar(255),
                                           "fecha_creacion" timestamp NOT NULL,
                                           "fecha_expiracion" timestamp,
                                           "fecha_leida" timestamp,
                                           "leida" bool NOT NULL,
                                           "mensaje" text,
                                           "prioridad" varchar(255) NOT NULL CHECK ((prioridad)::text = ANY ((ARRAY['BAJA'::character varying, 'MEDIA'::character varying, 'ALTA'::character varying, 'CRITICA'::character varying])::text[])),
    "tipo" varchar(255) NOT NULL CHECK ((tipo)::text = ANY ((ARRAY['RECORDATORIO_CITA'::character varying, 'NUEVA_CITA'::character varying, 'CITA_CANCELADA'::character varying, 'CITA_COMPLETADA'::character varying, 'PAGO_RECIBIDO'::character varying, 'FACTURA_GENERADA'::character varying, 'FACTURA_VENCIDA'::character varying, 'NUEVO_PACIENTE'::character varying, 'PACIENTE_ACTUALIZADO'::character varying, 'SISTEMA'::character varying, 'MANTENIMIENTO'::character varying, 'BACKUP_COMPLETADO'::character varying, 'ERROR_SISTEMA'::character varying])::text[])),
    "titulo" varchar(255) NOT NULL,
    "usuario_destinatario" varchar(255),
    PRIMARY KEY ("id")
);

DROP TABLE IF EXISTS "public"."tratamiento_odontologico";
-- Table Definition
CREATE TABLE "public"."tratamiento_odontologico" (
                                                     "id" int8 NOT NULL,
                                                     "activo" bool,
                                                     "costo" numeric(10,2) NOT NULL,
                                                     "costo_anterior" numeric(10,2),
                                                     "descripcion" oid,
                                                     "duracion_minutos" int4 NOT NULL CHECK (duracion_minutos >= 1),
                                                     "fecha_actualizacion" timestamp,
                                                     "fecha_creacion" timestamp,
                                                     "fecha_ultimo_cambio_precio" timestamp,
                                                     "nombre" varchar(100) NOT NULL,
                                                     "especialidad_id" int8,
                                                     PRIMARY KEY ("id")
);

DROP TABLE IF EXISTS "public"."pago_factura";
-- Table Definition
CREATE TABLE "public"."pago_factura" (
                                         "id" int8 NOT NULL,
                                         "fecha_pago" timestamp NOT NULL,
                                         "fecha_registro" timestamp,
                                         "metodo_pago" varchar(50) NOT NULL,
                                         "monto" numeric(10,2) NOT NULL,
                                         "observaciones" oid,
                                         "referencia" varchar(100),
                                         "usuario_registro" varchar(100),
                                         "factura_id" int8 NOT NULL,
                                         PRIMARY KEY ("id")
);

DROP TABLE IF EXISTS "public"."cupon_descuento";
-- Table Definition
CREATE TABLE "public"."cupon_descuento" (
                                            "id" int8 NOT NULL,
                                            "activo" bool,
                                            "codigo" varchar(255) NOT NULL,
                                            "descripcion" varchar(255) NOT NULL,
                                            "fecha_creacion" timestamp,
                                            "fecha_fin" date,
                                            "fecha_inicio" date,
                                            "monto_fijo" numeric(10,2),
                                            "porcentaje_descuento" numeric(5,2),
                                            PRIMARY KEY ("id")
);

DROP TABLE IF EXISTS "public"."tipo_seguro_medico";
-- Table Definition
CREATE TABLE "public"."tipo_seguro_medico" (
                                               "id" int8 NOT NULL,
                                               "activo" bool,
                                               "descripcion" varchar(500),
                                               "fecha_creacion" timestamp,
                                               "nombre" varchar(255) NOT NULL,
                                               "porcentaje_cobertura" numeric(5,2),
                                               PRIMARY KEY ("id")
);

DROP TABLE IF EXISTS "public"."especialidad_odontologica";
-- Table Definition
CREATE TABLE "public"."especialidad_odontologica" (
                                                      "id" int8 NOT NULL,
                                                      "activo" bool,
                                                      "descripcion" varchar(500),
                                                      "fecha_creacion" timestamp,
                                                      "nombre" varchar(255) NOT NULL,
                                                      PRIMARY KEY ("id")
);

DROP TABLE IF EXISTS "public"."cita";
-- Table Definition
CREATE TABLE "public"."cita" (
                                 "id" int8 NOT NULL,
                                 "diagnostico" oid,
                                 "estado" varchar(255) CHECK ((estado)::text = ANY ((ARRAY['PENDIENTE'::character varying, 'CONFIRMADA'::character varying, 'CANCELADA'::character varying, 'REPROGRAMADA'::character varying, 'ATENDIDA'::character varying])::text[])),
    "fecha_actualizacion" timestamp,
    "fecha_creacion" timestamp,
    "fecha_hora" timestamp NOT NULL,
    "motivo_consulta" oid,
    "observaciones" oid,
    "tratamiento_realizado" oid,
    "odontologo_id" int8 NOT NULL,
    "paciente_id" int8 NOT NULL,
    "tratamiento_id" int8 NOT NULL,
    PRIMARY KEY ("id")
);

DROP TABLE IF EXISTS "public"."historial_cita";
-- Table Definition
CREATE TABLE "public"."historial_cita" (
                                           "id" int8 NOT NULL,
                                           "estado_anterior" varchar(255) CHECK ((estado_anterior)::text = ANY ((ARRAY['PENDIENTE'::character varying, 'CONFIRMADA'::character varying, 'CANCELADA'::character varying, 'REPROGRAMADA'::character varying, 'ATENDIDA'::character varying])::text[])),
    "estado_nuevo" varchar(255) CHECK ((estado_nuevo)::text = ANY ((ARRAY['PENDIENTE'::character varying, 'CONFIRMADA'::character varying, 'CANCELADA'::character varying, 'REPROGRAMADA'::character varying, 'ATENDIDA'::character varying])::text[])),
    "fecha_cambio" timestamp,
    "motivo_cambio" varchar(500),
    "usuario_modificacion" varchar(100),
    "cita_id" int8 NOT NULL,
    PRIMARY KEY ("id")
);

DROP TABLE IF EXISTS "public"."paciente";
-- Table Definition
CREATE TABLE "public"."paciente" (
                                     "id" int8 NOT NULL,
                                     "alergias" oid,
                                     "condiciones_medicas" oid,
                                     "direccion" varchar(200),
                                     "dpi" varchar(255) NOT NULL,
                                     "edad" int4,
                                     "fecha_actualizacion" timestamp,
                                     "fecha_creacion" timestamp,
                                     "fecha_nacimiento" date NOT NULL,
                                     "nombre_completo" varchar(100) NOT NULL,
                                     "observaciones" oid,
                                     "telefono" varchar(255),
                                     PRIMARY KEY ("id")
);

DROP TABLE IF EXISTS "public"."usuario";
-- Table Definition
CREATE TABLE "public"."usuario" (
                                    "id" int8 NOT NULL,
                                    "activo" bool,
                                    "email" varchar(255) NOT NULL,
                                    "fecha_creacion" timestamp,
                                    "nombre_completo" varchar(100) NOT NULL,
                                    "password" varchar(255) NOT NULL,
                                    "rol" varchar(255) CHECK ((rol)::text = ANY ((ARRAY['ADMINISTRADOR'::character varying, 'ODONTOLOGO'::character varying, 'RECEPCIONISTA'::character varying])::text[])),
    "ultimo_acceso" timestamp,
    "username" varchar(50) NOT NULL,
    PRIMARY KEY ("id")
);

DROP TABLE IF EXISTS "public"."archivo_clinico";
-- Table Definition
CREATE TABLE "public"."archivo_clinico" (
                                            "id" int8 NOT NULL,
                                            "activo" bool NOT NULL,
                                            "descripcion" varchar(500),
                                            "etiquetas" varchar(100),
                                            "fecha_carga" timestamp NOT NULL,
                                            "fecha_eliminacion" timestamp,
                                            "hash_md5" varchar(32),
                                            "motivo_eliminacion" varchar(255),
                                            "nombre_archivo" varchar(255) NOT NULL,
                                            "nombre_original" varchar(255) NOT NULL,
                                            "ruta_archivo" varchar(500) NOT NULL,
                                            "tamano_bytes" int8 NOT NULL CHECK (tamano_bytes >= 1),
                                            "tipo_archivo" varchar(255) NOT NULL CHECK ((tipo_archivo)::text = ANY ((ARRAY['IMAGEN'::character varying, 'PDF'::character varying, 'DOCUMENTO_ESCANEADO'::character varying, 'RADIOGRAFIA'::character varying])::text[])),
    "tipo_mime" varchar(100) NOT NULL,
    "paciente_id" int8 NOT NULL,
    "usuario_carga_id" int8 NOT NULL,
    "usuario_eliminacion_id" int8,
    PRIMARY KEY ("id")
);

DROP TABLE IF EXISTS "public"."factura";
-- Table Definition
CREATE TABLE "public"."factura" (
                                    "id" int8 NOT NULL,
                                    "cobertura_seguros" numeric(10,2),
                                    "descuento" numeric(10,2),
                                    "estado" varchar(255) CHECK ((estado)::text = ANY ((ARRAY['PENDIENTE'::character varying, 'PARCIALMENTE_PAGADO'::character varying, 'PAGADO'::character varying, 'ANULADO'::character varying])::text[])),
    "fecha_actualizacion" timestamp,
    "fecha_creacion" timestamp,
    "fecha_vencimiento" timestamp,
    "monto_pagado" numeric(10,2),
    "numero_factura" varchar(255),
    "observaciones" oid,
    "porcentaje_cobertura_seguro" numeric(38,2),
    "saldo_pendiente" numeric(10,2),
    "subtotal" numeric(10,2) NOT NULL,
    "total" numeric(10,2) NOT NULL,
    "cita_id" int8 NOT NULL,
    "cupon_id" int8,
    "tipo_seguro_id" int8,
    PRIMARY KEY ("id")
);

DROP TABLE IF EXISTS "public"."odontologo";
-- Table Definition
CREATE TABLE "public"."odontologo" (
                                       "id" int8 NOT NULL,
                                       "activo" bool,
                                       "dias_laborales" varchar(200),
                                       "email" varchar(100),
                                       "fecha_actualizacion" timestamp,
                                       "fecha_creacion" timestamp,
                                       "hora_fin_jornada" time,
                                       "hora_inicio_jornada" time,
                                       "nombre_completo" varchar(100) NOT NULL,
                                       "numero_licencia" varchar(50) NOT NULL,
                                       "telefono" varchar(255),
                                       PRIMARY KEY ("id")
);

DROP TABLE IF EXISTS "public"."odontologo_especialidad";
-- Table Definition
CREATE TABLE "public"."odontologo_especialidad" (
                                                    "odontologo_id" int8 NOT NULL,
                                                    "especialidad_id" int8 NOT NULL
);

INSERT INTO "public"."tratamiento_odontologico" ("id", "activo", "costo", "costo_anterior", "descripcion", "duracion_minutos", "fecha_actualizacion", "fecha_creacion", "fecha_ultimo_cambio_precio", "nombre", "especialidad_id") VALUES
                                                                                                                                                                                                                                       (1, 't', 150.00, NULL, NULL, 60, NULL, '2025-10-25 23:49:38.805241', NULL, 'Limpieza Dental', 5),
                                                                                                                                                                                                                                       (2, 't', 200.00, NULL, NULL, 30, NULL, '2025-10-25 23:49:38.805241', NULL, 'Extracción Simple', 3),
                                                                                                                                                                                                                                       (3, 't', 350.00, NULL, NULL, 60, NULL, '2025-10-25 23:49:38.805241', NULL, 'Extracción Compleja', 3),
                                                                                                                                                                                                                                       (4, 't', 800.00, NULL, NULL, 120, NULL, '2025-10-25 23:49:38.805241', NULL, 'Endodoncia', 2),
                                                                                                                                                                                                                                       (5, 't', 100.00, NULL, NULL, 45, NULL, '2025-10-25 23:49:38.805241', NULL, 'Consulta Ortodoncia', 1),
                                                                                                                                                                                                                                       (6, 't', 1200.00, NULL, NULL, 90, NULL, '2025-10-25 23:49:38.805241', NULL, 'Brackets Metálicos', 1),
                                                                                                                                                                                                                                       (7, 't', 400.00, NULL, NULL, 90, NULL, '2025-10-25 23:49:38.805241', NULL, 'Blanqueamiento Dental', 5),
                                                                                                                                                                                                                                       (8, 't', 180.00, NULL, NULL, 45, NULL, '2025-10-25 23:49:38.805241', NULL, 'Empaste Composite', 5),
                                                                                                                                                                                                                                       (9, 't', 600.00, NULL, NULL, 60, NULL, '2025-10-25 23:49:38.805241', NULL, 'Corona Dental', 5),
                                                                                                                                                                                                                                       (10, 't', 1500.00, NULL, NULL, 120, NULL, '2025-10-25 23:49:38.805241', NULL, 'Implante Dental', 3);

INSERT INTO "public"."pago_factura" ("id", "fecha_pago", "fecha_registro", "metodo_pago", "monto", "observaciones", "referencia", "usuario_registro", "factura_id") VALUES
                                                                                                                                                                        (1, '2024-10-20 11:30:00', NULL, 'EFECTIVO', 150.00, NULL, 'PAGO-001', NULL, 1),
                                                                                                                                                                        (2, '2024-10-21 16:00:00', NULL, 'TARJETA_CREDITO', 100.00, NULL, 'TXN-123456', NULL, 2),
                                                                                                                                                                        (3, '2024-10-22 11:00:00', NULL, 'TRANSFERENCIA', 640.00, NULL, 'TRANS-789012', NULL, 3),
                                                                                                                                                                        (4, '2024-10-24 17:00:00', NULL, 'TARJETA_DEBITO', 200.00, NULL, 'TXN-345678', NULL, 5);

INSERT INTO "public"."cupon_descuento" ("id", "activo", "codigo", "descripcion", "fecha_creacion", "fecha_fin", "fecha_inicio", "monto_fijo", "porcentaje_descuento") VALUES
                                                                                                                                                                          (1, 't', 'PRIMERA_CONSULTA', 'Descuento 20% primera consulta', '2025-10-25 23:49:38.802763', NULL, NULL, NULL, 20.00),
                                                                                                                                                                          (2, 't', 'ESTUDIANTE', 'Descuento 15% para estudiantes', '2025-10-25 23:49:38.802763', NULL, NULL, NULL, 15.00),
                                                                                                                                                                          (3, 't', 'TERCERA_EDAD', 'Descuento 25% tercera edad', '2025-10-25 23:49:38.802763', NULL, NULL, NULL, 25.00),
                                                                                                                                                                          (4, 't', 'PROMO50', 'Descuento fijo Q50 cualquier tratamiento', '2025-10-25 23:49:38.803056', NULL, NULL, 50.00, NULL);

INSERT INTO "public"."tipo_seguro_medico" ("id", "activo", "descripcion", "fecha_creacion", "nombre", "porcentaje_cobertura") VALUES
                                                                                                                                  (1, 't', 'Seguro médico INTEGRO - 80% cobertura', '2025-10-25 23:49:38.80246', 'INTEGRO', 80.00),
                                                                                                                                  (2, 't', 'Seguro G&T Continental - 70% cobertura', '2025-10-25 23:49:38.80246', 'G&T Continental', 70.00),
                                                                                                                                  (3, 't', 'Seguros Universales - 60% cobertura', '2025-10-25 23:49:38.80246', 'Seguros Universales', 60.00),
                                                                                                                                  (4, 't', 'Paciente sin cobertura de seguro médico', '2025-10-25 23:49:38.80246', 'Sin Seguro', 0.00);

INSERT INTO "public"."especialidad_odontologica" ("id", "activo", "descripcion", "fecha_creacion", "nombre") VALUES
                                                                                                                 (1, 't', 'Corrección de dientes y huesos mal posicionados', '2025-10-25 23:49:38.802027', 'Ortodoncia'),
                                                                                                                 (2, 't', 'Tratamiento de enfermedades de la pulpa dental', '2025-10-25 23:49:38.802027', 'Endodoncia'),
                                                                                                                 (3, 't', 'Cirugía de maxilares y extracciones complejas', '2025-10-25 23:49:38.802027', 'Cirugía Bucal'),
                                                                                                                 (4, 't', 'Tratamiento de enfermedades de encías', '2025-10-25 23:49:38.802027', 'Periodoncia'),
                                                                                                                 (5, 't', 'Atención dental integral y preventiva', '2025-10-25 23:49:38.802027', 'Odontología General');

INSERT INTO "public"."cita" ("id", "diagnostico", "estado", "fecha_actualizacion", "fecha_creacion", "fecha_hora", "motivo_consulta", "observaciones", "tratamiento_realizado", "odontologo_id", "paciente_id", "tratamiento_id") VALUES
                                                                                                                                                                                                                                      (1, NULL, 'ATENDIDA', NULL, '2025-10-25 23:49:38.805668', '2024-10-20 10:00:00', NULL, NULL, NULL, 1, 1, 1),
                                                                                                                                                                                                                                      (2, NULL, 'ATENDIDA', NULL, '2025-10-25 23:49:38.805668', '2024-10-21 14:00:00', NULL, NULL, NULL, 2, 2, 2),
                                                                                                                                                                                                                                      (3, NULL, 'ATENDIDA', NULL, '2025-10-25 23:49:38.805668', '2024-10-22 09:00:00', NULL, NULL, NULL, 1, 3, 4),
                                                                                                                                                                                                                                      (4, NULL, 'ATENDIDA', NULL, '2025-10-25 23:49:38.805668', '2024-10-23 11:00:00', NULL, NULL, NULL, 3, 4, 8),
                                                                                                                                                                                                                                      (5, NULL, 'ATENDIDA', NULL, '2025-10-25 23:49:38.805668', '2024-10-24 15:00:00', NULL, NULL, NULL, 2, 5, 7),
                                                                                                                                                                                                                                      (6, NULL, 'PENDIENTE', NULL, '2025-10-25 23:49:38.805668', '2024-10-28 11:00:00', NULL, NULL, NULL, 2, 1, 5),
                                                                                                                                                                                                                                      (7, NULL, 'CONFIRMADA', NULL, '2025-10-25 23:49:38.805668', '2024-10-29 15:00:00', NULL, NULL, NULL, 1, 2, 1),
                                                                                                                                                                                                                                      (8, NULL, 'CONFIRMADA', NULL, '2025-10-25 23:49:38.805668', '2024-10-30 10:00:00', NULL, NULL, NULL, 3, 3, 9),
                                                                                                                                                                                                                                      (9, NULL, 'PENDIENTE', NULL, '2025-10-25 23:49:38.805668', '2024-11-02 14:00:00', NULL, NULL, NULL, 1, 4, 6),
                                                                                                                                                                                                                                      (10, NULL, 'PENDIENTE', NULL, '2025-10-25 23:49:38.805668', '2024-11-05 09:00:00', NULL, NULL, NULL, 2, 5, 10);

INSERT INTO "public"."paciente" ("id", "alergias", "condiciones_medicas", "direccion", "dpi", "edad", "fecha_actualizacion", "fecha_creacion", "fecha_nacimiento", "nombre_completo", "observaciones", "telefono") VALUES
                                                                                                                                                                                                                       (1, NULL, NULL, 'Zona 1, Ciudad de Guatemala', '1234567890101', 39, NULL, '2025-10-25 23:49:38.803953', '1985-03-15', 'Juan Carlos Pérez', NULL, '12345678'),
                                                                                                                                                                                                                       (2, NULL, NULL, 'Zona 10, Ciudad de Guatemala', '9876543210987', 34, NULL, '2025-10-25 23:49:38.803953', '1990-07-22', 'María Elena González', NULL, '87654321'),
                                                                                                                                                                                                                       (3, NULL, NULL, 'Mixco, Guatemala', '5555666677778', 46, NULL, '2025-10-25 23:49:38.803953', '1978-11-08', 'Pedro Antonio López', NULL, '55556666'),
                                                                                                                                                                                                                       (4, NULL, NULL, 'Villa Nueva, Guatemala', '1111222233334', 32, NULL, '2025-10-25 23:49:38.803953', '1992-12-03', 'Ana Sofía Morales', NULL, '33334444'),
                                                                                                                                                                                                                       (5, NULL, NULL, 'Zona 15, Ciudad de Guatemala', '7777888899990', 44, NULL, '2025-10-25 23:49:38.803953', '1980-05-20', 'Roberto Carlos Díaz', NULL, '77778888');

INSERT INTO "public"."usuario" ("id", "activo", "email", "fecha_creacion", "nombre_completo", "password", "rol", "ultimo_acceso", "username") VALUES
                                                                                                                                                  (1, 't', 'admin@clinica.com', '2025-10-25 23:49:38.803276', 'Administrador del Sistema', 'sfcio7Aa7Yb2TX1+gqHhGajBCZNSR8EMZXk6g7GX+z4fQ8pNa4Fn9dDr4ptNkGai', 'ADMINISTRADOR', '2025-11-08 10:58:00.497', 'admin'),
                                                                                                                                                  (2, 't', 'carlos.martinez@clinica.com', '2025-10-25 23:49:38.803276', 'Dr. Carlos Martínez', 'sfcio7Aa7Yb2TX1+gqHhGajBCZNSR8EMZXk6g7GX+z4fQ8pNa4Fn9dDr4ptNkGai', 'ODONTOLOGO', '2025-10-25 19:43:14.282', 'dr.martinez'),
                                                                                                                                                  (3, 't', 'maria.lopez@clinica.com', '2025-10-25 23:49:38.803276', 'Dra. María López', 'sfcio7Aa7Yb2TX1+gqHhGajBCZNSR8EMZXk6g7GX+z4fQ8pNa4Fn9dDr4ptNkGai', 'ODONTOLOGO', NULL, 'dra.lopez'),
                                                                                                                                                  (4, 't', 'ana.garcia@clinica.com', NULL, 'Ana García', 'sfcio7Aa7Yb2TX1+gqHhGajBCZNSR8EMZXk6g7GX+z4fQ8pNa4Fn9dDr4ptNkGai', 'RECEPCIONISTA', NULL, 'recepcion1');

INSERT INTO "public"."archivo_clinico" ("id", "activo", "descripcion", "etiquetas", "fecha_carga", "fecha_eliminacion", "hash_md5", "motivo_eliminacion", "nombre_archivo", "nombre_original", "ruta_archivo", "tamano_bytes", "tipo_archivo", "tipo_mime", "paciente_id", "usuario_carga_id", "usuario_eliminacion_id") VALUES
                                                                                                                                                                                                                                                                                                                             (1, 't', 'Radiografía panorámica de Juan Pérez', 'radiografia,panoramica,juan', '2025-10-25 23:49:38.809061', NULL, 'abc123def456', NULL, '20241020_radiografia_001.jpg', 'radiografia_juan_perez.jpg', '/clinica-archivos/20241020_radiografia_001.jpg', 245760, 'RADIOGRAFIA', 'image/jpeg', 1, 1, NULL),
                                                                                                                                                                                                                                                                                                                             (2, 't', 'Fotografía clínica pre-extracción', 'fotografia,preoperatoria,maria', '2025-10-25 23:49:38.809061', NULL, 'def456ghi789', NULL, '20241021_foto_002.jpg', 'foto_maria_gonzalez.jpg', '/clinica-archivos/20241021_foto_002.jpg', 189440, 'IMAGEN', 'image/jpeg', 2, 1, NULL),
                                                                                                                                                                                                                                                                                                                             (3, 't', 'Consentimiento informado para endodoncia', 'consentimiento,endodoncia,pedro', '2025-10-25 23:49:38.809061', NULL, 'ghi789jkl012', NULL, '20241022_documento_003.pdf', 'consentimiento_pedro_lopez.pdf', '/clinica-archivos/20241022_documento_003.pdf', 512000, 'DOCUMENTO_ESCANEADO', 'application/pdf', 3, 1, NULL);

INSERT INTO "public"."factura" ("id", "cobertura_seguros", "descuento", "estado", "fecha_actualizacion", "fecha_creacion", "fecha_vencimiento", "monto_pagado", "numero_factura", "observaciones", "porcentaje_cobertura_seguro", "saldo_pendiente", "subtotal", "total", "cita_id", "cupon_id", "tipo_seguro_id") VALUES
                                                                                                                                                                                                                                                                                                                       (1, 0.00, 0.00, 'PAGADO', NULL, '2024-10-20 11:00:00', NULL, 150.00, 'FAC-20241020-001', NULL, NULL, 0.00, 150.00, 150.00, 1, NULL, NULL),
                                                                                                                                                                                                                                                                                                                       (2, 0.00, 20.00, 'PARCIALMENTE_PAGADO', NULL, '2024-10-21 15:00:00', NULL, 100.00, 'FAC-20241021-002', NULL, NULL, 80.00, 200.00, 180.00, 2, NULL, NULL),
                                                                                                                                                                                                                                                                                                                       (3, 160.00, 0.00, 'PAGADO', NULL, '2024-10-22 10:00:00', NULL, 640.00, 'FAC-20241022-003', NULL, NULL, 0.00, 800.00, 640.00, 3, NULL, NULL),
                                                                                                                                                                                                                                                                                                                       (4, 0.00, 27.00, 'PENDIENTE', NULL, '2024-10-23 12:00:00', NULL, 0.00, 'FAC-20241023-004', NULL, NULL, 153.00, 180.00, 153.00, 4, NULL, NULL),
                                                                                                                                                                                                                                                                                                                       (5, 80.00, 0.00, 'PARCIALMENTE_PAGADO', NULL, '2024-10-24 16:00:00', NULL, 200.00, 'FAC-20241024-005', NULL, NULL, 120.00, 400.00, 320.00, 5, NULL, NULL);

INSERT INTO "public"."odontologo" ("id", "activo", "dias_laborales", "email", "fecha_actualizacion", "fecha_creacion", "hora_fin_jornada", "hora_inicio_jornada", "nombre_completo", "numero_licencia", "telefono") VALUES
                                                                                                                                                                                                                        (1, 't', 'LUNES,MARTES,MIERCOLES,JUEVES,VIERNES', 'carlos.martinez@clinica.com', NULL, '2025-10-25 23:49:38.804248', '17:00:00', '08:00:00', 'Dr. Carlos Martínez', 'LIC-001-2020', '11111111'),
                                                                                                                                                                                                                        (2, 't', 'LUNES,MARTES,MIERCOLES,JUEVES,VIERNES', 'maria.lopez@clinica.com', NULL, '2025-10-25 23:49:38.804248', '18:00:00', '09:00:00', 'Dra. María López', 'LIC-002-2019', '22222222'),
                                                                                                                                                                                                                        (3, 't', 'LUNES,MARTES,MIERCOLES,JUEVES,VIERNES', 'jose.hernandez@clinica.com', NULL, '2025-10-25 23:49:38.804248', '16:00:00', '07:00:00', 'Dr. José Hernández', 'LIC-003-2021', '33333333');

INSERT INTO "public"."odontologo_especialidad" ("odontologo_id", "especialidad_id") VALUES
                                                                                        (1, 1),
                                                                                        (1, 2),
                                                                                        (2, 3),
                                                                                        (2, 4),
                                                                                        (3, 1),
                                                                                        (3, 5);

ALTER TABLE "public"."tratamiento_odontologico" ADD FOREIGN KEY ("especialidad_id") REFERENCES "public"."especialidad_odontologica"("id");
ALTER TABLE "public"."pago_factura" ADD FOREIGN KEY ("factura_id") REFERENCES "public"."factura"("id");


-- Indices
CREATE UNIQUE INDEX ukfgj63cmststelwu1f6q2tdk9j ON public.cupon_descuento USING btree (codigo);


-- Indices
CREATE UNIQUE INDEX ukb4nlngj25m3bhgld1bj8fcck0 ON public.tipo_seguro_medico USING btree (nombre);


-- Indices
CREATE UNIQUE INDEX uksrrvi2nuho8v0i2jw728bts6y ON public.especialidad_odontologica USING btree (nombre);
ALTER TABLE "public"."cita" ADD FOREIGN KEY ("tratamiento_id") REFERENCES "public"."tratamiento_odontologico"("id");
ALTER TABLE "public"."cita" ADD FOREIGN KEY ("odontologo_id") REFERENCES "public"."odontologo"("id");
ALTER TABLE "public"."cita" ADD FOREIGN KEY ("paciente_id") REFERENCES "public"."paciente"("id");
ALTER TABLE "public"."historial_cita" ADD FOREIGN KEY ("cita_id") REFERENCES "public"."cita"("id");


-- Indices
CREATE UNIQUE INDEX ukdai9la96yiv922kf3psjeqwv4 ON public.paciente USING btree (dpi);


-- Indices
CREATE UNIQUE INDEX uk5171l57faosmj8myawaucatdw ON public.usuario USING btree (email);
CREATE UNIQUE INDEX uk863n1y3x0jalatoir4325ehal ON public.usuario USING btree (username);
ALTER TABLE "public"."archivo_clinico" ADD FOREIGN KEY ("usuario_eliminacion_id") REFERENCES "public"."usuario"("id");
ALTER TABLE "public"."archivo_clinico" ADD FOREIGN KEY ("paciente_id") REFERENCES "public"."paciente"("id");
ALTER TABLE "public"."archivo_clinico" ADD FOREIGN KEY ("usuario_carga_id") REFERENCES "public"."usuario"("id");


-- Indices
CREATE INDEX idx_archivo_paciente ON public.archivo_clinico USING btree (paciente_id);
CREATE INDEX idx_archivo_tipo ON public.archivo_clinico USING btree (tipo_archivo);
CREATE INDEX idx_archivo_fecha_carga ON public.archivo_clinico USING btree (fecha_carga);
CREATE INDEX idx_archivo_activo ON public.archivo_clinico USING btree (activo);
CREATE INDEX idx_archivo_hash ON public.archivo_clinico USING btree (hash_md5);
ALTER TABLE "public"."factura" ADD FOREIGN KEY ("tipo_seguro_id") REFERENCES "public"."tipo_seguro_medico"("id");
ALTER TABLE "public"."factura" ADD FOREIGN KEY ("cupon_id") REFERENCES "public"."cupon_descuento"("id");
ALTER TABLE "public"."factura" ADD FOREIGN KEY ("cita_id") REFERENCES "public"."cita"("id");


-- Indices
CREATE UNIQUE INDEX ukq4rschxwntd1d2yt1heie7l5j ON public.factura USING btree (numero_factura);
CREATE UNIQUE INDEX uk5q466la6mpio49eo3xgvuekaa ON public.factura USING btree (cita_id);


-- Indices
CREATE UNIQUE INDEX uknsjyuamv5l5u5hv58s7cw18oc ON public.odontologo USING btree (numero_licencia);
ALTER TABLE "public"."odontologo_especialidad" ADD FOREIGN KEY ("especialidad_id") REFERENCES "public"."especialidad_odontologica"("id");
ALTER TABLE "public"."odontologo_especialidad" ADD FOREIGN KEY ("odontologo_id") REFERENCES "public"."odontologo"("id");
