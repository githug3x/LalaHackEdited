package lalahack.util.misc.render;

import net.minecraft.util.Identifier;
public class SkiaGlowSprite {
   private final Identifier identifier;
   private final Identifier textureId;
   private final int countValue;
   private final int height;
   private final int halfExtent;
   private final float amount;

   public SkiaGlowSprite(
      Identifier IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll1IIll,
      Identifier IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll1IIlI,
      int IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIII1I,
      int IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIIIl1,
      int IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIII1l,
      float IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllll1II
   ) {
      this.identifier = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll1IIll;
      this.textureId = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll1IIlI;
      this.countValue = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIII1I;
      this.height = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIIIl1;
      this.halfExtent = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIII1l;
      this.amount = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllll1II;
   }

   public Identifier getIdentifier() {
      return this.identifier;
   }

   public Identifier getIdentifier2() {
      return this.textureId;
   }

   public int getCountValue() {
      return this.countValue;
   }

   public int getCountValue2() {
      return this.height;
   }

   public int getCountValue3() {
      return this.halfExtent;
   }

   public float getAmount() {
      return this.amount;
   }
}
