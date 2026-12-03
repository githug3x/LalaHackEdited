package lalahack.mod.modules.render;

import bichi.event.system.Subscribe;
import java.awt.Color;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.world.GameMode;
import net.minecraft.util.math.Vec3d;
import net.minecraft.network.packet.s2c.play.PlayerListS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerListS2CPacket.Entry;
import net.minecraft.network.packet.s2c.play.PlayerListS2CPacket.Action;
import net.minecraft.network.packet.s2c.play.PlayerRemoveS2CPacket;
import lalahack.api.events.lifecycle.ClientTickEvent;
import lalahack.api.events.render.Render3DEvent;
import lalahack.api.events.world.PacketInboundEvent;
import lalahack.mod.commands.base.Command;
import lalahack.mod.modules.support.Module;
import lalahack.mod.settings.enums.ui.Category;
import lalahack.util.entity.player.PlayerSnapshot;
import lalahack.util.misc.render.LhColors;
import lalahack.util.render.effects.Render2DUtil;
import lalahack.util.types.settings.Setting;
public class LogESPModule extends Module {
   public static LogESPModule INSTANCE;
   public final Setting<Color> boxSetting = this.addColor("Box", 105, 216, 216, 255);
   public final Setting<Color> fillSetting = this.addColor("Fill", 98, 207, 216, 21);
   public final Setting<Color> textSetting = this.addColor("Text", 255, 255, 255, 255);
   public final Setting<Boolean> healthSetting = this.addBoolean("Health", true);
   public final Setting<Boolean> totemSetting = this.addBoolean("Totem", true);
   public final Setting<Boolean> messageSetting = this.addBoolean("Message", true);
   private final Map mapValue = new ConcurrentHashMap();
   private final Map<UUID, PlayerSnapshot> snapshotCache = new ConcurrentHashMap();

   public LogESPModule() {
      super("LogESP", "Renders boxes and labels at the positions where players logged out.", Category.RENDER);
      INSTANCE = this;
   }

   @Override
   public void onDisable() {
      this.mapValue.clear();
      this.snapshotCache.clear();
   }

   @Subscribe
   private void onClientTickEvent(ClientTickEvent event) {
      if (!isNotInGame()) {
         this.mapValue.clear();

         for (PlayerEntity player : mc.world.getPlayers()) {
            if (player != null && player != mc.player) {
               this.mapValue.put(player.getUuid(), player);
            }
         }
      }
   }

   @Subscribe
   private void onPacketInboundEvent(PacketInboundEvent event) {
      if (!isNotInGame()) {
         if (event.getPacket() instanceof PlayerListS2CPacket playerListS2CPacket) {
            if (playerListS2CPacket.getActions().contains(net.minecraft.network.packet.s2c.play.PlayerListS2CPacket.Action.ADD_PLAYER)) {
               for (net.minecraft.network.packet.s2c.play.PlayerListS2CPacket.Entry entry : playerListS2CPacket.getEntries()) {
                  if (entry.gameMode() != GameMode.SPECTATOR) {
                     PlayerSnapshot playerSnapshot = (PlayerSnapshot)this.snapshotCache.remove(entry.profileId());
                     if (playerSnapshot != null && (Boolean)this.messageSetting.getValue()) {
                        Command.notify(
                           "{white}%s {gray}logged back at {white}(%d, %d, %d).",
                           LhColors.constantValue,
                           new Object[]{
                              playerSnapshot.getLabel(),
                              Math.round(playerSnapshot.getVec().x),
                              Math.round(playerSnapshot.getVec().y),
                              Math.round(playerSnapshot.getVec().z)
                           }
                        );
                     }
                  }
               }
            }
         } else {
            if (event.getPacket() instanceof PlayerRemoveS2CPacket playerRemoveS2CPacket) {
               for (UUID uuid : playerRemoveS2CPacket.profileIds()) {
                  PlayerEntity player = (PlayerEntity)this.mapValue.get(uuid);
                  if (player != null && !this.snapshotCache.containsKey(uuid)) {
                     PlayerSnapshot playerSnapshot2 = PlayerSnapshot.capturePlayer(player);
                     this.snapshotCache.put(uuid, playerSnapshot2);
                     if ((Boolean)this.messageSetting.getValue()) {
                        Command.notify(
                           "{white}%s {gray}logged out at {white}(%d, %d, %d).",
                           LhColors.constantValue,
                           new Object[]{
                              playerSnapshot2.getLabel(),
                              Math.round(playerSnapshot2.getVec().x),
                              Math.round(playerSnapshot2.getVec().y),
                              Math.round(playerSnapshot2.getVec().z)
                           }
                        );
                     }
                  }
               }
            }
         }
      }
   }

   @Subscribe
   @Override
   public void onRender3D(Render3DEvent event) {
      if (!isNotInGame()) {
         for (PlayerSnapshot playerSnapshot : this.snapshotCache.values()) {
            if (((Color)this.fillSetting.getValue()).getAlpha() > 0) {
               Render2DUtil.drawBoxOutline(event.getMatrices(), playerSnapshot.getBox(), (Color)this.fillSetting.getValue());
            }

            if (((Color)this.boxSetting.getValue()).getAlpha() > 0) {
               Render2DUtil.drawBoxOutlineWithWidth(event.getMatrices(), playerSnapshot.getBox(), (Color)this.boxSetting.getValue(), 1.0F);
            }

            if (((Color)this.textSetting.getValue()).getAlpha() > 0) {
               Render2DUtil.drawText3D(
                  new Vec3d(playerSnapshot.getVec().x, playerSnapshot.getBox().maxY + 0.5, playerSnapshot.getVec().z),
                  this.buildDisplayName(playerSnapshot),
                  1.0F,
                  21.5F,
                  ((Color)this.textSetting.getValue()).getRGB(),
                  true
               );
            }
         }
      }
   }

   private String buildDisplayName(PlayerSnapshot playerSnapshot) {
      String text = playerSnapshot.getLabel();
      if ((Boolean)this.healthSetting.getValue()) {
         text = text + " " + Math.round(playerSnapshot.getAmount() + playerSnapshot.getAmount2());
      }

      if ((Boolean)this.totemSetting.getValue() && playerSnapshot.getCountValue() > 0) {
         text = text + " -" + playerSnapshot.getCountValue();
      }

      return text;
   }
}
