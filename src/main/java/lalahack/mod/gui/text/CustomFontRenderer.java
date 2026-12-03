package lalahack.mod.gui.text;

import com.mojang.blaze3d.systems.RenderSystem;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.font.FontRenderContext;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;
import java.awt.image.DataBufferInt;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.client.texture.TextureSetup;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.util.Identifier;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.util.math.MatrixStack.Entry;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider.Immediate;
import net.minecraft.client.gui.ScreenRect;
import org.joml.Matrix3x2f;
import lalahack.api.runtime.Globals;
import lalahack.core.render.RenderLayerRegistry;
import lalahack.util.gui.GlyphDrawCallback;
import lalahack.util.gui.GuiTextRenderState;
public class CustomFontRenderer implements AutoCloseable {
   private final Font baseFont;
   private final Font fallbackFont;
   private final String label;
   private final int countValue;
   private final BufferedImage bufferedImage;
   private final Graphics2D graphics2D;
   private final FontMetrics fontMetrics;
   private final FontMetrics fallbackFontMetrics;
   private final int fontHeight;
   private final NativeImage nativeImage;
   private final NativeImageBackedTexture nativeImageBackedTexture;
   private final Identifier identifier;
   private final Map<Integer, LhGlyphMetrics> mapValue = new HashMap<>();
   private final Map<String, TextLayout> layoutCache;
   private int cachedCharCount;
   private static final Map<Character, Integer> formatCodeColors = new HashMap<>();
   private int atlasPenX;
   private int atlasPenY;
   private int atlasRowHeight;
   private boolean flagValue;
   private int atlasMinX;
   private int atlasMinY;
   private int atlasMaxX;
   private int atlasMaxY;

   private static boolean isBuiltinGlyphChar(char ch) {
      ch = Character.toLowerCase(ch);
      return ch >= '0' && ch <= '9' || ch >= 'a' && ch <= 'f' || ch >= 'k' && ch <= 'o' || ch == 'r';
   }

   public CustomFontRenderer(Font map, Font map2, String map3, int map4) {
      this.layoutCache = new LinkedHashMap<>(64, 0.75F, true);
      this.atlasPenX = 2;
      this.atlasPenY = 2;
      this.atlasMinX = 1024;
      this.atlasMinY = 1024;
      this.baseFont = map.deriveFont(0, (float)map4);
      this.fallbackFont = (map2 == null ? map : map2).deriveFont(0, (float)map4);
      this.label = map3;
      this.countValue = map4;
      this.bufferedImage = new BufferedImage(1024, 1024, 2);
      this.graphics2D = this.bufferedImage.createGraphics();
      this.graphics2D.setColor(Color.WHITE);
      this.graphics2D.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
      this.graphics2D.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
      this.graphics2D.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_OFF);
      this.graphics2D.setFont(this.baseFont);
      this.fontMetrics = this.graphics2D.getFontMetrics(this.baseFont);
      this.fallbackFontMetrics = this.graphics2D.getFontMetrics(this.fallbackFont);
      this.fontHeight = Math.max(this.fontMetrics.getHeight(), this.fallbackFontMetrics.getHeight());
      this.atlasRowHeight = this.fontHeight + 4;
      this.nativeImage = new NativeImage(1024, 1024, true);
      this.nativeImageBackedTexture = new NativeImageBackedTexture(() -> lambda$new$0Fixed(map3, map4), this.nativeImage);
      this.identifier = Identifier.of("lalahack", "font/runtime/" + map3 + "_" + map4);
      Globals.mc.getTextureManager().registerTexture(this.identifier, this.nativeImageBackedTexture);
      this.buildGlyphs("ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789 .,:;!?/\\_-+[]()<>|");
      this.flushTexture();
   }

   public void drawString(DrawContext context, String text, int index, int index2, int index3, boolean flag) {
      if (text != null && !text.isEmpty()) {
         this.getTextLayout(text);
         if (this.flagValue) {
            this.flushTexture();
         }

         int index4 = index3 == 0 ? -1 : index3;
         TextureBatchRenderer textureBatchRenderer = lalahack.LaLaHack.shaderManager == null ? null : lalahack.LaLaHack.shaderManager.getTextureBatchRenderer();
         if (textureBatchRenderer != null && textureBatchRenderer.isFlagValue()) {
            float value = this.max();
            if (flag) {
               int index5 = Math.max(48, (int)((float)(index4 >>> 24 & 0xFF) * 0.38F));
               this.drawStringBatch(textureBatchRenderer, text, (float)index + 0.6F, (float)index2 + 0.7F, index5 << 24, true, value, null);
            }

            this.drawStringBatch(textureBatchRenderer, text, (float)index, (float)index2, index4, false, value, null);
         } else {
            this.drawStringScaled(context, text, index, index2, index3, flag);
         }
      }
   }

   public void drawText(DrawContext context, String text, int index, int index2, int index3, boolean flag) {
      if (text != null && !text.isEmpty()) {
         this.getTextLayout(text);
         if (this.flagValue) {
            this.flushTexture();
         }

         this.drawStringScaled(context, text, index, index2, index3, flag);
      }
   }

   private void drawStringScaled(DrawContext context, String text, int index, int index2, int index3, boolean flag) {
      int index4 = index3 == 0 ? -1 : index3;
      float value = this.max();
      context.getMatrices().pushMatrix();
      context.getMatrices().scale(1.0F / value);
      if (flag) {
         int index5 = Math.max(48, (int)((float)(index4 >>> 24 & 0xFF) * 0.38F));
         this.drawStringSimple(context, text, Math.round(((float)index + 0.6F) * value), Math.round(((float)index2 + 0.7F) * value), index5 << 24, true);
      }

      this.drawStringSimple(context, text, Math.round((float)index * value), Math.round((float)index2 * value), index4, false);
      context.getMatrices().popMatrix();
   }

   public void drawStringWithSize(DrawContext context, String text, int index, int index2, int index3, int index4, boolean flag) {
      if (text != null && !text.isEmpty()) {
         this.getTextLayout(text);
         if (this.flagValue) {
            this.flushTexture();
         }

         float value = Math.max(1.0F, this.getTextWidth(text));
         TextColorGradient textColorGradient = new TextColorGradient(index3, index4, value);
         TextureBatchRenderer textureBatchRenderer = lalahack.LaLaHack.shaderManager == null ? null : lalahack.LaLaHack.shaderManager.getTextureBatchRenderer();
         if (textureBatchRenderer != null && textureBatchRenderer.isFlagValue()) {
            float value2 = this.max();
            if (flag) {
               int index5 = Math.max(48, (int)((float)(index3 >>> 24 & 0xFF) * 0.38F));
               this.drawStringBatch(textureBatchRenderer, text, (float)index + 0.6F, (float)index2 + 0.7F, index5 << 24, true, value2, null);
            }

            this.drawStringBatch(textureBatchRenderer, text, (float)index, (float)index2, index3, false, value2, textColorGradient);
         } else {
            float value3 = this.max();
            context.getMatrices().pushMatrix();
            context.getMatrices().scale(1.0F / value3);
            if (flag) {
               int index6 = Math.max(48, (int)((float)(index3 >>> 24 & 0xFF) * 0.38F));
               this.drawStringSimple(context, text, Math.round(((float)index + 0.6F) * value3), Math.round(((float)index2 + 0.7F) * value3), index6 << 24, true);
            }

            int index7 = Math.round((float)index * value3);
            int index8 = Math.round((float)index2 * value3);
            this.drawTextLayout(context, this.getTextLayout(text), index7, index8, index3, false, textColorGradient);
            context.getMatrices().popMatrix();
         }
      }
   }

   public Identifier getIdentifier() {
      return this.identifier;
   }

   public void drawStringQueued(MatrixStack matrices, OrderedRenderCommandQueue orderedRenderCommandQueue, String text, float value, float value2, int index, boolean flag) {
      if (text != null && !text.isEmpty()) {
         this.getTextLayout(text);
         if (this.flagValue) {
            this.flushTexture();
         }

         int index2 = index == 0 ? -1 : index;
         orderedRenderCommandQueue.submitCustom(matrices, RenderLayerRegistry.getFontRenderLayer(this.identifier), (entry, vertices) -> this.drawWorldTextShadow(flag, index2, text, value, value2, entry, vertices));
      }
   }

   public void drawStringImmediate(MatrixStack matrices, net.minecraft.client.render.VertexConsumerProvider.Immediate immediate, String text, float value, float value2, int index, boolean flag) {
      if (text != null && !text.isEmpty()) {
         this.getTextLayout(text);
         if (this.flagValue) {
            this.flushTexture();
         }

         int index2 = index == 0 ? -1 : index;
         VertexConsumer consumer = immediate.getBuffer(RenderLayerRegistry.getFontRenderLayer(this.identifier));
         net.minecraft.client.util.math.MatrixStack.Entry entry = matrices.peek();
         if (flag) {
            int index3 = Math.max(48, (int)((float)(index2 >>> 24 & 0xFF) * 0.38F));
            this.drawStringWorld(consumer, entry, text, value + 0.6F, value2 + 0.7F, index3 << 24);
         }

         this.drawStringWorld(consumer, entry, text, value, value2, index2);
      }
   }

   private void drawStringBatch(TextureBatchRenderer textureBatchRenderer, String text, float value, float value2, int index, boolean flag, float value3, TextColorGradient textColorGradient) {
      float value4 = 1.0F / value3;
      this.forEachGlyph(text, index, flag, (glyph, x, y, color) -> this.emitBatchGlyph(value, value4, value2, textColorGradient, textureBatchRenderer, glyph, x, y, color));
   }

   private void drawStringWorld(VertexConsumer consumer, net.minecraft.client.util.math.MatrixStack.Entry entry, String text, float value, float value2, int index) {
      float value3 = 1.0F / this.max();
      this.forEachGlyph(text, index, false, (glyph, x, y, color) -> emitWorldGlyph(value, value3, value2, consumer, entry, glyph, x, y, color));
   }

   private void drawStringSimple(DrawContext context, String text, int index, int index2, int index3, boolean flag) {
      int index4 = index3 == 0 ? -1 : index3;
      this.drawTextLayout(context, this.getTextLayout(text), index, index2, index4, flag, null);
   }

   private void drawTextLayout(DrawContext context, TextLayout textLayout, int index, int index2, int index3, boolean flag, TextColorGradient textColorGradient) {
      if (textLayout.positionedGlyphArray.length != 0) {
         int index4 = this.round();
         int count = 2147483647;
         int count2 = 2147483647;
         int count3 = -2147483648;
         int count4 = -2147483648;

         for (PositionedGlyph positionedGlyph : textLayout.positionedGlyphArray) {
            LhGlyphMetrics lhGlyphMetrics = positionedGlyph.lhGlyphMetrics;
            int index5 = Math.round((float)index + positionedGlyph.amount + (float)lhGlyphMetrics.bearingX);
            int index6 = index2 + positionedGlyph.countValue * index4 + lhGlyphMetrics.bearingY;
            count = Math.min(count, index5);
            count2 = Math.min(count2, index6);
            count3 = Math.max(count3, index5 + lhGlyphMetrics.countValue);
            count4 = Math.max(count4, index6 + lhGlyphMetrics.glyphHeight);
         }

         Matrix3x2f matrix3x2f = new Matrix3x2f(context.getMatrices());
         ScreenRect screenRect = context.scissorStack.peekLast();
         ScreenRect screenRect2 = new ScreenRect(count, count2, count3 - count, count4 - count2).transformEachVertex(matrix3x2f);
         if (screenRect != null) {
            screenRect2 = screenRect.intersection(screenRect2);
         }

         if (screenRect2 != null) {
            context.state
               .addSimpleElement(
                  new GuiTextRenderState(
                     TextureSetup.of(this.nativeImageBackedTexture.getGlTextureView(), this.nativeImageBackedTexture.getSampler()),
                     screenRect,
                     screenRect2,
                     (java.util.function.Consumer<VertexConsumer>) vertices -> emitGuiGlyphRun(textLayout, index, index2, index4, textColorGradient, index3, flag, matrix3x2f, vertices)
                  )
               );
         }
      }
   }

   private void forEachGlyph(String text, int index, boolean flag, GlyphDrawCallback glyphDrawCallback) {
      int index2 = this.round();

      for (PositionedGlyph positionedGlyph : this.getTextLayout(text).positionedGlyphArray) {
         glyphDrawCallback.drawGlyph(positionedGlyph.lhGlyphMetrics, positionedGlyph.amount, (float)(positionedGlyph.countValue * index2), positionedGlyph.applyTint(index, flag));
      }
   }

   private TextLayout getTextLayout(String text) {
      TextLayout textLayout = (TextLayout)this.layoutCache.get(text);
      if (textLayout != null) {
         return textLayout;
      } else {
         this.buildGlyphs(text);
         ArrayList<PositionedGlyph> list = new ArrayList<>();
         float amount = 0.0F;
         float amount2 = 0.0F;
         int count = 0;
         int count2 = -1;
         int count3 = 0;

         while (count3 < text.length()) {
            int index = text.codePointAt(count3);
            if (index == 167 && count3 + 1 < text.length() && isBuiltinGlyphChar(text.charAt(count3 + 1))) {
               char ch = Character.toLowerCase(text.charAt(count3 + 1));
               if (ch == 'r') {
                  count2 = -1;
               } else if (formatCodeColors.containsKey(ch)) {
                  count2 = (Integer)formatCodeColors.get(ch);
               }

               count3 += 2;
            } else {
               count3 += Character.charCount(index);
               if (index == 10) {
                  amount2 = Math.max(amount2, amount);
                  amount = 0.0F;
                  count++;
               } else {
                  LhGlyphMetrics lhGlyphMetrics = (LhGlyphMetrics)this.mapValue.get(index);
                  if (lhGlyphMetrics != null) {
                     if (lhGlyphMetrics.countValue > 0 && lhGlyphMetrics.glyphHeight > 0) {
                        list.add(new PositionedGlyph(lhGlyphMetrics, amount, count, count2));
                     }

                     amount += lhGlyphMetrics.advance;
                  }
               }
            }
         }

         TextLayout textLayout2 = new TextLayout(list.toArray(CustomFontRenderer::newGlyphArray), Math.max(amount2, amount));
         if (text.length() <= 1024) {
            this.layoutCache.put(text, textLayout2);
            this.cachedCharCount = this.cachedCharCount + text.length();

            while (this.layoutCache.size() > 512 || this.cachedCharCount > 16384) {
               Iterator iterator = this.layoutCache.entrySet().iterator();
               this.cachedCharCount = this.cachedCharCount - ((String)((Map.Entry)iterator.next()).getKey()).length();
               iterator.remove();
            }
         }

         return textLayout2;
      }
   }

   private float getTextWidth(String text) {
      return this.getTextLayout(text).amount;
   }

   public float getTextHeight(String text) {
      float value = this.getTextWidth(text);
      if (value <= 0.0F) {
         return 0.0F;
      } else {
         float value2 = 3.4028235E38F;
         float value3 = -3.4028235E38F;
         float amount = 0.0F;
         int count = 0;

         while (count < text.length()) {
            int index = text.codePointAt(count);
            if (index == 167 && count + 1 < text.length() && isBuiltinGlyphChar(text.charAt(count + 1))) {
               count += 2;
            } else {
               count += Character.charCount(index);
               if (index == 10) {
                  amount = 0.0F;
               } else {
                  LhGlyphMetrics lhGlyphMetrics = (LhGlyphMetrics)this.mapValue.get(index);
                  if (lhGlyphMetrics != null) {
                     if (lhGlyphMetrics.countValue > 0) {
                        value2 = Math.min(value2, amount + (float)lhGlyphMetrics.bearingX);
                        value3 = Math.max(value3, amount + (float)lhGlyphMetrics.bearingX + (float)lhGlyphMetrics.countValue);
                     }

                     amount += lhGlyphMetrics.advance;
                  }
               }
            }
         }

         return value2 > value3 ? 0.0F : ((value2 + value3) * 0.5F - value * 0.5F) / this.max();
      }
   }

   public int getStringWidth(String text) {
      return text != null && !text.isEmpty() ? Math.round(this.getTextLayout(text).amount / this.max()) : 0;
   }

   public int round() {
      return Math.round((float)this.fontHeight / this.max());
   }

   @Override
   public void close() {
      this.layoutCache.clear();
      this.cachedCharCount = 0;
      this.graphics2D.dispose();
      Globals.mc.getTextureManager().destroyTexture(this.identifier);
      this.nativeImage.close();
   }

   private void buildGlyphs(String text) {
      int count = 0;

      while (count < text.length()) {
         int index = text.codePointAt(count);
         count += Character.charCount(index);
         if (index != 10 && !this.mapValue.containsKey(index)) {
            this.loadGlyph(index);
         }
      }
   }

   private void loadGlyph(int index) {
      if (Character.isWhitespace(index)) {
         FontMetrics fontMetrics3 = this.resolveFontMetrics(index);
         this.mapValue.put(index, new LhGlyphMetrics(0.0F, 0.0F, 0, 0, Math.max(4.0F, (float)fontMetrics3.charWidth(' ')), 0, 0));
      } else {
         Font font = this.resolveFont(index);
         FontMetrics fontMetrics4 = font == this.fallbackFont ? this.fallbackFontMetrics : this.fontMetrics;
         String text = new String(Character.toChars(index));
         FontRenderContext fontRenderContext = this.graphics2D.getFontRenderContext();
         Rectangle2D rectangle2D = font.getStringBounds(text, fontRenderContext);
         int index2 = Math.max(1, (int)Math.ceil(rectangle2D.getWidth()) + 4);
         int index3 = Math.max(1, (int)Math.ceil(rectangle2D.getHeight()) + 4);
         if (this.atlasPenX + index2 >= 1024) {
            this.atlasPenX = 2;
            this.atlasPenY = this.atlasPenY + this.atlasRowHeight;
            this.atlasRowHeight = index3;
         }

         if (this.atlasPenY + index3 >= 1024) {
            this.mapValue.put(index, new LhGlyphMetrics(0.0F, 0.0F, 0, 0, Math.max(0.0F, (float)fontMetrics4.stringWidth(text)), 0, 0));
         } else {
            this.graphics2D.setFont(font);
            this.graphics2D.setColor(Color.WHITE);
            this.graphics2D.drawString(text, this.atlasPenX + 2, this.atlasPenY + 2 + fontMetrics4.getAscent());
            float value = (float)fontMetrics4.getStringBounds(text, this.graphics2D).getWidth();
            this.mapValue.put(index, new LhGlyphMetrics((float)this.atlasPenX, (float)this.atlasPenY, index2, index3, value, -2, -2));
            this.atlasPenX += index2 + 2;
            this.atlasRowHeight = Math.max(this.atlasRowHeight, index3);
            this.atlasMinX = Math.min(this.atlasMinX, this.atlasPenX - index2 - 2);
            this.atlasMinY = Math.min(this.atlasMinY, this.atlasPenY);
            this.atlasMaxX = Math.max(this.atlasMaxX, this.atlasPenX - 2);
            this.atlasMaxY = Math.max(this.atlasMaxY, this.atlasPenY + index3);
            this.flagValue = true;
         }
      }
   }

   private Font resolveFont(int index) {
      if (this.baseFont.canDisplay(index)) {
         return this.baseFont;
      } else {
         return this.fallbackFont != null && this.fallbackFont.canDisplay(index) ? this.fallbackFont : this.baseFont;
      }
   }

   private FontMetrics resolveFontMetrics(int index) {
      Font font = this.resolveFont(index);
      return font == this.fallbackFont ? this.fallbackFontMetrics : this.fontMetrics;
   }

   private void flushTexture() {
      if (this.flagValue) {
         int[] values = ((DataBufferInt)this.bufferedImage.getRaster().getDataBuffer()).getData();

         for (int i = this.atlasMinY; i < this.atlasMaxY; i++) {
            for (int j = this.atlasMinX; j < this.atlasMaxX; j++) {
               this.nativeImage.setColorArgb(j, i, values[i * 1024 + j]);
            }
         }

         RenderSystem.getDevice()
            .createCommandEncoder()
            .writeToTexture(
               this.nativeImageBackedTexture.getGlTexture(),
               this.nativeImage,
               0,
               0,
               this.atlasMinX,
               this.atlasMinY,
               this.atlasMaxX - this.atlasMinX,
               this.atlasMaxY - this.atlasMinY,
               this.atlasMinX,
               this.atlasMinY
            );
         this.flagValue = false;
         this.atlasMinX = this.atlasMinY = 1024;
         this.atlasMaxX = this.atlasMaxY = 0;
      }
   }

   private float max() {
      return Math.max(1.0F, (float)Globals.mc.getWindow().getScaleFactor());
   }

   private static PositionedGlyph[] newGlyphArray(int index) {
      return new PositionedGlyph[index];
   }

   private static void emitGuiGlyphRun(
      TextLayout textLayout, int index, int index2, int index3, TextColorGradient textColorGradient, int index4, boolean flag, Matrix3x2f matrix3x2f, VertexConsumer consumer
   ) {
      PositionedGlyph[] value = textLayout.positionedGlyphArray;

      for (PositionedGlyph positionedGlyph : value) {
         LhGlyphMetrics lhGlyphMetrics = positionedGlyph.lhGlyphMetrics;
         float value2 = (float)Math.round((float)index + positionedGlyph.amount + (float)lhGlyphMetrics.bearingX);
         float value3 = (float)(index2 + positionedGlyph.countValue * index3 + lhGlyphMetrics.bearingY);
         float value4 = value2 + (float)lhGlyphMetrics.countValue;
         float value5 = value3 + (float)lhGlyphMetrics.glyphHeight;
         float value6 = lhGlyphMetrics.amount / 1024.0F;
         float value7 = lhGlyphMetrics.textureV / 1024.0F;
         float value8 = (lhGlyphMetrics.amount + (float)lhGlyphMetrics.countValue) / 1024.0F;
         float value9 = (lhGlyphMetrics.textureV + (float)lhGlyphMetrics.glyphHeight) / 1024.0F;
         int index5 = textColorGradient == null ? positionedGlyph.applyTint(index4, flag) : textColorGradient.getColorAt(positionedGlyph.amount + lhGlyphMetrics.advance * 0.5F);
         consumer.vertex(matrix3x2f, value2, value3).texture(value6, value7).color(index5);
         consumer.vertex(matrix3x2f, value2, value5).texture(value6, value9).color(index5);
         consumer.vertex(matrix3x2f, value4, value5).texture(value8, value9).color(index5);
         consumer.vertex(matrix3x2f, value4, value3).texture(value8, value7).color(index5);
      }
   }

   private static void emitWorldGlyph(
      float value, float value2, float value3, VertexConsumer consumer, net.minecraft.client.util.math.MatrixStack.Entry entry, LhGlyphMetrics lhGlyphMetrics, float value4, float value5, int index
   ) {
      float value6 = value + (value4 + (float)lhGlyphMetrics.bearingX) * value2;
      float value7 = value3 + (value5 + (float)lhGlyphMetrics.bearingY) * value2;
      float value8 = value + (value4 + (float)lhGlyphMetrics.bearingX + (float)lhGlyphMetrics.countValue) * value2;
      float value9 = value3 + (value5 + (float)lhGlyphMetrics.bearingY + (float)lhGlyphMetrics.glyphHeight) * value2;
      float value10 = lhGlyphMetrics.amount / 1024.0F;
      float value11 = lhGlyphMetrics.textureV / 1024.0F;
      float value12 = (lhGlyphMetrics.amount + (float)lhGlyphMetrics.countValue) / 1024.0F;
      float value13 = (lhGlyphMetrics.textureV + (float)lhGlyphMetrics.glyphHeight) / 1024.0F;
      consumer.vertex(entry, value6, value7, 0.0F).texture(value10, value11).color(index);
      consumer.vertex(entry, value6, value9, 0.0F).texture(value10, value13).color(index);
      consumer.vertex(entry, value8, value9, 0.0F).texture(value12, value13).color(index);
      consumer.vertex(entry, value8, value7, 0.0F).texture(value12, value11).color(index);
   }

   private void emitBatchGlyph(
      float value, float value2, float value3, TextColorGradient textColorGradient, TextureBatchRenderer textureBatchRenderer, LhGlyphMetrics lhGlyphMetrics, float value4, float value5, int index
   ) {
      float value6 = value4 + (float)lhGlyphMetrics.bearingX;
      float value7 = value5 + (float)lhGlyphMetrics.bearingY;
      float value8 = value + value6 * value2;
      float value9 = value3 + value7 * value2;
      float value10 = value + (value6 + (float)lhGlyphMetrics.countValue) * value2;
      float value11 = value3 + (value7 + (float)lhGlyphMetrics.glyphHeight) * value2;
      float value12 = lhGlyphMetrics.amount / 1024.0F;
      float value13 = lhGlyphMetrics.textureV / 1024.0F;
      float value14 = (lhGlyphMetrics.amount + (float)lhGlyphMetrics.countValue) / 1024.0F;
      float value15 = (lhGlyphMetrics.textureV + (float)lhGlyphMetrics.glyphHeight) / 1024.0F;
      int index2 = textColorGradient == null ? index : textColorGradient.getColorAt(value4);
      int index3 = textColorGradient == null ? index : textColorGradient.getColorAt(value4 + lhGlyphMetrics.advance);
      textureBatchRenderer.drawTexturedQuad(this.identifier, value8, value9, value10, value11, value12, value13, value14, value15, index2, index3);
   }

   private void drawWorldTextShadow(boolean flag, int index, String text, float value, float value2, net.minecraft.client.util.math.MatrixStack.Entry entry, VertexConsumer consumer) {
      if (flag) {
         int index2 = Math.max(48, (int)((float)(index >>> 24 & 0xFF) * 0.38F));
         this.drawStringWorld(consumer, entry, text, value + 0.6F, value2 + 0.7F, index2 << 24);
      }

      this.drawStringWorld(consumer, entry, text, value, value2, index);
   }

   private static String lambda$new$0Fixed(String text, int index) {
      return "lalahack font " + text + " " + index;
   }

   static {
      formatCodeColors.put('0', 0);
      formatCodeColors.put('1', 170);
      formatCodeColors.put('2', 43520);
      formatCodeColors.put('3', 43690);
      formatCodeColors.put('4', 11141120);
      formatCodeColors.put('5', 11141290);
      formatCodeColors.put('6', 16755200);
      formatCodeColors.put('7', 11184810);
      formatCodeColors.put('8', 5592405);
      formatCodeColors.put('9', 5592575);
      formatCodeColors.put('a', 5635925);
      formatCodeColors.put('b', 5636095);
      formatCodeColors.put('c', 16733525);
      formatCodeColors.put('d', 16733695);
      formatCodeColors.put('e', 16777045);
      formatCodeColors.put('f', 16777215);
   }
}
