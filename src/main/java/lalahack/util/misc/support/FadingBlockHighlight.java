package lalahack.util.misc.support;

import java.awt.Color;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
public class FadingBlockHighlight {
   public final BlockPos blockPos;
   public final Box box;
   public final Color color;
   public final Color lineColor;
   public final float amount;
   public final boolean flagValue;
   private final long timeValue;
   private final long fadeDuration;

   public FadingBlockHighlight(
      BlockPos IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll1Il1,
      Box IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllI1Il,
      Color IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll1Ill,
      Color IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll1IlI,
      float IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll1IIl,
      boolean IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIl11,
      long IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllI1II,
      long IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllI1lI
   ) {
      this.blockPos = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll1Il1;
      this.box = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllI1Il;
      this.color = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll1Ill;
      this.lineColor = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll1IlI;
      this.amount = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll1IIl;
      this.flagValue = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIl11;
      this.timeValue = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllI1II;
      this.fadeDuration = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllI1lI;
   }

   public boolean isExpired(long time) {
      return this.fadeDuration <= 0L || this.timeValue + this.fadeDuration < time;
   }

   public Color applyFade(Color color3, long time) {
      if (this.fadeDuration <= 0L) {
         return color3;
      } else {
         float value = (float)color3.getAlpha();
         int index = (int)Math.max(0.0F, Math.min(value, value / (float)this.fadeDuration * (float)(this.timeValue + this.fadeDuration - time)));
         return new Color(color3.getRed(), color3.getGreen(), color3.getBlue(), index);
      }
   }

   public BlockPos getBlockPos() {
      return this.blockPos;
   }

   public Box getBox() {
      return this.box;
   }

   public Color getColor() {
      return this.color;
   }

   public Color getColor2() {
      return this.lineColor;
   }

   public float getAmount() {
      return this.amount;
   }

   public boolean isFlagValue() {
      return this.flagValue;
   }

   public long getTimeValue() {
      return this.timeValue;
   }

   public long getTimeValue2() {
      return this.fadeDuration;
   }
}
