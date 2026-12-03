package lalahack.mod.modules.player;

import bichi.event.system.Subscribe;
import net.minecraft.entity.Entity;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.TridentItem;
import net.minecraft.util.math.Vec3d;
import net.minecraft.network.packet.s2c.play.ExplosionS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerPositionLookS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityVelocityUpdateS2CPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket.InteractType;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.PositionAndOnGround;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.item.MaceItem;
import lalahack.api.events.lifecycle.ClientTickEvent;
import lalahack.api.events.world.PacketInboundEvent;
import lalahack.api.events.world.PacketSendEvent;
import lalahack.mod.modules.combat.KeyPearlModule;
import lalahack.mod.modules.combat.KillAuraModule;
import lalahack.mod.modules.support.Module;
import lalahack.mod.settings.enums.ui.Category;
import lalahack.util.misc.security.FeatureAccessGate;
import lalahack.util.misc.support.BypassMode;
import lalahack.util.network.OnGroundPacketAccessor;
import lalahack.util.types.settings.Setting;
public class CriticalsModule extends Module {
   public static CriticalsModule INSTANCE;
   public final Setting<BypassMode> modeSetting = this.addEnum("Mode", BypassMode.OldNCP);
   public final Setting<Boolean> onlyGroundSetting = this.addBoolean("OnlyGround", true);
   public final Setting<Boolean> onlyAuraActiveSetting = this.addBoolean("OnlyAuraActive", false);
   public final Setting<Boolean> movePauseSetting = this.addBoolean("MovePause", false);
   public final Setting<Boolean> setNoGroundSetting = this.addBoolean("SetNoGround", false);
   public final Setting<Boolean> autoJumpSetting = this.addBoolean("AutoJump", false);
   public final Setting<Boolean> miniSetting = this.addBoolean("Mini", true);
   public final Setting<Double> motionYSetting = this.addNumber("MotionY", 0.05, 0.0, 1.0, 0.001);
   public final Setting<Boolean> airStuckSetting = this.addBoolean("AirStuck", false);
   public final Setting<Double> stuckTicksSetting = this.addNumber("StuckTicks", 10.0, 1.0, 20.0, 1.0);
   public final Setting<Boolean> autoDisableSetting = this.addBoolean("AutoDisable", true);
   public final Setting<Boolean> crawlingDisableSetting = this.addBoolean("CrawlingDisable", true);
   public final Setting<Boolean> autoModeSetting = this.addBoolean("AutoMode", false);
   private boolean flagValue;
   private boolean holdingWeapon;
   private boolean airStuckActive;
   private int countValue;

   public CriticalsModule() {
      super("Criticals", "Forces critical hits using packet or ground modes.", Category.PLAYER);
      INSTANCE = this;
      this.onlyGroundSetting.setVisibility(this::onlyGroundVisibility);
      this.setNoGroundSetting.setVisibility(this::setNoGroundVisibility);
      this.autoJumpSetting.setVisibility(this::autoJumpVisibility);
      this.miniSetting.setVisibility(this::miniJumpVisibility);
      this.motionYSetting.setVisibility(this::motionYVisibility);
      this.airStuckSetting.setVisibility(this::airStuckVisibility);
      this.stuckTicksSetting.setVisibility(this::stuckTicksVisibility);
      this.autoDisableSetting.setVisibility(this::autoDisableVisibility);
      this.crawlingDisableSetting.setVisibility(this::crawlingDisableVisibility);
      this.miniSetting.setParent(this.autoJumpSetting);
      this.motionYSetting.setParent(this.autoJumpSetting);
      this.stuckTicksSetting.setParent(this.airStuckSetting);
   }

   @Override
   public String getDisplayInfo() {
      return this.autoModeSetting.getValue()
         ? ((BypassMode)this.modeSetting.getValue()).name() + (this.isHoldingWeapon() ? " [Active]" : " [Idle]")
         : ((BypassMode)this.modeSetting.getValue()).name();
   }

   @Override
   public void onEnable() {
      if (!FeatureAccessGate.isFeatureAllowed("criticals")) {
         this.syncState();
      } else {
         this.airStuckActive = false;
         this.countValue = 0;
         this.holdingWeapon = this.isHoldingWeapon();
         this.flagValue = true;
         if (!isNotInGame()) {
            if (this.modeSetting.getValue() == BypassMode.Ground && this.shouldAutoDisable()) {
               if ((Boolean)this.autoDisableSetting.getValue()) {
                  this.syncState();
               }
            } else {
               if (this.modeSetting.getValue() == BypassMode.Ground && (Boolean)this.autoJumpSetting.getValue() && mc.player.isOnGround()) {
                  this.performJump();
               }
            }
         }
      }
   }

   @Override
   public void onDisable() {
      this.airStuckActive = false;
      this.countValue = 0;
      this.flagValue = false;
   }

   @Subscribe
   private void onPacketReceive(PacketInboundEvent event) {
      if (!isNotInGame()) {
         if (event.getPacket() instanceof PlayerPositionLookS2CPacket) {
            this.airStuckActive = false;
            this.countValue = 0;
         }

         if (this.modeSetting.getValue() == BypassMode.Ground && (Boolean)this.airStuckSetting.getValue() && this.airStuckActive) {
            if (event.getPacket() instanceof EntityVelocityUpdateS2CPacket entityVelocityUpdateS2CPacket && entityVelocityUpdateS2CPacket.getEntityId() == mc.player.getId()) {
               event.cancel();
               return;
            }

            if (event.getPacket() instanceof ExplosionS2CPacket) {
               event.cancel();
            }
         }
      }
   }

   @Subscribe
   private void onPacketSend(PacketSendEvent event) {
      if (!isNotInGame() && !KeyPearlModule.isFlagValue() && !this.isCritBlockedByMace()) {
         if (!(Boolean)this.autoModeSetting.getValue() || this.isHoldingWeapon()) {
            if (this.modeSetting.getValue() == BypassMode.Ground) {
               if ((Boolean)this.setNoGroundSetting.getValue() && event.getPacket() instanceof PlayerMoveC2SPacket && event.getPacket() instanceof OnGroundPacketAccessor onGroundPacketAccessor) {
                  onGroundPacketAccessor.lalahack$setOnGround(false);
               }
            } else {
               if (event.getPacket() instanceof PlayerInteractEntityC2SPacket playerInteractEntityC2SPacket && this.isAttackPacket(playerInteractEntityC2SPacket)) {
                  Entity entity = mc.world.getEntityById(playerInteractEntityC2SPacket.entityId);
                  if (entity != null && !(entity instanceof EndCrystalEntity)) {
                     if ((Boolean)this.onlyGroundSetting.getValue() && !mc.player.isOnGround() && !mc.player.getAbilities().flying) {
                        return;
                     }

                     if (!mc.player.isInLava() && !mc.player.isTouchingWater()) {
                        this.sendCritPackets(entity);
                        return;
                     }

                     return;
                  }

                  return;
               }
            }
         }
      }
   }

   @Subscribe
   private void onClientTickCrit(ClientTickEvent event) {
      if (!isNotInGame()) {
         if ((Boolean)this.autoModeSetting.getValue()) {
            boolean flag = this.isHoldingWeapon();
            if (!flag) {
               this.holdingWeapon = false;
               return;
            }

            if (!this.holdingWeapon) {
               this.flagValue = true;
               this.holdingWeapon = true;
            }
         }

         if (this.modeSetting.getValue() == BypassMode.Ground && !this.isCritBlockedByMace()) {
            if (mc.player.isOnGround()) {
               this.airStuckActive = false;
               this.countValue = 0;
            }

            if (this.airStuckActive && (Boolean)this.airStuckSetting.getValue()) {
               this.countValue++;
               if (this.countValue > ((Double)this.stuckTicksSetting.getValue()).intValue()) {
                  this.airStuckActive = false;
               } else {
                  mc.player.setVelocity(Vec3d.ZERO);
               }
            }

            if (this.shouldAutoDisable()) {
               if ((Boolean)this.autoDisableSetting.getValue()) {
                  this.syncState();
               }
            } else {
               if (mc.player.isOnGround() && (Boolean)this.autoJumpSetting.getValue() && this.flagValue) {
                  this.performJump();
                  this.flagValue = false;
                  if ((Boolean)this.airStuckSetting.getValue()) {
                     this.airStuckActive = true;
                     this.countValue = 0;
                  }
               }
            }
         }
      }
   }

   private boolean isHoldingWeapon() {
      if (mc.player == null) {
         return false;
      } else {
         ItemStack stack = mc.player.getMainHandStack();
         return stack.isIn(ItemTags.SWORDS)
            || stack.isIn(ItemTags.AXES)
            || stack.getItem() instanceof MaceItem
            || stack.getItem() instanceof TridentItem;
      }
   }

   private boolean isCritBlockedByMace() {
      Module module = lalahack.LaLaHack.moduleManager == null ? null : lalahack.LaLaHack.moduleManager.getModuleByName("MaceSpoof");
      if (module != null && module.isEnabled()) {
         return true;
      } else {
         if ((Boolean)this.onlyAuraActiveSetting.getValue()) {
            KillAuraModule killAuraModule = lalahack.LaLaHack.moduleManager == null ? null : (KillAuraModule)lalahack.LaLaHack.moduleManager.getModule(KillAuraModule.class);
            if (killAuraModule == null || !killAuraModule.isEnabled()) {
               return true;
            }
         }

         return (Boolean)this.movePauseSetting.getValue() && this.hasMovementInput();
      }
   }

   private boolean shouldAutoDisable() {
      return (Boolean)this.crawlingDisableSetting.getValue() && mc.player.isCrawling() || this.hasMovementInput() && (Boolean)this.autoDisableSetting.getValue();
   }

   private boolean hasMovementInput() {
      return mc.player != null && (mc.player.sidewaysSpeed != 0.0F || mc.player.forwardSpeed != 0.0F);
   }

   private boolean isStandingStill() {
      if (mc.player == null) {
         return true;
      } else {
         Vec3d vec = mc.player.getVelocity();
         return vec.x == 0.0 && mc.player.isOnGround() && vec.z == 0.0;
      }
   }

   private void performJump() {
      if ((Boolean)this.miniSetting.getValue()) {
         Vec3d vec = mc.player.getVelocity();
         mc.player.setVelocity(vec.x, (Double)this.motionYSetting.getValue(), vec.z);
      } else {
         mc.player.jump();
      }
   }

   private void sendCritPackets(Entity param1) {
      switch (this.modeSetting.getValue().ordinal()) {
         case 0 -> this.sendCritSequence(param1, 2.71875E-7, 0.0);
         case 1 -> { mc.player.addCritParticles(param1); this.sendPositionPacket(0.062600301692775, false); this.sendPositionPacket(0.07260029960661, false); this.sendPositionPacket(0.0, false); this.sendPositionPacket(0.0, false); }
         case 2 -> this.sendCritSequence(param1, 0.0625, 0.0);
         case 3 -> { mc.player.addCritParticles(param1); this.sendPositionPacket(1.058293536E-5, false); this.sendPositionPacket(9.16580235E-6, false); this.sendPositionPacket(1.0371854E-7, false); }
         case 4 -> { mc.player.addCritParticles(param1); this.sendPositionPacket(0.0045, true); this.sendPositionPacket(1.52121E-4, false); this.sendPositionPacket(0.3, false); this.sendPositionPacket(0.025, false); }
         case 5 -> this.sendCritSequence(param1, 5.0E-4, 1.0E-4);
         case 7 -> { if (this.hasMovementInput() || !this.isStandingStill()) return; this.sendPositionPacket(0.0, true); this.sendPositionPacket(0.0625, false); this.sendPositionPacket(0.045, false); }
         default -> {}
      }
   }

   private void sendCritSequence(Entity entity, double value, double value2) {
      mc.player.addCritParticles(entity);
      this.sendPositionPacket(value, false);
      this.sendPositionPacket(value2, false);
   }

   private void sendPositionPacket(double value, boolean flag) {
      mc.player
         .networkHandler
         .sendPacket(
            new net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.PositionAndOnGround(
               mc.player.getX(),
               mc.player.getY() + value,
               mc.player.getZ(),
               flag,
               mc.player.horizontalCollision
            )
         );
   }

   private boolean isAttackPacket(PlayerInteractEntityC2SPacket playerInteractEntityC2SPacket) {
      return playerInteractEntityC2SPacket.type.getType() == net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket.InteractType.ATTACK;
   }

   private boolean crawlingDisableVisibility(Boolean value) {
      return this.modeSetting.getValue() == BypassMode.Ground;
   }

   private boolean autoDisableVisibility(Boolean value) {
      return this.modeSetting.getValue() == BypassMode.Ground;
   }

   private boolean stuckTicksVisibility(Double value) {
      return this.modeSetting.getValue() == BypassMode.Ground && (Boolean)this.airStuckSetting.getValue();
   }

   private boolean airStuckVisibility(Boolean value) {
      return this.modeSetting.getValue() == BypassMode.Ground;
   }

   private boolean motionYVisibility(Double value) {
      return this.modeSetting.getValue() == BypassMode.Ground && (Boolean)this.autoJumpSetting.getValue();
   }

   private boolean miniJumpVisibility(Boolean value) {
      return this.modeSetting.getValue() == BypassMode.Ground && (Boolean)this.autoJumpSetting.getValue();
   }

   private boolean autoJumpVisibility(Boolean value) {
      return this.modeSetting.getValue() == BypassMode.Ground;
   }

   private boolean setNoGroundVisibility(Boolean value) {
      return this.modeSetting.getValue() == BypassMode.Ground;
   }

   private boolean onlyGroundVisibility(Boolean value) {
      return this.modeSetting.getValue() != BypassMode.Ground;
   }
}
