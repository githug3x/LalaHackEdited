package lalahack.mod.gui.text;

import java.util.LinkedHashMap;
import java.util.Map.Entry;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.util.Identifier;
import net.minecraft.client.gui.DrawContext;
import org.joml.Matrix4f;
import lalahack.api.runtime.NoOpCloseable;
import lalahack.util.gui.LhGuiRenderState;
import lalahack.util.render.graphics.BufferBuilderFactory;
import lalahack.util.types.collections.IntList;
import lalahack.util.types.records.BatchStats;

public final class TextureBatchRenderer {
   private static final Matrix4f constantValue = new Matrix4f();
   private float[] floatArray = new float[512];
   private float[] quadMinY = new float[512];
   private float[] quadMaxX = new float[512];
   private float[] quadMaxY = new float[512];
   private float[] quadMinU = new float[512];
   private float[] quadMinV = new float[512];
   private float[] quadMaxU = new float[512];
   private float[] quadMaxV = new float[512];
   private int[] intArray = new int[512];
   private int[] quadFirstColor = new int[512];
   private int[] quadSecondColor = new int[512];
   private int[] quadThirdColor = new int[512];
   private Identifier[] identifier = new Identifier[512];
   private int countValue;
   private boolean flagValue;
   private final BatchStats batchStats = new BatchStats();
   private final BatchStats lastFlushStats = new BatchStats();

   public boolean isFlagValue() {
      return this.flagValue;
   }

   public BatchStats getBatchStats2() {
      return this.lastFlushStats;
   }

   public NoOpCloseable beginBatch(DrawContext context) {
      this.flagValue = true;
      this.countValue = 0;
      this.batchStats.reset();
      return NoOpCloseable.constantValue;
   }

   public void drawTexturedQuad(Identifier id, float value, float value2, float value3, float value4, float value5, float value6, float value7, float value8, int index, int index2) {
      if (this.flagValue) {
         int index3 = this.allocateSlot();
         this.storeQuad(index3, id, value, value2, value3, value4, value5, value6, value7, value8, index, index, index2, index2);
         this.batchStats.addGlyph();
         this.batchStats.addQuad();
      }
   }

   public void drawTexturedQuadUniformColor(Identifier id, float value, float value2, float value3, float value4, float value5, float value6, float value7, float value8, int index) {
      this.drawGradientQuad(id, value, value2, value3, value4, value5, value6, value7, value8, index, index, index, index);
   }

   public void drawGradientQuad(
      Identifier id,
      float value,
      float value2,
      float value3,
      float value4,
      float value5,
      float value6,
      float value7,
      float value8,
      int index,
      int index2,
      int index3,
      int index4
   ) {
      if (this.flagValue && !(value3 <= 0.0F) && !(value4 <= 0.0F)) {
         int index5 = this.allocateSlot();
         this.storeQuad(index5, id, value, value2, value + value3, value2 + value4, value5, value6, value7, value8, index, index2, index3, index4);
         this.batchStats.addImage();
         this.batchStats.addQuad();
      }
   }

   // $VF: Could not verify finally blocks. A semaphore variable has been added to preserve control flow.
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   public void flush() {
      boolean flag = false /* VF: Semaphore variable */;

      label112: {
         try {
            flag = true;
            if (this.countValue == 0) {
               flag = false;
               break label112;
            }

            LinkedHashMap<Identifier, IntList> map = new LinkedHashMap<>();

            for (int i = 0; i < this.countValue; i++) {
               map.computeIfAbsent(this.identifier[i], TextureBatchRenderer::newIndexList).add(i);
            }

            LhGuiRenderState.setupOrthoProjection();

            for (Entry<Identifier, IntList> entry : map.entrySet()) {
               this.renderQuadBatch((Identifier)entry.getKey(), (IntList)entry.getValue());
               this.batchStats.addTextureAndDrawCall();
            }

            BufferBuilderFactory.resetAllBuilders();
            flag = false;
         } finally {
            if (flag) {
               this.lastFlushStats.copyFrom(this.batchStats);
               this.flagValue = false;
               this.countValue = 0;

               for (int j = 0; j < this.identifier.length; j++) {
                  this.identifier[j] = null;
               }
            }
         }

         this.lastFlushStats.copyFrom(this.batchStats);
         this.flagValue = false;
         this.countValue = 0;

         for (int k = 0; k < this.identifier.length; k++) {
            this.identifier[k] = null;
         }

         return;
      }

      this.lastFlushStats.copyFrom(this.batchStats);
      this.flagValue = false;
      this.countValue = 0;

      for (int l = 0; l < this.identifier.length; l++) {
         this.identifier[l] = null;
      }
   }

   private void renderQuadBatch(Identifier id, IntList intList) {
      TexturedQuadRenderer texturedQuadRenderer = BufferBuilderFactory.createTexturedQuadRenderer(RenderPipelines.GUI_TEXTURED, id);

      for (int i = 0; i < intList.countValue; i++) {
         int index = intList.intArray[i];
         texturedQuadRenderer.writeQuadVertex(constantValue, this.floatArray[index], this.quadMinY[index], 0.0F, this.quadMinU[index], this.quadMinV[index], this.intArray[index]);
         texturedQuadRenderer.writeQuadVertex(constantValue, this.floatArray[index], this.quadMaxY[index], 0.0F, this.quadMinU[index], this.quadMaxV[index], this.quadFirstColor[index]);
         texturedQuadRenderer.writeQuadVertex(constantValue, this.quadMaxX[index], this.quadMaxY[index], 0.0F, this.quadMaxU[index], this.quadMaxV[index], this.quadSecondColor[index]);
         texturedQuadRenderer.writeQuadVertex(constantValue, this.quadMaxX[index], this.quadMinY[index], 0.0F, this.quadMaxU[index], this.quadMinV[index], this.quadThirdColor[index]);
      }

      texturedQuadRenderer.render();
   }

   private int allocateSlot() {
      if (this.countValue == this.identifier.length) {
         this.growBuffers();
      }

      return this.countValue++;
   }

   private void storeQuad(
      int index,
      Identifier id,
      float value,
      float value2,
      float value3,
      float value4,
      float value5,
      float value6,
      float value7,
      float value8,
      int index2,
      int index3,
      int index4,
      int index5
   ) {
      this.floatArray[index] = value;
      this.quadMinY[index] = value2;
      this.quadMaxX[index] = value3;
      this.quadMaxY[index] = value4;
      this.quadMinU[index] = value5;
      this.quadMinV[index] = value6;
      this.quadMaxU[index] = value7;
      this.quadMaxV[index] = value8;
      this.intArray[index] = index2;
      this.quadFirstColor[index] = index3;
      this.quadSecondColor[index] = index4;
      this.quadThirdColor[index] = index5;
      this.identifier[index] = id;
   }

   private void growBuffers() {
      int index = this.identifier.length * 2;
      this.floatArray = resizeArray(this.floatArray, index);
      this.quadMinY = resizeArray(this.quadMinY, index);
      this.quadMaxX = resizeArray(this.quadMaxX, index);
      this.quadMaxY = resizeArray(this.quadMaxY, index);
      this.quadMinU = resizeArray(this.quadMinU, index);
      this.quadMinV = resizeArray(this.quadMinV, index);
      this.quadMaxU = resizeArray(this.quadMaxU, index);
      this.quadMaxV = resizeArray(this.quadMaxV, index);
      this.intArray = resizeArray(this.intArray, index);
      this.quadFirstColor = resizeArray(this.quadFirstColor, index);
      this.quadSecondColor = resizeArray(this.quadSecondColor, index);
      this.quadThirdColor = resizeArray(this.quadThirdColor, index);
      Identifier[] value = new Identifier[index];
      System.arraycopy(this.identifier, 0, value, 0, this.identifier.length);
      this.identifier = value;
   }

   private static float[] resizeArray(float[] values, int index) {
      float[] values2 = new float[index];
      System.arraycopy(values, 0, values2, 0, values.length);
      return values2;
   }

   private static int[] resizeArray(int[] values, int index) {
      int[] values2 = new int[index];
      System.arraycopy(values, 0, values2, 0, values.length);
      return values2;
   }

   private static IntList newIndexList(Identifier id) {
      return new IntList();
   }
}
