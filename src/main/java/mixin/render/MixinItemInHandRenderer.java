package mixin.render;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.util.Hand;
import net.minecraft.util.Arm;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.MathHelper;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.item.ItemDisplayContext;
import org.joml.Quaternionf;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import lalahack.mod.modules.combat.AutoCrystalModule;
import lalahack.mod.modules.combat.CrystalAuraModule;
import lalahack.mod.modules.render.ViewModelModule;
import lalahack.util.types.enums.AnimationStyle;

@Mixin({HeldItemRenderer.class})
public abstract class MixinItemInHandRenderer {
   @Shadow
   @Mutable
   private ItemStack mainHand;
   @Shadow
   @Mutable
   private ItemStack offHand;
   @Shadow
   @Mutable
   private float equipProgressMainHand;
   @Shadow
   @Mutable
   private float lastEquipProgressMainHand;
   @Shadow
   @Mutable
   private float equipProgressOffHand;
   @Shadow
   @Mutable
   private float lastEquipProgressOffHand;
   @Unique
   private static final ThreadLocal lalahack$capturedHand = new ThreadLocal();

   @Shadow
   private void applyEatOrDrinkTransformation(MatrixStack matrices, float value, Arm arm, ItemStack stack, PlayerEntity player) {
   }

   @Shadow
   private void applyEquipOffset(MatrixStack matrices, Arm arm, float value) {
   }

   @ModifyVariable(
      method = {"renderFirstPersonItem(Lnet/minecraft/client/network/AbstractClientPlayerEntity;FFLnet/minecraft/util/Hand;FLnet/minecraft/item/ItemStack;FLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;I)V"},
      at = @At("HEAD"),
      argsOnly = true,
      ordinal = 2,
      require = 1
   )
   private float lalahack$limitSwing(float value) {
      ViewModelModule viewModelModule = ViewModelModule.getViewModelModule();
      return viewModelModule != null && viewModelModule.isEnabled() ? viewModelModule.applySwingRange(value) : value;
   }

   @Redirect(
      method = {"swingArm(FLnet/minecraft/client/util/math/MatrixStack;ILnet/minecraft/util/Arm;)V"},
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/util/math/MatrixStack;translate(FFF)V"
      ),
      require = 1
   )
   private void lalahack$swingTranslation(MatrixStack matrices, float value, float value2, float value3) {
      ViewModelModule viewModelModule = ViewModelModule.getViewModelModule();
      if (viewModelModule == null || !viewModelModule.isEnabled() || viewModelModule.swingAniMode.getValue() == AnimationStyle.Vanilla) {
         matrices.translate(value, value2, value3);
      } else if (viewModelModule.swingAniMode.getValue() != AnimationStyle.Smooth) {
         matrices.translate(
            viewModelModule.swingX.getValue() ? value * (Float)viewModelModule.swingXScale.getValue() : 0.0F,
            viewModelModule.swingY.getValue() ? value2 * (Float)viewModelModule.swingYScale.getValue() : 0.0F,
            viewModelModule.swingZ.getValue() ? value3 * (Float)viewModelModule.swingZScale.getValue() : 0.0F
         );
      }
   }

   @Inject(
      method = {"applySwingOffset(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/util/Arm;F)V"},
      at = {@At("HEAD")},
      cancellable = true,
      require = 1
   )
   private void lalahack$swingRotation(MatrixStack matrices, Arm arm, float value, CallbackInfo callbackInfo) {
      ViewModelModule viewModelModule = ViewModelModule.getViewModelModule();
      if (viewModelModule != null && viewModelModule.isEnabled() && viewModelModule.swingAniMode.getValue() == AnimationStyle.Custom) {
         float value2 = viewModelModule.swingRotateX.getValue() ? (Float)viewModelModule.swingRotateXScale.getValue() : 0.0F;
         float value3 = viewModelModule.swingRotateY.getValue() ? (Float)viewModelModule.swingRotateYScale.getValue() : 0.0F;
         float value4 = viewModelModule.swingRotateZ.getValue() ? (Float)viewModelModule.swingRotateZScale.getValue() : 0.0F;
         int index = arm == Arm.RIGHT ? 1 : -1;
         float value5 = MathHelper.sin((double)(value * value * 3.1415927F));
         float value6 = MathHelper.sin((double)(MathHelper.sqrt(value) * 3.1415927F));
         matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees((float)index * (45.0F + value5 * -20.0F * value3)));
         matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees((float)index * value6 * -20.0F * value4));
         matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(value6 * -80.0F * value2));
         matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees((float)index * -45.0F));
         callbackInfo.cancel();
      }
   }

   @Inject(
      method = {"renderItem"},
      at = {@At("HEAD")}
   )
   private void lalahack$instantSwap(LivingEntity entity, ItemStack stack, ItemDisplayContext context, MatrixStack matrices, OrderedRenderCommandQueue queue, int light, CallbackInfo ci) {
      ViewModelModule viewModelModule = ViewModelModule.getViewModelModule();
      if (viewModelModule != null && viewModelModule.isEnabled() && entity instanceof PlayerEntity player) {
         if (!(Boolean)viewModelModule.mainhandSwapSetting.getValue()) {
            this.mainHand = player.getMainHandStack();
            this.equipProgressMainHand = 1.0F;
            this.lastEquipProgressMainHand = 1.0F;
         }

         if (!(Boolean)viewModelModule.offhandSwap.getValue()) {
            this.offHand = player.getOffHandStack();
            this.equipProgressOffHand = 1.0F;
            this.lastEquipProgressOffHand = 1.0F;
         }
      }

      ItemStack stack2 = AutoCrystalModule.getOffhandItem();
      if (stack2 == null) {
         stack2 = CrystalAuraModule.getOffhandItem();
      }

      if (stack2 != null) {
         this.mainHand = stack2;
      }
   }

   @Inject(
      method = {"renderFirstPersonItem(Lnet/minecraft/client/network/AbstractClientPlayerEntity;FFLnet/minecraft/util/Hand;FLnet/minecraft/item/ItemStack;FLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;I)V"},
      at = {@At("HEAD")}
   )
   private void lalahack$captureHand(
      AbstractClientPlayerEntity abstractClientPlayerEntity,
      float value,
      float value2,
      Hand hand,
      float value3,
      ItemStack stack,
      float value4,
      MatrixStack matrices,
      OrderedRenderCommandQueue orderedRenderCommandQueue,
      int index,
      CallbackInfo callbackInfo
   ) {
      lalahack$capturedHand.set(hand);
   }

   @Inject(
      method = {"renderFirstPersonItem(Lnet/minecraft/client/network/AbstractClientPlayerEntity;FFLnet/minecraft/util/Hand;FLnet/minecraft/item/ItemStack;FLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;I)V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/util/math/MatrixStack;push()V",
         ordinal = 0,
         shift = Shift.AFTER
      )},
      require = 1
   )
   private void lalahack$eatingViewOffset(
      AbstractClientPlayerEntity abstractClientPlayerEntity,
      float value,
      float value2,
      Hand hand,
      float value3,
      ItemStack stack,
      float value4,
      MatrixStack matrices,
      OrderedRenderCommandQueue orderedRenderCommandQueue,
      int index,
      CallbackInfo callbackInfo
   ) {
      ViewModelModule viewModelModule = ViewModelModule.getViewModelModule();
      if (viewModelModule != null && viewModelModule.isEnabled() && (Boolean)viewModelModule.eatingTranslate.getValue() && (viewModelModule.isEatingWithHand(hand) || viewModelModule.isOffhandEating(hand))) {
         matrices.translate((Float)viewModelModule.eatingTranslateX.getValue(), (Float)viewModelModule.eatingTranslateY.getValue(), (Float)viewModelModule.eatingTranslateZ.getValue());
      }
   }

   @Inject(
      method = {"renderFirstPersonItem(Lnet/minecraft/client/network/AbstractClientPlayerEntity;FFLnet/minecraft/util/Hand;FLnet/minecraft/item/ItemStack;FLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;I)V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/render/item/HeldItemRenderer;renderItem(Lnet/minecraft/entity/LivingEntity;Lnet/minecraft/item/ItemStack;Lnet/minecraft/item/ItemDisplayContext;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;I)V"
      )}
   )
   private void lalahack$applyDebugEat(
      AbstractClientPlayerEntity abstractClientPlayerEntity,
      float value,
      float value2,
      Hand hand,
      float value3,
      ItemStack stack,
      float value4,
      MatrixStack matrices,
      OrderedRenderCommandQueue orderedRenderCommandQueue,
      int index,
      CallbackInfo callbackInfo
   ) {
      ViewModelModule viewModelModule = ViewModelModule.getViewModelModule();
      if (viewModelModule != null && viewModelModule.isEnabled() && viewModelModule.isOffhandEating(hand) && !abstractClientPlayerEntity.isUsingItem()) {
         Arm arm = hand == Hand.MAIN_HAND ? abstractClientPlayerEntity.getMainArm() : abstractClientPlayerEntity.getMainArm().getOpposite();
         int index2 = arm == Arm.RIGHT ? 1 : -1;
         matrices.translate(-((float)index2) * 0.56F, -(-0.52F + value4 * -0.6F), 0.72F);
         this.applyEatOrDrinkTransformation(matrices, value, arm, stack, abstractClientPlayerEntity);
         this.applyEquipOffset(matrices, arm, value4);
      }
   }

   @Inject(
      method = {"renderItem"},
      at = {@At("RETURN")}
   )
   private void lalahack$clearHand(LivingEntity entity, ItemStack stack, ItemDisplayContext context, MatrixStack matrices, OrderedRenderCommandQueue queue, int light, CallbackInfo ci) {
      lalahack$capturedHand.remove();
   }

   @Inject(
      method = {"renderItem"},
      at = {@At("HEAD")}
   )
   private void lalahack$transformItem(LivingEntity entity, ItemStack stack, ItemDisplayContext itemDisplayContext, MatrixStack matrices, OrderedRenderCommandQueue orderedRenderCommandQueue, int index, CallbackInfo callbackInfo) {
      ViewModelModule viewModelModule = ViewModelModule.getViewModelModule();
      Hand hand = (Hand)lalahack$capturedHand.get();
      if (viewModelModule != null && viewModelModule.isEnabled() && hand != null) {
         if (!viewModelModule.isEatingWithHand(hand) && !viewModelModule.isOffhandEating(hand)) {
            if (hand == Hand.MAIN_HAND) {
               matrices.translate((Float)viewModelModule.positionMainX.getValue(), (Float)viewModelModule.positionMainY.getValue(), (Float)viewModelModule.positionMainZ.getValue());
               matrices.scale((Float)viewModelModule.scaleMainX.getValue(), (Float)viewModelModule.scaleMainY.getValue(), (Float)viewModelModule.scaleMainZ.getValue());
               matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees((Float)viewModelModule.rotationMainX.getValue()));
               matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees((Float)viewModelModule.rotationMainY.getValue()));
               matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees((Float)viewModelModule.rotationMainZ.getValue()));
            } else {
               matrices.translate((Float)viewModelModule.positionOffX.getValue(), (Float)viewModelModule.positionOffY.getValue(), (Float)viewModelModule.positionOffZ.getValue());
               matrices.scale((Float)viewModelModule.scaleOffX.getValue(), (Float)viewModelModule.scaleOffY.getValue(), (Float)viewModelModule.scaleOffZ.getValue());
               matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees((Float)viewModelModule.rotationOffX.getValue()));
               matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees((Float)viewModelModule.rotationOffY.getValue()));
               matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees((Float)viewModelModule.rotationOffZ.getValue()));
            }
         } else {
            if ((Boolean)viewModelModule.eatingScale.getValue()) {
               matrices.scale((Float)viewModelModule.eatingScaleX.getValue(), (Float)viewModelModule.eatingScaleY.getValue(), (Float)viewModelModule.eatingScaleZ.getValue());
            }

            if ((Boolean)viewModelModule.eatingRotate.getValue()) {
               matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees((Float)viewModelModule.eatingRotateX.getValue()));
               matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees((Float)viewModelModule.eatingRotateY.getValue()));
               matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees((Float)viewModelModule.eatingRotateZ.getValue()));
            }
         }
      }
   }

   @Inject(
      method = {"applyEatOrDrinkTransformation"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void lalahack$eatingAnimation(MatrixStack matrices, float value, Arm arm, ItemStack stack, PlayerEntity player, CallbackInfo callbackInfo) {
      ViewModelModule viewModelModule = ViewModelModule.getViewModelModule();
      if (viewModelModule != null && viewModelModule.isEnabled() && (Boolean)viewModelModule.eating.getValue()) {
         callbackInfo.cancel();
         float value2;
         float value3;
         if (!player.isUsingItem() && (Boolean)viewModelModule.eatAnimiDebug.getValue()) {
            value2 = (float)player.age + value;
            value3 = 0.0F;
         } else {
            int index = stack.getMaxUseTime(player);
            if (index <= 0) {
               index = 32;
            }

            value2 = (float)player.getItemUseTimeLeft() - value + 1.0F;
            value3 = value2 / (float)index;
         }

         if (value3 < 0.8F) {
            float value4 = MathHelper.abs(MathHelper.cos((double)(value2 / 4.0F * 3.1415927F)) * (Float)viewModelModule.eatingFactor.getValue() * 0.001F);
            matrices.translate(0.0F, value4, 0.0F);
         }

         float value5 = 1.0F - (float)Math.pow((double)value3, 27.0);
         int index2 = arm == Arm.RIGHT ? 1 : -1;
         matrices.translate(value5 * 0.6F * (float)index2, value5 * -0.5F, 0.0F);
         matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees((float)index2 * value5 * 90.0F));
         matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(value5 * 10.0F));
         matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees((float)index2 * value5 * 30.0F));
      }
   }

   @Redirect(
       method = {"renderItem(FLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;Lnet/minecraft/client/network/ClientPlayerEntity;I)V"},
       at = @At(
          value = "INVOKE",
          target = "Lnet/minecraft/util/math/RotationAxis;rotationDegrees(F)Lorg/joml/Quaternionf;",
          ordinal = 0
       )
    )
   private Quaternionf lalahack$noSway(RotationAxis rotationAxis, float value) {
      ViewModelModule viewModelModule = ViewModelModule.getViewModelModule();
      return viewModelModule != null && viewModelModule.isEnabled() && viewModelModule.noSwaySetting.getValue() ? new Quaternionf() : rotationAxis.rotationDegrees(value);
   }
}
