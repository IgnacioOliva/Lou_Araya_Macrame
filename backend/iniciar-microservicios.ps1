# Inicia Apache Kafka (KRaft local o Docker), los 4 microservicios Spring Boot (SQLite) y el API Gateway en puerto 8080.
param(
    [switch]$ConfigurarAdbReverse,
    [switch]$SinKafka
)

$ErrorActionPreference = "Stop"
$backendDir = Split-Path -Parent $MyInvocation.MyCommand.Path
$javaHome = "C:\Program Files\Java\jdk-21.0.12.1"

if (-not (Test-Path $javaHome)) {
    throw "No se encontro JDK 21 en $javaHome. Ajusta la variable `$javaHome."
}

$gradleCmd = (Get-Command gradle -ErrorAction SilentlyContinue | Select-Object -First 1 -ExpandProperty Source)
if (-not $gradleCmd) {
    $gradleCmd = Get-ChildItem "$env:USERPROFILE\.gradle\wrapper\dists" -Recurse -Filter "gradle.bat" -ErrorAction SilentlyContinue |
        Sort-Object FullName -Descending |
        Select-Object -First 1 -ExpandProperty FullName
}
if (-not $gradleCmd) {
    throw "No se encontro gradle en PATH ni en el cache local de Gradle."
}

New-Item -ItemType Directory -Force -Path (Join-Path $backendDir "data") | Out-Null

if (-not $SinKafka) {
    $kafkaLocalDir = Join-Path $backendDir "kafka"
    $kafkaBat = Join-Path $kafkaLocalDir "bin\windows\kafka-server-start.bat"
    $kafkaStorageBat = Join-Path $kafkaLocalDir "bin\windows\kafka-storage.bat"
    $kafkaConfig = Join-Path $kafkaLocalDir "config\kraft\server.properties"
    $dockerCmd = Get-Command docker -ErrorAction SilentlyContinue

    if (Test-Path $kafkaBat) {
        Write-Host "Iniciando Apache Kafka local (KRaft) en puerto 9092..." -ForegroundColor Yellow
        $metaFile = Join-Path $kafkaLocalDir "kraft-combined-logs\meta.properties"
        $kafkaCmd = @"
`$env:JAVA_HOME = '$javaHome'
`$env:PATH = '$javaHome\bin;' + `$env:PATH
Set-Location '$kafkaLocalDir'
if (-not (Test-Path '$metaFile')) {
    & '$kafkaStorageBat' format -t MkU3OEVBNTcwNTJENDM2Qk -c '$kafkaConfig' --ignore-formatted
}
& '$kafkaBat' '$kafkaConfig'
"@
        Start-Process powershell -ArgumentList "-NoExit", "-Command", $kafkaCmd
        Start-Sleep -Seconds 5
    } elseif ($dockerCmd) {
        Write-Host "Iniciando Apache Kafka mediante Docker Compose en puerto 9092..." -ForegroundColor Yellow
        Push-Location $backendDir
        try {
            & docker compose up -d kafka
        } finally {
            Pop-Location
        }
        Start-Sleep -Seconds 5
    } else {
        Write-Warning "No se encontro Apache Kafka local en '$kafkaLocalDir' ni Docker. Los microservicios arrancaran, pero los eventos Kafka quedaran en espera hasta levantar un broker en localhost:9092."
    }
}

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
    $cmd = "`$env:JAVA_HOME = '$javaHome'; Set-Location '$backendDir'; & '$gradleCmd' ${modulo}:bootRun --console=plain"
    Start-Process powershell -ArgumentList "-NoExit", "-Command", $cmd
    Start-Sleep -Seconds 2
}

if ($ConfigurarAdbReverse) {
    $adb = Join-Path $env:LOCALAPPDATA "Android\Sdk\platform-tools\adb.exe"
    if (Test-Path $adb) {
        & $adb reverse tcp:8080 tcp:8080
        Write-Host "adb reverse tcp:8080 tcp:8080 configurado." -ForegroundColor Green
    } else {
        Write-Warning "No se encontro adb.exe en $adb"
    }
}

Write-Host "Gateway disponible en http://localhost:8080/ (Kafka en localhost:9092)" -ForegroundColor Green
