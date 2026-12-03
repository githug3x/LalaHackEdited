package lalahack.mod.modules.combat;

import bichi.event.system.Subscribe;
import java.awt.Color;
import net.minecraft.util.Hand;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.component.DataComponentTypes;
import lalahack.api.events.lifecycle.ClientTickEvent;
import lalahack.api.events.render.Render3DEvent;
import lalahack.api.events.world.PlayerMoveEvent;
import lalahack.mod.modules.support.Module;
import lalahack.mod.settings.enums.ui.Category;
import lalahack.mod.settings.enums.ui.Keybind;
import lalahack.util.domain.common.game_state.RotateMode;
import lalahack.util.domain.movement.AimRotation;
import lalahack.util.entity.world.AnchorState;
import lalahack.util.render.effects.Render2DUtil;
import lalahack.util.types.settings.Setting;
public class AutoSpearModule extends Module {
   private static AutoSpearModule autoSpearModule;
   public final Setting<Double> rangeSetting = this.addNumber("Range", 100.0, 10.0, 100.0, 1.0);
   public final Setting<Double> hitRangeSetting = this.addNumber("HitRange", 0.5, 0.5, 3.0, 0.1);
   public final Setting<Double> passDistSetting = this.addNumber("PassDist", 9.0, 1.0, 40.0, 1.0);
   public final Setting<Double> yOffset = this.addNumber("Y-Offset", -0.1, -2.0, 2.0, 0.1);
   public final Setting<Double> downSpeedSetting = this.addNumber("DownSpeed", 0.7, 0.2, 5.0, 0.1);
   public final Setting<Double> predictTicksSetting = this.addNumber("PredictTicks", 6.0, 0.0, 6.0, 0.5);
   public final Setting<Boolean> boostSetting = this.addBoolean("Boost", false);
   public final Setting<Keybind> boostBindSetting = this.addKeybind("BoostBind", Keybind.createKeybind());
   public final Setting<Double> boostYToleranceSetting = this.addNumber("BoostYTolerance", 5.0, 0.2, 5.0, 0.1);
   public final Setting<Boolean> renderSetting = this.addBoolean("Render", true);
   public final Setting<Boolean> filledSetting = this.addBoolean("Filled", true);
   public final Setting<Boolean> outlineSetting = this.addBoolean("Outline", true);
   public final Setting<Float> lineWidthSetting = this.addNumber("LineWidth", 1.5F, 0.5F, 5.0F, 0.1F);
   public final Setting<Color> targetFillSetting = this.addColor("TargetFill", new Color(255, 50, 50, 45));
   public final Setting<Color> targetOutlineSetting = this.addColor("TargetOutline", new Color(255, 50, 50, 220));
   private AnchorState anchorState = AnchorState.CHARGING;
   private LivingEntity livingEntity;
   private int countValue = -1;
   private Vec3d vec = Vec3d.ZERO;
   private boolean flagValue = false;

   public AutoSpearModule() {
      super("AutoSpear", "Direct pass-through jousting with kinetic spear.", Category.COMBAT);
      autoSpearModule = this;
      this.targetFillSetting.setVisibility(this::targetFillVisibility);
      this.targetOutlineSetting.setVisibility(this::targetOutlineVisibility);
      this.lineWidthSetting.setVisibility(this::lineWidthVisibility);
   }

   public static AutoSpearModule getAutoSpearModule() {
      return autoSpearModule;
   }

   @Override
   public int getEventPriority(Class type) {
      return type == PlayerMoveEvent.class ? 1000 : 0;
   }

   public boolean shouldBoostAim() {
      if (!this.isEnabled() || !(Boolean)this.boostSetting.getValue() || !((Keybind)this.boostBindSetting.getValue()).isPressed()) {
         return false;
      } else {
         return this.livingEntity != null && mc.player != null
            ? Math.abs(mc.player.getY() - this.livingEntity.getY()) <= (Double)this.boostYToleranceSetting.getValue()
            : false;
      }
   }

   @Override
   public void onDisable() {
      this.releaseMovementKeys();
      this.stopUsingItemAndReset();
      this.anchorState = AnchorState.CHARGING;
      this.flagValue = false;
      if (lalahack.LaLaHack.rotationManager != null) {
         lalahack.LaLaHack.rotationManager.cancel(this);
      }
   }

   @Subscribe
   public void onClientTickEvent(ClientTickEvent event) {
      if (!isNotInGame()) {
         if (this.livingEntity != null
            && (
               !this.isValidTarget(this.livingEntity)
                  || (double)mc.player.distanceTo(this.livingEntity) > (Double)this.rangeSetting.getValue() + (Double)this.passDistSetting.getValue()
            )) {
            this.livingEntity = null;
            this.anchorState = AnchorState.CHARGING;
            this.flagValue = false;
            if (lalahack.LaLaHack.rotationManager != null) {
               lalahack.LaLaHack.rotationManager.cancel(this);
            }
         }

         if (this.livingEntity == null) {
            this.livingEntity = this.findTargetPlayer();
            if (this.livingEntity == null) {
               this.releaseMovementKeys();
               this.stopUsingItemAndReset();
               if (lalahack.LaLaHack.rotationManager != null) {
                  lalahack.LaLaHack.rotationManager.cancel(this);
               }

               return;
            }
         }

         int index = this.findWeaponSlot();
         boolean flag = this.isKineticWeapon(mc.player.getOffHandStack());
         if (index == -1 && !flag) {
            this.releaseMovementKeys();
            this.stopUsingItemAndReset();
            if (lalahack.LaLaHack.rotationManager != null) {
               lalahack.LaLaHack.rotationManager.cancel(this);
            }
         } else {
            if (index != -1 && this.getSelectedSlot() != index) {
               if (this.countValue == -1) {
                  this.countValue = this.getSelectedSlot();
               }

               this.selectHotbarSlot(index);
            }

            Hand hand = flag ? Hand.OFF_HAND : Hand.MAIN_HAND;
            double value = (double)mc.player.distanceTo(this.livingEntity);
            this.startUsingItem(hand);
            mc.options.forwardKey.setPressed(true);
            mc.options.sneakKey.setPressed(false);
            if (this.anchorState == AnchorState.CHARGING) {
               double value2 = this.livingEntity.getX() - this.livingEntity.lastX;
               double value3 = this.livingEntity.getY() - this.livingEntity.lastY;
               double value4 = this.livingEntity.getZ() - this.livingEntity.lastZ;
               Vec3d vec2 = new Vec3d(value2, value3, value4);
               Vec3d vec3 = this.livingEntity.getBoundingBox().getCenter();
               if ((Double)this.predictTicksSetting.getValue() > 0.0 && vec2.lengthSquared() > 1.0E-4) {
                  vec3 = vec3.add(vec2.multiply((Double)this.predictTicksSetting.getValue()));
               }

               double value5 = vec3.y + (Double)this.yOffset.getValue();
               double value6 = value5 - mc.player.getY();
               double value7 = vec3.x - mc.player.getX();
               double value8 = vec3.z - mc.player.getZ();
               double value9 = Math.sqrt(value7 * value7 + value8 * value8);
               if (value9 < 3.5 && Math.abs(value6) > 2.0) {
                  this.flagValue = true;
                  this.requestSilentAim(
                     new Vec3d(
                        vec3.x + (double)(value7 < 0.0 ? -10 : 10),
                        mc.player.getY(),
                        vec3.z + (double)(value8 < 0.0 ? -10 : 10)
                     )
                  );
               } else {
                  this.flagValue = false;
                  this.requestSilentAim(new Vec3d(vec3.x, value5, vec3.z));
               }

               mc.options.jumpKey.setPressed(false);
               Box box = mc.player.getBoundingBox();
               Box box2 = this.livingEntity.getBoundingBox();
               boolean flag2 = (box.intersects(box2) || value <= (Double)this.hitRangeSetting.getValue()) && !this.flagValue;
               if (flag2) {
                  Vec3d vec4 = new Vec3d(value7, 0.0, value8).normalize();
                  if (vec4.lengthSquared() > 0.01) {
                     this.vec = vec4;
                  } else {
                     this.vec = mc.player.getRotationVector();
                  }

                  this.anchorState = AnchorState.PASSING;
               }
            } else if (this.anchorState == AnchorState.PASSING) {
               Vec3d vec5 = mc.player.getEyePos().add(this.vec.multiply(10.0));
               this.requestSilentAim(vec5);
               mc.options.jumpKey.setPressed(false);
               mc.options.sneakKey.setPressed(false);
               if (value >= (Double)this.passDistSetting.getValue()) {
                  this.anchorState = AnchorState.CHARGING;
               }
            }
         }
      }
   }

   @Subscribe
   public void onPlayerMoveEvent(PlayerMoveEvent playerMoveEvent) {
      if (!isNotInGame() && this.livingEntity != null && this.anchorState == AnchorState.CHARGING) {
         Vec3d vec2 = playerMoveEvent.getVec();
         if (vec2 == null) {
            vec2 = mc.player.getVelocity();
         }

         Vec3d vec3 = this.livingEntity.getBoundingBox().getCenter();
         double value = vec3.y + (Double)this.yOffset.getValue();
         double value2 = value - mc.player.getY();
         double value3;
         if (value2 < -0.2) {
            value3 = -(Double)this.downSpeedSetting.getValue();
         } else if (value2 > 0.2) {
            value3 = Math.min(1.2, value2 * 0.5);
         } else {
            value3 = 0.0;
         }

         double value4 = vec3.x - mc.player.getX();
         double value5 = vec3.z - mc.player.getZ();
         double value6 = Math.sqrt(value4 * value4 + value5 * value5);
         double value7 = Math.sqrt(vec2.x * vec2.x + vec2.z * vec2.z);
         double value8 = vec2.x;
         double value9 = vec2.z;
         if (this.flagValue) {
            double value10 = mc.player.getX() - vec3.x;
            double value11 = mc.player.getZ() - vec3.z;
            double value12 = Math.sqrt(value10 * value10 + value11 * value11);
            if (value12 < 0.1) {
               Vec3d vec4 = mc.player.getRotationVector();
               value10 = vec4.x;
               value11 = vec4.z;
               value12 = Math.sqrt(value10 * value10 + value11 * value11);
            }

            if (value12 > 0.01) {
               value8 = value10 / value12 * value7;
               value9 = value11 / value12 * value7;
            }
         } else if (value6 > 0.01) {
            value8 = value4 / value6 * value7;
            value9 = value5 / value6 * value7;
         }

         Vec3d vec5 = new Vec3d(value8, value3, value9);
         playerMoveEvent.setVec(vec5);
         mc.player.setVelocity(vec5);
      }
   }

   @Subscribe
   @Override
   public void onRender3D(Render3DEvent event) {
      if (!isNotInGame() && (Boolean)this.renderSetting.getValue() && this.livingEntity != null && this.livingEntity.isAlive()) {
         MatrixStack matrices = event.getMatrices();
         Box box = this.livingEntity.getBoundingBox();
         double value = (double)mc.player.distanceTo(this.livingEntity);
         boolean flag = value <= (Double)this.hitRangeSetting.getValue();
         Color color = flag ? new Color(50, 255, 100, 70) : (Color)this.targetFillSetting.getValue();
         Color color2 = flag ? new Color(50, 255, 100, 255) : (Color)this.targetOutlineSetting.getValue();
         this.renderAnchorBox(matrices, box, color, color2);
      }
   }

   private void renderAnchorBox(MatrixStack matrices, Box box, Color color, Color color2) {
      if ((Boolean)this.filledSetting.getValue() && color.getAlpha() > 0) {
         Render2DUtil.drawBoxOutline(matrices, box, color);
      }

      if ((Boolean)this.outlineSetting.getValue() && color2.getAlpha() > 0) {
         Render2DUtil.drawBoxOutlineWithWidth(matrices, box, color2, (Float)this.lineWidthSetting.getValue());
      }
   }

   private void requestSilentAim(Vec3d vec2) {
      if (vec2 != null && lalahack.LaLaHack.rotationManager != null) {
         AimRotation aimRotation = AimRotation.fromVec(vec2);
         lalahack.LaLaHack.rotationManager.rotate(aimRotation, 900, AutoSpearModule::noopAction, RotateMode.ONTICK, this, this::isAimStillValid);
      }
   }

   private void startUsingItem(Hand hand) {
      mc.options.useKey.setPressed(true);
      if (!mc.player.isUsingItem() && mc.interactionManager != null) {
         mc.interactionManager.interactItem(mc.player, hand);
      }
   }

   private void stopUsingItemAndReset() {
      mc.options.useKey.setPressed(false);
      if (mc.interactionManager != null && mc.player != null && mc.player.isUsingItem()) {
         mc.interactionManager.stopUsingItem(mc.player);
      }

      this.livingEntity = null;
      if (this.countValue != -1 && mc.player != null) {
         this.selectHotbarSlot(this.countValue);
         this.countValue = -1;
      }
   }

   private void releaseMovementKeys() {
      mc.options.forwardKey.setPressed(false);
      mc.options.jumpKey.setPressed(false);
      mc.options.sneakKey.setPressed(false);
   }

   private int getSelectedSlot() {
      return mc.player.getInventory().getSelectedSlot();
   }

   private void selectHotbarSlot(int index) {
      if (index >= 0 && index <= 8) {
         mc.player.getInventory().setSelectedSlot(index);
         if (mc.player.networkHandler != null) {
            mc.player.networkHandler.sendPacket(new UpdateSelectedSlotC2SPacket(index));
         }
      }
   }

   private boolean isKineticWeapon(ItemStack stack) {
      return stack != null && !stack.isEmpty() ? stack.contains(DataComponentTypes.KINETIC_WEAPON) : false;
   }

   private int findWeaponSlot() {
      for (int i = 0; i < 9; i++) {
         ItemStack stack = mc.player.getInventory().getStack(i);
         if (this.isKineticWeapon(stack)) {
            return i;
         }
      }

      return -1;
   }

   private boolean isValidTarget(LivingEntity entity) {
      if (entity != null && entity.isAlive()) {
         if (entity instanceof PlayerEntity player) {
            if (player == mc.player || player.isSpectator() || player.isCreative()) {
               return false;
            }

            if (lalahack.LaLaHack.friendManager != null && lalahack.LaLaHack.friendManager.isFriend(player)) {
               return false;
            }
         }

         return true;
      } else {
         return false;
      }
   }

   private LivingEntity findTargetPlayer() {
      if (mc.world != null && mc.player != null) {
         double value = (Double)this.rangeSetting.getValue() * (Double)this.rangeSetting.getValue();
         PlayerEntity player = null;
         double value2 = 1.7976931348623157E308;

         for (Entity entity : mc.world.getEntities()) {
            if (entity instanceof PlayerEntity) {
               PlayerEntity player2 = (PlayerEntity)entity;
               if (this.isValidTarget(player2)) {
                  double value3 = mc.player.squaredDistanceTo(player2);
                  if (value3 <= value && value3 < value2) {
                     value2 = value3;
                     player = player2;
                  }
               }
            }
         }

         return player;
      } else {
         return null;
      }
   }

   private boolean isAimStillValid() {
      return this.isEnabled() && this.livingEntity != null && this.livingEntity.isAlive();
   }

   private static void noopAction() {
   }

   private boolean lineWidthVisibility(Float value) {
      return (Boolean)this.renderSetting.getValue() && (Boolean)this.outlineSetting.getValue();
   }

   private boolean targetOutlineVisibility(Color color) {
      return (Boolean)this.renderSetting.getValue() && (Boolean)this.outlineSetting.getValue();
   }

   private boolean targetFillVisibility(Color color) {
      return (Boolean)this.renderSetting.getValue() && (Boolean)this.filledSetting.getValue();
   }
}
