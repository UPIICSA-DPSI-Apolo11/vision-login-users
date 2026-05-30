# Referencia: Tablas para Módulo LOGIN

## ✅ TABLAS PARA LOGIN (8 tablas esenciales)

Estas son las **ÚNICAS** tablas necesarias para el módulo de autenticación y gestión de usuarios:

### 1. **Cat_Estatus**
- Catálogo de estados disponibles
- Usado para: Estados de usuarios, sucursales, productos, etc.

### 2. **Cat_Roles**
- Catálogo de roles del sistema
- Usado para: Asignar roles a usuarios (Admin, Optometrista, Técnico, Asesor, etc.)

### 3. **Cat_Sucursales**
- Catálogo de sucursales
- Usado para: Asociar usuarios a sucursales específicas

### 4. **Sujeto** ⭐ PRINCIPAL
- Tabla principal de identidad
- Contiene: Nombre, Apellidos, CURP, Fecha Nacimiento, Género, Estatus

### 5. **Perfil_Laboral**
- Información laboral del usuario
- Contiene: Matrícula, Rol, Sucursal, Fecha Ingreso
- Relación: 1 Usuario = 1 Perfil Laboral

### 6. **Credenciales** ⭐ CRÍTICO
- Datos de autenticación
- Contiene: Username, Password_Hash, Salt
- Relación: 1 Usuario = 1 Credencial

### 7. **Contacto**
- Información de contacto
- Contiene: Email, Teléfono Celular

### 8. **Estado_Usuario**
- Estado actual del usuario (DISPONIBLE, OCUPADO, etc.)
- Usado para: Control de disponibilidad de optometristas

---

## ❌ TABLAS DEL OPTOMETRISTA (NO MODIFICAR)

Estas tablas están siendo usadas por el módulo de optometrista. **NO DEBEMOS TOCAR NI MODIFICAR**:

### Tablas de Clínica:
- **Asignacion_Paciente** - Asignación paciente-optometrista
- **Examen** - Registros de exámenes clínicos
- **Solicitud_Fabricacion** - Solicitudes de fabricación de lentes

### Tablas de Inventario:
- **Cat_Productos** - Catálogo de productos
- **Inventario** - Stock y ubicación
- **Movimientos_Inventario** - Registro de movimientos

### Tablas de Ventas:
- **Venta_Encabezado** - Encabezado de ventas
- **Venta_Detalle** - Detalle de items vendidos
- **Pago_Transaccion** - Registro de pagos

### Tablas de Taller:
- **Orden_Trabajo** - Órdenes de trabajo en taller

### Tablas de Auditoría:
- **Log_Auditoria** - Registro de cambios y acciones

---

## 📊 Diagrama de Relaciones (Login Only)

```
Cat_Estatus
    ↑
    ├← Cat_Sucursales
    ├← Sujeto
    └← (otros)

Cat_Roles
    ↑
    └← Perfil_Laboral

Sujeto
    ↑
    ├← Perfil_Laboral
    ├← Credenciales
    ├← Contacto
    └← Estado_Usuario

Cat_Sucursales
    ↑
    └← Perfil_Laboral
```

---

## 🔒 Integridad Referencial (Login)

Flujo de datos para crear un usuario:

1. **Cat_Estatus** → Estados del usuario (ACTIVO, INACTIVO, etc.)
2. **Cat_Roles** → Rol a asignar
3. **Cat_Sucursales** → Sucursal de asignación
4. **Sujeto** → Crear identidad
5. **Perfil_Laboral** → Asignar rol + sucursal
6. **Credenciales** → Crear username + password
7. **Contacto** → (Opcional) Email y teléfono
8. **Estado_Usuario** → Inicializar estado (DISPONIBLE)

---

## 💾 Archivos de Referencia

- **seed-login-only.sql** - Script SQL con solo tablas de login
- **DBML-LOGIN-ONLY.dbml** - Diagrama DBML de tablas de login
- Este archivo (referencia)

---

## ⚠️ REGLAS DE ORO

✅ **SÍ PUEDES:**
- Modificar tablas de login (Cat_Estatus, Cat_Roles, Sujeto, etc.)
- Crear índices en tablas de login
- Agregar nuevas columnas a tablas de login
- Crear vistas sobre tablas de login

❌ **NO HAGAS:**
- Modificar tablas del optometrista
- Agregar foreign keys a tablas del optometrista
- Cambiar nombres de columnas en tablas compartidas
- Eliminar datos de tablas del optometrista

---

**Última actualización:** 2026-05-20  
**Versión:** 1.0
