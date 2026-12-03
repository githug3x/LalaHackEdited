package lalahack.mod.gui.text;

import java.awt.Color;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.gui.screen.ingame.JigsawBlockScreen;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.AbstractCommandBlockScreen;
import net.minecraft.client.gui.screen.ingame.AnvilScreen;
import net.minecraft.client.gui.screen.ingame.BookEditScreen;
import net.minecraft.client.gui.screen.ingame.StructureBlockScreen;
import net.minecraft.client.gui.screen.ingame.AbstractSignEditScreen;
import lalahack.api.runtime.Globals;
import lalahack.core.game.TsfImeManager;
import lalahack.mod.gui.render.RoundedRectRenderer;
import lalahack.mod.modules.client.ClientSettingModule;
import lalahack.util.gui.ImeCompositionData;
import lalahack.util.gui.TextDrawUtil;

public final class ImeOverlayRenderer {
   private static boolean typing = true;
   private static boolean suppressing;
   private static boolean monitoring;

   private ImeOverlayRenderer() {
   }

   public static void tick() {
      ClientSettingModule clientSettingModule = ClientSettingModule.getClientSettingModule();
      boolean flag = clientSettingModule != null && (Boolean)clientSettingModule.inputFixSetting.getValue();
      boolean flag2 = flag && TsfImeManager.isAvailable();
      if (flag2 != monitoring) {
         monitoring = flag2;
         if (flag2) {
            TsfImeManager.startImeMonitor();
         } else {
            TsfImeManager.stopImeMonitor();
         }
      }

      if (flag != suppressing) {
         suppressing = flag;
         if (!flag) {
            TsfImeManager.setImeAllowed(true);
            typing = true;
            return;
         }
      }

      syncTypingState();
   }

   public static void shutdown() {
      if (monitoring) {
         monitoring = false;
         TsfImeManager.stopImeMonitor();
      }

      if (suppressing) {
         suppressing = false;
         TsfImeManager.setImeAllowed(true);
         typing = true;
      }
   }

   private static void syncTypingState() {
      if (suppressing) {
         boolean flag = isTypingScreen(Globals.mc.currentScreen);
         if (flag != typing) {
            typing = flag;
            TsfImeManager.setImeAllowed(flag);
         }
      }
   }

   public static void render(DrawContext context) {
      try {
         syncTypingState();
         ClientSettingModule clientSettingModule = ClientSettingModule.getClientSettingModule();
         if (clientSettingModule == null || !(Boolean)clientSettingModule.inputFixSetting.getValue() || !monitoring || !typing) {
            return;
         }

         ImeCompositionData imeCompositionData = TsfImeManager.getImeData();
         if (imeCompositionData.composition == null || imeCompositionData.composition.isEmpty()) {
            return;
         }

         if ((Boolean)clientSettingModule.inputFixHorizontalSetting.getValue()) {
            renderHorizontal(context, clientSettingModule, imeCompositionData);
         } else {
            renderVertical(context, clientSettingModule, imeCompositionData);
         }
      } catch (Throwable cause) {
      }
   }

   private static void renderHorizontal(DrawContext context, ClientSettingModule clientSettingModule, ImeCompositionData imeCompositionData) {
      float amount = 9.0F;
      float amount2 = 0.0F;

      for (String text : imeCompositionData.candidates) {
         amount2 += (float)TextDrawUtil.getWidth(text + "  ");
      }

      float value = Math.max((float)TextDrawUtil.getWidth(imeCompositionData.composition), amount2) + 8.0F;
      float amount3 = 30.0F;
      if (value > (float)Globals.mc.getWindow().getScaledWidth() - 4.0F) {
         renderVertical(context, clientSettingModule, imeCompositionData);
      } else {
         float[] values = anchor(clientSettingModule, value, amount3);
         drawBackground(context, clientSettingModule, values[0], values[1], value, amount3);
         TextDrawUtil.drawTextWithShadow(
            context, imeCompositionData.composition, (float)Math.round(values[0] + 4.0F), (float)Math.round(values[1] + 4.0F), ((Color)clientSettingModule.inputFixCompositionSetting.getValue()).getRGB(), true
         );
         float value2 = values[0] + 4.0F;
         float value3 = values[1] + 8.0F + amount;

         for (String text2 : imeCompositionData.candidates) {
            TextDrawUtil.drawTextWithShadow(context, text2, (float)Math.round(value2), (float)Math.round(value3), ((Color)clientSettingModule.inputFixTextSetting.getValue()).getRGB(), true);
            value2 += (float)TextDrawUtil.getWidth(text2 + "  ");
         }
      }
   }

   private static void renderVertical(DrawContext context, ClientSettingModule clientSettingModule, ImeCompositionData imeCompositionData) {
      float amount = 9.0F;
      float value = (float)TextDrawUtil.getWidth(imeCompositionData.composition);

      for (String text : imeCompositionData.candidates) {
         value = Math.max(value, (float)TextDrawUtil.getWidth(text));
      }

      float value2 = value + 8.0F;
      float size = amount + (float)imeCompositionData.candidates.size() * 11.0F + 8.0F;
      float[] values = anchor(clientSettingModule, value2, size);
      drawBackground(context, clientSettingModule, values[0], values[1], value2, size);
      TextDrawUtil.drawTextWithShadow(
         context, imeCompositionData.composition, (float)Math.round(values[0] + 4.0F), (float)Math.round(values[1] + 4.0F), ((Color)clientSettingModule.inputFixCompositionSetting.getValue()).getRGB(), true
      );
      float value3 = values[1] + 4.0F + amount + 2.0F;

      for (String text2 : imeCompositionData.candidates) {
         TextDrawUtil.drawTextWithShadow(context, text2, (float)Math.round(values[0] + 4.0F), (float)Math.round(value3), ((Color)clientSettingModule.inputFixTextSetting.getValue()).getRGB(), true);
         value3 += 11.0F;
      }
   }

   private static float[] anchor(ClientSettingModule clientSettingModule, float value, float value2) {
      float value3 = (float)Globals.mc.getWindow().getScaledWidth();
      float value4 = (float)Globals.mc.getWindow().getScaledHeight();
      float value5;
      float value6;
      if ((Boolean)clientSettingModule.inputFixAutoPosSetting.getValue()) {
         value5 = (value3 - value) / 2.0F;
         value6 = value4 - value2 - 16.0F;
      } else {
         value5 = (Float)clientSettingModule.inputFixXSetting.getValue();
         value6 = (Float)clientSettingModule.inputFixYSetting.getValue();
      }

      value5 = clamp(value5, 2.0F, value3 - value - 2.0F);
      value6 = clamp(value6, 2.0F, value4 - value2 - 2.0F);
      return new float[]{value5, value6};
   }

   private static float clamp(float value, float value2, float value3) {
      return value3 < value2 ? value2 : Math.max(value2, Math.min(value3, value));
   }

   private static void drawBackground(DrawContext context, ClientSettingModule clientSettingModule, float value, float value2, float value3, float value4) {
      RoundedRectRenderer.drawRoundedRect(context, value, value2, value3, value4, (Float)clientSettingModule.inputFixRadiusSetting.getValue(), ((Color)clientSettingModule.inputFixBackgroundSetting.getValue()).getRGB());
   }

   private static boolean isTypingScreen(Screen screen) {
      if (screen == null) {
         return false;
      } else {
         return screen.getFocused() instanceof TextFieldWidget
            ? true
            : screen instanceof ChatScreen
               || screen instanceof AbstractSignEditScreen
               || screen instanceof AnvilScreen
               || screen instanceof BookEditScreen
               || screen instanceof AbstractCommandBlockScreen
               || screen instanceof JigsawBlockScreen
               || screen instanceof StructureBlockScreen;
      }
   }
}
