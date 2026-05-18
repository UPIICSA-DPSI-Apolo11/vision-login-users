-- ============================================================
-- SIGCAO — datos mínimos para probar login (desarrollo)
-- Ejecutar en la base SIGCAO tras crear el esquema.
-- Login Postman: POST /api/v1/auth/login
--   { "username": "optometrista.demo", "password": "Demo1234", "role": "optometrista" }
-- ============================================================

-- 1) Estatus ACTIVO (si no existe)
INSERT INTO Cat_Estatus (Nombre, Modulo, Creado_Por)
SELECT 'ACTIVO', 'Sujetos', 'seed'
FROM (SELECT 1) AS _
WHERE NOT EXISTS (SELECT 1 FROM Cat_Estatus WHERE Nombre = 'ACTIVO');

-- 2) Rol OPTOMETRISTA
INSERT INTO Cat_Roles (Nombre_Rol, Descripcion, Creado_Por)
SELECT 'OPTOMETRISTA', 'Rol demo', 'seed'
FROM (SELECT 1) AS _
WHERE NOT EXISTS (SELECT 1 FROM Cat_Roles WHERE Nombre_Rol = 'OPTOMETRISTA');

-- 3) Sucursal demo (requiere ID_Estatus válido)
INSERT INTO Cat_Sucursales (Nombre_Sucursal, ID_Estatus, Creado_Por)
SELECT 'Matriz Demo', (SELECT ID_Estatus FROM Cat_Estatus WHERE Nombre = 'ACTIVO' LIMIT 1), 'seed'
FROM (SELECT 1) AS _
WHERE NOT EXISTS (SELECT 1 FROM Cat_Sucursales WHERE Nombre_Sucursal = 'Matriz Demo');

-- 4) Sujeto demo
INSERT INTO Sujeto (Nombre, Apellido_Paterno, Apellido_Materno, ID_Estatus, Creado_Por)
SELECT 'María', 'López', 'Pérez', (SELECT ID_Estatus FROM Cat_Estatus WHERE Nombre = 'ACTIVO' LIMIT 1), 'seed'
FROM (SELECT 1) AS _
WHERE NOT EXISTS (SELECT 1 FROM Credenciales WHERE Username = 'optometrista.demo');

-- 5) Perfil laboral (usa último sujeto insertado si aún no hay credencial para el demo)
INSERT INTO Perfil_Laboral (ID_Sujeto, Matricula, ID_Rol, ID_Sucursal, Fecha_Ingreso, Creado_Por)
SELECT s.ID_Sujeto,
       CONCAT('MAT-', LPAD(s.ID_Sujeto, 5, '0')),
       (SELECT ID_Rol FROM Cat_Roles WHERE Nombre_Rol = 'OPTOMETRISTA' LIMIT 1),
       (SELECT ID_Sucursal FROM Cat_Sucursales WHERE Nombre_Sucursal = 'Matriz Demo' LIMIT 1),
       CURDATE(),
       'seed'
FROM Sujeto s
WHERE s.ID_Sujeto = (SELECT MAX(ID_Sujeto) FROM Sujeto)
  AND NOT EXISTS (SELECT 1 FROM Credenciales WHERE Username = 'optometrista.demo')
  AND NOT EXISTS (SELECT 1 FROM Perfil_Laboral pl WHERE pl.ID_Sujeto = s.ID_Sujeto);

-- 6) Credenciales (contraseña en texto plano para pruebas: Demo1234)
INSERT INTO Credenciales (ID_Sujeto, Username, Password_Hash, Salt, Creado_Por)
SELECT s.ID_Sujeto, 'optometrista.demo', 'Demo1234', 'n/a', 'seed'
FROM Sujeto s
WHERE s.ID_Sujeto = (SELECT MAX(ID_Sujeto) FROM Sujeto)
  AND NOT EXISTS (SELECT 1 FROM Credenciales WHERE Username = 'optometrista.demo');

-- Si ya existía un sujeto sin perfil para ese username, revisa manualmente Perfil_Laboral y Credenciales.
