package lalahack.mod.modules.render;

import bichi.event.system.Subscribe;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.network.packet.s2c.play.EntityStatusEffectS2CPacket;
import net.minecraft.network.packet.s2c.play.ClearTitleS2CPacket;
import net.minecraft.network.packet.s2c.play.TitleS2CPacket;
import net.minecraft.network.packet.s2c.play.TitleFadeS2CPacket;
import lalahack.api.events.lifecycle.ClientTickEvent;
import lalahack.api.events.world.PacketInboundEvent;
import lalahack.mod.modules.support.Module;
import lalahack.mod.settings.enums.ui.Category;
import lalahack.util.types.settings.Setting;
public class NoRenderModule extends Module {
   private static NoRenderModule noRenderModule;
   public final Setting<Boolean> potionsIconSetting = this.addBoolean("PotionsIcon", true);
   public final Setting<Boolean> portalSetting = this.addBoolean("Portal", true);
   public final Setting<Boolean> nauseaSetting = this.addBoolean("Nausea", true);
   public final Setting<Boolean> guiToastSetting = this.addBoolean("GuiToast", false);
   public final Setting<Boolean> fireOverlaySetting = this.addBoolean("FireOverlay", true);
   public final Setting<Boolean> waterOverlaySetting = this.addBoolean("WaterOverlay", true);
   public final Setting<Boolean> blockOverlaySetting = this.addBoolean("BlockOverlay", true);
   public final Setting<Boolean> hurtCamSetting = this.addBoolean("HurtCam", true);
   public final Setting<Boolean> totemSetting = this.addBoolean("Totem", true);
   public final Setting<Boolean> weatherSetting = this.addBoolean("Weather", false);
   public final Setting<Boolean> darknessSetting = this.addBoolean("Darkness", true);
   public final Setting<Boolean> fogSetting = this.addBoolean("Fog", false);
   public final Setting<Boolean> blindnessSetting = this.addBoolean("Blindness", true);
   public final Setting<Boolean> entityFireSetting = this.addBoolean("EntityFire", true);
   public final Setting<Boolean> invisibleSetting = this.addBoolean("Invisible", false);
   public final Setting<Boolean> potionsSetting = this.addBoolean("Potions", true);
   public final Setting<Boolean> xPSetting = this.addBoolean("XP", true);
   public final Setting<Boolean> arrowsSetting = this.addBoolean("Arrows", false);
   public final Setting<Boolean> eggsSetting = this.addBoolean("Eggs", false);
   public final Setting<Boolean> itemsSetting = this.addBoolean("Items", false);
   public final Setting<Boolean> armorPartsSetting = this.addBoolean("ArmorParts", true);
   public final Setting<Boolean> armorTrimSetting = this.addBoolean("ArmorTrim", true);
   public final Setting<Boolean> armorGlintSetting = this.addBoolean("ArmorGlint", true);
   public final Setting<Boolean> witherHeartsSetting = this.addBoolean("WitherHearts", true);
   public final Setting<Boolean> effectSetting = this.addBoolean("Effect", true);
   public final Setting<Boolean> guardianSetting = this.addBoolean("Guardian", true);
   public final Setting<Boolean> explosionsSetting = this.addBoolean("Explosions", true);
   public final Setting<Boolean> campFireSetting = this.addBoolean("CampFire", false);
   public final Setting<Boolean> fireworksSetting = this.addBoolean("Fireworks", true);
   public final Setting<Boolean> titleSetting = this.addBoolean("Title", false);
   public final Setting<Boolean> bossBarSetting = this.addBoolean("BossBar", true);
   public final Setting<Boolean> containerBgSetting = this.addBoolean("ContainerBg", true, "Disables dark background gradient when viewing inventory and containers.");
   public final Setting<Boolean> pauseMenuBgSetting = this.addBoolean("PauseMenuBg", false, "Disables dark background mask and texture in ESC pause menu.");

   public NoRenderModule() {
      super("NoRender", "Disables overlays, particles and entity visuals.", Category.RENDER);
      noRenderModule = this;
   }

   public static NoRenderModule getNoRenderModule() {
      return noRenderModule;
   }

   public static boolean isNoRenderActive() {
      return noRenderModule != null && noRenderModule.isEnabled();
   }

   public static boolean isSettingActive(Setting setting) {
      return isNoRenderActive() && (Boolean)setting.getValue();
   }

   public static boolean shouldHideContainerBackground() {
      return noRenderModule != null && isSettingActive(noRenderModule.containerBgSetting);
   }

   public static boolean shouldHidePauseMenuBackground() {
      return noRenderModule != null && isSettingActive(noRenderModule.pauseMenuBgSetting);
   }

   @Subscribe
   public void onClientTickEvent(ClientTickEvent event) {
      if (!isNotInGame()) {
         if (isSettingActive(this.darknessSetting) && mc.player.hasStatusEffect(StatusEffects.DARKNESS)) {
            mc.player.removeStatusEffectInternal(StatusEffects.DARKNESS);
         }
      }
   }

   @Subscribe
   public void onPacketInboundEvent(PacketInboundEvent event) {
      if (!isSettingActive(this.titleSetting)
         || !(event.getPacket() instanceof TitleS2CPacket) && !(event.getPacket() instanceof TitleFadeS2CPacket) && !(event.getPacket() instanceof ClearTitleS2CPacket)) {
         if (isSettingActive(this.darknessSetting)
            && event.getPacket() instanceof EntityStatusEffectS2CPacket entityStatusEffectS2CPacket
            && mc.player != null
            && entityStatusEffectS2CPacket.getEntityId() == mc.player.getId()
            && entityStatusEffectS2CPacket.getEffectId().equals(StatusEffects.DARKNESS)) {
            event.cancel();
         }
      } else {
         event.cancel();
      }
   }
}
