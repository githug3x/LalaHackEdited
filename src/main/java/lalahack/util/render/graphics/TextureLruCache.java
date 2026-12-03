package lalahack.util.render.graphics;

import java.util.LinkedHashMap;
import java.util.Map.Entry;
import net.minecraft.client.MinecraftClient;
import lalahack.core.media.AlbumArtCacheManager;
import lalahack.mod.gui.text.AlbumArtTexture;
public class TextureLruCache extends LinkedHashMap {
   final AlbumArtCacheManager albumArtCacheManager;

   public TextureLruCache(AlbumArtCacheManager albumArtCacheManager2, int index, float value, boolean flag) {
      super(index, value, flag);
      this.albumArtCacheManager = albumArtCacheManager2;
   }

   @Override
   protected boolean removeEldestEntry(Entry entry) {
      if (this.size() > 100) {
         MinecraftClient.getInstance().execute(() -> disposeEldestEntry(entry));
         return true;
      } else {
         return false;
      }
   }

   private static void disposeEldestEntry(Entry entry) {
      ((AlbumArtTexture)entry.getValue()).destroyAlbumArtTexture();
   }
}
