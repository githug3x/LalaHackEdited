package mixin.render;
import net.minecraft.client.render.entity.state.EndCrystalEntityRenderState;
import net.minecraft.client.render.entity.state.EntityRenderState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.projectile.PersistentProjectileEntity;
import net.minecraft.entity.projectile.thrown.EggEntity;
import net.minecraft.entity.projectile.thrown.ExperienceBottleEntity;
import net.minecraft.entity.projectile.thrown.PotionEntity;
import net.minecraft.client.render.Frustum;
import net.minecraft.client.render.entity.EntityRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import lalahack.mod.modules.combat.AutoCrystalModule;
import lalahack.mod.modules.render.ChamsModule;
import lalahack.mod.modules.render.CrystalChamsModule;
import lalahack.mod.modules.render.DeadESPModule;
import lalahack.mod.modules.render.NoRenderModule;

@Mixin({EntityRenderer.class})
public class MixinEntityRenderer {
   @Inject(
      method = {"updateRenderState"},
      at = {@At("TAIL")}
   )
   private void lalahack$noEntityEffects(Entity entity, EntityRenderState entityRenderState, float value, CallbackInfo callbackInfo) {
      ChamsModule chamsModule = ChamsModule.INSTANCE;
      if (chamsModule != null && !DeadESPModule.isTrackedEntity(entity)) {
         chamsModule.trackRenderState(entity, entityRenderState);
      }

      DeadESPModule.cacheGlowColor(entity, entityRenderState, 255);
      CrystalChamsModule crystalChamsModule = CrystalChamsModule.INSTANCE;
      if (crystalChamsModule != null && entity instanceof EndCrystalEntity crystal && entityRenderState instanceof EndCrystalEntityRenderState) {
         crystalChamsModule.trackRenderState(crystal, entityRenderState);
      }

      NoRenderModule noRenderModule = NoRenderModule.getNoRenderModule();
      if (noRenderModule != null && noRenderModule.isEnabled()) {
         if ((Boolean)noRenderModule.entityFireSetting.getValue()) {
            entityRenderState.onFire = false;
         }

         if ((Boolean)noRenderModule.invisibleSetting.getValue()) {
            entityRenderState.invisible = false;
         }
      }
   }

   @Inject(
      method = {"shouldRender(Lnet/minecraft/entity/Entity;Lnet/minecraft/client/render/Frustum;DDD)Z"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void lalahack$noEntityTypes(Entity entity, Frustum frustum, double value, double value2, double value3, CallbackInfoReturnable callbackInfoReturnable) {
      if (entity instanceof EndCrystalEntity && AutoCrystalModule.isReadyFor(entity.getId())) {
         callbackInfoReturnable.setReturnValue(false);
      } else {
         NoRenderModule noRenderModule = NoRenderModule.getNoRenderModule();
         if (noRenderModule != null && noRenderModule.isEnabled()) {
            boolean flag = (Boolean)noRenderModule.potionsSetting.getValue() && entity instanceof PotionEntity
               || (Boolean)noRenderModule.xPSetting.getValue() && entity instanceof ExperienceBottleEntity
               || (Boolean)noRenderModule.arrowsSetting.getValue() && entity instanceof PersistentProjectileEntity
               || (Boolean)noRenderModule.eggsSetting.getValue() && entity instanceof EggEntity
               || (Boolean)noRenderModule.itemsSetting.getValue() && entity instanceof ItemEntity;
            if (flag) {
               callbackInfoReturnable.setReturnValue(false);
            }
         }
      }
   }
}
