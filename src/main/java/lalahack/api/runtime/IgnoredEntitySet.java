package lalahack.api.runtime;

import java.util.Set;
import java.util.concurrent.ConcurrentSkipListSet;
public class IgnoredEntitySet {
   private final Set setValue = new ConcurrentSkipListSet();

   public boolean containsEntity(int index) {
      return this.setValue.contains(index);
   }

   public void addEntity(int index) {
      this.setValue.add(index);
   }

   public void clearEntities() {
      this.setValue.clear();
   }
}
