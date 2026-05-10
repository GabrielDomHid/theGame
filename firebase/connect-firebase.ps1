#!/usr/bin/env pwsh
<#
.SYNOPSIS
    Script de CONEXIÓN al proyecto Firebase ya creado en Firebase Console.
    Ejecutar DESPUÉS de crear el proyecto en https://console.firebase.google.com

.USAGE
    .\firebase\connect-firebase.ps1 -ProjectId "tu-project-id"

    Si no pasan el parámetro, el script lo pedirá interactivamente.
#>

param(
    [string]$ProjectId = ""
)

$ErrorActionPreference = "Stop"
$ROOT = Split-Path -Parent $MyInvocation.MyCommand.Path
$FUNCTIONS_DIR = Join-Path $ROOT "functions"

Write-Host ""
Write-Host "╔══════════════════════════════════════════════╗" -ForegroundColor Cyan
Write-Host "║  DEVORADOR CÓSMICO — Conectar a Firebase     ║" -ForegroundColor Cyan
Write-Host "╚══════════════════════════════════════════════╝" -ForegroundColor Cyan
Write-Host ""

# ── 1. Pedir ProjectId si no se pasó ─────────────────────────────────────
if ($ProjectId -eq "") {
    Write-Host "  Proyectos disponibles en tu cuenta:" -ForegroundColor Yellow
    firebase projects:list 2>&1 | Where-Object { $_ -notmatch "DeprecationWarning|punycode" }
    Write-Host ""
    $ProjectId = Read-Host "  Escribe el ID del proyecto Firebase"
}

# ── 2. Activar proyecto ───────────────────────────────────────────────────
Write-Host "▶ Seleccionando proyecto: $ProjectId" -ForegroundColor Yellow
Push-Location $ROOT
firebase use $ProjectId 2>&1
if ($LASTEXITCODE -ne 0) {
    Write-Host "  ✗ Proyecto no encontrado: $ProjectId" -ForegroundColor Red
    Write-Host "    Asegúrate de que el proyecto existe en Firebase Console." -ForegroundColor Gray
    Pop-Location; exit 1
}
Write-Host "  ✓ Proyecto activo: $ProjectId" -ForegroundColor Green

# ── 3. Actualizar .firebaserc ─────────────────────────────────────────────
$firebaserc = @"
{
  "projects": {
    "default": "$ProjectId"
  }
}
"@
Set-Content -Path (Join-Path $ROOT ".firebaserc") -Value $firebaserc
Write-Host "  ✓ .firebaserc actualizado" -ForegroundColor Green

# ── 4. Compilar Cloud Functions ───────────────────────────────────────────
Write-Host ""
Write-Host "▶ Compilando Cloud Functions..." -ForegroundColor Yellow
Push-Location $FUNCTIONS_DIR
npm run build 2>&1
if ($LASTEXITCODE -ne 0) {
    Write-Host "  ✗ Error de compilacion" -ForegroundColor Red
    Pop-Location; Pop-Location; exit 1
}
Write-Host "  ✓ TypeScript compilado" -ForegroundColor Green
Pop-Location

# ── 5. Desplegar Firestore Rules ────────────────────────────────────────
Write-Host ""
Write-Host "▶ Desplegando reglas de Firestore..." -ForegroundColor Yellow
firebase deploy --only firestore:rules 2>&1
if ($LASTEXITCODE -eq 0) {
    Write-Host "  ✓ Reglas desplegadas" -ForegroundColor Green
} else {
    Write-Host "  ⚠ Fallo en reglas. Asegúrate de haber creado Firestore en la consola." -ForegroundColor Yellow
}

# ── 6. Desplegar Cloud Functions ──────────────────────────────────────────
Write-Host ""
Write-Host "▶ Desplegando Cloud Functions (puede tardar 3-5 min)..." -ForegroundColor Yellow
Write-Host "  NOTA: Necesitas el plan Blaze (gratuito hasta cierto uso)." -ForegroundColor Gray
firebase deploy --only functions 2>&1
if ($LASTEXITCODE -eq 0) {
    Write-Host "  ✓ Cloud Functions desplegadas" -ForegroundColor Green
} else {
    Write-Host "  ⚠ Fallo en Functions. Activa el plan Blaze en:" -ForegroundColor Yellow
    Write-Host "    https://console.firebase.google.com/project/$ProjectId/usage/details" -ForegroundColor Gray
}

Pop-Location

# ── 7. Listar functions desplegadas ──────────────────────────────────────
Write-Host ""
Write-Host "▶ Funciones desplegadas:" -ForegroundColor Yellow
firebase functions:list 2>&1 | Where-Object { $_ -notmatch "DeprecationWarning|punycode" }

# ── Resumen ───────────────────────────────────────────────────────────────
Write-Host ""
Write-Host "╔══════════════════════════════════════════════╗" -ForegroundColor Green
Write-Host "║  ✅ Firebase conectado y desplegado           ║" -ForegroundColor Green
Write-Host "╚══════════════════════════════════════════════╝" -ForegroundColor Green
Write-Host ""
Write-Host "Próximo paso OBLIGATORIO:" -ForegroundColor Red
Write-Host "  1. Ve a Firebase Console → Configuración del proyecto → Tus apps"
Write-Host "  2. Añade una app Android con package: com.cosmicdevour.thegame"
Write-Host "  3. Descarga google-services.json"
Write-Host "  4. Colócalo en: app\google-services.json"
Write-Host ""
Write-Host "Emuladores locales (para desarrollo sin gastar cuota):" -ForegroundColor Cyan
Write-Host "  cd firebase && firebase emulators:start" -ForegroundColor Yellow

