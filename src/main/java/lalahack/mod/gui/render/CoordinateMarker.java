package lalahack.mod.gui.render;

import java.awt.Color;
import java.lang.runtime.ObjectMethods;
import net.minecraft.util.math.BlockPos;
public class CoordinateMarker {
   private final String label;
   private final BlockPos blockPos;
   private final Color color;
   private final long timeValue;

   public CoordinateMarker(
      String IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll1I1I,
      BlockPos IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllI1l1,
      Color IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllI1I1,
      long IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll1I1l
   ) {
      this.label = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll1I1I;
      this.blockPos = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllI1l1;
      this.color = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllI1I1;
      this.timeValue = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll1I1l;
   }

   public final String formatDebugString() {
      return "CoordinateMarker[" + "label=" + this.label + ", " + "blockPos=" + this.blockPos + ", " + "color=" + this.color + ", " + "timeValue=" + this.timeValue + "]";
   }

   public final int hash() {
      return java.util.Objects.hash(this.label, this.blockPos, this.color, this.timeValue);
   }

   public final boolean equalsMarker(Object object) {
      if (this == object) {
         return true;
      } else if (!(object instanceof CoordinateMarker)) {
         return false;
      } else {
         CoordinateMarker o = (CoordinateMarker)object;
         return java.util.Objects.equals(this.label, o.label)
            && java.util.Objects.equals(this.blockPos, o.blockPos)
            && java.util.Objects.equals(this.color, o.color)
            && this.timeValue == o.timeValue;
      }
   }

   public String getLabel() {
      return this.label;
   }

   public BlockPos getBlockPos() {
      return this.blockPos;
   }

   public Color getColor() {
      return this.color;
   }

   public long getTimeValue() {
      return this.timeValue;
   }
}
