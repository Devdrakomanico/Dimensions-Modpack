$ErrorActionPreference='Stop'
$root=Split-Path $PSScriptRoot -Parent
$catalog=Get-Content -LiteralPath (Join-Path $root 'config/world-nuclei.catalog.json') -Raw|ConvertFrom-Json
$nuclei=@($catalog.nuclei|ForEach-Object {@{id=$_.id;order=$_.order;name=$_.name;minLevel=$_.minLevel;maxLevel=$_.maxLevel}})
$routes=@($catalog.structures|ForEach-Object {@{structure=$_.id;nucleus=$_.nucleus;branch=$_.branch}})
$routes+=@($catalog.ownSites|ForEach-Object {@{structure=$_.id;nucleus=$_.nucleus;branch='autoral'}})
$value=@{schema=1;enabled=$true;discoveryIntervalTicks=40;discoveryRadius=24;maxDiscoveredPerPlayer=256;nuclei=$nuclei;routes=$routes}
$target=Join-Path $root 'mods/drakomanico-core/src/main/resources/assets/drakomanico_core/nuclei.json'
[IO.File]::WriteAllText($target,($value|ConvertTo-Json -Depth 10),[Text.UTF8Encoding]::new($false))
# Classification tags are active with Core; they do not replace any native placements.
$source=Join-Path $root 'datapacks/drakomanico-world-nuclei-candidate/data/drakomanico_core/tags/worldgen/structure'
$destination=Join-Path $root 'mods/drakomanico-core/src/main/resources/data/drakomanico_core/tags/worldgen/structure'
New-Item -ItemType Directory -Force -Path $destination|Out-Null
Copy-Item -LiteralPath (Get-ChildItem -LiteralPath $source -Filter '*.json').FullName -Destination $destination
Write-Output "Prepared $($routes.Count) configured routes / $($nuclei.Count) nuclei; placements preserved."
