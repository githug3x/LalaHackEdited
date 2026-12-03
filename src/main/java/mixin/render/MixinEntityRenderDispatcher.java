package mixin.render;
import net.minecraft.client.render.entity.state.EntityRenderState;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.entity.EntityRenderManager;
import org.joml.Quaternionf;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import lalahack.mod.modules.render.NoRenderModule;
import lalahack.mod.settings.enums.ui.Configurable;

@Mixin({EntityRenderManager.class})
public class MixinEntityRenderDispatcher {
   @Redirect(
      method = {"render"},
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;submitFire(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/entity/state/EntityRenderState;Lorg/joml/Quaternionf;)V"
      )
   )
   private void lalahack$skipFireForShaderEntities(OrderedRenderCommandQueue orderedRenderCommandQueue, MatrixStack matrices, EntityRenderState entityRenderState, Quaternionf quaternionf) {
      NoRenderModule noRenderModule = NoRenderModule.getNoRenderModule();
      boolean flag = noRenderModule != null && NoRenderModule.isSettingActive(noRenderModule.entityFireSetting);
      if (!flag && (!Configurable.isNotInGame() || !entityRenderState.hasOutline())) {
         orderedRenderCommandQueue.submitFire(matrices, entityRenderState, quaternionf);
      }
   }
}
