package lalahack.util.network;

import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import net.minecraft.entity.EntityPosition;
import net.minecraft.network.packet.s2c.play.EntityPositionSyncS2CPacket;
import net.minecraft.network.packet.c2s.play.PlayerLoadedC2SPacket;
import net.minecraft.util.math.Vec3d;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.GameStateChangeS2CPacket;
import net.minecraft.network.packet.s2c.play.GameStateChangeS2CPacket.Reason;
import net.minecraft.network.packet.s2c.play.GameJoinS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerPositionLookS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerRespawnS2CPacket;
import net.minecraft.network.packet.s2c.play.HealthUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerSpawnPositionS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityPositionS2CPacket;
import net.minecraft.network.packet.c2s.play.TeleportConfirmC2SPacket;
import net.minecraft.network.packet.c2s.play.ClientStatusC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.GlobalPos;
import net.minecraft.world.WorldProperties.SpawnPoint;
import net.minecraft.network.packet.s2c.play.DeathMessageS2CPacket;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.network.packet.s2c.play.CommonPlayerSpawnInfo;
import lalahack.mod.settings.enums.ui.BindSource;
public final class PacketLogFormatter {
   private PacketLogFormatter() {
   }

   public static BindSource classifyPacketSource(Packet packet) {
      if (packet instanceof PlayerMoveC2SPacket) {
         return BindSource.MOVE;
      } else if (packet instanceof DeathMessageS2CPacket
         || packet instanceof PlayerRespawnS2CPacket
         || packet instanceof PlayerPositionLookS2CPacket
         || packet instanceof HealthUpdateS2CPacket
         || packet instanceof GameStateChangeS2CPacket
         || packet instanceof PlayerSpawnPositionS2CPacket
         || packet instanceof GameJoinS2CPacket
         || packet instanceof TeleportConfirmC2SPacket
         || packet instanceof ClientStatusC2SPacket
         || packet instanceof PlayerLoadedC2SPacket) {
         return BindSource.KEY;
      } else if (packet instanceof EntityPositionSyncS2CPacket entityPositionSyncS2CPacket) {
         return isSelfEntityId(entityPositionSyncS2CPacket.id()) ? BindSource.KEY : BindSource.OTHER;
      } else if (packet instanceof EntityPositionS2CPacket entityPositionS2CPacket) {
         return isSelfEntityId(entityPositionS2CPacket.entityId()) ? BindSource.KEY : BindSource.OTHER;
      } else {
         return BindSource.OTHER;
      }
   }

   public static String formatPacket(Packet packet) {
      if (packet instanceof DeathMessageS2CPacket deathMessageS2CPacket) {
         String text = format("PlayerCombatKill");
         int index = deathMessageS2CPacket.playerId();
         String text2 = formatSelfMarker(deathMessageS2CPacket.playerId());
         String text3 = sanitizeLine(deathMessageS2CPacket.message() == null ? "" : deathMessageS2CPacket.message().getString());
         String text4 = formatPlayerPosition();
         String text5 = text3;
         String text6 = text2;
         int index2 = index;
         return text + "entity=" + index2 + text6 + " reason=\"" + text5 + "\" clientPos=" + text4;
      } else if (packet instanceof PlayerRespawnS2CPacket playerRespawnS2CPacket) {
         CommonPlayerSpawnInfo commonPlayerSpawnInfo = playerRespawnS2CPacket.commonPlayerSpawnInfo();
         String text7 = format("Respawn");
         String text8 = String.valueOf(commonPlayerSpawnInfo.dimension().getValue());
         String text9 = String.valueOf(commonPlayerSpawnInfo.gameMode());
         String text10 = Integer.toHexString(playerRespawnS2CPacket.flag() & 255);
         String text11 = formatGlobalPos(commonPlayerSpawnInfo.lastDeathLocation());
         String text12 = text10;
         String text13 = text9;
         String text14 = text8;
         return text7 + "dim=" + text14 + " gameType=" + text13 + " dataToKeep=0x" + text12 + " lastDeath=" + text11;
      } else if (packet instanceof PlayerPositionLookS2CPacket playerPositionLookS2CPacket) {
         return format("PlayerPosition") + "id=" + playerPositionLookS2CPacket.teleportId() + " " + formatEntityPosition(playerPositionLookS2CPacket.change(), playerPositionLookS2CPacket.relatives());
      } else if (packet instanceof HealthUpdateS2CPacket healthUpdateS2CPacket) {
         return format("SetHealth")
            + String.format(Locale.ROOT, "hp=%.2f food=%d sat=%.2f", healthUpdateS2CPacket.getHealth(), healthUpdateS2CPacket.getFood(), healthUpdateS2CPacket.getSaturation());
      } else if (packet instanceof GameStateChangeS2CPacket gameStateChangeS2CPacket) {
         String text15 = format("GameEvent");
         String text16 = String.format(Locale.ROOT, " param=%.2f", gameStateChangeS2CPacket.getValue());
         String text17 = getGameStateReasonName(gameStateChangeS2CPacket.getReason());
         return text15 + "type=" + text17 + text16;
      } else if (packet instanceof PlayerSpawnPositionS2CPacket playerSpawnPositionS2CPacket) {
         net.minecraft.world.WorldProperties.SpawnPoint spawnPoint = playerSpawnPositionS2CPacket.respawnData();
         String text18 = format("SetDefaultSpawn");
         String text19 = String.valueOf(spawnPoint.getDimension().getValue());
         String text20 = String.format(Locale.ROOT, " yaw=%.1f pitch=%.1f", spawnPoint.yaw(), spawnPoint.pitch());
         String text21 = spawnPoint.getPos().toShortString();
         String text22 = text19;
         return text18 + "dim=" + text22 + " pos=" + text21 + text20;
      } else if (packet instanceof EntityPositionSyncS2CPacket entityPositionSyncS2CPacket) {
         String text23 = format("EntityPosSync");
         int index3 = entityPositionSyncS2CPacket.id();
         String text24 = formatSelfMarker(entityPositionSyncS2CPacket.id());
         String text25 = formatEntityPosition(entityPositionSyncS2CPacket.values(), Set.of());
         boolean flag = entityPositionSyncS2CPacket.onGround();
         String text26 = text24;
         int index4 = index3;
         return text23 + "entity=" + index4 + text26 + " onGround=" + flag + " " + text25;
      } else if (packet instanceof EntityPositionS2CPacket entityPositionS2CPacket) {
         String text27 = format("TeleportEntity");
         int index5 = entityPositionS2CPacket.entityId();
         String text28 = formatSelfMarker(entityPositionS2CPacket.entityId());
         String text29 = formatEntityPosition(entityPositionS2CPacket.change(), entityPositionS2CPacket.relatives());
         boolean flag2 = entityPositionS2CPacket.onGround();
         String text30 = text28;
         int index6 = index5;
         return text27 + "entity=" + index6 + text30 + " onGround=" + flag2 + " " + text29;
      } else if (packet instanceof GameJoinS2CPacket gameJoinS2CPacket) {
         return format("Login") + "entity=" + gameJoinS2CPacket.playerEntityId() + " dim=" + gameJoinS2CPacket.commonPlayerSpawnInfo().dimension().getValue();
      } else if (packet instanceof TeleportConfirmC2SPacket teleportConfirmC2SPacket) {
         return format("AcceptTeleport") + "id=" + teleportConfirmC2SPacket.getTeleportId() + " clientPos=" + formatPlayerPosition();
      } else if (packet instanceof ClientStatusC2SPacket clientStatusC2SPacket) {
         return format("ClientCommand") + "action=" + clientStatusC2SPacket.getMode();
      } else if (packet instanceof PlayerLoadedC2SPacket) {
         return format("PlayerLoaded") + "(client reports chunks loaded)";
      } else if (packet instanceof PlayerMoveC2SPacket playerMoveC2SPacket) {
         StringBuilder stringBuilder = new StringBuilder(format("MovePlayer"));
         stringBuilder.append(playerMoveC2SPacket.getClass().getSimpleName());
         if (playerMoveC2SPacket.changesPosition()) {
            stringBuilder.append(String.format(Locale.ROOT, " pos=(%.3f, %.3f, %.3f)", playerMoveC2SPacket.getX(0.0), playerMoveC2SPacket.getY(0.0), playerMoveC2SPacket.getZ(0.0)));
         }

         if (playerMoveC2SPacket.changesLook()) {
            stringBuilder.append(String.format(Locale.ROOT, " rot=(%.1f, %.1f)", playerMoveC2SPacket.getYaw(0.0F), playerMoveC2SPacket.getPitch(0.0F)));
         }

         return stringBuilder.append(" onGround=").append(playerMoveC2SPacket.isOnGround()).toString();
      } else {
         return format(packet.getClass().getSimpleName());
      }
   }

   private static String formatEntityPosition(EntityPosition entityPosition, Set set) {
      Vec3d vec = entityPosition.position();
      StringBuilder stringBuilder = new StringBuilder(
         String.format(
            Locale.ROOT,
            "raw=(%.3f, %.3f, %.3f) rot=(%.1f, %.1f) relatives=%s",
            vec.x,
            vec.y,
            vec.z,
            entityPosition.yaw(),
            entityPosition.pitch(),
            set.isEmpty() ? "none" : set
         )
      );
      ClientPlayerEntity clientPlayerEntity = getClientPlayer();
      if (clientPlayerEntity != null) {
         Vec3d vec2 = set.isEmpty() ? vec : EntityPosition.apply(EntityPosition.fromEntity(clientPlayerEntity), entityPosition, set).position();
         if (!set.isEmpty()) {
            stringBuilder.append(String.format(Locale.ROOT, " absolute=(%.3f, %.3f, %.3f)", vec2.x, vec2.y, vec2.z));
         }

         stringBuilder.append(String.format(Locale.ROOT, " deltaFromClient=%.3f", clientPlayerEntity.getEntityPos().distanceTo(vec2)));
      }

      return stringBuilder.toString();
   }

   private static String formatPlayerPosition() {
      ClientPlayerEntity clientPlayerEntity = getClientPlayer();
      return clientPlayerEntity == null ? "(no player)" : String.format(Locale.ROOT, "(%.3f, %.3f, %.3f)", clientPlayerEntity.getX(), clientPlayerEntity.getY(), clientPlayerEntity.getZ());
   }

   private static String formatGlobalPos(Optional<GlobalPos> optional) {
      return optional.map(PacketLogFormatter::describeGlobalPos).orElse("none");
   }

   private static boolean isSelfEntityId(int index) {
      ClientPlayerEntity clientPlayerEntity = getClientPlayer();
      return clientPlayerEntity != null && clientPlayerEntity.getId() == index;
   }

   private static String formatSelfMarker(int index) {
      return isSelfEntityId(index) ? " (SELF)" : "";
   }

   private static ClientPlayerEntity getClientPlayer() {
      MinecraftClient client = MinecraftClient.getInstance();
      return client == null ? null : client.player;
   }

   private static String format(String text) {
      return String.format(Locale.ROOT, "%-22s ", text);
   }

   private static String sanitizeLine(String text) {
      return text.replace('\n', ' ').replace('\r', ' ');
   }

   private static String getGameStateReasonName(net.minecraft.network.packet.s2c.play.GameStateChangeS2CPacket.Reason reason) {
      if (reason == GameStateChangeS2CPacket.NO_RESPAWN_BLOCK) {
         return "NO_RESPAWN_BLOCK_AVAILABLE";
      } else if (reason == GameStateChangeS2CPacket.RAIN_STARTED) {
         return "START_RAINING";
      } else if (reason == GameStateChangeS2CPacket.RAIN_STOPPED) {
         return "STOP_RAINING";
      } else if (reason == GameStateChangeS2CPacket.GAME_MODE_CHANGED) {
         return "CHANGE_GAME_MODE";
      } else if (reason == GameStateChangeS2CPacket.GAME_WON) {
         return "WIN_GAME";
      } else if (reason == GameStateChangeS2CPacket.DEMO_MESSAGE_SHOWN) {
         return "DEMO_EVENT";
      } else if (reason == GameStateChangeS2CPacket.PROJECTILE_HIT_PLAYER) {
         return "PLAY_ARROW_HIT_SOUND";
      } else if (reason == GameStateChangeS2CPacket.RAIN_GRADIENT_CHANGED) {
         return "RAIN_LEVEL_CHANGE";
      } else if (reason == GameStateChangeS2CPacket.THUNDER_GRADIENT_CHANGED) {
         return "THUNDER_LEVEL_CHANGE";
      } else if (reason == GameStateChangeS2CPacket.PUFFERFISH_STING) {
         return "PUFFER_FISH_STING";
      } else if (reason == GameStateChangeS2CPacket.ELDER_GUARDIAN_EFFECT) {
         return "GUARDIAN_ELDER_EFFECT";
      } else if (reason == GameStateChangeS2CPacket.IMMEDIATE_RESPAWN) {
         return "IMMEDIATE_RESPAWN";
      } else if (reason == GameStateChangeS2CPacket.LIMITED_CRAFTING_TOGGLED) {
         return "LIMITED_CRAFTING";
      } else {
         return reason == GameStateChangeS2CPacket.INITIAL_CHUNKS_COMING ? "LEVEL_CHUNKS_LOAD_START" : "unknown";
      }
   }

   private static String describeGlobalPos(GlobalPos globalPos) {
      return globalPos.dimension().getValue() + " " + globalPos.pos().toShortString();
   }
}
