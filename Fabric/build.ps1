param(
 [string]$Classpath = $env:ARCHICRAFT_FABRIC_CP
)
$ErrorActionPreference = 'Stop'
if (!$Classpath) { throw 'Set ARCHICRAFT_FABRIC_CP to an intermediary Minecraft client, Fabric API, Loader, Mixin and game libraries.' }
$java = if ($env:JAVA_HOME) { Join-Path $env:JAVA_HOME 'bin/java.exe' } else { (Get-Command java.exe).Source }
$src = Join-Path $PSScriptRoot 'archicraft/src'
$arc = Join-Path $PSScriptRoot '../ArchiCraft'
$out = Join-Path $PSScriptRoot ('archicraft/out-' + [guid]::NewGuid().ToString('N'))
$dist = Join-Path $PSScriptRoot 'dist'
New-Item -ItemType Directory -Path $out,$dist -Force | Out-Null
$files = (Get-ChildItem -LiteralPath $src -Filter '*.java' -File).FullName
& $java -m jdk.compiler/com.sun.tools.javac.Main -proc:none -encoding UTF-8 -d $out -cp $Classpath @files
if ($LASTEXITCODE) { throw 'Fabric compilation failed' }
Copy-Item -LiteralPath "$arc/vanilla.json","$arc/meta/archicraft.mixins.json" -Destination $out
$version = '0.5.18'
$manifest = @{
 schemaVersion=1; id='archicraft'; version=$version; name='ArchiCraft'; environment='client'
 entrypoints=@{client=@('archicraft.FabricEntry')}; mixins=@('archicraft.mixins.json')
 depends=@{minecraft='1.20.1';java='>=17';fabricloader='>=0.15';'fabric-api'='*'}
}
$manifest | ConvertTo-Json -Depth 6 | Set-Content -Encoding utf8NoBOM -LiteralPath "$out/fabric.mod.json"
& $java -m jdk.jartool/sun.tools.jar.Main --create --file "$dist/ArchiCraft-Fabric-1.20.1-$version.jar" -C $out .
if ($LASTEXITCODE) { throw 'Fabric packaging failed' }
