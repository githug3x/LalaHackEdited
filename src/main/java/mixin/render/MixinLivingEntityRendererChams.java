package mixin.render;
import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import net.minecraft.client.texture.Sprite;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.command.ModelCommandRenderer.CrumblingOverlayCommand;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.util.Identifier;
import net.minecraft.client.model.Model;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.util.math.ColorHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import lalahack.mod.modules.render.ChamsModule;
import lalahack.mod.modules.render.DeadESPModule;

@Mixin({LivingEntityRenderer.class})
public abstract class MixinLivingEntityRendererChams {
   @Shadow
   protected abstract Identifier getTexture(LivingEntityRenderState state);

   @Redirect(
      method = {"render(Lnet/minecraft/client/render/entity/state/LivingEntityRenderState;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;Lnet/minecraft/client/render/state/CameraRenderState;)V"},
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;submitModel(Lnet/minecraft/client/model/Model;Ljava/lang/Object;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/RenderLayer;IIILnet/minecraft/client/texture/Sprite;ILnet/minecraft/client/render/command/ModelCommandRenderer$CrumblingOverlayCommand;)V"
      )
   )
   private void lalahack$recordBaseModel(
      OrderedRenderCommandQueue orderedRenderCommandQueue,
      Model model,
      Object object,
      MatrixStack matrices,
      RenderLayer renderLayer,
      int index,
      int index2,
      int index3,
      Sprite sprite,
      int index4,
      net.minecraft.client.render.command.ModelCommandRenderer.CrumblingOverlayCommand crumblingOverlayCommand
   ) {
      Integer integer = DeadESPModule.getCachedGlowColor(object);
      if (integer != null) {
         if (integer > 0) {
            if (integer < 255 && object instanceof LivingEntityRenderState livingEntityRenderState) {
               renderLayer = RenderLayers.entityTranslucent(this.getTexture(livingEntityRenderState), true);
            }

            index3 = ColorHelper.mix(index3, ColorHelper.getArgb(integer, 255, 255, 255));
            orderedRenderCommandQueue.submitModel(model, object, matrices, renderLayer, index, index2, index3, sprite, index4, crumblingOverlayCommand);
         }
      } else {
         ChamsModule chamsModule = ChamsModule.INSTANCE;
         if (chamsModule != null && chamsModule.isChamsRenderState(object)) {
            chamsModule.storeModel(object, model);
            int index5 = chamsModule.getModelColor();
            if (ColorHelper.getAlpha(index5) < 255 && object instanceof LivingEntityRenderState livingEntityRenderState2) {
               renderLayer = RenderLayers.entityTranslucent(this.getTexture(livingEntityRenderState2), true);
            }

            index3 = ColorHelper.mix(index3, index5);
         }

         orderedRenderCommandQueue.submitModel(model, object, matrices, renderLayer, index, index2, index3, sprite, index4, crumblingOverlayCommand);
      }
   }
}
