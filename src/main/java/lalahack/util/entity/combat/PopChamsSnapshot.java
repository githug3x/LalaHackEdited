package lalahack.util.entity.combat;

public class PopChamsSnapshot {
   public final double ratio;
   public final double posY;
   public final double posZ;
   public final float amount;
   public final float headYaw;
   public final float pitch;
   public final long timeValue;
   public final long durationMillis;

   public PopChamsSnapshot(double value, double value2, double value3, float value4, float value5, float value6, long time) {
      this.ratio = value;
      this.posY = value2;
      this.posZ = value3;
      this.amount = value4;
      this.headYaw = value5;
      this.pitch = value6;
      this.timeValue = System.currentTimeMillis();
      this.durationMillis = time;
   }
}
