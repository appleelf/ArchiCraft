package archicraft;
import java.util.*;
class RealRegistry {
 public static void main(String[] args)throws Exception{
  net.minecraft.SharedConstants.m_142977_();
  try{net.minecraft.server.Bootstrap.m_135870_();}catch(ExceptionInInitializerError e){if(!e.getStackTrace()[0].getClassName().equals("net.minecraftforge.network.NetworkHooks"))throw e;System.out.println("Registry-only run: no Forge networking");}
  BlockRules.refresh();
  System.out.println("Registry cubes "+Materials.full.size()+" slabs "+Materials.slabs.size()+" stairs "+Materials.stairs.size());
  for(String k:List.of("stone","grass_block","jungle_log","mangrove_planks","glass","blue_concrete","cobblestone","dirt","purple_wool","diamond_block"))assert Materials.allowed.contains(k):k;
  for(String k:List.of("sand","gravel","anvil","chest","hopper","tnt","piston","bedrock","oak_slab","oak_stairs","infested_stone","redstone_block","furnace"))assert !Materials.allowed.contains(k):k;
  java.nio.file.Files.write(java.nio.file.Path.of("checks/registry.txt"),List.of(String.join(",",Materials.full),String.join(",",Materials.slabs),String.join(",",Materials.stairs),String.join(",",Materials.smartOrder)));
  assert !Materials.smartOrder.contains("diamond_block");
  assert Materials.slabs.contains("oak_slab")&&Materials.stairs.contains("oak_stairs");
 }
}


