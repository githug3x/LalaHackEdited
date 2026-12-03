package lalahack.util.render.effects;

import net.minecraft.util.math.Box;
public class BoxRenderData {
   final Box box;
   final int countValue;
   final int outlineColor;
   final int glowColor;
   final float amount;
   final boolean flagValue;

   public BoxRenderData(
      Box IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlll11II,
      int IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllllIIl,
      int IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllllII1,
      int IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllllI1l,
      float IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIII,
      boolean IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll1lI1l
   ) {
      this.box = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlll11II;
      this.countValue = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllllIIl;
      this.outlineColor = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllllII1;
      this.glowColor = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllllI1l;
      this.amount = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIII;
      this.flagValue = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll1lI1l;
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

   public int getCountValue3() {
      return this.glowColor;
   }

   public float getAmount() {
      return this.amount;
   }

   public boolean isFlagValue() {
      return this.flagValue;
   }
}
