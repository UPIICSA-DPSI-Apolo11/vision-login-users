-- =============================================================================
-- SIGCAO — Usuarios demo (1 por rol) alineados con el backend (RolCorrespondencia)
-- Ejecutar en la base SIGCAO DESPUÉS del script maestro de tablas.
-- Contraseña en texto plano (solo desarrollo): Sigcao2026
-- Si ya existían los Username, omite o borra solo esas filas y vuelve a ejecutar.
--
-- === CÓMO PROBAR LOGIN (misma contraseña para todos) =========================
-- Contraseña:  Sigcao2026
-- En pantalla (SIGCAO / Login) elige el ROL de la columna "Rol en el formulario".
-- POST /api/v1/auth/login  JSON: { "username", "password", "role" }
--
-- | Usuario (Username)   | Rol en el formulario | Dashboard aproximado   |
-- |----------------------|----------------------|-------------------------|
-- | admin.a1             | adminA1              | Admin A1                |
-- | admin.a2             | adminA2              | Admin A2                |
-- | optometrista.demo    | optometrista         | Optometrista            |
-- | asesor.ventas        | asesorVentas         | Asesor de ventas        |
-- | tecnico.taller       | tecnicoBiselado      | Técnico biselado        |
-- =============================================================================

SET NAMES utf8mb4;

-- Catálogo mínimo: estatus ACTIVO (sujetos)
INSERT INTO Cat_Estatus (Nombre, Modulo, Creado_Por)
SELECT 'ACTIVO', 'Sujetos', 'seed'
FROM (SELECT 1) AS _
WHERE NOT EXISTS (SELECT 1 FROM Cat_Estatus WHERE Nombre = 'ACTIVO' LIMIT 1);

SET @id_estatus_activo = (SELECT ID_Estatus FROM Cat_Estatus WHERE Nombre = 'ACTIVO' ORDER BY ID_Estatus DESC LIMIT 1);

-- Roles (nombres exactos que reconoce el backend Java)
INSERT IGNORE INTO Cat_Roles (Nombre_Rol, Descripcion, Creado_Por) VALUES
('ADMIN_A1', 'Administrador A1 (demo)', 'seed'),
('ADMIN_A2', 'Administrador A2 (demo)', 'seed'),
('OPTOMETRISTA', 'Optometrista (demo)', 'seed'),
('ASESOR_VENTAS', 'Asesor de ventas (demo)', 'seed'),
('TECNICO_TALLER', 'Técnico de taller / biselado (demo)', 'seed');

SET @rol_a1 = (SELECT ID_Rol FROM Cat_Roles WHERE Nombre_Rol = 'ADMIN_A1' LIMIT 1);
SET @rol_a2 = (SELECT ID_Rol FROM Cat_Roles WHERE Nombre_Rol = 'ADMIN_A2' LIMIT 1);
SET @rol_opt = (SELECT ID_Rol FROM Cat_Roles WHERE Nombre_Rol = 'OPTOMETRISTA' LIMIT 1);
SET @rol_ase = (SELECT ID_Rol FROM Cat_Roles WHERE Nombre_Rol = 'ASESOR_VENTAS' LIMIT 1);
SET @rol_tec = (SELECT ID_Rol FROM Cat_Roles WHERE Nombre_Rol = 'TECNICO_TALLER' LIMIT 1);

-- Sucursal (FK a Cat_Estatus)
INSERT INTO Cat_Sucursales (Nombre_Sucursal, ID_Estatus, Creado_Por)
SELECT 'Matriz Central', @id_estatus_activo, 'seed'
FROM (SELECT 1) AS _
WHERE NOT EXISTS (SELECT 1 FROM Cat_Sucursales WHERE Nombre_Sucursal = 'Matriz Central' LIMIT 1);

SET @id_sucursal = (SELECT ID_Sucursal FROM Cat_Sucursales WHERE Nombre_Sucursal = 'Matriz Central' ORDER BY ID_Sucursal DESC LIMIT 1);

-- =============================================================================
-- Función auxiliar en línea: por cada usuario (sujeto → perfil → credencial)
-- =============================================================================

-- ---------- admin.a1 (ADMIN_A1) ----------
INSERT INTO Sujeto (Nombre, Apellido_Paterno, Apellido_Materno, ID_Estatus, Creado_Por)
SELECT 'Ana', 'García', 'López', @id_estatus_activo, 'seed'
FROM (SELECT 1) AS _
WHERE NOT EXISTS (SELECT 1 FROM Credenciales WHERE Username = 'admin.a1' LIMIT 1);

SET @sid = COALESCE(
  (SELECT c.ID_Sujeto FROM Credenciales c WHERE c.Username = 'admin.a1' LIMIT 1),
  (SELECT s.ID_Sujeto FROM Sujeto s WHERE s.Nombre = 'Ana' AND s.Apellido_Paterno = 'García' ORDER BY s.ID_Sujeto DESC LIMIT 1)
);

INSERT INTO Perfil_Laboral (ID_Sujeto, Matricula, ID_Rol, ID_Sucursal, Fecha_Ingreso, Creado_Por)
SELECT @sid, CONCAT('MAT-DEMO-', @sid), @rol_a1, @id_sucursal, CURDATE(), 'seed'
FROM (SELECT 1) AS _
WHERE @sid IS NOT NULL AND NOT EXISTS (SELECT 1 FROM Perfil_Laboral WHERE ID_Sujeto = @sid LIMIT 1);

INSERT INTO Credenciales (ID_Sujeto, Username, Password_Hash, Salt, Creado_Por)
SELECT @sid, 'admin.a1', 'Sigcao2026', 'n/a', 'seed'
FROM (SELECT 1) AS _
WHERE @sid IS NOT NULL AND NOT EXISTS (SELECT 1 FROM Credenciales WHERE Username = 'admin.a1' LIMIT 1);

-- ---------- admin.a2 (ADMIN_A2) ----------
INSERT INTO Sujeto (Nombre, Apellido_Paterno, Apellido_Materno, ID_Estatus, Creado_Por)
SELECT 'Bruno', 'Hernández', 'Ruiz', @id_estatus_activo, 'seed'
FROM (SELECT 1) AS _
WHERE NOT EXISTS (SELECT 1 FROM Credenciales WHERE Username = 'admin.a2' LIMIT 1);

SET @sid = COALESCE(
  (SELECT c.ID_Sujeto FROM Credenciales c WHERE c.Username = 'admin.a2' LIMIT 1),
  (SELECT s.ID_Sujeto FROM Sujeto s WHERE s.Nombre = 'Bruno' AND s.Apellido_Paterno = 'Hernández' ORDER BY s.ID_Sujeto DESC LIMIT 1)
);

INSERT INTO Perfil_Laboral (ID_Sujeto, Matricula, ID_Rol, ID_Sucursal, Fecha_Ingreso, Creado_Por)
SELECT @sid, CONCAT('MAT-DEMO-', @sid), @rol_a2, @id_sucursal, CURDATE(), 'seed'
FROM (SELECT 1) AS _
WHERE @sid IS NOT NULL AND NOT EXISTS (SELECT 1 FROM Perfil_Laboral WHERE ID_Sujeto = @sid LIMIT 1);

INSERT INTO Credenciales (ID_Sujeto, Username, Password_Hash, Salt, Creado_Por)
SELECT @sid, 'admin.a2', 'Sigcao2026', 'n/a', 'seed'
FROM (SELECT 1) AS _
WHERE @sid IS NOT NULL AND NOT EXISTS (SELECT 1 FROM Credenciales WHERE Username = 'admin.a2' LIMIT 1);

-- ---------- optometrista.demo (OPTOMETRISTA) ----------
INSERT INTO Sujeto (Nombre, Apellido_Paterno, Apellido_Materno, ID_Estatus, Creado_Por)
SELECT 'Carmen', 'López', 'Pérez', @id_estatus_activo, 'seed'
FROM (SELECT 1) AS _
WHERE NOT EXISTS (SELECT 1 FROM Credenciales WHERE Username = 'optometrista.demo' LIMIT 1);

SET @sid = COALESCE(
  (SELECT c.ID_Sujeto FROM Credenciales c WHERE c.Username = 'optometrista.demo' LIMIT 1),
  (SELECT s.ID_Sujeto FROM Sujeto s WHERE s.Nombre = 'Carmen' AND s.Apellido_Paterno = 'López' ORDER BY s.ID_Sujeto DESC LIMIT 1)
);

INSERT INTO Perfil_Laboral (ID_Sujeto, Matricula, ID_Rol, ID_Sucursal, Fecha_Ingreso, Creado_Por)
SELECT @sid, CONCAT('MAT-DEMO-', @sid), @rol_opt, @id_sucursal, CURDATE(), 'seed'
FROM (SELECT 1) AS _
WHERE @sid IS NOT NULL AND NOT EXISTS (SELECT 1 FROM Perfil_Laboral WHERE ID_Sujeto = @sid LIMIT 1);

INSERT INTO Credenciales (ID_Sujeto, Username, Password_Hash, Salt, Creado_Por)
SELECT @sid, 'optometrista.demo', 'Sigcao2026', 'n/a', 'seed'
FROM (SELECT 1) AS _
WHERE @sid IS NOT NULL AND NOT EXISTS (SELECT 1 FROM Credenciales WHERE Username = 'optometrista.demo' LIMIT 1);

-- ---------- asesor.ventas (ASESOR_VENTAS) ----------
INSERT INTO Sujeto (Nombre, Apellido_Paterno, Apellido_Materno, ID_Estatus, Creado_Por)
SELECT 'Diana', 'Morales', 'Soto', @id_estatus_activo, 'seed'
FROM (SELECT 1) AS _
WHERE NOT EXISTS (SELECT 1 FROM Credenciales WHERE Username = 'asesor.ventas' LIMIT 1);

SET @sid = COALESCE(
  (SELECT c.ID_Sujeto FROM Credenciales c WHERE c.Username = 'asesor.ventas' LIMIT 1),
  (SELECT s.ID_Sujeto FROM Sujeto s WHERE s.Nombre = 'Diana' AND s.Apellido_Paterno = 'Morales' ORDER BY s.ID_Sujeto DESC LIMIT 1)
);

INSERT INTO Perfil_Laboral (ID_Sujeto, Matricula, ID_Rol, ID_Sucursal, Fecha_Ingreso, Creado_Por)
SELECT @sid, CONCAT('MAT-DEMO-', @sid), @rol_ase, @id_sucursal, CURDATE(), 'seed'
FROM (SELECT 1) AS _
WHERE @sid IS NOT NULL AND NOT EXISTS (SELECT 1 FROM Perfil_Laboral WHERE ID_Sujeto = @sid LIMIT 1);

INSERT INTO Credenciales (ID_Sujeto, Username, Password_Hash, Salt, Creado_Por)
SELECT @sid, 'asesor.ventas', 'Sigcao2026', 'n/a', 'seed'
FROM (SELECT 1) AS _
WHERE @sid IS NOT NULL AND NOT EXISTS (SELECT 1 FROM Credenciales WHERE Username = 'asesor.ventas' LIMIT 1);

-- ---------- tecnico.taller (TECNICO_TALLER) ----------
INSERT INTO Sujeto (Nombre, Apellido_Paterno, Apellido_Materno, ID_Estatus, Creado_Por)
SELECT 'Ernesto', 'Núñez', 'Vega', @id_estatus_activo, 'seed'
FROM (SELECT 1) AS _
WHERE NOT EXISTS (SELECT 1 FROM Credenciales WHERE Username = 'tecnico.taller' LIMIT 1);

SET @sid = COALESCE(
  (SELECT c.ID_Sujeto FROM Credenciales c WHERE c.Username = 'tecnico.taller' LIMIT 1),
  (SELECT s.ID_Sujeto FROM Sujeto s WHERE s.Nombre = 'Ernesto' AND s.Apellido_Paterno = 'Núñez' ORDER BY s.ID_Sujeto DESC LIMIT 1)
);

INSERT INTO Perfil_Laboral (ID_Sujeto, Matricula, ID_Rol, ID_Sucursal, Fecha_Ingreso, Creado_Por)
SELECT @sid, CONCAT('MAT-DEMO-', @sid), @rol_tec, @id_sucursal, CURDATE(), 'seed'
FROM (SELECT 1) AS _
WHERE @sid IS NOT NULL AND NOT EXISTS (SELECT 1 FROM Perfil_Laboral WHERE ID_Sujeto = @sid LIMIT 1);

INSERT INTO Credenciales (ID_Sujeto, Username, Password_Hash, Salt, Creado_Por)
SELECT @sid, 'tecnico.taller', 'Sigcao2026', 'n/a', 'seed'
FROM (SELECT 1) AS _
WHERE @sid IS NOT NULL AND NOT EXISTS (SELECT 1 FROM Credenciales WHERE Username = 'tecnico.taller' LIMIT 1);

-- Verificación rápida
SELECT c.Username, cr.Nombre_Rol AS Rol_BD, s.Nombre, s.Apellido_Paterno
FROM Credenciales c
JOIN Sujeto s ON s.ID_Sujeto = c.ID_Sujeto
JOIN Perfil_Laboral pl ON pl.ID_Sujeto = s.ID_Sujeto
JOIN Cat_Roles cr ON cr.ID_Rol = pl.ID_Rol
WHERE c.Username IN ('admin.a1', 'admin.a2', 'optometrista.demo', 'asesor.ventas', 'tecnico.taller')
ORDER BY c.Username;
