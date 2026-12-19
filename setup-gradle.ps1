$ErrorActionPreference = 'Stop'
Set-Location $PSScriptRoot
if ((Test-Path 'gradle/wrapper/gradle-wrapper.jar') -and (Test-Path 'gradlew.bat') -and (Test-Path 'gradlew')) { Write-Host 'Gradle wrapper already present.'; exit 0 }
# Official versioned Gradle wrapper files; no administrator privileges needed.
$base = 'https://raw.githubusercontent.com/gradle/gradle/v8.11.1/'
$files = @('gradle/wrapper/gradle-wrapper.jar','gradlew','gradlew.bat')
foreach ($file in $files) {
    Write-Host "Downloading $file ..."
    $tmp = "$file.download"
    Invoke-WebRequest -UseBasicParsing -Uri ($base + $file) -OutFile $tmp
    Move-Item -Force $tmp $file
}
Write-Host 'Setup complete. Open this GameShelf folder in Android Studio.'
