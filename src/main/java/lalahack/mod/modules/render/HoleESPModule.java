package lalahack.mod.modules.render;

import java.awt.Color;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import net.minecraft.util.math.Box;
import net.minecraft.client.world.ClientWorld;
import lalahack.api.events.render.Render3DEvent;
import lalahack.mod.gui.render.HoleEspRenderer;
import lalahack.mod.modules.support.Module;
import lalahack.mod.settings.enums.combat.placement.HoleKind;
import lalahack.mod.settings.enums.combat.placement.HoleRenderSettings;
import lalahack.mod.settings.enums.player.BypassBrand;
import lalahack.mod.settings.enums.ui.Category;
import lalahack.util.entity.world.HoleInfo;
import lalahack.util.entity.world.HoleRenderEntry;
import lalahack.util.entity.world.HoleRenderStyle;
import lalahack.util.render.effects.BoxRenderData;
import lalahack.util.render.effects.BoxRenderUtil;
import lalahack.util.types.settings.Setting;
public class HoleESPModule extends Module {
   public final Setting<BypassBrand> renderModeSetting = this.addEnum("RenderMode", BypassBrand.Phobos);
   public final Setting<HoleRenderStyle> trollStyleSetting = this.addEnum("TrollStyle", HoleRenderStyle.Glow);
   public final Setting<Boolean> filledSetting = this.addBoolean("Filled", true);
   public final Setting<Boolean> outlineSetting = this.addBoolean("Outline", true);
   public final Setting<Boolean> flatOutlineSetting = this.addBoolean("FlatOutline", true);
   public final Setting<Double> rangeSetting = this.addNumber("Range", 12.3, 1.0, 100.0);
   public final Setting<Integer> limitSetting = this.addNumber("Limit", 31, 0, 300);
   public final Setting<Float> glowAlphaSetting = this.addNumber("GlowAlpha", 1.2F, 0.1F, 8.0F, 0.05F);
   public final Setting<Boolean> safeSetting = this.addBoolean("Safe", true);
   public final Setting<Color> safeBoxSetting = this.addColor("SafeBox", 85, 150, 85, 75);
   public final Setting<Color> safeLineSetting = this.addColor("SafeLine", 0, 255, 0, 255);
   public final Setting<Float> safeWidthSetting = this.addNumber("SafeWidth", 1.0F, 0.0F, 3.0F);
   public final Setting<Float> safeHeightSetting = this.addNumber("SafeHeight", 0.8F, 0.0F, 2.0F);
   public final Setting<Boolean> safeGlowSetting = this.addBoolean("SafeGlow", true);
   public final Setting<Color> safeGlowColorSetting = this.addColor("SafeGlowColor", 0, 255, 0, 30);
   public final Setting<Boolean> unsafeSetting = this.addBoolean("Unsafe", false);
   public final Setting<Color> unsafeBoxSetting = this.addColor("UnsafeBox", 108, 43, 43, 50);
   public final Setting<Color> unsafeLineSetting = this.addColor("UnsafeLine", 255, 0, 0, 255);
   public final Setting<Float> unsafeWidthSetting = this.addNumber("UnsafeWidth", 1.0F, 0.0F, 3.0F);
   public final Setting<Float> unsafeHeightSetting = this.addNumber("UnsafeHeight", 1.0F, 0.0F, 2.0F);
   public final Setting<Boolean> unsafeGlowSetting = this.addBoolean("UnsafeGlow", true);
   public final Setting<Color> unsafeGlowColorSetting = this.addColor("UnsafeGlowColor", 255, 0, 0, 30);
   public final Setting<Boolean> longSetting = this.addBoolean("Long", false);
   public final Setting<Color> longBoxSetting = this.addColor("LongBox", 255, 0, 255, 50);
   public final Setting<Color> longLineSetting = this.addColor("LongLine", 255, 0, 255, 255);
   public final Setting<Float> longWidthSetting = this.addNumber("LongWidth", 1.0F, 0.0F, 3.0F);
   public final Setting<Float> longHeightSetting = this.addNumber("LongHeight", 1.0F, 0.0F, 2.0F);
   public final Setting<Boolean> longGlowSetting = this.addBoolean("LongGlow", true);
   public final Setting<Color> longGlowColorSetting = this.addColor("LongGlowColor", 255, 0, 255, 30);
   public final Setting<Boolean> wideSetting = this.addBoolean("Wide", false);
   public final Setting<Color> wideBoxSetting = this.addColor("WideBox", 0, 255, 255, 50);
   public final Setting<Color> wideLineSetting = this.addColor("WideLine", 0, 255, 255, 255);
   public final Setting<Float> wideWidthSetting = this.addNumber("WideWidth", 1.0F, 0.0F, 3.0F);
   public final Setting<Float> wideHeightSetting = this.addNumber("WideHeight", 1.0F, 0.0F, 2.0F);
   public final Setting<Boolean> wideGlowSetting = this.addBoolean("WideGlow", true);
   public final Setting<Color> wideGlowColorSetting = this.addColor("WideGlowColor", 0, 255, 255, 30);
   public final Setting<Boolean> fadeSetting = this.addBoolean("Fade", true);
   public final Setting<Double> minRangeSetting = this.addNumber("MinRange", 5.2, 1.0, 64.0);
   public final Setting<Double> maxRangeSetting = this.addNumber("MaxRange", 8.8, 2.0, 128.0);
   private List listValue = List.of();
   private ClientWorld cachedWorld;
   private HoleRenderStyle holeRenderStyle;
   private long timeValue;
   private final List boxRenderDataList = new ArrayList();

   public HoleESPModule() {
      super("HoleESP", "Shows safe and unsafe holes", Category.RENDER);
      this.trollStyleSetting.setVisibility(this::trollStyleVisibility);
      this.filledSetting.setVisibility(this::filledVisibility);
      this.outlineSetting.setVisibility(this::outlineVisibility);
      this.flatOutlineSetting.setVisibility(this::flatOutlineVisibility);
      this.glowAlphaSetting.setVisibility(this::glowAlphaVisibility);
      this.safeBoxSetting.setParent(this.safeSetting);
      this.safeLineSetting.setParent(this.safeSetting);
      this.safeWidthSetting.setParent(this.safeSetting);
      this.safeHeightSetting.setParent(this.safeSetting);
      this.safeGlowSetting.setParent(this.safeSetting);
      this.safeGlowColorSetting.setParent(this.safeGlowSetting);
      this.unsafeBoxSetting.setParent(this.unsafeSetting);
      this.unsafeLineSetting.setParent(this.unsafeSetting);
      this.unsafeWidthSetting.setParent(this.unsafeSetting);
      this.unsafeHeightSetting.setParent(this.unsafeSetting);
      this.unsafeGlowSetting.setParent(this.unsafeSetting);
      this.unsafeGlowColorSetting.setParent(this.unsafeGlowSetting);
      this.longBoxSetting.setParent(this.longSetting);
      this.longLineSetting.setParent(this.longSetting);
      this.longWidthSetting.setParent(this.longSetting);
      this.longHeightSetting.setParent(this.longSetting);
      this.longGlowSetting.setParent(this.longSetting);
      this.longGlowColorSetting.setParent(this.longGlowSetting);
      this.wideBoxSetting.setParent(this.wideSetting);
      this.wideLineSetting.setParent(this.wideSetting);
      this.wideWidthSetting.setParent(this.wideSetting);
      this.wideHeightSetting.setParent(this.wideSetting);
      this.wideGlowSetting.setParent(this.wideSetting);
      this.wideGlowColorSetting.setParent(this.wideGlowSetting);
      this.safeBoxSetting.setVisibility(this::safeBoxVisibility);
      this.safeLineSetting.setVisibility(this::safeLineVisibility);
      this.safeWidthSetting.setVisibility(this::safeWidthVisibility);
      this.safeHeightSetting.setVisibility(this::safeHeightVisibility);
      this.safeGlowSetting.setVisibility(this::safeGlowVisibility);
      this.safeGlowColorSetting.setVisibility(this::safeGlowColorVisibility);
      this.unsafeBoxSetting.setVisibility(this::unsafeBoxVisibility);
      this.unsafeLineSetting.setVisibility(this::unsafeLineVisibility);
      this.unsafeWidthSetting.setVisibility(this::unsafeWidthVisibility);
      this.unsafeHeightSetting.setVisibility(this::unsafeHeightVisibility);
      this.unsafeGlowSetting.setVisibility(this::unsafeGlowVisibility);
      this.unsafeGlowColorSetting.setVisibility(this::unsafeGlowColorVisibility);
      this.longBoxSetting.setVisibility(this::longBoxVisibility);
      this.longLineSetting.setVisibility(this::longLineVisibility);
      this.longWidthSetting.setVisibility(this::longWidthVisibility);
      this.longHeightSetting.setVisibility(this::longHeightVisibility);
      this.longGlowSetting.setVisibility(this::longGlowVisibility);
      this.longGlowColorSetting.setVisibility(this::longGlowColorVisibility);
      this.wideBoxSetting.setVisibility(this::wideBoxVisibility);
      this.wideLineSetting.setVisibility(this::wideLineVisibility);
      this.wideWidthSetting.setVisibility(this::wideWidthVisibility);
      this.wideHeightSetting.setVisibility(this::wideHeightVisibility);
      this.wideGlowSetting.setVisibility(this::wideGlowVisibility);
      this.wideGlowColorSetting.setVisibility(this::wideGlowColorVisibility);
      this.minRangeSetting.setVisibility(this::minRangeVisibility);
      this.maxRangeSetting.setVisibility(this::maxRangeVisibility);
   }

   @Override
   public void onRender3D(Render3DEvent event) {
      if (isNotInGame()) {
         this.resetHoles();
         this.boxRenderDataList.clear();
      } else if (this.renderModeSetting.getValue() == BypassBrand.TrollHack) {
         this.boxRenderDataList.clear();
         this.renderHoles(event);
      } else {
         this.resetHoles();
         this.collectHolesForRender(event);
      }
   }

   private void collectHolesForRender(Render3DEvent event) {
      this.boxRenderDataList.clear();
      int index = (Integer)this.limitSetting.getValue();
      if (index > 0) {
         double value = (Double)this.rangeSetting.getValue() * (Double)this.rangeSetting.getValue();
         boolean flag = (Boolean)this.fadeSetting.getValue();
         double value2 = (Double)this.maxRangeSetting.getValue();
         double value3 = value2 - (Double)this.minRangeSetting.getValue();
         float value4 = (Float)this.glowAlphaSetting.getValue();
         EnumMap<HoleKind, HoleRenderSettings> enumMap = new EnumMap<>(HoleKind.class);
         int count = 0;

         for (HoleInfo holeInfo : lalahack.LaLaHack.holeManager.getListValue()) {
            if (count++ >= index) {
               break;
            }

            double value5 = mc.player
               .squaredDistanceTo(
                  (double)holeInfo.getBlockPos().getX() + 0.5,
                  (double)holeInfo.getBlockPos().getY() + 0.5,
                  (double)holeInfo.getBlockPos().getZ() + 0.5
               );
            if (!(value5 > value)) {
               HoleRenderSettings holeRenderSettings = enumMap.computeIfAbsent(holeInfo.getHoleKind(), this::getHoleRenderSettings);
               if (holeRenderSettings.flagValue) {
                  float value6 = flag ? (float)Math.max(0.0, Math.min(1.0, (value2 - Math.sqrt(value5)) / value3)) : 1.0F;
                  int index2 = applyAlpha(holeRenderSettings.color, value6);
                  int index3 = holeRenderSettings.width > 0.0F ? applyAlpha(holeRenderSettings.lineColor, value6) : 0;
                  int index4 = holeRenderSettings.glowEnabled && holeRenderSettings.amount > 0.0F ? applyAlpha(holeRenderSettings.glowColor, value6 * value4) : 0;
                  if ((index2 | index3 | index4) >>> 24 != 0) {
                     Box box = new Box(
                        (double)holeInfo.getBlockPos().getX(),
                        (double)holeInfo.getBlockPos().getY(),
                        (double)holeInfo.getBlockPos().getZ(),
                        (double)(holeInfo.getBlockPos().getX() + holeInfo.getCountValue()),
                        (double)((float)holeInfo.getBlockPos().getY() + holeRenderSettings.amount),
                        (double)(holeInfo.getBlockPos().getZ() + holeInfo.getCountValue2())
                     );
                     this.boxRenderDataList.add(new BoxRenderData(box, index2, index3, index4, holeRenderSettings.width, holeRenderSettings.glowEnabled));
                  }
               }
            }
         }

         BoxRenderUtil.renderBoxes(event.getMatrices(), mc.getEntityRenderDispatcher().camera.getCameraPos(), this.boxRenderDataList);
      }
   }

   private void renderHoles(Render3DEvent now) {
      if ((Integer)this.limitSetting.getValue() > 0 && ((Boolean)this.filledSetting.getValue() || (Boolean)this.outlineSetting.getValue())) {
         long now2 = System.nanoTime();
         HoleRenderStyle holeRenderStyle2 = (HoleRenderStyle)this.trollStyleSetting.getValue();
         if (this.cachedWorld != mc.world || this.holeRenderStyle != holeRenderStyle2 || now2 - this.timeValue >= 41000000L) {
            ArrayList list = new ArrayList();
            EnumMap enumMap = new EnumMap<>(HoleKind.class);

            for (HoleKind holeKind : HoleKind.values()) {
               enumMap.put(holeKind, this.getHoleRenderSettings(holeKind));
            }

            double value = (Double)this.rangeSetting.getValue() * (Double)this.rangeSetting.getValue();
            double value2 = Math.min((Double)this.minRangeSetting.getValue(), (Double)this.maxRangeSetting.getValue());
            double value3 = Math.max((Double)this.minRangeSetting.getValue(), (Double)this.maxRangeSetting.getValue());

            for (HoleInfo holeInfo : lalahack.LaLaHack.holeManager.getListValue()) {
               HoleRenderSettings holeRenderSettings = (HoleRenderSettings)enumMap.get(holeInfo.getHoleKind());
               if (holeRenderSettings.flagValue) {
                  double value4 = mc.player
                     .squaredDistanceTo(
                        (double)holeInfo.getBlockPos().getX() + (double)holeInfo.getCountValue() * 0.5,
                        (double)holeInfo.getBlockPos().getY() + 0.5,
                        (double)holeInfo.getBlockPos().getZ() + (double)holeInfo.getCountValue2() * 0.5
                     );
                  if (!(value4 > value)) {
                     double value5 = Math.sqrt(value4);
                     float value6 = !this.fadeSetting.getValue()
                        ? 1.0F
                        : (value3 == value2 ? (value5 < value3 ? 1.0F : 0.0F) : (float)Math.clamp((value3 - value5) / (value3 - value2), 0.0, 1.0));
                     if (!(value6 <= 0.0F)) {
                        int index = createColor(holeRenderSettings.color, value6).getRGB();
                        int index2 = createColor(holeRenderSettings.lineColor, value6).getRGB();
                        if ((Boolean)this.filledSetting.getValue() && index >>> 24 != 0
                           || (Boolean)this.outlineSetting.getValue() && index2 >>> 24 != 0 && !(holeRenderSettings.width <= 0.0F)) {
                           double value7 = (double)holeInfo.getBlockPos().getY() - (holeRenderStyle2 == HoleRenderStyle.BlockFloor ? 1.0 : 0.0);
                           double value8 = holeRenderStyle2 == HoleRenderStyle.Glow ? (double)holeRenderSettings.amount : 1.0;
                           Box box = new Box(
                              (double)holeInfo.getBlockPos().getX(),
                              value7,
                              (double)holeInfo.getBlockPos().getZ(),
                              (double)(holeInfo.getBlockPos().getX() + holeInfo.getCountValue()),
                              value7 + value8,
                              (double)(holeInfo.getBlockPos().getZ() + holeInfo.getCountValue2())
                           );
                           list.add(new HoleRenderEntry(box, index, index2, holeRenderSettings.width));
                           if (list.size() >= (Integer)this.limitSetting.getValue()) {
                              break;
                           }
                        }
                     }
                  }
               }
            }

            this.listValue = list;
            this.cachedWorld = mc.world;
            this.holeRenderStyle = holeRenderStyle2;
            this.timeValue = now2;
         }

         HoleEspRenderer.renderHoleEsp(
            now.getMatrices(),
            mc.gameRenderer.getCamera().getCameraPos(),
            this.listValue,
            holeRenderStyle2,
            (Boolean)this.filledSetting.getValue(),
            (Boolean)this.outlineSetting.getValue(),
            (Boolean)this.flatOutlineSetting.getValue()
         );
      } else {
         this.resetHoles();
      }
   }

   @Override
   public void onDisable() {
      this.resetHoles();
      this.boxRenderDataList.clear();
   }

   private void resetHoles() {
      this.listValue = List.of();
      this.cachedWorld = null;
      this.holeRenderStyle = null;
      this.timeValue = 0L;
   }

   private boolean usesGlowRenderStyle() {
      return this.renderModeSetting.getValue() == BypassBrand.Phobos || this.trollStyleSetting.getValue() == HoleRenderStyle.Glow;
   }

   private HoleRenderSettings getHoleRenderSettings(HoleKind holeKind) {
      if (holeKind == HoleKind.SAFE) {
         return new HoleRenderSettings(
            (Boolean)this.safeSetting.getValue(),
            (Color)this.safeBoxSetting.getValue(),
            (Color)this.safeLineSetting.getValue(),
            (Color)this.safeGlowColorSetting.getValue(),
            (Boolean)this.safeGlowSetting.getValue(),
            (Float)this.safeHeightSetting.getValue(),
            (Float)this.safeWidthSetting.getValue()
         );
      } else if (holeKind == HoleKind.UNSAFE) {
         return new HoleRenderSettings(
            (Boolean)this.unsafeSetting.getValue(),
            (Color)this.unsafeBoxSetting.getValue(),
            (Color)this.unsafeLineSetting.getValue(),
            (Color)this.unsafeGlowColorSetting.getValue(),
            (Boolean)this.unsafeGlowSetting.getValue(),
            (Float)this.unsafeHeightSetting.getValue(),
            (Float)this.unsafeWidthSetting.getValue()
         );
      } else {
         return holeKind != HoleKind.LONG_SAFE && holeKind != HoleKind.LONG_UNSAFE
            ? new HoleRenderSettings(
               (Boolean)this.wideSetting.getValue(),
               (Color)this.wideBoxSetting.getValue(),
               (Color)this.wideLineSetting.getValue(),
               (Color)this.wideGlowColorSetting.getValue(),
               (Boolean)this.wideGlowSetting.getValue(),
               (Float)this.wideHeightSetting.getValue(),
               (Float)this.wideWidthSetting.getValue()
            )
            : new HoleRenderSettings(
               (Boolean)this.longSetting.getValue(),
               (Color)this.longBoxSetting.getValue(),
               (Color)this.longLineSetting.getValue(),
               (Color)this.longGlowColorSetting.getValue(),
               (Boolean)this.longGlowSetting.getValue(),
               (Float)this.longHeightSetting.getValue(),
               (Float)this.longWidthSetting.getValue()
            );
      }
   }

   private static Color createColor(Color color, float value) {
      return new Color(color.getRed(), color.getGreen(), color.getBlue(), Math.max(0, Math.min(255, Math.round((float)color.getAlpha() * value))));
   }

   private static int applyAlpha(Color color, float value) {
      int index = Math.max(0, Math.min(255, Math.round((float)color.getAlpha() * value)));
      return color.getRGB() & 16777215 | index << 24;
   }

   private boolean maxRangeVisibility(Double value) {
      return (Boolean)this.fadeSetting.getValue();
   }

   private boolean minRangeVisibility(Double value) {
      return (Boolean)this.fadeSetting.getValue();
   }

   private boolean wideGlowColorVisibility(Color color) {
      return this.renderModeSetting.getValue() == BypassBrand.Phobos
         && (Boolean)this.wideSetting.getValue()
         && this.wideSetting.isAvailable()
         && (Boolean)this.wideGlowSetting.getValue();
   }

   private boolean wideGlowVisibility(Boolean value) {
      return this.renderModeSetting.getValue() == BypassBrand.Phobos && (Boolean)this.wideSetting.getValue() && this.wideSetting.isAvailable();
   }

   private boolean wideHeightVisibility(Float value) {
      return (Boolean)this.wideSetting.getValue() && this.wideSetting.isAvailable() && this.usesGlowRenderStyle();
   }

   private boolean wideWidthVisibility(Float value) {
      return (Boolean)this.wideSetting.getValue() && this.wideSetting.isAvailable();
   }

   private boolean wideLineVisibility(Color color) {
      return (Boolean)this.wideSetting.getValue() && this.wideSetting.isAvailable();
   }

   private boolean wideBoxVisibility(Color color) {
      return (Boolean)this.wideSetting.getValue() && this.wideSetting.isAvailable();
   }

   private boolean longGlowColorVisibility(Color color) {
      return this.renderModeSetting.getValue() == BypassBrand.Phobos
         && (Boolean)this.longSetting.getValue()
         && this.longSetting.isAvailable()
         && (Boolean)this.longGlowSetting.getValue();
   }

   private boolean longGlowVisibility(Boolean value) {
      return this.renderModeSetting.getValue() == BypassBrand.Phobos && (Boolean)this.longSetting.getValue() && this.longSetting.isAvailable();
   }

   private boolean longHeightVisibility(Float value) {
      return (Boolean)this.longSetting.getValue() && this.longSetting.isAvailable() && this.usesGlowRenderStyle();
   }

   private boolean longWidthVisibility(Float value) {
      return (Boolean)this.longSetting.getValue() && this.longSetting.isAvailable();
   }

   private boolean longLineVisibility(Color color) {
      return (Boolean)this.longSetting.getValue() && this.longSetting.isAvailable();
   }

   private boolean longBoxVisibility(Color color) {
      return (Boolean)this.longSetting.getValue() && this.longSetting.isAvailable();
   }

   private boolean unsafeGlowColorVisibility(Color color) {
      return this.renderModeSetting.getValue() == BypassBrand.Phobos
         && (Boolean)this.unsafeSetting.getValue()
         && this.unsafeSetting.isAvailable()
         && (Boolean)this.unsafeGlowSetting.getValue();
   }

   private boolean unsafeGlowVisibility(Boolean value) {
      return this.renderModeSetting.getValue() == BypassBrand.Phobos && (Boolean)this.unsafeSetting.getValue() && this.unsafeSetting.isAvailable();
   }

   private boolean unsafeHeightVisibility(Float value) {
      return (Boolean)this.unsafeSetting.getValue() && this.unsafeSetting.isAvailable() && this.usesGlowRenderStyle();
   }

   private boolean unsafeWidthVisibility(Float value) {
      return (Boolean)this.unsafeSetting.getValue() && this.unsafeSetting.isAvailable();
   }

   private boolean unsafeLineVisibility(Color color) {
      return (Boolean)this.unsafeSetting.getValue() && this.unsafeSetting.isAvailable();
   }

   private boolean unsafeBoxVisibility(Color color) {
      return (Boolean)this.unsafeSetting.getValue() && this.unsafeSetting.isAvailable();
   }

   private boolean safeGlowColorVisibility(Color color) {
      return this.renderModeSetting.getValue() == BypassBrand.Phobos
         && (Boolean)this.safeSetting.getValue()
         && this.safeSetting.isAvailable()
         && (Boolean)this.safeGlowSetting.getValue();
   }

   private boolean safeGlowVisibility(Boolean value) {
      return this.renderModeSetting.getValue() == BypassBrand.Phobos && (Boolean)this.safeSetting.getValue() && this.safeSetting.isAvailable();
   }

   private boolean safeHeightVisibility(Float value) {
      return (Boolean)this.safeSetting.getValue() && this.safeSetting.isAvailable() && this.usesGlowRenderStyle();
   }

   private boolean safeWidthVisibility(Float value) {
      return (Boolean)this.safeSetting.getValue() && this.safeSetting.isAvailable();
   }

   private boolean safeLineVisibility(Color color) {
      return (Boolean)this.safeSetting.getValue() && this.safeSetting.isAvailable();
   }

   private boolean safeBoxVisibility(Color color) {
      return (Boolean)this.safeSetting.getValue() && this.safeSetting.isAvailable();
   }

   private boolean glowAlphaVisibility(Float value) {
      return this.renderModeSetting.getValue() == BypassBrand.Phobos;
   }

   private boolean flatOutlineVisibility(Boolean value) {
      return this.renderModeSetting.getValue() == BypassBrand.TrollHack
         && this.trollStyleSetting.getValue() == HoleRenderStyle.Glow
         && (Boolean)this.outlineSetting.getValue();
   }

   private boolean outlineVisibility(Boolean value) {
      return this.renderModeSetting.getValue() == BypassBrand.TrollHack;
   }

   private boolean filledVisibility(Boolean value) {
      return this.renderModeSetting.getValue() == BypassBrand.TrollHack;
   }

   private boolean trollStyleVisibility(HoleRenderStyle holeRenderStyle2) {
      return this.renderModeSetting.getValue() == BypassBrand.TrollHack;
   }
}
