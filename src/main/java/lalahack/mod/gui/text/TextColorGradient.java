package lalahack.mod.gui.text;

public class TextColorGradient {
   private final int countValue;
   private final int endColor;
   private final float amount;

   TextColorGradient(
      int IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllI11ll,
      int IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllI1l11,
      float IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllI1I11
   ) {
      this.countValue = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllI11ll;
      this.endColor = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllI1l11;
      this.amount = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllI1I11;
   }

   int getColorAt(float value) {
      float value2 = Math.max(0.0F, Math.min(1.0F, value / this.amount));
      int index = lerpChannel(this.countValue >>> 24 & 0xFF, this.endColor >>> 24 & 0xFF, value2);
      int index2 = lerpChannel(this.countValue >>> 16 & 0xFF, this.endColor >>> 16 & 0xFF, value2);
      int index3 = lerpChannel(this.countValue >>> 8 & 0xFF, this.endColor >>> 8 & 0xFF, value2);
      int index4 = lerpChannel(this.countValue & 0xFF, this.endColor & 0xFF, value2);
      return index << 24 | index2 << 16 | index3 << 8 | index4;
   }

   private static int lerpChannel(int index, int index2, float value) {
      return index + Math.round((float)(index2 - index) * value);
   }

   public int getCountValue() {
      return this.countValue;
   }

   public int getCountValue2() {
      return this.endColor;
   }

   public float getAmount() {
      return this.amount;
   }
}
