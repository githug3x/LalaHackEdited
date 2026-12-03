package lalahack.mod.render.particles;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.util.math.MatrixStack;
import lalahack.api.runtime.Globals;
import lalahack.mod.modules.render.AmbienceModule;
public class TrailAmbienceParticle extends AmbienceParticle {
   private final List<AmbienceTrailQuad> listValue;
   final AmbienceModule ambienceModule;

   public TrailAmbienceParticle(AmbienceModule ambienceModule2, float value, float value2, float value3, float value4, float value5, float value6) {
      super(ambienceModule2, value, value2, value3, value4, value5, value6);
      this.ambienceModule = ambienceModule2;
      this.listValue = new ArrayList();
   }

   @Override
   public boolean tickParticle() {
      if (Globals.mc.player.squaredDistanceTo((double)super.currentX, (double)super.amount5, (double)super.currentZ) > 2500.0) {
         super.countValue -= 5;
      } else if (!Globals.mc
         .world
         .getBlockState(BlockPos.ofFloored((double)super.currentX, (double)super.amount5, (double)super.currentZ))
         .isAir()) {
         super.countValue -= 10;
      } else {
         super.countValue--;
      }

      if (super.countValue <= 0) {
         return true;
      } else {
         this.listValue.removeIf(AmbienceTrailQuad::tickLifetime);
         super.amount = super.currentX;
         super.amount2 = super.amount5;
         super.amount3 = super.currentZ;
         super.currentX = super.currentX + super.amount7;
         super.amount5 = super.amount5 + super.amount8;
         super.currentZ = super.currentZ + super.amount9;
         if (this.listValue.size() < (Integer)this.ambienceModule.trailLen.getValue()) {
            this.listValue
               .add(
                  new AmbienceTrailQuad(
                     this.ambienceModule,
                     new Vec3d((double)super.amount, (double)super.amount2, (double)super.amount3),
                     new Vec3d((double)super.currentX, (double)super.amount5, (double)super.currentZ)
                  )
               );
         }

         super.amount7 *= 0.96F;
         super.amount8 *= 0.96F;
         super.amount9 *= 0.96F;
         return false;
      }
   }

   public void renderTrailQuads(BufferBuilder buffer, MatrixStack matrices, float value, float value2, Color color, Vec3d vec) {

      for (AmbienceTrailQuad ambienceTrailQuad : this.listValue) {
         ambienceTrailQuad.render(buffer, matrices, value, value2, color, vec);
      }
   }
}
