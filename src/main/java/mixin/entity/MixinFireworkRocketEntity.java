package mixin.entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.projectile.FireworkRocketEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.MinecraftClient;
import net.minecraft.sound.SoundEvents;
import net.minecraft.sound.SoundCategory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import lalahack.api.events.world.FireworkExplodeEvent;
import lalahack.api.events.world.LookVectorEvent;
import lalahack.api.runtime.Globals;

@Mixin({FireworkRocketEntity.class})
public class MixinFireworkRocketEntity {
   @Shadow
   private int life;

   @Inject(
      method = {"tick"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/entity/projectile/FireworkRocketEntity;updateRotation()V",
         shift = Shift.AFTER
      )},
      cancellable = true
   )
   private void hookTickPre(CallbackInfo callbackInfo) {
      MinecraftClient client = MinecraftClient.getInstance();
      if (client.world != null) {
         FireworkRocketEntity fireworkRocketEntity = (FireworkRocketEntity)(Object)this;
         FireworkExplodeEvent fireworkExplodeEvent = new FireworkExplodeEvent(fireworkRocketEntity);
         Globals.eventBus.post(fireworkExplodeEvent);
         if (fireworkExplodeEvent.isCancelled()) {
            callbackInfo.cancel();
            if (this.life == 0 && !fireworkRocketEntity.isSilent()) {
               client.world
                  .playSoundClient(fireworkRocketEntity.getX(), fireworkRocketEntity.getY(), fireworkRocketEntity.getZ(), SoundEvents.ENTITY_FIREWORK_ROCKET_LAUNCH, SoundCategory.AMBIENT, 3.0F, 1.0F, false);
            }

            this.life++;
            if (client.world.isClient()) {
               client.world
                  .addParticleClient(
                     ParticleTypes.FIREWORK,
                     fireworkRocketEntity.getX(),
                     fireworkRocketEntity.getY(),
                     fireworkRocketEntity.getZ(),
                     client.world.random.nextGaussian() * 0.05,
                     -fireworkRocketEntity.getVelocity().y * 0.5,
                     client.world.random.nextGaussian() * 0.05
                  );
            }
         }
      }
   }

   @Redirect(
      method = {"tick"},
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/entity/LivingEntity;getRotationVector()Lnet/minecraft/util/math/Vec3d;"
      ),
      require = 0
   )
   public Vec3d hookGetLookAngle(LivingEntity entity) {
      LookVectorEvent lookVectorEvent = new LookVectorEvent(entity, entity.getYaw(), entity.getPitch());
      Globals.eventBus.post(lookVectorEvent);
      return lookVectorEvent.isCancelled() ? lookVectorEvent.computeLookVector() : entity.getRotationVector();
   }
}
