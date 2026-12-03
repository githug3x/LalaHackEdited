package lalahack.mod.modules.player;

import bichi.event.system.Subscribe;
import net.minecraft.util.Hand;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.component.type.PotionContentsComponent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Box;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.network.packet.c2s.play.CloseHandledScreenC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractItemC2SPacket;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.screen.GameMenuScreen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.component.DataComponentTypes;
import lalahack.api.events.lifecycle.ClientTickEvent;
import lalahack.mod.modules.client.AntiCheatModule;
import lalahack.mod.modules.support.Module;
import lalahack.mod.settings.enums.combat.rotation.rotation_mode.RotateMode4;
import lalahack.mod.settings.enums.ui.Category;
import lalahack.util.domain.common.game_state.RotateMode;
import lalahack.util.domain.movement.AimRotation;
import lalahack.util.types.enums.DirectionRotateSwitchMap;
import lalahack.util.types.enums.SwitchMode;
import lalahack.util.types.helpers.StopwatchTimer;
import lalahack.util.types.settings.Setting;
public class AutoPotModule extends Module {
   public final Setting<Double> delaySetting = this.addNumber("Delay", 0.3, 0.0, 60.0, 0.1);
   public final Setting<Boolean> speedSetting = this.addBoolean("Speed", false);
   public final Setting<Boolean> resistanceSetting = this.addBoolean("Resistance", true);
   public final Setting<Boolean> strengthSetting = this.addBoolean("Strength", false);
   public final Setting<Boolean> slowFallingSetting = this.addBoolean("SlowFalling", false);
   public final Setting<Double> frontTickSetting = this.addNumber("FrontTick", 30.0, 1.0, 100.0, 1.0);
   public final Setting<Boolean> usingPauseSetting = this.addBoolean("UsingPause", false);
   public final Setting<Boolean> onlyGroundSetting = this.addBoolean("OnlyGround", true);
   public final Setting<Double> groundRangeSetting = this.addNumber("GroundRange", 2.5, 0.0, 10.0, 0.1);
   public final Setting<Boolean> inventorySwapSetting = this.addBoolean("InventorySwap", true);
   public final Setting<Boolean> fuckScreenSetting = this.addBoolean("FuckScreen", true);
   public final Setting<Boolean> delayCastSetting = this.addBoolean("DelayCast", false);
   public final Setting<Double> castDelaySetting = this.addNumber("CastDelay", 2.0, 1.0, 10.0, 1.0);
   public final Setting<Boolean> smartPitchSetting = this.addBoolean("SmartPitch", true);
   public final Setting<RotateMode4> rotateModeSetting = this.addEnum("RotateMode", RotateMode4.SMOOTH);
   private final StopwatchTimer stopwatch = new StopwatchTimer();
   private RegistryEntry registryEntry;
   private int countValue;
   private boolean flagValue;
   private boolean throwQueued;

   public AutoPotModule() {
      super("AutoPot", "Automatically throws splash potions.", Category.PLAYER);
      this.groundRangeSetting.setParent(this.onlyGroundSetting);
      this.castDelaySetting.setParent(this.delayCastSetting);
   }

   @Override
   public int getEventPriority(Class type) {
      return type == ClientTickEvent.class ? 1000 : 0;
   }

   @Override
   public void onDisable() {
      this.registryEntry = null;
      this.countValue = 0;
      this.flagValue = false;
      this.throwQueued = false;
      if (lalahack.LaLaHack.rotationManager != null) {
         lalahack.LaLaHack.rotationManager.cancel(this);
      }

      if (lalahack.LaLaHack.itemSwitchManager != null) {
         lalahack.LaLaHack.itemSwitchManager.processQueue();
      }
   }

   @Subscribe
   public void onClientTickEvent(ClientTickEvent event) {
      if (!isNotInGame()) {
         this.flagValue = false;
         if (this.registryEntry != null) {
            this.flagValue = true;
            if (!this.throwQueued) {
               if (this.countValue > 0) {
                  this.countValue--;
               } else if (!(Boolean)this.onlyGroundSetting.getValue() || this.isThrowAllowedOnGround()) {
                  this.queueThrowPotion(this.registryEntry);
               }
            }
         } else if (this.stopwatch.hasElapsed((long)((Double)this.delaySetting.getValue() * 1000.0))) {
            if (this.isScreenUsable()) {
               if (!(Boolean)this.onlyGroundSetting.getValue() || this.isThrowAllowedOnGround()) {
                  if (!(Boolean)this.usingPauseSetting.getValue() || !mc.player.isUsingItem()) {
                     if (!(Boolean)this.resistanceSetting.getValue() || !this.shouldRefreshEffect(StatusEffects.RESISTANCE, true, 2) || !this.tryThrowPotion(StatusEffects.RESISTANCE)) {
                        if (!(Boolean)this.speedSetting.getValue()
                           || !this.shouldRefreshEffect(StatusEffects.SPEED, false, 0)
                           || !this.tryThrowPotion(StatusEffects.SPEED)) {
                           if (!(Boolean)this.strengthSetting.getValue()
                              || !this.shouldRefreshEffect(StatusEffects.STRENGTH, false, 0)
                              || !this.tryThrowPotion(StatusEffects.STRENGTH)) {
                              if ((Boolean)this.slowFallingSetting.getValue() && this.shouldRefreshEffect(StatusEffects.SLOW_FALLING, false, 0)) {
                                 this.tryThrowPotion(StatusEffects.SLOW_FALLING);
                              }
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private boolean shouldRefreshEffect(RegistryEntry registryEntry2, boolean flag, int index) {
      StatusEffectInstance statusEffectInstance = mc.player.getStatusEffect(registryEntry2);
      if (statusEffectInstance == null) {
         return true;
      } else {
         return flag && statusEffectInstance.getAmplifier() < index ? true : statusEffectInstance.getDuration() <= ((Double)this.frontTickSetting.getValue()).intValue() + 2;
      }
   }

   private boolean tryThrowPotion(RegistryEntry registryEntry2) {
      if (findPotionInHotbar(registryEntry2) != -1 || (Boolean)this.inventorySwapSetting.getValue() && findPotionInInventory(registryEntry2) != -1) {
         if ((Boolean)this.delayCastSetting.getValue()) {
            this.registryEntry = registryEntry2;
            this.countValue = ((Double)this.castDelaySetting.getValue()).intValue();
            this.flagValue = true;
         } else {
            this.registryEntry = registryEntry2;
            this.queueThrowPotion(registryEntry2);
         }

         return true;
      } else {
         return false;
      }
   }

   private void queueThrowPotion(RegistryEntry registryEntry2) {
      RotateMode4 rotateMode4 = this.resolveRotateMode();
      AimRotation aimRotation = this.computeThrowRotation();
      Runnable action = () -> this.performThrow(registryEntry2, aimRotation, rotateMode4);
      if (rotateMode4 == RotateMode4.NONE) {
         action.run();
      } else if (rotateMode4 == RotateMode4.C06) {
         lalahack.LaLaHack.rotationManager.rotateOnTick(aimRotation, 1000, action);
      } else {
         this.throwQueued = true;
         lalahack.LaLaHack.rotationManager.rotate(aimRotation, 1000, action, rotateMode4.toRotateMode(), this, () -> this.isThrowStillValid(registryEntry2));
      }
   }

   private void executeThrowPotion(RegistryEntry registryEntry2, AimRotation aimRotation) {
      if (!(Boolean)this.onlyGroundSetting.getValue() || this.isThrowAllowedOnGround()) {
         boolean flag = false;
         if ((Boolean)this.inventorySwapSetting.getValue()
            && findPotionInInventory(registryEntry2) != -1
            && lalahack.LaLaHack.itemSwitchManager.canSwitch(stack -> matchesInventoryPotion(registryEntry2, stack), SwitchMode.INVENTORY)) {
            try {
               this.closeScreenBeforeThrow(aimRotation);
               flag = true;
            } finally {
               lalahack.LaLaHack.itemSwitchManager.processQueue();
            }
         }

         if (!flag && findPotionInHotbar(registryEntry2) != -1 && lalahack.LaLaHack.itemSwitchManager.canSwitch(stack -> matchesHotbarPotion(registryEntry2, stack), SwitchMode.SILENT)) {
            try {
               this.closeScreenBeforeThrow(aimRotation);
            } finally {
               lalahack.LaLaHack.itemSwitchManager.processQueue();
            }
         }

         this.stopwatch.reset();
      }
   }

   private boolean isThrowAllowedOnGround() {
      if (mc.player.isOnGround()) {
         return true;
      } else {
         double value = (Double)this.groundRangeSetting.getValue();
         if (!(value <= 0.0) && mc.world != null) {
            double value2 = mc.player.getBoundingBox().minY;
            Vec3d vec = new Vec3d(mc.player.getX(), value2 + 1.0E-4, mc.player.getZ());
            Vec3d vec2 = new Vec3d(mc.player.getX(), value2 - value, mc.player.getZ());
            BlockHitResult hit = mc.world.raycast(new RaycastContext(vec, vec2, net.minecraft.world.RaycastContext.ShapeType.COLLIDER, net.minecraft.world.RaycastContext.FluidHandling.NONE, mc.player));
            if (hit instanceof BlockHitResult && hit.getType() == net.minecraft.util.hit.HitResult.Type.BLOCK) {
               double value3 = value2 - hit.getPos().y;
               return value3 >= -1.0E-4 && value3 <= value + 1.0E-4;
            } else {
               return false;
            }
         } else {
            return false;
         }
      }
   }

   private void closeScreenBeforeThrow(AimRotation aimRotation) {
      if ((Boolean)this.fuckScreenSetting.getValue()) {
         mc.player.networkHandler.sendPacket(new CloseHandledScreenC2SPacket(mc.player.currentScreenHandler.syncId));
      }

      mc.player.networkHandler.sendPacket(new PlayerInteractItemC2SPacket(Hand.MAIN_HAND, 0, aimRotation.getAmount(), aimRotation.getAmount2()));
   }

   private AimRotation computeThrowRotation() {
      float value = mc.player.getYaw();
      if ((Boolean)this.smartPitchSetting.getValue() && mc.world != null) {
         Vec3d vec = mc.player.getEyePos();
         double value2 = mc.player.getY();
         Box box = mc.player.getBoundingBox().expand(1.5, 0.0, 1.5).stretch(0.0, -2.0, 0.0);
         BlockPos pos = BlockPos.ofFloored(box.minX, box.minY, box.minZ);
         BlockPos pos2 = BlockPos.ofFloored(box.maxX, box.maxY, box.maxZ);
         Vec3d vec2 = null;
         double value3 = 1.7976931348623157E308;

         for (BlockPos pos3 : BlockPos.iterate(pos, pos2)) {
            VoxelShape voxelShape = mc.world.getBlockState(pos3).getCollisionShape(mc.world, pos3);
            if (!voxelShape.isEmpty()) {
               Box box2 = voxelShape.getBoundingBox().offset(pos3);

               for (Direction dir : Direction.values()) {
                  if (dir != Direction.DOWN) {
                     Vec3d vec3 = getFaceCenter(box2, dir);
                     BlockHitResult hit = mc.world
                        .raycast(new RaycastContext(vec, vec3, net.minecraft.world.RaycastContext.ShapeType.COLLIDER, net.minecraft.world.RaycastContext.FluidHandling.NONE, mc.player));
                     if (hit.getType() == net.minecraft.util.hit.HitResult.Type.BLOCK) {
                        BlockHitResult hit2 = hit;
                        if (!hit2.getBlockPos().equals(pos3)) {
                           continue;
                        }
                     } else if (hit.getType() != net.minecraft.util.hit.HitResult.Type.MISS) {
                        continue;
                     }

                     double value4 = this.calcFaceDistance(dir, vec3, value2);
                     if (value4 < value3) {
                        value3 = value4;
                        vec2 = vec3;
                     }
                  }
               }
            }
         }

         return vec2 == null ? new AimRotation(value, 90.0F) : AimRotation.fromVec(vec2);
      } else {
         return new AimRotation(value, 90.0F);
      }
   }

   private static Vec3d getFaceCenter(Box box, Direction dir) {
      return switch (DirectionRotateSwitchMap.intArray[dir.ordinal()]) {
         case 1 -> new Vec3d((box.minX + box.maxX) / 2.0, box.maxY, (box.minZ + box.maxZ) / 2.0);
         case 2 -> new Vec3d((box.minX + box.maxX) / 2.0, (box.minY + box.maxY) / 2.0, box.minZ);
         case 3 -> new Vec3d((box.minX + box.maxX) / 2.0, (box.minY + box.maxY) / 2.0, box.maxZ);
         case 4 -> new Vec3d(box.minX, (box.minY + box.maxY) / 2.0, (box.minZ + box.maxZ) / 2.0);
         case 5 -> new Vec3d(box.maxX, (box.minY + box.maxY) / 2.0, (box.minZ + box.maxZ) / 2.0);
         case 6 -> new Vec3d((box.minX + box.maxX) / 2.0, box.minY, (box.minZ + box.maxZ) / 2.0);
         default -> throw new MatchException(null, null);
      };
   }

   private double calcFaceDistance(Direction dir, Vec3d vec, double value) {
      double value2 = vec.squaredDistanceTo(mc.player.getX(), value, mc.player.getZ());
      double value3;
      if (dir == Direction.UP) {
         if (vec.y <= value + 0.1 && vec.y >= value - 0.6) {
            value3 = 0.0;
         } else {
            value3 = 100.0;
         }
      } else {
         value3 = 500.0;
      }

      return value3 + value2;
   }

   private RotateMode4 resolveRotateMode() {
      if (this.rotateModeSetting.getValue() != RotateMode4.DEFAULT) {
         return (RotateMode4)this.rotateModeSetting.getValue();
      } else {
         AntiCheatModule antiCheatModule = AntiCheatModule.getInstance();
         if (antiCheatModule == null) {
            return RotateMode4.NONE;
         } else {
            return switch (DirectionRotateSwitchMap.rotateModeSwitchIds[((RotateMode)antiCheatModule.rotateModeSetting.getValue()).ordinal()]) {
               case 1 -> RotateMode4.NONE;
               case 2 -> RotateMode4.SMOOTH;
               case 3 -> RotateMode4.ONTICK;
               case 4 -> RotateMode4.C06;
               default -> throw new MatchException(null, null);
            };
         }
      }
   }

   private boolean isScreenUsable() {
      return mc.currentScreen == null
         || mc.currentScreen instanceof OptionsScreen
         || mc.currentScreen instanceof ChatScreen
         || mc.currentScreen instanceof InventoryScreen
         || mc.currentScreen instanceof GameMenuScreen;
   }

   private static boolean isPotionOfEffect(ItemStack stack, RegistryEntry registryEntry2) {
      if (!stack.isOf(Items.SPLASH_POTION)) {
         return false;
      } else {
         PotionContentsComponent potionContentsComponent = (PotionContentsComponent)stack.getOrDefault(DataComponentTypes.POTION_CONTENTS, PotionContentsComponent.DEFAULT);

         for (StatusEffectInstance statusEffectInstance : potionContentsComponent.getEffects()) {
            if (statusEffectInstance.getEffectType() == registryEntry2) {
               return true;
            }
         }

         return false;
      }
   }

   public static int findPotionInHotbar(RegistryEntry registryEntry2) {
      for (int i = 0; i < 9; i++) {
         if (isPotionOfEffect(mc.player.getInventory().getStack(i), registryEntry2)) {
            return i;
         }
      }

      return -1;
   }

   public static int findPotionInInventory(RegistryEntry registryEntry2) {

      for (int i = 35; i >= 9; i--) {
         if (isPotionOfEffect(mc.player.getInventory().getStack(i), registryEntry2)) {
            return i;
         }
      }

      return -1;
   }

   public boolean isPottingActive() {
      return this.flagValue || this.registryEntry != null;
   }

   @Override
   public String getPingText() {
      if (this.registryEntry != null) {
         return "Throwing";
      } else {
         return this.flagValue ? "Active" : null;
      }
   }

   private static boolean matchesHotbarPotion(RegistryEntry registryEntry2, ItemStack stack) {
      return isPotionOfEffect(stack, registryEntry2);
   }

   private static boolean matchesInventoryPotion(RegistryEntry registryEntry2, ItemStack stack) {
      return isPotionOfEffect(stack, registryEntry2);
   }

   private boolean isThrowStillValid(RegistryEntry registryEntry2) {
      return this.isEnabled() && this.registryEntry == registryEntry2;
   }

   private void performThrow(RegistryEntry registryEntry2, AimRotation aimRotation, RotateMode4 rotateMode4) {

      try {
         this.executeThrowPotion(registryEntry2, aimRotation);
      } finally {
         this.registryEntry = null;
         this.countValue = 0;
         this.flagValue = false;
         this.throwQueued = false;
         if (lalahack.LaLaHack.rotationManager != null && (rotateMode4 == RotateMode4.SMOOTH || rotateMode4 == RotateMode4.ONTICK)) {
            lalahack.LaLaHack.rotationManager.cancel(this);
         }
      }
   }
}
