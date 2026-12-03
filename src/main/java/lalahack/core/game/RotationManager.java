package lalahack.core.game;

import bichi.event.system.Subscribe;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.BooleanSupplier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.client.network.ClientPlayerEntity;
import lalahack.api.events.world.LookVectorEvent;
import lalahack.api.events.world.SendMovementEvent;
import lalahack.api.runtime.Globals;
import lalahack.mod.modules.client.AntiCheatModule;
import lalahack.mod.settings.enums.lifecycle.EventPhase;
import lalahack.util.domain.common.game_state.RotateMode;
import lalahack.util.domain.movement.AimRotation;
import lalahack.util.domain.movement.RotationRequest;
import lalahack.util.types.enums.VelocityMode;
public class RotationManager implements Globals {
   private final List<RotationRequest> listValue = new ArrayList<>();
   private boolean flagValue;
   private AimRotation aimRotation;
   private AimRotation previousRotation;
   private AimRotation restoreRotation;
   private AimRotation lastRotation;
   private RotationRequest rotationRequest;
   private int countValue;
   private int restoreRotationTicks;

   public RotationManager() {
      Globals.eventBus.register(this);
   }

   @Subscribe
   public void onSendMovementEvent(SendMovementEvent sendMovementEvent) {
      if (mc.player != null) {
         if (sendMovementEvent.getEventPhase() == EventPhase.PRE) {
            this.listValue.removeIf(RotationManager::isExpiredRequest);
            if (this.listValue.isEmpty()) {
               if (this.lastRotation != null && this.countValue-- > 0) {
                  this.pushRotationHistory(this.lastRotation, true);
               } else {
                  this.countValue = 0;
                  this.pushRotationHistory(new AimRotation(mc.player.getYaw(), mc.player.getPitch()), false);
               }

               return;
            }

            RotationRequest rotationRequest2 = this.listValue.stream().max(Comparator.comparing(RotationRequest::getCountValue)).orElse(null);
            if (rotationRequest2 == null) {
               return;
            }

            this.listValue.remove(rotationRequest2);
            if (!rotationRequest2.isStillValid()) {
               return;
            }

            AimRotation aimRotation5 = this.smoothRotation(rotationRequest2.getAimRotation(), rotationRequest2.getRotateMode());
            AimRotation aimRotation6 = rotationRequest2.getAimRotation();
            boolean flag = Math.abs(MathHelper.wrapDegrees(aimRotation5.getAmount() - aimRotation6.getAmount())) < 0.001F
               && Math.abs(aimRotation5.getAmount2() - aimRotation6.getAmount2()) < 0.001F;
            if (!flag) {
               this.listValue.add(rotationRequest2);
            } else {
               this.rotationRequest = rotationRequest2;
            }

            this.setInstantRotation(aimRotation5);
         } else if (this.rotationRequest != null) {
            if (this.rotationRequest.isStillValid()) {
               this.rotationRequest.runAction();
            }

            this.rotationRequest = null;
         }
      }
   }

   @Subscribe
   public void onLookVectorEvent(LookVectorEvent lookVectorEvent) {
      if (mc.player != null) {
         if (lookVectorEvent.livingEntity == mc.player) {
            if (this.hasActiveRotation()) {
               AimRotation aimRotation5 = this.getCurrentRotation();
               lookVectorEvent.amount = aimRotation5.getAmount();
               lookVectorEvent.pitch = aimRotation5.getAmount2();
               lookVectorEvent.cancel();
            }
         }
      }
   }

   public void requestSyncRotation(AimRotation aimRotation5, Runnable action) {
      this.requestSyncRotationDelayed(aimRotation5, 0, action);
   }

   public void requestSyncRotationDelayed(AimRotation aimRotation5, int index, Runnable action) {
      this.rotateWithVelocity(VelocityMode.SYNC, aimRotation5, index, action, null, null);
   }

   public void requestSyncRotationWithMode(AimRotation aimRotation5, int index, Runnable action, RotateMode rotateMode) {
      this.rotateWithVelocity(VelocityMode.SYNC, aimRotation5, index, action, rotateMode, null);
   }

   public void requestSyncRotationWithModeAndContext(AimRotation aimRotation5, int index, Runnable action, RotateMode rotateMode, Object object) {
      this.rotateWithVelocity(VelocityMode.SYNC, aimRotation5, index, action, rotateMode, object);
   }

   public void rotate(AimRotation aimRotation5, int index, Runnable action, RotateMode rotateMode, Object object, BooleanSupplier condition) {
      this.submitRotationRequest(VelocityMode.SYNC, aimRotation5, index, action, rotateMode, object, condition);
   }

   public void cancel(Object object) {
      if (object != null) {
         this.listValue.removeIf(request -> belongsToObject(object, request));
         if (this.rotationRequest != null && this.rotationRequest.getObjectValue() == object) {
            this.rotationRequest = null;
         }

         if (this.listValue.isEmpty() && this.rotationRequest == null && mc.player != null) {
            AimRotation aimRotation5 = new AimRotation(mc.player.getYaw(), mc.player.getPitch());
            this.lastRotation = aimRotation5;
            this.countValue = 0;
            this.pushRotationHistory(aimRotation5, false);
         }
      }
   }

   public void rotateOnTick(AimRotation aimRotation5, int index, Runnable action) {
      if (mc.player != null) {
         this.requestSilentRotationWithMode(aimRotation5, action, RotateMode.ONTICK);
      }
   }

   public void requestMotionRotation(AimRotation aimRotation5, Runnable action) {
      this.requestMotionRotationDelayed(aimRotation5, 0, action);
   }

   public void requestMotionRotationDelayed(AimRotation aimRotation5, int index, Runnable action) {
      this.rotateWithVelocity(VelocityMode.MOTION, aimRotation5, index, action, null, null);
   }

   public void requestSilentRotation(AimRotation aimRotation5, Runnable action) {
      this.rotateWithVelocity(VelocityMode.SILENT, aimRotation5, 0, action, null, null);
   }

   public void requestSilentRotationWithMode(AimRotation aimRotation5, Runnable action, RotateMode rotateMode) {
      this.rotateWithVelocity(VelocityMode.SILENT, aimRotation5, 0, action, rotateMode, null);
   }

   public boolean hasActiveRotation() {
      return this.rotationRequest != null || !this.listValue.isEmpty() || this.countValue > 0;
   }

   public boolean shouldApplyMoveFix() {
      return AntiCheatModule.isMoveFixActive() && this.hasActiveRotation();
   }

   public void applyRotationBeforeMove(ClientPlayerEntity clientPlayerEntity) {
      if (clientPlayerEntity != null && this.hasActiveRotation()) {
         this.backupAndApplyRotation(clientPlayerEntity);
      }
   }

   public void restoreRotationAfterMove(ClientPlayerEntity clientPlayerEntity) {
      this.restoreBackedUpRotation(clientPlayerEntity);
   }

   public void applyRotationBeforeMoveFix(ClientPlayerEntity clientPlayerEntity) {
      if (clientPlayerEntity != null && this.shouldApplyMoveFix()) {
         this.backupAndApplyRotation(clientPlayerEntity);
      }
   }

   public void restoreRotationAfterMoveFix(ClientPlayerEntity clientPlayerEntity) {
      this.restoreBackedUpRotation(clientPlayerEntity);
   }

   public float getRotationSpeed() {
      return this.getCurrentRotation().getAmount();
   }

   public float getRotationStep() {
      return this.getCurrentRotation().getAmount2();
   }

   public boolean isRotationWithinThreshold(AimRotation aimRotation5, float value) {
      if (mc.player != null && aimRotation5 != null && Float.isFinite(value)) {
         AimRotation aimRotation6 = this.getCurrentRotation();
         float value2 = MathHelper.wrapDegrees(aimRotation5.getAmount() - aimRotation6.getAmount());
         float value3 = aimRotation5.getAmount2() - aimRotation6.getAmount2();
         return value2 * value2 + value3 * value3 <= value * value;
      } else {
         return false;
      }
   }

   public AimRotation interpolateLastRotation(float value) {
      if (!this.flagValue) {
         return null;
      } else {
         return this.previousRotation != null && this.aimRotation != null
            ? new AimRotation(
               MathHelper.lerp(value, this.previousRotation.getAmount(), this.aimRotation.getAmount()),
               MathHelper.lerp(value, this.previousRotation.getAmount2(), this.aimRotation.getAmount2())
            )
            : this.aimRotation;
      }
   }

   public void resetRotationTween(float value, float value2) {
   }

   public boolean hasHigherPriorityRequest(int index) {
      if (this.rotationRequest != null && this.rotationRequest.isStillValid() && this.rotationRequest.getCountValue() > index) {
         return true;
      } else {
         this.listValue.removeIf(RotationManager::isStaleRequest);

         for (RotationRequest rotationRequest2 : this.listValue) {
            if (rotationRequest2.getCountValue() > index) {
               return true;
            }
         }

         return false;
      }
   }

   private void rotateWithVelocity(VelocityMode velocityMode, AimRotation aimRotation5, int index, Runnable action, RotateMode rotateMode, Object object) {
      this.submitRotationRequest(velocityMode, aimRotation5, index, action, rotateMode, object, null);
   }

   private void submitRotationRequest(VelocityMode velocityMode, AimRotation aimRotation5, int index, Runnable action, RotateMode rotateMode, Object object, BooleanSupplier condition) {
      RotateMode rotateMode2 = rotateMode;
      if (rotateMode == null) {
         rotateMode2 = AntiCheatModule.getRotateMode();
      }

      if (rotateMode2 == RotateMode.C06) {
         rotateMode2 = RotateMode.ONTICK;
      }

      RotationRequest rotationRequest2 = new RotationRequest(velocityMode, aimRotation5, index, action, rotateMode2, object, condition);
      if (velocityMode == VelocityMode.SILENT) {
         if (this.hasHigherPriorityRequest(index)) {
            return;
         }

         this.listValue.removeIf(request -> hasTicksBelow(index, request));
         if (this.rotationRequest != null && this.rotationRequest.getCountValue() < index) {
            this.rotationRequest = null;
         }

         AimRotation aimRotation6 = this.smoothRotation(aimRotation5, rotateMode2);
         this.setInstantRotation(aimRotation6);
         if (mc.player != null) {
            float value = mc.player.getYaw();
            float value2 = mc.player.getPitch();
            mc.player.setYaw(aimRotation6.getAmount());
            mc.player.setPitch(aimRotation6.getAmount2());

            try {
               rotationRequest2.runAction();
            } finally {
               mc.player.setYaw(value);
               mc.player.setPitch(value2);
            }
         } else {
            rotationRequest2.runAction();
         }
      } else {
         this.listValue.removeIf(request -> isDuplicateRotation(rotationRequest2, request));
         this.listValue.add(rotationRequest2);
      }
   }

   private AimRotation getCurrentRotation() {
      if (this.lastRotation != null) {
         return this.lastRotation;
      } else {
         return mc.player == null
            ? new AimRotation(0.0F, 0.0F)
            : new AimRotation(mc.player.getYaw(), mc.player.getPitch());
      }
   }

   private AimRotation smoothRotation(AimRotation aimRotation5, RotateMode rotateMode) {
      if (rotateMode != RotateMode.SMOOTH) {
         return aimRotation5;
      } else {
         AimRotation aimRotation6 = this.getCurrentRotation();
         float value = AntiCheatModule.getRotateSpeed();
         float value2 = MathHelper.wrapDegrees(aimRotation5.getAmount() - aimRotation6.getAmount());
         float value3 = aimRotation5.getAmount2() - aimRotation6.getAmount2();
         float value4 = aimRotation6.getAmount() + MathHelper.clamp(value2, -value, value);
         float value5 = MathHelper.clamp(aimRotation6.getAmount2() + MathHelper.clamp(value3, -value, value), -90.0F, 90.0F);
         return new AimRotation(value4, value5);
      }
   }

   private void setInstantRotation(AimRotation aimRotation5) {
      this.lastRotation = aimRotation5;
      this.countValue = 10;
      this.pushRotationHistory(aimRotation5, true);
   }

   private void backupAndApplyRotation(ClientPlayerEntity clientPlayerEntity) {
      if (this.restoreRotationTicks++ == 0) {
         this.restoreRotation = new AimRotation(clientPlayerEntity.getYaw(), clientPlayerEntity.getPitch());
         AimRotation aimRotation5 = this.getCurrentRotation();
         clientPlayerEntity.setYaw(aimRotation5.getAmount());
         clientPlayerEntity.setPitch(aimRotation5.getAmount2());
      }
   }

   private void restoreBackedUpRotation(ClientPlayerEntity clientPlayerEntity) {
      if (clientPlayerEntity != null && this.restoreRotationTicks != 0) {
         if (--this.restoreRotationTicks == 0 && this.restoreRotation != null) {
            clientPlayerEntity.setYaw(this.restoreRotation.getAmount());
            clientPlayerEntity.setPitch(this.restoreRotation.getAmount2());
            this.restoreRotation = null;
         }
      }
   }

   private void pushRotationHistory(AimRotation aimRotation5, boolean flag) {
      if (this.aimRotation != null && flag) {
         this.previousRotation = this.aimRotation;
         this.aimRotation = aimRotation5;
         this.flagValue = true;
         if (MathHelper.abs(this.aimRotation.getAmount() - this.previousRotation.getAmount()) > 320.0F) {
            this.previousRotation = this.aimRotation;
         }
      } else {
         this.previousRotation = aimRotation5;
         this.aimRotation = aimRotation5;
         this.flagValue = flag;
      }
   }

   private static boolean isDuplicateRotation(RotationRequest rotationRequest2, RotationRequest rotationRequest3) {
      return rotationRequest3.matchesRotation(rotationRequest2);
   }

   private static boolean hasTicksBelow(int index, RotationRequest rotationRequest2) {
      return rotationRequest2.getCountValue() < index;
   }

   private static boolean isStaleRequest(RotationRequest rotationRequest2) {
      return !rotationRequest2.isStillValid();
   }

   private static boolean belongsToObject(Object object, RotationRequest rotationRequest2) {
      return rotationRequest2.getObjectValue() == object;
   }

   private static boolean isExpiredRequest(RotationRequest rotationRequest2) {
      return !rotationRequest2.isStillValid();
   }
}
