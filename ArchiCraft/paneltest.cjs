const fs=require('fs'),s=fs.readFileSync('Creative.java','utf8')
const part=(a,b)=>s.slice(s.indexOf(a),s.indexOf(b,s.indexOf(a)))
fs.writeFileSync('checks/PanelTest.java',`package archicraft;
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
`+part(" final Materials.Table table"," static Map<String,Integer> bag")+part(" static List<String> idsOf"," @Override public void m_7379_")+part(" static final int mint"," void text")+part(" boolean inside"," int action")+`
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
`)

