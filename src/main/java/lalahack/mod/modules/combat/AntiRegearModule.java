package lalahack.mod.modules.combat;

import bichi.event.system.Subscribe;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.util.Hand;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.screen.ShulkerBoxScreenHandler;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.block.ShulkerBoxBlock;
import net.minecraft.network.packet.c2s.play.PlayerInteractBlockC2SPacket;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.client.util.InputUtil.Key;
import net.minecraft.client.util.InputUtil.Type;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.registry.entry.RegistryEntry.Reference;
import net.minecraft.registry.Registries;
import net.minecraft.component.DataComponentTypes;
import org.lwjgl.glfw.GLFW;
import lalahack.api.events.base.UpdateClock;
import lalahack.api.events.lifecycle.ClientTickEvent;
import lalahack.api.events.lifecycle.PreTickEvent;
import lalahack.api.events.world.PacketSendEvent;
import lalahack.mod.commands.base.Command;
import lalahack.mod.modules.player.SpeedMineModule;
import lalahack.mod.modules.support.Module;
import lalahack.mod.settings.enums.combat.placement.MineAction;
import lalahack.mod.settings.enums.lifecycle.DirectionSwitchMap3;
import lalahack.mod.settings.enums.ui.Category;
import lalahack.util.domain.movement.AimRotation;
import lalahack.util.misc.render.LhColors;
import lalahack.util.misc.support.CameraView;
import lalahack.util.misc.support.SilentMode;
import lalahack.util.misc.support.SlotPriorityPair;
import lalahack.util.types.helpers.StopwatchTimer;
import lalahack.util.types.settings.Setting;
public class AntiRegearModule extends Module {
   public static AntiRegearModule INSTANCE;
   public final Setting<MineAction> modeSetting = this.addEnum("Mode", MineAction.Throw);
   public final Setting<CameraView> throwDirSetting = this.addEnum("ThrowDir", CameraView.VIEW);
   public final Setting<UpdateClock> calcModeSetting = this.addEnum("CalcMode", UpdateClock.FRAME);
   public final Setting<SilentMode> rotateSetting = this.addEnum("Rotate", SilentMode.SILENT);
   public final Setting<Double> rangeSetting = this.addNumber("Range", 5.0, 2.0, 6.0, 0.1);
   public final Setting<Double> safeRangeSetting = this.addNumber("SafeRange", 1.0, 0.0, 6.0, 0.1);
   public final Setting<Double> enemyRangeSetting = this.addNumber("EnemyRange", 10.0, 3.0, 20.0, 0.5);
   public final Setting<Integer> stealThresholdSetting = this.addNumber("StealThreshold", 13, 0, 5000, 50);
   public final Setting<Boolean> eatPauseSetting = this.addBoolean("EatPause", true);
   public final Setting<Double> pauseHealthSetting = this.addNumber("PauseHealth", -1.0, -1.0, 36.0, 0.5);
   public final Setting<Boolean> protectSelfSetting = this.addBoolean("ProtectSelf", true);
   public final Setting<Long> protectTimeSetting = this.addNumber("ProtectTime", 4000L, 0L, 15000L, 100L);
   public final Setting<Boolean> protectFriendSetting = this.addBoolean("ProtectFriend", true);
   private static final Vec3d[] vec = new Vec3d[]{
      Vec3d.ZERO,
      new Vec3d(0.18, 0.0, 0.0),
      new Vec3d(-0.18, 0.0, 0.0),
      new Vec3d(0.0, 0.18, 0.0),
      new Vec3d(0.0, -0.18, 0.0),
      new Vec3d(0.0, 0.0, 0.18),
      new Vec3d(0.0, 0.0, -0.18)
   };
   private final Map<Integer, Item> mapValue = new HashMap<>();
   private final Set setValue = ConcurrentHashMap.newKeySet();
   private final Set placedShulkerPositions = ConcurrentHashMap.newKeySet();
   private final StopwatchTimer stopwatch = new StopwatchTimer();
   private final StopwatchTimer containerStopwatch = new StopwatchTimer();
   private BlockPos blockPos;
   private boolean flagValue;
   private boolean busyInInventory;
   private boolean itemsMissing;
   public boolean regearRunning;
   private long timeValue;
   private long lastFrameTick = 0L;

   public AntiRegearModule() {
      super("AntiRegear", "Instantly destroys or loots enemy supply boxes.", Category.COMBAT);
      INSTANCE = this;
      this.stealThresholdSetting.setVisibility(this::stealThresholdVisibility);
      this.pauseHealthSetting.setParent(this.eatPauseSetting);
      this.pauseHealthSetting.setDescription("-1 pauses whenever eating; otherwise pauses while eating below this health (excluding absorption).");
   }

   public static boolean isAntiRegearActive() {
      return INSTANCE != null && INSTANCE.isEnabled() && INSTANCE.regearRunning;
   }

   public static boolean isRunning() {
      return INSTANCE != null && INSTANCE.isEnabled() && INSTANCE.regearRunning;
   }

   @Override
   public void onEnable() {
      this.clearCaches();
      if (this.modeSetting.getValue() == MineAction.StealMine && !this.selectKit()) {
         Command.notifyFormatted("{red} [AntiRegear] AutoRegear Kit not found!", LhColors.errorMessageKey);
      }
   }

   @Override
   public void onDisable() {
      if (this.flagValue) {
         this.tickEat();
      }

      this.clearCaches();
   }

   @Subscribe
   public void onPacketSend(PacketSendEvent event) {
      if (!isNotInGame()) {
         if (event.getPacket() instanceof PlayerInteractBlockC2SPacket playerInteractBlockC2SPacket && this.isHoldingShulker(playerInteractBlockC2SPacket.getHand())) {
            BlockHitResult hit = playerInteractBlockC2SPacket.getBlockHitResult();
            BlockPos pos = mc.world.getBlockState(hit.getBlockPos()).isReplaceable()
               ? hit.getBlockPos()
               : hit.getBlockPos().offset(hit.getSide());
            this.placedShulkerPositions.add(pos.toImmutable());
         }
      }
   }

   @Subscribe
   public void onPreTick(PreTickEvent now) {
      if (this.calcModeSetting.getValue() == UpdateClock.FRAME) {
         if (!isNotInGame() && mc.interactionManager != null) {
            long now2 = System.currentTimeMillis();
            if (now2 - this.lastFrameTick >= 2L) {
               this.lastFrameTick = now2;
               this.tickMain();
            }
         }
      }
   }

   @Subscribe
   public void onClientTick(ClientTickEvent event) {
      if (this.calcModeSetting.getValue() == UpdateClock.TICK) {
         if (!isNotInGame() && mc.interactionManager != null) {
            this.tickMain();
         }
      }
   }

   private void tickMain() {
      if (this.busyInInventory) {
         this.tickFood();
      } else if (this.isEatingPaused()) {
         this.tickFood();
      } else if ((Boolean)this.protectSelfSetting.getValue() && this.isAutoRegearRunning()) {
         this.tickFood();
      } else if (this.flagValue) {
         this.regearRunning = true;
         if (mc.player.currentScreenHandler instanceof ShulkerBoxScreenHandler) {
            this.tickShulkerScreen(mc.player.currentScreenHandler);
         } else if (this.containerStopwatch.hasElapsed(2000L)) {
            this.resetState();
         }
      } else if (mc.currentScreen == null && mc.player.currentScreenHandler == mc.player.playerScreenHandler) {
         BlockPos pos = this.findPlacePos();
         if (pos != null) {
            if (this.modeSetting.getValue() != MineAction.Throw || this.hasNearbyEnemy()) {
               this.blockPos = pos;
               this.openShulkerAt(pos);
            }
         }
      }
   }

   private void openShulkerAt(BlockPos pos) {
      BlockHitResult hit2 = this.raycastTo(pos);
      if (hit2 == null) {
         hit2 = new BlockHitResult(Vec3d.ofCenter(pos).add(0.0, 0.5, 0.0), Direction.UP, pos, false);
      }

      BlockHitResult hit = hit2;
      Runnable action = () -> this.openShulker(hit);
      if (this.rotateSetting.getValue() == SilentMode.SILENT && lalahack.LaLaHack.rotationManager != null) {
         lalahack.LaLaHack.rotationManager.requestSilentRotation(AimRotation.fromVec(hit2.getPos()), action);
      } else {
         action.run();
      }
   }

   private void tickShulkerScreen(ScreenHandler handler) {
      if (this.hasTargetItems(handler)) {
         if (this.itemsMissing || this.containerStopwatch.hasElapsed(1000L)) {
            this.tickPlace(this.blockPos);
         }
      } else {
         this.itemsMissing = true;
         long time = AutoRegearModule.INSTANCE != null ? (Long)AutoRegearModule.INSTANCE.regearDelaySetting.getValue() : 50L;
         if (this.stopwatch.hasElapsed(time)) {
            boolean flag = false;
            if (this.modeSetting.getValue() == MineAction.Throw) {
               flag = this.stealFromShulker(handler);
            } else if (this.modeSetting.getValue() == MineAction.StealMine && this.getSlotScore() >= (Integer)this.stealThresholdSetting.getValue()) {
               flag = this.needsMoreItems(handler);
            }

            this.stopwatch.reset();
            if (!flag || this.hasTargetItems(handler)) {
               this.tickPlace(this.blockPos);
            }
         }
      }
   }

   private boolean stealFromShulker(ScreenHandler list) {
      ArrayList<SlotPriorityPair> list2 = new ArrayList<>();
      int size = Math.min(27, list.slots.size());

      for (int i = 0; i < size; i++) {
         ItemStack stack = list.getSlot(i).getStack();
         if (!stack.isEmpty()) {
            list2.add(new SlotPriorityPair(i, this.getItemPriority(stack)));
         }
      }

      if (list2.isEmpty()) {
         return false;
      } else {
         list2.sort(Comparator.comparingInt(AntiRegearModule::getSlotPriority));
         int index = AutoRegearModule.INSTANCE != null ? (Integer)AutoRegearModule.INSTANCE.perActionSetting.getValue() : 4;
         int[] values = new int[]{0};
         Runnable action = () -> this.throwSlots(list2, values, index, list);
         if (this.throwDirSetting.getValue() == CameraView.FEET && lalahack.LaLaHack.rotationManager != null) {
            lalahack.LaLaHack.rotationManager.requestSilentRotation(AimRotation.fromVec(mc.player.getEntityPos()), action);
         } else {
            action.run();
         }

         return true;
      }
   }

   private boolean needsMoreItems(ScreenHandler handler) {
      int index = AutoRegearModule.INSTANCE != null ? (Integer)AutoRegearModule.INSTANCE.perActionSetting.getValue() : 2;
      int count = 0;

      for (int i = 0; i < index && this.hasMissingKitItem(handler); i++) {
         count++;
      }

      return count > 0;
   }

   private boolean hasMissingKitItem(ScreenHandler handler) {

      for (Entry entry : this.mapValue.entrySet()) {
         int index = (Integer)entry.getKey();
         Item item = (Item)entry.getValue();
         if (index >= 0 && index < 36 && item != Items.AIR) {
            int index2 = hotbarToSlot(index);
            ItemStack stack = handler.getSlot(index2).getStack();
            if (!isSameItem(stack.getItem(), item) || stack.isStackable() && stack.getCount() < stack.getMaxCount()) {
               int index3 = this.findSlotWith(handler, item);
               if (index3 != -1) {
                  this.clickSlot(handler, index3, 0, SlotActionType.PICKUP);
                  this.clickSlot(handler, index2, 0, SlotActionType.PICKUP);
                  if (!handler.getCursorStack().isEmpty()) {
                     this.clickSlot(handler, index3, 0, SlotActionType.PICKUP);
                  }

                  return true;
               }
            }
         }
      }

      return false;
   }

   private void tickPlace(BlockPos pos) {
      if (this.flagValue) {
         this.tickEat();
      }

      if (pos != null && this.isShulkerAt(pos)) {
         this.setValue.add(pos.toImmutable());
         if (SpeedMineModule.INSTANCE != null && SpeedMineModule.INSTANCE.isEnabled()) {
            SpeedMineModule.INSTANCE.damageBlock(pos);
         } else if (mc.interactionManager != null) {
            mc.interactionManager.attackBlock(pos, Direction.UP);
         }
      }

      this.resetState();
   }

   private BlockPos findPlacePos() {
      BlockPos pos = mc.player.getBlockPos();
      int index = (int)Math.ceil((Double)this.rangeSetting.getValue());
      double value = (Double)this.rangeSetting.getValue() * (Double)this.rangeSetting.getValue();
      double value2 = (Double)this.safeRangeSetting.getValue() * (Double)this.safeRangeSetting.getValue();
      BlockPos pos2 = null;
      double value3 = value;

      for (int i = -index; i <= index; i++) {
         for (int j = -index; j <= index; j++) {
            for (int k = -index; k <= index; k++) {
               BlockPos pos3 = pos.add(i, j, k);
               if (this.isShulkerAt(pos3)
                  && !this.setValue.contains(pos3)
                  && !this.placedShulkerPositions.contains(pos3)
                  && mc.world.getBlockState(pos3.up()).isReplaceable()
                  && (AutoRegearModule.INSTANCE == null || !pos3.equals(AutoRegearModule.INSTANCE.blockPos))
                  && (!(Boolean)this.protectFriendSetting.getValue() || !this.isFriendNear(pos3))) {
                  double value4 = mc.player.squaredDistanceTo(Vec3d.ofCenter(pos3));
                  if (!(value4 < value2) && value4 <= value3) {
                     value3 = value4;
                     pos2 = pos3.toImmutable();
                  }
               }
            }
         }
      }

      return pos2;
   }

   private BlockHitResult raycastTo(BlockPos pos) {
      Vec3d vec2 = mc.player.getEyePos();
      BlockHitResult hit = null;
      BlockHitResult hit2 = null;
      double value = 1.7976931348623157E308;
      double value2 = 1.7976931348623157E308;

      for (Direction dir : Direction.values()) {
         Vec3d vec3 = Vec3d.ofCenter(pos)
            .add((double)dir.getOffsetX() * 0.5, (double)dir.getOffsetY() * 0.5, (double)dir.getOffsetZ() * 0.5);

         for (Vec3d vec5 : vec) {
            Vec3d vec4 = this.getHitVec(vec3.add(vec5), pos, dir);
            double value3 = vec2.squaredDistanceTo(vec4);
            boolean flag = this.hasLineOfSight(pos, dir, vec4);
            BlockHitResult hit3 = new BlockHitResult(vec4, dir, pos, false);
            if (flag) {
               if (value3 < value) {
                  value = value3;
                  hit = hit3;
               }
            } else if (value3 < value2) {
               value2 = value3;
               hit2 = hit3;
            }
         }
      }

      return hit != null ? hit : hit2;
   }

   private Vec3d getHitVec(Vec3d vec, BlockPos pos, Direction dir) {
      double value = (double)pos.getX() + 0.08;
      double value2 = (double)pos.getX() + 0.92;
      double value3 = (double)pos.getY() + 0.08;
      double value4 = (double)pos.getY() + 0.92;
      double value5 = (double)pos.getZ() + 0.08;
      double value6 = (double)pos.getZ() + 0.92;
      double value7 = MathHelper.clamp(vec.x, value, value2);
      double value8 = MathHelper.clamp(vec.y, value3, value4);
      double value9 = MathHelper.clamp(vec.z, value5, value6);

      return switch (DirectionSwitchMap3.intArray[dir.ordinal()]) {
         case 1 -> new Vec3d(value7, (double)pos.getY(), value9);
         case 2 -> new Vec3d(value7, (double)pos.getY() + 1.0, value9);
         case 3 -> new Vec3d(value7, value8, (double)pos.getZ());
         case 4 -> new Vec3d(value7, value8, (double)pos.getZ() + 1.0);
         case 5 -> new Vec3d((double)pos.getX(), value8, value9);
         case 6 -> new Vec3d((double)pos.getX() + 1.0, value8, value9);
         default -> throw new MatchException(null, null);
      };
   }

   private boolean hasLineOfSight(BlockPos pos, Direction dir, Vec3d vec) {
      if (mc.world != null && mc.player != null) {
         RaycastContext raycastContext = new RaycastContext(mc.player.getEyePos(), vec, net.minecraft.world.RaycastContext.ShapeType.COLLIDER, net.minecraft.world.RaycastContext.FluidHandling.NONE, mc.player);
         BlockHitResult hit = mc.world.raycast(raycastContext);
         return hit.getType() == HitResult.Type.BLOCK && hit.getBlockPos().equals(pos) && hit.getSide() == dir;
      } else {
         return false;
      }
   }

   private int getItemPriority(ItemStack stack) {
      if (stack.getItem() == Items.TOTEM_OF_UNDYING) {
         return 1;
      } else if (stack.getItem() == Items.ENDER_PEARL) {
         return 2;
      } else if (stack.getItem() == Items.OBSIDIAN) {
         return 3;
      } else if (stack.getItem() == Items.END_CRYSTAL) {
         return 4;
      } else {
         return stack.getItem() != Items.GOLDEN_APPLE && stack.getItem() != Items.ENCHANTED_GOLDEN_APPLE ? 10 : 5;
      }
   }

   private void tickFood() {
      if (this.flagValue) {
         if (mc.player != null && mc.player.currentScreenHandler == mc.player.playerScreenHandler && !this.containerStopwatch.hasElapsed(2000L)) {
            this.busyInInventory = true;
            return;
         }

         this.tickEat();
      }

      this.resetState();
   }

   private void resetState() {
      this.blockPos = null;
      this.flagValue = false;
      this.regearRunning = false;
      this.busyInInventory = false;
      this.itemsMissing = false;
   }

   private void clearCaches() {
      this.mapValue.clear();
      this.setValue.clear();
      this.placedShulkerPositions.clear();
      this.resetState();
   }

   private void tickEat() {
      if (this.flagValue && mc.player != null && mc.player.currentScreenHandler instanceof ShulkerBoxScreenHandler) {
         mc.player.closeHandledScreen();
      }
   }

   private boolean isEatingPaused() {
      if (!(Boolean)this.eatPauseSetting.getValue()) {
         return false;
      } else {
         double value = (Double)this.pauseHealthSetting.getValue();
         if (value != -1.0 && (double)mc.player.getHealth() >= value) {
            return false;
         } else if (mc.player.isUsingItem() && mc.player.getActiveItem().contains(DataComponentTypes.FOOD)) {
            return true;
         } else if (!mc.player.getMainHandStack().contains(DataComponentTypes.FOOD)
            && !mc.player.getOffHandStack().contains(DataComponentTypes.FOOD)) {
            return false;
         } else if (mc.options.useKey.isPressed()) {
            return true;
         } else {
            net.minecraft.client.util.InputUtil.Key key = KeyBindingHelper.getBoundKeyOf(mc.options.useKey);
            long time = mc.getWindow().getHandle();
            return key.getCategory() == net.minecraft.client.util.InputUtil.Type.MOUSE
               ? GLFW.glfwGetMouseButton(time, key.getCode()) == 1
               : key.getCategory() == net.minecraft.client.util.InputUtil.Type.KEYSYM && key.getCode() != -1 && GLFW.glfwGetKey(time, key.getCode()) == 1;
         }
      }
   }

   private boolean hasTargetItems(ScreenHandler handler) {
      int size = Math.min(27, handler.slots.size());

      for (int i = 0; i < size; i++) {
         if (!handler.getSlot(i).getStack().isEmpty()) {
            return false;
         }
      }

      return true;
   }

   private boolean isShulkerAt(BlockPos pos) {
      return pos != null && mc.world.getBlockState(pos).getBlock() instanceof ShulkerBoxBlock;
   }

   private boolean isHoldingShulker(Hand hand) {
      ItemStack stack = mc.player.getStackInHand(hand);
      if (stack.getItem() instanceof BlockItem blockItem && blockItem.getBlock() instanceof ShulkerBoxBlock) {
         return true;
      }

      return false;
   }

   private void clickSlot(ScreenHandler handler, int index, int index2, SlotActionType slotActionType) {
      mc.interactionManager.clickSlot(handler.syncId, index, index2, slotActionType, mc.player);
   }

   private boolean hasNearbyEnemy() {

      for (PlayerEntity player : mc.world.getPlayers()) {
         if (player != mc.player
            && player.isAlive()
            && (lalahack.LaLaHack.friendManager == null || !lalahack.LaLaHack.friendManager.isFriend(player))
            && mc.player.squaredDistanceTo(player) <= (Double)this.enemyRangeSetting.getValue() * (Double)this.enemyRangeSetting.getValue()) {
            return true;
         }
      }

      return false;
   }

   private boolean isFriendNear(BlockPos pos) {
      if (lalahack.LaLaHack.friendManager == null) {
         return false;
      } else {
         for (PlayerEntity player : mc.world.getPlayers()) {
            if (player != mc.player
               && player.isAlive()
               && lalahack.LaLaHack.friendManager.isFriend(player)
               && player.squaredDistanceTo(Vec3d.ofCenter(pos)) <= 16.0) {
               return true;
            }
         }

         return false;
      }
   }

   private boolean isAutoRegearRunning() {
      if (AutoRegearModule.INSTANCE == null) {
         return false;
      } else {
         boolean flag = AutoRegearModule.INSTANCE.isEnabled() && AutoRegearModule.INSTANCE.blockPos != null;
         if (flag) {
            this.timeValue = System.currentTimeMillis();
            return true;
         } else {
            return System.currentTimeMillis() - this.timeValue < (Long)this.protectTimeSetting.getValue();
         }
      }
   }

   private int findSlotWith(ScreenHandler handler, Item item) {
      for (int i = 0; i < 27; i++) {
         if (isSameItem(handler.getSlot(i).getStack().getItem(), item)) {
            return i;
         }
      }

      return -1;
   }

   private static int hotbarToSlot(int index) {
      return index < 9 ? 54 + index : 27 + index - 9;
   }

   private static boolean isSameItem(Item item, Item item2) {
      return item == item2
         ? true
         : (item == Items.PISTON || item == Items.STICKY_PISTON) && (item2 == Items.PISTON || item2 == Items.STICKY_PISTON);
   }

   private boolean selectKit() {
      this.mapValue.clear();
      String text = AutoRegearModule.INSTANCE != null ? (String)AutoRegearModule.INSTANCE.kitNameSetting.getValue() : "default";
      Path path = AutoRegearModule.resolveKitPath(text);
      if (path != null && Files.isRegularFile(path)) {
         try {
            boolean flag;
            try (BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(Files.newInputStream(path), StandardCharsets.UTF_8))) {
               String text2;
               while ((text2 = bufferedReader.readLine()) != null) {
                  String[] names = text2.split(":");
                  if (names.length >= 3) {
                     int index = Integer.parseInt(names[0].trim());
                     if (index >= 0 && index <= 39) {
                        Identifier id = Identifier.of(names[1].trim() + ":" + names[2].trim());
                        Item item = Registries.ITEM.getEntry(id).<Item>map(net.minecraft.registry.entry.RegistryEntry.Reference::value).orElse(Items.AIR);
                        if (item != Items.AIR) {
                           this.mapValue.put(index, item);
                        }
                     }
                  }
               }

               flag = !this.mapValue.isEmpty();
            }

            return flag;
         } catch (Exception cause) {
            return false;
         }
      } else {
         return false;
      }
   }

   private int getSlotScore() {
      int count = 0;

      for (Entry entry : this.mapValue.entrySet()) {
         int index = (Integer)entry.getKey();
         Item item = (Item)entry.getValue();
         if (index >= 0 && index < 36 && item != Items.AIR) {
            ItemStack stack = mc.player.getInventory().getStack(index);
            if (!isSameItem(stack.getItem(), item)) {
               count++;
            }
         }
      }

      return count;
   }

   private void throwSlots(List<SlotPriorityPair> list, int[] values, int index, ScreenHandler handler) {

      for (SlotPriorityPair slotPriorityPair : list) {
         if (values[0] >= index) {
            break;
         }

         this.clickSlot(handler, slotPriorityPair.countValue, 1, SlotActionType.THROW);
         values[0]++;
      }
   }

   private static int getSlotPriority(SlotPriorityPair slotPriorityPair) {
      return slotPriorityPair.priority;
   }

   private void openShulker(BlockHitResult hit) {
      this.flagValue = true;
      this.regearRunning = true;
      this.busyInInventory = false;
      this.itemsMissing = false;
      this.containerStopwatch.reset();
      mc.interactionManager.interactBlock(mc.player, Hand.MAIN_HAND, hit);
      mc.player.swingHand(Hand.MAIN_HAND, false);
   }

   private boolean stealThresholdVisibility(Integer integer) {
      return this.modeSetting.getValue() == MineAction.StealMine;
   }
}
