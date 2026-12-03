package lalahack.api.events.render;

import net.minecraft.client.gui.DrawContext;
import lalahack.api.events.base.Event;
public class Render2DEvent extends Event {
   private final DrawContext context;
   private final float amount;

   public Render2DEvent(DrawContext context2, float value) {
      super();
      this.context = context2;
      this.amount = value;
   }

   public DrawContext getContext() {
      return this.context;
   }

   public float getAmount() {
      return this.amount;
   }
}
