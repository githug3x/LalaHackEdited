package lalahack.util.misc.game;

public class MotionPrediction {
   private final boolean flagValue;
   private final double ratio;
   private final double upwardScale;
   private final double downwardScale;

   public MotionPrediction(
      boolean IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIIl,
      double IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllI1l,
      double IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlI,
      double IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIl1
   ) {
      IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllI1l = clampVerticalRatio(IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllI1l);
      IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlI = clampVerticalRatio(IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlI);
      IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIl1 = clampVerticalRatio(IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIl1);
      this.flagValue = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIIl;
      this.ratio = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllI1l;
      this.upwardScale = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlI;
      this.downwardScale = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIl1;
   }

   private static double clampVerticalRatio(double value) {
      return Double.isFinite(value) ? Math.max(0.0, Math.min(value, 5.0)) : 1.0;
   }

   public boolean isFlagValue() {
      return this.flagValue;
   }

   public double getRatio() {
      return this.ratio;
   }

   public double getRatio2() {
      return this.upwardScale;
   }

   public double getRatio3() {
      return this.downwardScale;
   }
}
