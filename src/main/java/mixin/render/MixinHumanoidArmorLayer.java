package mixin.render;
import net.minecraft.client.render.entity.state.BipedEntityRenderState;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.entity.feature.ArmorFeatureRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import lalahack.mod.modules.render.NoRenderModule;

@Mixin({ArmorFeatureRenderer.class})
public class MixinHumanoidArmorLayer {
   @Inject(
      method = {"render(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;ILnet/minecraft/client/render/entity/state/BipedEntityRenderState;FF)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void lalahack$noArmor(MatrixStack matrices, OrderedRenderCommandQueue orderedRenderCommandQueue, int index, BipedEntityRenderState bipedEntityRenderState, float value, float value2, CallbackInfo callbackInfo) {
      NoRenderModule noRenderModule = NoRenderModule.getNoRenderModule();
      if (noRenderModule != null && NoRenderModule.isSettingActive(noRenderModule.armorPartsSetting)) {
         callbackInfo.cancel();
      }
   }
}
