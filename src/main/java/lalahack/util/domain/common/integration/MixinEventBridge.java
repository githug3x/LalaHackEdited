package lalahack.util.domain.common.integration;

import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.Entity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.hit.HitResult;
import net.minecraft.entity.EntityDimensions;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.component.DataComponentTypes;
import lalahack.api.events.lifecycle.ClientTickEvent;
import lalahack.api.events.lifecycle.ClientTickPostEvent;
import lalahack.api.events.render.ItemSlowdownEvent;
import lalahack.api.events.render.JumpCooldownEvent;
import lalahack.api.events.world.SendMovementEvent;
import lalahack.api.runtime.Globals;
import lalahack.mod.modules.movement.NoPushModule;
import lalahack.mod.modules.movement.NoSlowModule;
import lalahack.mod.modules.movement.ScaffoldModule;
import lalahack.mod.modules.player.GhostHandModule;
import lalahack.mod.modules.player.NoEffectModule;
import lalahack.mod.settings.enums.lifecycle.EventPhase;
import lalahack.util.network.RemotePredictionAccess;
public class MixinEventBridge {
   public static HitResult raycastForGhostHand(ClientPlayerEntity clientPlayerEntity, Entity entity, float value) {
      return GhostHandModule.isGhostHandActive() ? entity.raycast(clientPlayerEntity.getBlockInteractionRange(), value, false) : null;
   }

   public static boolean isNoPushActive() {
      return NoPushModule.isNoPushActive();
   }

   public static float modifyItemSlowdown(ClientPlayerEntity clientPlayerEntity, float value) {
      ItemSlowdownEvent itemSlowdownEvent = new ItemSlowdownEvent(value);
      Globals.eventBus.post(itemSlowdownEvent);
      float value2 = itemSlowdownEvent.getAmount();
      NoSlowModule noSlowModule = lalahack.LaLaHack.moduleManager == null ? null : (NoSlowModule)lalahack.LaLaHack.moduleManager.getModule(NoSlowModule.class);
      if (noSlowModule != null && noSlowModule.isEnabled() && clientPlayerEntity.isUsingItem()) {
         ItemStack stack = clientPlayerEntity.getActiveItem();
         if (stack.contains(DataComponentTypes.FOOD) && (Boolean)noSlowModule.foodSetting.getValue()
            || stack.contains(DataComponentTypes.WEAPON) && (Boolean)noSlowModule.swordSetting.getValue()) {
            return 1.0F;
         }
      }

      return value2;
   }

   public static boolean canCancelItemSlowdown(ClientPlayerEntity clientPlayerEntity, boolean flag) {
      NoSlowModule noSlowModule = lalahack.LaLaHack.moduleManager == null ? null : (NoSlowModule)lalahack.LaLaHack.moduleManager.getModule(NoSlowModule.class);
      if (noSlowModule != null && noSlowModule.isEnabled() && clientPlayerEntity.isUsingItem()) {
         ItemStack stack = clientPlayerEntity.getActiveItem();
         if (stack.contains(DataComponentTypes.FOOD) && (Boolean)noSlowModule.foodSetting.getValue()
            || stack.contains(DataComponentTypes.WEAPON) && (Boolean)noSlowModule.swordSetting.getValue()) {
            return false;
         }
      }

      return flag;
   }

   public static void postClientTickEvent(ClientPlayerEntity clientPlayerEntity) {
      RemotePredictionAccess.tickAllPredictions(clientPlayerEntity);
      Globals.eventBus.post(new ClientTickEvent());
   }

   public static void postClientTickPostEvent() {
      Globals.eventBus.post(new ClientTickPostEvent());
   }

   public static void onPreSendMovement(ClientPlayerEntity clientPlayerEntity) {
      Globals.eventBus.post(new SendMovementEvent(EventPhase.PRE));
      if (lalahack.LaLaHack.rotationManager != null) {
         lalahack.LaLaHack.rotationManager.applyRotationBeforeMove(clientPlayerEntity);
      }
   }

   public static void onPostSendMovement(ClientPlayerEntity clientPlayerEntity) {
      Globals.eventBus.post(new SendMovementEvent(EventPhase.POST));
      if (lalahack.LaLaHack.rotationManager != null) {
         lalahack.LaLaHack.rotationManager.restoreRotationAfterMove(clientPlayerEntity);
      }
   }

   public static Boolean overrideHasStatusEffect(Object object, RegistryEntry registryEntry) {
      if (!(object instanceof ClientPlayerEntity)) {
         return null;
      } else if (registryEntry.value() == StatusEffects.SLOW_FALLING.value() && NoEffectModule.isSlowFallingEnabled()) {
         return false;
      } else if (registryEntry.value() == StatusEffects.LEVITATION.value() && NoEffectModule.isLevitationEnabled()) {
         return false;
      } else {
         return registryEntry.value() == StatusEffects.SLOWNESS.value() && NoEffectModule.isSlownessEnabled() ? false : null;
      }
   }

   public static Integer overrideGlidingTicks(Object object) {
      return null;
   }

   public static EntityDimensions overrideDimensions(Object object) {
      return null;
   }

   public static int modifyJumpCooldown(Object object, int index) {
      if (!(object instanceof ClientPlayerEntity)) {
         return index;
      } else {
         JumpCooldownEvent jumpCooldownEvent = new JumpCooldownEvent(index);
         Globals.eventBus.post(jumpCooldownEvent);
         return jumpCooldownEvent.getCountValue();
      }
   }

   public static boolean shouldCancelJump(Object object) {
      if (object instanceof ClientPlayerEntity && ScaffoldModule.isTowerActive()) {
         return true;
      } else {
         if (object instanceof ClientPlayerEntity clientPlayerEntity && lalahack.LaLaHack.rotationManager != null) {
            lalahack.LaLaHack.rotationManager.applyRotationBeforeMoveFix(clientPlayerEntity);
         }

         return false;
      }
   }

   public static void onJumpFinished(Object object) {
      if (object instanceof ClientPlayerEntity clientPlayerEntity2 && lalahack.LaLaHack.rotationManager != null) {
         lalahack.LaLaHack.rotationManager.restoreRotationAfterMoveFix(clientPlayerEntity2);
      }
   }
}
