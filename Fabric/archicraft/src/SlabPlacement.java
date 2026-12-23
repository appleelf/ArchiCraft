package archicraft;

import java.util.function.Predicate;

/** Geometry only. All final clicks still go through BlockPlaceContext and the normal game mode. */
final class SlabPlacement {
 private SlabPlacement(){}
 private static final net.minecraft.class_2350[] SIDES=net.minecraft.class_2350.values();
 private static final double[] OFFSETS={0,-.32,.32};
 static net.minecraft.class_2771 type(net.minecraft.class_2680 state){
  return state!=null&&state.method_26204() instanceof net.minecraft.class_2482?state.method_11654(net.minecraft.class_2482.field_11501):null;
 }
 static net.minecraft.class_2771 dry(net.minecraft.class_2680 state){
  net.minecraft.class_2771 t=type(state);
  return t!=null&&!state.method_11654(net.minecraft.class_2482.field_11502)?t:null;
 }
 static boolean sameShape(net.minecraft.class_2680 wanted,net.minecraft.class_2680 placed){
  return type(wanted)!=null&&type(wanted)==type(placed)
    &&wanted.method_11654(net.minecraft.class_2482.field_11502).equals(placed.method_11654(net.minecraft.class_2482.field_11502));
 }
 static net.minecraft.class_238 bounds(net.minecraft.class_2338 p,net.minecraft.class_2680 state){
  return bounds(p,type(state));
 }
 static net.minecraft.class_238 bounds(net.minecraft.class_2338 p,net.minecraft.class_2771 t){
  if(t==null||t==net.minecraft.class_2771.field_12682)return new net.minecraft.class_238(p);
  int x=p.method_10263(),y=p.method_10264(),z=p.method_10260();
  double bottom=y+(t==net.minecraft.class_2771.field_12679?.5:0);
  return new net.minecraft.class_238(x,bottom,z,x+1,bottom+.5,z+1);
 }
 static net.minecraft.class_2771 result(net.minecraft.class_2338 target,net.minecraft.class_3965 hit){
  if(target.equals(hit.method_17777()))return net.minecraft.class_2771.field_12682;
  net.minecraft.class_2350 face=hit.method_17780();
  if(face==net.minecraft.class_2350.field_11036)return net.minecraft.class_2771.field_12681;
  if(face==net.minecraft.class_2350.field_11033)return net.minecraft.class_2771.field_12679;
  return hit.method_17784().field_1351-target.method_10264()>.5?net.minecraft.class_2771.field_12679:net.minecraft.class_2771.field_12681;
 }
 // Never click the inner face of an adjacent half slab. A same-material click there
 // would combine the support itself. The only allowed merge is our own second click.
 private static boolean compatible(net.minecraft.class_2350 face,net.minecraft.class_2771 support,net.minecraft.class_2771 desired){
  if(face==net.minecraft.class_2350.field_11036)return desired!=net.minecraft.class_2771.field_12679&&support!=net.minecraft.class_2771.field_12681;
  if(face==net.minecraft.class_2350.field_11033)return desired!=net.minecraft.class_2771.field_12681&&support!=net.minecraft.class_2771.field_12679;
  return support==null||support==net.minecraft.class_2771.field_12682||desired==net.minecraft.class_2771.field_12682||support==desired;
 }
 static boolean connected(net.minecraft.class_1922 level,net.minecraft.class_2338 dest,net.minecraft.class_2771 desired,
                          Predicate<net.minecraft.class_2338> valid,Predicate<net.minecraft.class_2338> full){
  if(desired==null)return false;
  for(net.minecraft.class_2350 d:SIDES){
   net.minecraft.class_2338 p=dest.method_10093(d);
   if(!valid.test(p))continue;
   net.minecraft.class_2771 t=dry(level.method_8320(p));
   if((t!=null||full.test(p))&&compatible(d.method_10153(),t,desired))return true;
  }
  return false;
 }
 private static net.minecraft.class_3965 ray(net.minecraft.class_1922 level,net.minecraft.class_1297 actor,net.minecraft.class_243 eye,net.minecraft.class_2338 p,net.minecraft.class_2350 face,
                                    double reach,net.minecraft.class_243 end){
  if(eye.method_1025(end)>(reach+.002)*(reach+.002))return null;
  net.minecraft.class_3965 hit=level.method_17742(new net.minecraft.class_3959(eye,end,net.minecraft.class_3959.class_3960.field_17559,net.minecraft.class_3959.class_242.field_1348,actor));
  if(hit.method_17783()!=net.minecraft.class_239.class_240.field_1332||hit.method_17781()||!p.equals(hit.method_17777())||hit.method_17780()!=face
    ||eye.method_1025(hit.method_17784())>reach*reach)return null;
  return hit;
 }
 private static net.minecraft.class_3965 vertical(net.minecraft.class_1922 level,net.minecraft.class_1297 actor,net.minecraft.class_243 eye,net.minecraft.class_2338 p,net.minecraft.class_2350 face,
                                        double reach,double height){
  double y=p.method_10264()+height;
  if(face==net.minecraft.class_2350.field_11036?eye.field_1351<=y:eye.field_1351>=y)return null;
  for(double a:OFFSETS)for(double b:OFFSETS){
   net.minecraft.class_243 end=new net.minecraft.class_243(p.method_10263()+.5+a,y+(face==net.minecraft.class_2350.field_11036?-.001:.001),p.method_10260()+.5+b);
   net.minecraft.class_3965 hit=ray(level,actor,eye,p,face,reach,end);
   if(hit!=null)return hit;
  }
  return null;
 }
 static net.minecraft.class_3965 find(net.minecraft.class_1922 level,net.minecraft.class_1297 actor,net.minecraft.class_243 eye,net.minecraft.class_2338 dest,net.minecraft.class_2771 desired,
                             net.minecraft.class_2771 partial,double reach,Predicate<net.minecraft.class_2338> valid,Predicate<net.minecraft.class_2338> full){
  if(desired==null||!valid.test(dest))return null;
  if(partial!=null){
   if(desired!=net.minecraft.class_2771.field_12682||partial==net.minecraft.class_2771.field_12682||dry(level.method_8320(dest))!=partial)return null;
   return vertical(level,actor,eye,dest,partial==net.minecraft.class_2771.field_12681?net.minecraft.class_2350.field_11036:net.minecraft.class_2350.field_11033,reach,.5);
  }
  if(!level.method_8320(dest).method_26215())return null;
  for(net.minecraft.class_2350 d:SIDES){
   net.minecraft.class_2338 p=dest.method_10093(d);
   net.minecraft.class_2350 face=d.method_10153();
   if(!valid.test(p))continue;
   net.minecraft.class_2771 t=dry(level.method_8320(p));
   if(!compatible(face,t,desired)||(t==null&&!full.test(p)))continue;
   if(face==net.minecraft.class_2350.field_11036||face==net.minecraft.class_2350.field_11033){
    net.minecraft.class_3965 h=vertical(level,actor,eye,p,face,reach,face==net.minecraft.class_2350.field_11036?1:0);
    if(h!=null)return h;
    continue;
   }
   int dx=face.method_10148(),dz=face.method_10165();
   net.minecraft.class_243 center=net.minecraft.class_243.method_24953(p);
   if((eye.field_1352-center.field_1352)*dx+(eye.field_1350-center.field_1350)*dz<=.5)continue;
   net.minecraft.class_2771 half=desired;
   if(half==net.minecraft.class_2771.field_12682)half=t==net.minecraft.class_2771.field_12679||t==net.minecraft.class_2771.field_12681?t:
     eye.field_1351>=center.field_1351?net.minecraft.class_2771.field_12681:net.minecraft.class_2771.field_12679;
   for(double offset:OFFSETS){
    net.minecraft.class_243 end=center.method_1031(dx*.499+dz*offset,half==net.minecraft.class_2771.field_12679?.25:-.25,dz*.499+dx*offset);
    net.minecraft.class_3965 hit=ray(level,actor,eye,p,face,reach,end);
    if(hit!=null&&result(dest,hit)==half)return hit;
   }
  }
  return null;
 }
}
