package lalahack.mod.modules.combat;

import bichi.event.system.Subscribe;
import net.minecraft.util.Hand;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.AmbientEntity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.entity.mob.Angerable;
import lalahack.api.events.lifecycle.ClientTickEvent;
import lalahack.mod.modules.client.AntiCheatModule;
import lalahack.mod.modules.support.Module;
import lalahack.mod.settings.enums.combat.rotation.rotation_mode.RotateMode9;
import lalahack.mod.settings.enums.combat.rotation.swing.SwingMode15;
import lalahack.mod.settings.enums.combat.rotation.switching.general.SwitchMode5;
import lalahack.mod.settings.enums.combat.rotation.switching.rotation.RotateModeSwitchMap8;
import lalahack.mod.settings.enums.ui.Category;
import lalahack.util.domain.common.game_state.RotateMode;
import lalahack.util.domain.movement.AimRotation;
import lalahack.util.entity.inventory.EnchantmentUtil;
import lalahack.util.misc.security.FeatureAccessGate;
import lalahack.util.misc.support.SwingMode;
import lalahack.util.types.enums.SwitchMode;
import lalahack.util.types.helpers.StopwatchTimer;
import lalahack.util.types.settings.Setting;
public class KillAuraModule extends Module {
   private final Setting<Float> delaySetting = this.addNumber("Delay", 1.0F, 0.0F, 1.0F);
   private final Setting<Float> rangeSetting = this.addNumber("Range", 4.7F, 1.0F, 6.0F);
   private final Setting<Boolean> onlyWeaponSetting = this.addBoolean("OnlyWeapon", true);
   private final Setting<Boolean> movementSyncSetting = this.addBoolean("MovementSync", false);
   public final Setting<RotateMode9> rotateModeSetting = this.addEnum("RotateMode", RotateMode9.NONE);
   public final Setting<SwitchMode5> switchModeSetting = this.addEnum("SwitchMode", SwitchMode5.NONE);
   public final Setting<SwingMode15> swingModeSetting = this.addEnum("SwingMode", SwingMode15.NONE);
   public final Setting<Boolean> playersSetting = this.addBoolean("Players", true);
   public final Setting<Boolean> hostilesSetting = this.addBoolean("Hostiles", true);
   public final Setting<Boolean> animalsSetting = this.addBoolean("Animals", false);
   public final Setting<Boolean> neutralSetting = this.addBoolean("Neutral", false);
   public final Setting<Boolean> invisiblesSetting = this.addBoolean("Invisibles", true);
   private final StopwatchTimer stopwatch = new StopwatchTimer();

   public KillAuraModule() {
      super("KillAura", "Attacks nearby players and mobs with player priority.", Category.COMBAT);
   }

   @Override
   public void onEnable() {
      if (!FeatureAccessGate.isFeatureAllowed("killaura")) {
         this.syncState();
      }
   }

   @Override
   public void onDisable() {
      if (lalahack.LaLaHack.rotationManager != null) {
         lalahack.LaLaHack.rotationManager.cancel(this);
      }

      if (lalahack.LaLaHack.itemSwitchManager != null) {
         lalahack.LaLaHack.itemSwitchManager.processQueue();
      }
   }

   @Subscribe
   public void onClientTickEvent(ClientTickEvent event) {
      if (!isNotInGame()) {
         if (!(Boolean)this.onlyWeaponSetting.getValue() || this.isWeapon(mc.player.getMainHandStack())) {
            ItemStack stack = this.findBestWeapon();
            if (!stack.isEmpty()) {
               if (!this.isAttackOnCooldown(stack)) {
                  LivingEntity entity = this.findTarget();
                  if (entity != null) {
                     AimRotation aimRotation = AimRotation.fromVec(entity);
                     Runnable action = () -> this.attackWithItemSwitch(entity);
                     RotateMode9 rotateMode9 = this.getEffectiveRotateMode();
                     if (rotateMode9 == RotateMode9.NONE) {
                        action.run();
                     } else if (rotateMode9 == RotateMode9.C06) {
                        lalahack.LaLaHack.rotationManager.rotateOnTick(aimRotation, 600, action);
                     } else if ((Boolean)this.movementSyncSetting.getValue()) {
                        lalahack.LaLaHack.rotationManager.rotate(aimRotation, 600, action, rotateMode9.toRotateMode(), this, () -> this.isAimTargetValid(entity));
                     } else {
                        lalahack.LaLaHack.rotationManager.requestMotionRotationDelayed(aimRotation, 600, action);
                     }
                  }
               }
            }
         }
      }
   }

   private void attackTarget(Entity entity) {
      mc.interactionManager.attackEntity(mc.player, entity);
      this.swingForAttack(Hand.MAIN_HAND);
      this.stopwatch.reset();
   }

   private void swingForAttack(Hand hand) {
      if (mc.player == null) return;
      switch (this.swingModeSetting.getValue()) {
         case AUTO -> mc.player.swingHand(hand);
         case MAIN -> mc.player.swingHand(Hand.MAIN_HAND);
         case OFF -> mc.player.swingHand(Hand.OFF_HAND);
         case PACKET -> {
            if (mc.player.networkHandler != null) {
               mc.player.networkHandler.sendPacket(new net.minecraft.network.packet.c2s.play.HandSwingC2SPacket(hand));
            }
         }
         case NONE -> { }
      }
   }
   private boolean isAttackOnCooldown(ItemStack stack) {
      double value = this.calcAttackCooldown(stack);
      return !this.stopwatch.hasElapsed((long)(value * (double)((Float)this.delaySetting.getValue()).floatValue()));
   }

   private ItemStack findBestWeapon() {
      if ((Boolean)this.onlyWeaponSetting.getValue()) {
         ItemStack stack = mc.player.getMainHandStack();
         return this.isWeapon(stack) ? stack : ItemStack.EMPTY;
      } else {
         SwitchMode5 switchMode5 = (SwitchMode5)this.switchModeSetting.getValue();
         int index = switchMode5 == SwitchMode5.INVENTORY ? 36 : 9;
         ItemStack stack2 = ItemStack.EMPTY;
         double value = -1.0;
         ItemStack stack3 = mc.player.getMainHandStack();
         if (this.isWeapon(stack3)) {
            stack2 = stack3;
            value = this.calcWeaponDamage(stack3);
         }

         for (int i = 0; i < index; i++) {
            ItemStack stack4 = mc.player.getInventory().getStack(i);
            if (this.isWeapon(stack4)) {
               double value2 = this.calcWeaponDamage(stack4);
               if (value2 > value) {
                  value = value2;
                  stack2 = stack4;
               }
            }
         }

         return stack2;
      }
   }

   private boolean isWeapon(ItemStack stack) {
      if (stack != null && !stack.isEmpty()) {
         String text = stack.getItem().getTranslationKey().toLowerCase();
         return text.contains("sword")
            || text.contains("axe")
            || text.contains("spear")
            || text.contains("mace")
            || text.contains("trident")
            || stack.isIn(ItemTags.SWORDS)
            || stack.isIn(ItemTags.AXES);
      } else {
         return false;
      }
   }

   private double calcWeaponDamage(ItemStack stack) {
      if (stack != null && !stack.isEmpty()) {
         String text = stack.getItem().getTranslationKey().toLowerCase();
         double value = 1.0;
         if (text.contains("sword")) {
            if (text.contains("netherite")) {
               value = 8.0;
            } else if (text.contains("diamond")) {
               value = 7.0;
            } else if (text.contains("iron")) {
               value = 6.0;
            } else if (text.contains("stone")) {
               value = 5.0;
            } else {
               value = 4.0;
            }
         } else if (text.contains("axe")) {
            if (!text.contains("netherite") && !text.contains("diamond")) {
               value = 9.0;
            } else {
               value = 10.0;
            }
         } else if (text.contains("mace")) {
            value = 6.0;
         } else if (text.contains("trident")) {
            value = 9.0;
         }

         int index = EnchantmentUtil.getEnchantLevel(Enchantments.SHARPNESS, stack);
         if (index > 0) {
            value += 0.5 * (double)index + 0.5;
         }

         return value;
      } else {
         return 1.0;
      }
   }

   private double calcAttackCooldown(ItemStack stack) {
      if (stack != null && !stack.isEmpty()) {
         String text = stack.getItem().getTranslationKey().toLowerCase();
         double value = 4.0;
         if (text.contains("sword")) {
            value = 1.6;
         } else if (text.contains("axe")) {
            if (!text.contains("wooden") && !text.contains("stone")) {
               value = 1.0;
            } else {
               value = 0.8;
            }
         } else if (text.contains("mace")) {
            value = 0.6;
         } else if (text.contains("trident") || text.contains("spear")) {
            value = 1.1;
         } else if (text.contains("hoe")) {
            if (text.contains("netherite") || text.contains("diamond")) {
               value = 4.0;
            } else if (text.contains("iron")) {
               value = 3.0;
            } else if (text.contains("stone")) {
               value = 2.0;
            } else {
               value = 1.0;
            }
         }

         if (mc.player != null) {
            if (mc.player.hasStatusEffect(StatusEffects.HASTE)) {
               int index = mc.player.getStatusEffect(StatusEffects.HASTE).getAmplifier() + 1;
               value *= 1.0 + 0.1 * (double)index;
            }

            if (mc.player.hasStatusEffect(StatusEffects.MINING_FATIGUE)) {
               int index2 = mc.player.getStatusEffect(StatusEffects.MINING_FATIGUE).getAmplifier();
               value *= Math.pow(0.3, (double)(index2 + 1));
            }
         }

         return 1.0 / value * 1000.0;
      } else {
         return 250.0;
      }
   }

   private boolean hasWeaponInHotbar() {
      for (int i = 0; i < 9; i++) {
         if (this.isWeapon(mc.player.getInventory().getStack(i))) {
            return true;
         }
      }

      return false;
   }

   private LivingEntity findTarget() {
      LivingEntity entity = null;
      float value = (Float)this.rangeSetting.getValue();
      LivingEntity entity2 = null;
      float value2 = (Float)this.rangeSetting.getValue();
      float value3 = (Float)this.rangeSetting.getValue();

      for (LivingEntity entity3 : mc.world
         .getEntitiesByClass(LivingEntity.class, mc.player.getBoundingBox().expand((double)value3), Entity::isAlive)) {
         if (entity3 != mc.player && this.isValidTarget(entity3)) {
            float value4 = entity3.distanceTo(mc.player);
            if (!(value4 > value3)) {
               if (entity3 instanceof PlayerEntity) {
                  if (value4 < value) {
                     entity = entity3;
                  }
               } else if (value4 < value2) {
                  entity2 = entity3;
               }
            }
         }
      }

      return entity != null ? entity : entity2;
   }

   private boolean isValidTarget(LivingEntity entity) {
      if (entity != null && entity != mc.player && entity.isAlive()) {
         if (entity instanceof PlayerEntity player2 && (player2.isCreative() || player2.isSpectator())) {
            return false;
         }

         if (!(Boolean)this.invisiblesSetting.getValue() && entity.isInvisible()) {
            return false;
         } else {
            if (entity instanceof PlayerEntity player) {
               if (lalahack.LaLaHack.friendManager != null && lalahack.LaLaHack.friendManager.isFriend(player)) {
                  return false;
               }

               return (Boolean)this.playersSetting.getValue();
            }

            if (entity instanceof HostileEntity) {
               return (Boolean)this.hostilesSetting.getValue();
            } else if (entity instanceof AnimalEntity
               || entity instanceof AmbientEntity
               || entity.getType() == EntityType.SQUID
               || entity.getType() == EntityType.GLOW_SQUID) {
               return (Boolean)this.animalsSetting.getValue();
            } else {
               return entity instanceof Angerable ? (Boolean)this.neutralSetting.getValue() : false;
            }
         }
      } else {
         return false;
      }
   }

   private RotateMode9 getEffectiveRotateMode() {
      if (this.rotateModeSetting.getValue() != RotateMode9.DEFAULT) {
         return (RotateMode9)this.rotateModeSetting.getValue();
      } else {
         AntiCheatModule antiCheatModule = AntiCheatModule.getInstance();
         if (antiCheatModule == null) {
            return RotateMode9.NONE;
         } else {
            return switch (RotateModeSwitchMap8.intArray[((RotateMode)antiCheatModule.rotateModeSetting.getValue()).ordinal()]) {
               case 1 -> RotateMode9.SMOOTH;
               case 2 -> RotateMode9.ONTICK;
               case 3 -> RotateMode9.C06;
               case 4 -> RotateMode9.NONE;
               default -> throw new MatchException(null, null);
            };
         }
      }
   }

   private SwitchMode getEffectiveSwitchMode() {
      if (this.switchModeSetting.getValue() != SwitchMode5.DEFAULT) {
         return ((SwitchMode5)this.switchModeSetting.getValue()).toSwitchMode();
      } else {
         AntiCheatModule antiCheatModule = AntiCheatModule.getInstance();
         return antiCheatModule == null ? SwitchMode.NONE : (SwitchMode)antiCheatModule.switchModeSetting.getValue();
      }
   }

   private boolean isAimTargetValid(LivingEntity entity) {
      return this.isEnabled() && this.isValidTarget(entity);
   }

   private void attackWithItemSwitch(LivingEntity entity) {
      SwitchMode switchMode = this.getEffectiveSwitchMode();
      if (lalahack.LaLaHack.itemSwitchManager != null) {
         boolean flag = lalahack.LaLaHack.itemSwitchManager.canSwitch(this::isWeapon, switchMode);
         if (flag) {
            try {
               this.attackTarget(entity);
            } finally {
               lalahack.LaLaHack.itemSwitchManager.processQueue();
            }
         } else {
            this.attackTarget(entity);
         }
      } else {
         this.attackTarget(entity);
      }
   }
}
