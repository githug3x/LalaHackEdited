package lalahack.mod.gui.clickgui;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.DrawContext;
import lalahack.mod.gui.render.RoundedBlurRenderer;
import lalahack.mod.modules.client.ClickGuiModule;
import lalahack.mod.modules.client.DescModule;
import lalahack.util.gui.FontRendererUtil;
import lalahack.util.render.effects.Render2DUtil;

public final class DescriptionTooltip {
   private static String label;
   private static boolean flagValue;

   private DescriptionTooltip() {
   }

   public static void updateState() {
      label = null;
      DescModule descModule = lalahack.LaLaHack.moduleManager == null ? null : (DescModule)lalahack.LaLaHack.moduleManager.getModule(DescModule.class);
      flagValue = descModule != null && descModule.isEnabled();
   }

   public static void setTooltipText(String text) {
      if (flagValue && text != null && !text.isBlank()) {
         label = text.strip();
      }
   }

   public static void renderTooltip(DrawContext context, int index, int index2) {
      if (flagValue && label != null && !label.isBlank()) {
         int index3 = Math.max(32, Math.min(240, context.getScaledWindowWidth() - 10));
         List<String> list = wrapText(label, index3);
         if (!list.isEmpty()) {
            int count = 0;

            for (String text : list) {
               count = Math.max(count, FontRendererUtil.getWidth(text));
            }

            int index4 = Math.max(9, FontRendererUtil.getFontHeight());
            int index5 = count + 10;
            int size = list.size() * index4 + 10;
            int index6 = index + 12;
            int index7 = index2 + 8;
            if (index6 + index5 > context.getScaledWindowWidth() - 5) {
               index6 = index - 12 - index5;
            }

            index6 = Math.max(5, Math.min(index6, context.getScaledWindowWidth() - index5 - 5));
            if (index7 + size > context.getScaledWindowHeight() - 5) {
               index7 = context.getScaledWindowHeight() - size - 5;
            }

            index7 = Math.max(5, index7);
            ClickGuiModule clickGuiModule = ClickGuiModule.getClickGuiModule();
            if (clickGuiModule != null && (Boolean)clickGuiModule.blurSetting.getValue()) {
               RoundedBlurRenderer.drawBlurredRect(
                  context,
                  (Integer)clickGuiModule.blurRadiusSetting.getValue(),
                  index6,
                  index7,
                  index5,
                  size,
                  1996488704,
                  (float)((Integer)clickGuiModule.blurStrengthSetting.getValue()).intValue() / 100.0F
               );
            } else {
               Render2DUtil.drawRect(context, (float)index6, (float)index7, (float)(index6 + index5), (float)(index7 + size), 1996488704);
            }

            for (int i = 0; i < list.size(); i++) {
               FontRendererUtil.drawText(context, (String)list.get(i), (double)(index6 + 5), (double)(index7 + 5 + i * index4), -1, false);
            }
         }
      }
   }

   private static List<String> wrapText(String list, int list2) {
      ArrayList<String> list3 = new ArrayList<>();

      for (String text2 : list.replace('\r', '\n').split("\\n", -1)) {
         if (text2.isBlank()) {
            list3.add("");
         } else {
            StringBuilder stringBuilder = new StringBuilder();

            for (String text3 : text2.trim().split("\\s+")) {
               if (stringBuilder.length() == 0) {
                  appendWrappedWord(list3, stringBuilder, text3, list2);
               } else {
                  String text = stringBuilder + " " + text3;
                  if (FontRendererUtil.getWidth(text) <= list2) {
                     stringBuilder.append(' ').append(text3);
                  } else {
                     list3.add(stringBuilder.toString());
                     stringBuilder.setLength(0);
                     appendWrappedWord(list3, stringBuilder, text3, list2);
                  }
               }
            }

            if (stringBuilder.length() > 0) {
               list3.add(stringBuilder.toString());
            }
         }
      }

      return list3;
   }

   private static void appendWrappedWord(List<String> list, StringBuilder stringBuilder, String text, int index) {
      if (FontRendererUtil.getWidth(text) <= index) {
         stringBuilder.append(text);
      } else {
         StringBuilder stringBuilder2 = new StringBuilder();
         int count = 0;

         while (count < text.length()) {
            int index2 = text.codePointAt(count);
            String text2 = new String(Character.toChars(index2));
            if (stringBuilder2.length() > 0 && FontRendererUtil.getWidth(stringBuilder2 + text2) > index) {
               list.add(stringBuilder2.toString());
               stringBuilder2.setLength(0);
            }

            stringBuilder2.append((String)text2);
            count += Character.charCount(index2);
         }

         stringBuilder.append((CharSequence)stringBuilder2);
      }
   }
}
