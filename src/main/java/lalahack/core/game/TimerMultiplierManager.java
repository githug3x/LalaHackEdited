package lalahack.core.game;

import java.util.IdentityHashMap;
import java.util.Map;
import lalahack.api.events.base.TimerSpeedOverride;

public final class TimerMultiplierManager {
   private final Map<Object, TimerSpeedOverride> mapValue = new IdentityHashMap<>();
   private long timeValue;

   public synchronized void setOverride(Object object, float value, int index) {
      if (object != null) {
         if (Float.isFinite(value) && !(value <= 0.0F)) {
            this.mapValue.put(object, new TimerSpeedOverride(value, index, ++this.timeValue));
            this.recomputeMultiplier();
         } else {
            this.removeOverride(object);
         }
      }
   }

   public synchronized void removeOverride(Object object) {
      if (object != null && this.mapValue.remove(object) != null) {
         this.recomputeMultiplier();
      }
   }

   public synchronized void clearOverrides() {
      this.mapValue.clear();
      lalahack.LaLaHack.timerMultiplier = 1.0F;
   }

   private void recomputeMultiplier() {
      TimerSpeedOverride timerSpeedOverride = null;

      for (TimerSpeedOverride timerSpeedOverride2 : this.mapValue.values()) {
         if (timerSpeedOverride == null || timerSpeedOverride2.getCountValue() > timerSpeedOverride.getCountValue() || timerSpeedOverride2.getCountValue() == timerSpeedOverride.getCountValue() && timerSpeedOverride2.getTimeValue() > timerSpeedOverride.getTimeValue()) {
            timerSpeedOverride = timerSpeedOverride2;
         }
      }

      lalahack.LaLaHack.timerMultiplier = timerSpeedOverride == null ? 1.0F : timerSpeedOverride.getAmount();
   }
}
