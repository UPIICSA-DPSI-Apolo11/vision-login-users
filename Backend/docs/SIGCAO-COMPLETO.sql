-- ======================================================
-- SIGCAO - SISTEMA INTEGRAL DE GESTIÓN CLÍNICA Y ADMINISTRATIVA
-- VERSIÓN DEFINITIVA - 20 TABLAS (SIN LIMBO, SIN PROCEDIMIENTOS)
-- Fecha: 2026-05-20
-- ======================================================

-- Crear base de datos limpia
DROP DATABASE IF EXISTS SIGCAO;
CREATE DATABASE SIGCAO 
CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE SIGCAO;

-- ======================================================
-- MÓDULO 1: TABLAS DE CATÁLOGO
-- ======================================================

CREATE TABLE Cat_Estatus (
  ID_Estatus INT PRIMARY KEY AUTO_INCREMENT,
  Nombre VARCHAR(50) NOT NULL,
  Modulo VARCHAR(50) COMMENT 'Sujetos|Sucursales|Productos|Ventas|Ordenes',
  Creado_Por VARCHAR(100),
  Fecha_Creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  Modificado_Por VARCHAR(100),
  Fecha_Modificacion TIMESTAMP NULL
);

CREATE TABLE Cat_Roles (
  ID_Rol INT PRIMARY KEY AUTO_INCREMENT,
  Nombre_Rol VARCHAR(50) NOT NULL UNIQUE,
  Descripcion TEXT,
  Creado_Por VARCHAR(100),
  Fecha_Creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  Modificado_Por VARCHAR(100),
  Fecha_Modificacion TIMESTAMP NULL
);

CREATE TABLE Cat_Sucursales (
  ID_Sucursal INT PRIMARY KEY AUTO_INCREMENT,
  Nombre_Sucursal VARCHAR(100) NOT NULL,
  Direccion TEXT,
  Telefono VARCHAR(20),
  ID_Estatus INT,
  Creado_Por VARCHAR(100),
  Fecha_Creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  Modificado_Por VARCHAR(100),
  Fecha_Modificacion TIMESTAMP NULL,
  FOREIGN KEY (ID_Estatus) REFERENCES Cat_Estatus(ID_Estatus)
);

-- ======================================================
-- MÓDULO 2: IDENTIDAD Y PERFIL
-- ======================================================

CREATE TABLE Sujeto (
  ID_Sujeto INT PRIMARY KEY AUTO_INCREMENT,
  Nombre VARCHAR(100) NOT NULL,
  Apellido_Paterno VARCHAR(100) NOT NULL,
  Apellido_Materno VARCHAR(100),
  CURP VARCHAR(18) UNIQUE,
  Fecha_Nacimiento DATE,
  Genero CHAR(1) COMMENT 'M, F, X',
  ID_Estatus INT,
  Creado_Por VARCHAR(100),
  Fecha_Creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  Modificado_Por VARCHAR(100),
  Fecha_Modificacion TIMESTAMP NULL,
  FOREIGN KEY (ID_Estatus) REFERENCES Cat_Estatus(ID_Estatus)
);

CREATE TABLE Perfil_Laboral (
  ID_Perfil INT PRIMARY KEY AUTO_INCREMENT,
  ID_Sujeto INT UNIQUE,
  Matricula VARCHAR(20) UNIQUE,
  ID_Rol INT,
  ID_Sucursal INT,
  Fecha_Ingreso DATE,
  Creado_Por VARCHAR(100),
  Fecha_Creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  Modificado_Por VARCHAR(100),
  Fecha_Modificacion TIMESTAMP NULL,
  FOREIGN KEY (ID_Sujeto) REFERENCES Sujeto(ID_Sujeto),
  FOREIGN KEY (ID_Rol) REFERENCES Cat_Roles(ID_Rol),
  FOREIGN KEY (ID_Sucursal) REFERENCES Cat_Sucursales(ID_Sucursal)
);

-- ======================================================
-- MÓDULO 3: AUTENTICACIÓN Y CONTACTO
-- ======================================================

CREATE TABLE Credenciales (
  ID_Credencial INT PRIMARY KEY AUTO_INCREMENT,
  ID_Sujeto INT UNIQUE,
  Username VARCHAR(50) NOT NULL UNIQUE,
  Password_Hash TEXT NOT NULL,
  Salt VARCHAR(100) NOT NULL,
  Creado_Por VARCHAR(100),
  Fecha_Creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  Modificado_Por VARCHAR(100),
  Fecha_Modificacion TIMESTAMP NULL,
  FOREIGN KEY (ID_Sujeto) REFERENCES Sujeto(ID_Sujeto)
);

CREATE TABLE Contacto (
  ID_Contacto INT PRIMARY KEY AUTO_INCREMENT,
  ID_Sujeto INT,
  Correo VARCHAR(150),
  Telefono_Celular VARCHAR(20),
  Creado_Por VARCHAR(100),
  Fecha_Creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  Modificado_Por VARCHAR(100),
  Fecha_Modificacion TIMESTAMP NULL,
  FOREIGN KEY (ID_Sujeto) REFERENCES Sujeto(ID_Sujeto)
);

-- ======================================================
-- MÓDULO 4: ESTADO Y ASIGNACIONES
-- ======================================================

CREATE TABLE Estado_Usuario (
  ID_Estado_Usuario INT PRIMARY KEY AUTO_INCREMENT,
  ID_Sujeto INT NOT NULL,
  Estado VARCHAR(20) NOT NULL DEFAULT 'DISPONIBLE',
  Fecha_Actualizacion DATETIME DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (ID_Sujeto) REFERENCES Sujeto(ID_Sujeto)
);

CREATE TABLE Asignacion_Paciente (
  ID_Asignacion INT PRIMARY KEY AUTO_INCREMENT,
  ID_Paciente INT NOT NULL,
  ID_Optometrista INT NOT NULL,
  Estado_Asignacion VARCHAR(20) DEFAULT 'ACTIVA',
  Fecha_Asignacion DATETIME DEFAULT CURRENT_TIMESTAMP,
  Fecha_Fin DATETIME,
  Creado_Por VARCHAR(100),
  Fecha_Creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (ID_Paciente) REFERENCES Sujeto(ID_Sujeto),
  FOREIGN KEY (ID_Optometrista) REFERENCES Sujeto(ID_Sujeto)
);

-- ======================================================
-- MÓDULO 5: EXÁMENES CLÍNICOS
-- ======================================================

CREATE TABLE Examen (
  IDExamen INT PRIMARY KEY AUTO_INCREMENT,
  ID_Sujeto INT NOT NULL,
  ID_Usuario_Captura INT NOT NULL,
  ID_Sucursal INT NOT NULL,
  ID_Asignacion INT,
  Tipo_Examen VARCHAR(50),
  Fecha DATETIME NOT NULL,
  Resultados JSON NOT NULL,
<<<<<<< HEAD
=======
  Especificaciones_Lentes JSON COMMENT 'Datos técnicos requeridos para fabricación de lentes',
>>>>>>> 3eafcf0db3daa6b54f5d948aac2322cbe378e2ee
  Creado_Por VARCHAR(100),
  Fecha_Creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  Modificado_Por VARCHAR(100),
  Fecha_Modificacion TIMESTAMP NULL,
  FOREIGN KEY (ID_Sujeto) REFERENCES Sujeto(ID_Sujeto),
  FOREIGN KEY (ID_Usuario_Captura) REFERENCES Sujeto(ID_Sujeto),
  FOREIGN KEY (ID_Sucursal) REFERENCES Cat_Sucursales(ID_Sucursal),
  FOREIGN KEY (ID_Asignacion) REFERENCES Asignacion_Paciente(ID_Asignacion)
);

<<<<<<< HEAD
-- ======================================================
-- MÓDULO 6: SOLICITUD DE FABRICACIÓN
-- ======================================================

CREATE TABLE Solicitud_Fabricacion (
  ID_Solicitud INT PRIMARY KEY AUTO_INCREMENT,
  ID_Examen INT NOT NULL,
  ID_Asignacion INT NOT NULL,
  ID_Optometrista INT NOT NULL,
  Estado_Solicitud VARCHAR(20) DEFAULT 'PENDIENTE',
  Especificaciones JSON NOT NULL,
  Comentarios TEXT,
  Creado_Por VARCHAR(100),
  Fecha_Creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  Modificado_Por VARCHAR(100),
  Fecha_Modificacion TIMESTAMP NULL,
  FOREIGN KEY (ID_Examen) REFERENCES Examen(IDExamen),
  FOREIGN KEY (ID_Asignacion) REFERENCES Asignacion_Paciente(ID_Asignacion),
  FOREIGN KEY (ID_Optometrista) REFERENCES Sujeto(ID_Sujeto)
);
=======

>>>>>>> 3eafcf0db3daa6b54f5d948aac2322cbe378e2ee

-- ======================================================
-- MÓDULO 7: INVENTARIO Y PRODUCTOS
-- ======================================================

CREATE TABLE Cat_Productos (
  ID_Producto INT PRIMARY KEY AUTO_INCREMENT,
  Codigo_Folio VARCHAR(50) NOT NULL UNIQUE,
  Nombre_Modelo VARCHAR(100) NOT NULL,
  Marca VARCHAR(50),
  Categoria VARCHAR(50),
  Precio_Costo DECIMAL(10,2),
  Precio_Venta DECIMAL(10,2) NOT NULL,
  Descripcion TEXT,
  ID_Estatus INT,
  Creado_Por VARCHAR(100),
  Fecha_Creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  Modificado_Por VARCHAR(100),
  Fecha_Modificacion TIMESTAMP NULL,
  FOREIGN KEY (ID_Estatus) REFERENCES Cat_Estatus(ID_Estatus)
);

CREATE TABLE Inventario (
  ID_Inventario INT PRIMARY KEY AUTO_INCREMENT,
  ID_Producto INT NOT NULL,
  Stock_Actual INT DEFAULT 0,
  Stock_Minimo INT DEFAULT 0,
  Ubicacion VARCHAR(100),
  ID_Estatus INT,
  Creado_Por VARCHAR(100),
  Fecha_Creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  Modificado_Por VARCHAR(100),
  Fecha_Modificacion TIMESTAMP NULL,
  FOREIGN KEY (ID_Producto) REFERENCES Cat_Productos(ID_Producto),
  FOREIGN KEY (ID_Estatus) REFERENCES Cat_Estatus(ID_Estatus)
);

CREATE TABLE Movimientos_Inventario (
  ID_Movimiento INT PRIMARY KEY AUTO_INCREMENT,
  ID_Inventario INT NOT NULL,
  ID_Sujeto INT NOT NULL,
  Tipo_Movimiento VARCHAR(20) NOT NULL,
  Cantidad INT NOT NULL,
  Motivo TEXT,
  Referencia_Externa VARCHAR(50),
  Fecha_Movimiento TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (ID_Inventario) REFERENCES Inventario(ID_Inventario),
  FOREIGN KEY (ID_Sujeto) REFERENCES Sujeto(ID_Sujeto)
);

-- ======================================================
-- MÓDULO 8: VENTAS
-- ======================================================

CREATE TABLE Venta_Encabezado (
  ID_Venta INT PRIMARY KEY AUTO_INCREMENT,
  ID_Sujeto_Paciente INT NOT NULL,
  ID_Sujeto_Asesor INT NOT NULL,
  ID_Asignacion INT,
  Total_Venta DECIMAL(10,2) NOT NULL,
  Monto_Pagado DECIMAL(10,2) DEFAULT 0,
  Saldo_Pendiente DECIMAL(10,2),
  Estado_Pago VARCHAR(20) DEFAULT 'ANTICIPO',
  Creado_Por VARCHAR(100),
  Fecha_Creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (ID_Sujeto_Paciente) REFERENCES Sujeto(ID_Sujeto),
  FOREIGN KEY (ID_Sujeto_Asesor) REFERENCES Sujeto(ID_Sujeto),
  FOREIGN KEY (ID_Asignacion) REFERENCES Asignacion_Paciente(ID_Asignacion)
);

CREATE TABLE Venta_Detalle (
  ID_VentaDetalle INT PRIMARY KEY AUTO_INCREMENT,
  ID_Venta INT NOT NULL,
  ID_Producto INT NOT NULL,
  Cantidad INT NOT NULL,
  Precio_Unitario DECIMAL(10,2) NOT NULL,
  Subtotal DECIMAL(10,2) NOT NULL,
  FOREIGN KEY (ID_Venta) REFERENCES Venta_Encabezado(ID_Venta) ON DELETE CASCADE,
  FOREIGN KEY (ID_Producto) REFERENCES Cat_Productos(ID_Producto)
);

CREATE TABLE Pago_Transaccion (
  ID_Pago INT PRIMARY KEY AUTO_INCREMENT,
  ID_Venta INT NOT NULL,
  Metodo_Pago VARCHAR(20) NOT NULL,
  Monto DECIMAL(10,2) NOT NULL,
  Referencia_Voucher VARCHAR(100),
  Fecha_Transaccion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (ID_Venta) REFERENCES Venta_Encabezado(ID_Venta) ON DELETE CASCADE
);

-- ======================================================
-- MÓDULO 9: ÓRDENES DE TALLER
-- ======================================================

CREATE TABLE Orden_Trabajo (
  ID_Orden INT PRIMARY KEY AUTO_INCREMENT,
  ID_Venta INT NOT NULL,
  ID_Examen INT NOT NULL,
  ID_Tecnico INT,
  Estado_Taller VARCHAR(20) DEFAULT 'PENDIENTE',
  Prioridad INT DEFAULT 1,
  Fecha_Inicio DATETIME,
  Fecha_Termino DATETIME,
  Fecha_Entrega DATETIME,
  Comentarios TEXT,
  Creado_Por VARCHAR(100),
  Fecha_Creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (ID_Venta) REFERENCES Venta_Encabezado(ID_Venta),
  FOREIGN KEY (ID_Examen) REFERENCES Examen(IDExamen),
  FOREIGN KEY (ID_Tecnico) REFERENCES Sujeto(ID_Sujeto)
);

-- ======================================================
-- MÓDULO 10: AUDITORÍA Y LOGS
-- ======================================================

CREATE TABLE Log_Auditoria (
  ID_Log INT PRIMARY KEY AUTO_INCREMENT,
  ID_Sujeto INT,
  Tabla_Afectada VARCHAR(50),
  Registro_ID INT,
  Accion VARCHAR(20),
  Datos_Antiguos JSON,
  Datos_Nuevos JSON,
  IP_Origen VARCHAR(45),
  Fecha TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (ID_Sujeto) REFERENCES Sujeto(ID_Sujeto)
);

-- ======================================================
-- ÍNDICES PARA RENDIMIENTO
-- ======================================================

CREATE INDEX idx_sujeto_nombre ON Sujeto(Nombre, Apellido_Paterno);
CREATE INDEX idx_cred_username ON Credenciales(Username);
CREATE INDEX idx_asignacion_paciente ON Asignacion_Paciente(ID_Paciente, Estado_Asignacion);
CREATE INDEX idx_examen_fecha ON Examen(Fecha);
CREATE INDEX idx_venta_estado ON Venta_Encabezado(Estado_Pago);
CREATE INDEX idx_orden_estado ON Orden_Trabajo(Estado_Taller, Prioridad);
CREATE INDEX idx_log_fecha ON Log_Auditoria(Fecha);
CREATE INDEX idx_estado_usuario ON Estado_Usuario(ID_Sujeto, Estado);

-- ======================================================
-- SCRIPT COMPLETADO
<<<<<<< HEAD
-- Total: 20 Tablas
-- Sin procedimientos, eventos ni tabla Lista_Espera
-- Estructura lista para SIGCAO
-- ======================================================
=======
-- Total: 19 Tablas
-- Sin procedimientos, eventos ni tabla Lista_Espera
-- Estructura lista para SIGCAO
-- CAMBIOS: Eliminada Solicitud_Fabricacion, Especificaciones_Lentes agregada a Examen
-- ======================================================
-- ÍNDICES ADICIONALES
-- CREATE INDEX idx_examen_especificaciones ON Examen(ID_Asignacion);
>>>>>>> 3eafcf0db3daa6b54f5d948aac2322cbe378e2ee
