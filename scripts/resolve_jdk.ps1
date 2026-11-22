# Resolve a full Windows JDK, not Oracle's javapath shims (which may expose
# java.exe and javac.exe but omit jar.exe and jpackage.exe).
function Resolve-NovaCalcJdk {
    [CmdletBinding()]
    param(
        [string]$JdkHome = '',
        [switch]$RequireJpackage
    )

    $candidateHomes = New-Object 'System.Collections.Generic.List[string]'
    # Avoid the built-in, read-only $HOME automatic variable (names are case-insensitive).
    function Add-Candidate([string]$candidatePath) {
        if (-not [string]::IsNullOrWhiteSpace($candidatePath)) {
            [void]$candidateHomes.Add($candidatePath.Trim('"'))
        }
    }

    # An explicit selection must be respected, including when it is invalid.
    if ($JdkHome -ne '') {
        Add-Candidate $JdkHome
    } else {
        Add-Candidate $env:JAVA_HOME

        foreach ($name in @('jar.exe', 'jpackage.exe', 'javac.exe')) {
            $cmd = Get-Command $name -ErrorAction SilentlyContinue
            if ($null -ne $cmd -and $null -ne $cmd.Source) {
                Add-Candidate (Split-Path (Split-Path $cmd.Source -Parent) -Parent)
            }
        }

        # Registry entries often point to the real Oracle JDK despite javapath.
        foreach ($key in @(
            'HKLM:\SOFTWARE\JavaSoft\JDK',
            'HKLM:\SOFTWARE\JavaSoft\Java Development Kit',
            'HKLM:\SOFTWARE\WOW6432Node\JavaSoft\JDK',
            'HKLM:\SOFTWARE\WOW6432Node\JavaSoft\Java Development Kit'
        )) {
            $base = Get-ItemProperty -Path $key -ErrorAction SilentlyContinue
            if ($null -ne $base) { Add-Candidate $base.JavaHome }
            foreach ($subkey in @(Get-ChildItem -Path $key -ErrorAction SilentlyContinue)) {
                $entry = Get-ItemProperty -Path $subkey.PSPath -ErrorAction SilentlyContinue
                if ($null -ne $entry) { Add-Candidate $entry.JavaHome }
            }
        }

        $roots = @()
        if ($env:ProgramFiles) {
            $roots += @(
                (Join-Path $env:ProgramFiles 'Java'),
                (Join-Path $env:ProgramFiles 'Eclipse Adoptium'),
                (Join-Path $env:ProgramFiles 'Microsoft'),
                (Join-Path $env:ProgramFiles 'Amazon Corretto'),
                (Join-Path $env:ProgramFiles 'Zulu'),
                (Join-Path $env:ProgramFiles 'BellSoft')
            )
        }
        if (${env:ProgramFiles(x86)}) {
            $roots += (Join-Path ${env:ProgramFiles(x86)} 'Java')
        }
        if ($env:LOCALAPPDATA) {
            $roots += @(
                (Join-Path $env:LOCALAPPDATA 'Programs\Eclipse Adoptium'),
                (Join-Path $env:LOCALAPPDATA 'Programs\Microsoft')
            )
        }
        if ($env:USERPROFILE) { $roots += (Join-Path $env:USERPROFILE '.jdks') }

        foreach ($folder in $roots) {
            if (-not (Test-Path -LiteralPath $folder -PathType Container)) { continue }
            # Sort newest first within each vendor directory.
            foreach ($item in @(Get-ChildItem -LiteralPath $folder -Directory -ErrorAction SilentlyContinue | Sort-Object Name -Descending)) {
                Add-Candidate $item.FullName
            }
        }
    }

    $seen = @{}
    $missing = @('java.exe', 'javac.exe', 'jar.exe')
    if ($RequireJpackage) { $missing += 'jpackage.exe' }
    foreach ($candidatePath in $candidateHomes) {
        $normalized = $candidatePath.TrimEnd('\', '/')
        if ($seen.ContainsKey($normalized.ToLowerInvariant())) { continue }
        $seen[$normalized.ToLowerInvariant()] = $true
        $bin = Join-Path $normalized 'bin'
        if (-not (Test-Path -LiteralPath $bin -PathType Container)) { continue }
        $complete = $true
        foreach ($exe in $missing) {
            if (-not (Test-Path -LiteralPath (Join-Path $bin $exe) -PathType Leaf)) {
                $complete = $false
                break
            }
        }
        if ($complete) {
            return [pscustomobject]@{
                Home = $normalized
                Java = (Join-Path $bin 'java.exe')
                Javac = (Join-Path $bin 'javac.exe')
                Jar = (Join-Path $bin 'jar.exe')
                Jpackage = (Join-Path $bin 'jpackage.exe')
            }
        }
    }

    $requirements = if ($RequireJpackage) { 'java.exe, javac.exe, jar.exe and jpackage.exe' } else { 'java.exe, javac.exe and jar.exe' }
    $description = if ($JdkHome -ne '') { "Selected JdkHome: $JdkHome" } else { "JAVA_HOME: $env:JAVA_HOME" }
    throw @"
Cannot locate a complete JDK containing $requirements.
$description
Your java/javac commands may resolve to Oracle's javapath shims rather than a full JDK bin folder.
Install a complete JDK 17 or 21 (Temurin or Oracle), or supply its actual install folder:
  .\scripts\package_windows.ps1 -JdkHome 'C:\Program Files\Java\jdk-27'
Change the folder above to the one containing bin\jar.exe and bin\jpackage.exe.
"@
}
