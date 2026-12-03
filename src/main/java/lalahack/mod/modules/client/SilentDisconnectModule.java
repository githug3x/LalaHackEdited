package lalahack.mod.modules.client;

import net.minecraft.util.Formatting;
import net.minecraft.text.Text;
import net.minecraft.client.MinecraftClient;
import net.minecraft.network.DisconnectionInfo;
import lalahack.mod.modules.support.Module;
import lalahack.mod.settings.enums.ui.Category;
import lalahack.util.types.settings.Setting;

public final class SilentDisconnectModule extends Module {
   private static SilentDisconnectModule silentDisconnectModule;
   private static Object objectValue;
   public final Setting<Boolean> showReasonSetting = this.addBoolean("ShowReason", true);

   public SilentDisconnectModule() {
      super("SilentDisconnect", "Keeps the client world visible after a server disconnect and shows the reason in chat.", Category.CLIENT);
      silentDisconnectModule = this;
   }

   public static void cacheNetworkHandler(MinecraftClient client) {
      objectValue = client == null ? null : client.getNetworkHandler();
   }

   public static boolean shouldSuppressDisconnect(Object object, DisconnectionInfo disconnectionInfo) {
      SilentDisconnectModule silentDisconnectModule2 = silentDisconnectModule;
      if (silentDisconnectModule2 == null || !silentDisconnectModule2.isEnabled()) {
         return false;
      } else if (object == objectValue) {
         objectValue = null;
         return false;
      } else {
         MinecraftClient client = MinecraftClient.getInstance();
         if (client.world == null) {
            return false;
         } else {
            Text text = disconnectionInfo != null && disconnectionInfo.reason() != null ? disconnectionInfo.reason() : Text.literal("The server closed the connection.");
            client.execute(() -> SilentDisconnectModule.showDisconnectReason(silentDisconnectModule2, client, text));
            lalahack.LaLaHack.LOGGER.warn("Server disconnected while SilentDisconnect was enabled: {}", text.getString());
            return true;
         }
      }
   }

   private static void showDisconnectReason(SilentDisconnectModule silentDisconnectModule, MinecraftClient client, Text text) {
      if ((Boolean)silentDisconnectModule.showReasonSetting.getValue() && client.inGameHud != null) {
         client.inGameHud.getChatHud().addMessage(Text.literal("[SilentDisconnect] ").formatted(Formatting.RED).append(text));
      }
   }
}
