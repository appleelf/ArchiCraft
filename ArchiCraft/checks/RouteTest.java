package archicraft;
import java.util.*;
import java.util.function.*;
import archicraft.Route.Cell;
class RouteTest {
 public static void main(String[] args){
  var a=new Cell(0,0,0);var goal=new Cell(6,0,0);
  Set<Cell> wall=Set.of(new Cell(2,0,0),new Cell(2,1,0),new Cell(2,2,0));
  Predicate<Cell> empty=p->p.y()>=0&&!wall.contains(p);
  Predicate<Cell> solid=p->p.y()==-1||wall.contains(p);
  var d=Route.find(a,empty,solid,goal::equals,6000);
  assert d.size()==8&&!d.contains(new Cell(2,0,0));
  var high=new Cell(1,1,0);var stone=new Cell(1,0,0);
  Predicate<Cell> air=p->p.y()>=0&&!p.equals(stone);
  Predicate<Cell> floor=p->p.y()==-1||p.equals(stone);
  assert Route.find(a,air,floor,high::equals,100).size()==1;
  assert Route.find(high,air,floor,a::equals,100).size()==1;
  assert Route.find(a,p->!p.equals(a.add(0,2,0))&&air.test(p),floor,high::equals,1)==null;
  assert Route.find(a,p->true,p->p.x()!=2&&p.y()==-1,goal::equals,200)==null;
  assert Route.find(a,empty,solid,goal::equals,2)==null;
  assert Route.find(a,empty,solid,a::equals,100).isEmpty();
  String cob="cobblestone",wood="oak_planks",rock="stone";
  List<String> rest=Collections.nCopies(9,wood);
  var m=new Materials(rest,Map.of(cob,2,rock,7),1,cob);
  assert m.shortage==0&&m.changed==9&&m.need.equals(Map.of(cob,2,rock,7));
  m=new Materials(rest,Map.of(rock,7),2,rock);
  assert m.shortage==2&&m.need.equals(Map.of(rock,9));
  try{new Materials(rest,Map.of(),2,"lava");throw new AssertionError();}catch(IllegalArgumentException good){}
  System.out.println("Route detour, step, drop, headroom, void, range and restock modes OK");
 }
}
