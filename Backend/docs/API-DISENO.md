# SIGCAO — Diseño de APIs (MVP backend)

Este documento describe los contratos REST expuestos por el backend Spring Boot, alineados con el modelo de datos SIGCAO (hexagonal: casos de uso en `application`, adaptadores en `infrastructure`).

## Convenciones generales

| Aspecto | Valor |
|--------|--------|
| Base URL local | `http://localhost:8080` |
| Formato | JSON (`Content-Type: application/json`) |
| Autenticación (futuros endpoints) | Cabecera `Authorization: Bearer <JWT>` |
| Documentación interactiva | [Swagger UI](http://localhost:8080/swagger-ui.html) |
| OpenAPI JSON | `http://localhost:8080/v3/api-docs` |

### Códigos de error en login

El cuerpo de error es siempre `{ "codigo": "...", "mensaje": "..." }`.

| HTTP | `codigo` | Cuándo |
|------|----------|--------|
| 400 | `CAMPOS_INCOMPLETOS` | Falta usuario, contraseña o rol |
| 400 | `ROL_NO_SOPORTADO` | Rol UI no reconocido |
| 401 | `USUARIO_NO_ENCONTRADO` | Username inexistente |
| 401 | `CREDENCIALES_INVALIDAS` | Contraseña incorrecta |
| 403 | `USUARIO_INACTIVO` | `Cat_Estatus.Nombre` distinto de `ACTIVO` |
| 403 | `SIN_PERFIL_LABORAL` | No hay fila en `Perfil_Laboral` |
| 403 | `ROL_NO_CORRESPONDE` | El rol UI no coincide con `Cat_Roles.Nombre_Rol` del perfil |
| 409 | `SUJETO_NO_VINCULADO` / `SUJETO_INEXISTENTE` / `ROL_NO_RESUELTO` | Datos inconsistentes en BD |

---

## 1. Autenticación

### `POST /api/v1/auth/login`

**Propósito:** Validar credenciales (`Credenciales`), estado del sujeto (`Sujeto` + `Cat_Estatus`), perfil laboral (`Perfil_Laboral` + `Cat_Roles`) y emitir JWT.

**Request**

```json
{
  "username": "optometrista.demo",
  "password": "TuPassword",
  "role": "optometrista"
}
```

Valores permitidos de `role` (deben coincidir con el rol real en BD, ver mapeo abajo):

- `adminA1`, `adminA2`, `optometrista`, `asesorVentas`, `tecnicoBiselado`

**Response 200**

```json
{
  "accessToken": "<jwt>",
  "tokenType": "Bearer",
  "expiresInSeconds": 28800,
  "usuario": {
    "idSujeto": 1,
    "username": "optometrista.demo",
    "nombreCompleto": "María López Pérez",
    "rolSistema": "OPTOMETRISTA",
    "rolAplicacion": "Optometrista",
    "idSucursal": 1
  }
}
```

**Claims JWT (referencia):** `sub` = username; claims `idSujeto`, `nombreRol`, `rolApp`, `nombreCompleto`.

### Mapeo rol UI ↔ `Cat_Roles.Nombre_Rol`

| `role` (request) | Nombres aceptados en BD (ejemplos) |
|------------------|-----------------------------------|
| `adminA1` | `ADMINISTRADOR_A1`, `ADMIN_A1`, `JEFE` |
| `adminA2` | `ADMINISTRADOR_A2`, `ADMIN_A2`, `ENCARGADO`, `ENCARGADO_SUCURSAL` |
| `optometrista` | `OPTOMETRISTA` |
| `asesorVentas` | `ASESOR_VENTAS`, `ASESOR` |
| `tecnicoBiselado` | `TECNICO_BISELADO`, `TECNICO_TALLER`, `TALLER`, `TECNICO` |

### Contraseña

- Si `Password_Hash` comienza con `$2a$`, `$2b$` o `$2y$`, se valida con **BCrypt**.
- En caso contrario, se compara en **texto plano** (solo para desarrollo; en producción usar solo BCrypt).

---

## 2. APIs planificadas (diseño sin implementar aún)

Estas rutas siguen el modelo SIGCAO y pueden implementarse por módulo manteniendo el mismo patrón hexagonal.

| Método | Ruta propuesta | Módulo | Descripción breve |
|--------|----------------|--------|---------------------|
| GET | `/api/v1/sujetos/{id}` | Identidad | Detalle de persona |
| GET | `/api/v1/pacientes/mis-asignaciones` | LIMBO / asignación | Lista para optometrista autenticado |
| POST | `/api/v1/lista-espera` | LIMBO | Registrar paciente en cola |
| GET | `/api/v1/examenes/paciente/{id}` | Clínico | Historial de exámenes |
| POST | `/api/v1/examenes` | Clínico | Crear examen (JSON resultados) |
| GET | `/api/v1/inventario/alertas-stock-minimo` | Inventario | Productos bajo `Stock_Minimo` |
| POST | `/api/v1/ventas` | Ventas | Encabezado + detalle + pagos mixtos |
| GET | `/api/v1/ordenes-taller` | Taller | Órdenes por estado (`Estado_Taller`) |
| POST | `/api/v1/auditoria` | Auditoría | Registrar evento (o disparo desde servicios) |

---

## 3. Postman

1. Importar colección o crear request `POST {{baseUrl}}/api/v1/auth/login`.
2. Tras login, copiar `accessToken` a variable de colección `token`.
3. En requests futuros: `Authorization: Bearer {{token}}`.

---

## 4. Variables de entorno recomendadas

| Variable | Descripción |
|----------|-------------|
| `MYSQL_PASSWORD` | Contraseña MySQL |
| `JWT_SECRET` | Cadena UTF-8 de **≥ 32 bytes** para HS256 |

---

## 5. Datos de prueba (SQL)

Script de ejemplo para crear un optometrista demo: `Backend/docs/seed-login-demo.sql`.

---

## 6. Comprobación rápida

- `GET http://localhost:8080/api/v1/health` → `{ "status": "UP", ... }`
- Frontend SIGCAO (Vite) por defecto en el puerto **5174** para no chocar con el otro Vite en 5173.
