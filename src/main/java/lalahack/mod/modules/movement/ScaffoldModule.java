package lalahack.mod.modules.movement;

import bichi.event.system.Subscribe;
import net.minecraft.util.Hand;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec2f;
import net.minecraft.util.math.Vec3d;
import lalahack.api.events.lifecycle.ClientTickEvent;
import lalahack.api.events.world.PlayerMoveEvent;
import lalahack.mod.modules.client.AntiCheatModule;
import lalahack.mod.modules.support.Module;
import lalahack.mod.settings.enums.combat.rotation.rotation_mode.RotateMode18;
import lalahack.mod.settings.enums.combat.rotation.switching.general.SwitchMode15;
import lalahack.mod.settings.enums.combat.rotation.switching.rotation.RotateModeSwitchMap7;
import lalahack.mod.settings.enums.ui.Category;
import lalahack.util.domain.common.game_state.RotateMode;
import lalahack.util.domain.movement.AimRotation;
import lalahack.util.domain.world.BlockUtil;
import lalahack.util.types.enums.SwitchMode;
import lalahack.util.types.settings.Setting;
public class ScaffoldModule extends Module {
   private static ScaffoldModule scaffoldModule;
   public final Setting<Boolean> towerSetting = this.addBoolean("Tower", true);
   public final Setting<Boolean> packetPlaceSetting = this.addBoolean("PacketPlace", false);
   public final Setting<Boolean> safeWalkSetting = this.addBoolean("SafeWalk", false);
   public final Setting<Boolean> rotateSetting = this.addBoolean("Rotate", true);
   public final Setting<RotateMode18> rotateModeSetting = this.addEnum("RotateMode", RotateMode18.SMOOTH);
   public final Setting<SwitchMode15> switchModeSetting = this.addEnum("SwitchMode", SwitchMode15.INVENTORY);
   public final Setting<Boolean> yawStepSetting = this.addBoolean("YawStep", false);
   public final Setting<Boolean> onlyLookingSetting = this.addBoolean("OnlyLooking", true);
   public final Setting<Double> fovSetting = this.addNumber("Fov", 20.0, 5.0, 360.0, 1.0);
   public final Setting<Integer> prioritySetting = this.addNumber("Priority", 10, 0, 100);
   private BlockPos blockPos;

   public ScaffoldModule() {
      super("Scaffold", "Places blocks below you with fast motion tower.", Category.MOVEMENT);
      scaffoldModule = this;
      this.rotateModeSetting.setVisibility(this::rotateModeVisible);
      this.yawStepSetting.setVisibility(this::yawStepVisible);
      this.onlyLookingSetting.setVisibility(this::onlyLookingVisible);
      this.fovSetting.setVisibility(this::fovVisible);
      this.prioritySetting.setVisibility(this::priorityVisible);
   }

   @Override
   public int getEventPriority(Class type) {
      return type == PlayerMoveEvent.class ? -100 : 0;
   }

   @Override
   public void onEnable() {
      if (lalahack.LaLaHack.rotationManager != null) {
         lalahack.LaLaHack.rotationManager.cancel(this);
      }

      this.blockPos = null;
   }

   @Override
   public void onDisable() {
      if (lalahack.LaLaHack.rotationManager != null) {
         lalahack.LaLaHack.rotationManager.cancel(this);
      }

      this.blockPos = null;
      if (lalahack.LaLaHack.itemSwitchManager != null) {
         lalahack.LaLaHack.itemSwitchManager.processQueue();
      }
   }

   @Subscribe
   public void onClientTickScaffold(ClientTickEvent event) {
      if (!isNotInGame() && mc.interactionManager != null) {
         this.applyTowerJump();
         int index = this.findBlockSlot();
         if (index < 0) {
            if (lalahack.LaLaHack.rotationManager != null) {
               lalahack.LaLaHack.rotationManager.cancel(this);
            }
         } else {
            BlockPos pos = mc.player.getBlockPos().down();
            Direction dir = null;
            BlockPos pos2 = pos;
            if (!BlockUtil.isPlaceable(pos, false)) {
               dir = this.getMoveDirection();
               if (dir == null) {
                  return;
               }

               pos2 = pos.offset(dir);
               if (!BlockUtil.isPlaceable(pos2, false)) {
                  return;
               }
            }

            Direction dir2 = dir != null && !pos2.equals(pos) ? BlockUtil.resolvePlaceDirection(pos2, dir.getOpposite(), 6.0) : BlockUtil.findDirection(pos2);
            if (dir2 != null && mc.world.getBlockState(pos2.offset(dir2)).isReplaceable()) {
               dir2 = null;
            }

            if (dir2 != null) {
               Vec3d vec = pos2.offset(dir2)
                  .toCenterPos()
                  .add((double)(-dir2.getOffsetX()) * 0.5, (double)(-dir2.getOffsetY()) * 0.5, (double)(-dir2.getOffsetZ()) * 0.5);
               this.blockPos = pos2;
               if (!(Boolean)this.yawStepSetting.getValue()
                  || !(Boolean)this.onlyLookingSetting.getValue()
                  || lalahack.LaLaHack.rotationManager == null
                  || lalahack.LaLaHack.rotationManager.isRotationWithinThreshold(AimRotation.fromVec(vec), ((Double)this.fovSetting.getValue()).floatValue())) {
                  BlockPos placePos = pos2; Direction placeSide = dir2; Runnable action = () -> this.placeBlockAtCallback(placePos, placeSide);
                  if (!(Boolean)this.rotateSetting.getValue()) {
                     action.run();
                  } else {
                     RotateMode18 rotateMode18 = this.resolveRotateMode();
                     if (rotateMode18 == RotateMode18.C06) {
                        lalahack.LaLaHack.rotationManager.rotateOnTick(AimRotation.fromVec(vec), (Integer)this.prioritySetting.getValue(), action);
                     } else if (rotateMode18 != RotateMode18.SMOOTH && rotateMode18 != RotateMode18.ONTICK) {
                        action.run();
                     } else {
                        lalahack.LaLaHack.rotationManager
                           .rotate(
                              AimRotation.fromVec(vec), (Integer)this.prioritySetting.getValue(), action, rotateMode18.toRotateMode(), this, () -> this.isPendingPlacement(placePos)
                           );
                     }
                  }
               }
            }
         }
      }
   }

   @Subscribe
   public void onPlayerMove(PlayerMoveEvent playerMoveEvent) {
      if ((Boolean)this.safeWalkSetting.getValue()
         && !isNotInGame()
         && mc.player.isOnGround()
         && !mc.options.jumpKey.isPressed()
         && playerMoveEvent.getVec() != null) {
         playerMoveEvent.setVec(this.applySafeWalk(playerMoveEvent.getVec()));
      }
   }

   private void placeBlockAt(BlockPos pos, Direction dir) {
      if (!isNotInGame() && mc.interactionManager != null && BlockUtil.isPlaceable(pos, false)) {
         SwitchMode switchMode = this.resolveSwitchMode();
         if (lalahack.LaLaHack.itemSwitchManager != null && lalahack.LaLaHack.itemSwitchManager.canSwitch(this::isBlockItem, switchMode)) {
            try {
               BlockUtil.tryPlaceBlock(pos, false, Hand.MAIN_HAND, (Boolean)this.packetPlaceSetting.getValue(), dir);
            } finally {
               lalahack.LaLaHack.itemSwitchManager.processQueue();
            }
         }
      }
   }

   private void applyTowerJump() {
      if (this.isTowering()) {
         if (mc.player.isOnGround()) {
            mc.player.setVelocity(mc.player.getVelocity().x, 0.42, mc.player.getVelocity().z);
         } else if (mc.player.getVelocity().y < 0.1) {
            mc.player.setVelocity(mc.player.getVelocity().x, -0.3, mc.player.getVelocity().z);
         }
      }
   }

   private boolean isTowering() {
      return (Boolean)this.towerSetting.getValue() && mc.options.jumpKey.isPressed() && !this.hasMovementInput();
   }

   public static boolean isTowerActive() {
      ScaffoldModule scaffoldModule2 = scaffoldModule;
      return scaffoldModule2 != null && scaffoldModule2.isEnabled() && !isNotInGame() && scaffoldModule2.isTowering();
   }

   private boolean isPendingBlock(BlockPos pos) {
      return pos != null && pos.equals(this.blockPos) && BlockUtil.isPlaceable(pos, false);
   }

   private int findBlockSlot() {
      for (int i = 0; i < 36; i++) {
         ItemStack stack = mc.player.getInventory().getStack(i);
         if (this.isBlockItem(stack)) {
            return i;
         }
      }

      return -1;
   }

   private boolean isBlockItem(ItemStack stack) {
      return stack != null && stack.getItem() instanceof BlockItem;
   }

   private boolean hasMovementInput() {
      Vec2f vec2f = mc.player.input.getMovementInput();
      return vec2f.x != 0.0F || vec2f.y != 0.0F;
   }

   private Direction getMoveDirection() {
      Vec2f vec2f = mc.player.input.getMovementInput();
      if (vec2f.x == 0.0F && vec2f.y == 0.0F) {
         return null;
      } else {
         double value = Math.toRadians((double)mc.player.getYaw());
         double value2 = (double)vec2f.y * -Math.sin(value) + (double)vec2f.x * Math.cos(value);
         double value3 = (double)vec2f.y * Math.cos(value) + (double)vec2f.x * Math.sin(value);
         if (Math.abs(value2) >= Math.abs(value3)) {
            return value2 >= 0.0 ? Direction.EAST : Direction.WEST;
         } else {
            return value3 >= 0.0 ? Direction.SOUTH : Direction.NORTH;
         }
      }
   }

   private Vec3d applySafeWalk(Vec3d vec) {
      double value = vec.x;
      double value2 = vec.z;
      double value3 = 0.05;

      while (value != 0.0 && !this.hasCollisionAt(value, 0.0)) {
         double value4 = Math.copySign(Math.max(0.0, Math.abs(value) - value3), value);
         if (value4 == value) {
            break;
         }

         value = value4;
      }

      while (value2 != 0.0 && !this.hasCollisionAt(0.0, value2)) {
         double value5 = Math.copySign(Math.max(0.0, Math.abs(value2) - value3), value2);
         if (value5 == value2) {
            break;
         }

         value2 = value5;
      }

      while (value != 0.0 && value2 != 0.0 && !this.hasCollisionAt(value, value2)) {
         double value6 = Math.copySign(Math.max(0.0, Math.abs(value) - value3), value);
         double value7 = Math.copySign(Math.max(0.0, Math.abs(value2) - value3), value2);
         if (value6 == value && value7 == value2) {
            break;
         }

         value = value6;
         value2 = value7;
      }

      return new Vec3d(value, vec.y, value2);
   }

   private boolean hasCollisionAt(double value, double value2) {
      Box box = mc.player.getBoundingBox().offset(value, 0.0, value2).offset(0.0, -0.08, 0.0);
      return mc.world.getBlockCollisions(mc.player, box).iterator().hasNext();
   }

   private RotateMode18 resolveRotateMode() {
      RotateMode18 rotateMode18 = (RotateMode18)this.rotateModeSetting.getValue();
      if (rotateMode18 != RotateMode18.DEFAULT) {
         return rotateMode18;
      } else {
         AntiCheatModule antiCheatModule = AntiCheatModule.getInstance();
         if (antiCheatModule == null) {
            return RotateMode18.NONE;
         } else {
            return switch (RotateModeSwitchMap7.intArray[((RotateMode)antiCheatModule.rotateModeSetting.getValue()).ordinal()]) {
               case 1 -> RotateMode18.SMOOTH;
               case 2 -> RotateMode18.ONTICK;
               case 3 -> RotateMode18.C06;
               case 4 -> RotateMode18.NONE;
               default -> throw new MatchException(null, null);
            };
         }
      }
   }

   private SwitchMode resolveSwitchMode() {
      SwitchMode15 switchMode15 = (SwitchMode15)this.switchModeSetting.getValue();
      if (switchMode15 != SwitchMode15.DEFAULT) {
         return switchMode15.toSwitchMode();
      } else {
         AntiCheatModule antiCheatModule = AntiCheatModule.getInstance();
         return antiCheatModule == null ? SwitchMode.NONE : (SwitchMode)antiCheatModule.switchModeSetting.getValue();
      }
   }

   private boolean isPendingPlacement(BlockPos pos) {
      return this.isPendingBlock(pos);
   }

   private void placeBlockAtCallback(BlockPos pos, Direction dir) {
      this.placeBlockAt(pos, dir);
   }

   private boolean priorityVisible(Integer integer) {
      return (Boolean)this.rotateSetting.getValue();
   }

   private boolean fovVisible(Double value) {
      return (Boolean)this.rotateSetting.getValue() && (Boolean)this.yawStepSetting.getValue() && (Boolean)this.onlyLookingSetting.getValue();
   }

   private boolean onlyLookingVisible(Boolean value) {
      return (Boolean)this.rotateSetting.getValue() && (Boolean)this.yawStepSetting.getValue();
   }

   private boolean yawStepVisible(Boolean value) {
      return (Boolean)this.rotateSetting.getValue();
   }

   private boolean rotateModeVisible(RotateMode18 rotateMode18) {
      return (Boolean)this.rotateSetting.getValue();
   }
}
