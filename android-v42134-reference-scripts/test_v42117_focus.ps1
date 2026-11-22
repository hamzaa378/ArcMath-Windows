param([switch]$IncludeInherited)
$ErrorActionPreference='Stop'
$root=(Resolve-Path (Join-Path $PSScriptRoot '..')).Path
Push-Location $root
try {
    . (Join-Path $PSScriptRoot 'select_java.ps1')
    $jdk=Select-NovaCalcJdk
    $javac=Join-Path $jdk 'bin\javac.exe'
    $java=Join-Path $jdk 'bin\java.exe'
    $out=Join-Path $root 'engine-tests\out'
    $ui=Join-Path $root 'engine-tests\android-stub-classes'
    New-Item -ItemType Directory -Force -Path $out,$ui | Out-Null

    $math=@(Get-ChildItem (Join-Path $root 'app\src\main\java\com\novacalc\app\math') -Filter '*.java' | ForEach-Object FullName)
    $newTests=@((Join-Path $root 'engine-tests\V42117FiveLabsTest.java'),(Join-Path $root 'engine-tests\V42116AdvancedIntegrationTest.java'))
    & $javac --release 17 -encoding UTF-8 -d $out @math @newTests
    if($LASTEXITCODE -ne 0){throw 'Math compilation failed'}
    & $java -cp $out V42117FiveLabsTest
    if($LASTEXITCODE -ne 0){throw 'v4.21.17 numerical tests failed'}
    & $java -cp $out V42116AdvancedIntegrationTest
    if($LASTEXITCODE -ne 0){throw 'Inherited v4.21.16 numerical tests failed'}

    $stubs=@(Get-ChildItem (Join-Path $root 'engine-tests\android-stubs') -Recurse -Filter '*.java' | ForEach-Object FullName)
    & $javac --release 17 -encoding UTF-8 -d $ui @stubs
    if($LASTEXITCODE -ne 0){throw 'Android stub compilation failed'}
    $sources=@(Get-ChildItem (Join-Path $root 'app\src\main\java') -Recurse -Filter '*.java' | ForEach-Object FullName)
    & $javac --release 17 -encoding UTF-8 -cp $ui -d $ui @sources
    if($LASTEXITCODE -ne 0){throw 'Production Java-source stub compile failed'}
    $uiTests=@((Join-Path $root 'engine-tests\V42117FiveLabsUiTest.java'),(Join-Path $root 'engine-tests\V42116SurfaceUiTest.java'))
    & $javac --release 17 -encoding UTF-8 -cp $ui -d $ui @uiTests
    if($LASTEXITCODE -ne 0){throw 'Android UI-test compilation failed'}
    & $java -cp $ui V42117FiveLabsUiTest
    if($LASTEXITCODE -ne 0){throw 'v4.21.17 UI tests failed'}
    & $java -cp $ui V42116SurfaceUiTest
    if($LASTEXITCODE -ne 0){throw 'Inherited v4.21.16 UI tests failed'}

    if($IncludeInherited) {
        $oldMath=@((Join-Path $root 'engine-tests\V42115ExactCasGeometryTest.java'))
        & $javac --release 17 -encoding UTF-8 -cp $out -d $out @oldMath
        if($LASTEXITCODE -ne 0){throw 'Inherited math compile failed'}
        & $java -cp $out V42115ExactCasGeometryTest
        if($LASTEXITCODE -ne 0){throw 'Inherited v4.21.15 math tests failed'}
    }
    $hashes=Get-Content (Join-Path $root 'docs\V4219_PHYSICAL_MODE_HASHES.sha256')
    foreach($line in $hashes) {
        $parts=$line -split '  ',2
        if($parts.Count -ne 2){throw "Invalid physical manifest line: $line"}
        $path=Join-Path $root ($parts[1] -replace '/','\')
        $actual=(Get-FileHash -LiteralPath $path -Algorithm SHA256).Hash.ToLowerInvariant()
        if($actual -ne $parts[0].ToLowerInvariant()) {throw "Protected physical source changed: $($parts[1])"}
    }
    Write-Host "PASS: $($hashes.Count) protected physical source files match the historical baseline"
    # Verify every current packaged file against the current release manifest.
    $fileManifest=Join-Path $root 'SOURCE_SHA256SUMS.txt'
    $count=0
    foreach($line in Get-Content $fileManifest){
        if($line -notmatch '^([0-9a-f]{64})  (.+)$') {throw 'Malformed source hash manifest'}
        $expected=$Matches[1];$relative=$Matches[2]
        if($relative.Contains('..')){throw "Unsafe manifest path: $relative"}
        $actual=(Get-FileHash -LiteralPath (Join-Path $root ($relative -replace '/','\')) -Algorithm SHA256).Hash.ToLowerInvariant()
        if($actual -ne $expected){throw "Source SHA mismatch: $relative"}
        $count++
    }
    Write-Host "PASS: $count current release source hashes verified"
    Write-Host 'PASS: v4.21.17 source/Android-stub gates (NOT native APK acceptance)'
} finally {Pop-Location}
