package archicraft;
import java.util.*;
import java.util.function.*;

final class Route {
 record Cell(int x,int y,int z){
  Cell add(int a,int b,int c){return new Cell(x+a,y+b,z+c);}
 }
 static final int[][] dirs={{1,0},{-1,0},{0,1},{0,-1}};
 static List<Cell> find(Cell start,Predicate<Cell> air,Predicate<Cell> floor,Predicate<Cell> goal,int limit){
  Map<Cell,Cell> prev=new HashMap<>();
  ArrayDeque<Cell> q=new ArrayDeque<>();
  q.add(start);prev.put(start,start);
  int visited=0;
  while(!q.isEmpty()&&visited++<limit){
   Cell a=q.remove();
   if(goal.test(a)){
    List<Cell> path=new ArrayList<>();
    while(!a.equals(start)){path.add(a);a=prev.get(a);}
    Collections.reverse(path);return path;
   }
   for(int[] d:dirs){
    Cell b=a.add(d[0],0,d[1]);
    if(!air.test(b.add(0,1,0)))continue;
    if(!air.test(b)){
     if(!floor.test(b)||!air.test(a.add(0,2,0))||!air.test(b.add(0,2,0)))continue;
     b=b.add(0,1,0);
    }else if(!floor.test(b.add(0,-1,0))){
     if(!air.test(b.add(0,-1,0))||!floor.test(b.add(0,-2,0)))continue;
     b=b.add(0,-1,0);
    }
    if(!prev.containsKey(b)){prev.put(b,a);q.add(b);}
   }
  }
  return null;
 }
}
