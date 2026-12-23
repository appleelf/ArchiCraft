package archicraft;
import java.nio.file.*;
import java.util.*;
import java.io.IOException;
class DeletionTest {
 public static void main(String[] args)throws Exception{
  Path live=Path.of(System.getProperty("user.home"),"ArchiCraft","bridge");if(Files.isDirectory(live.resolve("blueprints")))try(var entries=Files.list(live.resolve("blueprints"))){var paths=entries.filter(p->p.toString().endsWith(".json")).toList();if(!paths.isEmpty())System.out.println("Library read-only check "+BlueprintFiles.inspect(live,paths).names().size());}
  Path h=Files.createTempDirectory(Path.of("checks").toRealPath(),"ArchiCraft-test-"),root=h.resolve("bridge"),bp=Files.createDirectories(root.resolve("blueprints")),t=Files.createDirectories(root.resolve("thumbs")),sc=Files.createDirectories(h.resolve("schematics"));
  Path a=bp.resolve("云檐小筑.json"),b=bp.resolve("01-半砖三段测试.json"),p=root.resolve("plan.json"),other=bp.resolve("keep.json");
  for(Path f:List.of(a,b,p,other,t.resolve("bp-云檐小筑.png"),t.resolve("bp-云檐小筑.meta"),sc.resolve("云檐小筑.schem"),sc.resolve("01-半砖三段测试.schem"),t.resolve("active.png"),t.resolve("active.meta")))Files.writeString(f,"test");
  var batch=BlueprintFiles.inspect(root,List.of(a,b,a));assert batch.targets().size()==6&&batch.names().size()==2;
  assert Files.exists(a);
  Files.writeString(b,"changed");
  try{BlueprintFiles.remove(batch);throw new AssertionError();}catch(IOException expected){}
  assert Files.exists(a)&&Files.exists(b);
  try{BlueprintFiles.inspect(root,List.of(h.resolve("other.json")));throw new AssertionError();}catch(IOException expected){}
  BlueprintFiles.remove(BlueprintFiles.inspect(root,List.of(p)));
  assert Files.notExists(p)&&Files.notExists(t.resolve("active.png"))&&Files.exists(sc.resolve("云檐小筑.schem"));
  BlueprintFiles.remove(BlueprintFiles.inspect(root,List.of(a,b)));
  for(Path f:batch.targets().keySet())assert Files.notExists(f);
  assert Files.exists(other)&&Files.exists(root.resolve(".removed-云檐小筑"));
  for(Path f:List.of(root.resolve(".removed-云檐小筑"),other,bp,t,sc,root,h))Files.delete(f);
  System.out.println("Delete tests OK: stale confirmation, unrelated files, sample marker, MCP, multi-select, missing preview");
 }
}
