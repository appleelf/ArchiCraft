package archicraft;
import static archicraft.ArchiCraft.Client.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.commands.arguments.blocks.BlockStateParser;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import java.nio.file.*;
import java.util.*;
import com.google.gson.*;

class Creative extends Screen {
 static Map<BlockPos,BlockState> states=new LinkedHashMap<>();
 static final List<BlockPos> shell=new ArrayList<>();
 static final Set<String> vanilla=new HashSet<>();
 static volatile Job job;
 static volatile String note="";
 static boolean f7;
 static int index,turns,height,distance=3;
 static final List<Path> files=new ArrayList<>();
 static final Set<String> banned=Set.of("lava","fire","soul_fire","tnt","end_portal","end_gateway","nether_portal","moving_piston","piston_head","barrier","bedrock","light","structure_void","bubble_column","water_cauldron","powder_snow","respawn_anchor","dragon_egg");
 String error="";
 static boolean allowed(Minecraft mc){
 var srv=mc.m_91092_();return mc.f_91074_!=null&&mc.f_91074_.m_7500_()&&srv!=null&&!srv.m_6992_();
 }
 static void reset(){states.clear();shell.clear();var j=job;if(j!=null)j.cancel=true;}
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
 static Map<String,Integer> bag(Minecraft mc){
  Map<String,Integer> out=new HashMap<>();
  for(var stack:mc.f_91074_.m_150109_().f_35974_){
   String k=key(stack);
   if(!k.isEmpty()&&!stack.m_41782_())out.merge(k,stack.m_41613_(),Integer::sum);
  }
  return out;
 }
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
 @Override public void m_7379_(){if(panel){panel=false;return;}super.m_7379_();}
 @Override public boolean m_7933_(int key,int scan,int mods){
  if(removal!=null){if(key==256)removal=null;return true;}
  if(managing&&key==256){leaveManage();return true;}
  if(panel){if(key==256){if(table.pick!=null)table.pick=null;else panel=false;}else if(key==265)moveRows(-1);else if(key==264)moveRows(1);return true;}
  return super.m_7933_(key,scan,mods);
 }
 @Override public boolean m_5534_(char chr,int mods){return removal!=null||panel||super.m_5534_(chr,mods);}

 static Path previous,projected;
 boolean managing;
 Set<Path> marked=new LinkedHashSet<>();
 BlueprintFiles.Batch removal;
 int removeScroll;long confirmAfter;
 String notice="";
 void leaveManage(){managing=false;marked.clear();lastCard=-1;removal=null;}
 void askRemove(Collection<Path> paths){
  if(paths.isEmpty())return;
  lastCard=-1;notice="";
  try{removal=BlueprintFiles.inspect(root,paths);removeScroll=0;confirmAfter=System.nanoTime()+450000000L;}
  catch(Exception e){notice="文件异常，请重新打开图纸库";}
 }
 int dialogRows(){return Math.max(1,Math.min(7,(f_96544_-122)/14));}
 void confirmRemoval(GuiGraphics g,double mx,double my){
  int w=Math.min(366,wide),n=removal.names().size(),r=Math.min(n,dialogRows()),h=110+r*14;
  int x=(f_96543_-w)/2,y=(f_96544_-h)/2,b=y+h;
  boolean cancel=inside(mx,my,x+10,b-28,78,19),yes=inside(mx,my,x+w-110,b-28,100,19);
  if(g!=null){
   box(g,x,y,w,h,0xff101c2b);box(g,x,y,w,2,0xfffc796f);
   text(g,"删除 "+n+" 张图纸 · "+removal.targets().size()+" 个本地文件",x+11,y+10,white);
   fit(g,"含源文件、图纸数据和预览。已建建筑保留。",x+11,y+26,w-22,sub);
   box(g,x+10,y+40,w-20,r*14+4,0xff1d3043);
   for(int i=0;i<r;i++)fit(g,removal.names().get(i+removeScroll),x+15,y+44+i*14,w-32,white);
   text(g,"永久删除，无法撤销",x+11,b-56,0xffff9285);
   if(n>r)text(g,"滚轮查看 "+(removeScroll+1)+"-"+(removeScroll+r)+"/"+n,x+11,b-43,sub);
   chip(g,mx,my,x+10,b-28,78,19,"取消",false);
   box(g,x+w-110,b-28,100,19,yes?0xffe14d51:0xffb03943);
   text(g,"确认永久删除",x+w-90,b-23,white);
   return;
  }
  if(cancel){removal=null;return;}
  if(!yes||System.nanoTime()<confirmAfter)return;
  var batch=removal;
  boolean removed=false;
  try{BlueprintFiles.remove(batch);removed=true;}catch(Exception ex){ex.printStackTrace();}
  if(projected!=null&&batch.cards().contains(projected.toAbsolutePath().normalize())&&Files.notExists(projected)){clear();projected=null;}
  leaveManage();
  var manager=Minecraft.m_91087_().m_91097_();
  for(var tex:textures.values())if(tex!=null)manager.m_118513_(tex);
  textures.clear();materialIndex=-1;manual.clear();reloadCards();filter(search.m_94155_());
  notice=removed?"已删除 "+n+" 张图纸":"删除未完成，请检查文件是否变化或被占用";
 }
 void trash(GuiGraphics g,int x,int y,boolean hot){
  int c=hot?white:0xffffafa6;
  box(g,x,y,16,16,hot?0xffb03943:0xe5101c2b);
  box(g,x+3,y+4,10,1,c);box(g,x+6,y+2,4,2,c);
  box(g,x+4,y+6,8,7,c);box(g,x+5,y+6,6,6,0xff233347);
  box(g,x+7,y+7,2,4,c);
 }
 static final Map<String,String> names=Map.of("AzureCats","白蓝欧式庄园","ArchiGate","测试门框","Pine","松林小屋","Sakura","樱庭别墅","PalaisRose","玫瑰白宫","Falcon01","苍隼 01","SU7UltraXL","小米 SU7 Ultra");
 record Card(int id,String key,String title,String label,String info,Path image){}
 final List<Card> all=new ArrayList<>(),shown=new ArrayList<>();
 final Map<Path,net.minecraft.resources.ResourceLocation> textures=new HashMap<>();
 net.minecraft.client.gui.components.EditBox search;
 static boolean skipMissing,usePack;
 static int propChoice;
 int leftX,topY,wide,cols,rows,cellW,cellH,first,footer;
 int lastCard=-1;long clicked;
 Creative(){
 super(Component.m_237113_("ArchiCraft · 图纸库"));
 turns=0;reloadCards();
 }
 void reloadCards(){
 all.clear();files.clear();
 try(var list=Files.list(root.resolve("blueprints"))){list.filter(p->p.toString().endsWith(".json")).sorted().forEach(files::add);}catch(Exception ignored){}
 if(Files.isRegularFile(root.resolve("plan.json")))files.add(root.resolve("plan.json"));
 for(int id=0;id<files.size();id++){
 Path p=files.get(id);
 boolean active=p.equals(root.resolve("plan.json"));
 String key=p.getFileName().toString().replaceFirst("[.]json$","");
 Path thumb=root.resolve("thumbs").resolve(active?"active":"bp-"+key);
 String info="暂无尺寸";
 try{
 var meta=JsonParser.parseString(Files.readString(Path.of(thumb+".meta"))).getAsJsonObject();
 var s=meta.getAsJsonObject("size");
 key=meta.get("file").getAsString();
 info=s.get("width")+"×"+s.get("length")+"×"+s.get("height")+"  ·  "+String.format(Locale.US,"%,d",meta.get("count").getAsInt());
 }catch(Exception ignored){}
 String title=active?"MCP 方案 · "+key:names.getOrDefault(key,key);
 all.add(new Card(id,key,title,active?"MCP":"",info,Path.of(thumb+".png")));
 }
 index=previous==null?0:Math.max(0,files.indexOf(previous));
 }
 int maxFirst(){return Math.max(0,(shown.size()+cols-1)/cols-rows);}
 void filter(String q){
 shown.clear();first=0;lastCard=-1;error="";
 for(Card card:all)if((card.title+" "+card.key).toLowerCase(Locale.ROOT).contains(q.strip().toLowerCase(Locale.ROOT)))shown.add(card);
 if(shown.stream().noneMatch(a->a.id==index))index=shown.isEmpty()?-1:shown.get(0).id;
 for(int i=0;i<shown.size();i++)if(shown.get(i).id==index)first=Math.min(maxFirst(),(i/cols/rows)*rows);
 }
 @Override protected void m_7856_(){
 wide=Math.min(680,f_96543_-14);leftX=(f_96543_-wide)/2;
 cols=Math.max(2,Math.min(5,(wide-12)/125));cellW=(wide-14)/cols;
 int room=Math.min(460,f_96544_-137);
 rows=Math.max(1,room/71);cellH=Math.min(106,room/rows);
 topY=(f_96544_-rows*cellH-127)/2;footer=topY+30+rows*cellH;
 String value=search==null?"":search.m_94155_();
 int w=Math.min(175,wide/3);
 search=new net.minecraft.client.gui.components.EditBox(f_96547_,leftX+wide-w-30,topY+8,w,14,Component.m_237113_("搜索图纸"));
 search.m_94144_(value);search.m_94151_(this::filter);m_142416_(search);filter(value);
 }
 static final int mint=0xff76ead5,white=0xfff2f6fc,sub=0xffabc0d6;
 void text(GuiGraphics g,String s,int x,int y,int color){g.m_280056_(f_96547_,s,x,y,color,false);}
 void box(GuiGraphics g,int x,int y,int w,int h,int color){g.m_280509_(x,y,x+w,y+h,color);}
 boolean inside(double mx,double my,int x,int y,int w,int h){return mx>=x&&mx<x+w&&my>=y&&my<y+h;}
 int action(GuiGraphics g,double mx,double my,boolean click){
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
 void preview(){
 if(index<0||index>=files.size())return;
 try{prepare(Minecraft.m_91087_(),selectedMode(),manual);projected=previous=files.get(index);m_7379_();}
 catch(Exception e){clear();error="加载失败  "+e.getMessage();}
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
 net.minecraft.resources.ResourceLocation image(Path p){
 if(!textures.containsKey(p)){
 try(var in=Files.newInputStream(p)){
 var img=com.mojang.blaze3d.platform.NativeImage.m_85058_(in);
 var texture=new net.minecraft.client.renderer.texture.DynamicTexture(img);
 textures.put(p,Minecraft.m_91087_().m_91097_().m_118490_("archicraft_thumb",texture));
 }catch(Exception ignored){textures.put(p,null);}
 }
 return textures.get(p);
 }
 @Override public void m_7861_(){
 var manager=Minecraft.m_91087_().m_91097_();for(var tex:textures.values())if(tex!=null)manager.m_118513_(tex);textures.clear();super.m_7861_();
 }
 @Override public void m_88315_(GuiGraphics g,int mx,int my,float dt){
 m_280273_(g);
 if(removal!=null){removeScroll=Math.min(removeScroll,Math.max(0,removal.names().size()-dialogRows()));confirmRemoval(g,mx,my);return;}
 if(panel){materials(g,mx,my);return;}
 int x=leftX,y=topY;
 box(g,x,y,wide,footer-y+92,0xfc101c2b);
 box(g,x+7,y+9,3,12,mint);
 text(g,"图纸库  /  "+shown.size(),x+15,y+11,white);
 chip(g,mx,my,x+82,y+6,56,18,managing?"退出多选":"批量删除",managing);
 if(wide>470)text(g,managing?"勾选后点击删除":"滚轮浏览 · 双击预览",x+146,y+11,sub);

 String hover="";
 for(int j=0;j<cols*rows&&first*cols+j<shown.size();j++){
 var card=shown.get(first*cols+j);
 int u=x+7+j%cols*cellW,v=y+30+j/cols*cellH,w=cellW-4,h=cellH-4;
 boolean over=inside(mx,my,u,v,w,h),sel=managing?marked.contains(files.get(card.id)):index==card.id;
 if(over)hover=card.key;
 box(g,u,v,w,h,sel?mint:over?0xff68859e:0xff293a50);
 box(g,u+1,v+1,w-2,h-2,sel?0xff203e49:0xff1b2b40);
 box(g,u+2,v+2,w-4,h-26,over?0xff40556b:0xff2a3f55);
 int ih=Math.min(h-27,(w-5)*144/320),iw=ih*320/144;
 var tex=image(card.image);
 if(tex!=null){g.m_280246_(1,1,1,1);g.m_280411_(tex,u+(w-iw)/2,v+2+(h-26-ih)/2,iw,ih,0f,0f,320,144,320,144);}
 else text(g,"暂无预览",u+9,v+10,sub);
 if(managing){
  box(g,u+w-19,v+3,16,16,sel?0xff174840:0xff101c2b);
  if(sel)MaterialView.mark(g,u+w-15,v+7,true);else box(g,u+w-14,v+8,6,6,sub);
 }else trash(g,u+w-19,v+3,inside(mx,my,u+w-19,v+3,16,16));
 text(g,f_96547_.m_92834_(card.title,w-9),u+5,v+h-22,sel?mint:white);
 text(g,f_96547_.m_92834_(card.info,w-9),u+5,v+h-11,sub);
 }
 if(maxFirst()>0){int bar=rows*cellH-4,len=Math.max(9,bar*rows/(maxFirst()+rows));
 box(g,x+wide-7,y+30,3,bar,0xff2d4057);box(g,x+wide-7,y+30+(bar-len)*first/maxFirst(),3,len,mint);}
 if(shown.isEmpty())text(g,"没有匹配的图纸",x+12,y+50,sub);
 if(managing){
  fit(g,notice.isEmpty()?"已选 "+marked.size()+" 张 · 跨页保留选择":notice,x+9,footer+6,wide-126,sub);
  chip(g,mx,my,x+wide-111,footer+1,102,18,"删除所选 ("+marked.size()+")",!marked.isEmpty());
  text(g,"点击卡片选择或取消 · Esc 退出多选",x+9,footer+33,sub);
  super.m_88315_(g,mx,my,dt);return;
 }
 String status=error.isEmpty()?("高度 "+height+"    前方 "+distance+" 格    /    "+(!hover.isEmpty()?hover:index<0?"":all.get(index).key)):error;
 text(g,f_96547_.m_92834_(overVision(mx,my)?"点击开关 · 滚轮调节亮度":notice.isEmpty()?status:notice,wide-125),x+8,footer+6,error.isEmpty()?sub:0xffff9988);
 chip(g,mx,my,x+wide-111,footer+1,102,18,"材料 · "+Materials.labels[selectedMode()],selectedMode()!=0);
 int sy=footer+46;
 int vw=visionWidth(),vx=x+wide-7-vw;
 boolean hoverSkip=inside(mx,my,x+7,sy,wide-17-vw,19);
 int pct=ShaderVision.value();
 box(g,vx,sy,vw,19,overVision(mx,my)?0xff39546b:pct>0?0xff174840:0xff283d54);
 if(pct>0)box(g,vx,sy+17,vw*pct/100,2,mint);
 fit(g,"光影夜视 "+(pct==0?"关":pct+"%"),vx+5,sy+5,vw-9,pct>0?mint:white);
 box(g,x+7,sy,wide-17-vw,19,hoverSkip?0xff3a556b:skipMissing?0xff174840:0xff283d54);
 box(g,x+12,sy+4,11,11,skipMissing?mint:white);
 box(g,x+13,sy+5,9,9,0xff132133);
 if(skipMissing)MaterialView.mark(g,x+14,sy+5,true);
 text(g,"材料不足时自动跳过",x+29,sy+5,skipMissing?mint:white);
 if(wide-vw>210)fit(g,skipMissing?"生存 · 先建可用部分":"生存 · 缺料暂停，白框补给",x+137,sy+5,wide-155-vw,skipMissing?mint:0xffffd59d);
 int half=wide/2;
 boolean mod=Pack.present();
 box(g,x+7,sy+22,half-9,19,usePack&&mod?0xff174840:0xff283d54);
 box(g,x+12,sy+26,11,11,mod?white:sub);box(g,x+13,sy+27,9,9,0xff132133);
 if(mod&&usePack)MaterialView.mark(g,x+14,sy+27,true);
 fit(g,mod?"允许精妙背包补给":"未检测到精妙背包",x+29,sy+27,half-33,mod?white:sub);
 box(g,x+half,sy+22,half-7,19,0xff283d54);
 fit(g,"垫脚 · "+(propChoice==0?"智能选择":Survival.label(Survival.pillarBlocks.get(propChoice-1)))+" ↻",x+half+6,sy+27,half-16,mint);
 action(g,mx,my,false);super.m_88315_(g,mx,my,dt);
 if(search.m_94155_().isEmpty()&&!search.m_93696_())text(g,"搜索名称或文件名",x+wide-Math.min(175,wide/3)-25,y+11,sub);
 }
 static void prepare(Minecraft mc,int mode,Map<String,String> manual)throws Exception{
 clear();note="";
 if(vanilla.isEmpty())try(var in=Creative.class.getResourceAsStream("/vanilla.json")){vanilla.addAll(Arrays.asList(gson.fromJson(new String(in.readAllBytes(),java.nio.charset.StandardCharsets.UTF_8),String[].class)));}
 var data=JsonParser.parseString(Files.readString(files.get(index))).getAsJsonObject();
 var cells=data.getAsJsonArray("cells");
 if(cells.size()<1||cells.size()>100000)throw new Exception("图纸大小超限");
 var recipe=mode==0?null:Materials.plan(idsOf(cells),bag(mc),mode,manual);
 if(recipe!=null&&recipe.total==0)throw new Exception("当前方案没有可建造方块");
 int seq=0;
 var p=mc.f_91074_;var base=p.m_20183_();var dir=p.m_6350_();
 int dx=dir.m_122429_(),dz=dir.m_122431_();
 var rot=Rotation.values()[Math.floorMod((dz==1?0:dx==-1?1:dz==-1?2:3)+turns,4)];
 var cache=new HashMap<String,BlockState>();
 int min=Integer.MAX_VALUE,max=Integer.MIN_VALUE,near=Integer.MAX_VALUE;
 for(var el:cells){var c=el.getAsJsonArray();int x=c.get(0).getAsInt(),z=c.get(2).getAsInt();
 if(Math.abs((long)x)>1024||Math.abs((long)z)>1024)throw new Exception("图纸范围过大");
 int u=rotate(x,z),v=rotate(z,-x);min=Math.min(min,u);max=Math.max(max,u);near=Math.min(near,v);}
 for(var el:cells){
 var c=el.getAsJsonArray();int x=c.get(0).getAsInt(),y=c.get(1).getAsInt(),z=c.get(2).getAsInt();
 int u=rotate(x,z)-(min+max)/2,v=rotate(z,-x)-near+distance;
 var pos=base.m_7918_(dz*u+dx*v,y+height,dz*v-dx*u);
 String id=c.get(3).getAsString(),spec=c.size()>4?c.get(4).getAsString():"minecraft:"+id;
 if(!vanilla.contains(id)||banned.contains(id)||(!spec.equals("minecraft:"+id)&&!spec.startsWith("minecraft:"+id+"["))||spec.contains("{")||Math.abs((long)y)>512)throw new Exception("不支持 "+id);
 if(mc.f_91072_.m_105295_()==net.minecraft.world.level.GameType.SURVIVAL)Survival.original.put(pos,Materials.input(id,spec));
 if(recipe!=null){
  String replacement=recipe.targets[seq++];
  if(replacement==null)continue;
  spec=Materials.retarget(id,spec,replacement);id=replacement;
 }
 var state=cache.get(spec);
 if(state==null){state=BlockStateParser.m_245437_(BuiltInRegistries.f_256975_.m_255303_(),spec,false).f_234748_().m_60717_(rot);cache.put(spec,state);}
 if(state.m_60795_())continue;
 states.put(pos,state);plan.put(pos,id);
 }
 for(var pos:plan.keySet())if(!plan.containsKey(pos.m_7494_())||!plan.containsKey(pos.m_7495_())||!plan.containsKey(pos.m_122012_())||!plan.containsKey(pos.m_122019_())||!plan.containsKey(pos.m_7918_(1,0,0))||!plan.containsKey(pos.m_7918_(-1,0,0)))shell.add(pos);
 name=data.getAsJsonObject("summary").get("file").getAsString()+(mode==0?"":" · "+Materials.labels[mode]);Survival.overrides.clear();if(mode==2)Survival.overrides.putAll(manual);Survival.initialize(mc,base,dx,dz,mode,data.getAsJsonObject("summary").get("file").getAsString());anchor=base+" "+dir;beginFollow(base,dx,dz);delay=0;update(mc);
 }
 static int rotate(int x,int z){return switch(turns){case 1->-z;case 2->-x;case 3->z;default->x;};}
 static void start(Minecraft mc){
 if(job!=null||states.isEmpty()||!allowed(mc))return;
 note=""; job=new Job(mc.m_91092_(),mc.f_91074_.m_20148_(),mc.f_91073_.m_46472_(),new ArrayList<>(states.entrySet().stream().map(e->Map.entry(e.getKey(),e.getValue())).toList()));
 }
 static final class Job{
 final IntegratedServer srv; final UUID owner;final ResourceKey<Level> dim;final List<Map.Entry<BlockPos,BlockState>> cells;
 int skipped; volatile int checked,placed,cursor;volatile boolean cancel;
 Job(IntegratedServer s,UUID u,ResourceKey<Level>d,List<Map.Entry<BlockPos,BlockState>> c){srv=s;owner=u;dim=d;cells=c;}
 void finish(String result){note=result+" · 已放 "+placed+" 格 · 跳过 "+skipped+" 格";job=null;}
 void run(){
 var p=srv.m_6846_().m_11259_(owner);
 if(cancel||srv.m_6992_()||p==null||!p.m_7500_()||p.m_284548_().m_46472_()!=dim){finish("已停止");return;}
 var level=p.m_284548_();
 boolean scan=checked<cells.size();
 for(int n=0;n<(scan?3000:384);n++){
 int i=scan?checked:cursor;
 if(i==cells.size())break;
 var cell=cells.get(i);var pos=cell.getKey();var target=cell.getValue();
 if(cancel){finish("已停止");return;}
 if(!level.m_46805_(pos)||level.m_151562_(pos.m_123342_())||!level.m_6857_().m_61937_(pos)){finish("范围未加载或越界");return;}
 if(scan){checked++;continue;}
 cursor++;
 var old=level.m_8055_(pos);
 if(!old.m_60795_()&&old.m_60734_()!=target.m_60734_()){skipped++;continue;}
 if(old.m_60795_()&&((target.m_155947_()&&!Set.of("minecraft:furnace","minecraft:campfire").contains(BuiltInRegistries.f_256975_.m_7981_(target.m_60734_()).toString()))||level.m_45933_(null,new AABB(pos)).stream().anyMatch(e->e instanceof net.minecraft.world.entity.LivingEntity))){skipped++;continue;}
 if(old.m_60795_()){
 if(!level.m_7731_(pos,target,2|16)){skipped++;continue;}
 placed++;
 }
 }
 if(cursor==cells.size())finish(skipped>0?"本轮结束":"建造完成");
 }
 }
}



