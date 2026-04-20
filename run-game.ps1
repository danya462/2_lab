$ErrorActionPreference = "Stop"

$projectRoot = Split-Path -Parent $MyInvocation.MyCommand.Path
$jarPath = Join-Path $projectRoot "CatchBall.jar"

$javawCandidates = @(
    "C:\Program Files\Java\jre1.8.0_51\bin\javaw.exe",
    "C:\ProgramData\Oracle\Java\javapath\javaw.exe"
)

$javaCandidates = @(
    "C:\Program Files\Java\jre1.8.0_51\bin\java.exe",
    "C:\ProgramData\Oracle\Java\javapath\java.exe"
)

$javaPath = $javaCandidates | Where-Object { Test-Path $_ } | Select-Object -First 1
if (-not $javaPath) {
    throw "java.exe was not found."
}

$javawPath = $javawCandidates | Where-Object { Test-Path $_ } | Select-Object -First 1

& (Join-Path $projectRoot "build-game.ps1")

if ($javawPath) {
    Start-Process -FilePath $javawPath -ArgumentList @("-jar", $jarPath) -WorkingDirectory $projectRoot
} else {
    & $javaPath "-jar" $jarPath
}
