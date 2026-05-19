# Microservicio de Login - SIGCAO

## 📋 Descripción
Microservicio de autenticación y autorización para el sistema SIGCAO, construido con Spring Boot 3.5.13 y arquitectura modular.

## 🏗️ Estructura del Proyecto

```
src/main/java/upiicsa/dev/loginservice/
├── LoginServiceApplication.java          # Clase principal con @SpringBootApplication
├── config/
│   ├── SecurityConfig.java              # Configuración de seguridad (PasswordEncoder, etc)
│   ├── JwtTokenProvider.java            # Generación y validación de tokens JWT
│   └── RolCorrespondencia.java          # Mapeo de roles entre cliente y BD
├── controller/
│   ├── AuthController.java              # Endpoint /api/v1/auth/login
│   └── ApiInfoController.java           # Endpoint /api/v1/health
├── dto/
│   ├── LoginCommand.java                # Record para comando de login
│   ├── LoginResponseDto.java            # Record para respuesta de login
│   ├── LoginErrorDto.java               # Record para errores
│   └── LoginAttemptResult.java          # Resultado de intento de login
├── entity/
│   ├── Sujeto.java                      # Entidad de personas/usuarios
│   ├── Credenciales.java                # Entidad de credenciales (username/password)
│   ├── PerfilLaboral.java               # Entidad de perfil laboral
│   ├── CatRoles.java                    # Catálogo de roles
│   └── CatEstatus.java                  # Catálogo de estatus
├── repository/
│   ├── SujetoRepository.java            # JpaRepository<Sujeto, Integer>
│   ├── CredencialesRepository.java      # JpaRepository<Credenciales, Integer>
│   ├── PerfilLaboralRepository.java     # JpaRepository<PerfilLaboral, Integer>
│   ├── CatRolesRepository.java          # JpaRepository<CatRoles, Integer>
│   └── CatEstatusRepository.java        # JpaRepository<CatEstatus, Integer>
└── service/
    ├── AuthService.java                 # Interfaz del servicio de autenticación
    └── impl/
        └── AuthServiceImpl.java          # Implementación del servicio de autenticación
```

## 🔧 Configuración

### application.yaml
```yaml
spring:
  application:
    name: sigcao-backend
  datasource:
    url: jdbc:mysql://host:3306/SIGCAO
    username: ${DB_USER}
    password: ${MYSQL_PASSWORD}
  jpa:
    hibernate:
      ddl-auto: update

sigcao:
  jwt:
    secret: ${JWT_SECRET}
    expiration-hours: 8

server:
  port: 8080
```

## 🚀 Dependencias Clave

- **Spring Boot**: 4.0.6
- **Java**: 17
- **JWT**: io.jsonwebtoken 0.11.5
- **MySQL**: mysql-connector-j 8.0.33
- **Swagger/OpenAPI**: springdoc-openapi-starter-webmvc-ui 2.5.0
- **Lombok**: 1.18.42
- **Spring Security**: 7.0.5

## 📝 Patrones Implementados

### 1. **Entities (JPA)**
- Anotaciones: @Entity, @Table, @Id, @GeneratedValue
- Campos de auditoría: creado_por, fecha_creacion, modificado_por, fecha_modificacion
- Decoradores Lombok: @Getter, @Setter, @NoArgsConstructor, @AllArgsConstructor

### 2. **Repositories**
- Extienden JpaRepository<Entity, ID>
- Métodos de consulta específicos (ej: findByUsername)

### 3. **Services**
- Interfaz: Define el contrato de negocio
- Implementación: @Service + @RequiredArgsConstructor
- Inyección por constructor

### 4. **Controllers**
- @RestController con @RequestMapping
- Métodos @PostMapping, @GetMapping, etc
- DTOs como RequestBody/ResponseBody
- Inyección por constructor con @RequiredArgsConstructor

### 5. **DTOs**
- Records de Java para tipos simples
- Clases para tipos complejos (LoginAttemptResult)
- Validaciones con anotaciones si es necesario

## 🔐 Flujo de Autenticación

```
1. Usuario → POST /api/v1/auth/login (username, password, role)
2. AuthController → AuthService.autenticar(LoginCommand)
3. AuthServiceImpl:
   - Valida campos requeridos
   - Busca credenciales por username
   - Valida contraseña (BCrypt o plain)
   - Verifica estatus del usuario (ACTIVO)
   - Obtiene perfil laboral y rol
   - Valida correspondencia de rol
   - Genera JWT
4. Respuesta: {accessToken, tokenType, expiresInSeconds, usuario}
```

## 🎯 Endpoints Principales

### Health Check
```
GET /api/v1/health
Response: {"status": "UP", "service": "SIGCAO-backend"}
```

### Login
```
POST /api/v1/auth/login
Body: {
  "username": "optometrista.demo",
  "password": "Cambiar123",
  "role": "optometrista"
}
Response: {
  "accessToken": "eyJhbGc...",
  "tokenType": "Bearer",
  "expiresInSeconds": 28800,
  "usuario": {
    "idSujeto": 1,
    "username": "optometrista.demo",
    "nombreCompleto": "Juan Pérez García",
    "rolSistema": "OPTOMETRISTA",
    "rolAplicacion": "Optometrista",
    "idSucursal": 1
  }
}
```

## 📚 Documentación API

Accede a la documentación Swagger en:
```
http://localhost:8080/swagger-ui.html
```

## 🧪 Testing

```bash
# Compilar
mvn clean compile

# Tests unitarios
mvn test

# Build completo
mvn clean package

# Ejecutar
java -jar target/loginservice-1.0.0.jar
```

## 🔄 Migración desde arquitectura anterior

Esta nueva estructura reemplaza la arquitectura hexagonal anterior:
- `com.clinica.domain.model` → `upiicsa.dev.loginservice.entity`
- `com.clinica.application.dto` → `upiicsa.dev.loginservice.dto`
- `com.clinica.application.service` → `upiicsa.dev.loginservice.service` + `impl`
- `com.clinica.infrastructure.controllers` → `upiicsa.dev.loginservice.controller`
- `com.clinica.infrastructure.repositories` → `upiicsa.dev.loginservice.repository`
- `com.clinica.infrastructure.security` → `upiicsa.dev.loginservice.config`

## 📖 Convenciones de Nombres

| Elemento | Patrón | Ejemplo |
|----------|--------|---------|
| Paquetes | `upiicsa.dev.loginservice.{modulo}` | `upiicsa.dev.loginservice.entity` |
| Clases | PascalCase + sufijo | `SujetoRepository`, `AuthServiceImpl` |
| Métodos | camelCase, verbo + sustantivo | `findByUsername`, `autenticar` |
| Tablas BD | PascalCase o MAYUSCULAS_GUION | `Sujeto`, `Cat_Roles` |
| Campos | camelCase | `idSujeto`, `nombreRol` |

## 👥 Variables de Entorno Requeridas

```bash
DB_HOST=oversrox.duckdns.org
DB_PORT=3306
DB_NAME=SIGCAO
DB_USER=rox_test159
MYSQL_PASSWORD=Rox_test159$
JWT_SECRET=SuperSecretKeyForJwt1234567890123456789012345678
```

## 📄 Licencia
Proyecto UPIICSA - SIGCAO
