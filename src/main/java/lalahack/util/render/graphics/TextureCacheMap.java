package lalahack.util.render.graphics;

import java.util.LinkedHashMap;
import java.util.Map.Entry;
import lalahack.mod.gui.render.SkiaGlowRenderer;
import lalahack.util.misc.render.SkiaGlowSprite;
public class TextureCacheMap extends LinkedHashMap {
   public TextureCacheMap(int index, float value, boolean flag) {
      super(index, value, flag);
   }

   @Override
   protected boolean removeEldestEntry(Entry entry) {
      if (this.size() <= 128) {
         return false;
      } else {
         SkiaGlowRenderer.listValue.add((SkiaGlowSprite)entry.getValue());
         return true;
      }
   }
}
