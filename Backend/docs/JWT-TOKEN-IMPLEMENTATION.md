# Implementación de Token JWT + Estado de Usuario

## Resumen de Cambios

Se ha implementado el sistema de **autenticación con JWT tokens** y **gestión de disponibilidad de usuarios** (Optometristas, Asesores, Técnicos) como se especificó en el plan.

---

## Archivos Creados

### 1. **EstadoUsuario.java** (Entity)
- **Ubicación:** `src/main/java/upiicsa/dev/loginservice/entity/EstadoUsuario.java`
- **Tabla BD:** `Estado_Usuario`
- **Campos principales:**
  - `idSujeto`: ID del usuario
  - `estado`: DISPONIBLE | OCUPADO | INACTIVO
  - `fechaActualizacion`: Timestamp del último cambio

### 2. **EstadoUsuarioRepository.java** (Repository)
- **Ubicación:** `src/main/java/upiicsa/dev/loginservice/repository/EstadoUsuarioRepository.java`
- **Métodos:**
  - `findByIdSujeto(Integer idSujeto)`: Busca el estado de un usuario

### 3. **DTOs Nuevos**
- **TokenValidationDto.java**: Respuesta para validación de tokens
- **LogoutRequestDto.java**: Solicitud de logout
- **LogoutResponseDto.java**: Respuesta de logout

---

## Archivos Modificados

### 1. **JwtTokenProvider.java**
**Nuevos métodos para validación:**
- `validateToken(String token)`: Valida si un token es válido
- `extractClaims(String token)`: Extrae los claims del token
- `getIdSujetoFromToken(String token)`: Obtiene el ID de sujeto
- `getNombreRolFromToken(String token)`: Obtiene el nombre del rol
- `getRolAppFromToken(String token)`: Obtiene el rol de aplicación
- `getNombreCompletoFromToken(String token)`: Obtiene el nombre completo
- `getUsernameFromToken(String token)`: Obtiene el username

**Nuevos imports:**
```java
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.SignatureException;
```

### 2. **AuthServiceImpl.java**
**Cambios principales:**
- Se inyecta `EstadoUsuarioRepository`
- Al login exitoso, se llama a `updateEstadoUsuario(idSujeto, "DISPONIBLE")`
- Nuevos métodos públicos:
  - `logout(Integer idSujeto)`: Marca al usuario como DISPONIBLE
  - `validateToken(String token)`: Valida un token y retorna info del usuario

**Nuevos métodos privados:**
- `updateEstadoUsuario(Integer idSujeto, String estado)`: Crea o actualiza Estado_Usuario

### 3. **AuthController.java**
**Nuevos endpoints:**

#### 1. **POST /api/v1/auth/logout**
```json
{
  "idSujeto": 1,
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
}
```
**Respuesta (éxito):**
```json
{
  "success": true,
  "mensaje": "Sesión cerrada correctamente",
  "idSujeto": 1
}
```

#### 2. **POST/GET /api/v1/auth/validate**
**Parámetro:** `?token=<JWT_TOKEN>`

**Respuesta (token válido):**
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

**Respuesta (token inválido):**
```json
{
  "valid": false,
  "idSujeto": null,
  "nombreRol": null,
  "rolAplicacion": null,
  "estado": null,
  "idSucursal": null,
  "mensaje": "Token inválido o expirado"
}
```

---

## Flujo Completo del Login

### FASE 1: Login del Optometrista
```
1. Usuario hace POST /api/v1/auth/login
   ├─ Valida credenciales en Credenciales table
   ├─ Verifica rol en Perfil_Laboral
   ├─ Genera JWT token con (id_sujeto, role, id_sucursal, exp)
   └─ ACTUALIZA: Estado_Usuario = "DISPONIBLE"
   
2. Se devuelve token al cliente
```

### FASE 2: LIMBO Service valida disponibilidad
```
1. LIMBO busca optometristas en lista de espera
2. Para cada optometrista disponible:
   ├─ Verifica Estado_Usuario.Estado = "DISPONIBLE"
   ├─ Llama a GET /api/v1/auth/validate?token=<TOKEN>
   └─ Si respuesta.valid = true Y respuesta.estado = "DISPONIBLE"
   
3. LIMBO crea Asignacion_Paciente
4. LIMBO actualiza Estado_Usuario = "OCUPADO"
```

### FASE 3: Logout del Optometrista
```
1. Usuario hace POST /api/v1/auth/logout
   ├─ Recibe idSujeto
   ├─ Actualiza Estado_Usuario = "DISPONIBLE"
   └─ Retorna success
   
2. LIMBO puede asignar a otro paciente
```

---

## Cómo Integrarlo con LIMBO Service

### 1. Crear LoginServiceClient en LIMBO

```java
@Service
public class LoginServiceClient {
    
    private final RestTemplate restTemplate;
    private final String loginServiceUrl = "http://localhost:8081/api/v1/auth";
    
    public LoginServiceClient(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }
    
    /**
     * Valida un token con Login Service
     */
    public TokenValidationDto validateToken(String token) {
        try {
            String url = loginServiceUrl + "/validate?token=" + token;
            ResponseEntity<TokenValidationDto> response = 
                restTemplate.getForEntity(url, TokenValidationDto.class);
            return response.getBody();
        } catch (Exception e) {
            return null;
        }
    }
}
```

### 2. Usar en LimboServiceImpl

```java
@Service
public class LimboServiceImpl {
    
    private final LoginServiceClient loginServiceClient;
    private final EstadoUsuarioRepository estadoUsuarioRepository;
    
    public void asignarOptometrista() {
        // Buscar optometristas con Estado = "DISPONIBLE"
        List<EstadoUsuario> disponibles = estadoUsuarioRepository.findByEstado("DISPONIBLE");
        
        for (EstadoUsuario estado : disponibles) {
            // Obtener el token (desde sesión del usuario)
            String token = obtenerTokenDelUsuario(estado.getIdSujeto());
            
            // Validar con Login Service
            TokenValidationDto validation = loginServiceClient.validateToken(token);
            
            if (validation != null && validation.valid()) {
                // Token válido, proceder con asignación
                crearAsignacionPaciente(estado.getIdSujeto());
                actualizarEstado(estado.getIdSujeto(), "OCUPADO");
            }
        }
    }
}
```

---

## Tabla de Estados

| Estado | Significado | Cuándo Ocurre | Quién lo Actualiza |
|--------|-------------|---------------|-------------------|
| DISPONIBLE | Listo para nueva asignación | Login / Logout | Login Service |
| OCUPADO | Asignado a un paciente/venta/orden | Asignación LIMBO | LIMBO Service |
| INACTIVO | No disponible | Logout del admin | Admin System |

---

## Seguridad

### Token JWT
- **Algoritmo:** HS256
- **Secret:** Configurable en `application.yaml` → `sigcao.jwt.secret`
- **Duración:** 8 horas (configurable en `sigcao.jwt.expiration-hours`)
- **Claims incluidos:**
  - `sub` (subject): Username
  - `idSujeto`: ID de la persona
  - `nombreRol`: Nombre del rol en BD
  - `rolApp`: Rol de aplicación
  - `nombreCompleto`: Nombre completo del usuario

### Validación en LIMBO
- Antes de cada asignación, verificar que el token sea válido
- Verificar que Estado_Usuario = "DISPONIBLE"
- Si falla cualquier validación, NO asignar y buscar otro usuario

---

## Configuración Requerida en application.yaml

```yaml
sigcao:
  jwt:
    secret: "tu-llave-secreta-minimo-32-caracteres-en-utf8"
    expiration-hours: 8
```

---

## Errores Comunes y Soluciones

| Error | Causa | Solución |
|-------|-------|----------|
| `Token inválido o expirado` | El token expiró | Hacer login de nuevo |
| `ID de sujeto es requerido` | idSujeto es null en logout | Enviar idSujeto válido |
| `Usuario no encontrado` | El ID de sujeto no existe | Verificar que el ID sea correcto |
| `Validating JWT: Expected {claim} but got null` | El token no contiene el claim requerido | Regenerar el token con login |

---

## Próximos Pasos

1. **Crear LimboService** con endpoints para:
   - Asignar optometrista a paciente
   - Asignar asesor a venta
   - Asignar técnico a orden

2. **Integrar con LIMBO** para orquestar las asignaciones automáticas

3. **Crear tabla de auditoría** para registrar cambios de estado (opcional)

4. **Implementar refresh tokens** si se requiere mayor seguridad (futuro)

---

## Testing

### Test 1: Login Exitoso
```bash
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "optometrista.demo",
    "password": "Cambiar123",
    "role": "optometrista"
  }'
```

### Test 2: Validar Token
```bash
curl -X GET "http://localhost:8080/api/v1/auth/validate?token=<JWT_TOKEN>"
```

### Test 3: Logout
```bash
curl -X POST http://localhost:8080/api/v1/auth/logout \
  -H "Content-Type: application/json" \
  -d '{
    "idSujeto": 1,
    "token": "<JWT_TOKEN>"
  }'
```

---

**Versión:** 1.0  
**Fecha:** 2026-05-29  
**Estado:** ✅ Implementado y Compilado
