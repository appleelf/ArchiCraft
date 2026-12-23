package archicraft;
import net.minecraft.client.gui.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.registries.BuiltInRegistries;
import java.util.*;
final class MaterialView {
 static final int green=0xff79ebba,red=0xffff887f,sub=0xffa2bbd1,white=0xffedf5ff;
 static void text(GuiGraphics g,Font f,String s,int x,int y,int w,int c){
  g.m_280056_(f,f.m_92834_(s,Math.max(1,w)),x,y,c,false);
 }
 static void icon(GuiGraphics g,String id,int x,int y){
  var b=BuiltInRegistries.f_256975_.m_7745_(new ResourceLocation("minecraft",id));
  if(b!=null)g.m_280480_(new ItemStack(b),x,y);
 }
 static void mark(GuiGraphics g,int x,int y,boolean ok){
  for(int i=0;i<7;i++){
   int j=ok?(i<2?3+i:7-i):i;
   g.m_280509_(x+i,y+j,x+i+1,y+j+2,ok?green:red);
   if(!ok)g.m_280509_(x+i,y+6-i,x+i+1,y+8-i,red);
  }
 }
 static void render(GuiGraphics g,Font f,Materials.Table t,Materials m,int mode,int x,int y,int w,int count,int scroll,double mx,double my,boolean creative,boolean chest){
  int a=x+w*31/100,b=a+(w<350?62:80),end=x+w;
  boolean picker=t.pick!=null;
  g.m_280509_(x,y-16,end,y-1,0xff23394f);
  if(picker)text(g,f,"选择 "+Survival.label(t.pick)+" ×"+t.editing.need()+"  /  已扣其他行预留",x+5,y-13,w-10,green);
  else{
   text(g,f,"图纸原料",x+5,y-13,a-x,sub);
   text(g,f,creative?"需求":chest?"需 / 包+箱":"需 / 持有",a,y-13,b-a,sub);
   text(g,f,mode==2?"点击行更换同类材料":mode==1?"原料缺口与替补":"原料缺口",b,y-13,end-b,sub);
  }
  for(int j=0;j<count;j++){
   int i=j+(picker?t.offset:scroll),v=y+j*20;
   if(i>=t.size())break;
   boolean hot=mx>=x&&mx<end&&my>=v&&my<v+20;
   g.m_280509_(x,v,end,v+19,hot&&mode==2?0xff304f65:j%2==0?0xff192c40:0xff152538);
   if(picker){
    String k=t.options.get(i);
    int have=Math.max(0,t.available(m,k)),after=t.projected(m,k);
    icon(g,k,x+3,v+1);
    text(g,f,Survival.label(k)+(i==0?(mode==1?" · 自动":" · 恢复"):""),x+23,v+5,w-164,white);
    if(creative)text(g,f,"选择",end-55,v+5,52,green);
    else{
     text(g,f,"可用 "+have,end-138,v+5,63,sub);
     text(g,f,after<0?"共缺 "+(-after):"选后余 "+after,end-73,v+5,72,after<0?red:green);
     if(hot){
      int total=m.stock.getOrDefault(k,0);
      g.m_280509_(x,y-16,end,y-1,0xff284358);
      text(g,f,Survival.label(k)+"  库存 "+total+"  已留 "+(total-t.available(m,k))+"  本行需 "+t.editing.need()+(Materials.automatic(k)?"":" · 手放"),x+4,y-13,w-8,white);
     }
    }
    continue;
   }
   var r=t.rows.get(i);String k=r.id(),z=r.target();
   int have=m.stock.getOrDefault(k,0),gap=Math.max(0,r.need()-have);
   icon(g,k,x+2,v+1);text(g,f,Survival.label(k),x+21,v+5,a-x-22,white);
   text(g,f,r.need()+(creative?"":" / "+have),a,v+5,b-a-1,white);
   int u=b;
   if(!creative&&gap>0){
    String d=w<355&&r.lack()>0?"":"缺"+gap;mark(g,u,v+6,false);text(g,f,d,u+10,v+5,44,red);u+=f.m_92895_(d)+14;
   }
   if(z.isEmpty())text(g,f,"省略",u,v+5,end-u-2,sub);
   else{
    int balance=m.stock.getOrDefault(z,0)-m.need.getOrDefault(z,0);
    String note=creative?"":r.lack()>0?"还缺 "+r.lack():mode==2&&balance>=0&&!k.equals(z)?"余"+balance:"";
    int space=f.m_92895_(note);
    if(space>0)text(g,f,note,end-16-space,v+5,space+1,r.lack()>0?red:sub);
    if(!k.equals(z)){
     icon(g,z,u,v+1);u+=18;
     text(g,f,Survival.label(z)+" ×"+r.qty(),u,v+5,end-u-18-space,r.lack()>0?0xffffcd91:green);
    }else if(gap==0||creative)text(g,f,mode==2&&!Materials.compatible(k,"stone")&&!Materials.slabs.contains(k)&&!Materials.stairs.contains(k)?"保留":mode==2?"点击更换":!creative&&!Materials.automatic(z)?"手动放置":Materials.slabs.contains(z)?"按图纸层位":"原料",u,v+5,end-u-16-space,sub);
    mark(g,end-12,v+6,creative||r.lack()==0);
   }
   if(hot){
    String s=Survival.label(k)+" ×"+r.need()+" → "+(z.isEmpty()?"省略":Survival.label(z)+" ×"+r.qty()+(creative?"":r.lack()>0?"  仍缺 "+r.lack():"  已备齐")+(!creative&&!Materials.automatic(z)?" · 手动放置":""));
    g.m_280509_(x,y-16,end,y-1,0xff284358);text(g,f,s,x+4,y-13,w-8,white);
   }
  }
 }
}
