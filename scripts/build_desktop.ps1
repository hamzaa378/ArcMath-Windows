param(
    [switch]$Run,
    [switch]$Test,
    [string]$JdkHome = ''
)
$ErrorActionPreference = 'Stop'
. (Join-Path $PSScriptRoot 'resolve_jdk.ps1')
$jdk = Resolve-NovaCalcJdk -JdkHome $JdkHome
Write-Host "Using full JDK: $($jdk.Home)"
& ($jdk.Javac) -version
if ($LASTEXITCODE -ne 0) { throw 'JDK compiler could not start.' }

$root = (Resolve-Path (Join-Path $PSScriptRoot '..')).Path
$classes = Join-Path $root 'desktop\build\classes'
$dist = Join-Path $root 'desktop\dist'
New-Item -Force -ItemType Directory -Path $classes, $dist | Out-Null
Get-ChildItem -Path $classes -Filter '*.class' -Recurse | Remove-Item -Force
$src = @(
    Get-ChildItem (Join-Path $root 'app\src\main\java\com\novacalc\app\math') -Recurse -Filter '*.java'
    Get-Item (Join-Path $root 'app\src\main\java\com\novacalc\app\ui\CommercialKeypadLayout.java')
    Get-ChildItem (Join-Path $root 'desktop\src\main\java') -Recurse -Filter '*.java'
) | ForEach-Object { $_.FullName }
if ($src.Count -eq 0) { throw 'No Java source files found.' }
& ($jdk.Javac) --release 17 -encoding UTF-8 -d $classes @src
if ($LASTEXITCODE -ne 0) { throw 'Java compilation failed. A complete JDK 17 or later is required.' }

$jar = Join-Path $dist 'ArcMathStudio-Desktop-v4.26.0.jar'
& ($jdk.Jar) --create --file $jar --main-class com.novacalc.desktop.SwingLauncher -C $classes .
if ($LASTEXITCODE -ne 0) { throw 'JAR creation failed.' }
& ($jdk.Java) -jar $jar --self-test
if ($LASTEXITCODE -ne 0) { throw 'JAR self-test failed.' }
Write-Host "Built $jar"

if ($Test) {
    $testSrc = @('DesktopModelTest.java', 'DesktopModeServiceTest.java', 'V421DesktopParityTest.java', 'HardwareModeSessionTest.java', 'CrossProfileAndroidFlowTest.java', 'V422PhysicalKeyParityTest.java', 'V423WorkflowTest.java', 'V423StateStoreTest.java', 'V423ScalarWorkflowTest.java', 'V4231EnhancedParityTest.java', 'V4231EnhancedGuiSmokeTest.java', 'V4232ParityTest.java', 'V4233WindowsMenuTest.java', 'V4234WindowsHomeAndStatsTest.java', 'V4234HomeGuiTest.java', 'V4232GuiParityTest.java', 'SwingUiSmokeTest.java', 'ModeWorkspaceSmokeTest.java', 'V424PhysicalGraphInputTest.java', 'V4241ApkUiTest.java', 'V4242SelectorParityTest.java', 'V4243StatisticsParityTest.java', 'V4244ModeParityTest.java', 'V425Android42127PortTest.java', 'V425StudioGuiTest.java', 'V4251TableMenuParityTest.java', 'V426Android42134ParityTest.java', 'V426TableHeaderGuiTest.java') | ForEach-Object {
        Join-Path $root ('desktop\tests\' + $_)
    }
    & ($jdk.Javac) --release 17 -encoding UTF-8 -cp $classes -d $classes $testSrc
    if ($LASTEXITCODE -ne 0) { throw 'Test compilation failed.' }
    & ($jdk.Java) -cp $classes DesktopModelTest
    if ($LASTEXITCODE -ne 0) { throw 'Controller regression tests failed.' }
    & ($jdk.Java) -cp $classes DesktopModeServiceTest
    if ($LASTEXITCODE -ne 0) { throw 'Mode regression tests failed.' }
    & ($jdk.Java) -cp $classes V421DesktopParityTest
    if ($LASTEXITCODE -ne 0) { throw 'v4.21 profile/engine parity tests failed.' }
    & ($jdk.Java) -cp $classes HardwareModeSessionTest
    if ($LASTEXITCODE -ne 0) { throw 'LCD-mode and Statistics regression tests failed.' }
    & ($jdk.Java) -cp $classes com.novacalc.desktop.CrossProfileAndroidFlowTest
    if ($LASTEXITCODE -ne 0) { throw 'Three-profile Android mode-flow regressions failed.' }
    & ($jdk.Java) -cp $classes com.novacalc.desktop.V422PhysicalKeyParityTest
    if ($LASTEXITCODE -ne 0) { throw 'v4.22 physical-key regressions failed.' }
    & ($jdk.Java) -cp $classes com.novacalc.desktop.V423WorkflowTest
    if ($LASTEXITCODE -ne 0) { throw 'v4.23 Android Spreadsheet/Solver workflow tests failed.' }
    & ($jdk.Java) -cp $classes com.novacalc.desktop.V423StateStoreTest
    if ($LASTEXITCODE -ne 0) { throw 'v4.23 desktop persistence tests failed.' }
    & ($jdk.Java) -cp $classes com.novacalc.desktop.V423ScalarWorkflowTest
    if ($LASTEXITCODE -ne 0) { throw 'v4.23 ES CALC/SOLVE LCD workflow tests failed.' }
    & ($jdk.Java) -cp $classes com.novacalc.desktop.V4231EnhancedParityTest
    if ($LASTEXITCODE -ne 0) { throw 'Enhanced 4.26.0 parity regression failed.' }
    & ($jdk.Java) -cp $classes com.novacalc.desktop.V4232ParityTest
    if ($LASTEXITCODE -ne 0) { throw 'v4.26.0 Android Enhanced parity tests failed.' }
    & ($jdk.Java) -cp $classes com.novacalc.desktop.V4233WindowsMenuTest
    if ($LASTEXITCODE -ne 0) { throw 'v4.26.0 physical CW/ES/Enhanced submenu parity tests failed.' }
    & ($jdk.Java) -cp $classes com.novacalc.desktop.V4234WindowsHomeAndStatsTest
    if ($LASTEXITCODE -ne 0) { throw 'v4.26.0 HOME/ES Statistics state regressions failed.' }
    & ($jdk.Java) -cp $classes com.novacalc.desktop.V4234HomeGuiTest
    if ($LASTEXITCODE -ne 0) { throw 'v4.26.0 HOME/ES Statistics GUI regressions failed.' }
    & ($jdk.Java) -cp $classes com.novacalc.desktop.V4231EnhancedGuiSmokeTest
    if ($LASTEXITCODE -ne 0) { throw 'Enhanced 4.26.0 LCD GUI regression failed.' }
    & ($jdk.Java) -cp $classes com.novacalc.desktop.V4232GuiParityTest
    if ($LASTEXITCODE -ne 0) { throw 'v4.26.0 GUI parity tests failed.' }
    & ($jdk.Java) -cp $classes SwingUiSmokeTest
    if ($LASTEXITCODE -ne 0) { throw 'Physical calculator GUI smoke test failed.' }
    & ($jdk.Java) -cp $classes ModeWorkspaceSmokeTest
    if ($LASTEXITCODE -ne 0) { throw 'In-window mode navigation GUI regression failed.' }
    & ($jdk.Java) -cp $classes V4241ApkUiTest
    if ($LASTEXITCODE -ne 0) { throw 'v4.26.0 APK-style profile selector regression failed.' }
    & ($jdk.Java) -cp $classes com.novacalc.desktop.V4244ModeParityTest
    if ($LASTEXITCODE -ne 0) { throw 'v4.26.0 Equation/Spreadsheet/Distribution/Matrix/Vector parity tests failed.' }
    & ($jdk.Java) -cp $classes com.novacalc.desktop.V4243StatisticsParityTest
    if ($LASTEXITCODE -ne 0) { throw 'v4.26.0 CW Statistics CATALOG regression failed.' }
    & ($jdk.Java) -cp $classes com.novacalc.desktop.V4242SelectorParityTest
    if ($LASTEXITCODE -ne 0) { throw 'v4.26.0 Android mode selector parity test failed.' }
    & ($jdk.Java) -cp $classes com.novacalc.desktop.V424PhysicalGraphInputTest
    if ($LASTEXITCODE -ne 0) { throw 'v4.24 hardware-keypad graph input regression failed.' }
    & ($jdk.Java) -cp $classes com.novacalc.desktop.V425Android42127PortTest
    if ($LASTEXITCODE -ne 0) { throw 'Android 4.21.27 original ES setup and Advanced engine port failed.' }
    & ($jdk.Java) -cp $classes com.novacalc.desktop.V425StudioGuiTest
    if ($LASTEXITCODE -ne 0) { throw 'ArcMath Studio dashboard GUI acceptance failed.' }
    & ($jdk.Java) -Djava.awt.headless=true -cp $classes com.novacalc.desktop.V4251TableMenuParityTest
    if ($LASTEXITCODE -ne 0) { throw 'v4.26.0 Android-style LCD cell/menus parity failed.' }
}
if ($Run) {
    & ($jdk.Java) -jar $jar
    if ($LASTEXITCODE -ne 0) { throw 'Desktop launcher failed.' }
}
