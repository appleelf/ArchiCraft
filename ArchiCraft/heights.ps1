. .\env.ps1
node heighttest.cjs
& $java -m jdk.compiler/com.sun.tools.javac.Main -proc:none -encoding UTF-8 -d checks -classpath "ArchiCraft-0.5.17.jar" checks/Heights.java
if($LASTEXITCODE){throw 'height compile'}
& $java -ea -cp "ArchiCraft-0.5.17.jar;checks" archicraft.RunRegistry archicraft.Heights
if($LASTEXITCODE){throw 'height test'}
