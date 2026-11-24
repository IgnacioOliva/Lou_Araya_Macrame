# Inicia los 4 microservicios Spring Boot (SQLite) y el API Gateway en puerto 8080.
param(
    [switch]$ConfigurarAdbReverse
)

$ErrorActionPreference = "Stop"
$backendDir = Split-Path -Parent $MyInvocation.MyCommand.Path
$javaHome = "C:\Program Files\Java\jdk-21.0.12.1"
$gradleBat = Get-ChildItem "$env:USERPROFILE\.gradle\wrapper\dists\gradle-8.13-bin" -Recurse -Filter "gradle.bat" -ErrorAction SilentlyContinue |
    Select-Object -First 1 -ExpandProperty FullName

if (-not (Test-Path $javaHome)) {
    throw "No se encontró JDK 21 en $javaHome. Ajusta la variable `$javaHome."
}
if (-not $gradleBat) {
    throw "No se encontró gradle.bat (8.13) en el caché local de Gradle."
}

New-Item -ItemType Directory -Force -Path (Join-Path $backendDir "data") | Out-Null

$servicios = @(
    @{ Modulo = ":catalogo-service"; Puerto = 8081 },
    @{ Modulo = ":solicitudes-service"; Puerto = 8082 },
    @{ Modulo = ":usuarios-service"; Puerto = 8083 },
    @{ Modulo = ":comunicaciones-service"; Puerto = 8084 },
    @{ Modulo = ":api-gateway"; Puerto = 8080 }
)

foreach ($svc in $servicios) {
    $modulo = $svc.Modulo
    $puerto = $svc.Puerto
    Write-Host "Iniciando $modulo en puerto $puerto..." -ForegroundColor Cyan
    $cmd = "`$env:JAVA_HOME = '$javaHome'; Set-Location '$backendDir'; & '$gradleBat' ${modulo}:bootRun --console=plain"
    Start-Process powershell -ArgumentList "-NoExit", "-Command", $cmd
    Start-Sleep -Seconds 2
}

if ($ConfigurarAdbReverse) {
    $adb = Join-Path $env:LOCALAPPDATA "Android\Sdk\platform-tools\adb.exe"
    if (Test-Path $adb) {
        & $adb reverse tcp:8080 tcp:8080
        Write-Host "adb reverse tcp:8080 tcp:8080 configurado." -ForegroundColor Green
    } else {
        Write-Warning "No se encontró adb.exe en $adb"
    }
}

Write-Host "Gateway disponible en http://localhost:8080/" -ForegroundColor Green
