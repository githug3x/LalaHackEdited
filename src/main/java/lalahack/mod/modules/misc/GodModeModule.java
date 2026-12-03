package lalahack.mod.modules.misc;

import bichi.event.system.Subscribe;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.GameJoinS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerPositionLookS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerRespawnS2CPacket;
import net.minecraft.network.packet.c2s.play.TeleportConfirmC2SPacket;
import net.minecraft.network.packet.c2s.play.ClientStatusC2SPacket;
import net.minecraft.network.packet.c2s.play.ClientStatusC2SPacket.Mode;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.Full;
import net.minecraft.client.gui.screen.DeathScreen;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.network.ClientPlayerEntity;
import lalahack.api.events.lifecycle.ClientTickEvent;
import lalahack.api.events.world.PacketInboundEvent;
import lalahack.api.events.world.PacketSendEvent;
import lalahack.mod.modules.support.Module;
import lalahack.mod.settings.enums.ui.Category;
import lalahack.mod.settings.enums.ui.Keybind;
import lalahack.util.types.settings.Setting;
public class GodModeModule extends Module {
   public static GodModeModule INSTANCE;
   public final Setting<Boolean> autoRespawnSetting = this.addBoolean("AutoRespawn", false);
   public final Setting<Boolean> moveGhostSetting = this.addBoolean("MoveGhost", true);
   public final Setting<Integer> burstPacketsSetting = this.addNumber("BurstPackets", 1, 1, 50, 1);
   public final Setting<Boolean> cancelTeleportSetting = this.addBoolean("CancelTeleport", true);
   public final Setting<Keybind> exitGhostSetting = this.addKeybind("ExitGhost", Keybind.createKeybind(71));
   private double ratio;
   private double capturedY;
   private double capturedZ;
   private double anchorX;
   private double anchorY;
   private double anchorZ;
   private boolean flagValue = false;
   private boolean deathHandled = false;
   private boolean ghostMode = false;
   private boolean autoRespawnRequested = false;
   private int countValue = -1;

   public GodModeModule() {
      super("GodMode", "Continuously floods offset position packets (+1337 X/Z) upon death.", Category.MISC);
      INSTANCE = this;
   }

   @Override
   public void onEnable() {
      this.resetState();
   }

   @Override
   public void onDisable() {
      this.triggerRespawn();
   }

   @Subscribe
   public void onClientTickEvent(ClientTickEvent event) {
      if (!isNotInGame()) {
         ClientPlayerEntity clientPlayerEntity = mc.player;
         if (clientPlayerEntity != null) {
            if (clientPlayerEntity.age >= 20) {
               boolean flag = mc.currentScreen instanceof DeathScreen || !clientPlayerEntity.isAlive() && clientPlayerEntity.getHealth() <= 0.0F;
               if (flag && !this.deathHandled && !this.ghostMode && !this.autoRespawnRequested) {
                  this.capturePosition(clientPlayerEntity);
                  this.deathHandled = true;
                  this.sendMovementPacket();
                  if ((Boolean)this.autoRespawnSetting.getValue()) {
                     this.sendRawPacket(new ClientStatusC2SPacket(net.minecraft.network.packet.c2s.play.ClientStatusC2SPacket.Mode.PERFORM_RESPAWN));
                     this.autoRespawnRequested = true;
                  }
               }
            }

            if (this.ghostMode && this.exitGhostSetting.getValue() != null && ((Keybind)this.exitGhostSetting.getValue()).isPressed()) {
               this.performFakeRespawn();
            } else {
               if (this.flagValue && (this.deathHandled || this.autoRespawnRequested || this.ghostMode)) {
                  this.sendMovementPacket();
               }

               if (this.ghostMode) {
                  this.applyLocalPosition(this.anchorX, this.anchorY, this.anchorZ);
                  if ((Boolean)this.moveGhostSetting.getValue()) {
                     this.updateAnchorByInput();
                  }
               }
            }
         }
      }
   }

   @Subscribe
   public void onPacketInboundEvent(PacketInboundEvent event) {
      if (event.getPacket() instanceof GameJoinS2CPacket) {
         this.resetState();
      } else if (!isNotInGame()) {
         if (event.getPacket() instanceof PlayerRespawnS2CPacket) {
            if (!this.flagValue || !this.deathHandled && !this.autoRespawnRequested) {
               if (!this.deathHandled && !this.autoRespawnRequested && !this.ghostMode) {
                  this.resetState();
               }
            } else {
               this.sendMovementPacket();
            }
         }

         if (event.getPacket() instanceof PlayerPositionLookS2CPacket playerPositionLookS2CPacket && (this.autoRespawnRequested || this.ghostMode || this.deathHandled) && (Boolean)this.cancelTeleportSetting.getValue()) {
            this.countValue = playerPositionLookS2CPacket.teleportId();
            event.cancel();
            this.ghostMode = true;
            this.autoRespawnRequested = false;
            this.deathHandled = false;
            this.sendMovementPacket();
            this.applyLocalPosition(this.anchorX, this.anchorY, this.anchorZ);
            mc.execute(GodModeModule::dismissDeathScreen);
         }
      }
   }

   @Subscribe
   public void onPacketSendEvent(PacketSendEvent event) {
      if (!isNotInGame()) {
         if (event.getPacket() instanceof ClientStatusC2SPacket clientStatusC2SPacket && clientStatusC2SPacket.getMode() == net.minecraft.network.packet.c2s.play.ClientStatusC2SPacket.Mode.PERFORM_RESPAWN) {
            if (!this.flagValue && mc.player != null) {
               this.capturePosition(mc.player);
            }

            this.deathHandled = true;
            this.autoRespawnRequested = true;
            this.sendMovementPacket();
         }

         if (event.getPacket() instanceof TeleportConfirmC2SPacket && this.ghostMode && (Boolean)this.cancelTeleportSetting.getValue()) {
            event.cancel();
         }
      }
   }

   private void sendMovementPacket() {
      ClientPlayNetworkHandler clientPlayNetworkHandler = mc.getNetworkHandler();
      if (clientPlayNetworkHandler != null && mc.player != null && this.flagValue) {
         double value = this.ratio + 1337.0;
         double value2 = this.capturedY;
         double value3 = this.capturedZ + 1337.0;
         int index = (Integer)this.burstPacketsSetting.getValue();

         for (int i = 0; i < index; i++) {
            clientPlayNetworkHandler.sendPacket(
               new net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.Full(value, value2, value3, mc.player.getYaw(), mc.player.getPitch(), true, mc.player.horizontalCollision)
            );
         }
      }
   }

   private void capturePosition(ClientPlayerEntity clientPlayerEntity) {
      this.ratio = clientPlayerEntity.getX();
      this.capturedY = clientPlayerEntity.getY();
      this.capturedZ = clientPlayerEntity.getZ();
      this.anchorX = this.ratio;
      this.anchorY = this.capturedY;
      this.anchorZ = this.capturedZ;
      this.flagValue = true;
   }

   private void performFakeRespawn() {
      ClientPlayNetworkHandler clientPlayNetworkHandler = mc.getNetworkHandler();
      if (mc.player != null && clientPlayNetworkHandler != null) {
         int index = this.countValue;
         double value = this.anchorX;
         double value2 = this.anchorY;
         double value3 = this.anchorZ;
         this.resetState();
         if (index != -1) {
            clientPlayNetworkHandler.sendPacket(new TeleportConfirmC2SPacket(index));

            for (int i = 0; i < 3; i++) {
               clientPlayNetworkHandler.sendPacket(
                  new net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.Full(
                     value, value2, value3, mc.player.getYaw(), mc.player.getPitch(), true, mc.player.horizontalCollision
                  )
               );
            }
         }

         this.applyLocalPosition(value, value2, value3);
      } else {
         this.resetState();
      }
   }

   private void triggerRespawn() {
      this.performFakeRespawn();
   }

   private void applyLocalPosition(double value, double value2, double value3) {
      if (mc.player != null) {
         mc.player.setPosition(value, value2, value3);
         mc.player.setVelocity(0.0, 0.0, 0.0);
         mc.player.fallDistance = 0.0;
         mc.player.lastX = value;
         mc.player.lastY = value2;
         mc.player.lastZ = value3;
         mc.player.setOnGround(true);
      }
   }

   private void updateAnchorByInput() {
      if (mc.player != null) {
         float value = mc.player.getYaw();
         double value2 = Math.toRadians((double)value);
         double value3 = 0.2;
         if (mc.options.forwardKey.isPressed()) {
            this.anchorX = this.anchorX - Math.sin(value2) * value3;
            this.anchorZ = this.anchorZ + Math.cos(value2) * value3;
         }

         if (mc.options.backKey.isPressed()) {
            this.anchorX = this.anchorX + Math.sin(value2) * value3;
            this.anchorZ = this.anchorZ + Math.cos(value2) * value3;
         }

         if (mc.options.leftKey.isPressed()) {
            this.anchorX = this.anchorX + Math.cos(value2) * value3;
            this.anchorZ = this.anchorZ + Math.sin(value2) * value3;
         }

         if (mc.options.rightKey.isPressed()) {
            this.anchorX = this.anchorX - Math.cos(value2) * value3;
            this.anchorZ = this.anchorZ - Math.sin(value2) * value3;
         }

         if (mc.options.jumpKey.isPressed()) {
            this.anchorY += value3;
         }

         if (mc.options.sneakKey.isPressed()) {
            this.anchorY -= value3;
         }
      }
   }

   private void sendPositionPacket(double value, double value2, double value3) {
      ClientPlayNetworkHandler clientPlayNetworkHandler = mc.getNetworkHandler();
      if (clientPlayNetworkHandler != null && mc.player != null) {
         clientPlayNetworkHandler.sendPacket(
            new net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.Full(value, value2, value3, mc.player.getYaw(), mc.player.getPitch(), true, mc.player.horizontalCollision)
         );
      }
   }

   private void sendRawPacket(Packet packet) {
      ClientPlayNetworkHandler clientPlayNetworkHandler = mc.getNetworkHandler();
      if (clientPlayNetworkHandler != null) {
         clientPlayNetworkHandler.sendPacket(packet);
      }
   }

   private void resetState() {
      this.deathHandled = false;
      this.ghostMode = false;
      this.autoRespawnRequested = false;
      this.flagValue = false;
      this.countValue = -1;
      this.anchorX = this.anchorY = this.anchorZ = 0.0;
      this.ratio = this.capturedY = this.capturedZ = 0.0;
   }

   public boolean isFlagValue3() {
      return this.ghostMode;
   }

   private static void dismissDeathScreen() {
      if (mc.currentScreen instanceof DeathScreen) {
         mc.setScreen(null);
      }
   }
}
