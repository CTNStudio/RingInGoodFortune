[CmdletBinding(SupportsShouldProcess, DefaultParameterSetName = 'Selected')]
param(
    [Parameter(Mandatory, Position = 0, ParameterSetName = 'Selected')]
    [string[]] $Model,

    [Parameter(Mandatory, ParameterSetName = 'All')]
    [switch] $All,

    [string[]] $Texture = @(),
    [string[]] $Animation = @()
)

$ErrorActionPreference = 'Stop'

$sourceProject = (Resolve-Path -LiteralPath (Join-Path $PSScriptRoot '../../../..')).Path
$workspace = Split-Path -Parent $sourceProject
$prefix = (Split-Path -Leaf $sourceProject) -replace '1[.]21[.]1_NeoForge$', ''
$assetDirectory = 'src/main/resources/assets/yearecho'
$sourceAssets = (Resolve-Path -LiteralPath (Join-Path $sourceProject $assetDirectory)).Path
$forgeAssets = (Resolve-Path -LiteralPath (Join-Path $workspace "${prefix}1.20.1_Forge/$assetDirectory")).Path
$neoForgeAssets = (Resolve-Path -LiteralPath (Join-Path $workspace "${prefix}26.1.2_NeoForge/$assetDirectory")).Path

# Map each source asset to its path in NeoForge 26.1.2. Forge uses the source paths.
$resources = [ordered]@{}
$texturePaths = [System.Collections.Generic.List[string]]::new()
$animationPaths = [System.Collections.Generic.List[string]]::new()

function Assert-ResourcePath([string] $Path) {
    if ($Path -cnotmatch '\A[a-z0-9_.-]+(/[a-z0-9_.-]+)*\z' -or ($Path -split '/') -contains '.' -or ($Path -split '/') -contains '..') {
        throw "Invalid resource path: $Path"
    }
}

function Add-VanillaModel([string] $Name) {
    Assert-ResourcePath $Name
    $relativePath = "models/$Name.json"
    if ($resources.Contains($relativePath)) {
        return
    }

    $definition = Get-Content -LiteralPath (Join-Path $sourceAssets $relativePath) -Raw -Encoding UTF8 | ConvertFrom-Json
    if ($definition.loader) {
        throw "Use the version-specific model workflow for $relativePath (loader: $($definition.loader))."
    }
    $resources[$relativePath] = $relativePath

    foreach ($entry in $definition.textures.PSObject.Properties) {
        if ($entry.Value -cmatch '^yearecho:(.+)$') {
            $texturePaths.Add($Matches[1])
        }
    }
    if ($definition.parent -cmatch '^yearecho:(.+)$') {
        $parent = $Matches[1]
        Assert-ResourcePath $parent
        if (Test-Path -LiteralPath (Join-Path $sourceAssets "models/$parent.json") -PathType Leaf) {
            Add-VanillaModel $parent
        }
    }
}

function Convert-GeoLocators([string] $SourceFile, [string] $RelativePath) {
    $model = Get-Content -LiteralPath $SourceFile -Raw -Encoding UTF8 | ConvertFrom-Json
    $changed = $false

    foreach ($geometry in $model.'minecraft:geometry') {
        $rootLocators = @($geometry.bones | Where-Object {
            -not $_.parent -and $_.locators -and $_.locators.PSObject.Properties.Name
        })
        if ($rootLocators.Count -eq 0) {
            continue
        }

        $boneNames = [System.Collections.Generic.HashSet[string]]::new([StringComparer]::Ordinal)
        foreach ($bone in $geometry.bones) {
            $null = $boneNames.Add($bone.name)
        }

        # GeckoLib 5.5.3 registers locators on top-level bones twice.
        $geometry.bones = @(
            foreach ($bone in $geometry.bones) {
                if ($rootLocators -contains $bone) {
                    $rootName = "$($bone.name)_locator_root"
                    while (-not $boneNames.Add($rootName)) {
                        $rootName += '_'
                    }

                    [ordered]@{ name = $rootName; pivot = @(0, 0, 0) }
                    $child = [ordered]@{ name = $bone.name; parent = $rootName }
                    foreach ($property in $bone.PSObject.Properties) {
                        if ($property.Name -notin 'name', 'parent') {
                            $child[$property.Name] = $property.Value
                        }
                    }
                    $child
                } else {
                    $bone
                }
            }
        )
        $changed = $true
    }

    if ($changed) {
        $model
    }
}

if ($All) {
    $Model = @(
        Get-ChildItem -LiteralPath (Join-Path $sourceAssets 'geo') -Recurse -File -Filter '*.geo.json' |
            ForEach-Object { $_.FullName.Substring($sourceAssets.Length + 1).Replace('\', '/') -replace '\.geo\.json$', '' }
        Get-ChildItem -LiteralPath (Join-Path $sourceAssets 'models') -Recurse -File -Filter '*.json' |
            ForEach-Object { $_.FullName.Substring($sourceAssets.Length + 1).Replace('\', '/') -replace '\.json$', '' }
    )
}

$fireworks = @{
    'firecracker_normal' = 'geo/entity/firecracker/normal'
    'firecracker_large' = 'geo/entity/firecracker/large'
    'firecracker_chain' = 'geo/entity/firecracker/chain'
    'firecracker_two_stage' = 'geo/entity/firecracker/two_stage'
    'firework_tube_normal' = 'geo/entity/firework/tube/normal'
    'firework_tube_large' = 'geo/entity/firework/tube/large'
    'firework_tube_long' = 'geo/entity/firework/tube/long'
    'firework_rocket' = 'geo/entity/firework/rocket'
}
$refreshLocators = $false
foreach ($name in $Model) {
    if ($fireworks.ContainsKey($name)) {
        $name = $fireworks[$name]
    }
    Assert-ResourcePath $name
    if (-not $name.Contains('/')) {
        $name = "geo/entity/$name"
    }
    if (-not $name.StartsWith('geo/')) {
        Add-VanillaModel ($name -replace '^models/', '')
        continue
    }

    $geometry = $name.Substring('geo/'.Length)
    if ($geometry -match '^entity/(firecracker|firework)/') {
        $refreshLocators = $true
        $itemTexture = $geometry -replace '^entity/', 'item/'
        if (Test-Path -LiteralPath (Join-Path $sourceAssets "textures/$itemTexture.png") -PathType Leaf) {
            $texturePaths.Add($itemTexture)
        }
    }
    $resources["geo/$geometry.geo.json"] = "geckolib/models/$geometry.json"
    if (Test-Path -LiteralPath (Join-Path $sourceAssets "textures/geo/$geometry.png") -PathType Leaf) {
        $texturePaths.Add("geo/$geometry")
    }
    if ($geometry -eq 'entity/firecracker/normal') {
        $texturePaths.Add('geo/entity/firecracker/match')
        $texturePaths.Add('item/firecracker/match')
    }
    if (Test-Path -LiteralPath (Join-Path $sourceAssets "animations/$geometry.animation.json") -PathType Leaf) {
        $animationPaths.Add($geometry)
    }
}

if ($refreshLocators) {
    $options = if ($WhatIfPreference) { @('--check') } else { @() }
    & python -BX utf8 (Join-Path $PSScriptRoot 'firework_locators.py') @options
    if ($LASTEXITCODE) { throw 'Could not extract firework locators' }
    $resources['firework_locators.json'] = 'firework_locators.json'
}

foreach ($name in $texturePaths.ToArray() + $Texture) {
    Assert-ResourcePath $name
    $relativePath = "textures/$name.png"
    $resources[$relativePath] = $relativePath
    $metadataPath = "$relativePath.mcmeta"
    if (Test-Path -LiteralPath (Join-Path $sourceAssets $metadataPath) -PathType Leaf) {
        $resources[$metadataPath] = $metadataPath
    }
}
foreach ($name in $animationPaths.ToArray() + $Animation) {
    Assert-ResourcePath $name
    $resources["animations/$name.animation.json"] = "geckolib/animations/$name.json"
}

$pendingCopies = @(
    foreach ($resource in $resources.GetEnumerator()) {
        $sourceFile = Join-Path $sourceAssets $resource.Key
        $sourceHash = (Get-FileHash -LiteralPath $sourceFile).Hash
        $neoForgeModel = $null
        if ($resource.Key.StartsWith('geo/')) {
            $neoForgeModel = Convert-GeoLocators $sourceFile $resource.Key
        }
        $destinations = @(
            Join-Path $forgeAssets $resource.Key
            Join-Path $neoForgeAssets $resource.Value
        )
        foreach ($destination in $destinations) {
            $convertedModel = $null
            if ($destination -eq $destinations[1]) {
                $convertedModel = $neoForgeModel
            }
            if (Test-Path -LiteralPath $destination -PathType Container) {
                throw "Expected a file path, found a directory at $destination"
            }
            if (Test-Path -LiteralPath $destination -PathType Leaf) {
                if ($null -eq $convertedModel) {
                    if ((Get-FileHash -LiteralPath $destination).Hash -eq $sourceHash) {
                        continue
                    }
                } else {
                    $existingModel = Get-Content -LiteralPath $destination -Raw -Encoding UTF8 | ConvertFrom-Json -ErrorAction SilentlyContinue
                    if ((ConvertTo-Json -InputObject $existingModel -Compress -Depth 100) -ceq
                        (ConvertTo-Json -InputObject $convertedModel -Compress -Depth 100)) {
                        continue
                    }
                }
            }

            @{ Source = $sourceFile; Destination = $destination; Model = $convertedModel }
        }
    }
)

foreach ($copy in $pendingCopies) {
    if ($PSCmdlet.ShouldProcess($copy.Destination, 'Copy model resource')) {
        $null = [System.IO.Directory]::CreateDirectory((Split-Path -Parent $copy.Destination))
        if ($null -eq $copy.Model) {
            Copy-Item -LiteralPath $copy.Source -Destination $copy.Destination
        } else {
            $json = ConvertTo-Json -InputObject $copy.Model -Depth 100
            [System.IO.File]::WriteAllText($copy.Destination, $json + [Environment]::NewLine)
        }
        Write-Output "Updated $($copy.Destination)"
    }
}

if ($pendingCopies.Count -eq 0) {
    Write-Output 'Selected model resources are already in sync.'
}
