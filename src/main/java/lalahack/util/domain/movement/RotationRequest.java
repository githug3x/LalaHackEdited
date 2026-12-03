package lalahack.util.domain.movement;

import java.util.function.BooleanSupplier;
import net.minecraft.util.math.MathHelper;
import lalahack.util.domain.common.game_state.RotateMode;
import lalahack.util.types.enums.VelocityMode;
public class RotationRequest {
   private final VelocityMode velocityMode;
   private final AimRotation aimRotation;
   private final int countValue;
   private final Runnable runnable;
   private final RotateMode rotateMode;
   private final Object objectValue;
   private final BooleanSupplier booleanSupplier;

   public RotationRequest(
      VelocityMode IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllI11I1,
      AimRotation IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll11111,
      int IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllllll1,
      Runnable IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIIII1,
      RotateMode IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlll1,
      Object IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll1lllI,
      BooleanSupplier IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllllllI
   ) {
      this.velocityMode = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllI11I1;
      this.aimRotation = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll11111;
      this.countValue = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllllll1;
      this.runnable = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIIII1;
      this.rotateMode = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlll1;
      this.objectValue = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll1lllI;
      this.booleanSupplier = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllllllI;
   }

   public boolean isStillValid() {
      return this.booleanSupplier == null || this.booleanSupplier.getAsBoolean();
   }

   public boolean matchesRotation(RotationRequest rotationRequest) {
      return this.objectValue != null && this.objectValue == rotationRequest.objectValue && this.velocityMode == rotationRequest.velocityMode && this.rotateMode == rotationRequest.rotateMode
         ? Math.abs(MathHelper.wrapDegrees(this.aimRotation.getAmount() - rotationRequest.aimRotation.getAmount())) < 0.01F
            && Math.abs(this.aimRotation.getAmount2() - rotationRequest.aimRotation.getAmount2()) < 0.01F
         : false;
   }

   public void runAction() {
      if (this.runnable != null) {
         this.runnable.run();
      }
   }

   public VelocityMode getVelocityMode() {
      return this.velocityMode;
   }

   public AimRotation getAimRotation() {
      return this.aimRotation;
   }

   public int getCountValue() {
      return this.countValue;
   }

   public Runnable getRunnable() {
      return this.runnable;
   }

   public RotateMode getRotateMode() {
      return this.rotateMode;
   }

   public Object getObjectValue() {
      return this.objectValue;
   }

   public BooleanSupplier getBooleanSupplier() {
      return this.booleanSupplier;
   }
}
