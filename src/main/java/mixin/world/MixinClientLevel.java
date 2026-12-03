package mixin.world;
import net.minecraft.entity.Entity;
import net.minecraft.entity.Entity.RemovalReason;
import net.minecraft.client.world.ClientWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import lalahack.api.events.lifecycle.EntityAddEvent;
import lalahack.api.events.lifecycle.EntityAddedEvent;
import lalahack.api.events.world.EntityRemoveEvent;
import lalahack.api.runtime.Globals;

@Mixin({ClientWorld.class})
public class MixinClientLevel {
   @Inject(
      method = {"addEntity"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void lalahack$onAddEntity(Entity entity, CallbackInfo callbackInfo) {
      if (Globals.eventBus.post(new EntityAddEvent(entity))) {
         callbackInfo.cancel();
      }
   }

   @Inject(
      method = {"addEntity"},
      at = {@At("TAIL")}
   )
   private void lalahack$onEntityAdded(Entity entity, CallbackInfo callbackInfo) {
      Globals.eventBus.post(new EntityAddedEvent(entity));
   }

   @Inject(
      method = {"removeEntity"},
      at = {@At("HEAD")}
   )
   private void lalahack$onRemoveEntity(int index, net.minecraft.entity.Entity.RemovalReason removalReason, CallbackInfo callbackInfo) {
      Entity entity = ((ClientWorld)(Object)this).getEntityById(index);
      if (entity != null) {
         Globals.eventBus.post(new EntityRemoveEvent(entity, removalReason));
      }
   }
}
