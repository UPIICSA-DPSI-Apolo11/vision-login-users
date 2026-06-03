# LIMBO Service - Guía de Integración Rápida

## Resumen
LIMBO Service es el **orquestador** que:
1. Monitorea `Lista_Espera` para pacientes sin optometrista
2. Busca optometristas con `Estado_Usuario = DISPONIBLE`
3. Valida sus tokens con Login Service
4. Crea `Asignacion_Paciente` y actualiza estados

---

## Endpoints de Login Service para LIMBO

### 1. Validar Token
```
GET /api/v1/auth/validate?token={JWT_TOKEN}

Respuesta (éxito):
{
  "valid": true,
  "idSujeto": 1,
  "nombreRol": "OPTOMETRISTA",
  "rolAplicacion": "optometrista",
  "estado": "DISPONIBLE",     ← IMPORTANTE
  "idSucursal": 1,
  "mensaje": "Token válido"
}
```

---

## Lógica de LIMBO Service

### Paso 1: Detectar pacientes en espera
```java
// Buscar en Lista_Espera donde Atendido = FALSE
List<ListaEspera> enEspera = listaEsperaRepository
    .findByAtendidoFalse();
```

### Paso 2: Buscar optometristas disponibles
```java
// Buscar optometristas en la MISMA sucursal
// con Estado = "DISPONIBLE"
List<EstadoUsuario> disponibles = estadoUsuarioRepository
    .findByEstadoAndIdSucursal("DISPONIBLE", idSucursal);
```

### Paso 3: Validar token con Login Service
```java
String url = "http://login-service:8081/api/v1/auth/validate?token=" + token;
TokenValidationDto validation = restTemplate.getForObject(url, TokenValidationDto.class);

if (!validation.valid() || !validation.estado().equals("DISPONIBLE")) {
    // El token no es válido o el usuario no está disponible
    // Buscar otro optometrista
    continue;
}
```

### Paso 4: Crear asignación
```java
// Crear Asignacion_Paciente
AsignacionPaciente asignacion = new AsignacionPaciente();
asignacion.setIdPaciente(paciente.getIdSujeto());
asignacion.setIdOptometrista(optometrista.getIdSujeto());
asignacion.setEstadoAsignacion("ACTIVA");
asignacionRepository.save(asignacion);

// Actualizar Lista_Espera
listaEspera.setAtendido(true);
listaEspera.setFechaAsignacion(LocalDateTime.now());
listaEspera.setIdOptometristaAsignado(optometrista.getIdSujeto());
listaEsperaRepository.save(listaEspera);

// Actualizar Estado_Usuario → OCUPADO
estadoUsuario.setEstado("OCUPADO");
estadoUsuarioRepository.save(estadoUsuario);
```

---

## Endpoints LIMBO para crear (sugerencia)

### 1. POST /limbo/auto-assign-optometrista
```json
{
  "idSucursal": 1
}
```
**Función:** Buscar pacientes en espera y asignar optometrista disponible

**Lógica:**
1. Buscar `Lista_Espera.Atendido = FALSE`
2. Buscar optometristas con `Estado_Usuario = DISPONIBLE`
3. Validar token con Login Service
4. Si válido, crear `Asignacion_Paciente`
5. Cambiar a `Estado_Usuario = OCUPADO`

---

### 2. POST /limbo/auto-assign-asesor
```json
{
  "idSucursal": 1
}
```
**Función:** Buscar ventas sin asesor y asignar asesor disponible

**Lógica:**
1. Buscar `Venta_Encabezado` donde `ID_Sujeto_Asesor = NULL`
2. Buscar asesores con `Estado_Usuario = DISPONIBLE`
3. Validar token con Login Service
4. Si válido, asignar asesor a venta
5. Cambiar a `Estado_Usuario = OCUPADO`

---

### 3. POST /limbo/auto-assign-tecnico
```json
{
  "idSucursal": 1
}
```
**Función:** Buscar órdenes sin técnico y asignar técnico disponible

**Lógica:**
1. Buscar `Orden_Trabajo` donde `ID_Tecnico = NULL` Y `Estado_Taller = PENDIENTE`
2. Buscar técnicos con `Estado_Usuario = DISPONIBLE`
3. Validar token con Login Service
4. Si válido, asignar técnico a orden
5. Cambiar a `Estado_Usuario = OCUPADO`
6. Cambiar `Estado_Taller = EN_PRODUCCION`

---

## Configuración en application.yaml (LIMBO)

```yaml
limbo:
  login-service:
    url: "http://localhost:8081"  # URL del Login Service
    auth-endpoint: "/api/v1/auth/validate"
  
  auto-assign:
    enabled: true
    interval-seconds: 30  # Ejecutar cada 30 segundos
    
  rules:
    match-by-sucursal: true  # Solo asignar en la misma sucursal
    verify-token: true  # Siempre validar tokens
    strict-mode: true  # Si el token falla, no asignar
```

---

## Ejemplo de Implementation en LIMBO Service

```java
@Service
public class LimboServiceImpl {

    private final RestTemplate restTemplate;
    private final ListaEsperaRepository listaEsperaRepository;
    private final EstadoUsuarioRepository estadoUsuarioRepository;
    private final AsignacionPacienteRepository asignacionRepository;
    private final PerfilLaboralRepository perfilLaboralRepository;

    private static final String LOGIN_SERVICE_URL = "http://localhost:8081/api/v1/auth/validate";

    @Scheduled(fixedDelayString = "${limbo.auto-assign.interval-seconds:30}")
    public void autoAssignOptometrista() {
        List<ListaEspera> enEspera = listaEsperaRepository.findByAtendidoFalse();

        for (ListaEspera espera : enEspera) {
            Optional<EstadoUsuario> optometra = buscarOptometristaDisponible(espera.getIdSucursal());

            if (optometra.isPresent()) {
                String token = obtenerTokenDelUsuario(optometra.get().getIdSujeto());

                // Validar con Login Service
                if (validarTokenConLoginService(token)) {
                    // Crear asignación
                    AsignacionPaciente asignacion = new AsignacionPaciente();
                    asignacion.setIdPaciente(espera.getIdPaciente());
                    asignacion.setIdOptometrista(optometra.get().getIdSujeto());
                    asignacion.setEstadoAsignacion("ACTIVA");
                    asignacionRepository.save(asignacion);

                    // Actualizar lista de espera
                    espera.setAtendido(true);
                    espera.setFechaAsignacion(LocalDateTime.now());
                    listaEsperaRepository.save(espera);

                    // Actualizar estado a OCUPADO
                    EstadoUsuario estado = optometra.get();
                    estado.setEstado("OCUPADO");
                    estadoUsuarioRepository.save(estado);
                }
            }
        }
    }

    private Optional<EstadoUsuario> buscarOptometristaDisponible(Integer idSucursal) {
        // Buscar optometrista con Estado = DISPONIBLE en la misma sucursal
        return estadoUsuarioRepository.findByEstado("DISPONIBLE")
                .stream()
                .filter(e -> esOptometristaEnSucursal(e.getIdSujeto(), idSucursal))
                .findFirst();
    }

    private boolean esOptometristaEnSucursal(Integer idSujeto, Integer idSucursal) {
        return perfilLaboralRepository.findByIdSujeto(idSujeto)
                .map(p -> p.getIdSucursal().equals(idSucursal))
                .orElse(false);
    }

    private boolean validarTokenConLoginService(String token) {
        try {
            String url = LOGIN_SERVICE_URL + "?token=" + token;
            ResponseEntity<TokenValidationDto> response =
                    restTemplate.getForEntity(url, TokenValidationDto.class);
            
            TokenValidationDto body = response.getBody();
            return body != null && body.valid() && "DISPONIBLE".equals(body.estado());
        } catch (Exception e) {
            return false;
        }
    }

    private String obtenerTokenDelUsuario(Integer idSujeto) {
        // Obtener el token almacenado en sesión o cache
        // Por ahora es un placeholder
        return "TOKEN_PLACEHOLDER";
    }
}
```

---

## Diagrama de Flujo

```
┌─────────────────────────────────────────────────────────────┐
│ LIMBO Service (cada 30 segundos)                            │
└─────────────────────────────────────────────────────────────┘
                            ↓
            ┌───────────────────────────────────┐
            │ Buscar pacientes en Lista_Espera  │
            │ (Atendido = FALSE)                │
            └───────────────────────────────────┘
                            ↓
            ┌───────────────────────────────────┐
            │ Buscar optometristas disponibles  │
            │ (Estado = DISPONIBLE)             │
            └───────────────────────────────────┘
                            ↓
       ┌────────────────────┴────────────────────┐
       │ Para cada optometrista                   │
       └─────────────────────────────────────────┘
                            ↓
        ┌───────────────────────────────────────┐
        │ Validar token con Login Service       │
        │ GET /auth/validate?token=...          │
        └───────────────────────────────────────┘
                            ↓
                  ¿Token válido?
                   ↙            ↘
                 SÍ              NO
                 ↓               ↓
         ┌─────────────┐    (Buscar otro)
         │ Crear:      │
         │ - Asignación│
         │ - Actualizar│
         │   estado    │
         └─────────────┘
```

---

## Consideraciones Importantes

1. **Tokens almacenados:** ¿Dónde se guardan los tokens de los usuarios?
   - Opción 1: Redis (cache temporal)
   - Opción 2: Base de datos (tabla Token_Session)
   - Opción 3: JWT sin estado (sin almacenar)

2. **Validación en cada asignación:** Validar con Login Service es lento
   - Considerar caché de 5-10 segundos

3. **Manejo de errores:** ¿Qué pasa si Login Service cae?
   - Implementar retry logic
   - Fallback a verificación local

---

**Versión:** 1.0  
**Fecha:** 2026-05-29  
**Autor:** Sistema SIGCAO
