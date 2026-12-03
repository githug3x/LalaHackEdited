package lalahack.mod.render.particles;

import java.awt.Color;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.util.math.MathHelper;
import net.minecraft.client.util.math.MatrixStack;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import lalahack.mod.modules.render.AmbienceModule;
public class AmbienceTrailQuad {
   private final Vec3d vec;
   private final Vec3d previousPoint;
   private int countValue;
   private int previousLifetime;
   final AmbienceModule ambienceModule;

   AmbienceTrailQuad(AmbienceModule ambienceModule2, Vec3d vec3, Vec3d vec22) {
      this.ambienceModule = ambienceModule2;
      this.countValue = 15;
      this.previousLifetime = 15;
      this.vec = vec3;
      this.previousPoint = vec22;
   }

   boolean tickLifetime() {
      this.previousLifetime = this.countValue--;
      return this.countValue <= 0;
   }

   void render(BufferBuilder buffer, MatrixStack matrices, float value, float value2, Color color, Vec3d vec3) {
      float value3 = ((float)this.previousLifetime + (float)(this.countValue - this.previousLifetime) * value) / 15.0F;
      float value4 = value3 * value3;
      if (!(value4 <= 0.01F)) {
         Vec3d vec4 = new Vec3d(
            MathHelper.lerp((double)value, this.vec.x, this.previousPoint.x),
            MathHelper.lerp((double)value, this.vec.y, this.previousPoint.y),
            MathHelper.lerp((double)value, this.vec.z, this.previousPoint.z)
         );
         float value5 = 200.0F * value4;
         float value6 = value2 * 0.1F * (0.5F + value4 * 0.5F);
         Matrix4f matrix = matrices.peek().getPositionMatrix();
         Vector3f vec5 = this.ambienceModule.rotateBillboardOffset(1.0F, 0.0F, 0.0F);
         Vector3f vec6 = this.ambienceModule.rotateBillboardOffset(0.0F, 1.0F, 0.0F);
         int index = Math.round(value5);
         AmbienceModule.emitParticleVertex(buffer, matrix, vec4, vec5, vec6, -value6, value6, 0.0F, 1.0F, index, color, vec3);
         AmbienceModule.emitParticleVertex(buffer, matrix, vec4, vec5, vec6, value6, value6, 1.0F, 1.0F, index, color, vec3);
         AmbienceModule.emitParticleVertex(buffer, matrix, vec4, vec5, vec6, value6, -value6, 1.0F, 0.0F, index, color, vec3);
         AmbienceModule.emitParticleVertex(buffer, matrix, vec4, vec5, vec6, -value6, -value6, 0.0F, 0.0F, index, color, vec3);
      }
   }
}
