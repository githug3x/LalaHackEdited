package lalahack.api.runtime;

import bichi.event.system.EventBus;
import net.minecraft.client.MinecraftClient;
public interface Globals {
   MinecraftClient mc = MinecraftClient.getInstance();
   EventBus eventBus = new EventBus();

   static boolean isLocalPlayer(Object object) {
      return object == mc.player;
   }
}
