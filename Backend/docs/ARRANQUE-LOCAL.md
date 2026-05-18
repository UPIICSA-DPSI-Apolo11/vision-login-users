# Arranque local: backend + frontend y validación

## 0. Requisitos

- **JDK 17 o superior** (el `pom.xml` pide Java 17; JDK 21/22/… también sirve). Comprueba en PowerShell:
  ```powershell
  java -version
  ```
  Debe aparecer algo como `openjdk version "17"` o mayor. Si dice que no reconoce `java`, instala un JDK (por ejemplo [Eclipse Temurin 17](https://adoptium.net/)) y **cierra y vuelve a abrir** la terminal.
- **Maven:** no es obligatorio si usas el wrapper del proyecto (recomendado en Windows):
  ```powershell
  cd "d:\8Vo Semestre\Diseño de proyecto (pilar)\Login\vision-login-users\Backend"
  .\mvnw.cmd -v
  ```
  La primera vez puede tardar: descarga Maven 3.9.x y luego las dependencias del `pom.xml` (necesitas internet).
- **Node.js 18+** y **npm** (`node -v`) solo para los frontends.
- MySQL en **localhost** con la base **SIGCAO** (o variables `DB_`* / `MYSQL_PASSWORD` si usas remoto).

### Si “no tienes dependencias” o falla la descarga

1. Prueba solo descargar dependencias (mismo wrapper):
  ```powershell
   cd "d:\8Vo Semestre\Diseño de proyecto (pilar)\Login\vision-login-users\Backend"
   .\mvnw.cmd -q dependency:resolve
  ```
2. Si ves errores tipo **Could not transfer artifact** / **Connection timed out**: firewall, antivirus, red escolar o proxy; prueba otra red o VPN según tu caso.
3. Si `**mvn` no se reconoce** pero no quieres instalar Maven: **no uses `mvn`**, usa siempre `**.\mvnw.cmd**` desde la carpeta `Backend`.

## 1. Datos de prueba (una vez)

En MySQL (Workbench, DBeaver o consola), ejecuta **después** del script maestro de tablas:

`Backend/docs/seed-usuarios-por-rol.sql`

Ahí quedan 5 usuarios (uno por rol). Contraseña común de demo: `Sigcao2026` (cámbiala en producción).

## 2. Terminal A — Backend (Spring Boot)

```powershell
cd "d:\8Vo Semestre\Diseño de proyecto (pilar)\Login\vision-login-users\Backend"

# Solo si usas MySQL REMOTO (si no, omite y usará localhost del application.yaml):
# $env:DB_HOST = "tu-host"
# $env:DB_USER = "tu_usuario"
# $env:MYSQL_PASSWORD = "tu_password"
# $env:DB_NAME = "SIGCAO"

# Recomendado: Maven Wrapper (no necesitas Maven instalado a parte)
.\mvnw.cmd spring-boot:run

# Si ya tienes Maven en el PATH, también vale:
# mvn spring-boot:run
```

**Validar backend (sin abrir el navegador aún):**

```powershell
# Otra ventana PowerShell:
Invoke-RestMethod http://localhost:8080/api/v1/health
```

Debe devolver algo como `status = UP`.

**Swagger:** abre en el navegador: `http://localhost:8080/swagger-ui.html`  
Prueba **POST** `/api/v1/auth/login` con el JSON de la tabla de abajo.

## 3. Terminal B — Frontend SIGCAO (login + dashboards)

```powershell
cd "d:\8Vo Semestre\Diseño de proyecto (pilar)\Login\vision-login-users\Frontend\SIGCAO"
npm install
npm run dev
```

Abre la URL que muestre Vite (por defecto **[http://localhost:5174](http://localhost:5174)**). Inicia sesión con usuario + **Sigcao2026** + el **rol** que corresponda (debe coincidir con el perfil en BD).

## 4. (Opcional) Terminal C — otro frontend (Login “clásico”)

```powershell
cd "d:\8Vo Semestre\Diseño de proyecto (pilar)\Login\vision-login-users\Frontend"
npm install
npm run dev
```

Suele ser **[http://localhost:5173](http://localhost:5173)**. Ese login también llama a `http://localhost:8080/api/v1/auth/login`.

---

## Tabla de usuarios demo (después del seed SQL)


| Usuario (Username)  | Contraseña   | Rol a elegir en pantalla | Dashboard esperado |
| ------------------- | ------------ | ------------------------ | ------------------ |
| `admin.a1`          | `Sigcao2026` | `adminA1`                | Admin A1           |
| `admin.a2`          | `Sigcao2026` | `adminA2`                | Admin A2           |
| `optometrista.demo` | `Sigcao2026` | `optometrista`           | Optometrista       |
| `asesor.ventas`     | `Sigcao2026` | `asesorVentas`           | Asesor ventas      |
| `tecnico.taller`    | `Sigcao2026` | `tecnicoBiselado`        | Técnico biselado   |


Si el login dice **ROL_NO_CORRESPONDE**, el rol seleccionado no coincide con `Cat_Roles` del `Perfil_Laboral` de ese usuario.

---

## Problemas frecuentes


| Síntoma                       | Qué revisar                                                            |
| ----------------------------- | ---------------------------------------------------------------------- |
| `Communications link failure` | MySQL encendido, host/puerto, firewall, `DB_HOST` / `MYSQL_PASSWORD`.  |
| `Access denied`               | Usuario/contraseña MySQL.                                              |
| `Unknown database 'SIGCAO'`   | Crear la base o ajustar `DB_NAME`.                                     |
| Error Hibernate **validate**  | Tablas/columnas no coinciden con las entidades JPA del proyecto.       |
| CORS en navegador             | Backend en 8080; front en 5173/5174 (ya permitido en `WebCorsConfig`). |
