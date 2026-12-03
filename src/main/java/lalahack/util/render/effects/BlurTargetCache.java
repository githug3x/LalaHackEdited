package lalahack.util.render.effects;

import java.util.LinkedHashMap;
import java.util.Map.Entry;
import lalahack.util.render.graphics.BlurFramebufferPair;
public class BlurTargetCache extends LinkedHashMap {
   public BlurTargetCache(int index, float value, boolean flag) {
      super(index, value, flag);
   }

   @Override
   protected boolean removeEldestEntry(Entry entry) {
      if (this.size() <= 4) {
         return false;
      } else {
         ((BlurFramebufferPair)entry.getValue()).release();
         return true;
      }
   }
}
