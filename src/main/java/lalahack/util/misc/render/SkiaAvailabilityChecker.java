package lalahack.util.misc.render;

import io.github.humbleui.skija.ColorAlphaType;
import io.github.humbleui.skija.ColorType;
import io.github.humbleui.skija.ImageInfo;
import io.github.humbleui.skija.Surface;

public final class SkiaAvailabilityChecker {
   private static boolean flagValue;
   private static boolean available;

   private SkiaAvailabilityChecker() {
   }

   public static boolean isAvailable() {
      if (!flagValue) {
         flagValue = true;

         try {
            Surface surface = Surface.makeRaster(new ImageInfo(1, 1, ColorType.RGBA_8888, ColorAlphaType.PREMUL, null));
            surface.close();
            available = true;
         } catch (Throwable cause) {
            available = false;
            if (lalahack.LaLaHack.LOGGER != null) {
               lalahack.LaLaHack.LOGGER.warn("Skia backend unavailable, Skia HUD features fall back to legacy rendering", cause);
            }
         }
      }

      return available;
   }
}
