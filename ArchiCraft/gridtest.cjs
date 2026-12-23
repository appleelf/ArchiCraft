const fs=require("fs"),s=fs.readFileSync("Creative.java","utf8");
const part=(a,b)=>s.slice(s.indexOf(a),s.indexOf(b,s.indexOf(a)));
fs.writeFileSync("checks/Grid.java",`import java.util.*;import java.nio.file.*;
class Grid extends Parent {static class Pack{static boolean present(){return true;}}static class Survival{static List<String> pillarBlocks=List.of("dirt");}
static class ShaderVision{static int last=123;static boolean change(int step){last=step;return true;}} boolean managing;String notice="";Set<Path> marked=new LinkedHashSet<>();
record Batch(List<Path> names){} Batch removal;int removeScroll;
int dialogRows(){return 3;}void leaveManage(){managing=false;marked.clear();}
void askRemove(Collection<Path> a){if(!a.isEmpty())removal=new Batch(List.copyOf(a));}
void confirmRemoval(Object a,double x,double y){}
boolean panel;void moveRows(int x){}void materials(Object... x){}void openMaterials(){} Path previous;int index,turns,height,distance,previewed;String error="";
List<Path> files=new ArrayList<>();
void preview(){previewed++;}
void m_7379_(){}
void text(Object...args){}void box(Object...args){}
Grid f_96547_=this;int m_92895_(String s){return 10;}
`+part(" record Card"," final Map<Path")+part(" static boolean skipMissing"," Creative(){")+part(" int maxFirst"," @Override protected")+part(" static final int mint"," void text")+part(" boolean inside"," void preview").replaceAll("GuiGraphics","Object")+part(" int visionWidth()"," net.minecraft.resources.ResourceLocation image").replaceAll("GuiGraphics","Object")+`
public static void main(String[] args){
Grid g=new Grid();g.cols=3;g.rows=2;g.cellW=130;g.cellH=73;g.wide=410;g.footer=176;g.m_6375_(20,250,0);assert Grid.usePack;g.m_6375_(240,250,0);assert Grid.propChoice==1;assert !Grid.skipMissing;g.m_6375_(20,228,0);assert Grid.skipMissing;g.m_6375_(20,228,0);assert !Grid.skipMissing;
g.m_6375_(350,228,0);assert ShaderVision.last==0&&!Grid.skipMissing;g.m_6050_(350,228,-1);assert ShaderVision.last==-10&&!Grid.skipMissing&&g.first==0;
for(int i=0;i<100;i++){g.files.add(Path.of(""+i));g.all.add(new Card(i,"Key"+i,"图"+i,"","",null));}
g.filter("");g.m_6050_(10,40,-1);g.m_6375_(141,40,0);assert g.index==4;g.m_6375_(141,40,0);assert g.previewed==1;
g.filter("KEY93");g.m_6375_(11,44,0);assert g.index==93;g.filter("none");assert g.index==-1;
g.filter("");for(int i=0;i<80;i++)g.m_6050_(10,40,-1);g.m_6375_(10,111,0);assert g.index==99;

g.filter("");g.first=0;g.m_6375_(118,37,0);assert g.removal.names.equals(List.of(g.files.get(0)));g.removal=null;
g.m_6375_(88,10,0);assert g.managing;g.m_6375_(20,40,0);g.filter("Key95");g.m_6375_(20,40,0);assert g.marked.size()==2;
g.m_6375_(310,181,0);assert g.removal.names.equals(List.of(g.files.get(0),g.files.get(95)))&&g.previewed==1;
System.out.println("Grid + delete icons + batch selection across filters OK");}}
class Parent {public boolean m_6050_(double a,double b,double c){return false;}public boolean m_6375_(double a,double b,int c){return false;}}
`);


