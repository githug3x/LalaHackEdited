package lalahack.util.entity.world;

import net.minecraft.util.math.Box;
public class HoleRenderEntry {
   public final Box box;
   public final int countValue;
   public final int outlineColor;
   public final float amount;

   public HoleRenderEntry(
      Box IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll1111I,
      int IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllllI1I,
      int IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllll1Il,
      float IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllllI11
   ) {
      this.box = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll1111I;
      this.countValue = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllllI1I;
      this.outlineColor = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllll1Il;
      this.amount = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllllI11;
   }

   public Box getBox() {
      return this.box;
   }

   public int getCountValue() {
      return this.countValue;
   }

   public int getCountValue2() {
      return this.outlineColor;
   }

   public float getAmount() {
      return this.amount;
   }
}
