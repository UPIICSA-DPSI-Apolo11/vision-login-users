#!/usr/bin/env pwsh
# Script para ejecutar Login Service con BD H2 (en memoria)

Write-Host "========================================" -ForegroundColor Green
Write-Host "Iniciando Servicio Asesor de Ventas con H2" -ForegroundColor Green
Write-Host "========================================" -ForegroundColor Green
Write-Host ""

Write-Host "🗄️  Base de datos: H2 (en memoria)" -ForegroundColor Cyan
Write-Host "🌐 URL: http://localhost:8081/api/limbo" -ForegroundColor Cyan
Write-Host "📊 Swagger UI: http://localhost:8081/api/limbo/swagger-ui.html" -ForegroundColor Cyan
Write-Host "🔍 H2 Console: http://localhost:8081/api/limbo/h2-console" -ForegroundColor Cyan
Write-Host ""

Write-Host "Credenciales de prueba:" -ForegroundColor Yellow
Write-Host "  Username: optometrista.demo" -ForegroundColor Gray
Write-Host "  Username: asesor.demo" -ForegroundColor Gray
Write-Host "  Username: tecnico.demo" -ForegroundColor Gray
Write-Host "  Password: Cambiar123" -ForegroundColor Gray
Write-Host ""

$projectRoot = Get-Location
$backendPath = Join-Path $projectRoot "Backend"

if (-not (Test-Path $backendPath)) {
    Write-Host "❌ Error: No se encontró el directorio Backend" -ForegroundColor Red
    Write-Host "Ejecute este script desde la raíz del proyecto" -ForegroundColor Red
    exit 1
}

Set-Location $backendPath

Write-Host "📦 Compilando..." -ForegroundColor Cyan
& .\mvnw.cmd clean compile -q

if ($LASTEXITCODE -ne 0) {
    Write-Host "❌ Error durante la compilación" -ForegroundColor Red
    exit 1
}

Write-Host "✅ Compilación exitosa" -ForegroundColor Green
Write-Host ""
Write-Host "🚀 Iniciando servidor..." -ForegroundColor Green
Write-Host ""

& .\mvnw.cmd spring-boot:run "-Dspring-boot.run.arguments=--spring.profiles.active=h2"

Set-Location $projectRoot
