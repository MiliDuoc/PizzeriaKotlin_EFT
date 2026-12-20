param([string]$Nombre = "Evidencia")
$ErrorActionPreference = "Stop"
Set-Location $PSScriptRoot
$adb = Join-Path $env:LOCALAPPDATA 'Android\Sdk\platform-tools\adb.exe'
if (-not (Test-Path $adb)) { throw "ADB no encontrado: $adb" }
$dispositivos = & $adb devices
if (-not ($dispositivos -match '\sdevice\s*$')) { throw "Enciende el emulador antes de capturar." }
$Nombre = $Nombre -replace '[^a-zA-Z0-9_-]', '_'
$nombreArchivo = "$Nombre.png"
$destino = Join-Path $PSScriptRoot "Evidencias_EFT\$nombreArchivo"
& $adb shell screencap -p "/sdcard/Download/$nombreArchivo" | Out-Null
& $adb pull "/sdcard/Download/$nombreArchivo" $destino
if ($LASTEXITCODE -ne 0) { throw "La captura no se pudo guardar." }
Write-Host "Captura guardada: $destino" -ForegroundColor Green
