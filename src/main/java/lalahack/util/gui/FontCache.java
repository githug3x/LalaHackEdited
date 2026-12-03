package lalahack.util.gui;

import io.github.humbleui.skija.Data;
import io.github.humbleui.skija.Font;
import io.github.humbleui.skija.FontEdging;
import io.github.humbleui.skija.FontStyle;
import io.github.humbleui.skija.Typeface;
import java.io.InputStream;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import lalahack.mod.modules.client.FontsModule;
import lalahack.mod.settings.enums.render.FontFamily;
import lalahack.util.render.cache.SizeMode;

public final class FontCache {
   private static final Map<String, Typeface> mapValue = new ConcurrentHashMap<>();
   private static final Map<String, Font> sizedFontCache = new ConcurrentHashMap<>();

   private FontCache() {
   }

   public static Font getFont(float value) {
      String text = getFontFamilyLabel();
      int index = Math.max(6, Math.round(getConfiguredFontSize() * value));
      return sizedFontCache.computeIfAbsent(text + "@" + index, key -> createSizedFont(text, index, key));
   }

   public static Font getIconFont(int index) {
      int index2 = Math.max(6, index);
      return sizedFontCache.computeIfAbsent("icon@" + index2, key -> createIconFont(index2, key));
   }

   public static Typeface getDefaultTypeface() {
      return getTypeface(getFontFamilyLabel());
   }

   public static Typeface getTypeface(String text) {
      Typeface typeface = mapValue.computeIfAbsent(text, FontCache::loadTypeface);
      if (typeface != null) {
         return typeface;
      } else {
         typeface = mapValue.computeIfAbsent("<system>", FontCache::loadSystemTypeface);
         return typeface != null ? typeface : mapValue.values().stream().filter(Objects::nonNull).findFirst().orElseThrow(FontCache::missingTypefaceError);
      }
   }

   private static Font createFont(String text, int index) {
      Font font = new Font(getTypeface(text), (float)index);
      font.setSubpixel(true);
      font.setEdging(FontEdging.ANTI_ALIAS);
      return font;
   }

   public static String getFontFamilyLabel() {
      FontsModule fontsModule = getFontsModule();
      return fontsModule == null ? FontFamily.MISANS.getLabel() : ((FontFamily)fontsModule.modeSetting.getValue()).getLabel();
   }

   private static float getConfiguredFontSize() {
      FontsModule fontsModule = getFontsModule();
      return fontsModule == null ? 9.0F : ((SizeMode)fontsModule.sizeModeSetting.getValue()).resolveSize(((Double)fontsModule.customSizeSetting.getValue()).floatValue());
   }

   private static FontsModule getFontsModule() {
      return lalahack.LaLaHack.moduleManager == null ? null : (FontsModule)lalahack.LaLaHack.moduleManager.getModule(FontsModule.class);
   }

   private static Typeface loadTypeface(String text) {
      try {
         Typeface typeface;
         try (InputStream stream = FontCache.class.getClassLoader().getResourceAsStream("assets/lalahack/font/" + text)) {
            if (stream == null) {
               return null;
            }

            typeface = Typeface.makeFromData(Data.makeFromBytes(stream.readAllBytes()));
         }

         return typeface;
      } catch (Exception cause) {
         return null;
      }
   }

   private static IllegalStateException missingTypefaceError() {
      return new IllegalStateException("No Skia typeface available; assets/lalahack/font is broken");
   }

   private static Typeface loadSystemTypeface(String text) {
      return Typeface.makeFromName("Segoe UI", FontStyle.NORMAL);
   }

   private static Font createIconFont(int index, String text) {
      return createFont("next/material-symbols-rounded-fill.ttf", index);
   }

   private static Font createSizedFont(String text, int index, String text2) {
      return createFont(text, index);
   }
}
