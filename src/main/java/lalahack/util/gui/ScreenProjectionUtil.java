package lalahack.util.gui;

import net.minecraft.client.network.ClientPlayerLikeState;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.MathHelper;
import net.minecraft.client.render.Camera;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.util.math.RotationAxis;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.joml.Vector4f;
import lalahack.api.runtime.Globals;
import lalahack.mod.modules.render.CameraModule;
public class ScreenProjectionUtil implements Globals {
   public static Matrix4f buildProjectionMatrix() {
      Camera camera = mc.gameRenderer.getCamera();
      float value = getEffectiveFov();
      float value2 = getEffectiveAspect();
      Matrix4f matrix = new Matrix4f().perspective(value * 0.017453292F, value2, 0.05F, mc.gameRenderer.getFarPlaneDistance());
      if ((Boolean)mc.options.getBobView().getValue() && mc.getCameraEntity() instanceof AbstractClientPlayerEntity abstractClientPlayerEntity) {
         ClientPlayerLikeState clientPlayerLikeState = abstractClientPlayerEntity.getState();
         float value3 = camera.getLastTickProgress();
         float value4 = clientPlayerLikeState.getReverseLerpedDistanceMoved(value3);
         float value5 = clientPlayerLikeState.lerpMovement(value3);
         MatrixStack matrices = new MatrixStack();
         matrices.translate(
            MathHelper.sin((double)(value4 * 3.1415927F)) * value5 * 0.5F, -Math.abs(MathHelper.cos((double)(value4 * 3.1415927F)) * value5), 0.0F
         );
         matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(MathHelper.sin((double)(value4 * 3.1415927F)) * value5 * 3.0F));
         matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(Math.abs(MathHelper.cos((double)(value4 * 3.1415927F - 0.2F))) * value5 * 5.0F));
         matrix.mul(matrices.peek().getPositionMatrix());
      }

      Quaternionf quaternionf = camera.getRotation().conjugate(new Quaternionf());
      Matrix4f matrix2 = new Matrix4f().rotation(quaternionf);
      return matrix.mul(matrix2);
   }

   public static Vector3f projectWorldPoint(double value, double value2, double value3, Matrix4f matrix) {
      Camera camera = mc.gameRenderer.getCamera();
      Vec3d vec = camera.getCameraPos();
      Vector4f vector4f = new Vector4f((float)(value - vec.x), (float)(value2 - vec.y), (float)(value3 - vec.z), 1.0F);
      matrix.transform(vector4f);
      if (vector4f.w <= 0.05F) {
         return null;
      } else {
         float value4 = vector4f.x / vector4f.w;
         float value5 = vector4f.y / vector4f.w;
         float value6 = (float)mc.getWindow().getScaleFactor();
         float value7 = (float)mc.getWindow().getFramebufferWidth() / value6;
         float value8 = (float)mc.getWindow().getFramebufferHeight() / value6;
         float value9 = (value4 + 1.0F) * 0.5F * value7;
         float value10 = (1.0F - value5) * 0.5F * value8;
         return new Vector3f(value9, value10, vector4f.w);
      }
   }

   public static Vector3f project(Vec3d vec, Matrix4f matrix) {
      return projectWorldPoint(vec.x, vec.y, vec.z, matrix);
   }

   public static Vector4f projectEntity(Entity entity, float value, Matrix4f matrix, float value2) {
      Camera camera = mc.gameRenderer.getCamera();
      Vec3d vec = camera.getCameraPos();
      double value3 = MathHelper.lerp((double)value, entity.lastX, entity.getX());
      double value4 = MathHelper.lerp((double)value, entity.lastY, entity.getY());
      double value5 = MathHelper.lerp((double)value, entity.lastZ, entity.getZ());
      Vec3d vec2 = new Vec3d(value3, value4, value5);
      float value6 = entity.getWidth();
      float value7 = entity.getHeight();
      double value8 = (double)value6 * 0.5 * (double)value2;
      Vec3d vec3 = vec2.subtract(vec);
      double value9 = vec3.lengthSquared();
      if (value9 < 0.05) {
         return null;
      } else {
         double value10 = Math.sqrt(vec3.x * vec3.x + vec3.z * vec3.z);
         Vec3d vec4;
         if (value10 > 0.001) {
            vec4 = new Vec3d(-vec3.z / value10, 0.0, vec3.x / value10);
         } else {
            vec4 = new Vec3d(1.0, 0.0, 0.0);
         }

         Vec3d vec5 = vec2.add(vec4.multiply(-value8));
         Vec3d vec6 = vec2.add(vec4.multiply(value8));
         Vec3d vec7 = vec5.add(0.0, (double)value7, 0.0);
         Vec3d vec8 = vec6.add(0.0, (double)value7, 0.0);
         Vector3f vec9 = project(vec5, matrix);
         Vector3f vec10 = project(vec6, matrix);
         Vector3f vec11 = project(vec7, matrix);
         Vector3f vec12 = project(vec8, matrix);
         if (vec9 != null && vec10 != null && vec11 != null && vec12 != null) {
            float value11 = Math.min(Math.min(vec9.x, vec10.x), Math.min(vec11.x, vec12.x));
            float value12 = Math.max(Math.max(vec9.x, vec10.x), Math.max(vec11.x, vec12.x));
            float value13 = Math.min(Math.min(vec9.y, vec10.y), Math.min(vec11.y, vec12.y));
            float value14 = Math.max(Math.max(vec9.y, vec10.y), Math.max(vec11.y, vec12.y));
            return new Vector4f(value11, value13, value12, value14);
         } else {
            Vector3f vec13 = project(vec2, matrix);
            Vector3f vec14 = project(vec2.add(0.0, (double)value7, 0.0), matrix);
            if (vec13 != null && vec14 != null) {
               float value15 = Math.abs(vec13.y - vec14.y);
               float value16 = value15 * (value6 / Math.max(0.1F, value7)) * value2;
               return new Vector4f(vec13.x - value16 * 0.5F, vec14.y, vec13.x + value16 * 0.5F, vec13.y);
            } else {
               return null;
            }
         }
      }
   }

   private static float getEffectiveFov() {
      CameraModule cameraModule = CameraModule.getCameraModule();
      return cameraModule != null && cameraModule.isFovEnabled()
         ? ((Double)cameraModule.fovValueSetting.getValue()).floatValue()
         : (float)((Integer)mc.options.getFov().getValue()).intValue();
   }

   private static float getEffectiveAspect() {
      CameraModule cameraModule = CameraModule.getCameraModule();
      return cameraModule != null && cameraModule.isAspectRatioEnabled()
         ? ((Double)cameraModule.ratioSetting.getValue()).floatValue()
         : (float)mc.getWindow().getFramebufferWidth() / Math.max(1.0F, (float)mc.getWindow().getFramebufferHeight());
   }
}
