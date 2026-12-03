package lalahack.api.events.world;

import net.minecraft.entity.Entity;
import net.minecraft.entity.Entity.RemovalReason;
import lalahack.api.events.base.Event;
public class EntityRemoveEvent extends Event {
   private final Entity removedEntity;
   private final net.minecraft.entity.Entity.RemovalReason removalReason;

   public EntityRemoveEvent(Entity entity, net.minecraft.entity.Entity.RemovalReason removalReason2) {
      this.removedEntity = entity;
      this.removalReason = removalReason2;
   }

   public Entity getEntity2() {
      return this.removedEntity;
   }

   public net.minecraft.entity.Entity.RemovalReason getRemovalReason() {
      return this.removalReason;
   }
}
