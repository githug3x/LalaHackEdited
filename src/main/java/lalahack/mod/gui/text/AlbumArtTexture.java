package lalahack.mod.gui.text;

import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
public class AlbumArtTexture {
   public final Identifier identifier;
   final NativeImageBackedTexture nativeImageBackedTexture;
   public long timeValue;

   public AlbumArtTexture(Identifier id, NativeImageBackedTexture nativeImageBackedTexture2) {
      this.identifier = id;
      this.nativeImageBackedTexture = nativeImageBackedTexture2;
      this.timeValue = System.currentTimeMillis();
   }

   public void destroyAlbumArtTexture() {

      try {
         MinecraftClient client = MinecraftClient.getInstance();
         if (client != null && client.getTextureManager() != null) {
            client.getTextureManager().destroyTexture(this.identifier);
            return;
         }
      } catch (Throwable cause) {
      }

      try {
         if (this.nativeImageBackedTexture != null) {
            this.nativeImageBackedTexture.close();
         }
      } catch (Throwable caught) {
      }
   }
}
