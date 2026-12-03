package lalahack.mod.modules.combat;

import bichi.event.system.Subscribe;
import java.awt.Color;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.util.Hand;
import net.minecraft.entity.Entity;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Direction.Type;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;
import lalahack.api.events.lifecycle.ClientTickEvent;
import lalahack.api.events.render.Render3DEvent;
import lalahack.mod.modules.client.AntiCheatModule;
import lalahack.mod.modules.support.Module;
import lalahack.mod.settings.enums.combat.rotation.rotation_mode.RotateMode16;
import lalahack.mod.settings.enums.combat.rotation.swing.SwingMode12;
import lalahack.mod.settings.enums.combat.rotation.switching.general.SwitchMode9;
import lalahack.mod.settings.enums.combat.rotation.switching.rotation.RotateModeSwitchMap5;
import lalahack.mod.settings.enums.ui.Category;
import lalahack.util.domain.common.game_state.RotateMode;
import lalahack.util.domain.movement.AimRotation;
import lalahack.util.domain.world.BlockUtil;
import lalahack.util.misc.support.SwingMode;
import lalahack.util.render.effects.Render2DUtil;
import lalahack.util.types.enums.SwitchMode;
import lalahack.util.types.helpers.StopwatchTimer;
import lalahack.util.types.settings.Setting;
public class SelfTrapModule extends Module {
   public static SelfTrapModule INSTANCE;
   public final Setting<Boolean> headSetting = this.addBoolean("Head", true);
   public final Setting<Boolean> chestSetting = this.addBoolean("Chest", true);
   public final Setting<Boolean> feetSetting = this.addBoolean("Feet", true);
   public final Setting<Boolean> centerSetting = this.addBoolean("Center", true);
   public final Setting<Boolean> helperSetting = this.addBoolean("Helper", true);
   public final Setting<Boolean> breakCrystalSetting = this.addBoolean("BreakCrystal", true);
   public final Setting<Double> rangeSetting = this.addNumber("Range", 5.0, 2.0, 6.0, 0.1);
   public final Setting<Double> delaySetting = this.addNumber("Delay", 50.0, 0.0, 500.0, 10.0);
   public final Setting<Integer> bPTSetting = this.addNumber("BPT", 4, 1, 10);
   public final Setting<Boolean> packetPlaceSetting = this.addBoolean("PacketPlace", true);
   public final Setting<Boolean> autoDisableSetting = this.addBoolean("AutoDisable", true);
   public final Setting<RotateMode16> rotateModeSetting = this.addEnum("RotateMode", RotateMode16.SMOOTH);
   public final Setting<SwitchMode9> switchModeSetting = this.addEnum("SwitchMode", SwitchMode9.INVENTORY);
   public final Setting<SwingMode12> swingModeSetting = this.addEnum("SwingMode", SwingMode12.PACKET);
   public final Setting<Boolean> renderSetting = this.addBoolean("Render", true);
   public final Setting<Color> fillColorSetting = this.addColor("FillColor", new Color(0, 150, 255, 60));
   public final Setting<Color> outlineColorSetting = this.addColor("OutlineColor", new Color(0, 180, 255, 200));
   private final StopwatchTimer stopwatch = new StopwatchTimer();
   private final Set<BlockPos> setValue = new LinkedHashSet();
   private final Set<BlockPos> plannedPositions = new LinkedHashSet();

   public SelfTrapModule() {
      super("SelfTrap", "Encases you in obsidian using real helper placements and auto-center.", Category.COMBAT);
      INSTANCE = this;
   }

   @Override
   public void onEnable() {
      this.setValue.clear();
      this.plannedPositions.clear();
      this.stopwatch.reset();
      if (!isNotInGame()) {
         if ((Boolean)this.centerSetting.getValue()) {
            BlockPos pos = mc.player.getBlockPos();
            mc.player.setPosition((double)pos.getX() + 0.5, mc.player.getY(), (double)pos.getZ() + 0.5);
         }
      }
   }

   @Override
   public void onDisable() {
      this.setValue.clear();
      this.plannedPositions.clear();
      if (lalahack.LaLaHack.rotationManager != null) {
         lalahack.LaLaHack.rotationManager.cancel(this);
      }

      if (lalahack.LaLaHack.itemSwitchManager != null) {
         lalahack.LaLaHack.itemSwitchManager.processQueue();
      }
   }

   @Subscribe
   public void onClientTickEvent(ClientTickEvent event) {
      if (!isNotInGame() && mc.interactionManager != null) {
         if (this.stopwatch.hasElapsed(((Double)this.delaySetting.getValue()).longValue())) {
            BlockPos pos = mc.player.getBlockPos();
            List<BlockPos> list = this.collectPlacePositions(pos);
            if (list.isEmpty()) {
               if ((Boolean)this.autoDisableSetting.getValue()) {
                  this.syncState();
               }
            } else {
               this.setValue.clear();
               this.setValue.addAll(list);
               int count = 0;

               for (BlockPos pos2 : list) {
                  if (count >= (Integer)this.bPTSetting.getValue()) {
                     break;
                  }

                  if (this.tryPlaceBlock(pos2)) {
                     count++;
                  }
               }

               if (count > 0) {
                  this.stopwatch.reset();
               }
            }
         }
      }
   }

   private List<BlockPos> collectPlacePositions(BlockPos list) {
      ArrayList<BlockPos> list2 = new ArrayList<>();
      if ((Boolean)this.feetSetting.getValue()) {
         for (Direction dir : net.minecraft.util.math.Direction.Type.HORIZONTAL) {
            BlockPos pos = list.offset(dir);
            if (this.isReplaceableAt(pos)) {
               list2.add(pos);
            }
         }
      }

      if ((Boolean)this.chestSetting.getValue()) {
         for (Direction dir2 : net.minecraft.util.math.Direction.Type.HORIZONTAL) {
            BlockPos pos2 = list.up().offset(dir2);
            if (this.isReplaceableAt(pos2)) {
               list2.add(pos2);
            }
         }
      }

      if ((Boolean)this.headSetting.getValue()) {
         BlockPos pos3 = list.up(2);
         if (this.isReplaceableAt(pos3)) {
            list2.add(pos3);
         }
      }

      return list2;
   }

   private boolean tryPlaceBlock(BlockPos pos) {
      if (!this.plannedPositions.add(pos)) return false;
      BlockPos placePos = pos;
      Direction side = this.findDirection(placePos);
      if (side == null) {
         if (!(Boolean)this.helperSetting.getValue()) {
            this.plannedPositions.remove(pos);
            return false;
         }
         placePos = BlockUtil.findFirstPlacementPos(pos);
         if (placePos == null || (side = this.findDirection(placePos)) == null) {
            this.plannedPositions.remove(pos);
            return false;
         }
      }
      Vec3d hit = placePos.offset(side).toCenterPos().add(-side.getOffsetX() * 0.5, -side.getOffsetY() * 0.5, -side.getOffsetZ() * 0.5);
      BlockPos finalPos = placePos;
      Direction finalSide = side;
      Runnable action = () -> this.placeObsidianAndRelease(finalPos, finalSide, pos);
      RotateMode16 mode = this.getRotateMode();
      switch (mode) {
         case C06 -> lalahack.LaLaHack.rotationManager.rotateOnTick(AimRotation.fromVec(hit), 750, action);
         case SMOOTH, ONTICK -> lalahack.LaLaHack.rotationManager.rotate(AimRotation.fromVec(hit), 750, action, (mode == RotateMode16.SMOOTH ? RotateMode.SMOOTH : RotateMode.ONTICK), this, () -> this.isTrapPositionFree(finalPos));
         default -> action.run();
      }
      return true;
   }
   private void placeObsidianAt(BlockPos pos, Direction dir) {
      if (!isNotInGame() && this.isReplaceableAt(pos)) {
         if ((Boolean)this.breakCrystalSetting.getValue()) {
            this.attackNearbyCrystals(pos);
         }

         SwitchMode switchMode = this.getSwitchMode();
         if (lalahack.LaLaHack.itemSwitchManager != null && lalahack.LaLaHack.itemSwitchManager.canSwitch(this::isTrapBlockItem, switchMode)) {
            try {
               if (BlockUtil.tryPlaceBlock(pos, false, Hand.MAIN_HAND, (Boolean)this.packetPlaceSetting.getValue(), dir)) {
                  this.swingHand(Hand.MAIN_HAND);
               }
            } finally {
               lalahack.LaLaHack.itemSwitchManager.processQueue();
            }
         }
      }
   }

   private void attackNearbyCrystals(BlockPos pos) {
      if (mc.world != null && mc.player != null) {
         Box box = new Box(pos);

         for (EndCrystalEntity crystal : mc.world.getEntitiesByClass(EndCrystalEntity.class, box, Entity::isAlive)) {
            mc.player.networkHandler.sendPacket(PlayerInteractEntityC2SPacket.attack(crystal, mc.player.isSneaking()));
            this.swingHand(Hand.MAIN_HAND);
         }
      }
   }

   private Direction findDirection(BlockPos pos) {
      return BlockUtil.findDirection(pos, (Double)this.rangeSetting.getValue());
   }

   private boolean isReplaceableAt(BlockPos pos) {
      return mc.world == null ? false : mc.world.getBlockState(pos).isReplaceable();
   }

   private boolean isTrapBlockItem(ItemStack stack) {
      return stack != null && stack.getItem() instanceof BlockItem blockItem
         ? blockItem.getBlock() == Blocks.OBSIDIAN
            || blockItem.getBlock() == Blocks.CRYING_OBSIDIAN
            || blockItem.getBlock() == Blocks.ENDER_CHEST
            || blockItem.getBlock() == Blocks.REINFORCED_DEEPSLATE
         : false;
   }

   private RotateMode16 getRotateMode() {
      if (this.rotateModeSetting.getValue() != RotateMode16.DEFAULT) {
         return (RotateMode16)this.rotateModeSetting.getValue();
      } else {
         AntiCheatModule antiCheatModule = AntiCheatModule.getInstance();
         if (antiCheatModule == null) {
            return RotateMode16.NONE;
         } else {
            return switch (RotateModeSwitchMap5.intArray[((RotateMode)antiCheatModule.rotateModeSetting.getValue()).ordinal()]) {
               case 1 -> RotateMode16.SMOOTH;
               case 2 -> RotateMode16.ONTICK;
               case 3 -> RotateMode16.C06;
               case 4 -> RotateMode16.NONE;
               default -> throw new MatchException(null, null);
            };
         }
      }
   }

   private SwitchMode getSwitchMode() {
      if (this.switchModeSetting.getValue() != SwitchMode9.DEFAULT) {
         return ((SwitchMode9)this.switchModeSetting.getValue()).toSwitchMode();
      } else {
         AntiCheatModule antiCheatModule = AntiCheatModule.getInstance();
         return antiCheatModule == null ? SwitchMode.NONE : (SwitchMode)antiCheatModule.switchModeSetting.getValue();
      }
   }

   private void swingHand(Hand hand) {
      if (mc.player == null) return;
      switch (this.swingModeSetting.getValue()) {
         case MAIN -> mc.player.swingHand(Hand.MAIN_HAND);
         case OFF -> mc.player.swingHand(Hand.OFF_HAND);
         case PACKET -> { if (mc.player.networkHandler != null) mc.player.networkHandler.sendPacket(new net.minecraft.network.packet.c2s.play.HandSwingC2SPacket(hand)); }
         case NONE -> { }
         case AUTO -> mc.player.swingHand(hand);
      }
   }
   @Subscribe
   @Override
   public void onRender3D(Render3DEvent event) {
      if ((Boolean)this.renderSetting.getValue() && !this.setValue.isEmpty() && mc.world != null) {
         for (BlockPos pos : this.setValue) {
            Box box = new Box(pos);
            Render2DUtil.drawBoxOutline(event.getMatrices(), box, (Color)this.fillColorSetting.getValue());
            Render2DUtil.drawBoxOutlineWithWidth(event.getMatrices(), box, (Color)this.outlineColorSetting.getValue(), 1.5F);
         }
      }
   }

   private boolean isTrapPositionFree(BlockPos pos) {
      return this.isReplaceableAt(pos);
   }

   private void placeObsidianAndRelease(BlockPos pos, Direction dir, BlockPos pos2) {
      try {
         this.placeObsidianAt(pos, dir);
      } finally {
         this.plannedPositions.remove(pos2);
      }
   }
}
