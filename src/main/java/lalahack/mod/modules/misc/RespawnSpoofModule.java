package lalahack.mod.modules.misc;

import bichi.event.system.Subscribe;
import net.minecraft.network.packet.s2c.play.GameJoinS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerRespawnS2CPacket;
import net.minecraft.network.packet.c2s.play.ClientStatusC2SPacket;
import net.minecraft.network.packet.c2s.play.ClientStatusC2SPacket.Mode;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.Full;
import net.minecraft.network.packet.s2c.play.DeathMessageS2CPacket;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.network.ClientPlayerEntity;
import lalahack.api.events.lifecycle.ClientTickPostEvent;
import lalahack.api.events.world.PacketInboundEvent;
import lalahack.api.events.world.PacketSendEvent;
import lalahack.mod.modules.support.Module;
import lalahack.mod.settings.enums.ui.Category;
import lalahack.util.types.settings.Setting;
public class RespawnSpoofModule extends Module {
   public static RespawnSpoofModule INSTANCE;
   public final Setting<Boolean> autoRespawnSetting = this.addBoolean("AutoRespawn", false);
   public final Setting<Integer> respawnDelaySetting = this.addNumber("RespawnDelay", 5, 1, 20, 1);
   public final Setting<Integer> sendExtraPosSetting = this.addNumber("SendExtraPos", 10, 5, 20, 1);
   public final Setting<Integer> sendTickSetting = this.addNumber("SendTick", 18, 1, 100, 1);
   private volatile double ratio;
   private volatile double recordedY;
   private volatile double recordedZ;
   private volatile float amount;
   private volatile float recordedPitch;
   private volatile boolean flagValue;
   private volatile boolean recordedHorizontalCollision;
   private volatile boolean deathRecorded;
   private volatile boolean autoRespawnPending;
   private volatile boolean respawnRequested;
   private volatile int countValue;
   private volatile int extraPositionTicks;

   public RespawnSpoofModule() {
      super("RespawnSpoof", "Respawns at the death position by asserting death coords after respawn.", Category.MISC);
      INSTANCE = this;
      this.respawnDelaySetting.setVisibility(this::respawnDelayVisibility);
   }

   @Override
   public void onEnable() {
      this.resetOnWorldJoin();
   }

   @Override
   public void onDisable() {
      this.resetOnWorldJoin();
   }

   @Subscribe
   private void onPacketReceive(PacketInboundEvent event) {
      if (event.getPacket() instanceof GameJoinS2CPacket) {
         this.resetOnWorldJoin();
      } else if (event.getPacket() instanceof DeathMessageS2CPacket deathMessageS2CPacket) {
         ClientPlayerEntity clientPlayerEntity = mc.player;
         if (clientPlayerEntity != null && deathMessageS2CPacket.playerId() == clientPlayerEntity.getId()) {
            this.ratio = clientPlayerEntity.getX();
            this.recordedY = clientPlayerEntity.getY();
            this.recordedZ = clientPlayerEntity.getZ();
            this.amount = clientPlayerEntity.getYaw();
            this.recordedPitch = clientPlayerEntity.getPitch();
            this.flagValue = clientPlayerEntity.isOnGround();
            this.recordedHorizontalCollision = clientPlayerEntity.horizontalCollision;
            this.deathRecorded = true;
            this.autoRespawnPending = (Boolean)this.autoRespawnSetting.getValue();
            this.respawnRequested = false;
            this.countValue = 0;
            this.extraPositionTicks = 0;
         }
      } else {
         if (event.getPacket() instanceof PlayerRespawnS2CPacket && !this.deathRecorded && !this.respawnRequested && this.extraPositionTicks <= 0) {
            this.resetOnWorldJoin();
         }
      }
   }

   @Subscribe
   private void onPacketSend(PacketSendEvent event) {
      if (event.getPacket() instanceof ClientStatusC2SPacket clientStatusC2SPacket) {
         if (clientStatusC2SPacket.getMode() == net.minecraft.network.packet.c2s.play.ClientStatusC2SPacket.Mode.PERFORM_RESPAWN) {
            if (this.deathRecorded) {
               this.autoRespawnPending = false;
               this.respawnRequested = true;
               this.extraPositionTicks = (Integer)this.sendTickSetting.getValue();
            }
         }
      }
   }

   @Subscribe
   private void onClientTickPost(ClientTickPostEvent event) {
      if (!isNotInGame()) {
         if (this.autoRespawnPending && this.deathRecorded && !this.respawnRequested) {
            if (++this.countValue >= (Integer)this.respawnDelaySetting.getValue()) {
               this.countValue = 0;
               this.sendStatusPacket(new ClientStatusC2SPacket(net.minecraft.network.packet.c2s.play.ClientStatusC2SPacket.Mode.PERFORM_RESPAWN));
            }
         } else {
            if (this.respawnRequested && this.extraPositionTicks > 0) {
               this.sendExtraPositionPackets();
               this.extraPositionTicks--;
               if (this.extraPositionTicks <= 0) {
                  this.resetState();
               }
            }
         }
      }
   }

   private void sendExtraPositionPackets() {
      ClientPlayNetworkHandler clientPlayNetworkHandler = mc.getNetworkHandler();
      if (clientPlayNetworkHandler != null) {
         for (int i = 0; i < this.sendExtraPosSetting.getValue(); i++) {
            clientPlayNetworkHandler.sendPacket(new net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.Full(this.ratio, this.recordedY, this.recordedZ, this.amount, this.recordedPitch, this.flagValue, this.recordedHorizontalCollision));
         }
      }
   }

   private void sendStatusPacket(ClientStatusC2SPacket clientStatusC2SPacket) {
      ClientPlayNetworkHandler clientPlayNetworkHandler = mc.getNetworkHandler();
      if (clientPlayNetworkHandler != null) {
         clientPlayNetworkHandler.sendPacket(clientStatusC2SPacket);
      }
   }

   private void resetState() {
      this.deathRecorded = false;
      this.autoRespawnPending = false;
      this.respawnRequested = false;
      this.countValue = 0;
      this.extraPositionTicks = 0;
   }

   private void resetOnWorldJoin() {
      this.deathRecorded = false;
      this.autoRespawnPending = false;
      this.respawnRequested = false;
      this.countValue = 0;
      this.extraPositionTicks = 0;
   }

   private boolean respawnDelayVisibility(Integer integer) {
      return (Boolean)this.autoRespawnSetting.getValue();
   }
}
