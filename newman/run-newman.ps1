param(
    [string]$BaseUrl = "http://localhost:8080",
    [string]$Collection = "postman/Biblio-TAPF.postman_collection.json",
    [string]$Environment = "postman/Biblio-TAPF.postman_environment.json",
    [string]$Data = "postman/datos-prestamos.csv",
    [switch]$Html
)

$ErrorActionPreference = "Stop"
$root = Split-Path -Parent $PSScriptRoot
Set-Location $root

if (-not (Get-Command npx -ErrorAction SilentlyContinue)) {
    throw "Node.js/npm no está instalado. Instala Node.js LTS y ejecuta 'npm install' en la raíz del proyecto."
}

$reportDir = Join-Path $root "newman/reportes"
New-Item -ItemType Directory -Force -Path $reportDir | Out-Null

$newmanArgs = @(
    "newman", "run", $Collection,
    "-e", $Environment,
    "-d", $Data,
    "--env-var", "baseUrl=$BaseUrl"
)

if ($Html) {
    $newmanArgs += @(
        "--reporters", "cli,htmlextra",
        "--reporter-htmlextra-export", (Join-Path $reportDir "newman-report.html")
    )
}
else {
    $newmanArgs += @(
        "--reporters", "cli,json,junit",
        "--reporter-json-export", (Join-Path $reportDir "newman-report.json"),
        "--reporter-junit-export", (Join-Path $reportDir "newman-junit.xml")
    )
}

Write-Host "Ejecutando Newman contra $BaseUrl ..." -ForegroundColor Cyan
& npx @newmanArgs
if ($LASTEXITCODE -ne 0) {
    Write-Host "Newman encontró fallos. Revisa newman/reportes/." -ForegroundColor Red
    exit $LASTEXITCODE
}

Write-Host "Pruebas de API completadas correctamente. Reportes en newman/reportes/." -ForegroundColor Green
