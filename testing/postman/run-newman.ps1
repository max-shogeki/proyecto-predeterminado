$ErrorActionPreference = "Stop"
Set-Location $PSScriptRoot

if (-not (Get-Command node -ErrorAction SilentlyContinue)) {
    throw "Node.js no está instalado o no está agregado al PATH."
}
if (-not (Test-Path "node_modules")) {
    npm install
}
New-Item -ItemType Directory -Force -Path "reports" | Out-Null
npm run test:api
if ($LASTEXITCODE -ne 0) {
    throw "Newman terminó con errores. Revisa el resumen de la consola."
}
