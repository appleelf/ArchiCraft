. .\env.ps1
New-Item -ItemType Directory -Force classes/META-INF | Out-Null
Copy-Item meta/mods.toml classes/META-INF/
& $java -m jdk.compiler/com.sun.tools.javac.Main -classpath $cp -proc:none -encoding UTF-8 -d classes ArchiCraft.java Creative.java BlueprintFiles.java Materials.java MaterialView.java Route.java Facing.java Survival.java Pack.java BlockRules.java SlabPlacement.java KeypadMixin.java MiningMixin.java BlockWatchMixin.java ShaderVision.java ShaderVisionMixin.java
if($LASTEXITCODE){throw 'compile failed'}
Copy-Item meta/archicraft.mixins.json classes/archicraft.mixins.json
Copy-Item meta/pack.mcmeta classes/pack.mcmeta
Copy-Item vanilla.json classes/vanilla.json
& $java -m jdk.jartool/sun.tools.jar.Main --create --file ArchiCraft-0.5.18.jar --manifest meta/MANIFEST.MF -C classes .


