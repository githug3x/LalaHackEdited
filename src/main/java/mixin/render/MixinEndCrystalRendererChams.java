package mixin.render;
import net.minecraft.client.render.entity.state.EndCrystalEntityRenderState;
import net.minecraft.client.texture.Sprite;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.command.ModelCommandRenderer.CrumblingOverlayCommand;
import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.util.Identifier;
import net.minecraft.client.model.Model;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.entity.EndCrystalEntityRenderer;
import net.minecraft.util.math.ColorHelper;
import net.minecraft.client.render.entity.model.EndCrystalEntityModel;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import lalahack.mod.modules.render.CrystalChamsModule;

@Mixin({EndCrystalEntityRenderer.class})
public class MixinEndCrystalRendererChams {
   @Shadow
   @Final
   private EndCrystalEntityModel model;
   @Unique
   private static final Identifier OYVEY$END_CRYSTAL_TEXTURE = Identifier.ofVanilla("textures/entity/end_crystal/end_crystal.png");
   @Unique
   private boolean lalahack$crystalChams;

   @Inject(
      method = {"render(Lnet/minecraft/client/render/entity/state/EndCrystalEntityRenderState;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;Lnet/minecraft/client/render/state/CameraRenderState;)V"},
      at = {@At("HEAD")}
   )
   private void lalahack$capture(EndCrystalEntityRenderState endCrystalEntityRenderState, MatrixStack matrices, OrderedRenderCommandQueue orderedRenderCommandQueue, CameraRenderState cameraRenderState, CallbackInfo callbackInfo) {
      CrystalChamsModule crystalChamsModule = CrystalChamsModule.INSTANCE;
      this.lalahack$crystalChams = crystalChamsModule != null && crystalChamsModule.isTracked(endCrystalEntityRenderState);
   }

   @Inject(
      method = {"render(Lnet/minecraft/client/render/entity/state/EndCrystalEntityRenderState;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;Lnet/minecraft/client/render/state/CameraRenderState;)V"},
      at = {@At("RETURN")}
   )
   private void lalahack$release(EndCrystalEntityRenderState endCrystalEntityRenderState, MatrixStack matrices, OrderedRenderCommandQueue orderedRenderCommandQueue, CameraRenderState cameraRenderState, CallbackInfo callbackInfo) {
      this.lalahack$crystalChams = false;
   }

   @Redirect(
      method = {"render(Lnet/minecraft/client/render/entity/state/EndCrystalEntityRenderState;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;Lnet/minecraft/client/render/state/CameraRenderState;)V"},
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/util/math/MatrixStack;scale(FFF)V"
      )
   )
   private void lalahack$scale(MatrixStack matrices, float value, float value2, float value3) {
      CrystalChamsModule crystalChamsModule = CrystalChamsModule.INSTANCE;
      if (this.lalahack$crystalChams && crystalChamsModule != null) {
         float value4 = crystalChamsModule.getScaleSetting();
         matrices.scale(value * value4, value2 * value4, value3 * value4);
      } else {
         matrices.scale(value, value2, value3);
      }
   }

   @Redirect(
      method = {"render(Lnet/minecraft/client/render/entity/state/EndCrystalEntityRenderState;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;Lnet/minecraft/client/render/state/CameraRenderState;)V"},
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;submitModel(Lnet/minecraft/client/model/Model;Ljava/lang/Object;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/RenderLayer;IIILnet/minecraft/client/render/command/ModelCommandRenderer$CrumblingOverlayCommand;)V"
      )
   )
   private void lalahack$model(OrderedRenderCommandQueue orderedRenderCommandQueue, Model model2, Object object, MatrixStack matrices, RenderLayer renderLayer, int index, int index2, int index3, net.minecraft.client.render.command.ModelCommandRenderer.CrumblingOverlayCommand crumblingOverlayCommand) {
      CrystalChamsModule crystalChamsModule = CrystalChamsModule.INSTANCE;
      if (this.lalahack$crystalChams && crystalChamsModule != null) {
         crystalChamsModule.cacheModel(object, model2);
         boolean flag = this.model.base.visible;
         this.model.base.visible = (Boolean)crystalChamsModule.vanillaBaseSetting.getValue() && ((EndCrystalEntityRenderState)object).baseVisible;
         int index4 = crystalChamsModule.getModelAlphaArgb();
         if (ColorHelper.getAlpha(index4) < 255) {
            renderLayer = RenderLayers.entityTranslucent(OYVEY$END_CRYSTAL_TEXTURE);
         }

         orderedRenderCommandQueue.submitModel(model2, object, matrices, renderLayer, index, index2, index4, (Sprite)null, index3, crumblingOverlayCommand);
         this.model.base.visible = flag;
      } else {
         orderedRenderCommandQueue.submitModel(model2, object, matrices, renderLayer, index, index2, index3, crumblingOverlayCommand);
      }
   }
}
