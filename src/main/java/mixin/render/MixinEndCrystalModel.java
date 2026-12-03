package mixin.render;
import net.minecraft.client.render.entity.state.EndCrystalEntityRenderState;
import net.minecraft.client.render.entity.EndCrystalEntityRenderer;
import net.minecraft.client.render.entity.model.EndCrystalEntityModel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import lalahack.mod.modules.render.CrystalChamsModule;

@Mixin({EndCrystalEntityModel.class})
public class MixinEndCrystalModel {
   @Unique
   private EndCrystalEntityRenderState lalahack$current;

   @Redirect(
      method = {"setAngles(Lnet/minecraft/client/render/entity/state/EndCrystalEntityRenderState;)V"},
      at = @At(
         value = "FIELD",
         opcode = 180,
         target = "Lnet/minecraft/client/render/entity/state/EndCrystalEntityRenderState;age:F",
         ordinal = 0
      )
   )
   private float lalahack$spinAge(EndCrystalEntityRenderState endCrystalEntityRenderState) {
      CrystalChamsModule crystalChamsModule = CrystalChamsModule.INSTANCE;
      this.lalahack$current = crystalChamsModule != null && crystalChamsModule.isEnabled() && crystalChamsModule.isTracked(endCrystalEntityRenderState) ? endCrystalEntityRenderState : null;
      return this.lalahack$current != null && crystalChamsModule.spin.getValue() ? endCrystalEntityRenderState.age * (Float)crystalChamsModule.spinSpeed.getValue() : endCrystalEntityRenderState.age;
   }

   @Redirect(
      method = {"setAngles(Lnet/minecraft/client/render/entity/state/EndCrystalEntityRenderState;)V"},
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/render/entity/EndCrystalEntityRenderer;getYOffset(F)F"
      )
   )
   private float lalahack$bobY(float value) {
      float value2 = EndCrystalEntityRenderer.getYOffset(value);
      CrystalChamsModule crystalChamsModule = CrystalChamsModule.INSTANCE;
      return this.lalahack$current != null && crystalChamsModule.bob.getValue() ? (value2 + 1.0F) * (Float)crystalChamsModule.bobHeight.getValue() - 1.0F : value2;
   }

   @Inject(
      method = {"setAngles(Lnet/minecraft/client/render/entity/state/EndCrystalEntityRenderState;)V"},
      at = {@At("TAIL")}
   )
   private void lalahack$applyCrystalScales(EndCrystalEntityRenderState endCrystalEntityRenderState, CallbackInfo callbackInfo) {
      CrystalChamsModule crystalChamsModule = CrystalChamsModule.INSTANCE;
      if (crystalChamsModule != null && crystalChamsModule.isEnabled() && crystalChamsModule.isTracked(endCrystalEntityRenderState)) {
         EndCrystalEntityModel endCrystalEntityModel = (EndCrystalEntityModel)(Object)this;
         boolean flag = (Boolean)crystalChamsModule.vanillaBaseSetting.getValue() && endCrystalEntityRenderState.baseVisible;
         float value = flag ? Math.max(0.01F, (Float)crystalChamsModule.baseScaleSetting.getValue()) : 1.0E-5F;
         endCrystalEntityModel.base.xScale = value;
         endCrystalEntityModel.base.yScale = value;
         endCrystalEntityModel.base.zScale = value;
         boolean flag2 = (Boolean)crystalChamsModule.vanillaOuterSetting.getValue();
         float value2 = flag2 ? Math.max(0.01F, (Float)crystalChamsModule.outerScaleSetting.getValue()) : 1.0E-5F;
         endCrystalEntityModel.outerGlass.xScale = value2;
         endCrystalEntityModel.outerGlass.yScale = value2;
         endCrystalEntityModel.outerGlass.zScale = value2;
         boolean flag3 = (Boolean)crystalChamsModule.vanillaInnerSetting.getValue();
         float value3 = flag3 ? Math.max(0.01F, (Float)crystalChamsModule.innerScaleSetting.getValue()) : 1.0E-5F;
         float value4 = value3 / value2 * 0.875F;
         endCrystalEntityModel.innerGlass.xScale = value4;
         endCrystalEntityModel.innerGlass.yScale = value4;
         endCrystalEntityModel.innerGlass.zScale = value4;
         boolean flag4 = (Boolean)crystalChamsModule.vanillaCoreSetting.getValue();
         float value5 = flag4 ? Math.max(0.01F, (Float)crystalChamsModule.coreScaleSetting.getValue()) : 1.0E-5F;
         float value6 = value5 / value3 * 0.765625F;
         endCrystalEntityModel.cube.xScale = value6;
         endCrystalEntityModel.cube.yScale = value6;
         endCrystalEntityModel.cube.zScale = value6;
         if ((Boolean)crystalChamsModule.baseHeight.getValue()) {
            endCrystalEntityModel.outerGlass.originY = endCrystalEntityModel.outerGlass.originY + (Float)crystalChamsModule.baseHeightOffset.getValue() * 8.0F;
         }
      }
   }
}
