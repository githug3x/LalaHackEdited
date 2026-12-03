package lalahack.mod.gui.text;

public class TextLayout {
   final PositionedGlyph[] positionedGlyphArray;
   final float amount;

   TextLayout(
      PositionedGlyph[] IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIIIIl, float IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlllI
   ) {
      this.positionedGlyphArray = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIIIIl;
      this.amount = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlllI;
   }

   public PositionedGlyph[] getPositionedGlyphArray() {
      return this.positionedGlyphArray;
   }

   public float getAmount() {
      return this.amount;
   }
}
