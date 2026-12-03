package lalahack.mod.gui.hud;

import java.util.Arrays;
import lalahack.mod.settings.enums.ui.Configurable;
import lalahack.util.types.helpers.StopwatchTimer;
public class FpsTracker extends Configurable {
   private final float[] floatArray = new float[10];
   private final StopwatchTimer stopwatch = new StopwatchTimer();
   private float amount = 20.0F;
   private long timeValue = -1L;
   private String label = "";

   public void resetCounter() {
      this.stopwatch.reset();
   }

   public void tickFps() {
      long now = System.currentTimeMillis();
      if (this.timeValue == -1L) {
         this.timeValue = now;
      } else {
         long time = now - this.timeValue;
         float value = (float)time / 20.0F;
         if (value == 0.0F) {
            value = 50.0F;
         }

         float value2;
         if ((value2 = 1000.0F / value) > 20.0F) {
            value2 = 20.0F;
         }

         System.arraycopy(this.floatArray, 0, this.floatArray, 1, this.floatArray.length - 1);
         this.floatArray[0] = value2;
         double value3 = 0.0;

         for (float value4 : this.floatArray) {
            value3 += (double)value4;
         }

         if ((value3 = value3 / (double)this.floatArray.length) > 20.0) {
            value3 = 20.0;
         }

         this.amount = (float)value3;
         this.timeValue = now;
      }
   }

   @Override
   public void resetAllSettings() {
      Arrays.fill(this.floatArray, 20.0F);
      this.amount = 20.0F;
   }

   public boolean hasSampleWindowElapsed() {
      return this.stopwatch.hasElapsed(2000L);
   }

   public long getElapsedMillis() {
      return this.stopwatch.toMillis();
   }

   public float calculateTickRate() {
      return 20.0F / this.amount;
   }

   public float getAmount() {
      return this.amount;
   }

   public String getLabel() {
      return this.label;
   }

   public void setLabel(String text) {
      this.label = text;
   }

   public int getPing() {
      if (isNotInGame()) {
         return 0;
      } else {
         try {
            return mc.getNetworkHandler().getPlayerListEntry(mc.player.getGameProfile().name()).getLatency();
         } catch (Throwable cause) {
            return 0;
         }
      }
   }
}
