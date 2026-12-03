package lalahack.mod.gui.hud;

import io.github.humbleui.skija.Font;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.util.Window;
import org.joml.Vector2f;
import lalahack.api.events.render.Render2DEvent;
import lalahack.mod.gui.render.RoundedBlurRenderer;
import lalahack.mod.gui.render.RoundedRectRenderer;
import lalahack.mod.gui.render.SkiaGlowRenderer;
import lalahack.mod.modules.support.Module;
import lalahack.mod.render.geometry.RoundedRect;
import lalahack.util.entity.player.FollowerMode;
import lalahack.util.gui.FontCache;
import lalahack.util.gui.FontRendererUtil;
import lalahack.util.gui.ModuleListEntry;
import lalahack.util.misc.render.SkiaAvailabilityChecker;
import lalahack.util.render.cache.ColorMode;
import lalahack.util.types.enums.AnimationMode;
import lalahack.util.types.records.ArrayListRowEntry;
import lalahack.util.types.settings.Setting;

public final class ArrayListHud extends DraggableHudElement {
   public final Setting<ColorMode> colorModeSetting = this.addEnum("ColorMode", ColorMode.ASTOLFO);
   public final Setting<Color> colorSetting = this.addColor("Color", new Color(98, 228, 228, 255));
   public final Setting<Color> secondColorSetting = this.addColor("SecondColor", new Color(116, 222, 222, 115));
   public final Setting<Double> rainbowSpeedSetting = this.addNumber("RainbowSpeed", 3.5000000000000004, 0.1, 10.0, 0.1);
   public final Setting<Double> fadeSpeedSetting = this.addNumber("FadeSpeed", 0.6, 0.1, 10.0, 0.1);
   public final Setting<Double> doubleSpeedSetting = this.addNumber("DoubleSpeed", 0.8, 0.1, 10.0, 0.1);
   public final Setting<AnimationMode> animationModeSetting = this.addEnum("AnimationMode", AnimationMode.SLIDE);
   public final Setting<Double> spacing;
   public final Setting<Boolean> rect;
   public final Setting<Double> rectWidth;
   public final Setting<Boolean> glow;
   public final Setting<Double> glowRadius;
   public final Setting<Double> glowIntensity;
   public final Setting<Boolean> glowMatchText;
   public final Setting<Color> glowColor;
   public final Setting<FollowerMode> suffixColorMode;
   public final Setting<Color> suffixColor;
   public final Setting<Boolean> background;
   public final Setting<Color> bgColor;
   public final Setting<Double> bgRadius;
   public final Setting<Boolean> blur;
   public final Setting<Integer> blurRadius;
   public final Setting<Boolean> bloom;
   public final Setting<Color> bloomColor;
   public final Setting<Integer> bloomRadius;
   private final Map<Module, ModuleListEntry> mapValue;
   private final Set<String> setValue;

   public ArrayListHud() {
      super("ArrayList", "Displays enabled modules from longest name to shortest.", 64.0F, 10.0F);
      this.spacing = this.addNumber("Spacing", 0.0, 0.0, 10.0, 0.5);
      this.rect = this.addBoolean("Rect", true);
      this.rectWidth = this.addNumber("RectWidth", 1.0, 0.5, 5.0, 0.5);
      this.glow = this.addBoolean("Glow", true);
      this.glowRadius = this.addNumber("GlowRadius", 3.0, 1.0, 16.0, 0.5);
      this.glowIntensity = this.addNumber("GlowIntensity", 0.5, 0.1, 3.0, 0.1);
      this.glowMatchText = this.addBoolean("GlowMatchText", true);
      this.glowColor = this.addColor("GlowColor", new Color(255, 255, 255, 160));
      this.suffixColorMode = this.addEnum("SuffixColorMode", FollowerMode.CUSTOM);
      this.suffixColor = this.addColor("SuffixColor", new Color(170, 170, 170, 255));
      this.background = this.addBoolean("Background", true);
      this.bgColor = this.addColor("BgColor", new Color(0, 0, 0, 97));
      this.bgRadius = this.addNumber("BgRadius", 0.0, 0.0, 12.0, 0.5);
      this.blur = this.addBoolean("Blur", true);
      this.blurRadius = this.addNumber("BlurRadius", 8, 1, 20);
      this.bloom = this.addBoolean("Bloom", true);
      this.bloomColor = this.addColor("BloomColor", new Color(10, 11, 12, 255));
      this.bloomRadius = this.addNumber("BloomRadius", 11, 2, 24);
      this.mapValue = new IdentityHashMap<>();
      this.setValue = ConcurrentHashMap.newKeySet();
      super.positionSetting.setValueSilently(new Vector2f(0.9458333F, 0.087037034F));
      this.secondColorSetting.setVisibility(this::secondColorVisibility);
      this.rainbowSpeedSetting.setVisibility(this::rainbowSpeedVisibility);
      this.fadeSpeedSetting.setVisibility(this::fadeSpeedVisibility);
      this.doubleSpeedSetting.setVisibility(this::doubleSpeedVisibility);
      this.rectWidth.setVisibility(this::rectWidthVisibility);
      this.glowRadius.setParent(this.glow);
      this.glowIntensity.setParent(this.glow);
      this.glowMatchText.setParent(this.glow);
      this.glowColor.setVisibility(this::glowColorVisibility);
      this.suffixColor.setVisibility(this::suffixColorVisibility);
      this.bgColor.setParent(this.background);
      this.bgRadius.setParent(this.background);
      this.blur.setParent(this.background);
      this.blurRadius.setParent(this.blur);
      this.bloom.setParent(this.background);
      this.bloomColor.setParent(this.bloom);
      this.bloomRadius.setParent(this.bloom);
   }

   @Override
   protected boolean isRightAligned() {
      return true;
   }

   @Override
   protected void render(Render2DEvent event) {
      List<ModuleListEntry> list = this.collectModuleEntries();
      int index = FontRendererUtil.getFontHeight();
      float value = ((Double)this.spacing.getValue()).floatValue();
      float value2 = (float)index + value;
      float value3 = this.rect.getValue() ? ((Double)this.rectWidth.getValue()).floatValue() : 0.0F;
      if (list.isEmpty() && mc.currentScreen instanceof HudEditorScreen) {
         String text = "ArrayList";
         this.setAmount3((float)(FontRendererUtil.getWidth(text) + (int)Math.ceil((double)(value3 + 2.0F))));
         this.setAmount4((float)((int)Math.ceil((double)value2)));
         super.render(event);
         FontRendererUtil.drawText(
            event.getContext(), text, (double)this.getResolvedX(), (double)this.getResolvedY(), ((Color)this.colorSetting.getValue()).getRGB(), true
         );
         if ((Boolean)this.rect.getValue()) {
            float value4 = this.getResolvedX() + (float)FontRendererUtil.getWidth(text) + 2.0F;
            event.getContext()
               .fill(
                  (int)value4, (int)this.getResolvedY(), (int)(value4 + value3), (int)(this.getResolvedY() + (float)index), ((Color)this.colorSetting.getValue()).getRGB()
               );
         }
      } else {
         boolean flag = SkiaAvailabilityChecker.isAvailable() && ((Boolean)this.glow.getValue() || (Boolean)this.background.getValue());
         if (!flag || !this.renderModuleList(event, list, index, value2, value3)) {
            this.updateListBounds(event, list, index, value2, value3);
         }
      }
   }

   private boolean renderModuleList(Render2DEvent event, List<ModuleListEntry> list, int index, float value, float value2) {

      try {
         Window window = mc.getWindow();
         float value3 = (float)window.getFramebufferWidth() / (float)window.getScaledWidth();
         if (value3 <= 0.0F) {
            return false;
         } else {
            Font font = FontCache.getFont(value3);
            float value4 = 1.0F / value3;
            float value5 = this.glow.getValue() ? ((Double)this.glowRadius.getValue()).floatValue() : 0.0F;
            float value6 = this.glow.getValue() ? ((Double)this.glowIntensity.getValue()).floatValue() : 0.0F;
            float amount = 3.0F;
            float value7 = this.rect.getValue() ? value2 + 2.0F : 0.0F;
            float value8 = lalahack.LaLaHack.fontManager != null ? lalahack.LaLaHack.fontManager.getFontOffset() : 0.0F;
            int count = 0;

            for (ModuleListEntry moduleListEntry : list) {
               count = Math.max(count, Math.round(font.measureTextWidth(moduleListEntry.label) * value4));
            }

            float value9 = this.getResolvedX();
            float value10 = this.getResolvedY();
            float value11 = (float)count + value7;
            this.setAmount3((float)Math.round(value11));
            this.setAmount4((float)Math.max(index, Math.round(value * (float)list.size())));
            super.render(event);
            float value12 = value9 + value11 - value7;
            int index2 = ((Color)this.glowColor.getValue()).getRGB();
            ArrayList<ArrayListRowEntry> list2 = new ArrayList<>(list.size());
            int count2 = -1;
            int count3 = -1;
            float value13 = value10;

            for (ModuleListEntry moduleListEntry2 : list) {
               if (moduleListEntry2.amount > 0.001F) {
                  float value14 = font.measureTextWidth(moduleListEntry2.label) * value4;
                  float value15 = value12 - value14;
                  int count4 = 255;
                  if (this.animationModeSetting.getValue() == AnimationMode.FADE) {
                     count4 = Math.round(255.0F * moduleListEntry2.amount);
                  }

                  int size = applyAlpha(this.getRowColor(list2.size()), count4);
                  list2.add(new ArrayListRowEntry(moduleListEntry2, value14, value15, count4, size));
                  if (count2 == -1) {
                     count2 = list2.size() - 1;
                  }

                  count3 = list2.size() - 1;
               }

               value13 += value;
            }

            if ((Boolean)this.background.getValue() && !list2.isEmpty()) {
               Color color = (Color)this.bgColor.getValue();
               float value16 = ((Double)this.bgRadius.getValue()).floatValue();
               value13 = value10;
               List<RoundedRect> list3 = this.bloom.getValue() ? new ArrayList<>(list2.size()) : List.of();

               for (int i = 0; i < list2.size(); i++) {
                  ArrayListRowEntry arrayListRowEntry = (ArrayListRowEntry)list2.get(i);
                  int index3 = Math.round((float)color.getAlpha() * ((float)arrayListRowEntry.getCountValue() / 255.0F));
                  int index4 = applyAlpha(color.getRGB(), index3);
                  float value17 = arrayListRowEntry.getAmount2() - amount;
                  float value18 = arrayListRowEntry.getAmount() + value7 + amount + (this.rect.getValue() ? 0.0F : 2.0F);
                  float value19 = i == count2 ? value16 : 0.0F;
                  float value20 = i == count3 ? value16 : 0.0F;
                  if ((Boolean)this.blur.getValue()) {
                     RoundedBlurRenderer.drawRoundedBlurPanel(
                        event.getContext(), (Integer)this.blurRadius.getValue(), value17, value13, value18, value, value16, value19, value20, value16, index4
                     );
                  } else {
                     RoundedRectRenderer.drawRoundedRectCorners(event.getContext(), value17, value13, value18, value, value16, value19, value20, value16, index4);
                  }

                  if (list3 instanceof ArrayList) {
                     list3.add(new RoundedRect(value17, value13, value18, value, value16, value19, value20, value16));
                  }

                  value13 += value;
               }

               if (!list3.isEmpty()) {
                  RoundedBlurRenderer.drawBloomRects(
                     event.getContext(), (Integer)this.bloomRadius.getValue(), ((Color)this.bloomColor.getValue()).getRGB(), (List)list3
                  );
               }
            }

            value13 = value10;

            for (int j = 0; j < list2.size(); j++) {
               ArrayListRowEntry arrayListRowEntry2 = (ArrayListRowEntry)list2.get(j);
               float value21 = arrayListRowEntry2.getAmount2();
               if (this.animationModeSetting.getValue() == AnimationMode.SLIDE) {
                  value21 += arrayListRowEntry2.getAmount() * (1.0F - arrayListRowEntry2.getModuleListEntry().amount);
               }

               int index5 = arrayListRowEntry2.getCountValue2();
               if ((Boolean)this.rect.getValue()) {
                  int index6 = this.glowMatchText.getValue() ? index5 : applyAlpha(index2, arrayListRowEntry2.getCountValue());
                  SkiaGlowRenderer.drawGlowBar(event.getContext(), value12 + 2.0F, value13, value2, (float)index, value2 * 0.5F, index5, index6, value5, value6, value3);
               }

               if ((Boolean)this.glow.getValue()) {
                  int index7 = this.glowMatchText.getValue() ? index5 : applyAlpha(index2, arrayListRowEntry2.getCountValue());
                  int index8 = this.suffixColorMode.getValue() == FollowerMode.CUSTOM
                     ? applyAlpha(((Color)this.suffixColor.getValue()).getRGB(), arrayListRowEntry2.getCountValue())
                     : index5;
                  int index9 = this.glowMatchText.getValue() ? index8 : applyAlpha(index2, arrayListRowEntry2.getCountValue());
                  float value22 = SkiaGlowRenderer.calcCenteredBaseline(font, value3, value13, (float)index, value8);
                  SkiaGlowRenderer.drawGlowText(event.getContext(), arrayListRowEntry2.getModuleListEntry().moduleName, value21, value22, index5, index7, value5, value6, value3);
                  if (arrayListRowEntry2.getModuleListEntry().infoSuffix != null) {
                     float value23 = value21 + font.measureTextWidth(arrayListRowEntry2.getModuleListEntry().moduleName) * value4;
                     SkiaGlowRenderer.drawGlowText(event.getContext(), arrayListRowEntry2.getModuleListEntry().infoSuffix, value23, value22, index8, index9, value5, value6, value3);
                  }
               } else {
                  int index10 = this.suffixColorMode.getValue() == FollowerMode.CUSTOM
                     ? applyAlpha(((Color)this.suffixColor.getValue()).getRGB(), arrayListRowEntry2.getCountValue())
                     : index5;
                  FontRendererUtil.drawText(event.getContext(), arrayListRowEntry2.getModuleListEntry().moduleName, (double)value21, (double)(value13 + value8), index5, true);
                  if (arrayListRowEntry2.getModuleListEntry().infoSuffix != null) {
                     float value24 = value21 + (float)FontRendererUtil.getWidth(arrayListRowEntry2.getModuleListEntry().moduleName);
                     FontRendererUtil.drawText(event.getContext(), arrayListRowEntry2.getModuleListEntry().infoSuffix, (double)value24, (double)(value13 + value8), index10, true);
                  }
               }

               value13 += value;
            }

            return true;
         }
      } catch (Throwable cause) {
         if (this.setValue.add(cause.toString())) {
            lalahack.LaLaHack.LOGGER.warn("ArrayList modern path failed, falling back to legacy rendering", cause);
         }

         return false;
      }
   }

   private void updateListBounds(Render2DEvent event, List<ModuleListEntry> entries, int fontHeight, float rowHeight, float rectWidth) {
      int maxWidth = 0;
      for (ModuleListEntry entry : entries) {
         maxWidth = Math.max(maxWidth, FontRendererUtil.getWidth(entry.label));
      }
      this.setAmount3((float)(maxWidth + (this.rect.getValue() ? (int)Math.ceil((double)(rectWidth + 2.0F)) : 0)));
      this.setAmount4((float)Math.max(fontHeight, (int)Math.ceil((double)(rowHeight * entries.size()))));
      super.render(event);
      float y = this.getResolvedY();
      float right = this.getResolvedX() + this.getAmount3() - (this.rect.getValue() ? rectWidth + 2.0F : 0.0F);
      for (int index = 0; index < entries.size(); index++) {
         ModuleListEntry entry = entries.get(index);
         int width = FontRendererUtil.getWidth(entry.label);
         float progress = entry.amount;
         float x = right - width;
         int alpha = 255;
         switch (this.animationModeSetting.getValue()) {
            case FADE -> alpha = Math.round(255.0F * progress);
            case SLIDE -> x += width * (1.0F - progress);
            case NONE -> { }
         }
         if (progress > 0.001F) {
            int color = applyAlpha(this.getRowColor(index), alpha);
            if (this.background.getValue()) {
               int backgroundAlpha = Math.round(this.bgColor.getValue().getAlpha() * ((float)alpha / 255.0F));
               int backgroundColor = applyAlpha(this.bgColor.getValue().getRGB(), backgroundAlpha);
               event.getContext().fill((int)(x - 2.0F), (int)y,
                  (int)(right + (this.rect.getValue() ? rectWidth + 2.0F : 0.0F)), (int)(y + fontHeight), backgroundColor);
            }
            FontRendererUtil.drawText(event.getContext(), entry.label, (double)x, (double)y, color, true);
            if (this.rect.getValue()) {
               float rectX = right + 2.0F;
               event.getContext().fill((int)rectX, (int)y, (int)(rectX + rectWidth), (int)(y + fontHeight), color);
            }
         }
         y += rowHeight;
      }
   }

   private List<ModuleListEntry> collectModuleEntries() {
      long now = System.currentTimeMillis();
      if (lalahack.LaLaHack.moduleManager == null) {
         return List.of();
      } else {
         for (Module module : lalahack.LaLaHack.moduleManager.getModules()) {
            if (module != this) {
               ModuleListEntry moduleListEntry = this.mapValue.computeIfAbsent(module, ModuleListEntry::new);
               moduleListEntry.updateFromModule(module);
               moduleListEntry.updateAnimation(module.isEnabled() && module.isDrawn() && !module.flagValue, (AnimationMode)this.animationModeSetting.getValue(), now);
            }
         }

         this.mapValue.entrySet().removeIf(this::isEntryStale);
         ArrayList<ModuleListEntry> list = new ArrayList<>();

         for (ModuleListEntry moduleListEntry2 : this.mapValue.values()) {
            if (moduleListEntry2.flagValue || moduleListEntry2.amount > 0.001F) {
               list.add(moduleListEntry2);
            }
         }

         list.sort(Comparator.comparingInt(ArrayListHud::moduleLabelWidth).reversed().thenComparing(ArrayListHud::moduleLabel));
         return list;
      }
   }

   private int getRowColor(int index) {
      Color first = this.colorSetting.getValue();
      Color second = this.secondColorSetting.getValue();
      return switch (this.colorModeSetting.getValue()) {
         case NORMAL -> first.getRGB();
         case RAINBOW -> {
            float hue = (float)((System.currentTimeMillis() / 5000.0 * this.rainbowSpeedSetting.getValue() + index * 0.075) % 1.0);
            yield applyAlpha(Color.HSBtoRGB(hue, 0.85F, 1.0F), first.getAlpha());
         }
         case ASTOLFO -> {
            double period = Math.max(0.1, this.rainbowSpeedSetting.getValue()) * 1000.0;
            float hue = (float)((double)((System.currentTimeMillis() + (long)index * 130L) % (long)(int)period) / period);
            if (hue > 0.5F) {
               hue = 1.0F - hue;
            }
            hue += 0.5F;
            yield applyAlpha(Color.HSBtoRGB(hue, 0.65F, 1.0F), first.getAlpha());
         }
         case FADE -> {
            float wave = calcWave(this.fadeSpeedSetting.getValue(), 0.0F);
            float alpha = 0.25F + 0.75F * wave;
            yield applyAlpha(first.getRGB(), Math.round(alpha * 255.0F));
         }
         case DOUBLE -> lerpColor(first, second, calcWave(this.doubleSpeedSetting.getValue(), (float)index * 0.16F));
      };
   }

   private static float calcWave(double now, float now2) {
      double now3 = (double)System.currentTimeMillis() / 1000.0;
      return (float)((Math.sin((now3 * now + (double)now2) * 3.141592653589793 * 2.0) + 1.0) * 0.5);
   }

   private static int lerpColor(Color color, Color color2, float value) {
      float value2 = Math.max(0.0F, Math.min(1.0F, value));
      int index = Math.round((float)color.getRed() + (float)(color2.getRed() - color.getRed()) * value2);
      int index2 = Math.round((float)color.getGreen() + (float)(color2.getGreen() - color.getGreen()) * value2);
      int index3 = Math.round((float)color.getBlue() + (float)(color2.getBlue() - color.getBlue()) * value2);
      int index4 = Math.round((float)color.getAlpha() + (float)(color2.getAlpha() - color.getAlpha()) * value2);
      return new Color(index, index2, index3, index4).getRGB();
   }

   private static int applyAlpha(int index, int index2) {
      int index3 = index >>> 24;
      int index4 = Math.round((float)(index3 * Math.max(0, Math.min(255, index2))) / 255.0F);
      return index & 16777215 | index4 << 24;
   }

   private static String moduleLabel(ModuleListEntry moduleListEntry) {
      return moduleListEntry.label;
   }

   private static int moduleLabelWidth(ModuleListEntry moduleListEntry) {
      return FontRendererUtil.getWidth(moduleListEntry.label);
   }

   private boolean isEntryStale(Entry<Module, ModuleListEntry> entry) {
      return entry.getKey() == this
         || !lalahack.LaLaHack.moduleManager.getModules().contains(entry.getKey())
         || !((ModuleListEntry)entry.getValue()).flagValue && ((ModuleListEntry)entry.getValue()).amount <= 0.001F;
   }

   private boolean suffixColorVisibility(Color color) {
      return this.suffixColorMode.getValue() == FollowerMode.CUSTOM;
   }

   private boolean glowColorVisibility(Color color) {
      return (Boolean)this.glow.getValue() && !(Boolean)this.glowMatchText.getValue();
   }

   private boolean rectWidthVisibility(Double value) {
      return (Boolean)this.rect.getValue();
   }

   private boolean doubleSpeedVisibility(Double value) {
      return this.colorModeSetting.getValue() == ColorMode.DOUBLE;
   }

   private boolean fadeSpeedVisibility(Double value) {
      return this.colorModeSetting.getValue() == ColorMode.FADE;
   }

   private boolean rainbowSpeedVisibility(Double value) {
      return this.colorModeSetting.getValue() == ColorMode.RAINBOW || this.colorModeSetting.getValue() == ColorMode.ASTOLFO;
   }

   private boolean secondColorVisibility(Color color) {
      return this.colorModeSetting.getValue() == ColorMode.DOUBLE;
   }
}
