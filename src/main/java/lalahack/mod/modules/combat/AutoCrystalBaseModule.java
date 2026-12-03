package lalahack.mod.modules.combat;

import bichi.event.system.Subscribe;
import java.awt.Color;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.util.Hand;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.block.BlockState;
import lalahack.api.events.lifecycle.ClientTickEvent;
import lalahack.api.events.render.Render3DEvent;
import lalahack.mod.modules.client.AntiCheatModule;
import lalahack.mod.modules.player.SwitchEatModule;
import lalahack.mod.modules.support.Module;
import lalahack.mod.settings.enums.combat.rotation.rotation_mode.RotateMode12;
import lalahack.mod.settings.enums.combat.rotation.swing.SwingMode13;
import lalahack.mod.settings.enums.combat.rotation.switching.general.SwitchMode16;
import lalahack.mod.settings.enums.ui.Category;
import lalahack.util.domain.common.game_state.RotateMode;
import lalahack.util.domain.movement.AimRotation;
import lalahack.util.domain.world.BlockUtil;
import lalahack.util.entity.player.EntityInventorySnapshot;
import lalahack.util.render.effects.Render2DUtil;
import lalahack.util.types.enums.SwitchMode;
import lalahack.util.types.enums.SwitchResult;
import lalahack.util.types.helpers.StopwatchTimer;
import lalahack.util.types.settings.Setting;
public class AutoCrystalBaseModule extends Module {
   public final Setting<Long> placeDelaySetting = this.addNumber("PlaceDelay", 100L, 0L, 1000L, 10L);
   public final Setting<Double> placeRangeSetting = this.addNumber("PlaceRange", 5.0, 1.0, 6.0, 0.1);
   public final Setting<Double> targetRangeSetting = this.addNumber("TargetRange", 12.0, 5.0, 15.0, 0.5);
   public final Setting<Double> minDamageSetting = this.addNumber("MinDamage", 8.0, 1.0, 36.0, 0.5);
   public final Setting<Double> maxSelfDamageSetting = this.addNumber("MaxSelfDamage", 36.0, 1.0, 36.0, 0.5);
   public final Setting<Boolean> eatPauseSetting = this.addBoolean("EatPause", true);
   public final Setting<Boolean> supportSetting = this.addBoolean("Support", true);
   public final Setting<RotateMode12> rotateModeSetting = this.addEnum("RotateMode", RotateMode12.NONE);
   public final Setting<SwitchMode16> switchModeSetting = this.addEnum("SwitchMode", SwitchMode16.INVENTORY);
   public final Setting<SwingMode13> swingSetting = this.addEnum("Swing", SwingMode13.PACKET);
   public final Setting<Boolean> renderSetting = this.addBoolean("Render", true);
   public final Setting<Color> boxColorSetting = this.addColor("BoxColor", 99, 201, 219, 45);
   public final Setting<Color> outlineColorSetting = this.addColor("OutlineColor", 98, 207, 216, 21);
   private final StopwatchTimer stopwatch = new StopwatchTimer();
   private final StopwatchTimer placeDelayStopwatch = new StopwatchTimer();
   private BlockPos blockPos = null;
   private boolean flagValue;
   private final Map<BlockPos, Long> mapValue = new ConcurrentHashMap<>();

   public AutoCrystalBaseModule() {
      super("AutoCrystalBase", "\u667a\u80fd\u9ed1\u66dc\u77f3\u5e95\u5ea7\u94fa\u8bbe\u6a21\u5757\uff08\u9632\u4e71\u94fa\u7248\uff09", Category.COMBAT);
   }

   @Override
   public void onDisable() {
      this.blockPos = null;
      this.flagValue = false;
      this.mapValue.clear();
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
         if (!(Boolean)this.eatPauseSetting.getValue() || !mc.player.isUsingItem() && !SwitchEatModule.isFakeEating()) {
            long time = Math.max(50L, (Long)this.placeDelaySetting.getValue());
            if (this.placeDelayStopwatch.hasElapsed(time)) {
               this.placeDelayStopwatch.reset();
               long now = System.currentTimeMillis();
               this.mapValue.entrySet().removeIf(entry -> isDamageCacheExpired(now, entry));
               PlayerEntity player = this.findTarget();
               if (player == null) {
                  this.blockPos = null;
               } else if (this.shouldPlaceOnPlayer(player)) {
                  this.blockPos = null;
               } else {
                  BlockPos pos = null;
                  float amount = 0.0F;
                  BlockPos pos2 = BlockPos.ofFloored(mc.player.getEyePos());
                  int index = (int)Math.ceil((Double)this.placeRangeSetting.getValue());
                  double value = (Double)this.placeRangeSetting.getValue() * (Double)this.placeRangeSetting.getValue();
                  double value2 = 36.0;

                  for (int i = -index; i <= index; i++) {
                     for (int j = -index; j <= index; j++) {
                        for (int k = -index; k <= index; k++) {
                           BlockPos pos3 = pos2.add(i, j, k);
                           double value3 = mc.player
                              .getEyePos()
                              .squaredDistanceTo((double)pos3.getX() + 0.5, (double)pos3.getY() + 0.5, (double)pos3.getZ() + 0.5);
                           if (!(value3 > value)) {
                              double value4 = player.squaredDistanceTo(
                                 (double)pos3.getX() + 0.5, (double)pos3.getY() + 1.0, (double)pos3.getZ() + 0.5
                              );
                              if (!(value4 > value2)
                                 && !this.isSolidSupport(pos3)
                                 && !this.mapValue.containsKey(pos3)
                                 && this.isReplaceableAt(pos3)
                                 && this.isReplaceableAt(pos3.up())
                                 && this.isReplaceableAt(pos3.up(2))
                                 && this.isObstructed(pos3)
                                 && this.isObstructed(pos3.up())) {
                                 Direction dir = BlockUtil.findDirection(pos3, (Double)this.placeRangeSetting.getValue());
                                 if (dir != null) {
                                    Vec3d vec = new Vec3d(
                                       (double)pos3.getX() + 0.5, (double)pos3.getY() + 1.01, (double)pos3.getZ() + 0.5
                                    );
                                    float value5 = EntityInventorySnapshot.calcExplosionDamage(
                                       mc.world, mc.player, mc.player.getBoundingBox(), vec, pos3, false
                                    );
                                    if (!((double)value5 > (Double)this.maxSelfDamageSetting.getValue())) {
                                       float value6 = EntityInventorySnapshot.calcExplosionDamageAt(mc.world, player, player.getBoundingBox(), vec, pos3, false);
                                       if (!((double)value6 < (Double)this.minDamageSetting.getValue()) && value6 > amount) {
                                          pos = pos3.toImmutable();
                                       }
                                    }
                                 }
                              }
                           }
                        }
                     }
                  }

                  if (pos != null) {
                     this.placeSupportBlock(pos);
                  } else {
                     this.blockPos = null;
                  }
               }
            }
         } else {
            this.blockPos = null;
         }
      }
   }

   private boolean shouldPlaceOnPlayer(PlayerEntity player) {
      Box box = player.getBoundingBox().expand(6.0);

      for (EndCrystalEntity crystal : mc.world.getEntitiesByClass(EndCrystalEntity.class, box, Entity::isAlive)) {
         float value = EntityInventorySnapshot.calcExplosionDamageAt(mc.world, player, player.getBoundingBox(), crystal.getEntityPos(), null, false);
         if ((double)value >= (Double)this.minDamageSetting.getValue()) {
            return true;
         }
      }

      BlockPos pos = BlockPos.ofFloored(mc.player.getEyePos());
      int index = (int)Math.ceil((Double)this.placeRangeSetting.getValue());
      double value2 = (Double)this.placeRangeSetting.getValue() * (Double)this.placeRangeSetting.getValue();
      double value3 = 36.0;

      for (int i = -index; i <= index; i++) {
         for (int j = -index; j <= index; j++) {
            for (int k = -index; k <= index; k++) {
               BlockPos pos2 = pos.add(i, j, k);
               if (!(
                  mc.player
                        .getEyePos()
                        .squaredDistanceTo((double)pos2.getX() + 0.5, (double)pos2.getY() + 0.5, (double)pos2.getZ() + 0.5)
                     > value2
               )) {
                  double value4 = player.squaredDistanceTo((double)pos2.getX() + 0.5, (double)pos2.getY() + 1.0, (double)pos2.getZ() + 0.5);
                  if (!(value4 > value3) && (this.isSolidSupport(pos2) || this.mapValue.containsKey(pos2))) {
                     BlockPos pos3 = pos2.up();
                     BlockPos pos4 = pos2.up(2);
                     if (this.isReplaceableAt(pos3) && this.isReplaceableAt(pos4) && this.isObstructed(pos3) && this.isObstructed(pos4)) {
                        Vec3d vec = new Vec3d(
                           (double)pos2.getX() + 0.5, (double)pos2.getY() + 1.01, (double)pos2.getZ() + 0.5
                        );
                        float value5 = EntityInventorySnapshot.calcExplosionDamageAt(mc.world, player, player.getBoundingBox(), vec, null, false);
                        if ((double)value5 >= (Double)this.minDamageSetting.getValue()) {
                           return true;
                        }
                     }
                  }
               }
            }
         }
      }

      return false;
   }

   private void placeSupportBlock(BlockPos pos) {
      Direction dir = BlockUtil.findDirection(pos, (Double)this.placeRangeSetting.getValue());
      BlockPos pos2 = pos.down();
      Direction dir2 = BlockUtil.findDirection(pos2, (Double)this.placeRangeSetting.getValue());
      if (dir == null
         && (Boolean)this.supportSetting.getValue()
         && dir2 != null
         && !this.isSolidSupport(pos2)
         && !this.mapValue.containsKey(pos2)
         && this.isReplaceableAt(pos2)
         && this.isObstructed(pos2)) {
         this.tryPlaceCrystal(pos2, dir2);
      } else {
         if (dir != null) {
            this.tryPlaceCrystal(pos, dir);
            this.blockPos = pos;
         } else {
            this.blockPos = null;
         }
      }
   }

   private void tryPlaceCrystal(BlockPos pos, Direction dir) {
      if (lalahack.LaLaHack.itemSwitchManager != null) {
         SwitchMode switchMode = this.getSwitchMode();
         SwitchResult switchResult = lalahack.LaLaHack.itemSwitchManager.switchItem(AutoCrystalBaseModule::isObsidian, switchMode, this);
         if (switchResult.isSuccess()) {
            Runnable action = () -> this.placeObsidianBase(pos, dir);
            Vec3d vec = BlockUtil.getPlacementVec(pos, dir);
            this.runWithRotation(vec, action);
            lalahack.LaLaHack.itemSwitchManager.revertSwitch(switchResult);
         }
      }
   }

   private void runWithRotation(Vec3d vec, Runnable action) {
      if (action != null) {
         RotateMode rotateMode = this.getRotateMode();
         if (vec == null || rotateMode == RotateMode.NONE || lalahack.LaLaHack.rotationManager == null) {
            action.run();
         } else if (rotateMode == RotateMode.C06) {
            lalahack.LaLaHack.rotationManager.rotateOnTick(AimRotation.fromVec(vec), 600, action);
         } else {
            this.flagValue = true;
            lalahack.LaLaHack.rotationManager.rotate(AimRotation.fromVec(vec), 600, () -> this.runActionAndClearFlag(action), rotateMode, this, this::isEnabled);
         }
      }
   }

   private boolean isSolidSupport(BlockPos pos) {
      BlockState state = mc.world.getBlockState(pos);
      return state.isOf(Blocks.OBSIDIAN) || state.isOf(Blocks.BEDROCK);
   }

   private RotateMode getRotateMode() {
      RotateMode12 rotateMode12 = (RotateMode12)this.rotateModeSetting.getValue();
      if (rotateMode12 != RotateMode12.DEFAULT) {
         return rotateMode12.toRotateMode();
      } else {
         AntiCheatModule antiCheatModule = AntiCheatModule.getInstance();
         return antiCheatModule == null ? RotateMode.NONE : (RotateMode)antiCheatModule.rotateModeSetting.getValue();
      }
   }

   private SwitchMode getSwitchMode() {
      SwitchMode16 switchMode16 = (SwitchMode16)this.switchModeSetting.getValue();
      if (switchMode16 != SwitchMode16.DEFAULT) {
         return switchMode16.toSwitchMode();
      } else {
         AntiCheatModule antiCheatModule = AntiCheatModule.getInstance();
         return antiCheatModule == null ? SwitchMode.NONE : (SwitchMode)antiCheatModule.switchModeSetting.getValue();
      }
   }

   private PlayerEntity findTarget() {
      PlayerEntity player = null;
      double value = 1.7976931348623157E308;
      double value2 = (Double)this.targetRangeSetting.getValue() * (Double)this.targetRangeSetting.getValue();

      for (PlayerEntity player2 : mc.world.getPlayers()) {
         if (player2 != mc.player
            && player2.isAlive()
            && !player2.isSpectator()
            && !player2.isCreative()
            && (lalahack.LaLaHack.friendManager == null || !lalahack.LaLaHack.friendManager.isFriend(player2))) {
            double value3 = mc.player.squaredDistanceTo(player2);
            if (value3 <= value2 && value3 < value) {
               value = value3;
               player = player2;
            }
         }
      }

      return player;
   }

   private boolean isReplaceableAt(BlockPos pos) {
      return mc.world.getBlockState(pos).isReplaceable();
   }

   private boolean isObstructed(BlockPos pos) {
      Box box = new Box(pos).contract(0.01);

      for (Entity entity : mc.world.getEntitiesByClass(Entity.class, box, Entity::isAlive)) {
         if (!(entity instanceof ItemEntity) && !(entity instanceof ExperienceOrbEntity)) {
            return false;
         }
      }

      return true;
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

   private void swingHand(Hand param1) {
      if (mc.player == null) return;
      switch (this.swingSetting.getValue().ordinal()) {
         case 0 -> mc.player.swingHand(param1);
         case 1 -> mc.player.swingHand(Hand.MAIN_HAND);
         case 2 -> mc.player.swingHand(Hand.OFF_HAND);
         case 3 -> { if (mc.player.networkHandler != null) mc.player.networkHandler.sendPacket(new net.minecraft.network.packet.c2s.play.HandSwingC2SPacket(param1)); }
         default -> {}
      }
   }

   private void runActionAndClearFlag(Runnable action) {
      try {
         action.run();
      } finally {
         this.flagValue = false;
      }
   }

   private void placeObsidianBase(BlockPos pos, Direction dir) {
      if (BlockUtil.tryPlaceBlock(pos, false, Hand.MAIN_HAND, true, dir)) {
         this.swingHand(Hand.MAIN_HAND);
         this.mapValue.put(pos.toImmutable(), System.currentTimeMillis());
         this.stopwatch.reset();
      }
   }

   private static boolean isObsidian(ItemStack stack) {
      return stack.isOf(Items.OBSIDIAN);
   }

   private static boolean isDamageCacheExpired(long time, Entry entry) {
      return time - (Long)entry.getValue() > 1000L;
   }
}
