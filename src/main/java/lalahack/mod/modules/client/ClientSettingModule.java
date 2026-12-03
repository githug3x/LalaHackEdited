package lalahack.mod.modules.client;

import java.awt.Color;
import lalahack.mod.gui.text.ImeOverlayRenderer;
import lalahack.mod.modules.support.Module;
import lalahack.mod.settings.enums.ui.Category;
import lalahack.util.misc.media.LhLanguage;
import lalahack.util.types.settings.Setting;
public class ClientSettingModule extends Module {
   private static ClientSettingModule clientSettingModule;
   public final Setting<LhLanguage> lhLanguageSetting = this.addEnum("LhLanguage", LhLanguage.ENGLISH);
   public final Setting<Boolean> themeSetting = this.addBoolean("Theme", true);
   public final Setting<Boolean> autoConfigSetting = this.addBoolean("AutoConfig", true);
   public final Setting<Boolean> inputFixSetting = this.addBoolean("InputFix", false, "Shows the Windows IME candidate window and suppresses the IME while not typing.");
   public final Setting<Boolean> inputFixHorizontalSetting = this.addBoolean("InputFixHorizontal", true);
   public final Setting<Boolean> inputFixAutoPosSetting = this.addBoolean("InputFixAutoPos", false);
   public final Setting<Float> inputFixXSetting = this.addNumber("InputFixX", 218.0F, 0.0F, 1000.0F, 1.0F);
   public final Setting<Float> inputFixYSetting = this.addNumber("InputFixY", 170.0F, 0.0F, 1000.0F, 1.0F);
   public final Setting<Float> inputFixRadiusSetting = this.addNumber("InputFixRadius", 0.0F, 0.0F, 10.0F, 1.0F);
   public final Setting<Color> inputFixBackgroundSetting = this.addColor("InputFixBackground", 30, 30, 40, 42);
   public final Setting<Color> inputFixCompositionSetting = this.addColor("InputFixComposition", 80, 200, 120, 255);
   public final Setting<Color> inputFixTextSetting = this.addColor("InputFixText", 255, 255, 255, 255);
   public final Setting<Boolean> portalGuiSetting = this.addBoolean("PortalGui", true, "Allows opening Chat and ClickGUI while standing inside Nether Portals.");
   public final Setting<Boolean> itemPhysicsSetting = this.addBoolean(
      "ItemPhysics", true, "Applies realistic tumbling in the air and flat laying on the ground for dropped items."
   );
   public final Setting<Float> itemWeightSetting = this.addNumber("ItemWeight", 0.5F, 0.1F, 2.0F, 0.1F);
   public final Setting<Float> itemRotSpeedSetting = this.addNumber("ItemRotSpeed", 5.0F, 0.1F, 5.0F, 0.1F);

   public ClientSettingModule() {
      super("ClientSetting", "Global client settings.", Category.CLIENT);
      this.enabled.setValueSilently(true);
      this.inputFixHorizontalSetting.setParent(this.inputFixSetting);
      this.inputFixAutoPosSetting.setParent(this.inputFixSetting);
      this.inputFixRadiusSetting.setParent(this.inputFixSetting);
      this.inputFixBackgroundSetting.setParent(this.inputFixSetting);
      this.inputFixCompositionSetting.setParent(this.inputFixSetting);
      this.inputFixTextSetting.setParent(this.inputFixSetting);
      this.inputFixXSetting.setParent(this.inputFixSetting);
      this.inputFixYSetting.setParent(this.inputFixSetting);
      this.inputFixXSetting.setVisibility(this::inputFixXVisibility);
      this.inputFixYSetting.setVisibility(this::inputFixYVisibility);
      this.itemWeightSetting.setParent(this.itemPhysicsSetting);
      this.itemRotSpeedSetting.setParent(this.itemPhysicsSetting);
      clientSettingModule = this;
   }

   @Override
   public void onTick() {
      ImeOverlayRenderer.tick();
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

   public static LhLanguage getLanguage() {
      return clientSettingModule == null ? LhLanguage.ENGLISH : (LhLanguage)clientSettingModule.lhLanguageSetting.getValue();
   }

   public static ClientSettingModule getClientSettingModule() {
      return clientSettingModule;
   }

   public static boolean isPortalGuiEnabled() {
      return clientSettingModule != null && (Boolean)clientSettingModule.portalGuiSetting.getValue();
   }

   public static boolean isItemPhysicsActive() {
      return clientSettingModule != null && (Boolean)clientSettingModule.itemPhysicsSetting.getValue();
   }

   public static float getItemWeight() {
      return clientSettingModule == null ? 0.5F : (Float)clientSettingModule.itemWeightSetting.getValue();
   }

   public static float getItemRotationSpeed() {
      return clientSettingModule == null ? 1.0F : (Float)clientSettingModule.itemRotSpeedSetting.getValue();
   }

   public static void autoSaveConfig() {
      ClientSettingModule clientSettingModule2 = clientSettingModule;
      if (clientSettingModule2 != null && (Boolean)clientSettingModule2.autoConfigSetting.getValue() && lalahack.LaLaHack.configManager != null) {
         lalahack.LaLaHack.configManager.saveModuleManager();
      }
   }

   private boolean inputFixYVisibility(Float value) {
      return (Boolean)this.inputFixSetting.getValue() && !(Boolean)this.inputFixAutoPosSetting.getValue();
   }

   private boolean inputFixXVisibility(Float value) {
      return (Boolean)this.inputFixSetting.getValue() && !(Boolean)this.inputFixAutoPosSetting.getValue();
   }
}
