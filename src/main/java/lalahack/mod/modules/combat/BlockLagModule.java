package lalahack.mod.modules.combat;

import bichi.event.system.Subscribe;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.util.Hand;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.projectile.PersistentProjectileEntity;
import net.minecraft.entity.projectile.thrown.ExperienceBottleEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Box;
import net.minecraft.block.BlockState;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.PositionAndOnGround;
import net.minecraft.sound.SoundEvents;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.entity.EntityPose;
import lalahack.api.events.lifecycle.ClientTickEvent;
import lalahack.api.events.world.PlayerMoveEvent;
import lalahack.mod.modules.client.AntiCheatModule;
import lalahack.mod.modules.support.Module;
import lalahack.mod.settings.enums.combat.rotation.rotation_mode.RotateMode3;
import lalahack.mod.settings.enums.combat.rotation.swing.SwingMode11;
import lalahack.mod.settings.enums.combat.rotation.switching.general.SwitchMode3;
import lalahack.mod.settings.enums.ui.Category;
import lalahack.util.domain.common.game_state.RotateMode;
import lalahack.util.domain.common.game_state.RotateModeSwitchMap;
import lalahack.util.domain.movement.AimRotation;
import lalahack.util.domain.world.BlockUtil;
import lalahack.util.network.DisconnectMode;
import lalahack.util.types.enums.SwitchMode;
import lalahack.util.types.helpers.StopwatchTimer;
import lalahack.util.types.settings.Setting;
public class BlockLagModule extends Module {
   public final Setting<RotateMode3> rotateModeSetting = this.addEnum("RotateMode", RotateMode3.NONE);
   public final Setting<SwitchMode3> switchModeSetting = this.addEnum("SwitchMode", SwitchMode3.INVENTORY);
   public final Setting<SwingMode11> swingSetting = this.addEnum("Swing", SwingMode11.PACKET);
   public final Setting<DisconnectMode> lagModeSetting = this.addEnum("LagMode", DisconnectMode.SMART);
   public final Setting<DisconnectMode> moveLagModeSetting = this.addEnum("MoveLagMode", DisconnectMode.SMART);
   public final Setting<Boolean> disableSetting = this.addBoolean("Disable", true);
   public final Setting<Boolean> jumpDisableSetting = this.addBoolean("JumpDisable", true);
   public final Setting<Long> delaySetting = this.addNumber("Delay", 500L, 0L, 1000L);
   public final Setting<Long> webTimeSetting = this.addNumber("WebTime", 0L, 0L, 500L);
   public final Setting<Boolean> enderChestSetting = this.addBoolean("EnderChest", true);
   public final Setting<Double> cuiCanHeightSetting = this.addNumber("CuiCanHeight", -2.5, -10.0, 10.0, 0.1);
   public final Setting<Boolean> antiLagSetting = this.addBoolean("AntiLag", false);
   public final Setting<Boolean> singleBlockSetting = this.addBoolean("SingleBlock", false);
   public final Setting<Boolean> detectMiningSetting = this.addBoolean("DetectMining", false);
   public final Setting<Boolean> headFillSetting = this.addBoolean("HeadFill", true);
   public final Setting<Boolean> usingPauseSetting = this.addBoolean("UsingPause", true);
   public final Setting<Boolean> downSetting = this.addBoolean("Down", true);
   public final Setting<Boolean> noSelfPosSetting = this.addBoolean("NoSelfPos", false);
   public final Setting<Boolean> packetPlaceSetting = this.addBoolean("PacketPlace", false);
   public final Setting<Boolean> soundSetting = this.addBoolean("Sound", true);
   public final Setting<Integer> blocksPerSetting = this.addNumber("BlocksPer", 4, 1, 4);
   public final Setting<Boolean> breakSetting = this.addBoolean("Break", true);
   public final Setting<Boolean> waitSetting = this.addBoolean("Wait", true);
   public final Setting<Boolean> fakeMoveSetting = this.addBoolean("FakeMove", true);
   public final Setting<Boolean> allowCenterSetting = this.addBoolean("AllowCenter", true);
   public final Setting<Double> preCorrectSetting = this.addNumber("PreCorrect", 0.617, 0.0, 1.0, 0.001);
   public final Setting<Double> moveDisSetting = this.addNumber("MoveDis", 0.255, 0.0, 1.0, 0.001);
   public final Setting<Double> moveDis2Setting = this.addNumber("MoveDis2", 0.16, 0.0, 1.0, 0.001);
   public final Setting<Double> correctSetting = this.addNumber("Correct", 0.106, 0.0, 1.0, 0.001);
   public final Setting<Double> yOffsetSetting = this.addNumber("YOffset", 0.032, 0.0, 1.0, 0.001);
   public final Setting<Double> smartXZSetting = this.addNumber("SmartXZ", 2.0, 0.0, 10.0, 0.1);
   public final Setting<Double> smartUpSetting = this.addNumber("SmartUp", 10.0, 0.0, 10.0, 0.1);
   public final Setting<Double> smartDownSetting = this.addNumber("SmartDown", 0.0, 0.0, 10.0, 0.1);
   public final Setting<Double> smartDistanceSetting = this.addNumber("SmartDistance", 7.0, 0.0, 10.0, 0.1);
   private final StopwatchTimer stopwatch = new StopwatchTimer();
   private final StopwatchTimer webTimer = new StopwatchTimer();
   private final List<BlockPos> listValue = new ArrayList<>();
   private boolean flagValue;
   private boolean moveLagActive;
   private boolean pendingInteraction;
   private boolean disableSettingApplied;
   private int countValue;

   public BlockLagModule() {
      super("BlockLag", "ForeverHack Burrow port.", Category.COMBAT);
      this.jumpDisableSetting.setVisibility(this::jumpDisableVisibility);
      this.delaySetting.setVisibility(this::delayVisibility);
      this.waitSetting.setVisibility(this::waitVisibility);
      this.allowCenterSetting.setParent(this.fakeMoveSetting);
      this.preCorrectSetting.setParent(this.fakeMoveSetting);
      this.moveDisSetting.setParent(this.fakeMoveSetting);
      this.moveDis2Setting.setParent(this.fakeMoveSetting);
      this.correctSetting.setParent(this.fakeMoveSetting);
      this.yOffsetSetting.setParent(this.fakeMoveSetting);
      this.smartXZSetting.setVisibility(this::smartXZVisibility);
      this.smartUpSetting.setVisibility(this::smartUpVisibility);
      this.smartDownSetting.setVisibility(this::smartDownVisibility);
      this.smartDistanceSetting.setVisibility(this::smartDistanceVisibility);
   }

   @Override
   public int getEventPriority(Class type) {
      return type == ClientTickEvent.class ? 800 : 0;
   }

   @Override
   public void onEnable() {
      this.listValue.clear();
      this.flagValue = false;
      this.pendingInteraction = false;
      this.disableSettingApplied = false;
      this.countValue = 0;
   }

   @Override
   public void onDisable() {
      this.listValue.clear();
      this.flagValue = false;
      this.disableSettingApplied = false;
      this.countValue = 0;
      if (lalahack.LaLaHack.rotationManager != null) {
         lalahack.LaLaHack.rotationManager.cancel(this);
      }

      this.flushItemSwitchQueue();
   }

   @Subscribe
   public void onClientTickEvent(ClientTickEvent event) {
      if (this.disableSettingApplied) {
         this.syncState();
      } else {
         if (this.countValue > 0) {
            this.countValue--;
         }

         if (!isNotInGame() && mc.interactionManager != null && !this.flagValue) {
            if (!(Boolean)this.disableSetting.getValue() && (Boolean)this.jumpDisableSetting.getValue() && mc.options.jumpKey.isPressed()) {
               this.syncState();
            } else if (this.isInCobweb()) {
               this.webTimer.reset();
            } else if (!(Boolean)this.usingPauseSetting.getValue() || !mc.player.isUsingItem()) {
               if (this.webTimer.hasElapsed((Long)this.webTimeSetting.getValue())) {
                  if ((Boolean)this.disableSetting.getValue() || this.stopwatch.hasElapsed((Long)this.delaySetting.getValue())) {
                     if (mc.player.isOnGround()) {
                        if (!(Boolean)this.antiLagSetting.getValue() || this.hasCollisionShape(mc.player.getBlockPos().down())) {
                           if ((Boolean)this.singleBlockSetting.getValue() && this.hasBlockCollision()) {
                              if ((Boolean)this.disableSetting.getValue()) {
                                 this.syncState();
                              }
                           } else {
                              this.placeObsidianRing();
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
   public void onPlayerMoveEvent(PlayerMoveEvent playerMoveEvent) {
      if (this.flagValue || this.countValue > 0) {
         playerMoveEvent.setX(0.0);
         playerMoveEvent.setZ(0.0);
      }
   }

   private void placeObsidianRing() {
      if (!this.isObsidianSelected()) {
         this.syncState();
      } else {
         double value = this.singleBlockSetting.getValue() ? 0.0 : 0.3;
         BlockPos pos = ofFloored(
            mc.player.getX() + value, mc.player.getY() + 0.5, mc.player.getZ() + value
         );
         BlockPos pos2 = ofFloored(
            mc.player.getX() - value, mc.player.getY() + 0.5, mc.player.getZ() + value
         );
         BlockPos pos3 = ofFloored(
            mc.player.getX() + value, mc.player.getY() + 0.5, mc.player.getZ() - value
         );
         BlockPos pos4 = ofFloored(
            mc.player.getX() - value, mc.player.getY() + 0.5, mc.player.getZ() - value
         );
         BlockPos pos5 = ofFloored(
            mc.player.getX() + value, mc.player.getY() + 1.5, mc.player.getZ() + value
         );
         BlockPos pos6 = ofFloored(
            mc.player.getX() - value, mc.player.getY() + 1.5, mc.player.getZ() + value
         );
         BlockPos pos7 = ofFloored(
            mc.player.getX() + value, mc.player.getY() + 1.5, mc.player.getZ() - value
         );
         BlockPos pos8 = ofFloored(
            mc.player.getX() - value, mc.player.getY() + 1.5, mc.player.getZ() - value
         );
         BlockPos pos9 = ofFloored(
            mc.player.getX() + value, mc.player.getY() - 1.0, mc.player.getZ() + value
         );
         BlockPos pos10 = ofFloored(
            mc.player.getX() - value, mc.player.getY() - 1.0, mc.player.getZ() + value
         );
         BlockPos pos11 = ofFloored(
            mc.player.getX() + value, mc.player.getY() - 1.0, mc.player.getZ() - value
         );
         BlockPos pos12 = ofFloored(
            mc.player.getX() - value, mc.player.getY() - 1.0, mc.player.getZ() - value
         );
         BlockPos pos13 = mc.player.getBlockPos();
         boolean flag = false;
         if (!this.canPlace(pos) && !this.canPlace(pos2) && !this.canPlace(pos3) && !this.canPlace(pos4)) {
            boolean flag2 = !(Boolean)this.headFillSetting.getValue()
               || !this.canPlace(pos5) && !this.canPlace(pos6) && !this.canPlace(pos7) && !this.canPlace(pos8);
            boolean flag3 = !(Boolean)this.downSetting.getValue()
               || !this.canPlace(pos9) && !this.canPlace(pos10) && !this.canPlace(pos11) && !this.canPlace(pos12);
            if (flag2 && flag3) {
               if (!(Boolean)this.waitSetting.getValue() && (Boolean)this.disableSetting.getValue()) {
                  this.syncState();
               }

               return;
            }

            flag = !flag2;
         }

         this.attackNearbyCrystals(pos);
         this.attackNearbyCrystals(pos2);
         this.attackNearbyCrystals(pos3);
         this.attackNearbyCrystals(pos4);
         this.moveLagActive = false;
         BlockPos pos14 = pos13.up(2);
         if (!flag
            && !this.isCrawling()
            && !this.isCobwebSet(pos14)
            && !this.isCobwebSet(pos14.east())
            && !this.isCobwebSet(pos14.west())
            && !this.isCobwebSet(pos14.south())
            && !this.isCobwebSet(pos14.north())
            && !this.isCobwebSet(pos14.east().north())
            && !this.isCobwebSet(pos14.west().north())
            && !this.isCobwebSet(pos14.east().south())
            && !this.isCobwebSet(pos14.west().south())) {
            this.sendPosition(mc.player.getX(), mc.player.getY() + 0.4199999868869781, mc.player.getZ());
            this.sendPosition(mc.player.getX(), mc.player.getY() + 0.7531999805212017, mc.player.getZ());
            this.sendPosition(mc.player.getX(), mc.player.getY() + 0.9999957640154541, mc.player.getZ());
            this.sendPosition(mc.player.getX(), mc.player.getY() + 1.1661092609382138, mc.player.getZ());
         } else {
            this.moveLagActive = true;
            if (!(Boolean)this.fakeMoveSetting.getValue()) {
               if (!(Boolean)this.waitSetting.getValue() && (Boolean)this.disableSetting.getValue()) {
                  this.syncState();
               }

               return;
            }

            if (!this.canLag()) {
               return;
            }
         }

         if (lalahack.LaLaHack.itemSwitchManager != null && lalahack.LaLaHack.itemSwitchManager.canSwitch(this::isObsidianOrEnderChest, this.getEffectiveSwitchMode())) {
            this.pendingInteraction = lalahack.LaLaHack.itemSwitchManager.hasPendingInteraction();
            mc.player.setVelocity(0.0, mc.player.getVelocity().y, 0.0);
            this.stopwatch.reset();
            this.listValue.clear();
            this.listValue.add(pos13);
            this.listValue.add(pos);
            this.listValue.add(pos2);
            this.listValue.add(pos3);
            this.listValue.add(pos4);
            if ((Boolean)this.downSetting.getValue()) {
               this.listValue.add(pos9);
               this.listValue.add(pos10);
               this.listValue.add(pos11);
               this.listValue.add(pos12);
            }

            if ((Boolean)this.headFillSetting.getValue() && this.moveLagActive) {
               this.listValue.add(pos5);
               this.listValue.add(pos6);
               this.listValue.add(pos7);
               this.listValue.add(pos8);
            }

            this.flagValue = true;
            this.placeWithRotation();
         }
      }
   }

   private void placeWithRotation() {
      if (!this.isEnabled() || isNotInGame()) return;
      Runnable action = this::placeQueuedBlocks;
      RotateMode3 mode = this.getEffectiveRotateMode();
      AimRotation aim = new AimRotation(mc.player.getYaw(), 90.0F);
      switch (mode) {
         case C06 -> lalahack.LaLaHack.rotationManager.rotateOnTick(aim, 800, action);
         case SMOOTH, ONTICK -> lalahack.LaLaHack.rotationManager.rotate(aim, 800, action, (mode == RotateMode3.SMOOTH ? RotateMode.SMOOTH : RotateMode.ONTICK), this, this::canSendLag);
         case DEFAULT, NONE -> action.run();
      }
   }

   private void placeQueuedBlocks() {
      if (this.isEnabled() && !isNotInGame()) {
         int count = 0;
         HashSet set = new HashSet();

         for (BlockPos pos : this.listValue) {
            if (count < (Integer)this.blocksPerSetting.getValue() && set.add(pos) && this.canPlace(pos)) {
               Direction dir = BlockUtil.findDirection(pos, 6.0);
               if (dir != null) {
                  count++;
                  if ((Boolean)this.soundSetting.getValue()) {
                     mc.world.playSoundAtBlockCenterClient(pos, SoundEvents.BLOCK_STONE_PLACE, SoundCategory.BLOCKS, 1.0F, 0.8F, false);
                  }

                  BlockUtil.tryPlaceBlockFacingAuto(pos, Hand.MAIN_HAND, (Boolean)this.packetPlaceSetting.getValue(), dir);
               }
            }
         }

         this.triggerLag();
      }
   }

   private void triggerLag() {
      if (this.flagValue) {
         this.flagValue = false;
         this.flushItemSwitchQueue();
         this.sendLagPacket(this.moveLagActive ? (DisconnectMode)this.moveLagModeSetting.getValue() : (DisconnectMode)this.lagModeSetting.getValue());
         this.countValue = 1;
         this.disableSettingApplied = (Boolean)this.disableSetting.getValue();
      }
   }

   private void sendLagPacket(DisconnectMode param1) {
      double x = mc.player.getX(), y = mc.player.getY(), z = mc.player.getZ();
      switch (param1.ordinal()) {
         case 0 -> this.findSmartLagPosition();
         case 1 -> { for (int i = 0; i < 20; i++) this.sendPosition(x, y + 1337.0, z); }
         case 2 -> this.sendPosition(x, y + 2.3400880035762786, z);
         case 3 -> this.sendPosition(x, -70.0, z);
         case 4 -> this.sendPosition(x, y - this.cuiCanHeightSetting.getValue(), z);
         case 5 -> this.sendPosition(x, -7.0, z);
         case 6 -> this.sendPosition(x, y + 1.9, z);
         case 7 -> {
            mc.player.networkHandler.sendPacket(new net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.LookAndOnGround(-180.0F, -90.0F, false, mc.player.horizontalCollision));
            mc.player.networkHandler.sendPacket(new net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.LookAndOnGround(180.0F, 90.0F, false, mc.player.horizontalCollision));
         }
         case 8 -> { for (double offset : new double[]{1.16610926093821, 1.170005801788139, 1.2426308013947485, 2.3400880035762786, 2.640088003576279}) this.sendPosition(x, y + offset, z); }
         case 9 -> { for (double offset : new double[]{1.1001, 1.0605, 1.0802, 1.1127}) this.sendPosition(x, y + offset, z); }
         default -> {}
      }
   }

   private void findSmartLagPosition() {
      BlockPos pos = null;
      double value = 1.7976931348623157E308;

      for (double value2 = mc.player.getX() - (Double)this.smartXZSetting.getValue();
         value2 < mc.player.getX() + this.smartXZSetting.getValue();
         value2++
      ) {
         for (double value3 = mc.player.getZ() - (Double)this.smartXZSetting.getValue();
            value3 < mc.player.getZ() + this.smartXZSetting.getValue();
            value3++
         ) {
            for (double value4 = mc.player.getY() - (Double)this.smartDownSetting.getValue();
               value4 < mc.player.getY() + this.smartUpSetting.getValue();
               value4++
            ) {
               BlockPos pos2 = ofFloored(value2, value4, value3);
               double value5 = mc.player.squaredDistanceTo(pos2.toCenterPos());
               double value6 = mc.player.squaredDistanceTo(pos2.toCenterPos().add(0.0, -0.5, 0.0));
               if (this.isDoubleAir(pos2) && value6 >= (Double)this.smartDistanceSetting.getValue() * (Double)this.smartDistanceSetting.getValue() && value5 < value) {
                  pos = pos2;
                  value = value5;
               }
            }
         }
      }

      if (pos != null) {
         this.sendPosition((double)pos.getX() + 0.5, (double)pos.getY(), (double)pos.getZ() + 0.5);
      }
   }

   private boolean canLag() {
      ArrayList<BlockPos> list = new ArrayList<>();
      double[] values = new double[]{1.0, 0.0, -1.0};

      for (double value : values) {
         for (double value2 : new double[]{1.0, 0.0, -1.0}) {
            list.add(ofFloored(mc.player.getX() + value, mc.player.getY(), mc.player.getZ() + value2));
         }
      }

      for (BlockPos pos4 : list) {
         if (this.intersectsPlayerBox(pos4)
            && !mc.world.getBlockState(pos4).isReplaceable()
            && (!(Boolean)this.headFillSetting.getValue() || !mc.world.getBlockState(pos4.up()).isReplaceable())) {
            this.moveToBlockCenter(pos4);
            return true;
         }
      }

      BlockPos pos = this.findClosestBlock(list, this::isDoubleAirCandidate);
      if (pos != null) {
         this.moveToBlockCenter(pos);
         return true;
      } else {
         BlockPos pos2 = this.findClosestBlock(list, this::isPlayerOverlapCandidate);
         if (pos2 != null) {
            this.moveToBlockCenter(pos2);
            return true;
         } else if (!(Boolean)this.allowCenterSetting.getValue()) {
            return false;
         } else {
            List<BlockPos> list2 = List.of(
               mc.player.getBlockPos().east(),
               mc.player.getBlockPos().west(),
               mc.player.getBlockPos().north(),
               mc.player.getBlockPos().south()
            );
            BlockPos pos3 = this.findClosestBlock(list2, this::isDoubleAir);
            if (pos3 != null) {
               this.moveToBlockCenter(pos3);
               return true;
            } else {
               if (!(Boolean)this.waitSetting.getValue() && (Boolean)this.disableSetting.getValue()) {
                  this.syncState();
               }

               return false;
            }
         }
      }
   }

   private BlockPos findClosestBlock(List<BlockPos> list, Predicate<BlockPos> list2) {
      BlockPos pos = null;
      double value = 1.7976931348623157E308;

      for (BlockPos pos2 : list) {
         if (list2.test(pos2)) {
            double value2 = mc.player.getEntityPos().distanceTo(pos2.toCenterPos().add(0.0, -0.5, 0.0));
            if (value2 < value) {
               pos = pos2;
               value = value2;
            }
         }
      }

      return pos;
   }

   private void moveToBlockCenter(BlockPos pos) {
      double value = (double)pos.getX() + 0.5;
      double value2 = (double)pos.getZ() + 0.5;
      double value3 = mc.player.getX();
      double value4 = mc.player.getZ();
      double value5 = mc.player.getY() + (Double)this.yOffsetSetting.getValue();
      value3 = this.releaseMove(value3, value, (Double)this.preCorrectSetting.getValue(), false, value5, value4, true);
      value4 = this.releaseMove(value4, value2, (Double)this.preCorrectSetting.getValue(), false, value5, value3, false);
      value3 = this.releaseMove(value3, value, (Double)this.moveDisSetting.getValue(), true, value5, value4, true);
      value4 = this.releaseMove(value4, value2, (Double)this.moveDisSetting.getValue(), true, value5, value3, false);
      value3 = this.releaseMove(value3, value, (Double)this.moveDis2Setting.getValue(), true, value5, value4, true);
      value4 = this.releaseMove(value4, value2, (Double)this.moveDis2Setting.getValue(), true, value5, value3, false);
      value3 = this.releaseMove(value3, value, (Double)this.correctSetting.getValue(), false, value5, value4, true);
      this.releaseMove(value4, value2, (Double)this.correctSetting.getValue(), false, value5, value3, false);
   }

   private double releaseMove(double value, double value2, double value3, boolean flag, double value4, double value5, boolean flag2) {
      if (value3 <= 0.0) {
         return value;
      } else {
         while (Math.abs(value - value2) >= value3) {
            value += value > value2 ? -value3 : value3;
            if (flag2) {
               this.sendPosition(value, value4, value5);
            } else {
               this.sendPosition(value5, value4, value);
            }

            if (!flag) {
               break;
            }
         }

         return value;
      }
   }

   private boolean canPlace(BlockPos pos) {
      if ((Boolean)this.noSelfPosSetting.getValue() && pos.equals(mc.player.getBlockPos())) {
         return false;
      } else if (BlockUtil.findDirection(pos, 6.0) == null || !mc.world.getBlockState(pos).isReplaceable()) {
         return false;
      } else {
         return this.detectMiningSetting.getValue() && this.isLookingAtBlock(pos) ? false : !this.isPlacementClear(pos);
      }
   }

   private boolean isPlacementClear(BlockPos pos) {

      for (Entity entity : mc.world.getEntitiesByClass(Entity.class, new Box(pos), Entity::isAlive)) {
         if (entity != mc.player
            && !(entity instanceof ItemEntity)
            && !(entity instanceof ExperienceOrbEntity)
            && !(entity instanceof ExperienceBottleEntity)
            && !(entity instanceof PersistentProjectileEntity)
            && (!(entity instanceof EndCrystalEntity) || !(Boolean)this.breakSetting.getValue())) {
            return true;
         }
      }

      return false;
   }

   private void attackNearbyCrystals(BlockPos pos) {
      if ((Boolean)this.breakSetting.getValue()) {
         for (EndCrystalEntity crystal : mc.world.getEntitiesByClass(EndCrystalEntity.class, new Box(pos), Entity::isAlive)) {
            if (mc.player.squaredDistanceTo(crystal) <= 36.0) {
               mc.interactionManager.attackEntity(mc.player, crystal);
               this.performSwing(Hand.MAIN_HAND);
            }
         }
      }
   }

   private boolean isObsidianOrEnderChest(ItemStack stack) {
      return !(stack.getItem() instanceof BlockItem blockItem)
         ? false
         : blockItem.getBlock() == Blocks.OBSIDIAN || (Boolean)this.enderChestSetting.getValue() && blockItem.getBlock() == Blocks.ENDER_CHEST;
   }

   private boolean isObsidianSelected() {
      if (this.isObsidianOrEnderChest(mc.player.getInventory().getStack(mc.player.getInventory().getSelectedSlot()))) {
         return true;
      } else {
         return switch (RotateModeSwitchMap.intArray[this.getEffectiveSwitchMode().ordinal()]) {
            case 1 -> this.hasObsidianInSlots(36);
            case 2, 3 -> this.hasObsidianInSlots(9);
            case 4 -> false;
            default -> throw new MatchException(null, null);
         };
      }
   }

   private boolean hasObsidianInSlots(int count) {
      for (int i = 0; i < count; i++) {
         if (this.isObsidianOrEnderChest(mc.player.getInventory().getStack(i))) {
            return true;
         }
      }

      return false;
   }

   private boolean isSmartLagMode() {
      return this.lagModeSetting.getValue() == DisconnectMode.SMART || this.moveLagModeSetting.getValue() == DisconnectMode.SMART;
   }

   private boolean isDoubleAir(BlockPos pos) {
      return mc.world.getBlockState(pos).isAir() && mc.world.getBlockState(pos.up()).isAir();
   }

   private boolean isCobwebSet(BlockPos pos) {
      return (this.hasCollisionShape(pos) || mc.world.getBlockState(pos).isOf(Blocks.COBWEB)) && this.intersectsPlayerBox(pos.down(2));
   }

   private boolean isInCobweb() {
      Box box = mc.player.getBoundingBox();
      BlockPos pos = ofFloored(box.minX, box.minY, box.minZ);
      BlockPos pos2 = ofFloored(box.maxX, box.maxY, box.maxZ);

      for (BlockPos pos3 : BlockPos.iterate(pos, pos2)) {
         if (mc.world.getBlockState(pos3).isOf(Blocks.COBWEB)) {
            return true;
         }
      }

      return false;
   }

   private boolean hasBlockCollision() {
      return mc.world.getBlockCollisions(mc.player, mc.player.getBoundingBox()).iterator().hasNext();
   }

   private boolean isLookingAtBlock(BlockPos pos) {
      return mc.options.attackKey.isPressed() && mc.crosshairTarget instanceof BlockHitResult hit && hit.getBlockPos().equals(pos);
   }

   private boolean isCrawling() {
      return mc.player.getPose() == EntityPose.SWIMMING && !mc.player.isTouchingWater();
   }

   private boolean hasCollisionShape(BlockPos pos) {
      BlockState state = mc.world.getBlockState(pos);
      return !state.getCollisionShape(mc.world, pos).isEmpty();
   }

   private boolean intersectsPlayerBox(BlockPos pos) {
      return mc.player.getBoundingBox().intersects(new Box(pos));
   }

   private void sendPosition(double value, double value2, double value3) {
      mc.player.networkHandler.sendPacket(new net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.PositionAndOnGround(value, value2, value3, false, mc.player.horizontalCollision));
   }

   private void flushItemSwitchQueue() {
      if (this.pendingInteraction && lalahack.LaLaHack.itemSwitchManager != null) {
         lalahack.LaLaHack.itemSwitchManager.processQueue();
      }

      this.pendingInteraction = false;
   }

   private RotateMode3 getEffectiveRotateMode() {
      if (this.rotateModeSetting.getValue() != RotateMode3.DEFAULT) {
         return (RotateMode3)this.rotateModeSetting.getValue();
      } else {
         AntiCheatModule antiCheatModule = AntiCheatModule.getInstance();
         if (antiCheatModule == null) {
            return RotateMode3.NONE;
         } else {
            return switch (RotateModeSwitchMap.modeIds[((RotateMode)antiCheatModule.rotateModeSetting.getValue()).ordinal()]) {
               case 1 -> RotateMode3.SMOOTH;
               case 2 -> RotateMode3.ONTICK;
               case 3 -> RotateMode3.C06;
               case 4 -> RotateMode3.NONE;
               default -> throw new MatchException(null, null);
            };
         }
      }
   }

   private SwitchMode getEffectiveSwitchMode() {
      if (this.switchModeSetting.getValue() != SwitchMode3.DEFAULT) {
         return ((SwitchMode3)this.switchModeSetting.getValue()).toSwitchMode();
      } else {
         AntiCheatModule antiCheatModule = AntiCheatModule.getInstance();
         return antiCheatModule == null ? SwitchMode.NONE : (SwitchMode)antiCheatModule.switchModeSetting.getValue();
      }
   }

   private void performSwing(Hand param1) {
      if (mc.player == null) return;
      switch (this.swingSetting.getValue().ordinal()) {
         case 0 -> mc.player.swingHand(param1);
         case 1 -> mc.player.swingHand(Hand.MAIN_HAND);
         case 2 -> mc.player.swingHand(Hand.OFF_HAND);
         case 3 -> { if (mc.player.networkHandler != null) mc.player.networkHandler.sendPacket(new net.minecraft.network.packet.c2s.play.HandSwingC2SPacket(param1)); }
         default -> {}
      }
   }

   private static BlockPos ofFloored(double value, double value2, double value3) {
      return BlockPos.ofFloored(value, value2, value3);
   }

   private boolean isPlayerOverlapCandidate(BlockPos pos) {
      return !pos.equals(mc.player.getBlockPos()) && this.intersectsPlayerBox(pos);
   }

   private boolean isDoubleAirCandidate(BlockPos pos) {
      return !pos.equals(mc.player.getBlockPos()) && this.intersectsPlayerBox(pos) && this.isDoubleAir(pos);
   }

   private boolean canSendLag() {
      return this.isEnabled() && this.flagValue;
   }

   private boolean smartDistanceVisibility(Double value) {
      return this.isSmartLagMode();
   }

   private boolean smartDownVisibility(Double value) {
      return this.isSmartLagMode();
   }

   private boolean smartUpVisibility(Double value) {
      return this.isSmartLagMode();
   }

   private boolean smartXZVisibility(Double value) {
      return this.isSmartLagMode();
   }

   private boolean waitVisibility(Boolean value) {
      return (Boolean)this.disableSetting.getValue();
   }

   private boolean delayVisibility(Long value) {
      return !(Boolean)this.disableSetting.getValue();
   }

   private boolean jumpDisableVisibility(Boolean value) {
      return !(Boolean)this.disableSetting.getValue();
   }
}
