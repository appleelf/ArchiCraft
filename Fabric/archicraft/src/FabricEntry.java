package archicraft;
import net.fabricmc.fabric.api.client.rendering.v1.*;
public class FabricEntry implements net.fabricmc.api.ClientModInitializer {
 public void onInitializeClient(){
 net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.END_CLIENT_TICK.register(mc->ArchiCraft.Client.onTick());
 net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents.END_SERVER_TICK.register(ArchiCraft.Client::server);
 HudRenderCallback.EVENT.register((g,d)->ArchiCraft.Client.hud(g));
 WorldRenderEvents.AFTER_TRANSLUCENT.register(ArchiCraft.Client::render);
 }
}