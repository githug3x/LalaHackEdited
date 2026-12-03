package lalahack.mod.gui.text;

public class PositionedGlyph {
   final LhGlyphMetrics lhGlyphMetrics;
   final float amount;
   final int countValue;
   private final int tintColor;

   PositionedGlyph(
      LhGlyphMetrics IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll1lIll,
      float IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlllll1I,
      int IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlllll11,
      int IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllll1ll
   ) {
      this.lhGlyphMetrics = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll1lIll;
      this.amount = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlllll1I;
      this.countValue = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlllll11;
      this.tintColor = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllll1ll;
   }

   int applyTint(int index, boolean flag) {
      return !flag && this.tintColor != -1 ? index & 0xFF000000 | this.tintColor : index;
   }

   public LhGlyphMetrics getLhGlyphMetrics() {
      return this.lhGlyphMetrics;
   }

   public float getAmount() {
      return this.amount;
   }

   public int getCountValue() {
      return this.countValue;
   }

   public int getCountValue2() {
      return this.tintColor;
   }
}
