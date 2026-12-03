package lalahack.mod.modules.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.TitleScreen;
import lalahack.mod.modules.support.Module;
import lalahack.mod.settings.enums.ui.Category;
import lalahack.util.types.settings.Setting;

public final class AntiCrashModule extends Module {
   private static AntiCrashModule antiCrashModule;
   private static long timeValue;
   private static int countValue;
   public final Setting<Boolean> logCrashSetting = this.addBoolean("LogCrash", true);
   public final Setting<Integer> maxRecoveriesSetting = this.addNumber("MaxRecoveries", 3, 1, 10, 1);

   public AntiCrashModule() {
      super("AntiCrash", "Returns to the title screen after recoverable client exceptions.", Category.CLIENT);
      this.enabled.setValueSilently(true);
      antiCrashModule = this;
   }

   public static boolean shouldSuppressCrash(MinecraftClient client, Throwable cause) {
      AntiCrashModule antiCrashModule2 = antiCrashModule;
      if (antiCrashModule2 != null && !(Boolean)antiCrashModule2.enabled.getValue()) {
         return false;
      } else if (!(cause instanceof VirtualMachineError) && !"java.lang.ThreadDeath".equals(cause.getClass().getName())) {
         long now = System.currentTimeMillis();
         if (now - timeValue > 30000L) {
            timeValue = now;
            countValue = 0;
         }

         int index = antiCrashModule2 == null ? 3 : (Integer)antiCrashModule2.maxRecoveriesSetting.getValue();
         if (countValue >= index) {
            return false;
         } else {
            countValue++;
            if (antiCrashModule2 == null || (Boolean)antiCrashModule2.logCrashSetting.getValue()) {
               lalahack.LaLaHack.LOGGER.error("Recovered from a client exception; returning to the title screen (attempt {}/{})", countValue, index, cause);
            }

            TitleScreen titleScreen = new TitleScreen();

            try {
               client.disconnect(titleScreen, false);
            } catch (Throwable caught) {
               try {
                  client.setScreen(titleScreen);
               } catch (Throwable caught2) {
                  lalahack.LaLaHack.LOGGER.error("AntiCrash could not open the title screen", caught2);
                  return false;
               }
            }

            return true;
         }
      } else {
         return false;
      }
   }
}
