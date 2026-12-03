package mixin.render;
import net.minecraft.client.render.item.ItemRenderState.Glint;
import net.minecraft.client.render.item.ItemRenderState.LayerRenderState;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.util.math.MatrixStack.Entry;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.TexturedRenderLayers;
import net.minecraft.client.render.model.BakedQuad;
import net.minecraft.item.ItemDisplayContext;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.List;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import lalahack.mod.modules.render.ChamsModule;

@Mixin(
   value = {net.minecraft.client.render.item.ItemRenderState.LayerRenderState.class},
   priority = 1500
)
public class MixinItemStackRenderStateLayerChams {
   @WrapOperation(
      method = {"render"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;submitItem(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/item/ItemDisplayContext;III[ILjava/util/List;Lnet/minecraft/client/render/RenderLayer;Lnet/minecraft/client/render/item/ItemRenderState$Glint;)V"
      )}
   )
   private void lalahack$item(
      OrderedRenderCommandQueue orderedRenderCommandQueue,
      MatrixStack matrices,
      ItemDisplayContext itemDisplayContext,
      int index,
      int index2,
      int index3,
      int[] values,
      List<BakedQuad> list,
      RenderLayer renderLayer,
      net.minecraft.client.render.item.ItemRenderState.Glint glint,
      Operation operation
   ) {
      if (RenderSystem.outputColorTextureOverride != null) {
         operation.call(new Object[]{orderedRenderCommandQueue, matrices, itemDisplayContext, index, index2, index3, values, list, renderLayer, glint});
      } else {
         ChamsModule chamsModule = ChamsModule.INSTANCE;
         if (chamsModule != null && chamsModule.isItemColorCustom() && itemDisplayContext.isFirstPerson()) {
            int index4 = chamsModule.getItemColor();
            float value = (float)(index4 >> 24 & 0xFF) / 255.0F;
            float value2 = (float)(index4 >> 16 & 0xFF) / 255.0F;
            float value3 = (float)(index4 >> 8 & 0xFF) / 255.0F;
            float value4 = (float)(index4 & 0xFF) / 255.0F;
            RenderLayer renderLayer2 = value < 1.0F ? TexturedRenderLayers.getItemTranslucentCull() : renderLayer;
            orderedRenderCommandQueue.submitCustom(matrices, renderLayer2, (entry, consumer) -> submitItemQuads(list, value2, value3, value4, value, index, index2, entry, consumer));
         } else {
            operation.call(new Object[]{orderedRenderCommandQueue, matrices, itemDisplayContext, index, index2, index3, values, list, renderLayer, glint});
         }
      }
   }

   private static void submitItemQuads(List<BakedQuad> list, float value, float value2, float value3, float value4, int index, int index2, net.minecraft.client.util.math.MatrixStack.Entry entry, VertexConsumer consumer) {
      for (BakedQuad bakedQuad : list) {
         consumer.quad(entry, bakedQuad, value, value2, value3, value4, index, index2);
      }
   }
}
