package lalahack.mod.gui.support;

import java.util.concurrent.CopyOnWriteArrayList;
public class ClickRateCounter {
   private final CopyOnWriteArrayList<Long> copyOnWriteArrayList = new CopyOnWriteArrayList<>();

   public void recordClick() {
      this.copyOnWriteArrayList.add(System.currentTimeMillis() + 1000L);
   }

   public int getClickCount() {
      long now = System.currentTimeMillis();

      while (!this.copyOnWriteArrayList.isEmpty() && this.copyOnWriteArrayList.getFirst() != null && this.copyOnWriteArrayList.getFirst() < now) {
         this.copyOnWriteArrayList.remove(0);
      }

      return this.copyOnWriteArrayList.size();
   }
}
