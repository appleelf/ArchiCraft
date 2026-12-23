. .\env.ps1
& $java -m jdk.compiler/com.sun.tools.javac.Main -classpath "classes;$cp" -proc:none -d checks checks/RealRegistry.java checks/RegistryTestLoader.java checks/RunRegistry.java
if($LASTEXITCODE){throw 'registry compile'}
$extra=($files|Where-Object Name -like "client-1.20.1*extra.jar"|Select-Object -First 1).FullName
& $java -ea -cp "classes;checks;$cp;$extra" RegistryTestLoader 2>&1|ForEach-Object {"$_"}|Set-Content checks/registry.log
if($LASTEXITCODE){Get-Content checks/registry.log -Tail 10;throw "registry test"}
Select-String -Path checks/registry.log -Pattern "Caused by|Error|Exception|Registry cubes"|Select-Object -First 5


