# GymBro - Create Desktop Shortcut
# This script creates a desktop shortcut for GymBro

$desktopPath = [Environment]::GetFolderPath("Desktop")
$scriptDir = Split-Path -Parent $MyInvocation.MyCommand.Path
$batFile = Join-Path $scriptDir "GymBro.bat"
$vbsFile = Join-Path $scriptDir "GymBro.vbs"
$shortcutPath = Join-Path $desktopPath "GymBro.lnk"

if (-not (Test-Path $batFile)) {
    Write-Host "Error: GymBro.bat not found at $batFile" -ForegroundColor Red
    exit 1
}

# Create shortcut
$shell = New-Object -ComObject WScript.Shell
$shortcut = $shell.CreateShortcut($shortcutPath)
$shortcut.TargetPath = $batFile
$shortcut.WorkingDirectory = $scriptDir
$shortcut.Description = "GymBro - Gym Management System"
$shortcut.Save()

Write-Host "✓ Desktop shortcut created successfully!" -ForegroundColor Green
Write-Host "  Location: $shortcutPath" -ForegroundColor Green
Write-Host ""
Write-Host "You can now double-click the shortcut to launch GymBro" -ForegroundColor Cyan
