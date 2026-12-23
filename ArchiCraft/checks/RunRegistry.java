package archicraft;
import java.util.*;
import java.nio.file.*;
public class RunRegistry {
 public static void main(String[] args)throws Exception{
  var lines=Files.readAllLines(Path.of("checks/registry.txt"));
  var common=new HashSet<>(List.of(lines.get(3).split(",")));
  // Network-supplied tags are absent in this offline test. Simulate the vanilla logs tag.
  common.add("jungle_log");
  Materials.install(Set.of(lines.get(0).split(",")),Set.of(lines.get(1).split(",")),Set.of(lines.get(2).split(",")),common);
  var method=Class.forName(args[0]).getDeclaredMethod("main",String[].class);
  method.setAccessible(true);
  method.invoke(null,(Object)Arrays.copyOfRange(args,1,args.length));
 }
}
