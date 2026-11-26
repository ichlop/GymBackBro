# GymBro Desktop Application - JPackage Script
# This script creates an executable installer for Windows

$jarPath = "..\target\demo-0.0.1-SNAPSHOT.jar"
$appName = "GymBro"
$appVersion = "0.0.1"
$vendor = "GymBro"
$outputDir = ".\dist"
$javaHome = $env:JAVA_HOME

# Validate JAR exists
if (!(Test-Path $jarPath)) {
    Write-Error "JAR file not found: $jarPath"
    exit 1
}

# Check if JAVA_HOME is set
if ([string]::IsNullOrEmpty($javaHome)) {
    Write-Warning "JAVA_HOME not set. Attempting to find Java..."
    $javaExePath = Get-Command java -ErrorAction SilentlyContinue
    if ($null -eq $javaExePath) {
        Write-Error "Java not found in PATH and JAVA_HOME not set"
        exit 1
    }
    $javaHome = Split-Path (Split-Path $javaExePath.Source)
}

Write-Host "Using Java from: $javaHome" -ForegroundColor Green
Write-Host "JAR file: $jarPath" -ForegroundColor Green

# Create output directory
if (!(Test-Path $outputDir)) {
    New-Item -ItemType Directory -Path $outputDir | Out-Null
}

# Run jpackage
Write-Host "Building Windows executable..." -ForegroundColor Yellow

$jpackagePath = Join-Path $javaHome "bin\jpackage.exe"

if (!(Test-Path $jpackagePath)) {
    Write-Error "jpackage not found at: $jpackagePath"
    Write-Host "jpackage requires Java 14+ with jpackage module"
    exit 1
}

# Build command
$arguments = @(
    "--input", $outputDir,
    "--name", $appName,
    "--main-jar", (Split-Path $jarPath -Leaf),
    "--main-class", "com.example.DemoApplication",
    "--type", "exe",
    "--dest", $outputDir,
    "--vendor", $vendor,
    "--app-version", $appVersion,
    "--win-dir-chooser",
    "--win-menu",
    "--win-console"
)

# First, copy JAR to output directory
Copy-Item $jarPath $outputDir -Force
Write-Host "Copied JAR to $outputDir" -ForegroundColor Green

# Execute jpackage
Write-Host "Executing jpackage..." -ForegroundColor Yellow
& $jpackagePath @arguments

if ($LASTEXITCODE -eq 0) {
    Write-Host "✓ Executable created successfully!" -ForegroundColor Green
    Get-ChildItem $outputDir -Filter "*.exe" -ErrorAction SilentlyContinue | ForEach-Object {
        Write-Host "  Location: $($_.FullName)" -ForegroundColor Green
        Write-Host "  Size: $([math]::Round($_.Length / 1MB, 2)) MB" -ForegroundColor Green
    }
} else {
    Write-Error "jpackage failed with exit code: $LASTEXITCODE"
    exit $LASTEXITCODE
}
