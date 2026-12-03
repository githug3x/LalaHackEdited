package lalahack.mod.modules.movement;

import bichi.event.system.Subscribe;
import net.minecraft.util.Hand;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.block.BlockState;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.PositionAndOnGround;
import net.minecraft.util.math.MathHelper;
import lalahack.api.events.lifecycle.ClientTickPostEvent;
import lalahack.mod.modules.support.Module;
import lalahack.mod.settings.enums.combat.rotation.rotation_mode.RotateMode_0164;
import lalahack.mod.settings.enums.combat.rotation.switching.general.SwitchMode_0231;
import lalahack.mod.settings.enums.ui.Category;
import lalahack.util.domain.common.game_state.RotateMode;
import lalahack.util.domain.movement.AimRotation;
import lalahack.util.misc.security.FeatureAccessGate;
import lalahack.util.types.enums.SwitchMode;
import lalahack.util.types.enums.SwitchResult;
import lalahack.util.types.settings.Setting;
public class TeleportModule extends Module {
   public static TeleportModule INSTANCE;
   public final Setting<Double> throwDelaySetting = this.addNumber("ThrowDelay", 100.0, 0.0, 2000.0, 10.0);
   public final Setting<Double> distanceSetting = this.addNumber("Distance", 20.0, 1.0, 30.0, 1.0);
   public final Setting<SwitchMode_0231> switchModeSetting = this.addEnum("SwitchMode", SwitchMode_0231.INVENTORY);
   public final Setting<RotateMode_0164> rotateModeSetting = this.addEnum("RotateMode", RotateMode_0164.SMOOTH);
   public final Setting<Boolean> chaseModeSetting = this.addBoolean("ChaseMode", true);
   public final Setting<Double> targetRangeSetting = this.addNumber("TargetRange", 25.0, 1.0, 50.0, 1.0);
   public final Setting<Double> minTDistanceSetting = this.addNumber("MinTDistance", 1.5, 0.0, 10.0, 0.1);
   public final Setting<Double> maxTDistanceSetting = this.addNumber("MaxTDistance", 3.2, 0.0, 10.0, 0.1);
   public final Setting<Boolean> maceOnlySetting = this.addBoolean("MaceOnly", true);
   private long timeValue;
   private boolean flagValue;
   private PlayerEntity chaseTarget;

   public TeleportModule() {
      super("Teleport", "Wind charge smart teleport.", Category.MOVEMENT);
      INSTANCE = this;
      this.targetRangeSetting.setVisibility(this::targetRangeVisibility);
      this.minTDistanceSetting.setVisibility(this::minTargetDistanceVisibility);
      this.maxTDistanceSetting.setVisibility(this::maxTargetDistanceVisibility);
      this.maceOnlySetting.setVisibility(this::maceOnlyVisibility);
   }

   @Override
   public void onEnable() {
      if (!FeatureAccessGate.isFeatureAllowed("teleport")) {
         this.syncState();
      } else if (isNotInGame()) {
         this.syncState();
      } else {
         this.flagValue = false;
         this.timeValue = 0L;
         this.chaseTarget = null;
         if ((Boolean)this.chaseModeSetting.getValue() && (!(Boolean)this.maceOnlySetting.getValue() || this.isHoldingMace())) {
            this.chaseTarget = this.findTargetPlayer();
         }

         if (!this.prepareWindCharge()) {
            this.syncState();
         } else {
            this.flagValue = true;
            this.timeValue = System.currentTimeMillis();
         }
      }
   }

   @Override
   public void onDisable() {
      this.flagValue = false;
      this.timeValue = 0L;
      this.chaseTarget = null;
   }

   @Subscribe
   public void onClientTickPostEvent(ClientTickPostEvent now) {
      if (!isNotInGame() && this.flagValue && this.timeValue != 0L) {
         if (System.currentTimeMillis() - this.timeValue >= ((Double)this.throwDelaySetting.getValue()).longValue()) {
            if (this.chaseTarget != null) {
               this.teleportToPlayer(this.chaseTarget);
            } else {
               this.teleportForward();
            }

            this.syncState();
         }
      }
   }

   private void teleportForward() {
      double value = (Double)this.distanceSetting.getValue();
      float value2 = mc.player.getYaw();
      double value3 = Math.toRadians((double)value2);
      double value4 = mc.player.getX() - Math.sin(value3) * value;
      double value5 = mc.player.getZ() + Math.cos(value3) * value;
      int index = mc.player.getBlockY();
      BlockPos pos = BlockPos.ofFloored(value4, (double)index, value5);
      BlockPos pos2 = null;
      double value6 = 1.7976931348623157E308;
      byte value7 = 3;
      byte value8 = 4;

      for (int i = -3; i <= value7; i++) {
         for (int j = -3; j <= value7; j++) {
            for (int k = value8; k >= -4; k--) {
               BlockPos pos3 = pos.add(i, k, j);
               if (this.canStandAt(pos3)) {
                  double value9 = pos3.toCenterPos().squaredDistanceTo(value4, (double)index, value5);
                  if (value9 < value6) {
                     value6 = value9;
                     pos2 = pos3;
                  }
               }
            }
         }
      }

      if (pos2 != null) {
         this.sendTeleportPacket(pos2);
      } else {
         BlockPos pos4 = this.findTeleportTarget(MathHelper.floor(value4), MathHelper.floor(value5), index + 3);
         if (pos4 != null) {
            this.sendTeleportPacket(pos4);
         }
      }
   }

   private void teleportToPlayer(PlayerEntity player) {
      if (player == null) {
         this.teleportForward();
      } else {
         BlockPos pos = player.getBlockPos();
         int index = mc.player.getBlockY();
         int index2 = pos.getY();
         double value = (Double)this.minTDistanceSetting.getValue() * (Double)this.minTDistanceSetting.getValue();
         double value2 = (Double)this.maxTDistanceSetting.getValue() * (Double)this.maxTDistanceSetting.getValue();
         BlockPos pos2 = null;
         BlockPos pos3 = null;
         BlockPos pos4 = null;
         int index3 = MathHelper.ceil((Double)this.distanceSetting.getValue());

         for (int i = -index3; i <= index3; i++) {
            for (int j = -index3; j <= index3; j++) {
               int index4 = pos.getX() + i;
               int index5 = pos.getZ() + j;
               double value3 = (double)(i * i + j * j);
               if (!(value3 < value) && !(value3 > value2)) {
                  for (int k = index2 + 3; k >= index2 - 4 && k >= mc.world.getBottomY(); k--) {
                     BlockPos pos5 = new BlockPos(index4, k, index5);
                     if (this.canStandAt(pos5)) {
                        if (k != index && lalahack.LaLaHack.holeManager != null && lalahack.LaLaHack.holeManager.isKnownHole(pos5)) {
                           if (pos2 == null) {
                              pos2 = pos5;
                           }
                           break;
                        }

                        if (k != index) {
                           if (pos3 == null) {
                              pos3 = pos5;
                           }
                        } else if (pos4 == null) {
                           pos4 = pos5;
                        }
                        break;
                     }
                  }
               }
            }
         }

         BlockPos pos6 = pos2 != null ? pos2 : (pos3 != null ? pos3 : pos4);
         if (pos6 != null) {
            this.sendTeleportPacket(pos6);
         } else {
            this.teleportForward();
         }
      }
   }

   private boolean canStandAt(BlockPos pos) {
      if (mc.world == null) {
         return false;
      } else {
         BlockState state = mc.world.getBlockState(pos);
         BlockState state2 = mc.world.getBlockState(pos.up());
         BlockState state3 = mc.world.getBlockState(pos.down());
         if (state3.getCollisionShape(mc.world, pos.down()).isEmpty()) {
            return false;
         } else {
            return !state.getCollisionShape(mc.world, pos).isEmpty() || !state2.getCollisionShape(mc.world, pos.up()).isEmpty()
               ? false
               : !state.isOf(Blocks.LAVA)
                  && !state.isOf(Blocks.FIRE)
                  && !state3.isOf(Blocks.LAVA)
                  && !state3.isOf(Blocks.MAGMA_BLOCK);
         }
      }
   }

   private BlockPos findTeleportTarget(int index, int index2, int index3) {

      for (int i = index3; i >= mc.world.getBottomY(); i--) {
         BlockPos pos = new BlockPos(index, i, index2);
         if (this.canStandAt(pos)) {
            return pos;
         }
      }

      return null;
   }

   private void sendTeleportPacket(BlockPos pos) {
      Vec3d vec = new Vec3d((double)pos.getX() + 0.5, (double)pos.getY(), (double)pos.getZ() + 0.5);
      mc.player.networkHandler.sendPacket(new net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.PositionAndOnGround(vec.x, vec.y, vec.z, false, mc.player.horizontalCollision));
      mc.player.setPosition(vec.x, vec.y, vec.z);
      mc.player.setVelocity(0.0, 0.0, 0.0);
   }

   private boolean isHoldingMace() {
      return mc.player.getMainHandStack().isOf(Items.MACE) || mc.player.getOffHandStack().isOf(Items.MACE);
   }

   private boolean prepareWindCharge() {
      int count = -1;
      if (mc.player.getOffHandStack().isOf(Items.WIND_CHARGE)) {
         count = 40;
      } else {
         for (int i = 0; i < 9; i++) {
            if (mc.player.getInventory().getStack(i).isOf(Items.WIND_CHARGE)) {
               count = i;
               break;
            }
         }

         if (count == -1) {
            for (int j = 9; j < 36; j++) {
               if (mc.player.getInventory().getStack(j).isOf(Items.WIND_CHARGE)) {
                  count = j;
                  break;
               }
            }
         }
      }

      if (count == -1) {
         return false;
      } else {
         boolean flag = count == 40;
         if (this.rotateModeSetting.getValue() != RotateMode_0164.NONE && lalahack.LaLaHack.rotationManager != null) {
            lalahack.LaLaHack.rotationManager
               .requestSyncRotationWithModeAndContext(new AimRotation(mc.player.getYaw(), 90.0F), 0, () -> this.throwWindChargeDownward(flag), this.getRotateMode(), this);
         } else {
            this.useWindCharge(flag);
         }

         return true;
      }
   }

   private void useWindCharge(boolean flag) {
      if (flag) {
         mc.interactionManager.interactItem(mc.player, Hand.OFF_HAND);
         mc.player.swingHand(Hand.OFF_HAND);
      } else if (this.switchModeSetting.getValue() == SwitchMode_0231.NONE) {
         mc.interactionManager.interactItem(mc.player, Hand.MAIN_HAND);
         mc.player.swingHand(Hand.MAIN_HAND);
      } else if (lalahack.LaLaHack.itemSwitchManager != null) {
         SwitchResult switchResult = lalahack.LaLaHack.itemSwitchManager.switchItem(TeleportModule::isWindChargeItem, this.getSwitchMode(), this);
         if (switchResult.isSuccess()) {
            try {
               mc.interactionManager.interactItem(mc.player, Hand.MAIN_HAND);
               mc.player.swingHand(Hand.MAIN_HAND);
            } finally {
               lalahack.LaLaHack.itemSwitchManager.revertSwitch(switchResult);
            }
         }
      }
   }

   private RotateMode getRotateMode() {
      return switch (this.rotateModeSetting.getValue()) {
         case NONE -> RotateMode.NONE;
         case SMOOTH -> RotateMode.SMOOTH;
         case ONTICK -> RotateMode.ONTICK;
         case C06 -> RotateMode.C06;
      };
   }

   private SwitchMode getSwitchMode() {
      return switch (this.switchModeSetting.getValue()) {
         case NONE -> SwitchMode.NONE;
         case NORMAL -> SwitchMode.NORMAL;
         case SILENT -> SwitchMode.SILENT;
         case INVENTORY -> SwitchMode.INVENTORY;
      };
   }
   private PlayerEntity findTargetPlayer() {
      PlayerEntity player = null;
      double value = (Double)this.targetRangeSetting.getValue() * (Double)this.targetRangeSetting.getValue();

      for (PlayerEntity player3 : mc.world.getPlayers()) {
         if (player3 != mc.player && player3.isAlive() && !player3.isSpectator() && (lalahack.LaLaHack.friendManager == null || !lalahack.LaLaHack.friendManager.isFriend(player3))) {
            double value2 = mc.player.squaredDistanceTo(player3);
            if (value2 <= value) {
               player = player3;
               value = value2;
            }
         }
      }

      return player;
   }

   private static boolean isWindChargeItem(ItemStack stack) {
      return stack.isOf(Items.WIND_CHARGE);
   }

   private void throwWindChargeDownward(boolean flag) {
      this.useWindCharge(flag);
   }

   private boolean maceOnlyVisibility(Boolean value) {
      return (Boolean)this.chaseModeSetting.getValue();
   }

   private boolean maxTargetDistanceVisibility(Double value) {
      return (Boolean)this.chaseModeSetting.getValue();
   }

   private boolean minTargetDistanceVisibility(Double value) {
      return (Boolean)this.chaseModeSetting.getValue();
   }

   private boolean targetRangeVisibility(Double value) {
      return (Boolean)this.chaseModeSetting.getValue();
   }
}
