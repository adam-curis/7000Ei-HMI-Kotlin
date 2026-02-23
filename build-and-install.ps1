# Build and install Curis HMI debug APK on connected device/emulator.
# Requires: JDK 17+ (set JAVA_HOME or we try common paths).

$possibleJdks = @(
    $env:JAVA_HOME,
    "${env:ProgramFiles}\Android\Android Studio\jbr",
    "${env:ProgramFiles(x86)}\Android\Android Studio\jbr",
    "${env:LocalAppData}\Programs\Android Studio\jbr",
    "${env:ProgramFiles}\Java\jdk-17*",
    "${env:ProgramFiles}\Java\jdk-21*",
    "${env:ProgramFiles}\Eclipse Adoptium\jdk-17*",
    "C:\Program Files\Microsoft\jdk-17*"
)

$jdk = $null
foreach ($p in $possibleJdks) {
    if (-not $p) { continue }
    if ($p -match '\*') {
        $resolved = Get-Item $p -ErrorAction SilentlyContinue | Select-Object -First 1
        if ($resolved) { $jdk = $resolved.FullName; break }
    } elseif (Test-Path (Join-Path $p "bin\java.exe")) {
        $jdk = $p
        break
    }
}

if (-not $jdk) {
    Write-Host "JAVA_HOME is not set and no JDK found in common locations."
    Write-Host "This project requires JDK 17+ (Android Gradle Plugin 8.7 needs Java 11+)."
    Write-Host "Install JDK 17 from https://adoptium.net/ or use Android Studio's bundled JBR."
    Write-Host "Then set JAVA_HOME, e.g.: `$env:JAVA_HOME = 'C:\Program Files\Android\Android Studio\jbr'"
    exit 1
}

$env:JAVA_HOME = $jdk
Write-Host "Using JAVA_HOME=$env:JAVA_HOME"
Set-Location $PSScriptRoot
& .\gradlew.bat installDebug
exit $LASTEXITCODE
