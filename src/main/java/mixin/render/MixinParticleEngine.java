package mixin.render;
import net.minecraft.client.particle.ElderGuardianParticle;
import net.minecraft.client.particle.CampfireSmokeParticle;
import net.minecraft.client.particle.FireworksSparkParticle;
import net.minecraft.client.particle.ExplosionLargeParticle;
import net.minecraft.client.particle.ParticleManager;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.SpellParticle;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import lalahack.mod.modules.render.NoRenderModule;

@Mixin({ParticleManager.class})
public class MixinParticleEngine {
   @Inject(
      method = {"addParticle(Lnet/minecraft/client/particle/Particle;)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void lalahack$noParticle(Particle particle, CallbackInfo callbackInfo) {
      NoRenderModule noRenderModule = NoRenderModule.getNoRenderModule();
      if (noRenderModule != null && noRenderModule.isEnabled() && particle != null) {
         boolean flag = (Boolean)noRenderModule.effectSetting.getValue() && particle instanceof SpellParticle
            || (Boolean)noRenderModule.guardianSetting.getValue() && particle instanceof ElderGuardianParticle
            || (Boolean)noRenderModule.explosionsSetting.getValue() && particle instanceof ExplosionLargeParticle
            || (Boolean)noRenderModule.campFireSetting.getValue() && particle instanceof CampfireSmokeParticle
            || (Boolean)noRenderModule.fireworksSetting.getValue() && particle.getClass().getEnclosingClass() == FireworksSparkParticle.class;
         if (flag) {
            callbackInfo.cancel();
         }
      }
   }
}
