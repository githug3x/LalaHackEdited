package lalahack.mod.modules.movement;

import bichi.event.system.Subscribe;
import net.minecraft.util.Hand;
import net.minecraft.entity.Entity;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.entity.decoration.ItemFrameEntity;
import net.minecraft.entity.decoration.painting.PaintingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.block.LadderBlock;
import net.minecraft.util.math.Vec3d;
import net.minecraft.network.packet.c2s.play.PlayerInteractItemC2SPacket;
import net.minecraft.util.math.MathHelper;
import net.minecraft.block.ScaffoldingBlock;
import lalahack.api.events.lifecycle.ClientTickEvent;
import lalahack.mod.modules.client.AntiCheatModule;
import lalahack.mod.modules.player.SpeedMineModule;
import lalahack.mod.modules.support.Module;
import lalahack.mod.settings.enums.lifecycle.EventPhase_0574;
import lalahack.mod.settings.enums.ui.Category;
import lalahack.util.domain.common.game_state.RotateMode;
import lalahack.util.domain.movement.AimRotation;
import lalahack.util.domain.world.BlockUtil;
import lalahack.util.entity.world.PearlClipMode;
import lalahack.util.types.enums.SwitchMode;
import lalahack.util.types.enums.SwitchResult;
import lalahack.util.types.settings.Setting;

public final class PearlClipModule extends Module {
   public static PearlClipModule pearlClipModule;
   public final Setting<PearlClipMode> modeSetting = this.addEnum("Mode", PearlClipMode.PEARL);
   public final Setting<Boolean> onEnableSetting = this.addBoolean("OnEnable", true);
   public final Setting<Boolean> onlyGroundSetting = this.addBoolean("OnlyGround", true);
   public final Setting<Boolean> breakSetting = this.addBoolean("Break", true);
   public final Setting<Boolean> scaffoldingSetting = this.addBoolean("Scaffolding", true);
   public final Setting<Boolean> packetMineSetting = this.addBoolean("PacketMine", false);
   public final Setting<Boolean> crystalSetting = this.addBoolean("Crystal", true);
   public final Setting<Boolean> itemFrameSetting = this.addBoolean("ItemFrame", true);
   public final Setting<Boolean> paint;
   public final Setting<Boolean> rotate;
   public final Setting<Boolean> correct;
   public final Setting<Boolean> dynamicPitch;
   public final Setting<Double> factor;
   public final Setting<Boolean> onlyHard;
   public final Setting<Double> pitch;
   public final Setting<EventPhase_0574> pearlTiming;
   public final Setting<Boolean> yawStepEnabled;
   public final Setting<Boolean> fallFlyingEnabled;
   public final Setting<Double> yawSteps;
   public final Setting<Double> yawFov;
   public final Setting<Integer> throwPriority;
   public final Setting<Boolean> syncRotation;
   private boolean flagValue;
   private Vec3d vec;

   public PearlClipModule() {
      super("PearlClip", "Throws a corrected ender pearl to phase through blocks.", Category.MOVEMENT);
      this.paint = this.addBoolean("Paint", true);
      this.rotate = this.addBoolean("Rotate", true);
      this.correct = this.addBoolean("Correct", true);
      this.dynamicPitch = this.addBoolean("DynamicPitch", false);
      this.factor = this.addNumber("Factor", 0.5, 0.0, 1.0, 0.01);
      this.onlyHard = this.addBoolean("OnlyHard", false);
      this.pitch = this.addNumber("Pitch", 88.0, 0.0, 90.0, 1.0);
      this.pearlTiming = this.addEnum("Timing", EventPhase_0574.ALL);
      this.yawStepEnabled = this.addBoolean("YawStep", true);
      this.fallFlyingEnabled = this.addBoolean("FallFlying", true);
      this.yawSteps = this.addNumber("Steps", 1.0, 0.0, 1.0, 0.01);
      this.yawFov = this.addNumber("Fov", 360.0, 0.0, 360.0, 0.1);
      this.throwPriority = this.addNumber("Priority", 1000000, 0, 1000000);
      this.syncRotation = this.addBoolean("Sync", true);
      pearlClipModule = this;
      this.scaffoldingSetting.setParent(this.breakSetting);
      this.packetMineSetting.setParent(this.breakSetting);
      this.crystalSetting.setParent(this.breakSetting);
      this.itemFrameSetting.setParent(this.breakSetting);
      this.paint.setParent(this.breakSetting);
      this.rotate.setParent(this.breakSetting);
      this.dynamicPitch.setParent(this.correct);
      this.factor.setParent(this.dynamicPitch);
      this.onlyHard.setParent(this.dynamicPitch);
      this.fallFlyingEnabled.setParent(this.yawStepEnabled);
      this.yawSteps.setParent(this.yawStepEnabled);
      this.yawFov.setParent(this.yawStepEnabled);
      this.throwPriority.setParent(this.yawStepEnabled);
      this.syncRotation.setParent(this.yawStepEnabled);
      this.scaffoldingSetting.setVisibility(this::scaffoldingVisibility);
      this.packetMineSetting.setVisibility(this::packetMineVisibility);
      this.crystalSetting.setVisibility(this::crystalVisibility);
      this.itemFrameSetting.setVisibility(this::itemFrameVisibility);
      this.paint.setVisibility(this::paintVisibility);
      this.rotate.setVisibility(this::rotateVisibility);
      this.dynamicPitch.setVisibility(this::dynamicPitchVisibility);
      this.factor.setVisibility(this::factorVisibility);
      this.onlyHard.setVisibility(this::onlyHardVisibility);
      this.pitch.setVisibility(this::pitchVisibility);
      this.fallFlyingEnabled.setVisibility(this::fallFlyingVisibility);
      this.yawSteps.setVisibility(this::stepsVisibility);
      this.yawFov.setVisibility(this::fovVisibility);
      this.throwPriority.setVisibility(this::priorityVisibility);
      this.syncRotation.setVisibility(this::syncVisibility);
   }

   @Override
   public void onEnable() {
      this.flagValue = false;
      this.vec = null;
      if (!isNotInGame() && this.hasPearlAvailable()) {
         if ((Boolean)this.onEnableSetting.getValue()) {
            this.updatePearlClip();
         }
      } else {
         this.syncState();
      }
   }

   @Override
   public void onDisable() {
      this.flagValue = false;
      this.vec = null;
      if (lalahack.LaLaHack.rotationManager != null) {
         lalahack.LaLaHack.rotationManager.cancel(this);
      }

      if (lalahack.LaLaHack.itemSwitchManager != null) {
         lalahack.LaLaHack.itemSwitchManager.revertOwned(this);
      }
   }

   @Override
   public String getDisplayInfo() {
      return ((PearlClipMode)this.modeSetting.getValue()).name();
   }

   @Subscribe
   private void onClientTickEvent(ClientTickEvent event) {
      if (this.pearlTiming.getValue() != EventPhase_0574.POST) {
         this.updatePearlClip();
      }
   }

   @Override
   public void onTick() {
      if (this.pearlTiming.getValue() != EventPhase_0574.PRE) {
         this.updatePearlClip();
      }
   }

   private void updatePearlClip() {
      if (this.isEnabled() && !this.flagValue && !isNotInGame()) {
         if (!this.hasPearlAvailable()) {
            this.syncState();
         } else if (this.isGroundValid()) {
            if (!this.tryBreakBelow()) {
               if (!this.shouldUseYawStep()) {
                  this.throwPearlWithRotation(new AimRotation(this.getThrowYaw(), this.getThrowPitch()));
               } else {
                  this.vec = this.calcPearlThrowPos();
                  AimRotation aimRotation = AimRotation.fromVec(this.vec);
                  RotateMode rotateMode = AntiCheatModule.getRotateMode();
                  if (rotateMode != RotateMode.NONE && lalahack.LaLaHack.rotationManager != null) {
                     AimRotation aimRotation2 = this.applyRotationSteps(aimRotation);
                     lalahack.LaLaHack.rotationManager
                        .rotate(aimRotation2, (Integer)this.throwPriority.getValue(), PearlClipModule::emptyRotationAction, rotateMode, this, this::canStartPearlClip);
                     if (lalahack.LaLaHack.rotationManager.isRotationWithinThreshold(aimRotation, ((Double)this.yawFov.getValue()).floatValue())) {
                        if ((Boolean)this.syncRotation.getValue()) {
                           this.throwPearlWithRotation(new AimRotation(this.getThrowYaw(), this.getThrowPitch()));
                        } else {
                           this.throwPearlWithRotation(new AimRotation(lalahack.LaLaHack.rotationManager.getRotationSpeed(), lalahack.LaLaHack.rotationManager.getRotationStep()));
                        }
                     }
                  } else {
                     this.throwPearlWithRotation(new AimRotation(this.getThrowYaw(), this.getThrowPitch()));
                  }
               }
            }
         }
      }
   }

   private boolean isGroundValid() {
      return !this.onlyGroundSetting.getValue()
         ? true
         : mc.player.isOnGround() || mc.world.getBlockState(mc.player.getBlockPos()).getBlock() instanceof LadderBlock;
   }

   private boolean tryBreakBelow() {
      if (!(Boolean)this.breakSetting.getValue()) {
         return false;
      } else {
         BlockPos pos = mc.player.getBlockPos();
         if ((Boolean)this.scaffoldingSetting.getValue()) {
            if (mc.world.getBlockState(pos).getBlock() instanceof ScaffoldingBlock) {
               this.damageBlock(pos);
               return true;
            }

            BlockPos pos2 = pos.up();
            if (mc.world.getBlockState(pos2).getBlock() instanceof ScaffoldingBlock) {
               this.damageBlock(pos2);
               return true;
            }
         }

         Box box = mc.player.getBoundingBox();

         for (Entity entity : mc.world.getEntities()) {
            if (entity instanceof EndCrystalEntity crystal
               && (Boolean)this.crystalSetting.getValue()
               && crystal.getY() < mc.player.getY()
               && crystal.getBoundingBox().intersects(box)) {
               this.attackWithRotation(crystal);
               continue;
            }

            if (entity instanceof ItemFrameEntity itemFrameEntity && (Boolean)this.itemFrameSetting.getValue() && itemFrameEntity.getBoundingBox().intersects(new Box(pos))) {
               if (!itemFrameEntity.getHeldItemStack().isEmpty()) {
                  this.attackWithRotation(itemFrameEntity);
               }

               this.attackWithRotation(itemFrameEntity);
               continue;
            }

            if (entity instanceof PaintingEntity paintingEntity && (Boolean)this.paint.getValue() && paintingEntity.getBoundingBox().intersects(new Box(pos))) {
               this.attackWithRotation(paintingEntity);
            }
         }

         return false;
      }
   }

   private void damageBlock(BlockPos pos) {
      BlockUtil.breakBlock(pos);
      if ((Boolean)this.packetMineSetting.getValue()) {
         SpeedMineModule speedMineModule = SpeedMineModule.INSTANCE;
         if (speedMineModule != null && speedMineModule.isEnabled()) {
            speedMineModule.damageBlock(pos);
         }
      }
   }

   private void attackWithRotation(Entity entity) {
      if (mc.interactionManager != null) {
         Runnable action = () -> PearlClipModule.attackEntityAction(entity);
         if ((Boolean)this.rotate.getValue() && lalahack.LaLaHack.rotationManager != null) {
            lalahack.LaLaHack.rotationManager.rotateOnTick(AimRotation.fromVec(entity), (Integer)this.throwPriority.getValue(), action);
         } else {
            action.run();
         }
      }
   }

   private void throwPearlWithRotation(AimRotation aimRotation) {
      if (!this.flagValue) {
         this.flagValue = true;
         RotateMode rotateMode = AntiCheatModule.getRotateMode();
         Runnable action = () -> this.performPearlThrow(aimRotation);
         if (lalahack.LaLaHack.rotationManager == null || rotateMode == RotateMode.NONE) {
            action.run();
         } else if (rotateMode == RotateMode.C06) {
            lalahack.LaLaHack.rotationManager.rotateOnTick(aimRotation, (Integer)this.throwPriority.getValue(), action);
         } else {
            lalahack.LaLaHack.rotationManager.rotate(aimRotation, (Integer)this.throwPriority.getValue(), action, rotateMode, this, this::canThrowPearl);
         }
      }
   }

   private boolean tryThrowPearl(float value, float value2) {
      if (mc.player.networkHandler == null) {
         return false;
      } else if (mc.player.getOffHandStack().isOf(Items.ENDER_PEARL)) {
         this.sendPearlInteract(Hand.OFF_HAND, value, value2);
         return true;
      } else if (lalahack.LaLaHack.itemSwitchManager == null) {
         return false;
      } else {
         SwitchResult switchResult = lalahack.LaLaHack.itemSwitchManager.switchItem(this::isEnderPearl, AntiCheatModule.getSwitchMode(), this);
         if (!switchResult.isSuccess()) {
            return false;
         } else {
            boolean flag;
            try {
               this.sendPearlInteract(Hand.MAIN_HAND, value, value2);
               flag = true;
            } finally {
               lalahack.LaLaHack.itemSwitchManager.revertSwitch(switchResult);
            }

            return flag;
         }
      }
   }

   private void sendPearlInteract(Hand hand, float value, float value2) {
      mc.player.networkHandler.sendPacket(new PlayerInteractItemC2SPacket(hand, 0, value, value2));
      mc.player.swingHand(hand);
   }

   private boolean hasPearlAvailable() {
      if (isNotInGame()) {
         return false;
      } else if (mc.player.getOffHandStack().isOf(Items.ENDER_PEARL)) {
         return true;
      } else {
         SwitchMode switchMode = AntiCheatModule.getSwitchMode();
         int index = switchMode == SwitchMode.INVENTORY ? 36 : 9;

         for (int i = 0; i < index; i++) {
            if (this.isEnderPearl(mc.player.getInventory().getStack(i))) {
               return true;
            }
         }

         return false;
      }
   }

   private boolean isEnderPearl(ItemStack stack) {
      return stack != null && stack.isOf(Items.ENDER_PEARL);
   }

   private boolean shouldUseYawStep() {
      if (!(Boolean)this.yawStepEnabled.getValue()) {
         return false;
      } else if ((Boolean)this.fallFlyingEnabled.getValue()) {
         return true;
      } else {
         ElytraFlyModule elytraFlyModule = ElytraFlyModule.getElytraFlyModule();
         return !mc.player.isGliding() && (elytraFlyModule == null || !elytraFlyModule.isEnabled());
      }
   }

   private Vec3d calcPearlThrowPos() {
      double value = mc.player.getX();
      double value2 = mc.player.getZ();
      return new Vec3d(
         value + MathHelper.clamp(pickNearestBound(value, Math.floor(value) + 0.241, Math.floor(value) + 0.759) - value, -0.2, 0.2),
         mc.player.getY() - 0.5,
         value2 + MathHelper.clamp(pickNearestBound(value2, Math.floor(value2) + 0.241, Math.floor(value2) + 0.759) - value2, -0.2, 0.2)
      );
   }

   private AimRotation applyRotationSteps(AimRotation aimRotation) {
      if (lalahack.LaLaHack.rotationManager != null && !((Double)this.yawSteps.getValue() >= 1.0)) {
         float value = ((Double)this.yawSteps.getValue()).floatValue();
         float value2 = lalahack.LaLaHack.rotationManager.getRotationSpeed();
         float value3 = lalahack.LaLaHack.rotationManager.getRotationStep();
         return new AimRotation(value2 + MathHelper.wrapDegrees(aimRotation.getAmount() - value2) * value, value3 + (aimRotation.getAmount2() - value3) * value);
      } else {
         return aimRotation;
      }
   }

   private float getThrowYaw() {
      if (!(Boolean)this.correct.getValue()) {
         return mc.player.getYaw();
      } else {
         return this.dynamicPitch.getValue()
            ? AimRotation.fromVec(this.findThrowTarget()).getAmount()
            : MathHelper.wrapDegrees(AimRotation.fromVec(mc.player.getBlockPos().toCenterPos()).getAmount() - 180.0F);
      }
   }

   private float getThrowPitch() {
      return this.correct.getValue() && this.dynamicPitch.getValue()
         ? AimRotation.fromVec(this.findThrowTarget()).getAmount2()
         : ((Double)this.pitch.getValue()).floatValue();
   }

   private Vec3d findThrowTarget() {
      BlockPos pos = mc.player.getBlockPos();
      Vec3d vec2 = pos.toCenterPos();
      Vec3d vec3 = vec2;
      double value = 1.7976931348623157E308;

      for (int index : new int[]{1, -1}) {
         for (int index2 : new int[]{1, -1}) {
            BlockPos pos2 = pos.add(index, 0, 0);
            BlockPos pos3 = pos.add(0, 0, index2);
            BlockPos pos4 = pos.add(index, 0, index2);
            boolean flag = this.onlyHard.getValue()
               ? this.isUnbreakableBlock(pos2) || this.isUnbreakableBlock(pos3) || this.isUnbreakableBlock(pos4)
               : !mc.world.getBlockState(pos2).isAir()
                  || !mc.world.getBlockState(pos3).isAir()
                  || !mc.world.getBlockState(pos4).isAir();
            if (flag) {
               Vec3d vec4 = vec2.add((double)index * (Double)this.factor.getValue(), 0.0, (double)index2 * (Double)this.factor.getValue());
               double value2 = vec4.squaredDistanceTo(mc.player.getEntityPos());
               if (value2 < value) {
                  value = value2;
                  vec3 = vec4;
               }
            }
         }
      }

      return vec3;
   }

   private boolean isUnbreakableBlock(BlockPos pos) {
      return mc.world.getBlockState(pos).getHardness(mc.world, pos) < 0.0F;
   }

   private static double pickNearestBound(double value, double value2, double value3) {
      return value3 - value > value - value2 ? value2 : value3;
   }

   private boolean canThrowPearl() {
      return this.isEnabled() && this.flagValue;
   }

   private void performPearlThrow(AimRotation aimRotation) {

      try {
         if (this.tryThrowPearl(aimRotation.getAmount(), aimRotation.getAmount2())) {
            this.syncState();
         } else {
            this.flagValue = false;
         }
      } finally {
         if (!this.isEnabled()) {
            this.flagValue = false;
         }
      }
   }

   private static void attackEntityAction(Entity entity) {
      mc.interactionManager.attackEntity(mc.player, entity);
   }

   private boolean canStartPearlClip() {
      return this.isEnabled() && !this.flagValue && this.vec != null;
   }

   private static void emptyRotationAction() {
   }

   private boolean syncVisibility(Boolean value) {
      return (Boolean)this.yawStepEnabled.getValue() && this.yawStepEnabled.isAvailable();
   }

   private boolean priorityVisibility(Integer integer) {
      return (Boolean)this.yawStepEnabled.getValue() && this.yawStepEnabled.isAvailable();
   }

   private boolean fovVisibility(Double value) {
      return (Boolean)this.yawStepEnabled.getValue() && this.yawStepEnabled.isAvailable();
   }

   private boolean stepsVisibility(Double value) {
      return (Boolean)this.yawStepEnabled.getValue() && this.yawStepEnabled.isAvailable();
   }

   private boolean fallFlyingVisibility(Boolean value) {
      return (Boolean)this.yawStepEnabled.getValue() && this.yawStepEnabled.isAvailable();
   }

   private boolean pitchVisibility(Double value) {
      return !(Boolean)this.correct.getValue() || !(Boolean)this.dynamicPitch.getValue();
   }

   private boolean onlyHardVisibility(Boolean value) {
      return (Boolean)this.correct.getValue() && (Boolean)this.dynamicPitch.getValue() && this.dynamicPitch.isAvailable();
   }

   private boolean factorVisibility(Double value) {
      return (Boolean)this.correct.getValue() && (Boolean)this.dynamicPitch.getValue() && this.dynamicPitch.isAvailable();
   }

   private boolean dynamicPitchVisibility(Boolean value) {
      return (Boolean)this.correct.getValue() && this.correct.isAvailable();
   }

   private boolean rotateVisibility(Boolean value) {
      return (Boolean)this.breakSetting.getValue() && this.breakSetting.isAvailable();
   }

   private boolean paintVisibility(Boolean value) {
      return (Boolean)this.breakSetting.getValue() && this.breakSetting.isAvailable();
   }

   private boolean itemFrameVisibility(Boolean value) {
      return (Boolean)this.breakSetting.getValue() && this.breakSetting.isAvailable();
   }

   private boolean crystalVisibility(Boolean value) {
      return (Boolean)this.breakSetting.getValue() && this.breakSetting.isAvailable();
   }

   private boolean packetMineVisibility(Boolean value) {
      return (Boolean)this.breakSetting.getValue() && this.breakSetting.isAvailable();
   }

   private boolean scaffoldingVisibility(Boolean value) {
      return (Boolean)this.breakSetting.getValue() && this.breakSetting.isAvailable();
   }
}
