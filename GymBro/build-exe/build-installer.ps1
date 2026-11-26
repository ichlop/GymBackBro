# GymBro Desktop Application - Windows Installer Builder
# This script attempts to create a professional Windows installer using jpackage

param(
    [ValidateSet("batch", "jpackage", "check")]
    [string]$Method = "check"
)

function Write-Header {
    param([string]$Text)
    Write-Host ""
    Write-Host "=" * 60 -ForegroundColor Cyan
    Write-Host $Text -ForegroundColor Cyan
    Write-Host "=" * 60 -ForegroundColor Cyan
    Write-Host ""
}

function Write-Success {
    param([string]$Text)
    Write-Host "✓ $Text" -ForegroundColor Green
}

function Write-Error-Custom {
    param([string]$Text)
    Write-Host "✗ $Text" -ForegroundColor Red
}

function Write-Warning-Custom {
    param([string]$Text)
    Write-Host "! $Text" -ForegroundColor Yellow
}

# Detect Java
function Find-JavaHome {
    # Try JAVA_HOME environment variable
    if ($env:JAVA_HOME -and (Test-Path $env:JAVA_HOME)) {
        return $env:JAVA_HOME
    }
    
    # Try common Corretto locations
    $correttoPath = "C:\Program Files\Amazon Corretto"
    if (Test-Path $correttoPath) {
        $jdkDirs = Get-ChildItem $correttoPath -Directory | Sort-Object Name -Descending
        if ($jdkDirs) {
            return $jdkDirs[0].FullName
        }
    }
    
    # Try common JDK locations
    $jdkPath = "C:\Program Files\Java"
    if (Test-Path $jdkPath) {
        $jdkDirs = Get-ChildItem $jdkPath -Directory | Where-Object { $_.Name -like "jdk*" } | Sort-Object Name -Descending
        if ($jdkDirs) {
            return $jdkDirs[0].FullName
        }
    }
    
    # Try PATH
    try {
        $javaExe = Get-Command java -ErrorAction SilentlyContinue
        if ($javaExe) {
            return Split-Path (Split-Path $javaExe.Source)
        }
    }
    catch {}
    
    return $null
}

function Check-Requirements {
    Write-Header "Checking System Requirements"
    
    # Check Java
    $javaHome = Find-JavaHome
    if (-not $javaHome) {
        Write-Error-Custom "Java not found"
        return $false
    }
    
    Write-Success "Java found at: $javaHome"
    
    # Check jpackage
    $jpackagePath = Join-Path $javaHome "bin\jpackage.exe"
    if (-not (Test-Path $jpackagePath)) {
        Write-Warning-Custom "jpackage not found (Java 14+ required with jpackage module)"
        Write-Warning-Custom "Recommended: Use 'batch' method instead with batch wrapper"
        return $false
    }
    
    Write-Success "jpackage found"
    
    # Check for WiX
    $wixPath = "C:\Program Files (x86)\WiX Toolset v3"
    if (-not (Test-Path $wixPath)) {
        Write-Warning-Custom "WiX Toolset not installed (required for .exe creation)"
        Write-Host "  Install from: https://wixtoolset.org/" -ForegroundColor DarkGray
        return $false
    }
    
    Write-Success "WiX Toolset found"
    
    # Check JAR
    $jarPath = "..\target\demo-0.0.1-SNAPSHOT.jar"
    if (-not (Test-Path $jarPath)) {
        Write-Error-Custom "JAR not found: $jarPath"
        Write-Host "  Build with: mvn clean package -DskipTests" -ForegroundColor DarkGray
        return $false
    }
    
    Write-Success "JAR found: $(Get-Item $jarPath | ForEach-Object {$_.Length / 1MB} )MB"
    
    return $true
}

function Build-Batch-Wrapper {
    Write-Header "Building Batch Wrapper Method"
    
    $jarPath = "..\target\demo-0.0.1-SNAPSHOT.jar"
    if (-not (Test-Path $jarPath)) {
        Write-Error-Custom "JAR not found: $jarPath"
        return $false
    }
    
    Write-Success "Using batch wrapper (GymBro.bat)"
    Write-Host ""
    Write-Host "Usage:" -ForegroundColor Green
    Write-Host "  1. Double-click GymBro.bat to launch the application"
    Write-Host "  2. Or create a shortcut on your desktop"
    Write-Host ""
    
    if (Test-Path "GymBro.bat") {
        Write-Success "GymBro.bat is ready to use!"
    }
    
    return $true
}

function Build-With-Jpackage {
    Write-Header "Building with jpackage"
    
    $javaHome = Find-JavaHome
    if (-not $javaHome) {
        Write-Error-Custom "Java not found"
        return $false
    }
    
    $jpackagePath = Join-Path $javaHome "bin\jpackage.exe"
    if (-not (Test-Path $jpackagePath)) {
        Write-Error-Custom "jpackage not found"
        return $false
    }
    
    $jarPath = "..\target\demo-0.0.1-SNAPSHOT.jar"
    if (-not (Test-Path $jarPath)) {
        Write-Error-Custom "JAR not found: $jarPath"
        return $false
    }
    
    # Prepare output directory
    if (-not (Test-Path "dist")) {
        New-Item -ItemType Directory -Path "dist" | Out-Null
    }
    
    Write-Host "Copying JAR file..." -ForegroundColor Yellow
    Copy-Item $jarPath "dist\" -Force
    
    Write-Host "Running jpackage..." -ForegroundColor Yellow
    $arguments = @(
        "--input", "dist",
        "--name", "GymBro",
        "--main-jar", "demo-0.0.1-SNAPSHOT.jar",
        "--main-class", "com.example.DemoApplication",
        "--type", "exe",
        "--dest", "dist",
        "--vendor", "GymBro",
        "--app-version", "0.0.1",
        "--win-dir-chooser",
        "--win-menu",
        "--win-console"
    )
    
    & $jpackagePath @arguments
    
    if ($LASTEXITCODE -eq 0) {
        Write-Success "jpackage completed successfully!"
        Get-ChildItem "dist" -Filter "*.exe" | ForEach-Object {
            Write-Host ""
            Write-Success "Executable created:"
            Write-Host "  Path: $($_.FullName)"
            Write-Host "  Size: $([math]::Round($_.Length / 1MB, 2)) MB"
        }
        return $true
    } else {
        Write-Error-Custom "jpackage failed"
        return $false
    }
}

# Main execution
Write-Header "GymBro Desktop Application - Installer Builder"

if ($Method -eq "check") {
    $hasReqs = Check-Requirements
    if ($hasReqs) {
        Write-Header "Recommendations"
        Write-Host "Both batch and jpackage methods are available:" -ForegroundColor Green
        Write-Host ""
        Write-Host "  Batch Method (Simple):" -ForegroundColor Cyan
        Write-Host "    ./build-installer.ps1 -Method batch" -ForegroundColor White
        Write-Host "    - No additional tools needed" -ForegroundColor DarkGray
        Write-Host "    - Creates wrapper around JAR" -ForegroundColor DarkGray
        Write-Host ""
        Write-Host "  jpackage Method (Professional):" -ForegroundColor Cyan
        Write-Host "    ./build-installer.ps1 -Method jpackage" -ForegroundColor White
        Write-Host "    - Creates Windows installer .exe" -ForegroundColor DarkGray
        Write-Host "    - Adds Start Menu shortcuts" -ForegroundColor DarkGray
        Write-Host "    - Bundles Java (larger file)" -ForegroundColor DarkGray
    } else {
        Write-Header "Available Options"
        Write-Host "Batch Method (Simple):" -ForegroundColor Green
        Write-Host "  ./build-installer.ps1 -Method batch" -ForegroundColor White
    }
} elseif ($Method -eq "batch") {
    Build-Batch-Wrapper
} elseif ($Method -eq "jpackage") {
    Build-With-Jpackage
}

Write-Host ""
