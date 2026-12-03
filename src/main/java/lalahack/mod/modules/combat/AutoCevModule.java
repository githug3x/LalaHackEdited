package lalahack.mod.modules.combat;

import bichi.event.system.Subscribe;
import java.awt.Color;
import java.util.Comparator;
import java.util.Iterator;
import net.minecraft.util.Hand;
import net.minecraft.entity.Entity;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Direction.Type;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.block.BlockState;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import lalahack.api.events.lifecycle.ClientTickEvent;
import lalahack.api.events.lifecycle.EntityAddEvent;
import lalahack.api.events.render.Render3DEvent;
import lalahack.mod.modules.client.AntiCheatModule;
import lalahack.mod.modules.player.SpeedMineModule;
import lalahack.mod.modules.support.Module;
import lalahack.mod.settings.enums.combat.rotation.rotation_mode.RotateMode17;
import lalahack.mod.settings.enums.combat.rotation.switching.general.SwitchMode8;
import lalahack.mod.settings.enums.ui.Category;
import lalahack.util.domain.common.game_state.RotateMode;
import lalahack.util.domain.movement.AimRotation;
import lalahack.util.domain.world.BlockUtil;
import lalahack.util.entity.combat.AutoCevTarget;
import lalahack.util.entity.world.AutoCevMode;
import lalahack.util.render.effects.Render2DUtil;
import lalahack.util.types.enums.SwitchMode;
import lalahack.util.types.enums.SwitchResult;
import lalahack.util.types.helpers.StopwatchTimer;
import lalahack.util.types.settings.Setting;
public class AutoCevModule extends Module {
   public static AutoCevModule INSTANCE;
   public final Setting<Boolean> webPreBreakSetting = this.addBoolean("WebPreBreak", true);
   public final Setting<Boolean> rageModeSetting = this.addBoolean("RageMode", true);
   public final Setting<Long> breakDelaySetting = this.addNumber("BreakDelay", 0L, 0L, 500L, 5L);
   public final Setting<Long> explodeDelaySetting = this.addNumber("ExplodeDelay", 0L, 0L, 500L, 5L);
   public final Setting<Boolean> civSetting = this.addBoolean("Civ", true);
   public final Setting<Boolean> onlyHoleSetting = this.addBoolean("OnlyHole", false);
   public final Setting<Double> targetRangeSetting = this.addNumber("TargetRange", 5.0, 1.0, 7.0, 0.1);
   public final Setting<Boolean> helperSetting = this.addBoolean("Helper", true);
   public final Setting<RotateMode17> rotateModeSetting = this.addEnum("RotateMode", RotateMode17.NONE);
   public final Setting<SwitchMode8> switchModeSetting = this.addEnum("SwitchMode", SwitchMode8.INVENTORY);
   public final Setting<Boolean> renderSetting = this.addBoolean("Render", true);
   public final Setting<Color> boxColorSetting = this.addColor("BoxColor", 255, 0, 0, 70);
   public final Setting<Color> outlineColorSetting = this.addColor("OutlineColor", 255, 0, 0, 200);
   private final StopwatchTimer stopwatch = new StopwatchTimer();
   private final StopwatchTimer explodeTimer = new StopwatchTimer();
   private boolean flagValue;
   private BlockPos blockPos;
   private BlockPos pendingPlacementPos;

   public AutoCevModule() {
      super("AutoCev", "SpeedMine Synced Cev with Native InstantReady API.", Category.COMBAT);
      INSTANCE = this;
      this.breakDelaySetting.setVisibility(this::breakDelayVisible);
      this.explodeDelaySetting.setVisibility(this::explodeDelayVisible);
   }

   @Override
   public void onDisable() {
      this.flagValue = false;
      this.blockPos = null;
      this.pendingPlacementPos = null;
      this.stopwatch.reset();
      this.explodeTimer.reset();
      if (lalahack.LaLaHack.rotationManager != null) {
         lalahack.LaLaHack.rotationManager.cancel(this);
      }

      if (lalahack.LaLaHack.itemSwitchManager != null) {
         lalahack.LaLaHack.itemSwitchManager.revertOwned(this);
      }
   }

   @Subscribe
   public void onClientTickEvent(ClientTickEvent event) {
      if (!isNotInGame() && !this.flagValue) {
         SpeedMineModule speedMineModule = SpeedMineModule.INSTANCE;
         if (speedMineModule != null && speedMineModule.isEnabled()) {
            PlayerEntity player = this.findTargetPlayer();
            if (player == null) {
               this.clearTargets();
            } else {
               BlockPos pos = player.getBlockPos();
               BlockPos pos2 = pos.up();
               BlockPos pos3 = this.pickBlastResistantPos(pos, pos2);
               if (pos3 != null) {
                  this.blockPos = pos3;
                  this.pendingPlacementPos = pos3;
                  if (!pos3.equals(SpeedMineModule.getTargetBlockPos())) {
                     speedMineModule.damageBlock(pos3);
                  }
               } else {
                  AutoCevTarget autoCevTarget = this.buildCevTarget(pos);
                  if (autoCevTarget == null) {
                     this.clearTargets();
                  } else {
                     BlockPos pos4 = autoCevTarget.getBlockPos();
                     this.pendingPlacementPos = pos4;
                     this.blockPos = pos4;
                     BlockPos pos5 = pos4.up();
                     BlockState state = mc.world.getBlockState(pos4);
                     EndCrystalEntity crystal = this.findCrystalAt(pos5);
                     boolean flag = SpeedMineModule.isTargetPos(pos4);
                     if (state.isAir()) {
                        if (crystal != null) {
                           if ((Boolean)this.rageModeSetting.getValue() || this.explodeTimer.hasElapsed((Long)this.explodeDelaySetting.getValue())) {
                              this.breakCrystalWithRotation(crystal);
                              this.explodeTimer.reset();
                              this.stopwatch.reset();
                           }
                        } else {
                           if (flag) {
                              this.placeSupportBlock(pos4, false);
                           } else {
                              boolean flag2 = (Boolean)this.webPreBreakSetting.getValue() && this.hasItemInInventory(Items.COBWEB) && this.hasSwordEquipped();
                              if (flag2) {
                                 this.placeSupportBlock(pos4, true);
                                 speedMineModule.damageBlock(pos4);
                              } else {
                                 this.placeSupportBlock(pos4, false);
                                 speedMineModule.damageBlock(pos4);
                              }
                           }
                        }
                     } else if (state.isOf(Blocks.COBWEB)) {
                        if (!pos4.equals(SpeedMineModule.getTargetBlockPos())) {
                           speedMineModule.damageBlock(pos4);
                        }

                        if (flag || SpeedMineModule.ratio >= 0.8) {
                           speedMineModule.tickRetarget();
                        }
                     } else {
                        if (state.isOf(Blocks.OBSIDIAN)) {
                           if (!pos4.equals(SpeedMineModule.getTargetBlockPos())) {
                              speedMineModule.damageBlock(pos4);
                              return;
                           }

                           if (flag) {
                              if ((Boolean)this.rageModeSetting.getValue()) {
                                 if (crystal == null && this.isCrystalPlacementFree(pos5)) {
                                    this.placeCevBlock(pos4);
                                    crystal = this.findCrystalAt(pos5);
                                 }

                                 speedMineModule.tickRetarget();
                                 if (crystal != null) {
                                    this.breakCrystalWithRotation(crystal);
                                 }

                                 return;
                              }

                              if (crystal == null) {
                                 if (this.isCrystalPlacementFree(pos5)) {
                                    this.placeCevBlock(pos4);
                                    this.stopwatch.reset();
                                 }

                                 return;
                              }

                              if (this.stopwatch.hasElapsed((Long)this.breakDelaySetting.getValue())) {
                                 speedMineModule.tickRetarget();
                                 this.explodeTimer.reset();
                              }
                           } else {
                              this.stopwatch.reset();
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   @Subscribe
   public void onEntityAddEvent(EntityAddEvent entityAddEvent) {
      if (!isNotInGame() && entityAddEvent.getEntity2() instanceof EndCrystalEntity crystal) {
         if (this.pendingPlacementPos != null) {
            BlockPos pos = this.pendingPlacementPos.up();
            if ((crystal.getBlockPos().equals(pos) || crystal.getBoundingBox().intersects(new Box(pos)))
               && (Boolean)this.rageModeSetting.getValue()
               && mc.world.getBlockState(this.pendingPlacementPos).isAir()) {
               this.breakCrystalWithRotation(crystal);
            }
         }
      }
   }

   private boolean isCrystalPlacementFree(BlockPos pos) {
      BlockState state = mc.world.getBlockState(pos);
      if (!state.isAir() && !state.isOf(Blocks.FIRE)) {
         return false;
      } else {
         Box box = new Box(pos);

         for (Entity entity : mc.world.getEntitiesByClass(Entity.class, box, Entity::isAlive)) {
            if (!(entity instanceof EndCrystalEntity)) {
               return false;
            }
         }

         return true;
      }
   }

   private AutoCevTarget buildCevTarget(BlockPos pos) {
      BlockPos pos2 = pos.up(2);
      BlockPos pos3 = pos.up(3);
      boolean flag = !mc.world.getBlockState(pos2).isOf(Blocks.BEDROCK)
         && !mc.world.getBlockState(pos3).isOf(Blocks.BEDROCK)
         && this.isCevableBlock(pos3);
      if (flag) {
         return !mc.world.getBlockState(pos3).isReplaceable()
            ? new AutoCevTarget(pos3, AutoCevMode.CEV_CLEAR)
            : new AutoCevTarget(pos2, AutoCevMode.CEV);
      } else if (!(Boolean)this.civSetting.getValue()) {
         return null;
      } else {
         for (Direction dir : net.minecraft.util.math.Direction.Type.HORIZONTAL) {
            BlockPos pos4 = pos.offset(dir);
            BlockPos pos5 = pos4.up();
            BlockPos pos6 = pos5.up();
            if (!mc.world.getBlockState(pos5).isOf(Blocks.BEDROCK)
               && !mc.world.getBlockState(pos6).isOf(Blocks.BEDROCK)
               && this.isCevableBlock(pos6)) {
               if (!mc.world.getBlockState(pos6).isReplaceable()) {
                  return new AutoCevTarget(pos6, AutoCevMode.CIV_CLEAR);
               }

               return new AutoCevTarget(pos5, AutoCevMode.CIV);
            }
         }

         return null;
      }
   }

   private boolean isCevableBlock(BlockPos pos) {
      BlockState state = mc.world.getBlockState(pos);
      return state.isReplaceable() || !state.isOf(Blocks.BEDROCK) && !SpeedMineModule.isUnbreakable(pos);
   }

   private void clearTargets() {
      this.blockPos = null;
      this.pendingPlacementPos = null;
   }

   public boolean isCurrentCeilingPos(BlockPos pos) {
      return this.pendingPlacementPos != null && this.pendingPlacementPos.equals(pos);
   }

   private BlockPos pickBlastResistantPos(BlockPos pos, BlockPos pos2) {
      if (this.isBlastResistant(pos)) {
         return pos;
      } else {
         return this.isBlastResistant(pos2) ? pos2 : null;
      }
   }

   private boolean isBlastResistant(BlockPos pos) {
      BlockState state = mc.world.getBlockState(pos);
      return !state.isAir() && !state.isReplaceable() ? state.getBlock().getBlastResistance() >= 600.0F : false;
   }

   private void placeSupportBlock(BlockPos pos, boolean flag) {
      Direction dir = BlockUtil.findDirection(pos, (Double)this.targetRangeSetting.getValue());
      if (dir == null && (Boolean)this.helperSetting.getValue()) {
         for (Direction dir3 : net.minecraft.util.math.Direction.Type.HORIZONTAL) {
            BlockPos pos2 = pos.offset(dir3);
            Direction dir2 = BlockUtil.findDirection(pos2, (Double)this.targetRangeSetting.getValue());
            if (dir2 != null && mc.world.getBlockState(pos2).isReplaceable()) {
               this.placeHoldingItem(pos2, dir2, false);
               return;
            }
         }
      }

      if (dir != null) {
         this.placeHoldingItem(pos, dir, flag);
      }
   }

   private void placeHoldingItem(BlockPos pos, Direction dir, boolean flag) {
      if (lalahack.LaLaHack.itemSwitchManager != null) {
         SwitchMode switchMode = this.resolveSwitchMode();
         Item item = flag ? Items.COBWEB : Items.OBSIDIAN;
         SwitchResult switchResult = lalahack.LaLaHack.itemSwitchManager.switchItem(stack -> isStackOfItem(item, stack), switchMode, this);
         if (switchResult.isSuccess()) {
            Runnable action = () -> placeBlockAt(pos, dir);
            Vec3d vec = BlockUtil.getPlacementVec(pos, dir);
            this.runWithRotation(vec, action);
            lalahack.LaLaHack.itemSwitchManager.revertSwitch(switchResult);
         }
      }
   }

   private void placeCevBlock(BlockPos pos) {
      Direction dir = BlockUtil.findDirection(pos, (Double)this.targetRangeSetting.getValue());
      if (dir != null && lalahack.LaLaHack.itemSwitchManager != null) {
         BlockHitResult hit = new BlockHitResult(
            new Vec3d((double)pos.getX() + 0.5, (double)pos.getY() + 1.0, (double)pos.getZ() + 0.5),
            Direction.UP,
            pos,
            false
         );
         Hand hand = mc.player.getOffHandStack().isOf(Items.END_CRYSTAL) ? Hand.OFF_HAND : Hand.MAIN_HAND;
         SwitchResult switchResult = null;
         if (hand == Hand.MAIN_HAND) {
            switchResult = lalahack.LaLaHack.itemSwitchManager.switchItem(AutoCevModule::isEndCrystalItem, this.resolveSwitchMode(), this);
            if (!switchResult.isSuccess()) {
               return;
            }
         }

         try {
            Runnable action = () -> interactPlaceCrystal(hand, hit);
            this.runWithRotation(hit.getPos(), action);
         } finally {
            if (switchResult != null) {
               lalahack.LaLaHack.itemSwitchManager.revertSwitch(switchResult);
            }
         }
      }
   }

   private void breakCrystalWithRotation(EndCrystalEntity crystal) {
      if (crystal != null && crystal.isAlive()) {
         Runnable action = () -> attackCrystal(crystal);
         this.runWithRotation(crystal.getBoundingBox().getCenter(), action);
      }
   }

   private void runWithRotation(Vec3d vec, Runnable action) {
      if (action != null) {
         RotateMode rotateMode = this.resolveRotateMode();
         if (vec == null || rotateMode == RotateMode.NONE || lalahack.LaLaHack.rotationManager == null) {
            action.run();
         } else if (rotateMode == RotateMode.C06) {
            lalahack.LaLaHack.rotationManager.rotateOnTick(AimRotation.fromVec(vec), 850, action);
         } else {
            this.flagValue = true;
            lalahack.LaLaHack.rotationManager.rotate(AimRotation.fromVec(vec), 850, () -> this.runActionAndReset(action), rotateMode, this, this::isEnabled);
         }
      }
   }

   private boolean hasItemInInventory(Item item) {
      if (mc.player == null) {
         return false;
      } else {
         for (int i = 0; i < 36; i++) {
            if (mc.player.getInventory().getStack(i).isOf(item)) {
               return true;
            }
         }

         return false;
      }
   }

   private boolean hasSwordEquipped() {
      if (mc.player == null) {
         return false;
      } else if (mc.player.getOffHandStack().isIn(ItemTags.SWORDS)) {
         return true;
      } else {
         for (int i = 0; i < 36; i++) {
            ItemStack stack = mc.player.getInventory().getStack(i);
            if (!stack.isEmpty() && stack.isIn(ItemTags.SWORDS)) {
               return true;
            }
         }

         return false;
      }
   }

   private EndCrystalEntity findCrystalAt(BlockPos pos) {
      Box box = new Box(pos);
      Iterator iterator = mc.world.getEntitiesByClass(EndCrystalEntity.class, box, Entity::isAlive).iterator();
      if (iterator.hasNext()) {
         Entity entity = (Entity)iterator.next();
         return (EndCrystalEntity)entity;
      } else {
         return null;
      }
   }

   private PlayerEntity findTargetPlayer() {
      return mc.world
         .getPlayers()
         .stream()
         .filter(AutoCevModule::isOtherPlayer)
         .filter(this::isWithinRange)
         .filter(AutoCevModule::isNotFriend)
         .filter(this::isInHole)
         .min(Comparator.comparingDouble(AutoCevModule::squaredDistance))
         .orElse(null);
   }

   private boolean isBedrockHole(BlockPos pos) {
      if (mc.world == null) {
         return false;
      } else if (!mc.world.getBlockState(pos.down()).isOf(Blocks.BEDROCK)) {
         return false;
      } else {
         for (Direction dir : net.minecraft.util.math.Direction.Type.HORIZONTAL) {
            if (!mc.world.getBlockState(pos.offset(dir)).isOf(Blocks.BEDROCK)) {
               return false;
            }
         }

         return true;
      }
   }

   private RotateMode resolveRotateMode() {
      RotateMode17 rotateMode17 = (RotateMode17)this.rotateModeSetting.getValue();
      if (rotateMode17 != RotateMode17.DEFAULT) {
         return rotateMode17.toRotateMode();
      } else {
         AntiCheatModule antiCheatModule = AntiCheatModule.getInstance();
         return antiCheatModule == null ? RotateMode.NONE : (RotateMode)antiCheatModule.rotateModeSetting.getValue();
      }
   }

   private SwitchMode resolveSwitchMode() {
      SwitchMode8 switchMode8 = (SwitchMode8)this.switchModeSetting.getValue();
      if (switchMode8 != SwitchMode8.DEFAULT) {
         return switchMode8.toSwitchMode();
      } else {
         AntiCheatModule antiCheatModule = AntiCheatModule.getInstance();
         return antiCheatModule == null ? SwitchMode.NONE : (SwitchMode)antiCheatModule.switchModeSetting.getValue();
      }
   }

   @Subscribe
   @Override
   public void onRender3D(Render3DEvent event) {
      if ((Boolean)this.renderSetting.getValue() && this.blockPos != null) {
         Box box = new Box(this.blockPos);
         if (((Color)this.boxColorSetting.getValue()).getAlpha() > 0) {
            Render2DUtil.drawBoxOutline(event.getMatrices(), box, (Color)this.boxColorSetting.getValue());
         }

         if (((Color)this.outlineColorSetting.getValue()).getAlpha() > 0) {
            Render2DUtil.drawBoxOutlineWithWidth(event.getMatrices(), box, (Color)this.outlineColorSetting.getValue(), 1.5F);
         }
      }
   }

   private static double squaredDistance(AbstractClientPlayerEntity abstractClientPlayerEntity) {
      return mc.player.squaredDistanceTo(abstractClientPlayerEntity);
   }

   private boolean isInHole(AbstractClientPlayerEntity abstractClientPlayerEntity) {
      return !(Boolean)this.onlyHoleSetting.getValue() || this.isBedrockHole(abstractClientPlayerEntity.getBlockPos());
   }

   private static boolean isNotFriend(AbstractClientPlayerEntity abstractClientPlayerEntity) {
      return lalahack.LaLaHack.friendManager == null || !lalahack.LaLaHack.friendManager.isFriend(abstractClientPlayerEntity);
   }

   private boolean isWithinRange(AbstractClientPlayerEntity abstractClientPlayerEntity) {
      return mc.player.squaredDistanceTo(abstractClientPlayerEntity) <= (Double)this.targetRangeSetting.getValue() * (Double)this.targetRangeSetting.getValue();
   }

   private static boolean isOtherPlayer(AbstractClientPlayerEntity abstractClientPlayerEntity) {
      return abstractClientPlayerEntity != mc.player && abstractClientPlayerEntity.isAlive() && !abstractClientPlayerEntity.isSpectator() && !abstractClientPlayerEntity.isCreative();
   }

   private void runActionAndReset(Runnable action) {
      try {
         action.run();
      } finally {
         this.flagValue = false;
      }
   }

   private static void attackCrystal(EndCrystalEntity crystal) {
      mc.player.networkHandler.sendPacket(PlayerInteractEntityC2SPacket.attack(crystal, mc.player.isSneaking()));
      mc.player.swingHand(Hand.MAIN_HAND);
   }

   private static void interactPlaceCrystal(Hand hand, BlockHitResult hit) {
      mc.interactionManager.interactBlock(mc.player, hand, hit);
      mc.player.swingHand(hand);
   }

   private static boolean isEndCrystalItem(ItemStack stack) {
      return stack.isOf(Items.END_CRYSTAL);
   }

   private static void placeBlockAt(BlockPos pos, Direction dir) {
      BlockUtil.tryPlaceBlock(pos, false, Hand.MAIN_HAND, true, dir);
   }

   private static boolean isStackOfItem(Item item, ItemStack stack) {
      return stack.isOf(item);
   }

   private boolean explodeDelayVisible(Long value) {
      return !(Boolean)this.rageModeSetting.getValue();
   }

   private boolean breakDelayVisible(Long value) {
      return !(Boolean)this.rageModeSetting.getValue();
   }
}
