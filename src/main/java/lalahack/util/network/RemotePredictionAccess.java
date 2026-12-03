package lalahack.util.network;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.network.OtherClientPlayerEntity;
import net.minecraft.client.network.ClientPlayerEntity;
import lalahack.mod.modules.client.AntiCheatModule;
import lalahack.mod.modules.misc.FakePlayerModule;
import lalahack.util.entity.player.BacktrackSnapshot;

public final class RemotePredictionAccess {
   private RemotePredictionAccess() {
   }

   public static boolean hasRemoteState(PlayerEntity player) {
      return getRemoteState(player) != null;
   }

   public static void pushMoveUpdate(OtherClientPlayerEntity otherClientPlayerEntity, Vec3d vec, Vec3d vec2) {
      MinecraftClient client = MinecraftClient.getInstance();
      RemotePredictionState remotePredictionState = getRemoteState(otherClientPlayerEntity);
      if (otherClientPlayerEntity != null
         && client.player != null
         && client.world != null
         && AntiCheatModule.isPredictionEnabled()
         && otherClientPlayerEntity.getEntityWorld() == client.world
         && !(otherClientPlayerEntity.squaredDistanceTo(client.player) > 400.0)
         && remotePredictionState != null) {
         remotePredictionState.onEntityMove(otherClientPlayerEntity, vec, vec2, AntiCheatModule.getPredictionFactor(), currentTimeMillis());
      }
   }

   public static void pushPositionUpdate(OtherClientPlayerEntity otherClientPlayerEntity, Vec3d vec) {
      MinecraftClient client = MinecraftClient.getInstance();
      RemotePredictionState remotePredictionState = getRemoteState(otherClientPlayerEntity);
      if (otherClientPlayerEntity != null
         && client.player != null
         && client.world != null
         && AntiCheatModule.isPredictionEnabled()
         && otherClientPlayerEntity.getEntityWorld() == client.world
         && !(otherClientPlayerEntity.squaredDistanceTo(client.player) > 400.0)
         && remotePredictionState != null) {
         remotePredictionState.updatePosition(otherClientPlayerEntity, vec, currentTimeMillis());
      }
   }

   public static void tickAllPredictions(ClientPlayerEntity now) {
      if (now != null && now.getEntityWorld() != null) {
         long now2 = currentTimeMillis();

         for (PlayerEntity player : now.getEntityWorld().getPlayers()) {
            if (player instanceof OtherClientPlayerEntity) {
               OtherClientPlayerEntity otherClientPlayerEntity = (OtherClientPlayerEntity)player;
               RemotePredictionState remotePredictionState = getRemoteState(otherClientPlayerEntity);
               if (remotePredictionState != null) {
                  remotePredictionState.tickSlots(otherClientPlayerEntity, now2);
               }
            }
         }
      }
   }

   public static BacktrackSnapshot getBacktrackSnapshot(PlayerEntity player, int index) {
      if (!AntiCheatModule.isPredictionEnabled()) {
         return null;
      } else {
         RemotePredictionState remotePredictionState = getRemoteState(player);
         if (remotePredictionState == null) {
            return null;
         } else {
            return index == 7 ? resolveSnapshot(remotePredictionState) : remotePredictionState.getBacktrackSnapshot(index);
         }
      }
   }

   public static Box getBacktrackBox(PlayerEntity player, int index) {
      BacktrackSnapshot backtrackSnapshot = getBacktrackSnapshot(player, index);
      return backtrackSnapshot == null ? null : backtrackSnapshot.getBox();
   }

   public static List getBacktrackBoxes(PlayerEntity player, int index) {
      if (!AntiCheatModule.isPredictionEnabled()) {
         return List.of();
      } else {
         RemotePredictionState remotePredictionState = getRemoteState(player);
         if (remotePredictionState == null) {
            return List.of();
         } else {
            int index2 = index == 7 ? 7 : Math.max(0, Math.min(index, 7));
            ArrayList list = new ArrayList(index2 + 1);
            list.add(player.getEntityPos());

            for (int i = 0; i < index2; i++) {
               BacktrackSnapshot backtrackSnapshot = remotePredictionState.getSnapshotAt(i);
               if (backtrackSnapshot != null) {
                  list.add(backtrackSnapshot.createVec3d());
               }
            }

            return List.copyOf(list);
         }
      }
   }

   public static BacktrackSnapshot getLatestSnapshot(PlayerEntity player) {
      if (!AntiCheatModule.isPredictionEnabled()) {
         return null;
      } else {
         RemotePredictionState remotePredictionState = getRemoteState(player);
         return remotePredictionState == null ? null : resolveSnapshot(remotePredictionState);
      }
   }

   private static RemotePredictionState getRemoteState(PlayerEntity player) {
      return player instanceof OtherClientPlayerEntity && !FakePlayerModule.isFakePlayerProfile(player) && player instanceof RemotePredictionStateAccessor remotePredictionStateAccessor
         ? remotePredictionStateAccessor.lalahack$getRemotePredictionState()
         : null;
   }

   private static BacktrackSnapshot resolveSnapshot(RemotePredictionState remotePredictionState) {
      int index = Math.max(0, Math.min(getBacktrackTicks() - 1, 6));
      return remotePredictionState.getSnapshotAt(index);
   }

   public static int getBacktrackTicks() {
      MinecraftClient client = MinecraftClient.getInstance();
      if (client.player != null && client.getNetworkHandler() != null) {
         PlayerListEntry playerListEntry = client.getNetworkHandler().getPlayerListEntry(client.player.getUuid());
         int index = playerListEntry == null ? 0 : playerListEntry.getLatency();
         return Math.max(0, Math.min(index / 50, 4));
      } else {
         return 0;
      }
   }

   private static long currentTimeMillis() {
      return System.nanoTime() / 1000000L;
   }
}
