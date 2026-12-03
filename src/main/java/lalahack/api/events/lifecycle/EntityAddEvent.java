package lalahack.api.events.lifecycle;

import net.minecraft.entity.Entity;
import lalahack.api.events.base.Event;
public class EntityAddEvent extends Event {
   private final Entity addedEntity;

   public EntityAddEvent(Entity entity) {
      this.addedEntity = entity;
   }

   public Entity getEntity2() {
      return this.addedEntity;
   }
}
