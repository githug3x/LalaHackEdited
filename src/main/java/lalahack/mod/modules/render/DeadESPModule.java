package lalahack.mod.modules.render;

import bichi.event.system.Subscribe;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import net.minecraft.client.render.entity.state.EntityRenderState;
import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.LightningEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.entity.EntityRenderManager;
import lalahack.api.events.lifecycle.ClientTickPostEvent;
import lalahack.api.events.lifecycle.PlayerDeathEvent;
import lalahack.mod.modules.support.Module;
import lalahack.mod.settings.enums.ui.Category;
import lalahack.util.entity.player.PlayerRenderSnapshot;
import lalahack.util.misc.game.DeadPlayerGhost;
import lalahack.util.render.cache.AmbienceStyle;
import lalahack.util.types.settings.Setting;
public class DeadESPModule extends Module {
   public static DeadESPModule INSTANCE;
   public final Setting<Boolean> cancelAnimationSetting = this.addBoolean("CancelAnimation", true);
   public final Setting<AmbienceStyle> modeSetting = this.addEnum("Mode", AmbienceStyle.Sleep);
   public final Setting<Double> sleepTimeSetting = this.addNumber("SleepTime", 2.5, 1.0, 30.0, 0.5);
   public final Setting<Double> sleepYSetting = this.addNumber("SleepY", 0.35, 0.0, 1.0, 0.05);
   public final Setting<Double> alphaTimeSetting = this.addNumber("AlphaTime", 3.0, 0.5, 10.0, 0.1);
   public final Setting<Integer> lightningCountSetting = this.addNumber("LightningCount", 2, 1, 20, 1);
   private static final Map mapValue = Collections.synchronizedMap(new WeakHashMap());
   private final List<DeadPlayerGhost> listValue = new ArrayList();
   private final Set setValue = Collections.newSetFromMap(new WeakHashMap());
   private final Map snapshotCache = new HashMap();

   public DeadESPModule() {
      super("DeadESP", "Renders a ghost where a player died.", Category.RENDER);
      INSTANCE = this;
      this.sleepTimeSetting.setVisibility(this::sleepTimeVisibility);
      this.sleepYSetting.setVisibility(this::sleepHeightVisibility);
      this.alphaTimeSetting.setVisibility(this::alphaTimeVisibility);
      this.lightningCountSetting.setVisibility(this::lightningCountVisibility);
   }

   public static boolean isTrackedEntity(Entity entity) {
      return INSTANCE != null && INSTANCE.setValue.contains(entity);
   }

   public static boolean shouldCancelDeathAnimation(LivingEntityRenderState livingEntityRenderState) {
      return INSTANCE != null && INSTANCE.isEnabled() && (Boolean)INSTANCE.cancelAnimationSetting.getValue() && livingEntityRenderState.deathTime > 0.0F;
   }

   public static boolean isDeadPlayer(LivingEntity entity) {
      return INSTANCE != null
         && INSTANCE.isEnabled()
         && (Boolean)INSTANCE.cancelAnimationSetting.getValue()
         && entity instanceof PlayerEntity
         && entity != mc.player
         && entity.isDead();
   }

   public static Integer getCachedGlowColor(Object object) {
      return (Integer)mapValue.get(object);
   }

   public static void cacheGlowColor(Entity entity, Object object, int index) {
      if (isTrackedEntity(entity)) {
         mapValue.put(object, index);
      }
   }

   @Override
   public void onEnable() {
      this.snapshotCache.clear();
      this.listValue.clear();
      this.setValue.clear();
   }

   @Override
   public void onDisable() {
      this.listValue.clear();
      this.setValue.clear();
      this.snapshotCache.clear();
   }

   @Subscribe
   public void onClientTickPostEvent(ClientTickPostEvent event) {
      if (this.isEnabled() && !isNotInGame()) {
         for (PlayerEntity player : mc.world.getPlayers()) {
            if (player != mc.player) {
               this.snapshotCache.put(player.getUuid(), PlayerRenderSnapshot.createPlayerRenderSnapshot(player));
            }
         }

         this.listValue.removeIf(DeadESPModule::isGhostFinished);
      }
   }

   @Subscribe
   public void onPlayerDeathEvent(PlayerDeathEvent playerDeathEvent) {
      if (this.isEnabled() && !isNotInGame()) {
         if (playerDeathEvent.getLivingEntity() instanceof PlayerEntity player2 && player2 != mc.player) {
            PlayerRenderSnapshot playerRenderSnapshot = (PlayerRenderSnapshot)this.snapshotCache.get(player2.getUuid());
            if (playerRenderSnapshot == null) {
               playerRenderSnapshot = PlayerRenderSnapshot.createPlayerRenderSnapshot(player2);
            }

            if (this.modeSetting.getValue() == AmbienceStyle.Lightning) {
               spawnDeathParticles(playerRenderSnapshot, (Integer)this.lightningCountSetting.getValue());
               return;
            }

            DeadPlayerGhost deadPlayerGhost = this.modeSetting.getValue() == AmbienceStyle.Sleep
               ? DeadPlayerGhost.createSleepingGhost(playerRenderSnapshot, (Double)this.sleepTimeSetting.getValue(), (Double)this.sleepYSetting.getValue())
               : DeadPlayerGhost.createGhostWithLifetime(playerRenderSnapshot, (Double)this.alphaTimeSetting.getValue());
            this.listValue.add(deadPlayerGhost);
            this.setValue.add(deadPlayerGhost.otherClientPlayerEntity);
            return;
         }
      }
   }

   private static void spawnDeathParticles(PlayerRenderSnapshot playerRenderSnapshot, int index) {
      int index2 = Math.max(1, index);

      for (int i = 0; i < index2; i++) {
         double value = playerRenderSnapshot.ratio + (mc.world.random.nextDouble() - 0.5) * 1.2;
         double value2 = playerRenderSnapshot.posZ + (mc.world.random.nextDouble() - 0.5) * 1.2;
         LightningEntity lightningEntity = new LightningEntity(EntityType.LIGHTNING_BOLT, mc.world);
         lightningEntity.setPosition(value, playerRenderSnapshot.posY, value2);
         lightningEntity.setCosmetic(true);
         mc.world.addEntity(lightningEntity);
      }
   }

   public static void renderDeadPlayers(MatrixStack matrices, CameraRenderState cameraRenderState, OrderedRenderCommandQueue orderedRenderCommandQueue) {
      if (INSTANCE != null && INSTANCE.isEnabled() && !isNotInGame()) {
         if (!INSTANCE.listValue.isEmpty()) {
            EntityRenderManager entityRenderManager = mc.getEntityRenderDispatcher();
            Vec3d vec = cameraRenderState.pos != null ? cameraRenderState.pos : mc.gameRenderer.getCamera().getCameraPos();
            float value = mc.getRenderTickCounter().getTickProgress(true);

            for (DeadPlayerGhost deadPlayerGhost : INSTANCE.listValue) {
               if (!deadPlayerGhost.isExpired()) {
                  int index = deadPlayerGhost.getAlpha();
                  if (index > 0) {
                     EntityRenderState entityRenderState = entityRenderManager.getAndUpdateRenderState(deadPlayerGhost.otherClientPlayerEntity, value);
                     cacheGlowColor(deadPlayerGhost.otherClientPlayerEntity, entityRenderState, index);
                     entityRenderManager.render(
                        entityRenderState,
                        cameraRenderState,
                        deadPlayerGhost.otherClientPlayerEntity.getX() - vec.x,
                        deadPlayerGhost.otherClientPlayerEntity.getY() - vec.y,
                        deadPlayerGhost.otherClientPlayerEntity.getZ() - vec.z,
                        matrices,
                        orderedRenderCommandQueue
                     );
                  }
               }
            }
         }
      }
   }

   private static boolean isGhostFinished(DeadPlayerGhost deadPlayerGhost) {
      return deadPlayerGhost.isExpired() || deadPlayerGhost.otherClientPlayerEntity == null;
   }

   private boolean lightningCountVisibility(Integer integer) {
      return this.modeSetting.getValue() == AmbienceStyle.Lightning;
   }

   private boolean alphaTimeVisibility(Double value) {
      return this.modeSetting.getValue() == AmbienceStyle.Alpha;
   }

   private boolean sleepHeightVisibility(Double value) {
      return this.modeSetting.getValue() == AmbienceStyle.Sleep;
   }

   private boolean sleepTimeVisibility(Double value) {
      return this.modeSetting.getValue() == AmbienceStyle.Sleep;
   }
}
