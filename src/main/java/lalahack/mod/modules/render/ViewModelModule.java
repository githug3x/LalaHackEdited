package lalahack.mod.modules.render;

import net.minecraft.util.Hand;
import net.minecraft.component.DataComponentTypes;
import lalahack.mod.modules.support.Module;
import lalahack.mod.settings.enums.ui.Category;
import lalahack.mod.settings.enums.ui.ModuleOption6;
import lalahack.util.types.enums.AnimationStyle;
import lalahack.util.types.settings.Setting;
public class ViewModelModule extends Module {
   private static ViewModelModule viewModelModule;
   public final Setting<ModuleOption6> pageSetting = this.addEnum("Page", ModuleOption6.General);
   public final Setting<Boolean> noSwaySetting = this.addBoolean("NoSway", true);
   public final Setting<Boolean> mainhandSwapSetting = this.addBoolean("MainhandSwap", false);
   public final Setting<Boolean> offhandSwap;
   public final Setting<Float> scaleMainX;
   public final Setting<Float> scaleMainY;
   public final Setting<Float> scaleMainZ;
   public final Setting<Float> positionMainX;
   public final Setting<Float> positionMainY;
   public final Setting<Float> positionMainZ;
   public final Setting<Float> rotationMainX;
   public final Setting<Float> rotationMainY;
   public final Setting<Float> rotationMainZ;
   public final Setting<Float> scaleOffX;
   public final Setting<Float> scaleOffY;
   public final Setting<Float> scaleOffZ;
   public final Setting<Float> positionOffX;
   public final Setting<Float> positionOffY;
   public final Setting<Float> positionOffZ;
   public final Setting<Float> rotationOffX;
   public final Setting<Float> rotationOffY;
   public final Setting<Float> rotationOffZ;
   public final Setting<AnimationStyle> swingAniMode;
   public final Setting<Boolean> swingSpeed;
   public final Setting<Integer> value;
   public final Setting<Integer> swingRange;
   public final Setting<Boolean> swingX;
   public final Setting<Float> swingXScale;
   public final Setting<Boolean> swingY;
   public final Setting<Float> swingYScale;
   public final Setting<Boolean> swingZ;
   public final Setting<Float> swingZScale;
   public final Setting<Boolean> swingRotateX;
   public final Setting<Float> swingRotateXScale;
   public final Setting<Boolean> swingRotateY;
   public final Setting<Float> swingRotateYScale;
   public final Setting<Boolean> swingRotateZ;
   public final Setting<Float> swingRotateZScale;
   public final Setting<Boolean> eating;
   public final Setting<Boolean> eatAnimiDebug;
   public final Setting<Boolean> eatingTranslate;
   public final Setting<Float> eatingTranslateX;
   public final Setting<Float> eatingTranslateY;
   public final Setting<Float> eatingTranslateZ;
   public final Setting<Boolean> eatingRotate;
   public final Setting<Float> eatingRotateX;
   public final Setting<Float> eatingRotateY;
   public final Setting<Float> eatingRotateZ;
   public final Setting<Boolean> eatingScale;
   public final Setting<Float> eatingScaleX;
   public final Setting<Float> eatingScaleY;
   public final Setting<Float> eatingScaleZ;
   public final Setting<Float> eatingFactor;

   public ViewModelModule() {
      super("ViewModel", "First-person held item transform editor.", Category.RENDER);
      this.offhandSwap = this.addBoolean("OffhandSwap", false);
      this.scaleMainX = this.addNumber("ScaleMainX", 0.65F, 0.1F, 5.0F, 0.01F);
      this.scaleMainY = this.addNumber("ScaleMainY", 0.65F, 0.1F, 5.0F, 0.01F);
      this.scaleMainZ = this.addNumber("ScaleMainZ", 0.65F, 0.1F, 5.0F, 0.01F);
      this.positionMainX = this.addNumber("PositionMainX", 0.0F, -3.0F, 3.0F, 0.01F);
      this.positionMainY = this.addNumber("PositionMainY", 0.0F, -3.0F, 3.0F, 0.01F);
      this.positionMainZ = this.addNumber("PositionMainZ", 0.0F, -3.0F, 3.0F, 0.01F);
      this.rotationMainX = this.addNumber("RotationMainX", 0.0F, -180.0F, 180.0F, 0.01F);
      this.rotationMainY = this.addNumber("RotationMainY", 0.0F, -180.0F, 180.0F, 0.01F);
      this.rotationMainZ = this.addNumber("RotationMainZ", 0.0F, -180.0F, 180.0F, 0.01F);
      this.scaleOffX = this.addNumber("ScaleOffX", 0.65F, 0.1F, 5.0F, 0.01F);
      this.scaleOffY = this.addNumber("ScaleOffY", 0.65F, 0.1F, 5.0F, 0.01F);
      this.scaleOffZ = this.addNumber("ScaleOffZ", 0.65F, 0.1F, 5.0F, 0.01F);
      this.positionOffX = this.addNumber("PositionOffX", 0.0F, -3.0F, 3.0F, 0.01F);
      this.positionOffY = this.addNumber("PositionOffY", 0.0F, -3.0F, 3.0F, 0.01F);
      this.positionOffZ = this.addNumber("PositionOffZ", 0.0F, -3.0F, 3.0F, 0.01F);
      this.rotationOffX = this.addNumber("RotationOffX", 0.0F, -180.0F, 180.0F, 0.01F);
      this.rotationOffY = this.addNumber("RotationOffY", 0.0F, -180.0F, 180.0F, 0.01F);
      this.rotationOffZ = this.addNumber("RotationOffZ", 0.0F, -180.0F, 180.0F, 0.01F);
      this.swingAniMode = this.addEnum("SwingAniMode", AnimationStyle.Vanilla);
      this.swingSpeed = this.addBoolean("SwingSpeed", true);
      this.value = this.addNumber("Value", 15, 1, 50, 1);
      this.swingRange = this.addNumber("SwingRange", 100, 0, 100, 1);
      this.swingX = this.addBoolean("SwingX", true).setDescription("Enable left/right swing translation in Custom mode.");
      this.swingXScale = this.addNumber("SwingXScale", 1.0F, 0.0F, 3.0F, 0.01F).setDescription("Left/right swing amplitude multiplier; 1 is vanilla.");
      this.swingY = this.addBoolean("SwingY", true).setDescription("Enable up/down swing translation in Custom mode.");
      this.swingYScale = this.addNumber("SwingYScale", 1.0F, 0.0F, 3.0F, 0.01F).setDescription("Up/down swing amplitude multiplier; 1 is vanilla.");
      this.swingZ = this.addBoolean("SwingZ", true).setDescription("Enable forward/back swing translation in Custom mode.");
      this.swingZScale = this.addNumber("SwingZScale", 1.0F, 0.0F, 3.0F, 0.01F).setDescription("Forward/back swing amplitude multiplier; 1 is vanilla.");
      this.swingRotateX = this.addBoolean("SwingRotateX", true).setDescription("Enable pitch rotation during a Custom swing.");
      this.swingRotateXScale = this.addNumber("SwingRotateXScale", 1.0F, 0.0F, 3.0F, 0.01F).setDescription("Swing pitch amplitude multiplier; 1 is vanilla.");
      this.swingRotateY = this.addBoolean("SwingRotateY", true).setDescription("Enable yaw rotation during a Custom swing.");
      this.swingRotateYScale = this.addNumber("SwingRotateYScale", 1.0F, 0.0F, 3.0F, 0.01F)
         .setDescription("Swing yaw amplitude multiplier; 1 is vanilla. Keeps the resting grip unchanged.");
      this.swingRotateZ = this.addBoolean("SwingRotateZ", true).setDescription("Enable roll rotation during a Custom swing.");
      this.swingRotateZScale = this.addNumber("SwingRotateZScale", 1.0F, 0.0F, 3.0F, 0.01F).setDescription("Swing roll amplitude multiplier; 1 is vanilla.");
      this.eating = this.addBoolean("Eating", true);
      this.eatAnimiDebug = this.addBoolean("EatAnimiDebug", false);
      this.eatingTranslate = this.addBoolean("EatingTranslate", true);
      this.eatingTranslateX = this.addNumber("EatingTranslateX", -0.12000011F, -5.0F, 5.0F, 0.005F)
         .setRangeOverride(-0.5F, 0.5F)
         .setDescription("View-relative horizontal offset; positive moves right.");
      this.eatingTranslateY = this.addNumber("EatingTranslateY", -0.12000011F, -5.0F, 5.0F, 0.005F)
         .setRangeOverride(-0.5F, 0.5F)
         .setDescription("View-relative vertical offset; positive moves up.");
      this.eatingTranslateZ = this.addNumber("EatingTranslateZ", 0.05F, -5.0F, 5.0F, 0.005F)
         .setRangeOverride(-0.5F, 0.5F)
         .setDescription("View-relative depth offset; positive moves closer, negative moves away.");
      this.eatingRotate = this.addBoolean("EatingRotate", true);
      this.eatingRotateX = this.addNumber("EatingRotateX", 12.0F, -180.0F, 180.0F, 0.01F).setRangeOverride(-45.0F, 45.0F);
      this.eatingRotateY = this.addNumber("EatingRotateY", 4.339996F, -180.0F, 180.0F, 0.01F).setRangeOverride(-45.0F, 45.0F);
      this.eatingRotateZ = this.addNumber("EatingRotateZ", 17.349995F, -180.0F, 180.0F, 0.01F).setRangeOverride(-45.0F, 45.0F);
      this.eatingScale = this.addBoolean("EatingScale", true);
      this.eatingScaleX = this.addNumber("EatingScaleX", 0.6F, 0.1F, 5.0F, 0.01F).setRangeOverride(0.1F, 1.5F);
      this.eatingScaleY = this.addNumber("EatingScaleY", 0.6F, 0.1F, 5.0F, 0.01F).setRangeOverride(0.1F, 1.5F);
      this.eatingScaleZ = this.addNumber("EatingScaleZ", 0.6F, 0.1F, 5.0F, 0.01F).setRangeOverride(0.1F, 1.5F);
      this.eatingFactor = this.addNumber("EatingFactor", 6.2000003F, 0.1F, 500.0F, 0.1F).setRangeOverride(0.1F, 20.0F);
      viewModelModule = this;

      for (Setting setting : new Setting[]{
         this.noSwaySetting,
         this.mainhandSwapSetting,
         this.offhandSwap,
         this.scaleMainX,
         this.scaleMainY,
         this.scaleMainZ,
         this.positionMainX,
         this.positionMainY,
         this.positionMainZ,
         this.rotationMainX,
         this.rotationMainY,
         this.rotationMainZ,
         this.scaleOffX,
         this.scaleOffY,
         this.scaleOffZ,
         this.positionOffX,
         this.positionOffY,
         this.positionOffZ,
         this.rotationOffX,
         this.rotationOffY,
         this.rotationOffZ
      }) {
         setting.setVisibility(this::generalPageVisibility);
      }

      for (Setting setting2 : new Setting[]{this.swingAniMode, this.swingSpeed, this.swingRange}) {
         setting2.setVisibility(this::swingPageVisibility);
      }

      this.value.setVisibility(this::swingSpeedVisibility);

      for (Setting setting3 : new Setting[]{this.swingX, this.swingY, this.swingZ, this.swingRotateX, this.swingRotateY, this.swingRotateZ}) {
         setting3.setVisibility(this::swingCustomVisibility);
      }

      this.swingXScale.setVisibility(this::swingXScaleVisibility);
      this.swingYScale.setVisibility(this::swingYScaleVisibility);
      this.swingZScale.setVisibility(this::swingZScaleVisibility);
      this.swingRotateXScale.setVisibility(this::swingRotateXScaleVisibility);
      this.swingRotateYScale.setVisibility(this::swingRotateYScaleVisibility);
      this.swingRotateZScale.setVisibility(this::swingRotateZScaleVisibility);
      this.eating.setVisibility(this::eatingPageVisibility);

      for (Setting setting4 : new Setting[]{this.eatAnimiDebug, this.eatingTranslate, this.eatingRotate, this.eatingScale, this.eatingFactor}) {
         setting4.setVisibility(this::eatingOptionsVisibility);
      }

      for (Setting setting5 : new Setting[]{this.eatingTranslateX, this.eatingTranslateY, this.eatingTranslateZ}) {
         setting5.setVisibility(this::eatingTranslateVisibility);
      }

      for (Setting setting6 : new Setting[]{this.eatingRotateX, this.eatingRotateY, this.eatingRotateZ}) {
         setting6.setVisibility(this::eatingRotateVisibility);
      }

      for (Setting setting7 : new Setting[]{this.eatingScaleX, this.eatingScaleY, this.eatingScaleZ}) {
         setting7.setVisibility(this::eatingScaleVisibility);
      }
   }

   private boolean isSwingCustom() {
      return this.pageSetting.getValue() == ModuleOption6.Swing && this.swingAniMode.getValue() == AnimationStyle.Custom;
   }

   public boolean isEatingWithHand(Hand hand) {
      return (Boolean)this.eating.getValue()
         && mc.player != null
         && mc.player.isUsingItem()
         && hand == mc.player.getActiveHand()
         && mc.player.getActiveItem().contains(DataComponentTypes.FOOD);
   }

   public boolean isOffhandEating(Hand hand) {
      if ((Boolean)this.eating.getValue() && (Boolean)this.eatAnimiDebug.getValue() && mc.player != null) {
         return mc.player.getOffHandStack().contains(DataComponentTypes.FOOD)
               && !mc.player.getMainHandStack().contains(DataComponentTypes.FOOD)
            ? hand == Hand.OFF_HAND
            : hand == Hand.MAIN_HAND;
      } else {
         return false;
      }
   }

   public static ViewModelModule getViewModelModule() {
      return viewModelModule;
   }

   public float applySwingRange(float value2) {
      float value3 = Math.clamp((float)((Integer)this.swingRange.getValue()).intValue() / 100.0F, 0.0F, 1.0F);
      if (value3 >= 1.0F) {
         return value2;
      } else if (value3 <= 0.0F) {
         return 0.0F;
      } else {
         float value4 = Math.clamp(value2, 0.0F, 1.0F);
         if (value4 <= value3) {
            float value5 = value4 / value3;
            return value3 * (value5 + value5 * value5 - value5 * value5 * value5);
         } else {
            float value6 = (value4 - value3) / (1.0F - value3);
            return value3 * (1.0F - value6 * value6 * (3.0F - 2.0F * value6));
         }
      }
   }

   private boolean eatingScaleVisibility(Object object) {
      return this.pageSetting.getValue() == ModuleOption6.Eating && (Boolean)this.eating.getValue() && (Boolean)this.eatingScale.getValue();
   }

   private boolean eatingRotateVisibility(Object object) {
      return this.pageSetting.getValue() == ModuleOption6.Eating && (Boolean)this.eating.getValue() && (Boolean)this.eatingRotate.getValue();
   }

   private boolean eatingTranslateVisibility(Object object) {
      return this.pageSetting.getValue() == ModuleOption6.Eating && (Boolean)this.eating.getValue() && (Boolean)this.eatingTranslate.getValue();
   }

   private boolean eatingOptionsVisibility(Object object) {
      return this.pageSetting.getValue() == ModuleOption6.Eating && (Boolean)this.eating.getValue();
   }

   private boolean eatingPageVisibility(Boolean value2) {
      return this.pageSetting.getValue() == ModuleOption6.Eating;
   }

   private boolean swingRotateZScaleVisibility(Float value2) {
      return this.isSwingCustom() && (Boolean)this.swingRotateZ.getValue();
   }

   private boolean swingRotateYScaleVisibility(Float value2) {
      return this.isSwingCustom() && (Boolean)this.swingRotateY.getValue();
   }

   private boolean swingRotateXScaleVisibility(Float value2) {
      return this.isSwingCustom() && (Boolean)this.swingRotateX.getValue();
   }

   private boolean swingZScaleVisibility(Float value2) {
      return this.isSwingCustom() && (Boolean)this.swingZ.getValue();
   }

   private boolean swingYScaleVisibility(Float value2) {
      return this.isSwingCustom() && (Boolean)this.swingY.getValue();
   }

   private boolean swingXScaleVisibility(Float value2) {
      return this.isSwingCustom() && (Boolean)this.swingX.getValue();
   }

   private boolean swingCustomVisibility(Object object) {
      return this.isSwingCustom();
   }

   private boolean swingSpeedVisibility(Integer integer) {
      return this.pageSetting.getValue() == ModuleOption6.Swing && (Boolean)this.swingSpeed.getValue();
   }

   private boolean swingPageVisibility(Object object) {
      return this.pageSetting.getValue() == ModuleOption6.Swing;
   }

   private boolean generalPageVisibility(Object object) {
      return this.pageSetting.getValue() == ModuleOption6.General;
   }
}
