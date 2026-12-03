package lalahack.api.events.lifecycle;

import net.minecraft.entity.LivingEntity;
import lalahack.api.events.base.Event;
public class PlayerDeathEvent extends Event {
   private final LivingEntity livingEntity;

   public PlayerDeathEvent(LivingEntity entity) {
      this.livingEntity = entity;
   }

   public LivingEntity getLivingEntity() {
      return this.livingEntity;
   }
}
