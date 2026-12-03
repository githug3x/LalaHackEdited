package lalahack.util.network;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.network.OtherClientPlayerEntity;
import lalahack.util.entity.player.BacktrackSnapshot;
import lalahack.util.entity.player.SimulatedPlayerSlot;
import lalahack.util.misc.game.SimulatedPlayerEntity;

public final class RemotePredictionState {
   private final SimulatedPlayerSlot[] simulatedPlayerSlotArray = new SimulatedPlayerSlot[7];
   private long timeValue;
   private Vec3d vec;

   public void onEntityMove(OtherClientPlayerEntity otherClientPlayerEntity, Vec3d vec2, Vec3d vec3, double value, long time) {
      if (otherClientPlayerEntity != null && isFiniteVec(vec2) && isFiniteVec(vec3)) {
         Vec3d vec4 = vec3.subtract(vec2).multiply(clampScale(value));
         boolean flag = vec4.lengthSquared() == 0.0 || vec4.lengthSquared() > 9.0;
         boolean flag2 = time - this.timeValue >= 100L;
         this.timeValue = time;
         this.vec = vec3;
         if (flag) {
            if (flag2) {
               this.updateSlots(otherClientPlayerEntity, vec3);
            }
         } else {
            Object object = null;

            for (int i = 0; i < this.simulatedPlayerSlotArray.length; i++) {
               SimulatedPlayerSlot simulatedPlayerSlot = this.getOrCreateSlot(otherClientPlayerEntity, i);
               if (simulatedPlayerSlot == null) {
                  return;
               }

               simulatedPlayerSlot.timeValue = time;
               if (object == null) {
                  simulatedPlayerSlot.simulatedPlayerEntity.syncPose(otherClientPlayerEntity);
                  simulatedPlayerSlot.simulatedPlayerEntity.setPosition(vec3);
                  simulatedPlayerSlot.simulatedPlayerEntity.setVelocity(vec4);
                  simulatedPlayerSlot.simulatedPlayerEntity.setOnGround(true);
               } else {
                  simulatedPlayerSlot.simulatedPlayerEntity.copyFromSimulated(((SimulatedPlayerSlot)object).simulatedPlayerEntity);
               }

               Vec3d vec5 = simulatedPlayerSlot.simulatedPlayerEntity.getVelocity();
               double value2 = simulatedPlayerSlot.simulatedPlayerEntity.isOnGround() ? -0.0784 : (vec5.y - 0.08) * 0.98;
               simulatedPlayerSlot.simulatedPlayerEntity.setVelocity(vec4.x, value2, vec4.z);
               simulatedPlayerSlot.simulatedPlayerEntity.moveBy(simulatedPlayerSlot.simulatedPlayerEntity.getVelocity());
            }
         }
      }
   }

   public void updatePosition(OtherClientPlayerEntity otherClientPlayerEntity, Vec3d vec2, long time) {
      if (otherClientPlayerEntity != null && isFiniteVec(vec2)) {
         this.vec = vec2;
         this.timeValue = time;
         this.updateSlots(otherClientPlayerEntity, vec2);
      }
   }

   public void tickSlots(OtherClientPlayerEntity otherClientPlayerEntity, long time) {
      if (otherClientPlayerEntity != null) {
         Vec3d vec2 = otherClientPlayerEntity.getInterpolator() == null ? null : otherClientPlayerEntity.getInterpolator().getLerpedPos();
         if (!isFiniteVec(vec2)) {
            vec2 = this.vec;
         }

         if (isFiniteVec(vec2)) {
            for (SimulatedPlayerSlot simulatedPlayerSlot : this.simulatedPlayerSlotArray) {
               if (simulatedPlayerSlot == null || time - simulatedPlayerSlot.timeValue < 150L) {
                  break;
               }

               simulatedPlayerSlot.simulatedPlayerEntity.syncPose(otherClientPlayerEntity);
               simulatedPlayerSlot.simulatedPlayerEntity.setVelocity(Vec3d.ZERO);
               simulatedPlayerSlot.simulatedPlayerEntity.setPosition(vec2);
            }
         }
      }
   }

   public BacktrackSnapshot getBacktrackSnapshot(int index) {
      return index <= 0 ? null : this.getSnapshotAt(Math.min(index - 1, this.simulatedPlayerSlotArray.length - 1));
   }

   public BacktrackSnapshot getSnapshotAt(int index) {
      if (index >= 0 && index < this.simulatedPlayerSlotArray.length && this.simulatedPlayerSlotArray[index] != null) {
         SimulatedPlayerSlot simulatedPlayerSlot = this.simulatedPlayerSlotArray[index];
         return new BacktrackSnapshot(simulatedPlayerSlot.simulatedPlayerEntity.getBoundingBox(), simulatedPlayerSlot.simulatedPlayerEntity.getVelocity(), simulatedPlayerSlot.simulatedPlayerEntity.isOnGround(), simulatedPlayerSlot.timeValue);
      } else {
         return null;
      }
   }

   public static Box getPredictedBox(PlayerEntity player) {
      return getPredictedBoxForTicks(player, RemotePredictionAccess.getBacktrackTicks());
   }

   public static Box getPredictedBoxForTicks(PlayerEntity player, int index) {
      SimulatedPlayerEntity simulatedPlayerEntity = SimulatedPlayerEntity.createFromPlayer(player);
      if (simulatedPlayerEntity != null && index > 0) {
         Vec3d vec2 = new Vec3d((double)player.sidewaysSpeed, (double)player.upwardSpeed, (double)player.forwardSpeed);

         for (int i = 0; i < Math.max(0, Math.min(index, 16)); i++) {
            simulatedPlayerEntity.travel(vec2);
         }

         return simulatedPlayerEntity.getBoundingBox();
      } else {
         return player == null ? new Box(Vec3d.ZERO, Vec3d.ZERO) : player.getBoundingBox();
      }
   }

   public static List collectPredictedBoxes(PlayerEntity player, int index) {
      SimulatedPlayerEntity simulatedPlayerEntity = SimulatedPlayerEntity.createFromPlayer(player);
      if (simulatedPlayerEntity != null && index > 0) {
         Vec3d vec2 = new Vec3d((double)player.sidewaysSpeed, (double)player.upwardSpeed, (double)player.forwardSpeed);
         ArrayList list = new ArrayList(Math.min(index, 16) + 1);
         list.add(simulatedPlayerEntity.getEntityPos());

         for (int i = 0; i < Math.max(0, Math.min(index, 16)); i++) {
            simulatedPlayerEntity.travel(vec2);
            list.add(simulatedPlayerEntity.getEntityPos());
         }

         return List.copyOf(list);
      } else {
         return List.of();
      }
   }

   private SimulatedPlayerSlot getOrCreateSlot(OtherClientPlayerEntity otherClientPlayerEntity, int index) {
      SimulatedPlayerSlot simulatedPlayerSlot = this.simulatedPlayerSlotArray[index];
      if (simulatedPlayerSlot != null) {
         return simulatedPlayerSlot;
      } else {
         SimulatedPlayerEntity simulatedPlayerEntity = SimulatedPlayerEntity.createFromPlayer(otherClientPlayerEntity);
         if (simulatedPlayerEntity == null) {
            return null;
         } else {
            simulatedPlayerSlot = new SimulatedPlayerSlot(simulatedPlayerEntity);
            this.simulatedPlayerSlotArray[index] = simulatedPlayerSlot;
            return simulatedPlayerSlot;
         }
      }
   }

   private void updateSlots(OtherClientPlayerEntity otherClientPlayerEntity, Vec3d vec2) {
      for (int i = 0; i < this.simulatedPlayerSlotArray.length; i++) {
         SimulatedPlayerSlot simulatedPlayerSlot = this.getOrCreateSlot(otherClientPlayerEntity, i);
         if (simulatedPlayerSlot != null) {
            simulatedPlayerSlot.simulatedPlayerEntity.syncPose(otherClientPlayerEntity);
            simulatedPlayerSlot.simulatedPlayerEntity.setPosition(vec2);
         }
      }
   }

   private static boolean isFiniteVec(Vec3d vec2) {
      return vec2 != null && Double.isFinite(vec2.x) && Double.isFinite(vec2.y) && Double.isFinite(vec2.z);
   }

   private static double clampScale(double value) {
      return Double.isFinite(value) ? Math.max(0.1, Math.min(value, 3.0)) : 1.0;
   }
}
