package lalahack.util.entity.combat;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.world.World;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import lalahack.util.entity.player.EntityTrailPath;
import lalahack.util.misc.game.MotionPrediction;
import lalahack.util.network.RemotePredictionAccess;
import lalahack.util.network.RemotePredictionState;

public final class HitboxPredictionUtil {
   private HitboxPredictionUtil() {
   }

   public static Box predictHitbox(World world, PlayerEntity player, int index, MotionPrediction motionPrediction) {
      if (player == null) {
         return new Box(Vec3d.ZERO, Vec3d.ZERO);
      } else if (index <= 0) {
         return player.getBoundingBox();
      } else if (RemotePredictionAccess.hasRemoteState(player)) {
         Box box = RemotePredictionAccess.getBacktrackBox(player, clampPredictionTicks(index));
         return box == null ? player.getBoundingBox() : box;
      } else {
         return getPredictedBoundingBox(world, player, index, motionPrediction);
      }
   }

   public static boolean hasRemotePrediction(PlayerEntity player, int index) {
      return RemotePredictionAccess.hasRemoteState(player) && RemotePredictionAccess.getBacktrackSnapshot(player, clampPredictionTicks(index)) != null;
   }

   public static List collectPredictedBoxes(World world, PlayerEntity player, boolean flag, int index, MotionPrediction motionPrediction, double value) {
      return collectPredictedBoxesInternal(world, player, flag, index, motionPrediction, value, true, false, false);
   }

   public static List collectPredictedBoxesWithSelf(World world, PlayerEntity player, boolean flag, int index, MotionPrediction motionPrediction, double value, boolean flag2) {
      return collectPredictedBoxesInternal(world, player, flag, index, motionPrediction, value, !flag2, true, flag2);
   }

   private static List collectPredictedBoxesInternal(
      World world, PlayerEntity player, boolean flag, int index, MotionPrediction motionPrediction, double value, boolean flag2, boolean flag3, boolean flag4
   ) {
      if (world != null && player != null && index > 0 && !(value <= 0.0)) {
         ArrayList list = new ArrayList();

         for (PlayerEntity player2 : world.getEntitiesByClass(PlayerEntity.class, player.getBoundingBox().expand(value), Entity::isAlive)) {
            if (!player2.isSpectator() && (player2 != player || flag)) {
               List list2 = flag2 && RemotePredictionAccess.hasRemoteState(player2)
                  ? RemotePredictionAccess.getBacktrackBoxes(player2, clampPredictionTicks(index))
                  : collectTrajectoryPositions(player2, index, motionPrediction, flag3, flag4 && player2 != player);
               if (list2.size() > 1) {
                  list.add(new EntityTrailPath(player2.getUuid(), player2.getId(), List.copyOf(list2)));
               }
            }
         }

         return List.copyOf(list);
      } else {
         return List.of();
      }
   }

   private static Box getPredictedBoundingBox(World world, PlayerEntity player, int index, MotionPrediction motionPrediction) {
      if (world == null) {
         return player.getBoundingBox();
      } else {
         return index >= 7 ? RemotePredictionState.getPredictedBox(player) : RemotePredictionState.getPredictedBoxForTicks(player, index);
      }
   }

   private static List collectTrajectoryPositions(PlayerEntity list, int list2, MotionPrediction list3, boolean list4, boolean list5) {
      ArrayList list6 = new ArrayList(Math.min(list2, 50) + 1);
      Box box = list.getBoundingBox();
      list6.add(list.getEntityPos());
      int index = Math.min(Math.max(list2, 0), 50);

      for (int i = 0; i < index; i++) {
         Vec3d vec = predictStepVelocity(list, i, list3);
         if (list4) {
            vec = rotateVectorByYaw(list, vec, list5);
         }

         if (vec == null || !isFiniteVector(vec)) {
            break;
         }

         Vec3d vec2 = adjustMovementForCollision(list.getEntityWorld(), list, box, vec);
         if (!isFiniteVector(vec2)) {
            break;
         }

         box = box.offset(vec2);
         Vec3d vec3 = createVec3d(box);
         if (((Vec3d)list6.get(list6.size() - 1)).squaredDistanceTo(vec3) > 1.0E-8) {
            list6.add(vec3);
         }
      }

      return list6;
   }

   private static int clampPredictionTicks(int index) {
      return index >= 7 ? 7 : Math.max(0, Math.min(index, 7));
   }

   private static Vec3d rotateVectorByYaw(PlayerEntity player, Vec3d vec, boolean flag) {
      if (vec != null && !flag) {
         double value = Math.hypot(vec.x, vec.z);
         if (value <= 1.0E-8) {
            return new Vec3d(0.0, vec.y, 0.0);
         } else {
            double value2 = Math.toRadians((double)(player.getYaw() + 90.0F));
            return new Vec3d(Math.cos(value2) * value, vec.y, Math.sin(value2) * value);
         }
      } else {
         return Vec3d.ZERO;
      }
   }

   private static Vec3d predictStepVelocity(PlayerEntity player, int index, MotionPrediction motionPrediction) {
      Vec3d vec = player.getVelocity();
      if (!isFiniteVector(vec)) {
         return null;
      } else {
         double value = vec.y > 0.0 ? vec.y * motionPrediction.getRatio2() : vec.y * motionPrediction.getRatio3();
         if (motionPrediction.isFlagValue()) {
            value = vec.y - 0.04 * motionPrediction.getRatio() * (double)index;
         }

         return new Vec3d(vec.x, value, vec.z);
      }
   }

   private static Vec3d adjustMovementForCollision(World world, PlayerEntity player, Box box, Vec3d vec) {
      return world != null && !(vec.lengthSquared() <= 1.0E-8)
         ? Entity.adjustMovementForCollisions(player, vec, box, world, new ArrayList(world.getEntityCollisions(player, box.stretch(vec))))
         : vec;
   }

   private static Vec3d createVec3d(Box box) {
      return new Vec3d((box.minX + box.maxX) * 0.5, box.minY, (box.minZ + box.maxZ) * 0.5);
   }

   private static boolean isFiniteVector(Vec3d vec) {
      return vec != null && Double.isFinite(vec.x) && Double.isFinite(vec.y) && Double.isFinite(vec.z);
   }
}
