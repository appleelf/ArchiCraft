import fs from 'node:fs'
let src=fs.readFileSync('ArchiCraft.java','utf8')
let method=src.slice(src.indexOf(' static int[] delta'),src.indexOf(' public static boolean nudge'))
fs.writeFileSync('checks/Shift.java',`import java.nio.file.*;import java.util.*;
class Shift{
${method}
public static void main(String[] a)throws Exception{
var points=Files.readAllLines(Path.of("checks/coords.txt")).stream().filter(l->l.startsWith("Sakura ")).map(l->Arrays.stream(l.split(" ")).skip(1).mapToInt(Integer::parseInt).toArray()).toList();
assert points.size()==14032;
int[][] compass={{0,-1},{1,0},{0,1},{-1,0}};
for(int i=0;i<4;i++){
 int[] dir=compass[i];int n=0;
 for(int key:new int[]{328,326,322,324}){
 int[] d=delta(key,dir[0],dir[1]),reverse=delta(650-key,dir[0],dir[1]);
 assert Arrays.equals(d,compass[(i+n++)%4]);
 Set<String> seen=new HashSet<>();
 for(int[] p:points){int x=p[0]+d[0],z=p[2]+d[1];assert x+reverse[0]==p[0]&&z+reverse[1]==p[2];assert seen.add(x+" "+p[1]+" "+z);}
 }
}
System.out.println("16 directions and 14032 coords OK");
}}
`)
