[CmdletBinding(SupportsShouldProcess)]
param()

& (Join-Path $PSScriptRoot 'Sync-Models.ps1') -Model firecracker_normal @PSBoundParameters
