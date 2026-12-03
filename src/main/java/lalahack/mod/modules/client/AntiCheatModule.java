package lalahack.mod.modules.client;

import lalahack.mod.modules.support.Module;
import lalahack.mod.settings.enums.combat.rotation.swing.SwingMode7;
import lalahack.mod.settings.enums.ui.Category;
import lalahack.util.domain.common.game_state.RotateMode;
import lalahack.util.misc.support.SwingMode;
import lalahack.util.types.enums.SwitchMode;
import lalahack.util.types.settings.Setting;

public final class AntiCheatModule extends Module {
   private static AntiCheatModule antiCheatModule;
   public final Setting<RotateMode> rotateModeSetting = this.addEnum("RotateMode", RotateMode.SMOOTH);
   public final Setting<Float> rotateSpeedSetting = this.addNumber("RotateSpeed", 180.0F, 1.0F, 180.0F, 5.0F);
   public final Setting<Boolean> moveFixSetting = this.addBoolean("MoveFix", false);
   public final Setting<SwitchMode> switchModeSetting = this.addEnum("SwitchMode", SwitchMode.INVENTORY);
   public final Setting<SwingMode7> swingModeSetting = this.addEnum("SwingMode", SwingMode7.MAIN);
   public final Setting<Integer> placeRangeSetting = this.addNumber("PlaceRange", 2, 1, 5);
   public final Setting<Boolean> predictionSetting = this.addBoolean("Prediction", true);
   public final Setting<Double> predictionFactorSetting = this.addNumber("PredictionFactor", 1.4, 0.1, 3.0, 0.1);
   public final Setting<Boolean> pre113Clearance = this.addBoolean("1.12", false);
   public final Setting<Boolean> accurateSetting = this.addBoolean("Accurate", false);
   public final Setting<Boolean> splitterSetting = this.addBoolean("Splitter", false);

   public AntiCheatModule() {
      super("AntiCheat", "Global interaction policy shared by combat modules.", Category.CLIENT);
      this.drawn.setValueSilently(false);
      this.enabled.setValueSilently(true);
      antiCheatModule = this;
      this.rotateModeSetting
         .setDescription(
            "\u9879\u76ee\u6240\u6709\u8bf7\u6c42\u8f6c\u5934\u6a21\u5757\u5171\u7528\u7684\u8f6c\u5934\u65b9\u5f0f\u3002NONE \u4e0d\u8f6c\u5934\uff0cSMOOTH \u5e73\u6ed1\u8f6c\u5934\uff0cONTICK \u5728 tick \u4e2d\u8f6c\u5934\uff0cC06 \u4f7f\u7528\u65cb\u8f6c\u6570\u636e\u5305\u3002"
         );
      this.rotateSpeedSetting
         .setDescription(
            "RotateMode \u4e3a SMOOTH \u65f6\uff0c\u6bcf\u6b21\u66f4\u65b0\u5141\u8bb8\u8f6c\u5411\u7684\u6700\u5927\u89d2\u5ea6\u3002\u6570\u503c\u8d8a\u9ad8\u8f6c\u5934\u8d8a\u5feb\u3002"
         );
      this.moveFixSetting
         .setDescription(
            "\u8f6c\u5934\u4f2a\u88c5\u671f\u95f4\u6309\u670d\u52a1\u5668\u671d\u5411\u4fee\u6b63\u79fb\u52a8\u8f93\u5165\uff0c\u907f\u514d\u524d\u540e\u5de6\u53f3\u65b9\u5411\u4e0e\u753b\u9762\u671d\u5411\u4e0d\u4e00\u81f4\u3002"
         );
      this.switchModeSetting
         .setDescription(
            "\u9879\u76ee\u6240\u6709\u7269\u54c1\u5207\u6362\u6a21\u5757\u5171\u7528\u7684\u5207\u6362\u65b9\u5f0f\u3002NONE \u4e0d\u81ea\u52a8\u5207\u6362\uff1bNORMAL \u5207\u6362\u53ef\u89c1\u70ed\u952e\u680f\uff1bSILENT \u9759\u9ed8\u70ed\u952e\u680f\uff1bINVENTORY \u4ece\u80cc\u5305\u4e34\u65f6\u5207\u6362\u3002"
         );
      this.swingModeSetting
         .setDescription(
            "\u5168\u5c40\u9ed8\u8ba4\u6325\u624b\u65b9\u5f0f\u3002AUTO \u672c\u5730\u4e0e\u670d\u52a1\u7aef\u53cc\u5411\u6325\u624b\uff1bMAIN \u5f3a\u5236\u4e3b\u624b\uff1bOFF \u5f3a\u5236\u526f\u624b\uff1bPACKET \u53ea\u53d1\u9001\u6325\u624b\u5305\uff08\u672c\u5730\u624b\u90e8\u9759\u6b62\uff09\uff1bNONE \u5f7b\u5e95\u9759\u9ed8\u3002"
         );
      this.placeRangeSetting
         .setDescription("\u8f85\u52a9\u653e\u7f6e\u5bfb\u627e\u4f9d\u8d56\u65b9\u5757\u65f6\u5141\u8bb8\u5ef6\u4f38\u7684\u6700\u5927\u65b9\u5757\u6570\u3002");
      this.enabled
         .setDescription(
            "AntiCheat \u662f\u5168\u5c40\u7b56\u7565\u6a21\u5757\uff0c\u59cb\u7ec8\u4fdd\u6301\u542f\u7528\uff1b\u6b64\u9879\u4ec5\u7528\u4e8e\u914d\u7f6e\u517c\u5bb9\u3002"
         );
      this.drawn
         .setDescription(
            "\u662f\u5426\u5728 ArrayList \u4e2d\u663e\u793a AntiCheat\u3002\u9ed8\u8ba4\u9690\u85cf\uff0c\u56e0\u4e3a\u5b83\u59cb\u7ec8\u5904\u4e8e\u5de5\u4f5c\u72b6\u6001\u3002"
         );
      this.keybind
         .setDescription(
            "AntiCheat \u6ca1\u6709\u53ef\u5207\u6362\u7684\u542f\u7528\u72b6\u6001\uff0c\u6b64\u5feb\u6377\u952e\u4ec5\u4fdd\u7559\u7528\u4e8e\u914d\u7f6e\u517c\u5bb9\u3002"
         );
      this.bindMode
         .setDescription(
            "AntiCheat \u6ca1\u6709\u53ef\u5207\u6362\u7684\u542f\u7528\u72b6\u6001\uff0c\u6b64\u6a21\u5f0f\u4ec5\u4fdd\u7559\u7528\u4e8e\u914d\u7f6e\u517c\u5bb9\u3002"
         );
      this.displayName.setDescription("AntiCheat \u5728 ClickGUI \u548c ArrayList \u4e2d\u663e\u793a\u7684\u540d\u79f0\u3002");
      this.rotateSpeedSetting.setVisibility(this::rotateSpeedVisibility);
      this.predictionSetting.setDescription("Uses EarthHack-style remote interpolation snapshots for combat prediction.");
      this.predictionFactorSetting.setDescription("Scales each server interpolation delta before prediction snapshots are built.");
      this.predictionFactorSetting.setVisibility(this::predictionFactorVisibility);
      this.predictionFactorSetting.setParent(this.predictionSetting);
      this.pre113Clearance.setDescription("Uses the pre-1.13 two-block crystal clearance check.");
      this.accurateSetting.setDescription("Do not ignore the age of dropped entities during placement checks.");
      this.splitterSetting.setDescription("Check all crystal hitbox points when selecting wall range.");
   }

   @Override
   public void enableSilently() {
      this.enabled.setValueSilently(true);
   }

   @Override
   public void syncState() {
      this.enabled.setValueSilently(true);
   }

   @Override
   public boolean isEnabled() {
      return true;
   }

   public static AntiCheatModule getInstance() {
      return antiCheatModule;
   }

   public static RotateMode getRotateMode() {
      AntiCheatModule antiCheatModule2 = antiCheatModule;
      return antiCheatModule2 == null ? RotateMode.NONE : (RotateMode)antiCheatModule2.rotateModeSetting.getValue();
   }

   public static float getRotateSpeed() {
      AntiCheatModule antiCheatModule2 = antiCheatModule;
      return antiCheatModule2 == null ? 45.0F : (Float)antiCheatModule2.rotateSpeedSetting.getValue();
   }

   public static boolean isMoveFixActive() {
      AntiCheatModule antiCheatModule2 = antiCheatModule;
      return antiCheatModule2 != null && (Boolean)antiCheatModule2.moveFixSetting.getValue();
   }

   public static SwitchMode getSwitchMode() {
      AntiCheatModule antiCheatModule2 = antiCheatModule;
      return antiCheatModule2 == null ? SwitchMode.NONE : (SwitchMode)antiCheatModule2.switchModeSetting.getValue();
   }

   public static SwingMode7 getSwingMode() {
      AntiCheatModule antiCheatModule2 = antiCheatModule;
      return antiCheatModule2 == null ? SwingMode7.AUTO : (SwingMode7)antiCheatModule2.swingModeSetting.getValue();
   }

   public static int getPlaceRange() {
      AntiCheatModule antiCheatModule2 = antiCheatModule;
      return antiCheatModule2 == null ? 1 : (Integer)antiCheatModule2.placeRangeSetting.getValue();
   }

   public static boolean isPredictionEnabled() {
      AntiCheatModule antiCheatModule2 = antiCheatModule;
      return antiCheatModule2 == null || (Boolean)antiCheatModule2.predictionSetting.getValue();
   }

   public static double getPredictionFactor() {
      AntiCheatModule antiCheatModule2 = antiCheatModule;
      return antiCheatModule2 == null ? 1.0 : (Double)antiCheatModule2.predictionFactorSetting.getValue();
   }

   public static boolean isS112Enabled() {
      AntiCheatModule antiCheatModule2 = antiCheatModule;
      return antiCheatModule2 != null && (Boolean)antiCheatModule2.pre113Clearance.getValue();
   }

   public static boolean isAccurateEnabled() {
      AntiCheatModule antiCheatModule2 = antiCheatModule;
      return antiCheatModule2 != null && (Boolean)antiCheatModule2.accurateSetting.getValue();
   }

   public static boolean isSplitterEnabled() {
      AntiCheatModule antiCheatModule2 = antiCheatModule;
      return antiCheatModule2 != null && (Boolean)antiCheatModule2.splitterSetting.getValue();
   }

   private boolean predictionFactorVisibility(Double value) {
      return (Boolean)this.predictionSetting.getValue();
   }

   private boolean rotateSpeedVisibility(Float value) {
      return this.rotateModeSetting.getValue() == RotateMode.SMOOTH;
   }
}
