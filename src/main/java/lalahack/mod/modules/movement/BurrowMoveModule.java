package lalahack.mod.modules.movement;

import bichi.event.system.Subscribe;
import java.util.Random;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.util.math.Vec2f;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.PositionAndOnGround;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.LookAndOnGround;
import lalahack.api.events.lifecycle.ClientTickEvent;
import lalahack.api.events.world.PlayerMoveEvent;
import lalahack.mod.modules.support.Module;
import lalahack.mod.settings.enums.player.GodModeBypass;
import lalahack.mod.settings.enums.ui.Category;
import lalahack.util.types.settings.Setting;
public class BurrowMoveModule extends Module {
   public final Setting<Double> speedSetting = this.addNumber("Speed", 15.0, 0.0, 20.0, 1.0);
   public final Setting<Boolean> antiSlowFallingSetting = this.addBoolean("AntiSlowFalling", true);
   public final Setting<GodModeBypass> aSFModeSetting = this.addEnum("ASFMode", GodModeBypass.NCP_ALIGN);
   public final Setting<Double> aSFPushUpSetting = this.addNumber("ASFPushUp", 0.2, 0.01, 0.2, 0.001);
   public final Setting<Double> aSFPushDownSetting = this.addNumber("ASFPushDown", 0.2, 0.01, 0.2, 0.001);
   public final Setting<Integer> aSFPushDelaySetting = this.addNumber("ASFPushDelay", 8, 1, 50);
   public final Setting<Boolean> aSFExtraPacketsSetting = this.addBoolean("ASFExtraPackets", true);
   public final Setting<Double> aSFAlignYSetting = this.addNumber("ASFAlignY", 0.001, 0.001, 0.1, 1.0E-6);
   public final Setting<Boolean> aSFAutoJumpSetting = this.addBoolean("ASFAutoJump", true);
   public final Setting<Double> aSFJumpHeightSetting = this.addNumber("ASFJumpHeight", 0.11, 0.01, 0.42, 0.01);
   public final Setting<Boolean> aSFAutoSneakSetting = this.addBoolean("ASFAutoSneak", true);
   private boolean flagValue;
   private boolean burrowActive;
   private int countValue;
   private boolean packetSent;
   private Random random = new Random();

   public BurrowMoveModule() {
      super("BurrowMove", "Moves freely while inside a block.", Category.MOVEMENT);
      this.aSFModeSetting.setVisibility(this::aSFModeVisibility);
      this.aSFPushUpSetting.setVisibility(this::aSFPushUpVisibility);
      this.aSFPushDownSetting.setVisibility(this::aSFPushDownVisibility);
      this.aSFPushDelaySetting.setVisibility(this::aSFPushDelayVisibility);
      this.aSFExtraPacketsSetting.setVisibility(this::aSFExtraPacketsVisibility);
      this.aSFAlignYSetting.setVisibility(this::aSFAlignYVisibility);
      this.aSFAutoJumpSetting.setVisibility(this::aSFAutoJumpVisibility);
      this.aSFJumpHeightSetting.setVisibility(this::aSFJumpHeightVisibility);
      this.aSFAutoSneakSetting.setVisibility(this::aSFAutoSneakVisibility);
   }

   @Override
   public void onEnable() {
      this.flagValue = false;
      this.burrowActive = false;
      this.packetSent = false;
      this.countValue = 0;
      this.random = new Random();
   }

   @Override
   public void onDisable() {
      if (this.flagValue) {
         this.sendPositionPacket();
      }

      if (this.burrowActive) {
         this.setSneakPressed(false);
      }

      this.flagValue = false;
      this.packetSent = false;
      this.countValue = 0;
   }

   @Subscribe
   public void onPlayerMoveEvent(PlayerMoveEvent playerMoveEvent) {
      if (!isNotInGame() && this.isInsideBlock()) {
         double value = 0.002873 * (Double)this.speedSetting.getValue();
         Vec2f vec2f = mc.player.input.getMovementInput();
         double value2 = (double)vec2f.y;
         double value3 = (double)vec2f.x;
         double value4 = (double)mc.player.getYaw();
         if (value2 == 0.0 && value3 == 0.0) {
            playerMoveEvent.setX(0.0);
            playerMoveEvent.setZ(0.0);
         } else {
            if (value2 != 0.0 && value3 != 0.0) {
               value2 *= Math.sin(0.7853981633974483);
               value3 *= Math.cos(0.7853981633974483);
            }

            double value5 = Math.toRadians(value4);
            playerMoveEvent.setX(value2 * value * -Math.sin(value5) + value3 * value * Math.cos(value5));
            playerMoveEvent.setZ(value2 * value * Math.cos(value5) - value3 * value * -Math.sin(value5));
         }
      }
   }

   @Subscribe
   public void onClientTickEvent(ClientTickEvent event) {
      if (!isNotInGame() && (Boolean)this.antiSlowFallingSetting.getValue()) {
         if (mc.player.getStatusEffect(StatusEffects.SLOW_FALLING) != null && this.isInsideBlock()) {
            this.startBurrow();
         } else {
            this.stopBurrow();
         }

         if (this.burrowActive && !mc.options.sneakKey.isPressed()) {
            mc.options.sneakKey.setPressed(true);
         }
      }
   }

   @Override
   public String getPingText() {
      return this.antiSlowFallingSetting.getValue() && this.flagValue ? "ASF:" + this.aSFModeSetting.getValue() : null;
   }

   private void startBurrow() {
      if (!this.flagValue) {
         this.flagValue = true;
         this.countValue = 0;
         this.packetSent = false;
         if ((Boolean)this.aSFAutoSneakSetting.getValue()) {
            this.setSneakPressed(true);
         }

         if (this.aSFModeSetting.getValue() == GodModeBypass.SEND_OFFSET_PACKET) {
            this.sendPositionPacket();
            this.applyPushUpOffset();
            this.packetSent = true;
         }
      }

      if (this.aSFModeSetting.getValue() == GodModeBypass.SEND_OFFSET_PACKET) {
         if (this.packetSent && this.countValue++ >= (Integer)this.aSFPushDelaySetting.getValue()) {
            this.applyPushUpOffset();
            this.countValue = 0;
         }
      } else {
         this.tryAutoJump();
      }
   }

   private void stopBurrow() {
      if (this.flagValue) {
         this.sendPositionPacket();
         if ((Boolean)this.aSFAutoSneakSetting.getValue() && this.burrowActive) {
            this.setSneakPressed(false);
         }

         this.flagValue = false;
         this.packetSent = false;
      }

      this.countValue = 0;
   }

   private void tryAutoJump() {
      if ((Boolean)this.aSFAutoJumpSetting.getValue() && this.isMovementKeyPressed() && mc.player.isOnGround()) {
         mc.player
            .setVelocity(mc.player.getVelocity().x, (Double)this.aSFJumpHeightSetting.getValue(), mc.player.getVelocity().z);
      } else {
         double value = (Double)this.aSFAlignYSetting.getValue();
         double value2 = mc.player.getY();
         double value3 = Math.floor(value2 / value) * value;
         double value4 = value2 - value3;
         if (value4 > value * 0.6 && value4 < 0.05) {
            mc.player.setPosition(mc.player.getX(), value3, mc.player.getZ());
            this.sendPosition(mc.player.getX(), value3, mc.player.getZ(), mc.player.isOnGround());
         }
      }
   }

   private void applyPushUpOffset() {
      double value = mc.player.getX();
      double value2 = mc.player.getY();
      double value3 = mc.player.getZ();
      double value4 = (Double)this.aSFPushUpSetting.getValue();
      double value5 = (Double)this.aSFPushDownSetting.getValue();
      this.sendPosition(value, value2 + value4, value3, false);
      if (this.random.nextBoolean()) {
         mc.player
            .networkHandler
            .sendPacket(new net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.LookAndOnGround(mc.player.getYaw(), mc.player.getPitch(), false, mc.player.horizontalCollision));
      }

      this.sendPosition(value, value2 - value5, value3, true);
      if ((Boolean)this.aSFExtraPacketsSetting.getValue()) {
         int index = this.random.nextInt(3);

         for (int i = 0; i < index; i++) {
            double value6 = (this.random.nextDouble() - 0.5) * value4 * 0.3;
            double value7 = (this.random.nextDouble() - 0.5) * value4 * 0.3;
            double value8 = this.random.nextBoolean() ? this.random.nextDouble() * value4 * 0.5 : -this.random.nextDouble() * value5 * 0.3;
            boolean flag = this.random.nextDouble() < 0.3;
            this.sendPosition(value + value6, value2 + value8, value3 + value7, flag);
            if (this.random.nextFloat() < 0.4F) {
               mc.player
                  .networkHandler
                  .sendPacket(
                     new net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.LookAndOnGround(
                        mc.player.getYaw() + (this.random.nextFloat() - 0.5F) * 10.0F,
                        mc.player.getPitch() + (this.random.nextFloat() - 0.5F) * 10.0F,
                        flag,
                        mc.player.horizontalCollision
                     )
                  );
            }
         }
      }

      this.sendPosition(value, value2 - value5 * 0.2, value3, true);
   }

   private void sendPositionPacket() {
      if (!isNotInGame()) {
         this.sendPosition(
            mc.player.getX(), mc.player.getY(), mc.player.getZ(), mc.player.isOnGround()
         );
      }
   }

   private void sendPosition(double value, double value2, double value3, boolean flag) {
      if (mc.player != null && mc.player.networkHandler != null) {
         mc.player.networkHandler.sendPacket(new net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.PositionAndOnGround(value, value2, value3, flag, mc.player.horizontalCollision));
      }
   }

   private void setSneakPressed(boolean flag) {
      if (mc.options != null) {
         mc.options.sneakKey.setPressed(flag);
         this.burrowActive = flag;
      }
   }

   private boolean isInsideBlock() {
      return mc.world != null
         && mc.world.getBlockCollisions(mc.player, mc.player.getBoundingBox().contract(1.0E-7)).iterator().hasNext();
   }

   private boolean isMovementKeyPressed() {
      return mc.options.forwardKey.isPressed()
         || mc.options.backKey.isPressed()
         || mc.options.leftKey.isPressed()
         || mc.options.rightKey.isPressed();
   }

   private boolean isSendOffsetMode() {
      return (Boolean)this.antiSlowFallingSetting.getValue() && this.aSFModeSetting.getValue() == GodModeBypass.SEND_OFFSET_PACKET;
   }

   private boolean isNcpAlignMode() {
      return (Boolean)this.antiSlowFallingSetting.getValue() && this.aSFModeSetting.getValue() == GodModeBypass.NCP_ALIGN;
   }

   private boolean aSFAutoSneakVisibility(Boolean value) {
      return (Boolean)this.antiSlowFallingSetting.getValue();
   }

   private boolean aSFJumpHeightVisibility(Double value) {
      return this.isNcpAlignMode() && (Boolean)this.aSFAutoJumpSetting.getValue();
   }

   private boolean aSFAutoJumpVisibility(Boolean value) {
      return this.isNcpAlignMode();
   }

   private boolean aSFAlignYVisibility(Double value) {
      return this.isNcpAlignMode();
   }

   private boolean aSFExtraPacketsVisibility(Boolean value) {
      return this.isSendOffsetMode();
   }

   private boolean aSFPushDelayVisibility(Integer integer) {
      return this.isSendOffsetMode();
   }

   private boolean aSFPushDownVisibility(Double value) {
      return this.isSendOffsetMode();
   }

   private boolean aSFPushUpVisibility(Double value) {
      return this.isSendOffsetMode();
   }

   private boolean aSFModeVisibility(GodModeBypass godModeBypass) {
      return (Boolean)this.antiSlowFallingSetting.getValue();
   }
}
