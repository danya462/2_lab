$ErrorActionPreference = "Stop"

$projectRoot = Split-Path -Parent $MyInvocation.MyCommand.Path
$sourceDir = Join-Path $projectRoot "src\catchball"
$outputDir = Join-Path $projectRoot "out"
$classesDir = Join-Path $outputDir "classes"
$resourceTargetDir = Join-Path $classesDir "catchball"
$jarPath = Join-Path $projectRoot "CatchBall.jar"

$javacCandidates = @()
if ($env:JAVA_HOME) {
    $javacCandidates += (Join-Path $env:JAVA_HOME "bin\javac.exe")
}
$javacCandidates += @(
    "C:\Users\plekh\.jdks\openjdk-26\bin\javac.exe",
    "C:\Program Files\GIGA IDE\GIGA IDE CE 2025.1\jbr\bin\javac.exe",
    "C:\Program Files\JetBrains\GoLand 2025.3.1.1\jbr\bin\javac.exe"
)

$javacPath = $javacCandidates | Where-Object { Test-Path $_ } | Select-Object -First 1
if (-not $javacPath) {
    throw "javac.exe was not found. Install a JDK or an IDE with bundled JDK."
}

$jarCandidates = @()
if ($env:JAVA_HOME) {
    $jarCandidates += (Join-Path $env:JAVA_HOME "bin\jar.exe")
}
$jarCandidates += @(
    "C:\Users\plekh\.jdks\openjdk-26\bin\jar.exe",
    "C:\Program Files\GIGA IDE\GIGA IDE CE 2025.1\jbr\bin\jar.exe",
    "C:\Program Files\JetBrains\GoLand 2025.3.1.1\jbr\bin\jar.exe"
)

$jarToolPath = $jarCandidates | Where-Object { Test-Path $_ } | Select-Object -First 1
if (-not $jarToolPath) {
    throw "jar.exe was not found."
}

$javaFxJar = "C:\Program Files\Java\jre1.8.0_51\lib\ext\jfxrt.jar"
if (-not (Test-Path $javaFxJar)) {
    throw "JavaFX runtime jar was not found: $javaFxJar"
}

if (Test-Path $classesDir) {
    Remove-Item -LiteralPath $classesDir -Recurse -Force
}

New-Item -ItemType Directory -Force -Path $resourceTargetDir | Out-Null

$javaFiles = Get-ChildItem -Path $sourceDir -Filter "*.java" | Select-Object -ExpandProperty FullName
if (-not $javaFiles) {
    throw "No Java files were found in $sourceDir"
}

& $javacPath "--release" "8" "-cp" $javaFxJar "-d" $classesDir $javaFiles

Copy-Item -LiteralPath (Join-Path $sourceDir "game-view.fxml") `
          -Destination (Join-Path $resourceTargetDir "game-view.fxml") `
          -Force

if (Test-Path $jarPath) {
    Remove-Item -LiteralPath $jarPath -Force
}

Push-Location $classesDir
try {
    & $jarToolPath "--create" "--file" $jarPath "--main-class" "catchball.GameApplication" "."
}
finally {
    Pop-Location
}

Write-Host "Build completed: $jarPath"
