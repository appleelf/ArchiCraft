. .\env.ps1
node slabtrial.cjs
if($LASTEXITCODE){throw 'extract'}
& $java -m jdk.compiler/com.sun.tools.javac.Main -proc:none -encoding UTF-8 -classpath "classes;$cp" -d checks checks/RealRegistry.java checks/RegistryTestLoader.java checks/SlabTrial.java
if($LASTEXITCODE){throw 'trial compile'}
$extra=($files|Where-Object Name -like "client-1.20.1*extra.jar"|Select-Object -First 1).FullName
& $java -ea '-Darchicraft.slabTest=true' "-Ddetail=$($env:ARCHICRAFT_DETAIL)" -cp "classes;checks;$cp;$extra" RegistryTestLoader 'bridge/blueprints/云檐小筑.json' *> checks/slabtrial.log
if($LASTEXITCODE){Get-Content checks/slabtrial.log -Tail 18;throw 'trial'}
Get-Content checks/slabtrial.log -Tail 12
