#!/usr/bin/env pwsh
<#
.SYNOPSIS
    Script de setup completo de Firebase para Devorador Cósmico.
    Ejecutar desde la raíz del proyecto: .\firebase\setup-firebase.ps1

.DESCRIPTION
    1. Verifica dependencias (Node, Firebase CLI)
    2. Instala dependencias de Cloud Functions
    3. Compila TypeScript
    4. Guía el login de Firebase y la selección de proyecto
    5. Despliega reglas de Firestore y Cloud Functions
#>

$ErrorActionPreference = "Stop"
$ROOT = Split-Path -Parent $MyInvocation.MyCommand.Path
$FUNCTIONS_DIR = Join-Path $ROOT "functions"

Write-Host ""
Write-Host "╔══════════════════════════════════════════════╗" -ForegroundColor Cyan
Write-Host "║   DEVORADOR CÓSMICO — Firebase Setup         ║" -ForegroundColor Cyan
Write-Host "╚══════════════════════════════════════════════╝" -ForegroundColor Cyan
Write-Host ""

# ── 1. Verificar Node ──────────────────────────────────────────────────────
Write-Host "▶ Verificando Node.js..." -ForegroundColor Yellow
$nodeVersion = node --version 2>&1
if ($LASTEXITCODE -ne 0) {
    Write-Host "  ✗ Node.js no encontrado. Instálalo desde https://nodejs.org" -ForegroundColor Red
    exit 1
}
Write-Host "  ✓ Node.js $nodeVersion" -ForegroundColor Green

# ── 2. Verificar / Instalar Firebase CLI ──────────────────────────────────
Write-Host "▶ Verificando Firebase CLI..." -ForegroundColor Yellow
$fbVersion = firebase --version 2>&1
if ($LASTEXITCODE -ne 0) {
    Write-Host "  Instalando Firebase CLI..." -ForegroundColor Yellow
    npm install -g firebase-tools
    $fbVersion = firebase --version 2>&1
}
Write-Host "  ✓ Firebase CLI $fbVersion" -ForegroundColor Green

# ── 3. Instalar dependencias de functions ─────────────────────────────────
Write-Host "▶ Instalando dependencias de Cloud Functions..." -ForegroundColor Yellow
Push-Location $FUNCTIONS_DIR
npm install --silent
Write-Host "  ✓ Dependencias instaladas" -ForegroundColor Green

# ── 4. Compilar TypeScript ────────────────────────────────────────────────
Write-Host "▶ Compilando TypeScript..." -ForegroundColor Yellow
npm run build
if ($LASTEXITCODE -ne 0) {
    Write-Host "  ✗ Error de compilación TypeScript" -ForegroundColor Red
    Pop-Location
    exit 1
}
Write-Host "  ✓ TypeScript compilado → lib/index.js" -ForegroundColor Green
Pop-Location

# ── 5. Login de Firebase ──────────────────────────────────────────────────
Write-Host ""
Write-Host "▶ Iniciando sesión en Firebase..." -ForegroundColor Yellow
Write-Host "  (Se abrirá el navegador para autenticarte con tu cuenta de Google)" -ForegroundColor Gray
Push-Location $ROOT
firebase login --no-localhost 2>&1
if ($LASTEXITCODE -ne 0) {
    Write-Host "  ✗ Error de login. Intenta: firebase login" -ForegroundColor Red
    Pop-Location
    exit 1
}
Write-Host "  ✓ Login exitoso" -ForegroundColor Green

# ── 6. Usar proyecto Firebase ─────────────────────────────────────────────
Write-Host ""
Write-Host "▶ Proyectos Firebase disponibles:" -ForegroundColor Yellow
firebase projects:list 2>&1

Write-Host ""
$projectId = Read-Host "  Escribe el ID de tu proyecto Firebase (ej: mi-proyecto-123)"
firebase use $projectId
if ($LASTEXITCODE -ne 0) {
    Write-Host "  ✗ Proyecto no encontrado: $projectId" -ForegroundColor Red
    Pop-Location
    exit 1
}
Write-Host "  ✓ Proyecto activo: $projectId" -ForegroundColor Green

# Actualizar .firebaserc con el ID real
$fireabaserc = @{ projects = @{ default = $projectId } } | ConvertTo-Json
Set-Content -Path (Join-Path $ROOT ".firebaserc") -Value $fireabaserc
Write-Host "  ✓ .firebaserc actualizado" -ForegroundColor Green

# ── 7. Desplegar reglas de Firestore ─────────────────────────────────────
Write-Host ""
Write-Host "▶ Desplegando reglas de Firestore..." -ForegroundColor Yellow
firebase deploy --only firestore:rules
if ($LASTEXITCODE -eq 0) {
    Write-Host "  ✓ Reglas de Firestore desplegadas" -ForegroundColor Green
} else {
    Write-Host "  ⚠ Aviso: las reglas no se pudieron desplegar automáticamente." -ForegroundColor Yellow
    Write-Host "    Ejecuta manualmente: firebase deploy --only firestore:rules" -ForegroundColor Gray
}

# ── 8. Desplegar Cloud Functions ──────────────────────────────────────────
Write-Host ""
Write-Host "▶ Desplegando Cloud Functions..." -ForegroundColor Yellow
Write-Host "  (Esto puede tardar 2-5 minutos la primera vez)" -ForegroundColor Gray
firebase deploy --only functions
if ($LASTEXITCODE -eq 0) {
    Write-Host "  ✓ Cloud Functions desplegadas" -ForegroundColor Green
} else {
    Write-Host "  ⚠ Error al desplegar Functions." -ForegroundColor Yellow
    Write-Host "    Verifica que tienes el plan Blaze (pay-as-you-go) activado." -ForegroundColor Gray
    Write-Host "    Luego ejecuta: firebase deploy --only functions" -ForegroundColor Gray
}

Pop-Location

# ── Resumen ───────────────────────────────────────────────────────────────
Write-Host ""
Write-Host "╔══════════════════════════════════════════════╗" -ForegroundColor Green
Write-Host "║   ✅ Setup de Firebase COMPLETADO             ║" -ForegroundColor Green
Write-Host "╚══════════════════════════════════════════════╝" -ForegroundColor Green
Write-Host ""
Write-Host "Próximos pasos:" -ForegroundColor Cyan
Write-Host "  1. Descarga google-services.json de Firebase Console"
Write-Host "     → Configuración del proyecto → Tus apps → Android"
Write-Host "     → Colócalo en: app/google-services.json"
Write-Host ""
Write-Host "  2. En Firebase Console habilita:"
Write-Host "     → Authentication: Anónimo + Google Sign-In"
Write-Host "     → Firestore Database (modo producción)"
Write-Host ""
Write-Host "  3. Abre Android Studio y compila el proyecto"
Write-Host ""
Write-Host "  Para ejecutar los emuladores localmente:"
Write-Host "  cd firebase && firebase emulators:start" -ForegroundColor Yellow

