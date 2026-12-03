package lalahack.mod.gui.text;

public class LhGlyphMetrics {
   final float amount;
   final float textureV;
   final int countValue;
   final int glyphHeight;
   final float advance;
   final int bearingX;
   final int bearingY;

   LhGlyphMetrics(
      float IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlllllI1,
      float IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlllllII,
      int IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll1l1lI,
      int IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll1ll1I,
      float IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlllll1l,
      int IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll1l1ll,
      int IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll1l1l1
   ) {
      this.amount = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlllllI1;
      this.textureV = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlllllII;
      this.countValue = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll1l1lI;
      this.glyphHeight = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll1ll1I;
      this.advance = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlllll1l;
      this.bearingX = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll1l1ll;
      this.bearingY = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll1l1l1;
   }

   public float getAmount() {
      return this.amount;
   }

   public float getAmount2() {
      return this.textureV;
   }

   public int getCountValue() {
      return this.countValue;
   }

   public int getCountValue2() {
      return this.glyphHeight;
   }

   public float getAmount3() {
      return this.advance;
   }

   public int getCountValue3() {
      return this.bearingX;
   }

   public int getCountValue4() {
      return this.bearingY;
   }
}
