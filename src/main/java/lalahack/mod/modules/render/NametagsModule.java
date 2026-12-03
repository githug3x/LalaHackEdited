package lalahack.mod.modules.render;

import java.awt.Color;
import lalahack.mod.modules.support.Module;
import lalahack.mod.settings.enums.ui.Category;
import lalahack.util.types.settings.Setting;

public final class NametagsModule extends Module {
   public static NametagsModule nametagsModule;
   public final Setting<Boolean> otherSetting = this.addBoolean("Other", true);
   public final Setting<Boolean> healthSetting = this.addBoolean("Health", true);
   public final Setting<Boolean> latencySetting = this.addBoolean("Latency", true);
   public final Setting<Boolean> gamemodeSetting = this.addBoolean("Gamemode", true);
   public final Setting<Boolean> itemsSetting = this.addBoolean("Items", true);
   public final Setting<Boolean> handsSetting = this.addBoolean("Hands", true);
   public final Setting<Boolean> durabilitySetting = this.addBoolean("Durability", true);
   public final Setting<Boolean> barSetting = this.addBoolean("Bar", false);
   public final Setting<Boolean> enchantsSetting = this.addBoolean("Enchants", false);
   public final Setting<Boolean> nameSetting = this.addBoolean("Name", false);
   public final Setting<Boolean> verticalSetting = this.addBoolean("Vertical", true);
   public final Setting<Color> backgroundSetting = this.addColor("Background", 0, 0, 0, 50);
   public final Setting<Color> outlineSetting = this.addColor("Outline", 255, 255, 255, 0);
   public final Setting<Float> widthSetting = this.addNumber("Width", 1.0F, 0.1F, 2.0F, 0.1F);
   public final Setting<Boolean> shadowSetting = this.addBoolean("Shadow", false);
   public final Setting<Float> scaleSetting = this.addNumber("Scale", 1.0F, 0.5F, 2.0F, 0.05F);
   public final Setting<Boolean> totemsSetting = this.addBoolean("Totems", true);
   public final Setting<Boolean> deadSetting = this.addBoolean("Dead", true);
   public final Setting<Boolean> selfSetting = this.addBoolean("Self", true);
   public final Setting<Color> playerColorSetting = this.addColor("PlayerColor", Color.WHITE);
   public final Setting<Color> friendColorSetting = this.addColor("FriendColor", 85, 255, 85, 255);

   public NametagsModule() {
      super("Nametags", "Displays EarthHack-style player information and equipment.", Category.RENDER);
      nametagsModule = this;
      this.healthSetting.setParent(this.otherSetting);
      this.latencySetting.setParent(this.otherSetting);
      this.gamemodeSetting.setParent(this.otherSetting);
      this.handsSetting.setParent(this.itemsSetting);
      this.durabilitySetting.setParent(this.itemsSetting);
      this.barSetting.setParent(this.durabilitySetting);
      this.enchantsSetting.setParent(this.itemsSetting);
      this.nameSetting.setParent(this.itemsSetting);
      this.widthSetting.setParent(this.outlineSetting);
      this.healthSetting.setVisibility(this::healthVisibility);
      this.latencySetting.setVisibility(this::latencyVisibility);
      this.gamemodeSetting.setVisibility(this::gamemodeVisibility);
      this.handsSetting.setVisibility(this::handsVisibility);
      this.durabilitySetting.setVisibility(this::durabilityVisibility);
      this.barSetting.setVisibility(this::durabilityBarVisibility);
      this.enchantsSetting.setVisibility(this::enchantsVisibility);
      this.nameSetting.setVisibility(this::nameVisibility);
      this.widthSetting.setVisibility(this::widthVisibility);
      this.otherSetting.setDescription("Shows health, latency and gamemode information.");
      this.healthSetting.setDescription("Displays health and absorption.");
      this.latencySetting.setDescription("Displays the server latency in milliseconds.");
      this.gamemodeSetting.setDescription("Displays the target's gamemode prefix.");
      this.itemsSetting.setDescription("Displays armor and optionally held items above the label.");
      this.handsSetting.setDescription("Includes the main-hand and off-hand items.");
      this.durabilitySetting.setDescription("Displays each equipped item's remaining durability.");
      this.barSetting.setDescription("Displays a compact durability bar below each item.");
      this.enchantsSetting.setDescription("Displays compact enchantment names for equipped items.");
      this.nameSetting.setDescription("Displays the main-hand item name.");
      this.verticalSetting.setDescription("Rotates the label vertically with the camera.");
      this.backgroundSetting.setDescription("Background behind the text.");
      this.outlineSetting.setDescription("Text outline color.");
      this.widthSetting.setDescription("Outline width for compatible render paths.");
      this.shadowSetting.setDescription("Renders a text shadow.");
      this.scaleSetting.setDescription("Scales the label after EarthHack's distance scaling.");
      this.totemsSetting.setDescription("Displays tracked totem pops.");
      this.deadSetting.setDescription("Renders labels for dead players.");
      this.selfSetting.setDescription("Renders the local player's label in third person.");
      this.playerColorSetting.setDescription("Name color for non-friends.");
      this.friendColorSetting.setDescription("Name color for friends.");
   }

   private boolean widthVisibility(Float value) {
      return ((Color)this.outlineSetting.getValue()).getAlpha() > 0 && this.outlineSetting.isAvailable();
   }

   private boolean nameVisibility(Boolean value) {
      return (Boolean)this.itemsSetting.getValue() && this.itemsSetting.isAvailable();
   }

   private boolean enchantsVisibility(Boolean value) {
      return (Boolean)this.itemsSetting.getValue() && this.itemsSetting.isAvailable();
   }

   private boolean durabilityBarVisibility(Boolean value) {
      return (Boolean)this.itemsSetting.getValue() && this.itemsSetting.isAvailable() && (Boolean)this.durabilitySetting.getValue() && this.durabilitySetting.isAvailable();
   }

   private boolean durabilityVisibility(Boolean value) {
      return (Boolean)this.itemsSetting.getValue() && this.itemsSetting.isAvailable();
   }

   private boolean handsVisibility(Boolean value) {
      return (Boolean)this.itemsSetting.getValue() && this.itemsSetting.isAvailable();
   }

   private boolean gamemodeVisibility(Boolean value) {
      return (Boolean)this.otherSetting.getValue() && this.otherSetting.isAvailable();
   }

   private boolean latencyVisibility(Boolean value) {
      return (Boolean)this.otherSetting.getValue() && this.otherSetting.isAvailable();
   }

   private boolean healthVisibility(Boolean value) {
      return (Boolean)this.otherSetting.getValue() && this.otherSetting.isAvailable();
   }
}
