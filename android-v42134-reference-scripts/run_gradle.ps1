param(
    [Parameter(ValueFromRemainingArguments=$true)]
    [string[]]$GradleArgs
)
$ErrorActionPreference = 'Stop'
$projectRoot = (Resolve-Path (Join-Path $PSScriptRoot '..')).Path
. (Join-Path $PSScriptRoot 'select_java.ps1')
$null = Select-NovaCalcJdk
# Fix the common "SDK location not found" failure at the source.
# Persist the valid SDK location for Android Studio as local.properties.
$androidSdk = ''
$existingProperties = Join-Path $projectRoot 'local.properties'
if ($env:ANDROID_HOME -and (Test-Path (Join-Path $env:ANDROID_HOME 'platforms\android-36\android.jar'))) {
    $androidSdk=$env:ANDROID_HOME
} elseif ($env:ANDROID_SDK_ROOT -and (Test-Path (Join-Path $env:ANDROID_SDK_ROOT 'platforms\android-36\android.jar'))) {
    $androidSdk=$env:ANDROID_SDK_ROOT
} elseif (Test-Path $existingProperties) {
    $line = Get-Content $existingProperties | Where-Object { $_ -match '^sdk.dir=' } | Select-Object -First 1
    if ($line) {
        $candidate=$line.Substring(8).Replace('\/','/').Replace('\\','\')
        if (Test-Path (Join-Path $candidate 'platforms\android-36\android.jar')) { $androidSdk=$candidate }
    }
}
if (-not $androidSdk -and $env:LOCALAPPDATA) {
    $candidate=Join-Path $env:LOCALAPPDATA 'Android\Sdk'
    if (Test-Path (Join-Path $candidate 'platforms\android-36\android.jar')) { $androidSdk=$candidate }
}
if (-not $androidSdk) {
    throw 'Android SDK Platform 36 could not be found. In Android Studio, use SDK Manager to install API 36 and set ANDROID_HOME to the SDK directory.'
}
$env:ANDROID_HOME=$androidSdk
$propertyValue=$androidSdk.Replace('\','/')
("sdk.dir="+$propertyValue) | Set-Content -Encoding ASCII -Path $existingProperties
Write-Host "Using Android SDK Platform 36 at $androidSdk"
$version = '8.11.1'
$cacheBase = if ($env:LOCALAPPDATA) { Join-Path $env:LOCALAPPDATA 'NovaCalcGradle' } else { Join-Path $env:TEMP 'NovaCalcGradle' }
$executable = Join-Path $cacheBase "gradle-$version\bin\gradle.bat"
if (-not (Test-Path $executable)) {
    New-Item -ItemType Directory -Force -Path $cacheBase | Out-Null
    $zip = Join-Path $cacheBase "gradle-$version-bin.zip"
    if (-not (Test-Path $zip)) {
        Write-Host "Downloading the official Gradle $version distribution from services.gradle.org..."
        try {
            Invoke-WebRequest -UseBasicParsing -Uri "https://services.gradle.org/distributions/gradle-$version-bin.zip" -OutFile $zip
        } catch {
            throw "Could not download Gradle $version. Check the internet connection, then retry. Details: $($_.Exception.Message)"
        }
    }
    Write-Host 'Unpacking Gradle distribution...'
    try { Expand-Archive -LiteralPath $zip -DestinationPath $cacheBase -Force }
    catch { Remove-Item -LiteralPath $zip -Force -ErrorAction SilentlyContinue; throw "Gradle ZIP extraction failed: $($_.Exception.Message)" }
}
if (-not (Test-Path $executable)) { throw "Missing Gradle executable: $executable" }
Push-Location $projectRoot
try {
    & $executable @GradleArgs
    $code=$LASTEXITCODE
} finally { Pop-Location }
exit $code
