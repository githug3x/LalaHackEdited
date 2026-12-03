package lalahack.mod.modules.client;

import bichi.event.system.Subscribe;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.client.network.PlayerListEntry;
import lalahack.api.events.lifecycle.ClientTickEvent;
import lalahack.mod.modules.support.Module;
import lalahack.mod.settings.enums.ui.Category;
import lalahack.util.types.helpers.StopwatchTimer;
import lalahack.util.types.settings.Setting;
public class PingReporterModule extends Module {
   public static PingReporterModule INSTANCE;
   public final Setting<Double> delaySetting = this.addNumber("Delay", 10.5, 1.0, 60.0, 0.5);
   public final Setting<Boolean> antiSpamSetting = this.addBoolean("AntiSpam", true, "Appends 4 random letters to bypass server spam filters.");
   private final StopwatchTimer stopwatch = new StopwatchTimer();

   public PingReporterModule() {
      super("PingReporter", "Automatically reports your current ping in chat periodically.", Category.CLIENT);
      INSTANCE = this;
   }

   @Override
   public void onEnable() {
      this.stopwatch.reset();
   }

   @Subscribe
   public void onClientTickEvent(ClientTickEvent event) {
      if (!isNotInGame()) {
         if (this.stopwatch.hasElapsed((long)((Double)this.delaySetting.getValue() * 1000.0))) {
            int index = this.calcPing();
            String text = "MyPing is " + index + "!";
            if ((Boolean)this.antiSpamSetting.getValue()) {
               text = text + " " + randomSuffix();
            }

            if (text.length() > 256) {
               text = text.substring(0, 256);
            }

            this.sendChat(text);
            this.stopwatch.reset();
         }
      }
   }

   private static String randomSuffix() {
      StringBuilder stringBuilder = new StringBuilder(4);

      for (int i = 0; i < 4; i++) {
         stringBuilder.append((char)(97 + ThreadLocalRandom.current().nextInt(26)));
      }

      return stringBuilder.toString();
   }

   private int calcPing() {
      if (mc.getNetworkHandler() != null && mc.player != null) {
         PlayerListEntry playerListEntry = mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
         return playerListEntry != null ? playerListEntry.getLatency() : 0;
      } else {
         return 0;
      }
   }

   private void sendChat(String text) {
      if (mc.getNetworkHandler() != null) {
         mc.getNetworkHandler().sendChatMessage(text);
      }
   }

   @Override
   public String getPingText() {
      return this.calcPing() + "ms";
   }
}
