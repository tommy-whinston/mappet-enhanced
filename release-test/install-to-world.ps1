param(
    [Parameter(Mandatory = $true)]
    [string] $WorldPath
)

$ErrorActionPreference = 'Stop'

$source = Join-Path $PSScriptRoot 'world\mappet'
$destination = Join-Path $WorldPath 'mappet'

if (!(Test-Path $source))
{
    throw "Test files not found: $source"
}

New-Item -ItemType Directory -Force -Path (Join-Path $destination 'scripts') | Out-Null
New-Item -ItemType Directory -Force -Path (Join-Path $destination 'client_scripts') | Out-Null
New-Item -ItemType Directory -Force -Path (Join-Path $destination 'npcs') | Out-Null

Copy-Item -Recurse -Force (Join-Path $source 'scripts\*') (Join-Path $destination 'scripts')
Copy-Item -Recurse -Force (Join-Path $source 'client_scripts\*') (Join-Path $destination 'client_scripts')
Copy-Item -Recurse -Force (Join-Path $source 'npcs\*') (Join-Path $destination 'npcs')

Write-Host "Installed morph visibility test files into: $destination"
