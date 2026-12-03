package lalahack.mod.modules.client;

import bichi.event.system.Subscribe;
import java.awt.Color;
import lalahack.api.events.lifecycle.ClientEvent;
import lalahack.mod.commands.base.Command;
import lalahack.mod.gui.clickgui.ClickGuiScreen;
import lalahack.mod.modules.support.Module;
import lalahack.mod.settings.enums.render.Interpolation;
import lalahack.mod.settings.enums.ui.Category;
import lalahack.util.misc.render.LhColors;
import lalahack.util.network.ClientEventType;
import lalahack.util.render.effects.RenderStyle;
import lalahack.util.types.settings.Setting;
public class ClickGuiModule extends Module {
   private static ClickGuiModule clickGuiModule;
   public final Setting<String> prefixSetting = this.addString("Prefix", ".");
   public final Setting<Color> colorSetting = this.addColor("Color", 56, 224, 255, 255, "Accent color.");
   public final Setting<Color> topColorSetting = this.addColor("TopColor", 20, 24, 32, 250, "Header bar color.");
   public final Setting<Color> backgroundColorSetting = this.addColor("BackgroundColor", 10, 12, 16, 235, "Panel body background color.");
   public final Setting<Color> moduleColorSetting = this.addColor("ModuleColor", 28, 32, 40, 190, "Single module idle background color.");
   public final Setting<RenderStyle> renderModeSetting = this.addEnum("RenderMode", RenderStyle.FILL);
   public final Setting<Double> fadeLengthSetting = this.addNumber("FadeLength", 0.2, 0.1, 1.0, 0.05);
   public final Setting<Color> activeColorSetting = this.addColor("ActiveColor", 56, 224, 255, 64, "Color when module is enabled.");
   public final Setting<Color> enabledTextSetting = this.addColor("EnabledText", 190, 248, 255, 255, "Text color when enabled.");
   public final Setting<Color> disabledTextSetting = this.addColor("DisabledText", 168, 174, 186, 255, "Text color when disabled.");
   public final Setting<Color> subIndicatorColorSetting = this.addColor("SubIndicatorColor", 230, 240, 248, 255, "Color for the + / - expansion icons.");
   public final Setting<Boolean> subArrowSetting = this.addBoolean("SubArrow", false, "Shows a > / v indicator for modules with settings.");
   public final Setting<Boolean> centerTextSetting = this.addBoolean("CenterText", false, "Centers module and setting labels horizontally.");
   public final Setting<Boolean> darkenScreenSetting = this.addBoolean("DarkenScreen", true, "Darkens the game screen behind the ClickGUI.");
   public final Setting<Boolean> rainbowSetting = this.addBoolean("Rainbow", false);
   public final Setting<Integer> delaySetting = this.addNumber("Delay", 240, 0, 600);
   public final Setting<Float> brightnessSetting = this.addNumber("Brightness", 139.7F, 1.0F, 255.0F);
   public final Setting<Float> saturationSetting = this.addNumber("Saturation", 150.0F, 1.0F, 255.0F);
   public final Setting<Boolean> blurSetting = this.addBoolean("Blur", true);
   public final Setting<Integer> blurRadiusSetting;
   public final Setting<Integer> blurStrengthSetting;
   public final Setting<Boolean> outlineSetting;
   public final Setting<Color> outlineColorSetting;
   public final Setting<Integer> fontOffset;
   public final Setting<Interpolation> animationSetting;

   public ClickGuiModule() {
      super("ClickGui", "Opens the ClickGui", Category.CLIENT);
      this.blurRadiusSetting = this.addNumber("BlurRadius", 5, 1, 20);
      this.blurStrengthSetting = this.addNumber("BlurStrength", 100, 0, 100);
      this.outlineSetting = this.addBoolean("Outline", true, "Draw a thin border around each ClickGUI panel.");
      this.outlineColorSetting = this.addColor("OutlineColor", 56, 224, 255, 140, "Color used by ClickGUI borders.");
      this.fontOffset = this.addNumber("FontOffset", -6, -20, 20, 1);
      this.animationSetting = this.addEnum("Animation", Interpolation.CUBIC);
      this.setKeybind(344);
      this.drawn.setValueSilently(false);
      this.fadeLengthSetting.setVisibility(this::fadeModeVisibility);
      this.delaySetting.setVisibility(this::delayVisibility);
      this.brightnessSetting.setVisibility(this::brightnessVisibility);
      this.saturationSetting.setVisibility(this::saturationVisibility);
      this.blurRadiusSetting.setVisibility(this::blurRadiusVisibility);
      this.blurStrengthSetting.setVisibility(this::blurStrengthVisibility);
      this.outlineColorSetting.setVisibility(this::outlineVisibility);
      clickGuiModule = this;
   }

   @Subscribe
   public void onClientEvent(ClientEvent clientEvent) {
      if (clientEvent.getClientEventType() == ClientEventType.SETTING_UPDATE && clientEvent.getSetting().getOwner().equals(this)) {
         if (clientEvent.getSetting().equals(this.prefixSetting)) {
            lalahack.LaLaHack.commandManager.setLabel((String)this.prefixSetting.getPreviousValue());
            Command.notify("Prefix set to {global} %s", LhColors.constantValue, new Object[]{lalahack.LaLaHack.commandManager.getLabel()});
         }

         if (clientEvent.getSetting().equals(this.colorSetting)) {
            lalahack.LaLaHack.themeColor.setColor((Color)this.colorSetting.getPreviousValue());
         }
      }
   }

   @Override
   public void onEnable() {
      if (!isNotInGame()) {
         mc.setScreen(ClickGuiScreen.getInstance());
         ClientSettingModule.autoSaveConfig();
      }
   }

   @Override
   public void onDisable() {
      ClientSettingModule.autoSaveConfig();
   }

   @Override
   public void onLoad() {
      lalahack.LaLaHack.themeColor.setColor((Color)this.colorSetting.getValue());
      lalahack.LaLaHack.commandManager.setLabel((String)this.prefixSetting.getValue());
   }

   @Override
   public void onTick() {
      if (!(mc.currentScreen instanceof ClickGuiScreen)) {
         this.syncState();
      }
   }

   public static ClickGuiModule getClickGuiModule() {
      return clickGuiModule;
   }

   private boolean outlineVisibility(Color color) {
      return (Boolean)this.outlineSetting.getValue();
   }

   private boolean blurStrengthVisibility(Integer integer) {
      return (Boolean)this.blurSetting.getValue();
   }

   private boolean blurRadiusVisibility(Integer integer) {
      return (Boolean)this.blurSetting.getValue();
   }

   private boolean saturationVisibility(Float value) {
      return (Boolean)this.rainbowSetting.getValue();
   }

   private boolean brightnessVisibility(Float value) {
      return (Boolean)this.rainbowSetting.getValue();
   }

   private boolean delayVisibility(Integer integer) {
      return (Boolean)this.rainbowSetting.getValue();
   }

   private boolean fadeModeVisibility(Double value) {
      return this.renderModeSetting.getValue() == RenderStyle.FADE;
   }
}
