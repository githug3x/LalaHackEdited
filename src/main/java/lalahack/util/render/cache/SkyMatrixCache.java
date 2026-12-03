package lalahack.util.render.cache;

import org.joml.Matrix4f;
import org.joml.Vector4f;
public class SkyMatrixCache {
   private final Matrix4f matrix4f = new Matrix4f();
   private final Matrix4f scaledProjectionMatrix = new Matrix4f();
   private final Matrix4f lastProjectionMatrix = new Matrix4f();
   private final Matrix4f viewProjectionMatrix = new Matrix4f();
   private final Matrix4f inverseViewProjectionMatrix = new Matrix4f();
   private final Matrix4f inverseScreenViewMatrix = new Matrix4f();
   private final Vector4f vector4f = new Vector4f();

   public void updateMatrices(Matrix4f matrix, Matrix4f matrix2, int index, int index2, boolean flag) {
      if (!flag || !this.isViewUnchanged(matrix, matrix2, index, index2)) {
         this.matrix4f.set(matrix);
         this.lastProjectionMatrix.set(matrix2);
         this.scaledProjectionMatrix.set(matrix2);
         this.scaledProjectionMatrix.m00(this.scaledProjectionMatrix.m00() * (float)index / (float)(index + 64));
         this.scaledProjectionMatrix.m11(this.scaledProjectionMatrix.m11() * (float)index2 / (float)(index2 + 64));
         this.viewProjectionMatrix.set(this.scaledProjectionMatrix).mul(this.matrix4f);
         this.inverseViewProjectionMatrix.set(this.viewProjectionMatrix).invert();
      }
   }

   public boolean isViewUnchanged(Matrix4f matrix, Matrix4f matrix2, int index, int index2) {
      if (!matrix2.equals(this.lastProjectionMatrix, 1.0E-5F)) {
         return false;
      } else {
         this.vector4f.set(-matrix.m02(), -matrix.m12(), -matrix.m22(), 0.0F);
         this.viewProjectionMatrix.transform(this.vector4f);
         if (!(this.vector4f.w <= 0.0F)
            && !(Math.abs(this.vector4f.x) * (float)(index + 64) > this.vector4f.w * 32.0F)
            && !(Math.abs(this.vector4f.y) * (float)(index2 + 64) > this.vector4f.w * 32.0F)) {
            this.inverseScreenViewMatrix.set(matrix2).mul(matrix).invert();
            float value = 1.0F - 2.0F / (float)(index + 64);
            float value2 = 1.0F - 2.0F / (float)(index2 + 64);

            for (byte value3 = -1; value3 <= 1; value3 += 2) {
               for (byte value4 = -1; value4 <= 1; value4 += 2) {
                  this.vector4f.set((float)value3, (float)value4, 1.0F, 1.0F);
                  this.inverseScreenViewMatrix.transform(this.vector4f);
                  this.vector4f.w = 0.0F;
                  this.viewProjectionMatrix.transform(this.vector4f);
                  if (this.vector4f.w <= 0.0F || Math.abs(this.vector4f.x) > this.vector4f.w * value || Math.abs(this.vector4f.y) > this.vector4f.w * value2) {
                     return false;
                  }
               }
            }

            return true;
         } else {
            return false;
         }
      }
   }

   public Matrix4f getMatrix4f() {
      return this.matrix4f;
   }

   public Matrix4f getMatrix4f2() {
      return this.scaledProjectionMatrix;
   }

   public Matrix4f getMatrix4f4() {
      return this.viewProjectionMatrix;
   }

   public Matrix4f getMatrix4f5() {
      return this.inverseViewProjectionMatrix;
   }
}
