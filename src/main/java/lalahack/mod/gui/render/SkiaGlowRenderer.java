package lalahack.mod.gui.render;

import io.github.humbleui.skija.Bitmap;
import io.github.humbleui.skija.Canvas;
import io.github.humbleui.skija.ColorAlphaType;
import io.github.humbleui.skija.ColorType;
import io.github.humbleui.skija.FilterBlurMode;
import io.github.humbleui.skija.Font;
import io.github.humbleui.skija.FontMetrics;
import io.github.humbleui.skija.ImageInfo;
import io.github.humbleui.skija.MaskFilter;
import io.github.humbleui.skija.Paint;
import io.github.humbleui.skija.Path;
import io.github.humbleui.skija.Surface;
import io.github.humbleui.types.RRect;
import io.github.humbleui.types.Rect;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.client.texture.TextureManager;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import org.lwjgl.system.MemoryUtil;
import lalahack.util.gui.FontCache;
import lalahack.util.gui.SkiaDrawCallback;
import lalahack.util.misc.render.SkiaAvailabilityChecker;
import lalahack.util.misc.render.SkiaGlowSprite;
import lalahack.util.render.graphics.TextureCacheMap;

public final class SkiaGlowRenderer {
   private static final AtomicLong constantValue = new AtomicLong();
   private static final Set<String> setValue = ConcurrentHashMap.newKeySet();
   private static final LinkedHashMap<String, SkiaGlowSprite> glowSpriteCache = new TextureCacheMap(256, 0.75F, true);
   public static final List<SkiaGlowSprite> listValue = new ArrayList<>();
   private static final Map<String, SkiaGlowSprite> mapValue = new HashMap<>();

   private static void clearTextureCache() {
      if (!listValue.isEmpty()) {
         TextureManager textureManager = MinecraftClient.getInstance().getTextureManager();

         for (SkiaGlowSprite skiaGlowSprite : listValue) {
            if (skiaGlowSprite.getIdentifier() != null) {
               textureManager.destroyTexture(skiaGlowSprite.getIdentifier());
            }

            if (skiaGlowSprite.getIdentifier2() != null) {
               textureManager.destroyTexture(skiaGlowSprite.getIdentifier2());
            }
         }

         listValue.clear();
      }
   }

   private SkiaGlowRenderer() {
   }

   public static void drawGlowText(DrawContext context, String text, float value, float value2, int index, int index2, float value3, float value4, float value5) {
      drawGlowText(context, FontCache.getFont(value5), text, value, value2, index, index2, value3, value4, value5, FontCache.getFontFamilyLabel());
   }

   public static void drawGlowText(
      DrawContext context, Font font, String text, float value, float value2, int index, int index2, float value3, float value4, float value5, String text2
   ) {
      if (SkiaAvailabilityChecker.isAvailable() && text != null && !text.isEmpty()) {
         clearTextureCache();

         try {
            float value6 = max(value4);
            boolean flag = "icon".equals(text2);
            Font font2 = flag ? font : FontCache.getFont(value5);
            String text3 = (flag ? "icon|" : "text|") + text + "|" + text2 + "|" + Math.round(font2.getSize()) + "|" + buildGlowCacheKey(value3, value6, value5);
            SkiaGlowSprite skiaGlowSprite = flag ? (SkiaGlowSprite)mapValue.get(text3) : (SkiaGlowSprite)glowSpriteCache.get(text3);
            if (skiaGlowSprite == null) {
               skiaGlowSprite = createTextGlowSprite(text3, font, text, value3, value6, value5);
               if (skiaGlowSprite == null) {
                  return;
               }

               if (!flag) {
                  glowSpriteCache.put(text3, skiaGlowSprite);
               } else {
                  if (mapValue.size() >= 24) {
                     TextureManager textureManager = MinecraftClient.getInstance().getTextureManager();

                     for (SkiaGlowSprite skiaGlowSprite2 : mapValue.values()) {
                        if (skiaGlowSprite2.getIdentifier() != null) {
                           textureManager.destroyTexture(skiaGlowSprite2.getIdentifier());
                        }

                        if (skiaGlowSprite2.getIdentifier2() != null) {
                           textureManager.destroyTexture(skiaGlowSprite2.getIdentifier2());
                        }
                     }

                     mapValue.clear();
                  }

                  mapValue.put(text3, skiaGlowSprite);
               }
            }

            drawGlowSprite(context, skiaGlowSprite, value, value2, index, index2);
         } catch (Throwable cause) {
            logGlowFailure(cause);
         }
      }
   }

   public static void drawGlowBar(
      DrawContext context, float value, float value2, float value3, float value4, float value5, int index, int index2, float value6, float value7, float value8
   ) {
      if (SkiaAvailabilityChecker.isAvailable() && !(value3 <= 0.0F) && !(value4 <= 0.0F)) {
         clearTextureCache();

         try {
            float value9 = max(value7);
            String text = "bar|"
               + Math.round(value3 * value8)
               + "x"
               + Math.round(value4 * value8)
               + "|"
               + Math.round(value5 * 100.0F)
               + "|"
               + buildGlowCacheKey(value6, value9, value8);
            SkiaGlowSprite skiaGlowSprite = (SkiaGlowSprite)glowSpriteCache.get(text);
            if (skiaGlowSprite == null) {
               skiaGlowSprite = createBarGlowSprite(text, value3, value4, value5, value6, value9, value8);
               if (skiaGlowSprite == null) {
                  return;
               }

               glowSpriteCache.put(text, skiaGlowSprite);
            }

            drawGlowSprite(context, skiaGlowSprite, value, value2, index, index2);
         } catch (Throwable cause) {
            logGlowFailure(cause);
         }
      }
   }

   public static void drawGlowStar(
      DrawContext context, float value, float value2, float value3, float value4, int index, int index2, int index3, float value5, float value6, float value7
   ) {
      if (SkiaAvailabilityChecker.isAvailable() && !(value3 <= 0.0F)) {
         clearTextureCache();

         try {
            float value8 = max(value6);
            float value9 = value3 * value7;
            float value10 = Math.max(0.5F, value5 * value7);
            int index4 = (int)Math.ceil((double)(value10 * 3.0F)) + 2;
            int index5 = Math.max(1, (int)Math.ceil((double)(value9 * 2.0F)));
            int index6 = index5 + index4 * 2;
            int index7 = index5 + index4 * 2;
            float value11 = (float)index6 * 0.5F;
            float value12 = (float)index7 * 0.5F;
            String text = "star|" + Math.round(value9) + "|" + buildGlowCacheKey(value5, value8, value7);
            SkiaGlowSprite skiaGlowSprite = (SkiaGlowSprite)glowSpriteCache.get(text);
            if (skiaGlowSprite == null) {
               skiaGlowSprite = createGlowSpriteFromCallback(text, index6, index7, index4, value7, value5, value8, (canvas, paint) -> drawStar(value11, value12, value9, canvas, paint));
               if (skiaGlowSprite == null) {
                  return;
               }

               glowSpriteCache.put(text, skiaGlowSprite);
            }

            short value13 = 240;
            float value14 = Math.max(0.0F, Math.min(1.0F, value4));
            int index8 = Math.round(value14 * 240.0F);
            Identifier id = null;
            if (index8 > 0) {
               float value15 = (float)index8 / 240.0F * 360.0F;
               String text2 = "starFill|" + Math.round(value9) + "|" + index8 + "|" + buildGlowCacheKey(value5, value8, value7);
               SkiaGlowSprite skiaGlowSprite2 = (SkiaGlowSprite)glowSpriteCache.get(text2);
               if (skiaGlowSprite2 == null) {
                  Identifier id2 = rasterizeGlowTexture(text2 + "|core", false, index6, index7, index4, value7, value5, value8, (canvas, paint) -> drawArcClippedStar(value11, value12, value9, value15, canvas, paint));
                  if (id2 == null) {
                     return;
                  }

                  skiaGlowSprite2 = new SkiaGlowSprite(null, id2, index6, index7, index4, value7);
                  glowSpriteCache.put(text2, skiaGlowSprite2);
               }

               id = skiaGlowSprite2.getIdentifier2();
            }

            float value16 = 1.0F / value7;
            int index9 = Math.round((float)index6 * value16);
            int index10 = Math.round((float)index7 * value16);
            int index11 = Math.round(value - (float)index6 * 0.5F * value16);
            int index12 = Math.round(value2 - (float)index7 * 0.5F * value16);
            if (skiaGlowSprite.getIdentifier() != null && value8 > 0.0F) {
               context.drawTexture(RenderPipelines.GUI_TEXTURED, skiaGlowSprite.getIdentifier(), index11, index12, 0.0F, 0.0F, index9, index10, index6, index7, index6, index7, index3);
            }

            context.drawTexture(RenderPipelines.GUI_TEXTURED, skiaGlowSprite.getIdentifier2(), index11, index12, 0.0F, 0.0F, index9, index10, index6, index7, index6, index7, index2);
            if (id != null) {
               context.drawTexture(RenderPipelines.GUI_TEXTURED, id, index11, index12, 0.0F, 0.0F, index9, index10, index6, index7, index6, index7, index);
            }
         } catch (Throwable cause) {
            logGlowFailure(cause);
         }
      }
   }

   private static void drawStarPath(Canvas canvas, Paint paint, float value, float value2, float value3) {
      Path path = new Path();

      for (int i = 0; i < 12; i++) {
         double value4 = Math.toRadians(-90.0 + (double)i * 30.0);
         float value5 = i % 2 == 0 ? value3 : value3 * 0.5774F;
         float value6 = value + (float)Math.cos(value4) * value5;
         float value7 = value2 + (float)Math.sin(value4) * value5;
         if (i == 0) {
            path.moveTo(value6, value7);
         } else {
            path.lineTo(value6, value7);
         }
      }

      path.closePath();
      canvas.drawPath(path, paint);
      path.close();
   }

   public static float calcCenteredBaseline(Font font, float value, float value2, float value3, float value4) {
      FontMetrics fontMetrics = font.getMetrics();
      float value5 = (fontMetrics.getDescent() - fontMetrics.getAscent()) / value;
      return value2 + Math.max(0.0F, (value3 - value5) * 0.5F) + value4;
   }

   private static void drawGlowSprite(DrawContext context, SkiaGlowSprite skiaGlowSprite, float value, float value2, int index, int index2) {
      float value3 = 1.0F / skiaGlowSprite.getAmount();
      int index3 = Math.round((float)skiaGlowSprite.getCountValue() * value3);
      int index4 = Math.round((float)skiaGlowSprite.getCountValue2() * value3);
      int index5 = Math.round(value - (float)skiaGlowSprite.getCountValue3() * value3);
      int index6 = Math.round(value2 - (float)skiaGlowSprite.getCountValue3() * value3);
      context.drawTexture(
         RenderPipelines.GUI_TEXTURED,
         skiaGlowSprite.getIdentifier(),
         index5,
         index6,
         0.0F,
         0.0F,
         index3,
         index4,
         skiaGlowSprite.getCountValue(),
         skiaGlowSprite.getCountValue2(),
         skiaGlowSprite.getCountValue(),
         skiaGlowSprite.getCountValue2(),
         index2
      );
      context.drawTexture(
         RenderPipelines.GUI_TEXTURED,
         skiaGlowSprite.getIdentifier2(),
         index5,
         index6,
         0.0F,
         0.0F,
         index3,
         index4,
         skiaGlowSprite.getCountValue(),
         skiaGlowSprite.getCountValue2(),
         skiaGlowSprite.getCountValue(),
         skiaGlowSprite.getCountValue2(),
         index
      );
   }

   private static SkiaGlowSprite createTextGlowSprite(String text, Font font, String text2, float value, float value2, float value3) {
      float value4 = font.measureTextWidth(text2);
      FontMetrics fontMetrics = font.getMetrics();
      float value5 = fontMetrics.getDescent() - fontMetrics.getAscent();
      float value6 = Math.max(0.5F, value * value3);
      int index = (int)Math.ceil((double)(value6 * 3.0F)) + 2;
      int index2 = Math.max(1, (int)Math.ceil((double)value4) + index * 2);
      int index3 = Math.max(1, (int)Math.ceil((double)value5) + index * 2);
      float value7 = (float)index - fontMetrics.getAscent();
      return createGlowSpriteFromCallback(text, index2, index3, index, value3, value, value2, (canvas, paint) -> rasterizeTextTexture(text2, index, value7, font, canvas, paint));
   }

   private static SkiaGlowSprite createBarGlowSprite(String text, float value, float value2, float value3, float value4, float value5, float value6) {
      float value7 = Math.max(0.5F, value4 * value6);
      int index = (int)Math.ceil((double)(value7 * 3.0F)) + 2;
      int index2 = Math.max(1, Math.round(value * value6));
      int index3 = Math.max(1, Math.round(value2 * value6));
      float value8 = Math.max(0.0F, Math.min(value3, Math.min(value, value2) * 0.5F)) * value6;
      RRect rRect = RRect.makeLTRB((float)index, (float)index, (float)(index + index2), (float)(index + index3), value8);
      return createGlowSpriteFromCallback(text, index2 + index * 2, index3 + index * 2, index, value6, value4, value5, (canvas, paint) -> rasterizeBarTexture(rRect, canvas, paint));
   }

   private static SkiaGlowSprite createGlowSpriteFromCallback(String text, int index, int index2, int index3, float value, float value2, float value3, SkiaDrawCallback skiaDrawCallback) {
      Identifier id = rasterizeGlowTexture(text + "|glow", true, index, index2, index3, value, value2, value3, skiaDrawCallback);
      Identifier id2 = rasterizeGlowTexture(text + "|core", false, index, index2, index3, value, value2, value3, skiaDrawCallback);
      if (id != null && id2 != null) {
         return new SkiaGlowSprite(id, id2, index, index2, index3, value);
      } else {
         TextureManager textureManager = MinecraftClient.getInstance().getTextureManager();
         if (id != null) {
            textureManager.destroyTexture(id);
         }

         if (id2 != null) {
            textureManager.destroyTexture(id2);
         }

         return null;
      }
   }

   private static Identifier rasterizeGlowTexture(String text, boolean flag, int index, int index2, int index3, float value, float value2, float value3, SkiaDrawCallback skiaDrawCallback) {
      float value4 = Math.max(0.5F, value2 * value);
      int index4 = Math.max(1, Math.round(value));
      index = (index + index4 - 1) / index4 * index4;
      index2 = (index2 + index4 - 1) / index4 * index4;
      ImageInfo imageInfo = new ImageInfo(index, index2, ColorType.RGBA_8888, ColorAlphaType.PREMUL, null);
      Surface surface = Surface.makeRaster(imageInfo);

      Identifier id;
      try {
         Canvas canvas = surface.getCanvas();
         canvas.clear(0);
         if (flag) {
            if (value3 > 0.0F) {
               int index5 = value3 > 1.0F ? 2 : 1;
               Paint paint = new Paint();

               try {
                  paint.setAntiAlias(true);
                  paint.setColor(-1);
                  paint.setAlphaf(Math.min(1.0F, value3));
                  paint.setMaskFilter(MaskFilter.makeBlur(FilterBlurMode.OUTER, value4 * 1.25F));

                  for (int i = 0; i < index5; i++) {
                     skiaDrawCallback.drawSkia(canvas, paint);
                  }
               } catch (Throwable cause) {
                  try {
                     paint.close();
                  } catch (Throwable caught) {
                     cause.addSuppressed(caught);
                  }

                  throw cause;
               }

               paint.close();
               paint = new Paint();

               try {
                  paint.setAntiAlias(true);
                  paint.setColor(-1);
                  paint.setAlphaf(Math.min(1.0F, value3 * 0.8F));
                  paint.setMaskFilter(MaskFilter.makeBlur(FilterBlurMode.OUTER, value4));
                  skiaDrawCallback.drawSkia(canvas, paint);
               } catch (Throwable caught2) {
                  try {
                     paint.close();
                  } catch (Throwable caught3) {
                     caught3.addSuppressed(caught3);
                  }

                  throw caught2;
               }

               paint.close();
            }
         } else {
            Paint paint2 = new Paint();

            try {
               paint2.setAntiAlias(true);
               paint2.setColor(-1);
               skiaDrawCallback.drawSkia(canvas, paint2);
            } catch (Throwable caught4) {
               try {
                  paint2.close();
               } catch (Throwable caught5) {
                  caught5.addSuppressed(caught5);
               }

               throw caught4;
            }

            paint2.close();
         }

         id = registerSurfaceTexture(surface, imageInfo, flag ? "glow" : "core");
      } catch (Throwable caught6) {
         if (surface != null) {
            try {
               surface.close();
            } catch (Throwable caught7) {
               caught7.addSuppressed(caught7);
            }
         }

         throw caught6;
      }

      if (surface != null) {
         surface.close();
      }

      return id;
   }

   private static Identifier registerSurfaceTexture(Surface surface, ImageInfo imageInfo, String text) {
      Bitmap bitmap = new Bitmap();

      byte[] data;
      try {
         if (!bitmap.allocPixels(imageInfo)) {
            return null;
         }

         if (!surface.readPixels(bitmap, 0, 0)) {
            return null;
         }

         data = bitmap.readPixels();
      } finally {
         bitmap.close();
      }

      if (data == null) {
         return null;
      } else {
         NativeImage nativeImage = new NativeImage(imageInfo.getWidth(), imageInfo.getHeight(), false);
         uploadRgbaToNativeImage(data, nativeImage);
         Identifier id = Identifier.of("lalahack", "skia_glow/" + text + "-" + constantValue.incrementAndGet());
         MinecraftClient.getInstance().getTextureManager().registerTexture(id, new NativeImageBackedTexture(() -> maskTextureName(text), nativeImage));
         return id;
      }
   }

   private static void uploadRgbaToNativeImage(byte[] data, NativeImage nativeImage) {
      long time = nativeImage.imageId();
      int index = nativeImage.getWidth() * nativeImage.getHeight();
      int count = 0;

      for (int i = 0; count < index; i += 4) {
         int index2 = data[i + 3] & 255;
         int index3;
         int index4;
         int index5;
         if (index2 == 0) {
            index3 = 0;
            index4 = 0;
            index5 = 0;
         } else if (index2 == 255) {
            index3 = data[i] & 255;
            index4 = data[i + 1] & 255;
            index5 = data[i + 2] & 255;
         } else {
            index3 = Math.min(255, (data[i] & 255) * 255 / index2);
            index4 = Math.min(255, (data[i + 1] & 255) * 255 / index2);
            index5 = Math.min(255, (data[i + 2] & 255) * 255 / index2);
         }

         MemoryUtil.memPutInt(time + (long)count * 4L, index2 << 24 | index5 << 16 | index4 << 8 | index3);
         count++;
      }
   }

   private static String buildGlowCacheKey(float value, float value2, float value3) {
      return Math.round(value * 100.0F) + "|" + Math.round(value2 * 100.0F) + "|" + Math.round(value3 * 100.0F);
   }

   private static float max(float value) {
      return Math.max(0.0F, Math.min(3.0F, value));
   }

   private static void logGlowFailure(Throwable cause) {
      if (setValue.add(cause.toString())) {
         lalahack.LaLaHack.LOGGER.warn("Skia glow rendering failed, suppressing repeats", cause);
      }
   }

   private static String maskTextureName(String text) {
      return "lalahack.LaLaHack Skia " + text + " mask";
   }

   private static void rasterizeBarTexture(RRect rRect, Canvas canvas, Paint paint) {
      canvas.drawRRect(rRect, paint);
   }

   private static void rasterizeTextTexture(String text, int index, float value, Font font, Canvas canvas, Paint paint) {
      canvas.drawString(text, (float)index, value, font, paint);
   }

   private static void drawArcClippedStar(float value, float value2, float value3, float value4, Canvas canvas, Paint paint) {
      canvas.save();
      Path path = new Path();
      path.moveTo(value, value2);
      path.arcTo(Rect.makeLTRB(value - value3 * 1.5F, value2 - value3 * 1.5F, value + value3 * 1.5F, value2 + value3 * 1.5F), -90.0F, value4, false);
      path.closePath();
      canvas.clipPath(path, true);
      drawStarPath(canvas, paint, value, value2, value3);
      canvas.restore();
      path.close();
   }

   private static void drawStar(float value, float value2, float value3, Canvas canvas, Paint paint) {
      drawStarPath(canvas, paint, value, value2, value3);
   }
}
