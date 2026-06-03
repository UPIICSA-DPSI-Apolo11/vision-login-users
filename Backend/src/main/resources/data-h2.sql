-- Datos de prueba para H2 (solo en desarrollo)
-- Estos se ejecutan automáticamente cuando se usa el perfil H2

-- Insertar estatus
INSERT INTO Cat_Estatus (Nombre, Modulo) VALUES ('ACTIVO', 'Sujetos');
INSERT INTO Cat_Estatus (Nombre, Modulo) VALUES ('INACTIVO', 'Sujetos');

-- Insertar roles
INSERT INTO Cat_Roles (Nombre_Rol, Descripcion) VALUES ('OPTOMETRISTA', 'Profesional que realiza exámenes visuales');
INSERT INTO Cat_Roles (Nombre_Rol, Descripcion) VALUES ('ASESOR_VENTAS', 'Personal de ventas y asesoría');
INSERT INTO Cat_Roles (Nombre_Rol, Descripcion) VALUES ('TECNICO_BISELADO', 'Técnico de taller');
INSERT INTO Cat_Roles (Nombre_Rol, Descripcion) VALUES ('ADMIN', 'Administrador del sistema');

-- Insertar sucursal
INSERT INTO Cat_Sucursales (Nombre_Sucursal, Direccion, Telefono, ID_Estatus) VALUES 
('Sucursal Central', 'Calle Principal 123', '555-1234', 1);

-- Insertar sujetos (personas)
INSERT INTO Sujeto (Nombre, Apellido_Paterno, Apellido_Materno, CURP, Fecha_Nacimiento, Genero, ID_Estatus) VALUES
('Juan', 'Pérez', 'García', 'PEGJ800101HDFRRN09', '1980-01-01', 'M', 1);

INSERT INTO Sujeto (Nombre, Apellido_Paterno, Apellido_Materno, CURP, Fecha_Nacimiento, Genero, ID_Estatus) VALUES
('María', 'López', 'Rodríguez', 'LORMA850515MDFRRN04', '1985-05-15', 'F', 1);

INSERT INTO Sujeto (Nombre, Apellido_Paterno, Apellido_Materno, CURP, Fecha_Nacimiento, Genero, ID_Estatus) VALUES
('Carlos', 'González', 'Martínez', 'GOMC900320HDFRRN01', '1990-03-20', 'M', 1);

-- Insertar perfil laboral
INSERT INTO Perfil_Laboral (ID_Sujeto, Matricula, ID_Rol, ID_Sucursal, Fecha_Ingreso) VALUES 
(1, 'OPT-001', 1, 1, '2020-01-15');

INSERT INTO Perfil_Laboral (ID_Sujeto, Matricula, ID_Rol, ID_Sucursal, Fecha_Ingreso) VALUES 
(2, 'ASESOR-001', 2, 1, '2020-02-10');

INSERT INTO Perfil_Laboral (ID_Sujeto, Matricula, ID_Rol, ID_Sucursal, Fecha_Ingreso) VALUES 
(3, 'TECH-001', 3, 1, '2020-03-05');

-- Insertar credenciales
-- Password: Cambiar123 (debe ser hash en producción)
INSERT INTO Credenciales (ID_Sujeto, Username, Password_Hash, Salt) VALUES 
(1, 'optometrista.demo', 'Cambiar123', 'salt_demo');

INSERT INTO Credenciales (ID_Sujeto, Username, Password_Hash, Salt) VALUES 
(2, 'asesor.demo', 'Cambiar123', 'salt_demo');

INSERT INTO Credenciales (ID_Sujeto, Username, Password_Hash, Salt) VALUES 
(3, 'tecnico.demo', 'Cambiar123', 'salt_demo');

-- Insertar estado de usuarios
INSERT INTO Estado_Usuario (ID_Sujeto, Estado) VALUES (1, 'DISPONIBLE');
INSERT INTO Estado_Usuario (ID_Sujeto, Estado) VALUES (2, 'DISPONIBLE');
INSERT INTO Estado_Usuario (ID_Sujeto, Estado) VALUES (3, 'DISPONIBLE');

-- Insertar contacto
INSERT INTO Contacto (ID_Sujeto, Correo, Telefono_Celular) VALUES 
(1, 'juan.perez@test.com', '555-0001');

INSERT INTO Contacto (ID_Sujeto, Correo, Telefono_Celular) VALUES 
(2, 'maria.lopez@test.com', '555-0002');

INSERT INTO Contacto (ID_Sujeto, Correo, Telefono_Celular) VALUES 
(3, 'carlos.gonzalez@test.com', '555-0003');
