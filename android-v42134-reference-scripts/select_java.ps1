# Dot-source this file before running Gradle 8.11.1. It deliberately refuses Java 23+.
function Select-NovaCalcJdk {
    param([string]$RequestedPath='')
    $roots = New-Object System.Collections.Generic.List[string]
    if ($RequestedPath) { [void]$roots.Add($RequestedPath) }
    foreach ($value in @($env:NOVACALC_JDK17,$env:JDK17_HOME,$env:ANDROID_STUDIO_JDK,$env:JAVA_HOME)) {
        if ($value) { [void]$roots.Add($value) }
    }
    # Android Studio commonly bundles its own JBR 17 or 21; either works with Gradle 8.11.1.
    foreach ($path in @(
        "$env:ProgramFiles\Android\Android Studio\jbr",
        "$env:LOCALAPPDATA\Programs\Android Studio\jbr",
        "$env:ProgramFiles\Eclipse Adoptium\jdk-17*",
        "$env:ProgramFiles\Microsoft\jdk-17*",
        "$env:ProgramFiles\Java\jdk-17*",
        "$env:ProgramFiles\Eclipse Adoptium\jdk-21*",
        "$env:ProgramFiles\Microsoft\jdk-21*",
        "$env:USERPROFILE\.jdks\*17*",
        "$env:USERPROFILE\.jdks\*21*",
        "$env:ProgramFiles\Java\jdk-21*")) {
        if ($path -and (Test-Path $path)) {
            foreach ($item in @(Get-Item -Path $path -ErrorAction SilentlyContinue)) {
                if ($item.PSIsContainer) { [void]$roots.Add($item.FullName) }
            }
        }
    }
    $located = Get-Command javac -ErrorAction SilentlyContinue
    if ($located) { [void]$roots.Add((Split-Path -Parent (Split-Path -Parent $located.Source))) }
    $checked = @{}
    foreach ($root in $roots) {
        try {
            $root = [System.IO.Path]::GetFullPath($root.Trim('"'))
            $key = $root.ToLowerInvariant()
            if ($checked.ContainsKey($key)) { continue }
            $checked[$key] = $true
            $compiler = Join-Path $root 'bin\javac.exe'
            $java = Join-Path $root 'bin\java.exe'
            if (-not ((Test-Path $compiler) -and (Test-Path $java))) { continue }
            $info = (& $compiler -version 2>&1 | Out-String)
            if ($info -match 'javac\s+(\d+)') {
                $major = [int]$Matches[1]
                if ($major -ge 17 -and $major -le 22) {
                    $env:JAVA_HOME = $root
                    $env:Path = (Join-Path $root 'bin') + ';' + $env:Path
                    Write-Host "Using JDK $major from $root (Gradle 8.11.1 compatible)."
                    return $root
                }
            }
        } catch { continue }
    }
    throw @'
No suitable JDK found. Java 27 cannot run Gradle 8.11.1.
Install a full JDK 17 (Temurin) or use Android Studio's bundled JBR 17/21.
Then set NOVACALC_JDK17 to the JDK directory, for example:
  $env:NOVACALC_JDK17 = 'C:\Program Files\Eclipse Adoptium\jdk-17.0.17.10-hotspot'
  powershell.exe -ExecutionPolicy Bypass -File .\scripts\build_windows.ps1
You do NOT need to uninstall Java 27.
'@
}
