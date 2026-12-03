package lalahack.mod.modules.combat;

import bichi.event.system.Subscribe;
import java.util.ArrayList;
import java.util.LinkedHashSet;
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
import lalahack.mod.modules.client.AntiCheatModule;
import lalahack.mod.modules.support.Module;
import lalahack.mod.settings.enums.combat.rotation.rotation_mode.RotateMode13;
import lalahack.mod.settings.enums.combat.rotation.swing.SwingMode5;
import lalahack.mod.settings.enums.combat.rotation.switching.general.SwitchMode7;
import lalahack.mod.settings.enums.combat.rotation.switching.rotation.RotateModeSwitchMap6;
import lalahack.mod.settings.enums.ui.Category;
import lalahack.util.domain.common.game_state.RotateMode;
import lalahack.util.domain.movement.AimRotation;
import lalahack.util.domain.world.BlockUtil;
import lalahack.util.entity.inventory.SurroundItemPredicate;
import lalahack.util.entity.world.SurroundPlaceTask;
import lalahack.util.entity.world.SurroundReplaceablePredicate;
import lalahack.util.types.enums.SwitchMode;
import lalahack.util.types.helpers.StopwatchTimer;
import lalahack.util.types.options.VerticalMode;
import lalahack.util.types.settings.Setting;
public class SurroundModule extends Module {
   public final Setting<Boolean> centerSetting = this.addBoolean("Center", false);
   public final Setting<Boolean> packetPlaceSetting = this.addBoolean("PacketPlace", false);
   public final Setting<Boolean> breakCrystalSetting = this.addBoolean("BreakCrystal", true);
   public final Setting<VerticalMode> disableSetting = this.addEnum("Disable", VerticalMode.JUMP);
   public final Setting<Long> timeoutSetting = this.addNumber("Timeout", 0L, 0L, 500L);
   public final Setting<RotateMode13> rotateModeSetting = this.addEnum("RotateMode", RotateMode13.NONE);
   public final Setting<SwitchMode7> switchModeSetting = this.addEnum("SwitchMode", SwitchMode7.INVENTORY);
   public final Setting<SwingMode5> swingSetting = this.addEnum("Swing", SwingMode5.PACKET);
   private final StopwatchTimer stopwatch = new StopwatchTimer();
   private final Set<BlockPos> setValue = new LinkedHashSet();
   public final Set pendingPlacements = new LinkedHashSet();
   private double ratio = 0.0 / 0.0;

   public SurroundModule() {
      super("Surround", "Places blocks around the player.", Category.COMBAT);
   }

   @Override
   public int getEventPriority(Class type) {
      return type == ClientTickEvent.class ? 700 : 0;
   }

   @Override
   public void onEnable() {
      this.stopwatch.reset();
      this.setValue.clear();
      this.pendingPlacements.clear();
      if (!isNotInGame()) {
         this.ratio = mc.player.getY();
         if ((Boolean)this.centerSetting.getValue()) {
            BlockPos pos = mc.player.getBlockPos();
            mc.player.setPosition((double)pos.getX() + 0.5, mc.player.getY(), (double)pos.getZ() + 0.5);
         }
      }
   }

   @Override
   public void onDisable() {
      this.setValue.clear();
      this.pendingPlacements.clear();
      this.ratio = 0.0 / 0.0;
      if (lalahack.LaLaHack.rotationManager != null) {
         lalahack.LaLaHack.rotationManager.cancel(this);
      }

      if (lalahack.LaLaHack.itemSwitchManager != null) {
         lalahack.LaLaHack.itemSwitchManager.processQueue();
      }
   }

   @Subscribe
   public void onClientTickSurround(ClientTickEvent event) {
      if (!isNotInGame() && mc.interactionManager != null) {
         if (this.disableSetting.getValue() == VerticalMode.MOVE
            && !Double.isNaN(this.ratio)
            && Math.abs(mc.player.getY() - this.ratio) > 0.01) {
            this.syncState();
         } else if (this.disableSetting.getValue() == VerticalMode.JUMP
            && !Double.isNaN(this.ratio)
            && mc.player.getY() > this.ratio + 0.01) {
            this.syncState();
         } else if ((Long)this.timeoutSetting.getValue() > 0L && this.stopwatch.hasElapsed((Long)this.timeoutSetting.getValue())) {
            this.syncState();
         } else {
            int index = this.findObsidianSlot();
            if (index >= 0) {
               this.setValue.clear();
               Set<BlockPos> set = this.collectSurroundPositions();

               for (BlockPos pos2 : set) {
                  for (Direction dir : net.minecraft.util.math.Direction.Type.HORIZONTAL) {
                     BlockPos pos = pos2.offset(dir);
                     if (!set.contains(pos) && this.canReplace(pos)) {
                        this.setValue.add(pos);
                     }
                  }
               }

               if (this.setValue.isEmpty()) {
                  this.pendingPlacements.clear();
                  if (lalahack.LaLaHack.rotationManager != null) {
                     lalahack.LaLaHack.rotationManager.cancel(this);
                  }
               } else {
                  for (BlockPos pos3 : new ArrayList<BlockPos>(this.setValue)) {
                     this.trySurroundBlock(pos3);
                  }
               }
            }
         }
      }
   }

   private void trySurroundBlock(BlockPos original) {
      if (!this.pendingPlacements.add(original)) return;
      BlockPos placePos = original;
      Direction side = this.findDirection(placePos);
      if (side == null) {
         placePos = BlockUtil.findFirstPlacementPos(original);
         if (placePos == null || (side = this.findDirection(placePos)) == null) {
            this.pendingPlacements.remove(original);
            return;
         }
      }
      Vec3d hit = placePos.offset(side).toCenterPos().add(-side.getOffsetX() * 0.5, -side.getOffsetY() * 0.5, -side.getOffsetZ() * 0.5);
      BlockPos finalPos = placePos;
      Direction finalSide = side;
      Runnable place = new SurroundPlaceTask(this, finalPos, finalSide, original);
      RotateMode13 mode = this.getRotateMode();
      if (lalahack.LaLaHack.rotationManager == null) place.run();
      else if (mode == RotateMode13.C06) lalahack.LaLaHack.rotationManager.rotateOnTick(AimRotation.fromVec(hit), 700, place);
      else if (mode == RotateMode13.SMOOTH || mode == RotateMode13.ONTICK) lalahack.LaLaHack.rotationManager.rotate(AimRotation.fromVec(hit), 700, place, mode == RotateMode13.SMOOTH ? RotateMode.SMOOTH : RotateMode.ONTICK, this, new SurroundReplaceablePredicate(this, finalPos));
      else place.run();
   }
   public void placeBlockAt(BlockPos pos, Direction dir) {
      if (!isNotInGame() && this.canReplace(pos)) {
         if ((Boolean)this.breakCrystalSetting.getValue()) {
            this.breakCrystalsAround(pos);
         }

         SwitchMode switchMode = this.resolveSwitchMode();
         if (lalahack.LaLaHack.itemSwitchManager != null && lalahack.LaLaHack.itemSwitchManager.canSwitch(new SurroundItemPredicate(this), switchMode)) {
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

   private void breakCrystalsAround(BlockPos pos) {
      if (mc.world != null && mc.player != null) {
         Box box = new Box(pos);

         for (EndCrystalEntity crystal : mc.world.getEntitiesByClass(EndCrystalEntity.class, box, Entity::isAlive)) {
            mc.player.networkHandler.sendPacket(PlayerInteractEntityC2SPacket.attack(crystal, mc.player.isSneaking()));
            this.swingHand(Hand.MAIN_HAND);
         }
      }
   }

   private Direction findDirection(BlockPos pos) {
      return BlockUtil.findDirection(pos, 6.0);
   }

   public boolean canReplace(BlockPos pos) {
      return mc.world.getBlockState(pos).isReplaceable();
   }

   private int findObsidianSlot() {
      for (int i = 0; i < 36; i++) {
         if (this.isSurroundMaterial(mc.player.getInventory().getStack(i))) {
            return i;
         }
      }

      return -1;
   }

   private Set<BlockPos> collectSurroundPositions() {
      LinkedHashSet<BlockPos> set = new LinkedHashSet<>();
      Box box = mc.player.getBoundingBox();
      int index = (int)Math.floor(box.minX + 1.0E-4);
      int index2 = (int)Math.floor(box.maxX - 1.0E-4);
      int index3 = (int)Math.floor(box.minZ + 1.0E-4);
      int index4 = (int)Math.floor(box.maxZ - 1.0E-4);
      int index5 = mc.player.getBlockPos().getY();

      for (int i = index; i <= index2; i++) {
         for (int j = index3; j <= index4; j++) {
            set.add(new BlockPos(i, index5, j));
         }
      }

      if (set.isEmpty()) {
         set.add(mc.player.getBlockPos());
      }

      return set;
   }

   public boolean isSurroundMaterial(ItemStack stack) {
      return stack != null && stack.getItem() instanceof BlockItem blockItem
         ? blockItem.getBlock() == Blocks.OBSIDIAN
            || blockItem.getBlock() == Blocks.CRYING_OBSIDIAN
            || blockItem.getBlock() == Blocks.ENDER_CHEST
            || blockItem.getBlock() == Blocks.TRIAL_SPAWNER
            || blockItem.getBlock() == Blocks.REINFORCED_DEEPSLATE
            || blockItem.getBlock() == Blocks.BEDROCK
         : false;
   }

   private RotateMode13 getRotateMode() {
      if (this.rotateModeSetting.getValue() != RotateMode13.DEFAULT) {
         return (RotateMode13)this.rotateModeSetting.getValue();
      } else {
         AntiCheatModule antiCheatModule = AntiCheatModule.getInstance();
         if (antiCheatModule == null) {
            return RotateMode13.NONE;
         } else {
            return switch (RotateModeSwitchMap6.intArray[((RotateMode)antiCheatModule.rotateModeSetting.getValue()).ordinal()]) {
               case 1 -> RotateMode13.SMOOTH;
               case 2 -> RotateMode13.ONTICK;
               case 3 -> RotateMode13.C06;
               case 4 -> RotateMode13.NONE;
               default -> throw new MatchException(null, null);
            };
         }
      }
   }

   private SwitchMode resolveSwitchMode() {
      if (this.switchModeSetting.getValue() != SwitchMode7.DEFAULT) {
         return ((SwitchMode7)this.switchModeSetting.getValue()).toSwitchMode();
      } else {
         AntiCheatModule antiCheatModule = AntiCheatModule.getInstance();
         return antiCheatModule == null ? SwitchMode.NONE : (SwitchMode)antiCheatModule.switchModeSetting.getValue();
      }
   }

   private void swingHand(Hand param1) {
      // $VF: Couldn't be decompiled
      // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
      // java.lang.IndexOutOfBoundsException: Index 1 out of bounds for length 0
      //   at java.base/jdk.internal.util.Preconditions.outOfBounds(Preconditions.java:100)
      //   at java.base/jdk.internal.util.Preconditions.outOfBoundsCheckIndex(Preconditions.java:106)
      //   at java.base/jdk.internal.util.Preconditions.checkIndex(Preconditions.java:302)
      //   at java.base/java.util.Objects.checkIndex(Objects.java:385)
      //   at java.base/java.util.ArrayList.get(ArrayList.java:427)
      //   at org.jetbrains.java.decompiler.modules.decompiler.SwitchHelper.simplifyNewEnumSwitch(SwitchHelper.java:337)
      //   at org.jetbrains.java.decompiler.modules.decompiler.SwitchHelper.simplify(SwitchHelper.java:41)
      //   at org.jetbrains.java.decompiler.modules.decompiler.SwitchHelper.simplifySwitches(SwitchHelper.java:30)
      //   at org.jetbrains.java.decompiler.modules.decompiler.SwitchHelper.simplifySwitches(SwitchHelper.java:34)
      //   at org.jetbrains.java.decompiler.modules.decompiler.SwitchHelper.simplifySwitches(SwitchHelper.java:34)
      //   at org.jetbrains.java.decompiler.modules.decompiler.SwitchHelper.simplifySwitches(SwitchHelper.java:34)
      //   at org.jetbrains.java.decompiler.main.rels.MethodProcessor.codeToJava(MethodProcessor.java:376)
      //
      // Bytecode:
      // 00: bipush 0
      // 01: pop
      // 02: getstatic lalahack/SurroundModule.mc Lnet/minecraft/MinecraftClient;
      // 05: getfield net/minecraft/MinecraftClient.player Lnet/minecraft/ClientPlayerEntity;
      // 08: ifnonnull 0c
      // 0b: return
      // 0c: aload 0
      // 0d: getfield lalahack/SurroundModule.swingSetting Llalahack/Setting;
      // 10: invokevirtual lalahack/Setting.getValue ()Ljava/lang/Object;
      // 13: checkcast lalahack/SwingMode5
      // 16: invokevirtual lalahack/SwingMode5.ordinal ()I
      // 19: tableswitch 113 0 4 103 38 53 68 35
      // 3c: goto 8a
      // 3f: getstatic lalahack/SurroundModule.mc Lnet/minecraft/MinecraftClient;
      // 42: getfield net/minecraft/MinecraftClient.player Lnet/minecraft/ClientPlayerEntity;
      // 45: getstatic net/minecraft/Hand.MAIN_HAND Lnet/minecraft/Hand;
      // 48: invokevirtual net/minecraft/ClientPlayerEntity.swingHand (Lnet/minecraft/Hand;)V
      // 4b: goto 8a
      // 4e: getstatic lalahack/SurroundModule.mc Lnet/minecraft/MinecraftClient;
      // 51: getfield net/minecraft/MinecraftClient.player Lnet/minecraft/ClientPlayerEntity;
      // 54: getstatic net/minecraft/Hand.OFF_HAND Lnet/minecraft/Hand;
      // 57: invokevirtual net/minecraft/ClientPlayerEntity.swingHand (Lnet/minecraft/Hand;)V
      // 5a: goto 8a
      // 5d: getstatic lalahack/SurroundModule.mc Lnet/minecraft/MinecraftClient;
      // 60: getfield net/minecraft/MinecraftClient.player Lnet/minecraft/ClientPlayerEntity;
      // 63: getfield net/minecraft/ClientPlayerEntity.networkHandler Lnet/minecraft/ClientPlayNetworkHandler;
      // 66: ifnull 8a
      // 69: getstatic lalahack/SurroundModule.mc Lnet/minecraft/MinecraftClient;
      // 6c: getfield net/minecraft/MinecraftClient.player Lnet/minecraft/ClientPlayerEntity;
      // 6f: getfield net/minecraft/ClientPlayerEntity.networkHandler Lnet/minecraft/ClientPlayNetworkHandler;
      // 72: new net/minecraft/HandSwingC2SPacket
      // 75: dup
      // 76: aload 1
      // 77: invokespecial net/minecraft/HandSwingC2SPacket.<init> (Lnet/minecraft/Hand;)V
      // 7a: invokevirtual net/minecraft/ClientPlayNetworkHandler.sendPacket (Lnet/minecraft/Packet;)V
      // 7d: goto 8a
      // 80: getstatic lalahack/SurroundModule.mc Lnet/minecraft/MinecraftClient;
      // 83: getfield net/minecraft/MinecraftClient.player Lnet/minecraft/ClientPlayerEntity;
      // 86: aload 1
      // 87: invokevirtual net/minecraft/ClientPlayerEntity.swingHand (Lnet/minecraft/Hand;)V
      // 8a: return
   }
}
