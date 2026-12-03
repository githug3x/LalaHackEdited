package lalahack.mod.modules.render;

import java.awt.Color;
import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import net.minecraft.client.render.entity.state.EndCrystalEntityRenderState;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.client.model.Model;
import lalahack.mod.modules.support.Module;
import lalahack.mod.settings.enums.ui.Category;
import lalahack.util.types.enums.EditTarget;
import lalahack.util.types.settings.Setting;
public class CrystalChamsModule extends Module {
   public static CrystalChamsModule INSTANCE;
   public final Setting<EditTarget> pageSetting = this.addEnum("Page", EditTarget.COLOR);
   public final Setting<Float> scaleSetting = this.addNumber("Scale", 0.8F, 0.1F, 4.0F, 0.1F);
   public final Setting<Integer> modelAlphaSetting = this.addNumber("ModelAlpha", 51, 0, 255, 1);
   public final Setting<Boolean> vanillaCoreSetting = this.addBoolean("VanillaCore", false);
   public final Setting<Float> coreScaleSetting = this.addNumber("CoreScale", 1.0F, 0.0F, 3.0F, 0.05F);
   public final Setting<Boolean> vanillaInnerSetting = this.addBoolean("VanillaInner", false);
   public final Setting<Float> innerScaleSetting = this.addNumber("InnerScale", 1.0F, 0.0F, 3.0F, 0.05F);
   public final Setting<Boolean> vanillaOuterSetting = this.addBoolean("VanillaOuter", false);
   public final Setting<Float> outerScaleSetting = this.addNumber("OuterScale", 1.0F, 0.0F, 3.0F, 0.05F);
   public final Setting<Boolean> vanillaBaseSetting = this.addBoolean("VanillaBase", false);
   public final Setting<Float> baseScaleSetting = this.addNumber("BaseScale", 1.0F, 0.0F, 3.0F, 0.05F);
   public final Setting<Boolean> filledSetting = this.addBoolean("Filled", true);
   public final Setting<Boolean> fillCoreSetting = this.addBoolean("FillCore", true);
   public final Setting<Boolean> fillInnerSetting = this.addBoolean("FillInner", true);
   public final Setting<Boolean> fillOuterSetting = this.addBoolean("FillOuter", true);
   public final Setting<Boolean> fillBaseSetting = this.addBoolean("FillBase", false);
   public final Setting<Boolean> filledDepth;
   public final Setting<Color> filledColor;
   public final Setting<Boolean> outline;
   public final Setting<Boolean> outlineCore;
   public final Setting<Boolean> outlineInner;
   public final Setting<Boolean> outlineOuter;
   public final Setting<Boolean> outlineBase;
   public final Setting<Boolean> outlineDepth;
   public final Setting<Color> outlineColor;
   public final Setting<Float> lineWidth;
   public final Setting<Boolean> throughWall;
   public final Setting<Double> range;
   public final Setting<Boolean> spin;
   public final Setting<Float> spinSpeed;
   public final Setting<Boolean> bob;
   public final Setting<Float> bobHeight;
   public final Setting<Boolean> baseHeight;
   public final Setting<Float> baseHeightOffset;
   private final Set setValue;
   private final Map mapValue;

   public CrystalChamsModule() {
      super("CrystalChams", "Renders custom chams for end crystals with layer controls.", Category.RENDER);
      this.filledDepth = this.addBoolean("FilledDepth", true);
      this.filledColor = this.addColor("FilledColor", 116, 222, 222, 42);
      this.outline = this.addBoolean("Outline", true);
      this.outlineCore = this.addBoolean("OutlineCore", true);
      this.outlineInner = this.addBoolean("OutlineInner", true);
      this.outlineOuter = this.addBoolean("OutlineOuter", true);
      this.outlineBase = this.addBoolean("OutlineBase", false);
      this.outlineDepth = this.addBoolean("OutlineDepth", true);
      this.outlineColor = this.addColor("OutlineColor", 116, 222, 222, 255);
      this.lineWidth = this.addNumber("LineWidth", 1.75F, 0.25F, 8.0F, 0.25F);
      this.throughWall = this.addBoolean("ThroughWall", true);
      this.range = this.addNumber("Range", 16.0, 0.0, 64.0, 0.5);
      this.spin = this.addBoolean("Spin", true);
      this.spinSpeed = this.addNumber("SpinSpeed", 1.9F, 0.0F, 5.0F, 0.1F);
      this.bob = this.addBoolean("Bob", true);
      this.bobHeight = this.addNumber("BobHeight", 0.0F, 0.0F, 3.0F, 0.05F);
      this.baseHeight = this.addBoolean("BaseHeight", true);
      this.baseHeightOffset = this.addNumber("BaseHeightOffset", 0.10000002F, -1.0F, 2.0F, 0.05F);
      this.setValue = Collections.synchronizedSet(Collections.newSetFromMap(new WeakHashMap()));
      this.mapValue = Collections.synchronizedMap(new WeakHashMap());
      INSTANCE = this;

      for (Setting setting : new Setting[]{
         this.scaleSetting,
         this.modelAlphaSetting,
         this.vanillaCoreSetting,
         this.coreScaleSetting,
         this.vanillaInnerSetting,
         this.innerScaleSetting,
         this.vanillaOuterSetting,
         this.outerScaleSetting,
         this.vanillaBaseSetting,
         this.baseScaleSetting,
         this.filledSetting,
         this.fillCoreSetting,
         this.fillInnerSetting,
         this.fillOuterSetting,
         this.fillBaseSetting,
         this.filledDepth,
         this.filledColor,
         this.outline,
         this.outlineCore,
         this.outlineInner,
         this.outlineOuter,
         this.outlineBase,
         this.outlineDepth,
         this.outlineColor,
         this.lineWidth,
         this.throughWall,
         this.range
      }) {
         setting.setVisibility(this::colorGroupVisibility);
      }

      this.spin.setVisibility(this::spinVisibility);
      this.spinSpeed.setVisibility(this::spinSpeedVisibility);
      this.bob.setVisibility(this::bobVisibility);
      this.bobHeight.setVisibility(this::bobHeightVisibility);
      this.baseHeight.setVisibility(this::baseHeightVisibility);
      this.baseHeightOffset.setVisibility(this::baseHeightOffsetVisibility);
      this.coreScaleSetting.setParent(this.vanillaCoreSetting);
      this.innerScaleSetting.setParent(this.vanillaInnerSetting);
      this.outerScaleSetting.setParent(this.vanillaOuterSetting);
      this.baseScaleSetting.setParent(this.vanillaBaseSetting);
      this.fillCoreSetting.setParent(this.filledSetting);
      this.fillInnerSetting.setParent(this.filledSetting);
      this.fillOuterSetting.setParent(this.filledSetting);
      this.fillBaseSetting.setParent(this.filledSetting);
      this.filledDepth.setParent(this.filledSetting);
      this.filledColor.setParent(this.filledSetting);
      this.outlineCore.setParent(this.outline);
      this.outlineInner.setParent(this.outline);
      this.outlineOuter.setParent(this.outline);
      this.outlineBase.setParent(this.outline);
      this.outlineDepth.setParent(this.outline);
      this.outlineColor.setParent(this.outline);
      this.lineWidth.setParent(this.outline);
   }

   public boolean shouldRenderCrystal(EndCrystalEntity crystal) {
      return this.isEnabled() && !isNotInGame() && crystal != null && crystal.isAlive()
         ? mc.player.squaredDistanceTo(crystal) <= (Double)this.range.getValue() * (Double)this.range.getValue()
         : false;
   }

   public void trackRenderState(EndCrystalEntity crystal, Object object) {
      if (object instanceof EndCrystalEntityRenderState endCrystalEntityRenderState) {
         if (this.shouldRenderCrystal(crystal)) {
            this.setValue.add(endCrystalEntityRenderState);
         } else {
            this.setValue.remove(endCrystalEntityRenderState);
         }
      }
   }

   public boolean isTracked(Object object) {
      if (object instanceof EndCrystalEntityRenderState endCrystalEntityRenderState && this.setValue.contains(endCrystalEntityRenderState)) {
         return true;
      }

      return false;
   }

   public void cacheModel(Object object, Model model) {
      if (object instanceof EndCrystalEntityRenderState endCrystalEntityRenderState) {
         this.mapValue.put(endCrystalEntityRenderState, model);
      }
   }

   public boolean isCachedModel(Object object, Model model) {
      if (object instanceof EndCrystalEntityRenderState endCrystalEntityRenderState2 && this.mapValue.get(endCrystalEntityRenderState2) == model) {
         return true;
      }

      return false;
   }

   public boolean isFilledActive() {
      return this.isEnabled() && (Boolean)this.filledSetting.getValue();
   }

   public boolean isOutlineActive() {
      return this.isEnabled() && (Boolean)this.outline.getValue();
   }

   public boolean shouldHideVanillaCrystal() {
      return this.isEnabled()
         && !(Boolean)this.vanillaCoreSetting.getValue()
         && !(Boolean)this.vanillaInnerSetting.getValue()
         && !(Boolean)this.vanillaOuterSetting.getValue()
         && !(Boolean)this.vanillaBaseSetting.getValue();
   }

   public int getFilledColorArgb() {
      return ((Color)this.filledColor.getValue()).getRGB();
   }

   public int getOutlineColorArgb() {
      return ((Color)this.outlineColor.getValue()).getRGB();
   }

   public float getScaleSetting() {
      return (Float)this.scaleSetting.getValue();
   }

   public float getLineWidth() {
      return (Float)this.lineWidth.getValue();
   }

   public boolean isFilledDepthActive() {
      return (Boolean)this.filledDepth.getValue() && !(Boolean)this.throughWall.getValue();
   }

   public boolean isOutlineDepthActive() {
      return (Boolean)this.outlineDepth.getValue() && !(Boolean)this.throughWall.getValue();
   }

   public int getModelAlphaArgb() {
      return (Integer)this.modelAlphaSetting.getValue() << 24 | 16777215;
   }

   private boolean baseHeightOffsetVisibility(Float value) {
      return this.pageSetting.getValue() == EditTarget.ANIMATION && (Boolean)this.baseHeight.getValue();
   }

   private boolean baseHeightVisibility(Boolean value) {
      return this.pageSetting.getValue() == EditTarget.ANIMATION;
   }

   private boolean bobHeightVisibility(Float value) {
      return this.pageSetting.getValue() == EditTarget.ANIMATION && (Boolean)this.bob.getValue();
   }

   private boolean bobVisibility(Boolean value) {
      return this.pageSetting.getValue() == EditTarget.ANIMATION;
   }

   private boolean spinSpeedVisibility(Float value) {
      return this.pageSetting.getValue() == EditTarget.ANIMATION && (Boolean)this.spin.getValue();
   }

   private boolean spinVisibility(Boolean value) {
      return this.pageSetting.getValue() == EditTarget.ANIMATION;
   }

   private boolean colorGroupVisibility(Object object) {
      return this.pageSetting.getValue() == EditTarget.COLOR;
   }
}
