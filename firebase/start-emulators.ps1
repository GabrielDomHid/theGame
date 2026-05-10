#!/usr/bin/env pwsh
<#
.SYNOPSIS
    Configura JAVA_HOME para Java 21 y arranca los emuladores de Firebase.
    Ejecutar desde la carpeta firebase/ del proyecto.

.USAGE
    .\firebase\start-emulators.ps1
#>

# ── Forzar Java 21 ──────────────────────────────────────────────────────────
$jdk21Candidates = @(
    "C:\Program Files\Microsoft\jdk-21.0.11.10-hotspot",
    "C:\Program Files\Microsoft\jdk-21.0.10.9-hotspot",
    "C:\Program Files\Eclipse Adoptium\jdk-21*",
    "C:\Program Files\Java\jdk-21*"
)

$jdkFound = $null
foreach ($candidate in $jdk21Candidates) {
    $resolved = Get-Item $candidate -ErrorAction SilentlyContinue | Select-Object -First 1
    if ($resolved -and (Test-Path "$($resolved.FullName)\bin\java.exe")) {
        $jdkFound = $resolved.FullName
        break
    }
}

if (-not $jdkFound) {
    Write-Host "ERROR: No se encontro JDK 21. Instala desde: https://adoptium.net/" -ForegroundColor Red
    exit 1
}

$env:JAVA_HOME = $jdkFound
$env:PATH      = "$jdkFound\bin;$env:PATH"

Write-Host "JAVA_HOME = $env:JAVA_HOME" -ForegroundColor Green
& "$jdkFound\bin\java.exe" -version 2>&1 | Select-Object -First 1 | ForEach-Object { Write-Host "  $_" }

# ── Ir al directorio firebase ────────────────────────────────────────────────
$scriptDir = Split-Path -Parent $MyInvocation.MyCommand.Path
Set-Location $scriptDir

# ── Compilar functions si hay cambios ────────────────────────────────────────
Write-Host "Compilando Cloud Functions..." -ForegroundColor Yellow
Push-Location (Join-Path $scriptDir "functions")
npm run build 2>&1 | Select-Object -Last 3
Pop-Location

# ── Arrancar emuladores ──────────────────────────────────────────────────────
Write-Host ""
Write-Host "Arrancando emuladores Firebase..." -ForegroundColor Cyan
Write-Host "  Firestore : http://127.0.0.1:8080" -ForegroundColor Gray
Write-Host "  Auth      : http://127.0.0.1:9099" -ForegroundColor Gray
Write-Host "  Functions : http://127.0.0.1:5001" -ForegroundColor Gray
Write-Host "  UI        : http://127.0.0.1:4000" -ForegroundColor Gray
Write-Host ""
Write-Host "Para Android Emulator (AVD) usa IP: 10.0.2.2 en lugar de 127.0.0.1" -ForegroundColor Yellow
Write-Host "Pulsa Ctrl+C para detener" -ForegroundColor Gray
Write-Host ""

firebase emulators:start --only functions,firestore,auth --project demo-devorador

