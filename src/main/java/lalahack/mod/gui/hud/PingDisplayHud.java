package lalahack.mod.gui.hud;

import io.github.humbleui.skija.Font;
import java.awt.Color;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.util.Window;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.network.PlayerListEntry;
import lalahack.api.events.render.Render2DEvent;
import lalahack.mod.gui.render.RoundedBlurRenderer;
import lalahack.mod.gui.render.RoundedRectRenderer;
import lalahack.mod.gui.render.SkiaGlowRenderer;
import lalahack.mod.gui.text.IconGlyphSet;
import lalahack.mod.render.geometry.RoundedRect;
import lalahack.mod.settings.enums.combat.placement.PlaceSide;
import lalahack.mod.settings.enums.network.ProtocolStyle_0608;
import lalahack.mod.settings.enums.render.ColorMode3;
import lalahack.util.gui.FontCache;
import lalahack.util.gui.FontRendererUtil;
import lalahack.util.gui.HudIconStyle;
import lalahack.util.misc.render.SkiaAvailabilityChecker;
import lalahack.util.render.cache.ColorMode;
import lalahack.util.render.effects.Render2DUtil;
import lalahack.util.types.helpers.StopwatchTimer;
import lalahack.util.types.settings.Setting;

public final class PingDisplayHud extends DraggableHudElement {
   public final Setting<ProtocolStyle_0608> modeSetting = this.addEnum("Mode", ProtocolStyle_0608.MODERN);
   public final Setting<ColorMode3> colorMode;
   public final Setting<Color> pingColor;
   public final Setting<Color> secondColor;
   public final Setting<Double> rainbowSpeed;
   public final Setting<Double> pulseSpeed;
   public final Setting<Double> doubleSpeed;
   public final Setting<Boolean> textAnimation;
   public final Setting<Double> animSpeed;
   public final Setting<HudIconStyle> icon;
   public final Setting<PlaceSide> iconPosition;
   public final Setting<Boolean> showBackground;
   public final Setting<Color> backgroundColor;
   public final Setting<Double> leftRadius;
   public final Setting<Double> rightRadius;
   public final Setting<Boolean> blurEnabled;
   public final Setting<Integer> blurRadius;
   public final Setting<Boolean> bloomEnabled;
   public final Setting<Color> bloomColor;
   public final Setting<Integer> bloomRadius;
   public final Setting<Boolean> glowEnabled;
   public final Setting<Double> glowRadius;
   public final Setting<Boolean> showVersion;
   public final Setting<Boolean> showFPS;
   public final Setting<Boolean> showPing;
   public final Setting<Double> modern2Radius;
   private long timeValue;
   private String label;
   private String pingText;
   private final StopwatchTimer stopwatch;
   private int countValue;
   private boolean flagValue;
   private long nextPingRefreshTime;
   private final Set setValue;

   public PingDisplayHud() {
      super("Watermark", "Displays client watermark.", 100.0F, 10.0F);
      this.colorMode = this.addEnum("ColorMode", ColorMode3.NORMAL);
      this.pingColor = this.addColor("Color", new Color(116, 222, 222, 255));
      this.secondColor = this.addColor("SecondColor", new Color(136, 65, 219, 255));
      this.rainbowSpeed = this.addNumber("RainbowSpeed", 2.6, 0.1, 10.0, 0.1);
      this.pulseSpeed = this.addNumber("FadeSpeed", 1.0, 0.1, 10.0, 0.1);
      this.doubleSpeed = this.addNumber("DoubleSpeed", 0.7000000000000001, 0.1, 10.0, 0.1);
      this.textAnimation = this.addBoolean("Animation", true);
      this.animSpeed = this.addNumber("AnimSpeed", 200.0, 50.0, 800.0, 10.0);
      this.icon = this.addEnum("Icon", HudIconStyle.BOLT);
      this.iconPosition = this.addEnum("IconPosition", PlaceSide.OUTSIDE);
      this.showBackground = this.addBoolean("Background", true);
      this.backgroundColor = this.addColor("BgColor", new Color(12, 8, 8, 91));
      this.leftRadius = this.addNumber("LeftRadius", 5.0, 0.0, 20.0, 0.5);
      this.rightRadius = this.addNumber("RightRadius", 5.0, 0.0, 20.0, 0.5);
      this.blurEnabled = this.addBoolean("Blur", true);
      this.blurRadius = this.addNumber("BlurRadius", 8, 1, 20);
      this.bloomEnabled = this.addBoolean("Bloom", true);
      this.bloomColor = this.addColor("BloomColor", new Color(9, 11, 12, 110));
      this.bloomRadius = this.addNumber("BloomRadius", 10, 2, 24);
      this.glowEnabled = this.addBoolean("Glow", true);
      this.glowRadius = this.addNumber("GlowRadius", 3.0, 1.0, 12.0, 0.5);
      this.showVersion = this.addBoolean("ShowVersion", true);
      this.showFPS = this.addBoolean("ShowFPS", true);
      this.showPing = this.addBoolean("ShowPing", true);
      this.modern2Radius = this.addNumber("Modern2Radius", 2.0, 0.0, 12.0, 0.5);
      this.label = "0";
      this.pingText = "--";
      this.stopwatch = new StopwatchTimer();
      this.countValue = 1;
      this.flagValue = false;
      this.nextPingRefreshTime = 0L;
      this.setValue = ConcurrentHashMap.newKeySet();
      this.secondColor.setVisibility(this::secondColorVisibility);
      this.rainbowSpeed.setVisibility(this::rainbowSpeedVisibility);
      this.pulseSpeed.setVisibility(this::pulseSpeedVisibility);
      this.doubleSpeed.setVisibility(this::doubleSpeedVisibility);
      this.animSpeed.setVisibility(this::animSpeedVisibility);
      this.icon.setVisibility(this::iconVisibility);
      this.iconPosition.setVisibility(this::iconPositionVisibility);
      this.showBackground.setVisibility(this::showBackgroundVisibility);
      this.backgroundColor.setVisibility(this::backgroundColorVisibility);
      this.leftRadius.setVisibility(this::leftRadiusVisibility);
      this.rightRadius.setVisibility(this::rightRadiusVisibility);
      this.blurEnabled.setVisibility(this::blurVisibility);
      this.blurRadius.setVisibility(this::blurRadiusVisibility);
      this.bloomEnabled.setVisibility(this::bloomVisibility);
      this.bloomColor.setVisibility(this::bloomColorVisibility);
      this.bloomRadius.setVisibility(this::bloomRadiusVisibility);
      this.glowEnabled.setVisibility(this::glowVisibility);
      this.glowRadius.setVisibility(this::glowRadiusVisibility);
      this.showVersion.setVisibility(this::showVersionVisibility);
      this.showFPS.setVisibility(this::showFpsVisibility);
      this.showPing.setVisibility(this::showPingVisibility);
      this.modern2Radius.setVisibility(this::modernRadiusVisibility);
   }

   @Override
   protected void render(Render2DEvent event) {
      super.render(event);
      if (!isNotInGame()) {
         if (this.modeSetting.getValue() == ProtocolStyle_0608.MODERN2) {
            this.onRender2DEvent(event);
         } else if (this.modeSetting.getValue() != ProtocolStyle_0608.MODERN || !SkiaAvailabilityChecker.isAvailable() || !this.prepareTextRenderer(event)) {
            this.renderSimpleHud(event);
         }
      }
   }

   public void onRender2DEvent(Render2DEvent event) {
      this.updateStats();
      String text = "lalahack.LaLaHack" != null && !"lalahack.LaLaHack".isEmpty() ? "lalahack.LaLaHack" : "lalahack.LaLaHack";
      String text2 = this.getAnimatedTitle();
      String text3 = "v1.0.4";
      float amount = 6.0F;
      float amount2 = 8.0F;
      float value = (float)FontRendererUtil.getFontHeight();
      float value2 = value + 8.0F;
      float value3 = (float)FontRendererUtil.getWidth(text);
      float value4 = this.showVersion.getValue() ? 5.0F + (float)FontRendererUtil.getWidth(text3) : 0.0F;
      float amount3 = 0.0F;

      for (int i = 0; i <= 9; i++) {
         amount3 = Math.max(amount3, (float)FontRendererUtil.getWidth(Integer.toString(i)));
      }

      float value5 = Math.max(amount3 * 4.0F, (float)FontRendererUtil.getWidth(this.label));
      float value6 = Math.max(amount3 * 4.0F, (float)FontRendererUtil.getWidth(this.pingText));
      float value7 = this.showFPS.getValue() ? value5 + 3.0F + (float)FontRendererUtil.getWidth("fps") : 0.0F;
      float value8 = this.showPing.getValue() ? value6 + 3.0F + (float)FontRendererUtil.getWidth("ms") : 0.0F;
      boolean flag = (Boolean)this.showFPS.getValue() || (Boolean)this.showPing.getValue();
      float value9 = value7 + value8 + (this.showFPS.getValue() && this.showPing.getValue() ? amount2 : 0.0F);
      float value10 = 12.0F + value3 + value4 + (flag ? 17.0F + value9 : 0.0F);
      this.setAmount3(value10);
      this.setAmount4(value2);
      float value11 = (float)Math.round(this.getResolvedX());
      float value12 = (float)Math.round(this.getResolvedY());
      DrawContext context = event.getContext();
      if ((Boolean)this.showBackground.getValue()) {
         float value13 = Math.min(((Double)this.modern2Radius.getValue()).floatValue(), Math.min(value10, value2) * 0.5F);
         if ((Boolean)this.blurEnabled.getValue()) {
            RoundedBlurRenderer.drawRoundedBlurRect(
               context, (Integer)this.blurRadius.getValue(), value11, value12, value10, value2, value13, ((Color)this.backgroundColor.getValue()).getRGB()
            );
         } else {
            RoundedRectRenderer.drawRoundedRect(context, value11, value12, value10, value2, value13, ((Color)this.backgroundColor.getValue()).getRGB());
         }
      }

      float value14 = value12 + 4.0F;
      float value15 = value11 + amount;
      boolean flag2 = !(Boolean)this.showBackground.getValue();
      FontRendererUtil.drawText(context, text2, (double)value15, (double)value14, this.getThemedColor(), flag2);
      value15 += value3;
      if ((Boolean)this.showVersion.getValue()) {
         FontRendererUtil.drawText(context, text3, (double)(value15 + 5.0F), (double)value14, -6445650, flag2);
         value15 += value4;
      }

      if (flag) {
         value15 += amount2;
         Render2DUtil.drawRect(context, value15, value12 + 4.0F, value15 + 1.0F, value12 + value2 - 4.0F, 1090519039);
         value15 += 9.0F;
      }

      if ((Boolean)this.showFPS.getValue()) {
         this.drawInfoLine(event, this.label, "fps", value15, value14, value5, flag2);
         value15 += value7 + amount2;
      }

      if ((Boolean)this.showPing.getValue()) {
         this.drawInfoLine(event, this.pingText, "ms", value15, value14, value6, flag2);
      }
   }

   private void drawInfoLine(Render2DEvent event, String text, String text2, float value, float value2, float value3, boolean flag) {
      FontRendererUtil.drawText(event.getContext(), text, (double)(value + value3 - (float)FontRendererUtil.getWidth(text)), (double)value2, -1512465, flag);
      FontRendererUtil.drawText(event.getContext(), text2, (double)(value + value3 + 3.0F), (double)value2, -6445650, flag);
   }

   private void updateStats() {
      long now = System.nanoTime();
      if (this.timeValue == 0L || now - this.timeValue >= 250000000L) {
         this.timeValue = now;
         this.label = Integer.toString(Math.max(0, mc.getCurrentFps()));
         ClientPlayNetworkHandler clientPlayNetworkHandler = mc.getNetworkHandler();
         PlayerListEntry playerListEntry = clientPlayNetworkHandler == null ? null : clientPlayNetworkHandler.getPlayerListEntry(mc.player.getUuid());
         this.pingText = playerListEntry != null && playerListEntry.getLatency() >= 0 ? Integer.toString(playerListEntry.getLatency()) : "--";
      }
   }

   private boolean prepareTextRenderer(Render2DEvent event) {

      try {
         Window window = mc.getWindow();
         float value = (float)window.getFramebufferWidth() / (float)window.getScaledWidth();
         if (value <= 0.0F) {
            return false;
         } else {
            float value2 = 1.0F / value;
            Font font = FontCache.getFont(value);
            String text = this.icon.getValue() == HudIconStyle.NONE ? null : getIconGlyph((HudIconStyle)this.icon.getValue());
            String text2 = this.getAnimatedTitle();
            String text3 = "7ff15e20 1.0.4";
            int index = this.getThemedColor();
            int index2 = applyAlphaToColor(index, 190);
            float value3 = this.glowEnabled.getValue() ? ((Double)this.glowRadius.getValue()).floatValue() : 0.0F;
            float value4 = (float)FontRendererUtil.getFontHeight();
            float value5 = value4 * 1.7F;
            Font font2 = FontCache.getIconFont(Math.max(6, Math.round(value5 * value)));
            float value6 = (font.getMetrics().getDescent() - font.getMetrics().getAscent()) * value2;
            float value7 = (font2.getMetrics().getDescent() - font2.getMetrics().getAscent()) * value2;
            float amount = 3.0F;
            float amount2 = 4.0F;
            float amount3 = 8.0F;
            float amount4 = 2.0F;
            float value8 = font.measureTextWidth(text2) * value2;
            float value9 = font.measureTextWidth(" " + text3) * value2;
            float value10 = text == null ? 0.0F : font2.measureTextWidth(text) * value2;
            boolean flag = text != null && this.iconPosition.getValue() == PlaceSide.INSIDE;
            float value11;
            float value12;
            float value13;
            float value14;
            if (text == null) {
               value11 = this.getResolvedX();
               value12 = value11 + amount2;
               value13 = amount2 + value8 + value9 + amount3;
               value14 = value13;
            } else if (flag) {
               value11 = this.getResolvedX();
               value12 = value11 + amount2 + value10 + amount;
               value13 = amount2 + value10 + amount + value8 + value9 + amount3;
               value14 = value13;
            } else {
               value11 = this.getResolvedX() + value10 + amount;
               value12 = value11 + amount2;
               value13 = amount2 + value8 + value9 + amount3;
               value14 = value10 + amount + value13;
            }

            float value15 = this.getResolvedY();
            float value16 = value5 + 4.0F;
            this.setAmount3(value14);
            this.setAmount4(value16);
            float value17 = ((Double)this.leftRadius.getValue()).floatValue();
            float value18 = ((Double)this.rightRadius.getValue()).floatValue();
            if ((Boolean)this.showBackground.getValue()) {
               int index3 = ((Color)this.backgroundColor.getValue()).getRGB();
               if ((Boolean)this.bloomEnabled.getValue()) {
                  RoundedBlurRenderer.drawBloomRects(
                     event.getContext(),
                     (Integer)this.bloomRadius.getValue(),
                     ((Color)this.bloomColor.getValue()).getRGB(),
                     List.of(new RoundedRect(value11, value15, value13, value16, value17, value18, value18, value17))
                  );
               }

               if ((Boolean)this.blurEnabled.getValue()) {
                  RoundedBlurRenderer.drawRoundedBlurPanel(
                     event.getContext(), (Integer)this.blurRadius.getValue(), value11, value15, value13, value16, value17, value18, value18, value17, index3
                  );
               } else {
                  RoundedRectRenderer.drawRoundedRectCorners(event.getContext(), value11, value15, value13, value16, value17, value18, value18, value17, index3);
               }
            }

            if (text != null) {
               float value19 = value15 + (value16 - value7) * 0.5F;
               float value20 = flag ? value11 + amount2 : this.getResolvedX();
               SkiaGlowRenderer.drawGlowText(event.getContext(), font2, text, value20, value19, index, index, value3, 1.0F, value, "icon");
            }

            float value21 = lalahack.LaLaHack.fontManager != null ? lalahack.LaLaHack.fontManager.getFontOffset() : 0.0F;
            float value22 = value15 + (value16 - value6) * 0.5F + value21;
            float value23 = value15 + (value16 - value4) * 0.5F + value21;
            if ((Boolean)this.glowEnabled.getValue()) {
               SkiaGlowRenderer.drawGlowText(event.getContext(), text2, value12, value22, index, index, value3, 1.0F, value);
            } else {
               FontRendererUtil.drawText(event.getContext(), text2, (double)value12, (double)value23, index, true);
            }

            float value24 = value12 + value8;
            if ((Boolean)this.glowEnabled.getValue()) {
               SkiaGlowRenderer.drawGlowText(event.getContext(), " " + text3, value24, value22, index2, index2, value3, 0.7F, value);
            } else {
               FontRendererUtil.drawText(event.getContext(), " " + text3, (double)value24, (double)value23, index2, true);
            }

            return true;
         }
      } catch (Throwable cause) {
         if (this.setValue.add(cause.toString())) {
            lalahack.LaLaHack.LOGGER.warn("Watermark modern path failed, falling back to legacy", cause);
         }

         return false;
      }
   }

   private static String getIconGlyph(HudIconStyle style) {
      return switch (style) {
         case BOLT -> IconGlyphSet.label;
         case FLAME -> IconGlyphSet.flameGlyph;
         case FLARE -> IconGlyphSet.flareGlyph;
         case EQUALIZER -> IconGlyphSet.equalizerGlyph;
         case SPEED -> IconGlyphSet.speedGlyph;
         case STARS -> IconGlyphSet.starsGlyph;
         case SHIELD -> IconGlyphSet.shieldGlyph;
         case INFINITY -> IconGlyphSet.infinityGlyph;
         case NONE -> null;
      };
   }

   private void renderSimpleHud(Render2DEvent event) {
      String text = this.getAnimatedTitle();
      String text2 = text + "_7ff15e20 1.0.4";
      this.setAmount3((float)FontRendererUtil.getWidth(text2));
      this.setAmount4((float)FontRendererUtil.getFontHeight());
      FontRendererUtil.drawText(event.getContext(), text2, (double)this.getResolvedX(), (double)this.getResolvedY(), this.getThemedColor(), true);
   }

   private String getAnimatedTitle() {
      String text = "lalahack.LaLaHack";
      if (text == null || text.isEmpty()) {
         text = "lalahack.LaLaHack";
      }

      if ((Boolean)this.textAnimation.getValue() && text.length() > 1) {
         long now = System.currentTimeMillis();
         long time = ((Double)this.animSpeed.getValue()).longValue();
         if (this.stopwatch.hasElapsed(time) && now >= this.nextPingRefreshTime) {
            if (this.flagValue) {
               this.countValue--;
               if (this.countValue <= 1) {
                  this.countValue = 1;
                  this.flagValue = false;
                  this.nextPingRefreshTime = now + time * 3L;
               }
            } else {
               this.countValue++;
               if (this.countValue >= text.length()) {
                  this.countValue = text.length();
                  this.flagValue = true;
                  this.nextPingRefreshTime = now + time * 6L;
               }
            }

            this.stopwatch.reset();
         }

         int index = Math.max(1, Math.min(text.length(), this.countValue));
         return text.substring(0, index);
      } else {
         return text;
      }
   }

   private int getThemedColor() {
      Color first = this.pingColor.getValue();
      Color second = this.secondColor.getValue();
      return switch (this.colorMode.getValue()) {
         case NORMAL -> first.getRGB();
         case RAINBOW -> {
            float hue = (float)((System.currentTimeMillis() / 5000.0 * this.rainbowSpeed.getValue()) % 1.0);
            yield applyAlphaToColor(Color.HSBtoRGB(hue, 0.85F, 1.0F), first.getAlpha());
         }
         case FADE -> {
            float alpha = 0.25F + 0.75F * computeSinePulse(this.pulseSpeed.getValue());
            yield applyAlphaToColor(first.getRGB(), Math.round(alpha * 255.0F));
         }
         case DOUBLE -> lerpColor(first, second, computeSinePulse(this.doubleSpeed.getValue()));
      };
   }

   private static float computeSinePulse(double now) {
      double now2 = (double)System.currentTimeMillis() / 1000.0;
      return (float)((Math.sin(now2 * now * 3.141592653589793 * 2.0) + 1.0) * 0.5);
   }

   private static int lerpColor(Color color, Color color3, float value) {
      float value2 = Math.max(0.0F, Math.min(1.0F, value));
      int index = Math.round((float)color.getRed() + (float)(color3.getRed() - color.getRed()) * value2);
      int index2 = Math.round((float)color.getGreen() + (float)(color3.getGreen() - color.getGreen()) * value2);
      int index3 = Math.round((float)color.getBlue() + (float)(color3.getBlue() - color.getBlue()) * value2);
      int index4 = Math.round((float)color.getAlpha() + (float)(color3.getAlpha() - color.getAlpha()) * value2);
      return new Color(index, index2, index3, index4).getRGB();
   }

   private static int applyAlphaToColor(int index, int index2) {
      int index3 = index >>> 24;
      int index4 = Math.round((float)(index3 * Math.max(0, Math.min(255, index2))) / 255.0F);
      return index & 16777215 | index4 << 24;
   }

   private boolean modernRadiusVisibility(Double value) {
      return this.modeSetting.getValue() == ProtocolStyle_0608.MODERN2 && (Boolean)this.showBackground.getValue();
   }

   private boolean showPingVisibility(Boolean value) {
      return this.modeSetting.getValue() == ProtocolStyle_0608.MODERN2;
   }

   private boolean showFpsVisibility(Boolean value) {
      return this.modeSetting.getValue() == ProtocolStyle_0608.MODERN2;
   }

   private boolean showVersionVisibility(Boolean value) {
      return this.modeSetting.getValue() == ProtocolStyle_0608.MODERN2;
   }

   private boolean glowRadiusVisibility(Double value) {
      return this.modeSetting.getValue() == ProtocolStyle_0608.MODERN && (Boolean)this.glowEnabled.getValue();
   }

   private boolean glowVisibility(Boolean value) {
      return this.modeSetting.getValue() == ProtocolStyle_0608.MODERN;
   }

   private boolean bloomRadiusVisibility(Integer integer) {
      return this.modeSetting.getValue() == ProtocolStyle_0608.MODERN && (Boolean)this.bloomEnabled.getValue();
   }

   private boolean bloomColorVisibility(Color color) {
      return this.modeSetting.getValue() == ProtocolStyle_0608.MODERN && (Boolean)this.bloomEnabled.getValue();
   }

   private boolean bloomVisibility(Boolean value) {
      return this.modeSetting.getValue() == ProtocolStyle_0608.MODERN && (Boolean)this.showBackground.getValue();
   }

   private boolean blurRadiusVisibility(Integer integer) {
      return this.modeSetting.getValue() != ProtocolStyle_0608.LEGACY && (Boolean)this.showBackground.getValue() && (Boolean)this.blurEnabled.getValue();
   }

   private boolean blurVisibility(Boolean value) {
      return this.modeSetting.getValue() != ProtocolStyle_0608.LEGACY && (Boolean)this.showBackground.getValue();
   }

   private boolean rightRadiusVisibility(Double value) {
      return this.modeSetting.getValue() == ProtocolStyle_0608.MODERN && (Boolean)this.showBackground.getValue();
   }

   private boolean leftRadiusVisibility(Double value) {
      return this.modeSetting.getValue() == ProtocolStyle_0608.MODERN && (Boolean)this.showBackground.getValue();
   }

   private boolean backgroundColorVisibility(Color color) {
      return this.modeSetting.getValue() != ProtocolStyle_0608.LEGACY && (Boolean)this.showBackground.getValue();
   }

   private boolean showBackgroundVisibility(Boolean value) {
      return this.modeSetting.getValue() != ProtocolStyle_0608.LEGACY;
   }

   private boolean iconPositionVisibility(PlaceSide placeSide) {
      return this.modeSetting.getValue() == ProtocolStyle_0608.MODERN && this.icon.getValue() != HudIconStyle.NONE;
   }

   private boolean iconVisibility(HudIconStyle hudIconStyle) {
      return this.modeSetting.getValue() == ProtocolStyle_0608.MODERN;
   }

   private boolean animSpeedVisibility(Double value) {
      return (Boolean)this.textAnimation.getValue();
   }

   private boolean doubleSpeedVisibility(Double value) {
      return this.colorMode.getValue() == ColorMode3.DOUBLE;
   }

   private boolean pulseSpeedVisibility(Double value) {
      return this.colorMode.getValue() == ColorMode3.FADE;
   }

   private boolean rainbowSpeedVisibility(Double value) {
      return this.colorMode.getValue() == ColorMode3.RAINBOW;
   }

   private boolean secondColorVisibility(Color color) {
      return this.colorMode.getValue() == ColorMode3.DOUBLE;
   }
}
