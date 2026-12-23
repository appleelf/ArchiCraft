package archicraft;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;
import java.io.IOException;
import java.util.*;

/** Only local catalog entries. No paths from metadata, blueprint contents or translated titles. */
final class BlueprintFiles {
 private static final Set<String> samples=Set.of("云檐小筑","ArchiGate","AzureCats","Falcon01","PalaisRose","Pine","Sakura","SU7UltraXL");
 record Stamp(Object key,long size,java.nio.file.attribute.FileTime modified){}
 record Batch(Path root,List<Path> cards,List<String> names,Map<Path,Stamp> targets,List<Path> markers){}
 private static void directory(Path p)throws IOException{
  if(Files.notExists(p,LinkOption.NOFOLLOW_LINKS))return;
  if(!Files.isDirectory(p,LinkOption.NOFOLLOW_LINKS)||!p.toRealPath().equals(p))throw new IOException("目录异常");
 }
 private static void add(Map<Path,Stamp> entries,Path file)throws IOException{
  directory(file.getParent());
  if(Files.notExists(file,LinkOption.NOFOLLOW_LINKS))return;
  var a=Files.readAttributes(file,BasicFileAttributes.class,LinkOption.NOFOLLOW_LINKS);
  if(!a.isRegularFile()||!file.toRealPath().equals(file))throw new IOException("文件异常");
  entries.put(file,new Stamp(a.fileKey(),a.size(),a.lastModifiedTime()));
 }
 static Batch inspect(Path bridge,Collection<Path> selected)throws IOException{
  Path root=bridge.toAbsolutePath().normalize(),home=root.getParent();
  if(home==null||selected.isEmpty())throw new IOException("无选择");
  directory(home);directory(root);
  var cards=new LinkedHashSet<Path>();
  var names=new ArrayList<String>();var targets=new LinkedHashMap<Path,Stamp>();var markers=new ArrayList<Path>();
  for(Path raw:selected){
   Path p=raw.toAbsolutePath().normalize();
   if(!cards.add(p))continue;
   boolean live=p.equals(root.resolve("plan.json"));
   String name=p.getFileName().toString();
   if(!live&&(!root.resolve("blueprints").equals(p.getParent())||!name.endsWith(".json")))throw new IOException("路径异常");
   String k=name.substring(0,name.length()-5);
   if(!k.matches("[\\p{L}\\p{N}_ -]{1,80}"))throw new IOException("名称异常");
   add(targets,p);if(!targets.containsKey(p))throw new IOException("图纸已变化");
   String thumb=live?"active":"bp-"+k;
   for(String suffix:List.of(".png",".meta"))add(targets,root.resolve("thumbs").resolve(thumb+suffix));
   if(!live){
    add(targets,home.resolve("schematics").resolve(k+".schem"));
    if(samples.contains(k))markers.add(root.resolve(".removed-"+k));
   }
   names.add(live?"MCP 临时方案（保留来源图纸）":k);
  }
  return new Batch(root,List.copyOf(cards),List.copyOf(names),Map.copyOf(targets),List.copyOf(markers));
 }
 static void remove(Batch batch)throws IOException{
  if(!batch.equals(inspect(batch.root,batch.cards)))throw new IOException("内容已变化");
  Path temp=Files.createTempDirectory(batch.root,".removing-");
  Map<Path,Path> moved=new LinkedHashMap<>();List<Path> marked=new ArrayList<>();
  try{
   for(Path marker:batch.markers)if(Files.notExists(marker,LinkOption.NOFOLLOW_LINKS)){Files.createFile(marker);marked.add(marker);}
   for(Path p:batch.targets.keySet()){
    var stamp=new HashMap<Path,Stamp>();add(stamp,p);
    if(!batch.targets.get(p).equals(stamp.get(p)))throw new IOException("文件已变化");
    Path to=temp.resolve(Integer.toString(moved.size()));
    Files.move(p,to);moved.put(p,to);
   }
  }catch(IOException ex){
   for(var e:moved.entrySet())try{Files.move(e.getValue(),e.getKey());}catch(IOException rollback){ex.addSuppressed(rollback);}
   for(Path marker:marked)Files.deleteIfExists(marker);
   if(ex.getSuppressed().length==0)Files.delete(temp);
   throw ex;
  }
  for(Path staged:moved.values())Files.delete(staged);
  Files.delete(temp);
 }
}
