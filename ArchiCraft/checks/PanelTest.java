package archicraft;
import java.util.*;import java.nio.file.*;import com.google.gson.*;
class PanelTest {
 int index,wide,f_96543_,f_96544_,lastCard,previewed,leftX,footer,topY,rows,cols,cellW,cellH,first;
 String error="";
 List<Path> files=new ArrayList<>();List<Card> all=new ArrayList<>();
 record Card(String title){}
 PanelTest f_96547_=this;
 void text(Object...a){}void box(Object...a){}
 int m_92895_(String s){return s.length()*8;}
 String m_92834_(String s,int w){assert w>=0;return s;}
 void preview(){previewed++;}
 static Map<String,Integer> inv=Map.of("cobblestone",11);
 static Map<String,Integer> bag(Minecraft mc){return inv;}
 static class Minecraft{
 static Minecraft m_91087_(){return new Minecraft();}
 Minecraft f_91074_=this;boolean m_7500_(){return false;}
 }
 static class Component{static Component m_237115_(String key){return new Component();}String getString(){return "a";}}
 class GuiGraphics{} static class MaterialView{static void render(Object... a){}}
 final Materials.Table table=new Materials.Table();
 final Map<String,String> manual=new HashMap<>();
 void reprice(Map<String,Integer> stock){
  quote=Materials.plan(ids,stock,materialMode,manual);table.load(ids,quote);
 }
 int materialMode,materialIndex=-1,scroll;
 boolean panel;
 List<String> ids;
 Materials quote;
 long checkedAt;
 int selectedMode(){return materialIndex==index?materialMode:0;}
 static List<String> idsOf(JsonArray cells){
  if(cells.size()<1||cells.size()>100000)throw new IllegalArgumentException("图纸大小超限");
  List<String> out=new ArrayList<>(cells.size());
  for(var el:cells){var c=el.getAsJsonArray();out.add(Materials.input(c.get(3).getAsString(),c.size()>4?c.get(4).getAsString():""));}
  return out;
 }
 void openMaterials(){
  if(index<0)return;
  try{
   var data=JsonParser.parseString(Files.readString(files.get(index))).getAsJsonObject();
   ids=idsOf(data.getAsJsonArray("cells"));
   if(materialIndex!=index)manual.clear();materialMode=selectedMode();materialIndex=index;scroll=0;lastCard=-1;
   reprice(bag(Minecraft.m_91087_()));
   panel=true;error="";
  }catch(Exception e){error="读取材料失败 "+e.getMessage();}
 }
 int panelWidth(){return Math.min(wide,460);}
 int panelHeight(){return Math.min(f_96544_-12,332);}
 int visibleRows(){return Math.max(1,(panelHeight()-135)/20);}
 void moveRows(int by){if(table.pick!=null){table.move(by,visibleRows());return;}scroll=Math.max(0,Math.min(scroll+by,table.size()-visibleRows()));}
 void fit(GuiGraphics g,String s,int x,int y,int w,int color){text(g,f_96547_.m_92834_(s,w),x,y,color);}
 boolean chip(GuiGraphics g,double mx,double my,int x,int y,int w,int h,String title,boolean chosen){
  boolean hot=inside(mx,my,x,y,w,h);
  if(g!=null){
   box(g,x,y,w,h,chosen?(hot?0xffadfff0:mint):hot?0xff385168:0xff233347);
   text(g,title,x+(w-f_96547_.m_92895_(title))/2,y+(h-8)/2,chosen?0xff10242b:white);
  }
  return hot;
 }
 void materials(GuiGraphics g,double mx,double my){
  boolean click=g==null;
  int w=panelWidth(),h=panelHeight(),x=(f_96543_-w)/2,y=(f_96544_-h)/2,b=y+h,tab=(w-28)/3;
  var mc=Minecraft.m_91087_();
  if(!click){
   if(System.nanoTime()-checkedAt>350000000L){
    checkedAt=System.nanoTime();var now=bag(mc);
    if(!now.equals(quote.stock)){reprice(now);moveRows(0);}
   }
   box(g,x,y,w,h,0xff101c2b);box(g,x,y,3,h,mint);
   fit(g,"材料方案  /  "+all.get(index).title,x+11,y+10,w-24,white);
  }
  for(int i=0;i<3;i++){
   if(chip(g,mx,my,x+10+i*(tab+4),y+27,tab,20,Materials.labels[i],i==materialMode)&&click){
    materialMode=i;scroll=0;reprice(bag(mc));return;
   }
  }
  if(click&&materialMode==2&&mx>=x+9&&mx<x+w-9&&my>=y+78&&my<y+78+visibleRows()*20){
   if(table.click((table.pick==null?scroll:table.offset)+(int)(my-y-78)/20,manual,quote))reprice(quote.stock);
   return;
  }
  if(chip(g,mx,my,x+10,b-28,68,19,table.pick==null?"返回图纸":"返回材料",false)&&click){if(table.pick!=null)table.pick=null;else panel=false;return;}
  if(table.pick==null&&chip(g,mx,my,x+w-111,b-28,101,19,quote.total>0?"定位并预览":"无可用方块",quote.total>0)&&click){
   if(quote.total>0){panel=false;preview();}return;
  }
  int lines=visibleRows(),n=table.size();
  if(n>lines){
   if(chip(g,mx,my,x+84,b-28,27,19,"上",false)&&click){moveRows(-lines);return;}
   if(chip(g,mx,my,x+115,b-28,27,19,"下",false)&&click){moveRows(lines);return;}
  }
  if(click)return;
  boolean creative=mc.f_91074_.m_7500_();
  fit(g,"待建 "+quote.total+"  替换 "+quote.changed+"  省略 "+quote.skipped,x+11,y+51,154,white);
  fit(g,creative?"创造免耗材":quote.shortageText(k->Component.m_237115_("block.minecraft."+k).getString(),w<400?1:2),x+165,y+51,w-175,creative||quote.shortage==0?mint:0xffff887f);
  MaterialView.render(g,f_96547_,table,quote,materialMode,x+9,y+78,w-18,lines,scroll,mx,my,creative,false);
  fit(g,table.pick!=null?"滚轮浏览 · 有库存优先":materialMode==2?"点原料逐项更换 · 仅列出同类方块":"整图估算 · 末列表示方案是否备齐",x+11,b-46,w-20,sub);
  if(n>lines)fit(g,((table.pick==null?scroll:table.offset)+1)+"/"+n,x+147,b-23,w-260,sub);
 }
 static final int mint=0xff76ead5,white=0xfff2f6fc,sub=0xffabc0d6;
 boolean inside(double mx,double my,int x,int y,int w,int h){return mx>=x&&mx<x+w&&my>=y&&my<y+h;}

 public static void main(String[] args){
 for(int[] dims:new int[][]{{320,240},{427,240},{854,456},{1280,720}}){
 PanelTest p=new PanelTest();p.f_96543_=dims[0];p.f_96544_=dims[1];p.wide=Math.min(680,dims[0]-14);
 for(String k:List.of("ArchiGate","AzureCats")){p.files.add(Path.of("bridge/blueprints/"+k+".json"));p.all.add(new Card(k));}
 inv=Map.of("cobblestone",11);p.openMaterials();assert p.panel&&p.quote.shortage==11;
 int w=p.panelWidth(),h=p.panelHeight(),x=(dims[0]-w)/2,y=(dims[1]-h)/2;
 p.materials(null,dims[0]/2,y+32);assert p.selectedMode()==1&&p.quote.shortage==0;
 inv=Map.of("cobblestone",4);p.checkedAt=0;p.materials(p.new GuiGraphics(),0,0);assert p.quote.shortage==7;
 p.materials(null,x+w-25,y+33);assert p.selectedMode()==2;
 p.materials(null,x+24,y+84);assert p.table.pick!=null;
 p.materials(null,x+24,y+104);assert p.table.pick==null&&p.manual.size()==1;
 p.materials(null,x+w-45,y+h-20);assert !p.panel&&p.previewed==1;
 p.index=1;p.openMaterials();assert p.selectedMode()==0;
 p.materials(p.new GuiGraphics(),0,0);p.materials(null,x+123,y+h-18);assert p.scroll>0;
 p.moveRows(1000);assert p.scroll==p.quote.rows.size()-p.visibleRows();
 p.materials(null,x+35,y+h-19);assert !p.panel&&p.previewed==1;
 }
 System.out.println("Panel clicks, stock refresh, paging, preview: 4 sizes OK");
 }}
