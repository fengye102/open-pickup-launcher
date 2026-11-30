<#
    Thin wrapper: the real driver is scripts/build.py (cross platform, no Gradle).
    powershell -ExecutionPolicy Bypass -File scripts/build.ps1 [-Sdk <path>]
#>
param([string] $Sdk = "", [string[]] $Extra = @())
$ErrorActionPreference = "Stop"
$root = Split-Path -Parent $PSScriptRoot
$args = @((Join-Path $root "scripts/build.py"))
if ($Sdk) { $args += @("--sdk", $Sdk) }
if ($Extra.Count -gt 0) { $args += $Extra }
& python @args
exit $LASTEXITCODE
