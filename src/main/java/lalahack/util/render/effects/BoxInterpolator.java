package lalahack.util.render.effects;

import net.minecraft.util.math.Box;
import lalahack.util.misc.support.SmoothedFloat;
public class BoxInterpolator {
   private final SmoothedFloat smoothedFloat = new SmoothedFloat();
   private final SmoothedFloat smoothMinY = new SmoothedFloat();
   private final SmoothedFloat smoothMinZ = new SmoothedFloat();
   private final SmoothedFloat smoothMaxX = new SmoothedFloat();
   private final SmoothedFloat smoothMaxY = new SmoothedFloat();
   private final SmoothedFloat smoothMaxZ = new SmoothedFloat();
   private final SmoothedFloat[] smoothedFloatArray = new SmoothedFloat[]{
      this.smoothedFloat, this.smoothMinY, this.smoothMinZ, this.smoothMaxX, this.smoothMaxY, this.smoothMaxZ
   };

   public BoxInterpolator() {
   }

   public void updateInterpolation(float value, float value2) {
      SmoothedFloat[] value3 = this.smoothedFloatArray;

      for (SmoothedFloat smoothedFloat7 : value3) {
         smoothedFloat7.update(value, value2);
      }
   }

   public void setTargetBox(Box box, boolean flag) {
      if (flag) {
         this.smoothedFloat.setAmount2((float)box.minX);
         this.smoothMinY.setAmount2((float)box.minY);
         this.smoothMinZ.setAmount2((float)box.minZ);
         this.smoothMaxX.setAmount2((float)box.maxX);
         this.smoothMaxY.setAmount2((float)box.maxY);
         this.smoothMaxZ.setAmount2((float)box.maxZ);
      } else {
         this.smoothedFloat.setAmount((float)box.minX);
         this.smoothMinY.setAmount((float)box.minY);
         this.smoothMinZ.setAmount((float)box.minZ);
         this.smoothMaxX.setAmount((float)box.maxX);
         this.smoothMaxY.setAmount((float)box.maxY);
         this.smoothMaxZ.setAmount((float)box.maxZ);
      }
   }

   public Box createBox() {
      return new Box(
         (double)this.smoothedFloat.getAmount2(),
         (double)this.smoothMinY.getAmount2(),
         (double)this.smoothMinZ.getAmount2(),
         (double)this.smoothMaxX.getAmount2(),
         (double)this.smoothMaxY.getAmount2(),
         (double)this.smoothMaxZ.getAmount2()
      );
   }
}
