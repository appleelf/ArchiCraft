import java.util.*;import java.nio.file.*;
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
 record Card(int id,String key,String title,String label,String info,Path image){}
 final List<Card> all=new ArrayList<>(),shown=new ArrayList<>();
 static boolean skipMissing,usePack;
 static int propChoice;
 int leftX,topY,wide,cols,rows,cellW,cellH,first,footer;
 int lastCard=-1;long clicked;
 int maxFirst(){return Math.max(0,(shown.size()+cols-1)/cols-rows);}
 void filter(String q){
 shown.clear();first=0;lastCard=-1;error="";
 for(Card card:all)if((card.title+" "+card.key).toLowerCase(Locale.ROOT).contains(q.strip().toLowerCase(Locale.ROOT)))shown.add(card);
 if(shown.stream().noneMatch(a->a.id==index))index=shown.isEmpty()?-1:shown.get(0).id;
 for(int i=0;i<shown.size();i++)if(shown.get(i).id==index)first=Math.min(maxFirst(),(i/cols/rows)*rows);
 }
 static final int mint=0xff76ead5,white=0xfff2f6fc,sub=0xffabc0d6;
 boolean inside(double mx,double my,int x,int y,int w,int h){return mx>=x&&mx<x+w&&my>=y&&my<y+h;}
 int action(Object g,double mx,double my,boolean click){
 int x=leftX+7,y=footer+24;
 String[] labels={"旋转 "+turns*90+"°","高度 -","高度 +","近","远","定位并预览","×"};
 int[] widths={60,36,36,24,24,Math.min(114,wide-213),17};
 for(int i=0;i<labels.length;i++){
 if(i==5)x=leftX+wide-widths[i]-9;
 if(i==6){x=leftX+wide-23;y=topY+6;}
 int w=widths[i];boolean over=inside(mx,my,x,y,w,18);
 if(!click){
 box(g,x,y,w,18,i==5?(index<0?0xff456262:over?0xffa5fff1:mint):over?0xff385168:0xff233347);
 text(g,labels[i],x+(w-f_96547_.m_92895_(labels[i]))/2,y+5,i==5?0xff10242b:white);
 }else if(over)return i;
 x+=w+3;
 }
 return -1;
 }
 int visionWidth(){return Math.min(141,wide/2-8);}
 boolean overVision(double mx,double my){return inside(mx,my,leftX+wide-7-visionWidth(),footer+46,visionWidth(),19);}
 void adjustVision(int step){
  notice=ShaderVision.change(step)?"光影夜视 · 点击开关，滚轮微调":"亮度已调整，配置保存失败";
 }
 @Override public boolean m_6050_(double mx,double my,double d){
 if(removal!=null){removeScroll=Math.max(0,Math.min(removal.names().size()-dialogRows(),removeScroll-(int)Math.signum(d)));return true;}
 if(panel){moveRows(-(int)Math.signum(d));return true;}
 if(!managing&&overVision(mx,my)&&d!=0){adjustVision(d>0?10:-10);return true;}
 if(!inside(mx,my,leftX,topY+30,wide,rows*cellH))return super.m_6050_(mx,my,d);
 first=Math.max(0,Math.min(maxFirst(),first-(int)Math.signum(d)));lastCard=-1;return true;
 }
 @Override public boolean m_6375_(double mx,double my,int button){
 if(removal!=null){if(button==0)confirmRemoval(null,mx,my);return true;}
 if(panel){if(button==0)materials(null,mx,my);return true;}
 if(button==0&&inside(mx,my,leftX+82,topY+6,56,18)){
   if(managing)leaveManage();else{managing=true;lastCard=-1;}notice="";return true;
 }
 if(managing&&my>=footer){
   if(button==0&&inside(mx,my,leftX+wide-111,footer+1,102,18))askRemove(marked);
   return true;
 }
 if(button==0&&inside(mx,my,leftX+7,footer+68,wide-14,19)){
  if(mx<leftX+wide/2){if(Pack.present())usePack=!usePack;}
  else propChoice=(propChoice+1)%(Survival.pillarBlocks.size()+1);
  return true;
 }
 if(button==0&&overVision(mx,my)){adjustVision(0);return true;}
 if(button==0&&inside(mx,my,leftX+7,footer+46,wide-17-visionWidth(),19)){skipMissing=!skipMissing;return true;}
 if(button==0&&inside(mx,my,leftX+wide-111,footer+1,102,18)){openMaterials();return true;}
 if(button!=0)return super.m_6375_(mx,my,button);
 int a=action(null,mx,my,true);
 if(a>=0){
 switch(a){case 0->turns=(turns+1)%4;case 1->height=Math.max(-32,height-1);case 2->height=Math.min(64,height+1);case 3->distance=Math.max(2,distance-1);case 4->distance=Math.min(64,distance+1);case 5->preview();case 6->m_7379_();}
 return true;}
 int y=topY+30;
 if(inside(mx,my,leftX+wide-9,y,9,cellH*rows)){
 first=(int)Math.round(maxFirst()*(my-y)/(cellH*rows));return true;}
 for(int j=0;j<cols*rows&&first*cols+j<shown.size();j++){
 int x=leftX+7+j%cols*cellW,v=y+j/cols*cellH;
 if(inside(mx,my,x,v,cellW-4,cellH-4)){
 int chosen=shown.get(first*cols+j).id;
 Path path=files.get(chosen);
 notice="";
 if(managing){if(!marked.add(path))marked.remove(path);return true;}
 if(inside(mx,my,x+cellW-23,v+3,16,16)){askRemove(List.of(path));return true;}
 index=chosen;previous=files.get(index);error="";
 long now=System.currentTimeMillis();if(lastCard==index&&now-clicked<360)preview();lastCard=index;clicked=now;return true;}
 }
 return super.m_6375_(mx,my,button);
 }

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
