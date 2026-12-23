package archicraft;

import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.phys.*;

/** Geometry only. All final clicks still go through BlockPlaceContext and the normal game mode. */
final class SlabPlacement {
 private SlabPlacement(){}
 private static final Direction[] SIDES=Direction.values();
 private static final double[] OFFSETS={0,-.32,.32};
 static SlabType type(BlockState state){
  return state!=null&&state.m_60734_() instanceof SlabBlock?state.m_61143_(SlabBlock.f_56353_):null;
 }
 static SlabType dry(BlockState state){
  SlabType t=type(state);
  return t!=null&&!state.m_61143_(SlabBlock.f_56354_)?t:null;
 }
 static boolean sameShape(BlockState wanted,BlockState placed){
  return type(wanted)!=null&&type(wanted)==type(placed)
    &&wanted.m_61143_(SlabBlock.f_56354_).equals(placed.m_61143_(SlabBlock.f_56354_));
 }
 static AABB bounds(BlockPos p,BlockState state){
  return bounds(p,type(state));
 }
 static AABB bounds(BlockPos p,SlabType t){
  if(t==null||t==SlabType.DOUBLE)return new AABB(p);
  int x=p.m_123341_(),y=p.m_123342_(),z=p.m_123343_();
  double bottom=y+(t==SlabType.TOP?.5:0);
  return new AABB(x,bottom,z,x+1,bottom+.5,z+1);
 }
 static SlabType result(BlockPos target,BlockHitResult hit){
  if(target.equals(hit.m_82425_()))return SlabType.DOUBLE;
  Direction face=hit.m_82434_();
  if(face==Direction.UP)return SlabType.BOTTOM;
  if(face==Direction.DOWN)return SlabType.TOP;
  return hit.m_82450_().f_82480_-target.m_123342_()>.5?SlabType.TOP:SlabType.BOTTOM;
 }
 // Never click the inner face of an adjacent half slab. A same-material click there
 // would combine the support itself. The only allowed merge is our own second click.
 private static boolean compatible(Direction face,SlabType support,SlabType desired){
  if(face==Direction.UP)return desired!=SlabType.TOP&&support!=SlabType.BOTTOM;
  if(face==Direction.DOWN)return desired!=SlabType.BOTTOM&&support!=SlabType.TOP;
  return support==null||support==SlabType.DOUBLE||desired==SlabType.DOUBLE||support==desired;
 }
 static boolean connected(BlockGetter level,BlockPos dest,SlabType desired,
                          Predicate<BlockPos> valid,Predicate<BlockPos> full){
  if(desired==null)return false;
  for(Direction d:SIDES){
   BlockPos p=dest.m_121945_(d);
   if(!valid.test(p))continue;
   SlabType t=dry(level.m_8055_(p));
   if((t!=null||full.test(p))&&compatible(d.m_122424_(),t,desired))return true;
  }
  return false;
 }
 private static BlockHitResult ray(BlockGetter level,Entity actor,Vec3 eye,BlockPos p,Direction face,
                                    double reach,Vec3 end){
  if(eye.m_82557_(end)>(reach+.002)*(reach+.002))return null;
  BlockHitResult hit=level.m_45547_(new ClipContext(eye,end,ClipContext.Block.OUTLINE,ClipContext.Fluid.NONE,actor));
  if(hit.m_6662_()!=HitResult.Type.BLOCK||hit.m_82436_()||!p.equals(hit.m_82425_())||hit.m_82434_()!=face
    ||eye.m_82557_(hit.m_82450_())>reach*reach)return null;
  return hit;
 }
 private static BlockHitResult vertical(BlockGetter level,Entity actor,Vec3 eye,BlockPos p,Direction face,
                                        double reach,double height){
  double y=p.m_123342_()+height;
  if(face==Direction.UP?eye.f_82480_<=y:eye.f_82480_>=y)return null;
  for(double a:OFFSETS)for(double b:OFFSETS){
   Vec3 end=new Vec3(p.m_123341_()+.5+a,y+(face==Direction.UP?-.001:.001),p.m_123343_()+.5+b);
   BlockHitResult hit=ray(level,actor,eye,p,face,reach,end);
   if(hit!=null)return hit;
  }
  return null;
 }
 static BlockHitResult find(BlockGetter level,Entity actor,Vec3 eye,BlockPos dest,SlabType desired,
                             SlabType partial,double reach,Predicate<BlockPos> valid,Predicate<BlockPos> full){
  if(desired==null||!valid.test(dest))return null;
  if(partial!=null){
   if(desired!=SlabType.DOUBLE||partial==SlabType.DOUBLE||dry(level.m_8055_(dest))!=partial)return null;
   return vertical(level,actor,eye,dest,partial==SlabType.BOTTOM?Direction.UP:Direction.DOWN,reach,.5);
  }
  if(!level.m_8055_(dest).m_60795_())return null;
  for(Direction d:SIDES){
   BlockPos p=dest.m_121945_(d);
   Direction face=d.m_122424_();
   if(!valid.test(p))continue;
   SlabType t=dry(level.m_8055_(p));
   if(!compatible(face,t,desired)||(t==null&&!full.test(p)))continue;
   if(face==Direction.UP||face==Direction.DOWN){
    BlockHitResult h=vertical(level,actor,eye,p,face,reach,face==Direction.UP?1:0);
    if(h!=null)return h;
    continue;
   }
   int dx=face.m_122429_(),dz=face.m_122431_();
   Vec3 center=Vec3.m_82512_(p);
   if((eye.f_82479_-center.f_82479_)*dx+(eye.f_82481_-center.f_82481_)*dz<=.5)continue;
   SlabType half=desired;
   if(half==SlabType.DOUBLE)half=t==SlabType.TOP||t==SlabType.BOTTOM?t:
     eye.f_82480_>=center.f_82480_?SlabType.BOTTOM:SlabType.TOP;
   for(double offset:OFFSETS){
    Vec3 end=center.m_82520_(dx*.499+dz*offset,half==SlabType.TOP?.25:-.25,dz*.499+dx*offset);
    BlockHitResult hit=ray(level,actor,eye,p,face,reach,end);
    if(hit!=null&&result(dest,hit)==half)return hit;
   }
  }
  return null;
 }
}
