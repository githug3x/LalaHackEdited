package lalahack.core.client;

import java.awt.Font;
import java.io.InputStream;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.MinecraftClient;
import lalahack.mod.gui.text.CustomFontRenderer;
import lalahack.mod.modules.client.FontsModule;
import lalahack.mod.settings.enums.render.FontFamily;
import lalahack.util.render.cache.SizeMode;
public class LhFontManager {
   private final Map<String, Font> mapValue = new ConcurrentHashMap<>();
   private final Map<String, CustomFontRenderer> rendererCache = new ConcurrentHashMap<>();
   private FontFamily fontFamily;
   private int countValue;
   private CustomFontRenderer customFontRenderer;

   public void loadDefaultFonts() {
      this.mapValue.computeIfAbsent("default.ttf", this::loadFont);
      this.mapValue.computeIfAbsent("jura-light.ttf", this::loadFont);
      this.mapValue.computeIfAbsent("lexenddeca-regular.ttf", this::loadFont);
      this.mapValue.computeIfAbsent("next/mi-sans-regular.ttf", this::loadFont);
      this.mapValue.computeIfAbsent("next/google-sans-regular.ttf", this::loadFont);
      this.mapValue.computeIfAbsent("next/google-sans-medium.ttf", this::loadFont);
      this.mapValue.computeIfAbsent("next/google-sans-semibold.ttf", this::loadFont);
      this.mapValue.computeIfAbsent("next/google-sans-bold.ttf", this::loadFont);
      this.mapValue.computeIfAbsent("next/harmony.ttf", this::loadFont);
      this.mapValue.computeIfAbsent("next/lira.ttf", this::loadFont);
      this.mapValue.computeIfAbsent("next/regular.otf", this::loadFont);
      this.mapValue.computeIfAbsent("next/regular_medium.otf", this::loadFont);
      this.mapValue.computeIfAbsent("next/regular_semi.otf", this::loadFont);
      this.mapValue.computeIfAbsent("next/regular_bold.otf", this::loadFont);
      this.mapValue.computeIfAbsent("next/minecraft-regular.ttf", this::loadFont);
      this.mapValue.computeIfAbsent("next/minecraft-bold.otf", this::loadFont);
      this.mapValue.computeIfAbsent("next/minecraft-italic.otf", this::loadFont);
   }

   public Font deriveFont(String text, float value) {
      Font font = this.mapValue.computeIfAbsent(text, this::loadFont);
      return font == null ? new Font("SansSerif", 0, Math.round(value)) : font.deriveFont(value);
   }

   public CustomFontRenderer createFontRenderer() {
      FontsModule fontsModule = this.getFontsModule();
      return this.resolveFontRenderer(fontsModule, getConfiguredFontSize(fontsModule));
   }

   public CustomFontRenderer getFontRenderer() {
      FontsModule fontsModule = this.getFontsModule();
      return this.resolveFontRenderer(fontsModule, getConfiguredFontSize(fontsModule) * 4.0F);
   }

   public CustomFontRenderer getFontRendererForSize(float value) {
      return this.resolveFontRenderer(this.getFontsModule(), value);
   }

   public CustomFontRenderer getMiSansRenderer(float value) {
      int index = this.quantizeFontSize(value);
      return this.rendererCache.computeIfAbsent("misans_pinned_" + index, key -> this.createMisansRenderer(index, key));
   }

   public CustomFontRenderer getIconRenderer(float value) {
      int index = this.quantizeFontSize(value);
      return this.rendererCache.computeIfAbsent("icons_" + index, key -> this.createIconRenderer(index, key));
   }

   private CustomFontRenderer resolveFontRenderer(FontsModule fontsModule, float value) {
      FontFamily fontFamily2 = fontsModule == null ? FontFamily.MISANS : (FontFamily)fontsModule.modeSetting.getValue();
      String text = fontFamily2.getLabel();
      int index = this.quantizeFontSize(value);
      if (fontFamily2 == this.fontFamily && index == this.countValue && this.customFontRenderer != null) {
         return this.customFontRenderer;
      } else {
         String text2 = fontFamily2.name().toLowerCase() + "_" + index;
         CustomFontRenderer customFontRenderer2 = this.rendererCache.computeIfAbsent(text2, key -> this.createFamilyRenderer(text, index, fontFamily2, key));
         this.fontFamily = fontFamily2;
         this.countValue = index;
         this.customFontRenderer = customFontRenderer2;
         return customFontRenderer2;
      }
   }

   public boolean isFontDisabled() {
      FontsModule fontsModule = this.getFontsModule();
      return fontsModule == null || !fontsModule.isEnabled();
   }

   public float getFontOffset() {
      FontsModule fontsModule = this.getFontsModule();
      return fontsModule != null && fontsModule.isEnabled() ? ((Double)fontsModule.offsetSetting.getValue()).floatValue() : 0.0F;
   }

   public float getRawFontOffset() {
      FontsModule fontsModule = this.getFontsModule();
      return fontsModule == null ? 0.0F : ((Double)fontsModule.offsetSetting.getValue()).floatValue();
   }

   private FontsModule getFontsModule() {
      return lalahack.LaLaHack.moduleManager == null ? null : (FontsModule)lalahack.LaLaHack.moduleManager.getModule(FontsModule.class);
   }

   private static float getConfiguredFontSize(FontsModule fontsModule) {
      return fontsModule == null ? 9.0F : ((SizeMode)fontsModule.sizeModeSetting.getValue()).resolveSize(((Double)fontsModule.customSizeSetting.getValue()).floatValue());
   }

   private Font loadFont(String text) {

      try {
         Font font;
         try (InputStream stream = LhFontManager.class.getClassLoader().getResourceAsStream("assets/lalahack/font/" + text)) {
            if (stream == null) {
               return null;
            }

            font = Font.createFont(0, stream);
         }

         return font;
      } catch (Exception cause) {
         return null;
      }
   }

   private int quantizeFontSize(float value) {
      double value2 = (double)MinecraftClient.getInstance().getWindow().getScaleFactor();
      return Math.max(8, Math.min(96, Math.round(value * (float)Math.max(1.0, value2))));
   }

   private CustomFontRenderer createFamilyRenderer(String text, int index, FontFamily fontFamily2, String text2) {
      Font font = this.deriveFont(text, (float)index);
      Font font2 = this.deriveFont("next/mi-sans-regular.ttf", (float)index);
      return new CustomFontRenderer(font, font2, fontFamily2.name().toLowerCase(), index);
   }

   private CustomFontRenderer createIconRenderer(int index, String text) {
      Font font = this.deriveFont("next/material-symbols-rounded-fill.ttf", (float)index);
      return new CustomFontRenderer(font, font, "icons", index);
   }

   private CustomFontRenderer createMisansRenderer(int index, String text) {
      Font font = this.deriveFont(FontFamily.MISANS.getLabel(), (float)index);
      return new CustomFontRenderer(font, font, "misans_pinned", index);
   }
}
