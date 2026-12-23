package archicraft;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.phys.BlockHitResult;

// Classification is independent of the priority order for consuming materials.
final class BlockRules {
 private static boolean ordinary(BlockState s) {
  var block=s.m_60734_();
  if(block instanceof FallingBlock||block instanceof EntityBlock||block instanceof InfestedBlock
     ||block instanceof TntBlock||block instanceof MagmaBlock||block instanceof IceBlock
     ||block instanceof LeavesBlock||block instanceof SlimeBlock
     ||block instanceof HoneyBlock||block instanceof SpongeBlock||block instanceof WetSpongeBlock)return false;
  if(s.m_60795_()||s.m_155947_()||s.m_247087_()||s.m_60803_()||!s.m_60819_().m_76178_())return false;
  for(var p:s.m_61147_()){
   if(p==BlockStateProperties.f_61365_&&block instanceof RotatedPillarBlock)continue;
   if(p==BlockStateProperties.f_61451_&&block instanceof SnowyDirtBlock)continue;
   return false;
  }
  var empty=EmptyBlockGetter.INSTANCE;
  var pos=BlockPos.f_121853_;
  return s.m_60800_(empty,pos)>=0&&s.m_60838_(empty,pos)&&Block.m_49916_(s.m_60808_(empty,pos));
 }
 static void refresh(){
  Set<String> cubes=new TreeSet<>(),steps=new TreeSet<>(),stairs=new TreeSet<>(),common=new TreeSet<>();
  for(Block block:BuiltInRegistries.f_256975_){
   var key=BuiltInRegistries.f_256975_.m_7981_(block);
   String id=key.m_135815_();
   if(!key.m_135827_().equals("minecraft")||Creative.banned.contains(id))continue;
   try{
    if(!(block.m_5456_() instanceof BlockItem item)||item.m_40614_()!=block)continue;
    if(block instanceof SlabBlock){steps.add(id);continue;}
    if(block instanceof StairBlock){stairs.add(id);continue;}
    BlockState state=block.m_49966_();
    if(!ordinary(state))continue;
    cubes.add(id);
    if(state.m_204336_(BlockTags.f_13090_)||state.m_204336_(BlockTags.f_13106_)||
       state.m_204336_(BlockTags.f_13061_)||state.m_204336_(BlockTags.f_198156_)||
       state.m_204336_(BlockTags.f_13089_)||block instanceof GrassBlock)common.add(id);
   }catch(RuntimeException unknown){ /* Unclassifiable states stay manual. */ }
  }
  Materials.install(cubes,steps,stairs,common);
 }
 static boolean canPlace(Minecraft mc,BlockPos dest,BlockHitResult hit){
  return canPlace(mc,dest,hit,null);
 }
 static boolean canPlace(Minecraft mc,BlockPos dest,BlockHitResult hit,SlabType expected){
  try{
   var player=mc.f_91074_;
   if(!(player.m_21205_().m_41720_() instanceof BlockItem item))return false;
   var ctx=new BlockPlaceContext(player,InteractionHand.MAIN_HAND,player.m_21205_(),hit);
   if(!ctx.m_7059_()||!dest.equals(ctx.m_8083_()))return false;
   BlockState actual=item.m_40614_().m_5573_(ctx);
   if(actual==null||actual.m_60734_()!=item.m_40614_()||!actual.m_60710_(mc.f_91073_,dest))return false;
   if(expected!=null)return SlabPlacement.dry(actual)==expected;
   return ordinary(actual)&&actual.m_60838_(mc.f_91073_,dest);
  }catch(RuntimeException unsupported){return false;}
 }
}

