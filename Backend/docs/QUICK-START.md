# 🚀 Ejecutar Servicio Asesor de Ventas (LIMBO) - Guía Rápida

## Opción 1: Con BD H2 (En Memoria - RECOMENDADO para desarrollo)

### Windows PowerShell
```powershell
cd Backend
.\run-h2.ps1
```

O manualmente:
```powershell
cd Backend
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.arguments=--spring.profiles.active=h2"
```

### Linux/Mac
```bash
cd Backend
./mvnw spring-boot:run "-Dspring-boot.run.arguments=--spring.profiles.active=h2"
```

---

## Opción 2: Con BD MySQL (Producción)

```powershell
cd Backend
.\mvnw.cmd spring-boot:run
```

**Requisitos:**
- Base de datos `SIGCAO` en `oversrox.duckdns.org:3306`
- Usuario: `rox_test159`
- Contraseña: `Rox_test159$`

---

## URLs Disponibles

Una vez que el servidor inicie (espera el mensaje `Tomcat started on port 8081`):

| Recurso | URL |
|---------|-----|
| **API REST** | http://localhost:8081/api/limbo/api/v1/auth |
| **Documentación Swagger** | http://localhost:8081/api/limbo/swagger-ui.html |
| **Consola H2** (solo H2) | http://localhost:8081/api/limbo/h2-console |

---

## Credenciales de Prueba (H2)

Cuando uses H2, estos usuarios están precargados:

| Username | Password | Rol | ID |
|----------|----------|-----|-----|
| `optometrista.demo` | `Cambiar123` | OPTOMETRISTA | 1 |
| `asesor.demo` | `Cambiar123` | ASESOR_VENTAS | 2 |
| `tecnico.demo` | `Cambiar123` | TECNICO_BISELADO | 3 |

---

## Test Rápido con CURL

### 1. Login
```bash
curl -X POST http://localhost:8081/api/limbo/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "optometrista.demo",
    "password": "Cambiar123",
    "role": "optometrista"
  }'
```

**Respuesta exitosa:**
```json
{
  "accessToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "tokenType": "Bearer",
  "expiresInSeconds": 28800,
  "usuario": {
    "idSujeto": 1,
    "username": "optometrista.demo",
    "nombreCompleto": "Juan Pérez García",
    "rolSistema": "OPTOMETRISTA",
    "rolAplicacion": "optometrista",
    "idSucursal": 1
  }
}
```

### 2. Validar Token
```bash
curl -X GET "http://localhost:8081/api/limbo/api/v1/auth/validate?token=<COPIAR_TOKEN_DEL_PASO_1>"
```

**Respuesta:**
```json
{
  "valid": true,
  "idSujeto": 1,
  "nombreRol": "OPTOMETRISTA",
  "rolAplicacion": "optometrista",
  "estado": "DISPONIBLE",
  "idSucursal": 1,
  "mensaje": "Token válido"
}
```

### 3. Logout
```bash
curl -X POST http://localhost:8081/api/limbo/api/v1/auth/logout \
  -H "Content-Type: application/json" \
  -d '{
    "idSujeto": 1,
    "token": "<COPIAR_TOKEN_DEL_PASO_1>"
  }'
```

---

## Solución de Problemas

### Error: "Unable to obtain isolated JDBC Connection"
- **Causa:** La BD remota no está disponible
- **Solución:** Usa H2 (`run-h2.ps1`) en desarrollo

### Error: "Port 8081 is already in use"
- **Causa:** Otro proceso está usando el puerto 8081
- **Solución:** Cambia el puerto en `application-h2.yaml`:
  ```yaml
  server:
    port: 8082
  ```

### Error: "JWT secret must be at least 32 characters"
- **Causa:** El `sigcao.jwt.secret` es muy corto
- **Solución:** Agrega una variable de ambiente:
  ```powershell
  $env:JWT_SECRET = "MiClaveSecretaMasLargueDe32Caracteres123456789"
  ```

---

## Estructura de Datos (H2)

Cuando se ejecuta con H2, se crean automáticamente:

- **5 Usuarios** (Optometrista, Asesor, Técnico, Admin...)
- **3 Roles** (OPTOMETRISTA, ASESOR_VENTAS, TECNICO_BISELADO)
- **1 Sucursal** (Sucursal Central)
- **Tablas relacionales** completas del SIGCAO

Todos los datos se limpian cuando el servidor se detiene.

---

## Notas Importantes

1. **H2 es en memoria:** Los datos se pierden cuando cierras el servidor
2. **Perfecto para desarrollo:** No requiere BD externa
3. **Swagger UI:** Documenta automáticamente todos los endpoints
4. **H2 Console:** Herramienta web para ver/editar datos en tiempo real

---

**¡Todo listo!** 🎉  
Ahora puedes empezar a probar los endpoints del servicio.
