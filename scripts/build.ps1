<#
    Thin wrapper: the real driver is scripts/build.py (cross platform, no Gradle).

    powershell -ExecutionPolicy Bypass -File scripts/build.ps1
    powershell -ExecutionPolicy Bypass -File scripts/build.ps1 -Sdk "D:\Android\Sdk" -Extra "--no-sign"
#>
param([string] $Sdk = "", [string[]] $Extra = @())

$ErrorActionPreference = "Stop"
$root = Split-Path -Parent $PSScriptRoot

$python = $null
foreach ($name in @("python.exe", "python3.exe", "py.exe")) {
    $cmd = Get-Command $name -ErrorAction SilentlyContinue
    if ($cmd) { $python = $cmd.Source; break }
}
if (-not $python) {
    $where = & where.exe python 2>$null
    if ($where) { $python = ($where | Select-Object -First 1) }
}
if (-not $python) { throw "python 3 not found on PATH; install Python 3 or call scripts/build.py directly" }

$scriptArgs = @((Join-Path $root "scripts/build.py"))
if ($Sdk) { $scriptArgs += @("--sdk", $Sdk) }
if ($Extra.Count -gt 0) { $scriptArgs += $Extra }

& $python @scriptArgs
exit $LASTEXITCODE
