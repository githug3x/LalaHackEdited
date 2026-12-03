package lalahack.util.misc.game;

import net.minecraft.util.math.Direction.Axis;
public class PushOffset {
   public final net.minecraft.util.math.Direction.Axis axis;
   public final int countValue;
   public final double ratio;

   public PushOffset(net.minecraft.util.math.Direction.Axis axis2, int index, double value) {
      this.axis = axis2;
      this.countValue = index;
      this.ratio = value;
   }
}
