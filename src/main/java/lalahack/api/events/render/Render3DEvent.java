package lalahack.api.events.render;

import net.minecraft.client.util.math.MatrixStack;
import lalahack.api.events.base.Event;
public class Render3DEvent extends Event {
   private final MatrixStack matrices;
   private final float amount;

   public Render3DEvent(MatrixStack matrices2, float value) {
      this.matrices = matrices2;
      this.amount = value;
   }

   public MatrixStack getMatrices() {
      return this.matrices;
   }

   public float getAmount() {
      return this.amount;
   }
}
