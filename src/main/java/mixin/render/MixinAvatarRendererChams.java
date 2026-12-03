package mixin.render;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.texture.Sprite;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.model.ModelPart;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import lalahack.mod.modules.render.ChamsModule;

@Mixin({PlayerEntityRenderer.class})
public class MixinAvatarRendererChams {
   @Redirect(
      method = {"renderArm"},
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;submitModelPart(Lnet/minecraft/client/model/ModelPart;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/RenderLayer;IILnet/minecraft/client/texture/Sprite;)V"
      )
   )
   private void lalahack$hand(OrderedRenderCommandQueue orderedRenderCommandQueue, ModelPart modelPart, MatrixStack matrices, RenderLayer renderLayer, int index, int index2, Sprite sprite) {
      ChamsModule chamsModule = ChamsModule.INSTANCE;
      if (chamsModule != null && chamsModule.isHandColorCustom()) {
         orderedRenderCommandQueue.submitModelPart(modelPart, matrices, renderLayer, index, index2, sprite, false, false, chamsModule.getHandColor(), null, 0);
      } else {
         orderedRenderCommandQueue.submitModelPart(modelPart, matrices, renderLayer, index, index2, sprite);
      }
   }
}
