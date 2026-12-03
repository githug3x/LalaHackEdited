package mixin.render;
import net.minecraft.client.render.entity.state.ItemEntityRenderState;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.entity.ItemEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.entity.EntityRendererFactory.Context;
import net.minecraft.util.math.random.Random;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.ItemEntityRenderer;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import lalahack.mod.modules.client.ClientSettingModule;
import lalahack.mod.settings.enums.ui.Configurable;
import lalahack.util.entity.inventory.ItemRenderStateAccessor;

@Mixin({ItemEntityRenderer.class})
public abstract class MixinItemEntityRenderer extends EntityRenderer {
   @Shadow
   @Final
   private Random random;

   protected MixinItemEntityRenderer(net.minecraft.client.render.entity.EntityRendererFactory.Context context) {
      super(context);
   }

   @Inject(
      method = {"updateRenderState"},
      at = {@At("TAIL")}
   )
   private void lalahack$extractPhysicsState(ItemEntity itemEntity, ItemEntityRenderState itemEntityRenderState, float value, CallbackInfo callbackInfo) {
      if (itemEntityRenderState instanceof ItemRenderStateAccessor itemRenderStateAccessor) {
         itemRenderStateAccessor.lalahack$setOnGround(itemEntity.isOnGround());
         itemRenderStateAccessor.lalahack$setYRot(itemEntity.getYaw());
      }
   }

   @Inject(
      method = {"render"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void lalahack$submitPhysics(ItemEntityRenderState itemEntityRenderState, MatrixStack matrices, OrderedRenderCommandQueue orderedRenderCommandQueue, CameraRenderState cameraRenderState, CallbackInfo callbackInfo) {
      if (Configurable.isNotInGame() && !itemEntityRenderState.itemRenderState.isEmpty()) {
         callbackInfo.cancel();
         matrices.push();
         Box box = itemEntityRenderState.itemRenderState.getModelBoundingBox();
         float value = -((float)box.minY) + 0.0625F;
         boolean flag = false;
         float amount = 0.0F;
         if (itemEntityRenderState instanceof ItemRenderStateAccessor itemRenderStateAccessor) {
            flag = itemRenderStateAccessor.lalahack$isOnGround();
            amount = itemRenderStateAccessor.lalahack$getYRot();
         }

         if (flag) {
            matrices.translate(0.0F, value + 0.03F, 0.0F);
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(90.0F));
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(amount));
         } else {
            float value2 = MathHelper.sin((double)(itemEntityRenderState.age / 10.0F + itemEntityRenderState.uniqueOffset)) * 0.1F + 0.1F;
            matrices.translate(0.0F, value2 + value, 0.0F);
            float value3 = ClientSettingModule.getItemWeight();
            float value4 = ClientSettingModule.getItemRotationSpeed();
            float value5 = (itemEntityRenderState.age / 20.0F + itemEntityRenderState.uniqueOffset) * 57.295776F * value4;
            matrices.multiply(RotationAxis.POSITIVE_X.rotation(value3 * value5 * 0.017453292F));
            matrices.multiply(RotationAxis.POSITIVE_Y.rotation(value3 * value5 * 0.017453292F));
            matrices.multiply(RotationAxis.POSITIVE_Z.rotation(1.35F * value5 * 0.017453292F));
         }

         ItemEntityRenderer.render(matrices, orderedRenderCommandQueue, itemEntityRenderState.light, itemEntityRenderState, this.random, box);
         matrices.pop();
         super.render(itemEntityRenderState, matrices, orderedRenderCommandQueue, cameraRenderState);
      }
   }
}
