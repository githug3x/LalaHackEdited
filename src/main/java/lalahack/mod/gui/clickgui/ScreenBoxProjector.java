package lalahack.mod.gui.clickgui;

import org.joml.Matrix4f;
import org.joml.Vector4f;

public final class ScreenBoxProjector {
   private final Vector4f vector4f = new Vector4f();
   private final Vector4f bottomRightCorner = new Vector4f();
   private final Vector4f topLeftCorner = new Vector4f();
   private final Vector4f topRightCorner = new Vector4f();

   public boolean projectBox(
      Matrix4f matrix, double value, double value2, double value3, float value4, float value5, float value6, float value7, float value8, Vector4f vector4f5
   ) {
      if (value * value + value2 * value2 + value3 * value3 < 0.05) {
         return false;
      } else {
         double value9 = Math.sqrt(value * value + value3 * value3);
         double value10 = (double)value4 * 0.5 * (double)value6;
         double value11 = value9 > 0.001 ? -value3 / value9 * value10 : value10;
         double value12 = value9 > 0.001 ? value / value9 * value10 : 0.0;
         boolean flag = projectPoint(matrix, value - value11, value2, value3 - value12, value7, value8, this.vector4f);
         boolean flag2 = projectPoint(matrix, value + value11, value2, value3 + value12, value7, value8, this.bottomRightCorner);
         boolean flag3 = projectPoint(matrix, value - value11, value2 + (double)value5, value3 - value12, value7, value8, this.topLeftCorner);
         boolean flag4 = projectPoint(matrix, value + value11, value2 + (double)value5, value3 + value12, value7, value8, this.topRightCorner);
         if (flag && flag2 && flag3 && flag4) {
            vector4f5.set(
               Math.min(Math.min(this.vector4f.x, this.bottomRightCorner.x), Math.min(this.topLeftCorner.x, this.topRightCorner.x)),
               Math.min(Math.min(this.vector4f.y, this.bottomRightCorner.y), Math.min(this.topLeftCorner.y, this.topRightCorner.y)),
               Math.max(Math.max(this.vector4f.x, this.bottomRightCorner.x), Math.max(this.topLeftCorner.x, this.topRightCorner.x)),
               Math.max(Math.max(this.vector4f.y, this.bottomRightCorner.y), Math.max(this.topLeftCorner.y, this.topRightCorner.y))
            );
         } else {
            if (!projectPoint(matrix, value, value2, value3, value7, value8, this.vector4f)
               || !projectPoint(matrix, value, value2 + (double)value5, value3, value7, value8, this.topLeftCorner)) {
               return false;
            }

            float value13 = Math.abs(this.vector4f.y - this.topLeftCorner.y);
            float value14 = value13 * (value4 / Math.max(0.1F, value5)) * value6;
            vector4f5.set(this.vector4f.x - value14 * 0.5F, this.topLeftCorner.y, this.vector4f.x + value14 * 0.5F, this.vector4f.y);
         }

         return vector4f5.isFinite();
      }
   }

   private static boolean projectPoint(Matrix4f matrix, double value, double value2, double value3, float value4, float value5, Vector4f vector4f5) {
      matrix.transform(vector4f5.set((float)value, (float)value2, (float)value3, 1.0F));
      if (vector4f5.w <= 0.05F) {
         return false;
      } else {
         vector4f5.x = (vector4f5.x / vector4f5.w + 1.0F) * 0.5F * value4;
         vector4f5.y = (1.0F - vector4f5.y / vector4f5.w) * 0.5F * value5;
         return true;
      }
   }

   public static boolean isInsideScreen(Vector4f vector4f5, float value, float value2, float value3) {
      return vector4f5.z >= -value3 && vector4f5.x <= value + value3 && vector4f5.w >= -value3 && vector4f5.y <= value2 + value3;
   }
}
