-- =====================================================
-- SISTEMA DE GESTIÓN CLÍNICA ODONTOLÓGICA
-- Base de datos completa con datos de prueba
-- =====================================================

-- Eliminar tablas si existen (en orden correcto por dependencias)
DROP TABLE IF EXISTS notificaciones CASCADE;
DROP TABLE IF EXISTS pago_factura CASCADE;
DROP TABLE IF EXISTS factura CASCADE;
DROP TABLE IF EXISTS archivo_clinico CASCADE;
DROP TABLE IF EXISTS cita CASCADE;
DROP TABLE IF EXISTS odontologo_especialidad CASCADE;
DROP TABLE IF EXISTS odontologo CASCADE;
DROP TABLE IF EXISTS paciente CASCADE;
DROP TABLE IF EXISTS usuario CASCADE;
DROP TABLE IF EXISTS tratamiento_odontologico CASCADE;
DROP TABLE IF EXISTS especialidad_odontologica CASCADE;

-- =====================================================
-- CREACIÓN DE TABLAS
-- =====================================================

-- Tabla de especialidades odontológicas
CREATE TABLE especialidad_odontologica (
    id BIGSERIAL PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL UNIQUE,
    descripcion TEXT,
    activa BOOLEAN DEFAULT true,
    fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Tabla de tratamientos odontológicos
CREATE TABLE tratamiento_odontologico (
    id BIGSERIAL PRIMARY KEY,
    nombre VARCHAR(150) NOT NULL,
    descripcion TEXT,
    precio DECIMAL(10,2) NOT NULL,
    duracion_estimada INTEGER, -- en minutos
    especialidad_id BIGINT REFERENCES especialidad_odontologica(id),
    activo BOOLEAN DEFAULT true,
    fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Tabla de usuarios del sistema
CREATE TABLE usuario (
    id BIGSERIAL PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    nombre_completo VARCHAR(100) NOT NULL,
    email VARCHAR(100) UNIQUE,
    rol VARCHAR(20) NOT NULL CHECK (rol IN ('ADMINISTRADOR', 'ODONTOLOGO', 'RECEPCIONISTA')),
    activo BOOLEAN DEFAULT true,
    ultimo_acceso TIMESTAMP,
    fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Tabla de pacientes
CREATE TABLE paciente (
    id BIGSERIAL PRIMARY KEY,
    nombres VARCHAR(100) NOT NULL,
    apellidos VARCHAR(100) NOT NULL,
    dpi VARCHAR(20) UNIQUE,
    telefono VARCHAR(20),
    email VARCHAR(100),
    direccion TEXT,
    fecha_nacimiento DATE,
    genero VARCHAR(10) CHECK (genero IN ('MASCULINO', 'FEMENINO', 'OTRO')),
    estado_civil VARCHAR(20),
    ocupacion VARCHAR(100),
    contacto_emergencia VARCHAR(100),
    telefono_emergencia VARCHAR(20),
    alergias TEXT,
    medicamentos_actuales TEXT,
    historial_medico TEXT,
    activo BOOLEAN DEFAULT true,
    fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Tabla de odontólogos
CREATE TABLE odontologo (
    id BIGSERIAL PRIMARY KEY,
    usuario_id BIGINT REFERENCES usuario(id),
    nombres VARCHAR(100) NOT NULL,
    apellidos VARCHAR(100) NOT NULL,
    dpi VARCHAR(20) UNIQUE,
    telefono VARCHAR(20),
    email VARCHAR(100),
    numero_colegiado VARCHAR(50),
    fecha_colegiacion DATE,
    activo BOOLEAN DEFAULT true,
    fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Tabla de relación odontólogo-especialidad (muchos a muchos)
CREATE TABLE odontologo_especialidad (
    id BIGSERIAL PRIMARY KEY,
    odontologo_id BIGINT REFERENCES odontologo(id),
    especialidad_id BIGINT REFERENCES especialidad_odontologica(id),
    fecha_certificacion DATE,
    UNIQUE(odontologo_id, especialidad_id)
);

-- Tabla de citas
CREATE TABLE cita (
    id BIGSERIAL PRIMARY KEY,
    paciente_id BIGINT REFERENCES paciente(id),
    odontologo_id BIGINT REFERENCES odontologo(id),
    tratamiento_id BIGINT REFERENCES tratamiento_odontologico(id),
    fecha_hora TIMESTAMP NOT NULL,
    duracion_minutos INTEGER DEFAULT 60,
    estado VARCHAR(20) DEFAULT 'PROGRAMADA' CHECK (estado IN ('PROGRAMADA', 'CONFIRMADA', 'EN_CURSO', 'COMPLETADA', 'CANCELADA', 'NO_ASISTIO')),
    motivo_consulta TEXT,
    observaciones TEXT,
    precio_acordado DECIMAL(10,2),
    fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    creado_por BIGINT REFERENCES usuario(id)
);

-- Tabla de archivos clínicos
CREATE TABLE archivo_clinico (
    id BIGSERIAL PRIMARY KEY,
    paciente_id BIGINT REFERENCES paciente(id),
    cita_id BIGINT REFERENCES cita(id),
    nombre_archivo VARCHAR(255) NOT NULL,
    tipo_archivo VARCHAR(50),
    tamaño_archivo BIGINT,
    ruta_archivo VARCHAR(500),
    descripcion TEXT,
    categoria VARCHAR(50) DEFAULT 'GENERAL',
    activo BOOLEAN DEFAULT true,
    fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    creado_por BIGINT REFERENCES usuario(id)
);

-- Tabla de facturas
CREATE TABLE factura (
    id BIGSERIAL PRIMARY KEY,
    numero_factura VARCHAR(50) UNIQUE NOT NULL,
    paciente_id BIGINT REFERENCES paciente(id),
    cita_id BIGINT REFERENCES cita(id),
    fecha_emision DATE NOT NULL,
    fecha_vencimiento DATE,
    subtotal DECIMAL(10,2) NOT NULL,
    descuento DECIMAL(10,2) DEFAULT 0,
    impuestos DECIMAL(10,2) DEFAULT 0,
    total DECIMAL(10,2) NOT NULL,
    estado VARCHAR(20) DEFAULT 'PENDIENTE' CHECK (estado IN ('PENDIENTE', 'PAGADA', 'VENCIDA', 'CANCELADA')),
    observaciones TEXT,
    fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    creado_por BIGINT REFERENCES usuario(id)
);

-- Tabla de pagos de facturas
CREATE TABLE pago_factura (
    id BIGSERIAL PRIMARY KEY,
    factura_id BIGINT REFERENCES factura(id),
    fecha_pago DATE NOT NULL,
    monto DECIMAL(10,2) NOT NULL,
    metodo_pago VARCHAR(50) NOT NULL,
    referencia VARCHAR(100),
    observaciones TEXT,
    fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    creado_por BIGINT REFERENCES usuario(id)
);

-- Tabla de notificaciones
CREATE TABLE notificaciones (
    id BIGSERIAL PRIMARY KEY,
    titulo VARCHAR(200) NOT NULL,
    mensaje TEXT NOT NULL,
    tipo VARCHAR(50) DEFAULT 'GENERAL' CHECK (tipo IN ('GENERAL', 'CITA', 'FACTURA', 'SISTEMA', 'RECORDATORIO')),
    prioridad VARCHAR(20) DEFAULT 'MEDIA' CHECK (prioridad IN ('BAJA', 'MEDIA', 'ALTA', 'URGENTE')),
    usuario_destinatario VARCHAR(50),
    leida BOOLEAN DEFAULT false,
    fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    fecha_lectura TIMESTAMP
);

-- =====================================================
-- DATOS INICIALES
-- =====================================================

-- Especialidades odontológicas
INSERT INTO especialidad_odontologica (nombre, descripcion) VALUES 
('Odontología General', 'Atención dental integral y preventiva'),
('Ortodoncia', 'Corrección de malposiciones dentales y maxilares'),
('Endodoncia', 'Tratamiento de conductos radiculares'),
('Periodoncia', 'Tratamiento de enfermedades de las encías'),
('Cirugía Oral', 'Procedimientos quirúrgicos en la cavidad oral'),
('Odontopediatría', 'Odontología especializada en niños'),
('Prostodoncia', 'Rehabilitación con prótesis dentales'),
('Implantología', 'Colocación y mantenimiento de implantes dentales');

-- Tratamientos odontológicos
INSERT INTO tratamiento_odontologico (nombre, descripcion, precio, duracion_estimada, especialidad_id) VALUES 
('Limpieza Dental', 'Profilaxis y eliminación de placa bacteriana', 150.00, 45, 1),
('Consulta General', 'Evaluación y diagnóstico dental', 75.00, 30, 1),
('Resina Dental', 'Restauración con composite', 200.00, 60, 1),
('Extracción Simple', 'Extracción de pieza dental', 100.00, 30, 1),
('Brackets Metálicos', 'Ortodoncia con brackets tradicionales', 3500.00, 90, 2),
('Brackets Estéticos', 'Ortodoncia con brackets cerámicos', 4500.00, 90, 2),
('Tratamiento de Conducto', 'Endodoncia completa', 800.00, 120, 3),
('Limpieza Profunda', 'Raspado y alisado radicular', 300.00, 90, 4),
('Extracción Quirúrgica', 'Cirugía para extracción compleja', 400.00, 60, 5),
('Limpieza Pediátrica', 'Profilaxis especializada para niños', 120.00, 30, 6),
('Corona Dental', 'Prótesis fija unitaria', 1200.00, 90, 7),
('Implante Dental', 'Colocación de implante titanio', 2500.00, 120, 8);

-- Usuarios del sistema (contraseña: 123456 - hash SHA-256)
INSERT INTO usuario (username, password, nombre_completo, email, rol, activo, fecha_creacion) VALUES 
('admin', 'sfcio7Aa7Yb2TX1+gqHhGajBCZNSR8EMZXk6g7GX+z4fQ8pNa4Fn9dDr4ptNkGai', 'Administrador del Sistema', 'admin@clinica.com', 'ADMINISTRADOR', true, NOW()),
('dr.martinez', 'sfcio7Aa7Yb2TX1+gqHhGajBCZNSR8EMZXk6g7GX+z4fQ8pNa4Fn9dDr4ptNkGai', 'Dr. Carlos Martínez', 'carlos.martinez@clinica.com', 'ODONTOLOGO', true, NOW()),
('dra.lopez', 'sfcio7Aa7Yb2TX1+gqHhGajBCZNSR8EMZXk6g7GX+z4fQ8pNa4Fn9dDr4ptNkGai', 'Dra. María López', 'maria.lopez@clinica.com', 'ODONTOLOGO', true, NOW()),
('recepcion1', 'sfcio7Aa7Yb2TX1+gqHhGajBCZNSR8EMZXk6g7GX+z4fQ8pNa4Fn9dDr4ptNkGai', 'Ana García', 'ana.garcia@clinica.com', 'RECEPCIONISTA', true, NOW());

-- Pacientes de prueba
INSERT INTO paciente (nombres, apellidos, dpi, telefono, email, direccion, fecha_nacimiento, genero, estado_civil, ocupacion, contacto_emergencia, telefono_emergencia, alergias, medicamentos_actuales, historial_medico, activo, fecha_creacion) VALUES 
('Juan Carlos', 'Pérez González', '1234567890101', '5551-2345', 'juan.perez@email.com', 'Zona 10, Ciudad de Guatemala', '1985-03-15', 'MASCULINO', 'CASADO', 'Ingeniero', 'María Pérez', '5551-2346', 'Penicilina', 'Ninguno', 'Sin antecedentes relevantes', true, NOW()),
('Javier', 'Estrada', '1234567890102', '5551-3456', 'javier.estrada@email.com', 'Zona 14, Ciudad de Guatemala', '1990-07-22', 'MASCULINO', 'SOLTERO', 'Desarrollador', 'Carmen Estrada', '5551-3457', 'Ninguna conocida', 'Vitaminas', 'Historial dental regular', true, NOW()),
('María Elena', 'Rodríguez Morales', '1234567890103', '5551-4567', 'maria.rodriguez@email.com', 'Zona 15, Ciudad de Guatemala', '1978-11-08', 'FEMENINO', 'CASADA', 'Doctora', 'Pedro Rodríguez', '5551-4568', 'Látex', 'Anticonceptivos', 'Hipertensión controlada', true, NOW()),
('Carlos Eduardo', 'Mendoza Silva', '1234567890104', '5551-5678', 'carlos.mendoza@email.com', 'Zona 12, Ciudad de Guatemala', '1992-01-30', 'MASCULINO', 'SOLTERO', 'Abogado', 'Ana Mendoza', '5551-5679', 'Ninguna', 'Ninguno', 'Sin antecedentes', true, NOW()),
('Ana Sofía', 'Herrera López', '1234567890105', '5551-6789', 'ana.herrera@email.com', 'Zona 13, Ciudad de Guatemala', '1988-09-12', 'FEMENINO', 'SOLTERA', 'Arquitecta', 'Luis Herrera', '5551-6790', 'Aspirina', 'Suplementos', 'Alergia a medicamentos', true, NOW());

-- Odontólogos
INSERT INTO odontologo (usuario_id, nombres, apellidos, dpi, telefono, email, numero_colegiado, fecha_colegiacion, activo, fecha_creacion) VALUES 
(2, 'Carlos', 'Martínez', '9876543210101', '5552-1234', 'carlos.martinez@clinica.com', 'COG-001', '2015-06-15', true, NOW()),
(3, 'María', 'López', '9876543210102', '5552-2345', 'maria.lopez@clinica.com', 'COG-002', '2018-03-20', true, NOW());

-- Especialidades de odontólogos
INSERT INTO odontologo_especialidad (odontologo_id, especialidad_id, fecha_certificacion) VALUES 
(1, 1, '2015-06-15'), -- Dr. Martínez - Odontología General
(1, 3, '2017-08-10'), -- Dr. Martínez - Endodoncia
(2, 1, '2018-03-20'), -- Dra. López - Odontología General
(2, 2, '2020-01-15'); -- Dra. López - Ortodoncia

-- Citas de ejemplo
INSERT INTO cita (paciente_id, odontologo_id, tratamiento_id, fecha_hora, duracion_minutos, estado, motivo_consulta, observaciones, precio_acordado, fecha_creacion, creado_por) VALUES 
(1, 1, 1, '2024-11-15 09:00:00', 45, 'PROGRAMADA', 'Limpieza dental de rutina', 'Paciente con buena higiene oral', 150.00, NOW(), 4),
(2, 2, 5, '2024-11-15 10:30:00', 90, 'CONFIRMADA', 'Consulta para ortodoncia', 'Evaluación inicial para brackets', 3500.00, NOW(), 4),
(3, 1, 7, '2024-11-16 14:00:00', 120, 'PROGRAMADA', 'Dolor en muela', 'Posible tratamiento de conducto', 800.00, NOW(), 4),
(4, 2, 2, '2024-11-17 08:30:00', 30, 'PROGRAMADA', 'Consulta general', 'Primera visita del paciente', 75.00, NOW(), 4),
(5, 1, 3, '2024-11-18 11:00:00', 60, 'PROGRAMADA', 'Caries en premolar', 'Restauración con resina', 200.00, NOW(), 4);

-- Facturas de ejemplo
INSERT INTO factura (numero_factura, paciente_id, cita_id, fecha_emision, fecha_vencimiento, subtotal, descuento, impuestos, total, estado, observaciones, fecha_creacion, creado_por) VALUES 
('FAC-001', 1, 1, '2024-11-01', '2024-11-30', 150.00, 0.00, 18.00, 168.00, 'PAGADA', 'Limpieza dental completada', NOW(), 4),
('FAC-002', 2, 2, '2024-11-02', '2024-12-02', 3500.00, 200.00, 396.00, 3696.00, 'PENDIENTE', 'Tratamiento de ortodoncia', NOW(), 4),
('FAC-003', 3, 3, '2024-11-03', '2024-12-03', 800.00, 0.00, 96.00, 896.00, 'PENDIENTE', 'Endodoncia programada', NOW(), 4);

-- Pagos de facturas
INSERT INTO pago_factura (factura_id, fecha_pago, monto, metodo_pago, referencia, observaciones, fecha_creacion, creado_por) VALUES 
(1, '2024-11-01', 168.00, 'EFECTIVO', 'PAGO-001', 'Pago completo en efectivo', NOW(), 4);

-- Archivos clínicos de ejemplo
INSERT INTO archivo_clinico (paciente_id, cita_id, nombre_archivo, tipo_archivo, tamaño_archivo, ruta_archivo, descripcion, categoria, activo, fecha_creacion, creado_por) VALUES 
(1, 1, 'radiografia_panoramica_juan_perez.jpg', 'image/jpeg', 2048576, '/archivos/paciente_1/', 'Radiografía panorámica inicial', 'RADIOGRAFIA', true, NOW(), 2),
(2, 2, 'fotos_intraorales_javier_estrada.pdf', 'application/pdf', 1536000, '/archivos/paciente_2/', 'Fotografías intraorales para ortodoncia', 'FOTOGRAFIA', true, NOW(), 3),
(3, 3, 'historia_clinica_maria_rodriguez.pdf', 'application/pdf', 512000, '/archivos/paciente_3/', 'Historia clínica completa', 'HISTORIA_CLINICA', true, NOW(), 2);

-- Notificaciones del sistema
INSERT INTO notificaciones (titulo, mensaje, tipo, prioridad, usuario_destinatario, leida, fecha_creacion) VALUES 
('Sistema Inicializado', 'El sistema ha sido configurado correctamente con datos de prueba.', 'SISTEMA', 'ALTA', NULL, false, NOW()),
('Bienvenido al Sistema', 'Bienvenido al Sistema de Gestión Clínica Odontológica. Contraseña para todos los usuarios: 123456', 'SISTEMA', 'MEDIA', 'admin', false, NOW()),
('Citas Pendientes', 'Tienes 3 citas pendientes de confirmación para esta semana.', 'CITA', 'MEDIA', 'recepcion1', false, NOW()),
('Facturas Pendientes', 'Hay 2 facturas con saldo pendiente que requieren seguimiento.', 'FACTURA', 'ALTA', 'admin', false, NOW()),
('Recordatorio de Cita', 'Recordatorio: Cita con Juan Carlos Pérez mañana a las 9:00 AM', 'RECORDATORIO', 'MEDIA', 'dr.martinez', false, NOW());

-- =====================================================
-- ÍNDICES PARA OPTIMIZACIÓN
-- =====================================================

CREATE INDEX idx_usuario_username ON usuario(username);
CREATE INDEX idx_usuario_email ON usuario(email);
CREATE INDEX idx_paciente_dpi ON paciente(dpi);
CREATE INDEX idx_paciente_nombres ON paciente(nombres, apellidos);
CREATE INDEX idx_cita_fecha ON cita(fecha_hora);
CREATE INDEX idx_cita_paciente ON cita(paciente_id);
CREATE INDEX idx_cita_odontologo ON cita(odontologo_id);
CREATE INDEX idx_factura_numero ON factura(numero_factura);
CREATE INDEX idx_factura_paciente ON factura(paciente_id);
CREATE INDEX idx_factura_estado ON factura(estado);
CREATE INDEX idx_notificaciones_usuario ON notificaciones(usuario_destinatario);
CREATE INDEX idx_notificaciones_leida ON notificaciones(leida);

-- =====================================================
-- COMENTARIOS FINALES
-- =====================================================

-- Este script crea una base de datos completa para el sistema de gestión clínica odontológica
-- Incluye todas las tablas necesarias con datos de prueba
-- Usuarios disponibles (contraseña: 123456):
-- - admin (Administrador)
-- - dr.martinez (Odontólogo)  
-- - dra.lopez (Odontóloga)
-- - recepcion1 (Recepcionista)