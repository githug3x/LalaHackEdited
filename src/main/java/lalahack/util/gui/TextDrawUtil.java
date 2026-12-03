package lalahack.util.gui;

import net.minecraft.text.StyleSpriteSource.Font;
import net.minecraft.text.Text;
import net.minecraft.text.Style;
import net.minecraft.util.Identifier;
import net.minecraft.client.gui.DrawContext;
import lalahack.api.runtime.Globals;
import lalahack.mod.gui.text.CustomFontRenderer;
public final class TextDrawUtil {
   private static final Style constantValue = Style.EMPTY.withFont(new net.minecraft.text.StyleSpriteSource.Font(Identifier.of("lalahack", "misans")));

   private TextDrawUtil() {
   }

   public static Text toLiteralText(String text) {
      return Text.literal(text == null ? "" : text).setStyle(constantValue);
   }

   public static int getWidth(String text) {
      return Globals.mc.textRenderer.getWidth(toLiteralText(text));
   }

   public static int getFontHeight() {
      return 9;
   }

   public static void drawTextWithShadow(DrawContext context, String text, float value, float value2, int index, boolean flag) {
      context.drawText(Globals.mc.textRenderer, toLiteralText(text), Math.round(value), Math.round(value2), index, flag);
   }

   public static void drawCenteredString(DrawContext context, String text, float value, float value2, int index, boolean flag) {
      drawTextWithShadow(context, text, value - (float)getWidth(text) / 2.0F, value2, index, flag);
   }

   public static String trimToWidth(String text, int index) {
      if (text != null && !text.isEmpty()) {
         if (getWidth(text) <= index) {
            return text;
         } else {
            int index2 = getWidth("...");
            if (index <= index2) {
               return "";
            } else {
               int index3 = index - index2;
               int count = 0;
               int count2 = 0;

               while (count < text.length()) {
                  int index4 = text.codePointAt(count);
                  int index5 = Character.charCount(index4);
                  int index6 = getWidth(text.substring(count, count + index5));
                  if (count2 + index6 > index3) {
                     break;
                  }

                  count2 += index6;
                  count += index5;
               }

               return text.substring(0, count) + "...";
            }
         }
      } else {
         return "";
      }
   }

   public static void drawStringAtScale(DrawContext context, String text, float value, float value2, float value3, int index, boolean flag) {
      CustomFontRenderer customFontRenderer = getScaledFontRenderer(value3);
      if (customFontRenderer == null) {
         drawTextWithShadow(context, text, value, value2, index, flag);
      } else {
         customFontRenderer.drawText(context, text, Math.round(value), Math.round(value2), index, flag);
      }
   }

   public static void drawCenteredStringScaled(DrawContext context, String text, float value, float value2, float value3, int index, boolean flag) {
      drawStringAtScale(context, text, value - (float)getWidthAtScale(text, value3) / 2.0F, value2, value3, index, flag);
   }

   public static int getWidthAtScale(String text, float value) {
      CustomFontRenderer customFontRenderer = getScaledFontRenderer(value);
      return customFontRenderer == null ? getWidth(text) : customFontRenderer.getStringWidth(text);
   }

   public static int getHeightAtScale(float value) {
      CustomFontRenderer customFontRenderer = getScaledFontRenderer(value);
      return customFontRenderer == null ? getFontHeight() : customFontRenderer.round();
   }

   public static CustomFontRenderer getScaledFontRenderer(float value) {
      return lalahack.LaLaHack.fontManager == null ? null : lalahack.LaLaHack.fontManager.getMiSansRenderer(value);
   }

   public static CustomFontRenderer getWidthFontRenderer(float value) {
      return lalahack.LaLaHack.fontManager == null ? null : lalahack.LaLaHack.fontManager.getIconRenderer(value);
   }

   public static int getStringWidthAtScale(String text, float value) {
      CustomFontRenderer customFontRenderer = getWidthFontRenderer(value);
      return customFontRenderer == null ? 0 : customFontRenderer.getStringWidth(text);
   }

   public static void drawTextCentered(DrawContext context, String text, float value, float value2, float value3, int index) {
      CustomFontRenderer customFontRenderer = getWidthFontRenderer(value3);
      if (customFontRenderer != null) {
         customFontRenderer.drawText(context, text, Math.round(value - (float)customFontRenderer.getStringWidth(text) / 2.0F), Math.round(value2 - (float)customFontRenderer.round() / 2.0F), index, false);
      }
   }
}
