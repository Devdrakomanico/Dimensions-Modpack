$ErrorActionPreference='Stop'
$root=Split-Path $PSScriptRoot -Parent
$manifest=Get-Content -LiteralPath (Join-Path $root 'config/map-construction.artifacts.json') -Raw|ConvertFrom-Json
foreach($a in $manifest.artifacts){
 $file=[IO.Path]::GetFullPath((Join-Path $root $a.sourcePath))
 if(!$file.StartsWith([IO.Path]::GetFullPath((Join-Path $root 'local/map-construction'))+[IO.Path]::DirectorySeparatorChar)){throw 'Library path outside local/map-construction'}
 if(!(Test-Path -LiteralPath $file)){New-Item -ItemType Directory -Force -Path (Split-Path $file)|Out-Null;Invoke-WebRequest -Uri $a.url -OutFile $file}
 if((Get-FileHash -LiteralPath $file).Hash.ToLowerInvariant() -ne $a.sha256){throw "Hash mismatch: $($a.id)"}
}
$jm=$manifest.artifacts|Where-Object id -EQ 'journeymap'
$zip=[IO.Compression.ZipFile]::OpenRead((Join-Path $root $jm.sourcePath))
try{$entry=$zip.GetEntry('META-INF/jarjar/journeymap-api-forge-1.20.1-2.0.0.jar');if(!$entry){throw 'Pinned API not present'};[IO.Compression.ZipFileExtensions]::ExtractToFile($entry,(Join-Path $root 'local/map-construction/journeymap-api-forge-1.20.1-2.0.0.jar'),$true)}finally{$zip.Dispose()}
Write-Output 'Pinned public API libraries ready; not bundled or installed by this script.'
