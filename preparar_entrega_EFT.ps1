$ErrorActionPreference = 'Stop'
Set-Location $PSScriptRoot

$sdk = Join-Path $env:LOCALAPPDATA 'Android\Sdk'
if (-not (Test-Path $sdk)) { throw "No se encontró el SDK. Abre Android Studio > SDK Manager." }
"sdk.dir=$($sdk -replace '\\','/')" | Set-Content -Path '.\local.properties' -Encoding ASCII

Write-Host 'Compilando APK y ejecutando pruebas unitarias...' -ForegroundColor Cyan
& .\gradlew.bat assembleDebug :datos:test :utilidades:test
if ($LASTEXITCODE -ne 0) { throw 'Gradle falló: corrige los errores antes de generar la entrega.' }

$apk = Join-Path $PSScriptRoot 'app\build\outputs\apk\debug\app-debug.apk'
if (-not (Test-Path $apk)) { throw "No se encontró el APK: $apk" }

$temporal = Join-Path $env:TEMP 'Pizzeria_EFT_Paquete'
Remove-Item $temporal -Recurse -Force -ErrorAction SilentlyContinue
$proyecto = Join-Path $temporal 'PizzeriaApp_EFT'
New-Item -ItemType Directory -Path $proyecto -Force | Out-Null

foreach ($modulo in @('app','datos','utilidades')) {
    $dir = Join-Path $proyecto $modulo
    New-Item -ItemType Directory -Path $dir -Force | Out-Null
    Copy-Item "$modulo\src" $dir -Recurse -Force
    Copy-Item "$modulo\build.gradle.kts" $dir -Force
    if (Test-Path "$modulo\.gitignore") { Copy-Item "$modulo\.gitignore" $dir -Force }
}
Copy-Item 'gradle' $proyecto -Recurse -Force
foreach ($archivo in @('.gitignore','build.gradle.kts','settings.gradle.kts','gradle.properties',
    'gradlew','gradlew.bat','README_EFT.md','GUION_VIDEO_EFT.docx',
    'capturar_pantalla_EFT.ps1','preparar_entrega_EFT.ps1')) {
    if (Test-Path $archivo) { Copy-Item $archivo $proyecto -Force }
}
if (Test-Path 'Evidencias_EFT') { Copy-Item 'Evidencias_EFT' $proyecto -Recurse -Force }
New-Item -ItemType Directory -Path (Join-Path $proyecto 'APK') | Out-Null
Copy-Item $apk (Join-Path $proyecto 'APK\PizzeriaApp_EFT_debug.apk') -Force

$destino = Join-Path (Split-Path $PSScriptRoot -Parent) 'PizzeriaApp_EFT_Entrega.zip'
if (Test-Path $destino) { Remove-Item $destino -Force }
Compress-Archive -Path $proyecto -DestinationPath $destino -Force
Write-Host "LISTO: $destino" -ForegroundColor Green
Write-Host 'Recuerda enviar el video de 5 a 10 minutos por Kaltura desde el AVA.' -ForegroundColor Yellow
