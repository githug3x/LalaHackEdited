package lalahack.mod.gui.clickgui;

import net.minecraft.client.util.math.MatrixStack;
import lalahack.mod.render.geometry.QuadMeshBuffer;

public final class ScreenQuadRenderer {
   private static final QuadMeshBuffer constantValue = new QuadMeshBuffer();
   private static final QuadMeshBuffer dynamicQuadBuffer = new QuadMeshBuffer();
   public static final MatrixStack matrices = new MatrixStack();

   private ScreenQuadRenderer() {
   }

   public static void drawQuad() {
      constantValue.disableCulling(matrices);
   }

   public static void endQuad() {
      constantValue.drawBatch();
   }

   public static void submitQuad(float value, float value2, float value3, float value4, float value5, float value6) {
      float value7 = value / value5 * 2.0F - 1.0F;
      float value8 = (value + value3) / value5 * 2.0F - 1.0F;
      float value9 = 1.0F - value2 / value6 * 2.0F;
      float value10 = 1.0F - (value2 + value4) / value6 * 2.0F;
      dynamicQuadBuffer.beginFrame();
      dynamicQuadBuffer.putQuadInts(
         dynamicQuadBuffer.putFloat2((double)value7, (double)value10).nextIndex(),
         dynamicQuadBuffer.putFloat2((double)value7, (double)value9).nextIndex(),
         dynamicQuadBuffer.putFloat2((double)value8, (double)value9).nextIndex(),
         dynamicQuadBuffer.putFloat2((double)value8, (double)value10).nextIndex()
      );
      dynamicQuadBuffer.uploadBuffer();
      dynamicQuadBuffer.disableCulling(matrices);
      dynamicQuadBuffer.drawBatch();
      dynamicQuadBuffer.setFlagValue2();
   }

   public static void beginQuad() {
      constantValue.setFlagValue2();
   }

   static {
      constantValue.beginFrame();
      constantValue.putQuadInts(
         constantValue.putFloat2(-1.0, -1.0).nextIndex(),
         constantValue.putFloat2(-1.0, 1.0).nextIndex(),
         constantValue.putFloat2(1.0, 1.0).nextIndex(),
         constantValue.putFloat2(1.0, -1.0).nextIndex()
      );
      constantValue.uploadBuffer();
   }
}
