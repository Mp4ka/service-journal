<#
.SYNOPSIS
    Запускает эмулятор в «холодном» режиме, ставит APK и открывает приложение.

.DESCRIPTION
    Помогает, когда Android Studio выдаёт «Couldn't terminate previous instance of app»
    или эмулятор сразу закрывается с сообщением «Idled to long, shutting down»:
    такая ошибка бывает при восстановлении устаревшего quick boot снапшота.
    Скрипт грузит AVD заново (-no-snapshot-load) и не трогает запущенный эмулятор.

.EXAMPLE
    .\tools\start-emulator.ps1
    .\tools\start-emulator.ps1 -Avd Gradebook
#>
param(
    [string]$Avd = "CyberSafe_Pixel",
    [string]$Apk = "",
    [string]$AndroidSdk = $(if ($env:ANDROID_HOME) { $env:ANDROID_HOME } else { "D:\AS SDK C" }),
    [int]$TimeoutSeconds = 420
)

$ErrorActionPreference = "Stop"

$adb = Join-Path $AndroidSdk "platform-tools\adb.exe"
$emulator = Join-Path $AndroidSdk "emulator\emulator.exe"

if (-not $Apk) {
    $candidates = @(
        (Join-Path $PSScriptRoot "..\app\build\outputs\apk\debug\app-debug.apk"),
        (Join-Path $PSScriptRoot "..\dist\ServiceJournal-sprint-1-debug.apk")
    )
    $Apk = $candidates | Where-Object { Test-Path $_ } | Select-Object -First 1
}

if (-not (Test-Path $adb)) { throw "Не найден adb: $adb" }
if (-not (Test-Path $emulator)) { throw "Не найден emulator: $emulator" }
if (-not $Apk -or -not (Test-Path $Apk)) {
    throw "Не найден APK. Соберите .\gradlew.bat assembleDebug и повторите."
}

function Test-DeviceOnline {
    $lines = & $adb devices 2>$null
    foreach ($line in $lines) {
        if ($line -match '^emulator-\d+\s+device$' -or $line -match '^\S+\s+device$') { return $true }
    }
    return $false
}

if (Test-DeviceOnline) {
    Write-Host "Эмулятор уже запущен - используем его." -ForegroundColor Yellow
} else {
    Write-Host "Запускаем $Avd (холодная загрузка)..." -ForegroundColor Cyan
    Start-Process -FilePath $emulator -ArgumentList @(
        "-avd", $Avd,
        "-no-snapshot-load",
        "-gpu", "auto",
        "-no-audio",
        "-no-boot-anim"
    ) | Out-Null
}

Write-Host "Ждём загрузку Android (до $TimeoutSeconds с)..." -ForegroundColor Cyan
$deadline = (Get-Date).AddSeconds($TimeoutSeconds)
$booted = $false
while ((Get-Date) -lt $deadline) {
    $boot = (& $adb shell getprop sys.boot_completed 2>$null) -join ""
    if ($boot -match "1") { $booted = $true; break }
    Start-Sleep -Seconds 3
}
if (-not $booted) {
    throw "Эмулятор не загрузился за $TimeoutSeconds с. Проверьте свободную память и запустите снова."
}

Write-Host "Устанавливаем APK: $([System.IO.Path]::GetFileName($Apk))" -ForegroundColor Cyan
& $adb install -r $Apk

Write-Host "Запускаем приложение..." -ForegroundColor Cyan
& $adb shell am start -n "com.example.servicejournal/.MainActivity" | Out-Null

$focus = (& $adb shell dumpsys window 2>$null) -join "`n"
if ($focus -match "com\.example\.servicejournal") {
    Write-Host "Готово: приложение открыто на $Avd." -ForegroundColor Green
} else {
    Write-Host "APK установлен, но окно приложения не в фокусе. Проверьте эмулятор." -ForegroundColor Yellow
}
