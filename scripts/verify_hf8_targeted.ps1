# Compatibility entry point. Current source and tests are HF9.
param([string]$JdkHome='',[switch]$Gui)
& (Join-Path $PSScriptRoot 'verify_hf9_targeted.ps1') -JdkHome $JdkHome -Gui:$Gui
exit $LASTEXITCODE
