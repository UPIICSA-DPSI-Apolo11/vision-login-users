# Conectar el backend a MySQL remoto (ej. DuckDNS)

Tu `application.yaml` **no debe** llevar la contraseña real: usa variables de entorno (o un `.ps1` local que no subas a git).

## Variables de entorno

| Variable | Ejemplo remoto | Por defecto (local) |

|----------|----------------|----------------------|

| `DB_HOST` | `oversrox.duckdns.org` | `localhost` |

| `DB_PORT` | `3306` | `3306` |

| `DB_NAME` | Nombre de tu base en el servidor (ej. `SIGCAO`) | `SIGCAO` |

| `DB_USER` | `rox_test159` | `root` |

| `MYSQL_PASSWORD` | *(la que definas en el servidor; no la guardes en el repo)* | valor por defecto en `application.yaml` solo para dev local |

| `DB_USE_SSL` | `true` o `false` según el servidor | `false` |

| `DB_TIMEZONE` | `America/Mexico_City` | `UTC` |

### PowerShell (solo en tu sesión / tu PC)

Sustituye `<TU_PASSWORD>` por la contraseña real del usuario MySQL (no la pegues en archivos versionados):

```powershell

$env:DB_HOST = "oversrox.duckdns.org"

$env:DB_PORT = "3306"

$env:DB_NAME = "SIGCAO"

$env:DB_USER = "rox_test159"

$env:MYSQL_PASSWORD = "rox_test159$"

$env:DB_USE_SSL = "false"

$env:DB_TIMEZONE = "UTC"



Set-Location "ruta\al\proyecto\Backend"

mvn spring-boot:run

```

### Script de arranque (recomendado)

1. Copia `Backend/scripts/run-sigcao-remoto.ps1.example` → `Backend/scripts/run-sigcao-remoto.ps1`.
2. Edita la línea de `MYSQL_PASSWORD` en **tu copia local**.
3. Ejecuta: `.\scripts\run-sigcao-remoto.ps1` desde `Backend` o ajusta rutas según el script.

Los nombres `run-sigcao-remoto.ps1` / `cargar-env-remoto.ps1` están en `.gitignore` para no subir secretos.

### Cómo saber si conectó bien

- Si **arranca** sin `Communications link failure` / `Access denied` / `Unknown database`, la URL y credenciales son correctas.
- Con `spring.jpa.hibernate.ddl-auto: validate`, Hibernate **comprueba** que las tablas existan y coincidan con las entidades; si el esquema remoto no coincide, verás error de validación (normal si aún no migraste el modelo).

### Si falla por SSL o clave pública

1. Prueba `DB_USE_SSL=false`.
2. Si el servidor exige TLS: `DB_USE_SSL=true`.
3. La URL ya incluye `allowPublicKeyRetrieval=true` (útil con MySQL 8 / `caching_sha2_password`).

### Nombre de la base

Confirma en el servidor (`SHOW DATABASES;`) el nombre exacto. Si no es `SIGCAO`, cambia `DB_NAME`.

## Comprobar red (puerto abierto)

```powershell

Test-NetConnection oversrox.duckdns.org -Port 3306

```

`TcpTestSucceeded : True` solo indica que el puerto es alcanzable.

## Cliente `mysql` (si lo tienes instalado)

```bash

mysql -h oversrox.duckdns.org -P 3306 -u rox_test159 -p -e "SELECT 1 AS ok;"

```

Introduce la contraseña cuando la pida. Si devuelve `ok=1`, usuario y red están bien.