$ErrorActionPreference='Stop'
$mc=$env:ARCHICRAFT_MC
if(!$mc){throw 'Set ARCHICRAFT_MC to your Minecraft root containing libraries'}
$java=if($env:JAVA_HOME){Join-Path $env:JAVA_HOME 'bin/java.exe'}else{(Get-Command java.exe).Source}
$files=Get-ChildItem "$mc\libraries" -Recurse -File
$cp=($files|Where-Object {$_.Name -like '*.jar' -and $_.Name -notmatch 'natives|extra.jar|slim.jar|installer|sources' }|Sort-Object {if($_.Name -like 'forge-*-client.jar'){0}else{1}}|ForEach-Object FullName) -join ';'
Set-Content cp.txt ('-classpath "'+$cp.Replace('\','/')+'"') -Encoding utf8NoBOM
