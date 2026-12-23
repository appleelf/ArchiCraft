.\registry.ps1
. .\env.ps1
$gson=($files|Where-Object Name -like 'gson-2*.jar'|Sort-Object Length -Descending|Select-Object -First 1).FullName
& $java -m jdk.compiler/com.sun.tools.javac.Main -proc:none -encoding UTF-8 -d checks -classpath "ArchiCraft-0.5.18.jar;$gson" checks/LocalTest.java
if($LASTEXITCODE){throw 'test compile'}
& $java -ea -cp "checks;ArchiCraft-0.5.18.jar;$gson" archicraft.RunRegistry archicraft.LocalTest
if($LASTEXITCODE){throw 'material test'}
foreach($test in 'gridtest.cjs','verify.mjs','checkshift.mjs','safety.mjs'){node $test;if($LASTEXITCODE){throw $test}}
foreach($test in 'Grid','Verify','Shift','Safety'){& $java -ea "checks/$test.java";if($LASTEXITCODE){throw $test}}
node paneltest.cjs
& $java -m jdk.compiler/com.sun.tools.javac.Main -proc:none -encoding UTF-8 -d checks -classpath "ArchiCraft-0.5.18.jar;$gson" checks/PanelTest.java
if($LASTEXITCODE){throw 'panel compile'}
& $java -ea -cp "checks;ArchiCraft-0.5.18.jar;$gson" archicraft.RunRegistry archicraft.PanelTest
if($LASTEXITCODE){throw 'panel test'}
& $java -m jdk.compiler/com.sun.tools.javac.Main -proc:none -encoding UTF-8 -d checks -classpath "ArchiCraft-0.5.18.jar" checks/RouteTest.java
if($LASTEXITCODE){throw 'route compile'}
& $java -ea -cp "ArchiCraft-0.5.18.jar;checks" archicraft.RunRegistry archicraft.RouteTest
if($LASTEXITCODE){throw 'route test'}
node flowtest.cjs
& $java -m jdk.compiler/com.sun.tools.javac.Main -proc:none -encoding UTF-8 -d checks -classpath "ArchiCraft-0.5.18.jar" checks/Flow.java
if($LASTEXITCODE){throw 'flow compile'}
& $java -ea -cp "ArchiCraft-0.5.18.jar;checks" archicraft.RunRegistry archicraft.Flow
if($LASTEXITCODE){throw 'flow test'}
node followtest.cjs
& $java -m jdk.compiler/com.sun.tools.javac.Main -proc:none -encoding UTF-8 -d checks -classpath "ArchiCraft-0.5.18.jar" checks/FollowTest.java
if($LASTEXITCODE){throw 'follow compile'}
& $java -ea -cp "ArchiCraft-0.5.18.jar;checks" archicraft.RunRegistry archicraft.FollowTest
if($LASTEXITCODE){throw 'follow test'}
.\heights.ps1
& $java -m jdk.compiler/com.sun.tools.javac.Main -proc:none -d checks -cp ArchiCraft-0.5.18.jar checks/Slabs.java
if($LASTEXITCODE){throw 'slab compile'}
& $java -ea -cp "ArchiCraft-0.5.18.jar;checks" archicraft.RunRegistry archicraft.Slabs
if($LASTEXITCODE){throw 'slab test'}

& $java -m jdk.compiler/com.sun.tools.javac.Main -proc:none -encoding UTF-8 -d checks -classpath "ArchiCraft-0.5.18.jar;$gson" checks/ManualTest.java
if($LASTEXITCODE){throw 'manual compile'}
& $java -ea -cp "ArchiCraft-0.5.18.jar;checks;$gson" archicraft.RunRegistry archicraft.ManualTest 'bridge/blueprints/云檐小筑.json'
if($LASTEXITCODE){throw 'manual test'}
node shortage.cjs
& $java -ea checks/Shortage.java
if($LASTEXITCODE){throw 'shortage gate'}
.\slabtrial.ps1
& $java -m jdk.compiler/com.sun.tools.javac.Main -proc:none -encoding UTF-8 -d checks -classpath ArchiCraft-0.5.18.jar checks/DeletionTest.java
if($LASTEXITCODE){throw 'delete compile'}
& $java -ea -cp "ArchiCraft-0.5.18.jar;checks" archicraft.DeletionTest
if($LASTEXITCODE){throw 'delete test'}
