package lalahack.util.gui;

import java.util.Optional;
import java.util.function.BiConsumer;
import net.minecraft.text.Text;
import net.minecraft.text.Style;
import net.minecraft.client.gui.DrawContext;
import lalahack.api.runtime.Globals;
import lalahack.core.client.LhFontManager;
import lalahack.util.render.graphics.ScissorStack;

public final class FontRendererUtil {
   private FontRendererUtil() {
   }

   private static boolean isCjkCodePoint(int index) {
      return index >= 11904 && index <= 40959 || index >= 44032 && index <= 55215 || index >= 63744 && index <= 64255 || index >= 65280 && index <= 65519;
   }

   private static boolean containsCjkGlyphs(String text) {
      int count = 0;

      while (count < text.length()) {
         int index = text.codePointAt(count);
         if (isCjkCodePoint(index)) {
            return true;
         }

         count += Character.charCount(index);
      }

      return false;
   }

   private static void splitByGlyphSupport(String text, BiConsumer<String, Boolean> biConsumer) {
      int count = 0;
      Boolean value = null;
      int count2 = 0;

      while (count2 < text.length()) {
         int index = text.codePointAt(count2);
         int index2 = Character.charCount(index);
         boolean flag = isCjkCodePoint(index);
         if (value == null) {
            value = flag;
         } else if (flag != value) {
            biConsumer.accept(text.substring(count, count2), value);
            count = count2;
            value = flag;
         }

         count2 += index2;
      }

      if (value != null) {
         biConsumer.accept(text.substring(count), value);
      }
   }

   private static int calcCenteredTextY(double value, LhFontManager lhFontManager) {
      return (int)value + Math.round((float)(lhFontManager.createFontRenderer().round() - 9) / 2.0F);
   }

   public static void drawText(DrawContext context, String text2, double value, double value2, int index, boolean flag) {
      LhFontManager lhFontManager = lalahack.LaLaHack.fontManager;
      if (lhFontManager == null || lhFontManager.isFontDisabled()) {
         context.drawText(Globals.mc.textRenderer, text2, (int)value, (int)value2, index, flag);
      } else if (!containsCjkGlyphs(text2)) {
         drawTextInternal(context, lhFontManager, text2, value, value2, index, flag);
      } else {
         double[] values = new double[]{value};
         splitByGlyphSupport(text2, (text, cjk) -> drawGlyphRun(context, values, value2, lhFontManager, index, flag, text, cjk));
      }
   }

   private static void drawTextInternal(DrawContext context, LhFontManager lhFontManager, String text, double value, double value2, int index, boolean flag) {
      int index2 = (int)value2 + Math.round(lhFontManager.getRawFontOffset());
      if (ScissorStack.isScissorActive()) {
         lhFontManager.createFontRenderer().drawText(context, text, (int)value, index2, index, flag);
      } else {
         lhFontManager.createFontRenderer().drawString(context, text, (int)value, index2, index, flag);
      }
   }

   public static void drawTextWithOffset(DrawContext context, String text2, double value, double value2, int index, boolean flag) {
      LhFontManager lhFontManager = lalahack.LaLaHack.fontManager;
      if (lhFontManager == null || lhFontManager.isFontDisabled()) {
         context.drawText(Globals.mc.textRenderer, text2, (int)value, (int)value2, index, flag);
      } else if (!containsCjkGlyphs(text2)) {
         lhFontManager.createFontRenderer().drawText(context, text2, (int)value, (int)value2 + Math.round(lhFontManager.getRawFontOffset()), index, flag);
      } else {
         double[] values = new double[]{value};
         splitByGlyphSupport(text2, (text, cjk) -> drawGlyphRunImmediate(context, values, value2, lhFontManager, index, flag, text, cjk));
      }
   }

   public static void drawStyledText(DrawContext context, Text text2, double value, double value2, int index, boolean flag) {
      if (text2 != null) {
         double[] values = new double[]{value};
         text2.visit((style, text) -> drawVanillaSegment(context, values, value2, index, flag, style, text), Style.EMPTY);
      }
   }

   public static int getWidth(String text2) {
      LhFontManager lhFontManager = lalahack.LaLaHack.fontManager;
      if (lhFontManager == null || lhFontManager.isFontDisabled()) {
         return Globals.mc.textRenderer.getWidth(text2);
      } else if (!containsCjkGlyphs(text2)) {
         return lhFontManager.createFontRenderer().getStringWidth(text2);
      } else {
         int[] values = new int[]{0};
         splitByGlyphSupport(text2, (text, cjk) -> accumulateWidth(values, lhFontManager, text, cjk));
         return values[0];
      }
   }

   public static int getTextWidth(Text text) {
      return text == null ? 0 : getWidth(text.getString());
   }

   public static int getFontHeight() {
      LhFontManager lhFontManager = lalahack.LaLaHack.fontManager;
      return lhFontManager != null && !lhFontManager.isFontDisabled() ? lhFontManager.createFontRenderer().round() : 9;
   }

   private static int applyStyleColor(Style style, int index) {
      return style.getColor() == null ? index : index & 0xFF000000 | style.getColor().getRgb();
   }

   private static void accumulateWidth(int[] values, LhFontManager lhFontManager, String text, Boolean value) {
      values[0] += value ? Globals.mc.textRenderer.getWidth(text) : lhFontManager.createFontRenderer().getStringWidth(text);
   }

   private static Optional drawVanillaSegment(DrawContext context, double[] values, double value, int index, boolean flag, Style style, String text) {
      if (!text.isEmpty()) {
         drawText(context, text, values[0], value, applyStyleColor(style, index), flag);
         values[0] += (double)getWidth(text);
      }

      return Optional.empty();
   }

   private static void drawGlyphRunImmediate(DrawContext context, double[] values, double value, LhFontManager lhFontManager, int index, boolean flag, String text, Boolean value2) {
      if (value2) {
         context.drawText(Globals.mc.textRenderer, text, (int)values[0], calcCenteredTextY(value, lhFontManager), index, flag);
         values[0] += (double)Globals.mc.textRenderer.getWidth(text);
      } else {
         lhFontManager.createFontRenderer().drawText(context, text, (int)values[0], (int)value + Math.round(lhFontManager.getRawFontOffset()), index, flag);
         values[0] += (double)lhFontManager.createFontRenderer().getStringWidth(text);
      }
   }

   private static void drawGlyphRun(DrawContext context, double[] values, double value, LhFontManager lhFontManager, int index, boolean flag, String text, Boolean value2) {
      if (value2) {
         context.drawText(Globals.mc.textRenderer, text, (int)values[0], calcCenteredTextY(value, lhFontManager), index, flag);
         values[0] += (double)Globals.mc.textRenderer.getWidth(text);
      } else {
         drawTextInternal(context, lhFontManager, text, values[0], value, index, flag);
         values[0] += (double)lhFontManager.createFontRenderer().getStringWidth(text);
      }
   }
}
