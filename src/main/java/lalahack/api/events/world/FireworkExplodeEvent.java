package lalahack.api.events.world;

import net.minecraft.entity.projectile.FireworkRocketEntity;
import lalahack.api.events.base.Event;
public class FireworkExplodeEvent extends Event {
   public final FireworkRocketEntity fireworkRocketEntity;

   public FireworkExplodeEvent(FireworkRocketEntity fireworkRocketEntity2) {
      this.fireworkRocketEntity = fireworkRocketEntity2;
   }
}
