package mixin.render;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.entity.LightningEntityRenderer;
import java.awt.Color;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import lalahack.mod.modules.render.AmbienceModule;

@Mixin({LightningEntityRenderer.class})
public class MixinLightningBoltRenderer {
   @Redirect(
      method = {"drawBranch"},
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/render/VertexConsumer;color(FFFF)Lnet/minecraft/client/render/VertexConsumer;"
      )
   )
   private static VertexConsumer lalahack$lightningColor(VertexConsumer consumer, float value, float value2, float value3, float value4) {
      AmbienceModule ambienceModule = AmbienceModule.INSTANCE;
      if (ambienceModule != null && ambienceModule.isEnabled() && (Boolean)ambienceModule.lightningSetting.getValue()) {
         Color color = (Color)ambienceModule.lightningColorSetting.getValue();
         return consumer.color(
            (float)color.getRed() / 255.0F, (float)color.getGreen() / 255.0F, (float)color.getBlue() / 255.0F, (float)color.getAlpha() / 255.0F
         );
      } else {
         return consumer.color(value, value2, value3, value4);
      }
   }
}
