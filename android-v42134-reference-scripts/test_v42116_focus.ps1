param([switch]$IncludeInherited)
$ErrorActionPreference = 'Stop'
$root = (Resolve-Path (Join-Path $PSScriptRoot '..')).Path
Push-Location $root
try {
    if ($IncludeInherited) {
        & powershell.exe -NoProfile -ExecutionPolicy Bypass -File (Join-Path $PSScriptRoot 'test_v42115_focus.ps1') -IncludeInherited
        if ($LASTEXITCODE -ne 0) { throw 'Inherited v4.21.11–15 source gate failed' }
    }
    . (Join-Path $PSScriptRoot 'select_java.ps1')
    $jdk = Select-NovaCalcJdk
    $javac = Join-Path $jdk 'bin\javac.exe'
    $java = Join-Path $jdk 'bin\java.exe'
    $out = Join-Path $root 'engine-tests\out'
    $ui = Join-Path $root 'engine-testsndroid-stub-classes'
    New-Item -ItemType Directory -Force -Path $out,$ui | Out-Null
    $math = @(Get-ChildItem (Join-Path $root 'app\src\main\java\com
ovacalcpp\math') -Filter '*.java' | ForEach-Object FullName)
    & $javac --release 17 -encoding UTF-8 -d $out @math (Join-Path $root 'engine-tests\V42116AdvancedIntegrationTest.java')
    if($LASTEXITCODE -ne 0){throw 'Advanced math source compile failed'}
    & $java -cp $out V42116AdvancedIntegrationTest
    if($LASTEXITCODE -ne 0){throw 'Advanced math regressions failed'}
    $stubs = @(Get-ChildItem (Join-Path $root 'engine-testsndroid-stubs') -Recurse -Filter '*.java' | ForEach-Object FullName)
    & $javac --release 17 -encoding UTF-8 -d $ui @stubs
    if($LASTEXITCODE -ne 0){throw 'Android API test stubs failed'}
    $sources = @(Get-ChildItem (Join-Path $root 'app\src\main\java') -Recurse -Filter '*.java' | ForEach-Object FullName)
    & $javac --release 17 -encoding UTF-8 -cp $ui -d $ui @sources
    if($LASTEXITCODE -ne 0){throw 'Android Java source stub compile failed'}
    & $javac --release 17 -encoding UTF-8 -cp $ui -d $ui (Join-Path $root 'engine-tests\V42116SurfaceUiTest.java')
    if($LASTEXITCODE -ne 0){throw 'Android UI test compile failed'}
    & $java -cp $ui V42116SurfaceUiTest
    if($LASTEXITCODE -ne 0){throw 'Android UI assertions failed'}
    $hashes=Get-Content (Join-Path $root 'docs\V4219_PHYSICAL_MODE_HASHES.sha256')
    foreach($line in $hashes){
        $parts=$line -split '  ',2
        $actual=(Get-FileHash -LiteralPath (Join-Path $root ($parts[1] -replace '/', '')) -Algorithm SHA256).Hash.ToLowerInvariant()
        if($actual -ne $parts[0].ToLowerInvariant()){throw "Protected physical-mode file differs: $($parts[1])"}
    }
    & $java -version
    Write-Host "PASS: $($hashes.Count) physical-mode source components preserved"
    Write-Host 'PASS: v4.21.16 Advanced-only focused acceptance gate'
    Write-Host 'NOT VERIFIED: native Android APK build, device acceptance, complete historical suite'
} finally {Pop-Location}
