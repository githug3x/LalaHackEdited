package lalahack.mod.modules.combat;

import bichi.event.system.Subscribe;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.function.BooleanSupplier;
import java.util.function.Predicate;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.util.Hand;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.screen.GenericContainerScreenHandler;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.screen.ShulkerBoxScreenHandler;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.block.EnderChestBlock;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Direction.Type;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.block.ShulkerBoxBlock;
import net.minecraft.block.BlockState;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.registry.entry.RegistryEntry.Reference;
import net.minecraft.registry.Registries;
import net.minecraft.component.type.ContainerComponent;
import net.minecraft.component.DataComponentTypes;
import lalahack.api.events.lifecycle.ClientTickEvent;
import lalahack.core.client.ConfigManager;
import lalahack.mod.commands.base.Command;
import lalahack.mod.modules.client.AntiCheatModule;
import lalahack.mod.modules.player.SpeedMineModule;
import lalahack.mod.modules.support.Module;
import lalahack.mod.settings.enums.combat.rotation.rotation_mode.RotateMode14;
import lalahack.mod.settings.enums.combat.rotation.switching.general.SwitchMode17;
import lalahack.mod.settings.enums.combat.rotation.switching.rotation.RotateModeSwitchMap3;
import lalahack.mod.settings.enums.ui.Category;
import lalahack.util.domain.common.game_state.RotateMode;
import lalahack.util.domain.movement.AimRotation;
import lalahack.util.domain.world.BlockUtil;
import lalahack.util.entity.combat.ShulkerPlaceTarget;
import lalahack.util.entity.world.RegearState;
import lalahack.util.misc.render.LhColors;
import lalahack.util.misc.support.SwingMode;
import lalahack.util.types.enums.SwitchMode;
import lalahack.util.types.enums.SwitchResult;
import lalahack.util.types.settings.Setting;
public class AutoRegearModule extends Module {
   public static AutoRegearModule INSTANCE;
   public final Setting<String> kitNameSetting = this.addString("KitName", "default");
   public final Setting<RotateMode14> rotateModeSetting = this.addEnum("RotateMode", RotateMode14.NONE);
   public final Setting<SwitchMode17> switchModeSetting = this.addEnum("SwitchMode", SwitchMode17.INVENTORY);
   public final Setting<SwingMode> swingSetting = this.addEnum("Swing", SwingMode.PACKET);
   public final Setting<Double> rangeSetting = this.addNumber("Range", 3.0, 1.0, 6.0, 0.1);
   public final Setting<Long> regearDelaySetting = this.addNumber("RegearDelay", 50L, 0L, 1000L, 10L);
   public final Setting<Integer> perActionSetting = this.addNumber("PerAction", 10, 1, 10, 1);
   public final Setting<Long> openDelaySetting = this.addNumber("OpenDelay", 200L, 0L, 500L, 10L);
   public final Setting<Long> placeDelaySetting = this.addNumber("PlaceDelay", 200L, 0L, 500L, 10L);
   public final Setting<Long> enderChestDelaySetting = this.addNumber("EnderChestDelay", 150L, 0L, 500L, 10L);
   public final Setting<Boolean> placeSetting = this.addBoolean("Place", true);
   public final Setting<Boolean> takeSetting = this.addBoolean("Take", true);
   public final Setting<Boolean> returnExtrasSetting = this.addBoolean("ReturnExtras", true);
   public final Setting<Boolean> regearArmorSetting = this.addBoolean("RegearArmor", true);
   public final Setting<Boolean> mineSetting = this.addBoolean("Mine", true);
   public final Setting<Boolean> autoDisableSetting = this.addBoolean("AutoDisable", true);
   public final Setting<Long> disableTimeSetting = this.addNumber("DisableTime", 500L, 0L, 2000L, 50L);
   public final Setting<Boolean> enderChestSetting = this.addBoolean("EnderChest", true);
   public final Setting<Boolean> smartSearchSetting = this.addBoolean("SmartSearch", true);
   public final Setting<Integer> armorCoinSetting = this.addNumber("ArmorCoin", 1, 1, 5000, 1);
   public final Setting<Integer> weaponCoinSetting = this.addNumber("WeaponCoin", 10, 1, 5000, 1);
   public final Setting<Integer> regearItemCoinSetting = this.addNumber("RegearItemCoin", 1, 1, 5000, 1);
   public final Setting<Boolean> silentDisplaySetting = this.addBoolean("SilentDisplay", true);
   public final Setting<Boolean> antiAntiRegearSetting = this.addBoolean("AntiAntiRegear", true);
   private RegearState regearState = RegearState.IDLE;
   public BlockPos blockPos;
   private BlockPos containerPos;
   private boolean flagValue;
   public boolean silentTriggered;
   private boolean actionLocked;
   private boolean containerOpenedByPlace;
   private long timeValue;
   private long lastOpenTime;
   private long lastPlaceTime;
   private long lastActionTime;
   private final Map<Integer, Item> mapValue = new HashMap<>();

   public AutoRegearModule() {
      super("AutoRegear", "Automatically regears from shulker boxes / ender chests.", Category.COMBAT);
      INSTANCE = this;
   }

   public static boolean shouldDisplaySilently() {
      if (INSTANCE == null || !INSTANCE.isEnabled() || !(Boolean)INSTANCE.silentDisplaySetting.getValue()) {
         return false;
      } else {
         return INSTANCE.silentTriggered
            ? true
            : mc.player != null
               && (
                  INSTANCE.regearState == RegearState.OPENING_SHULKER && mc.player.currentScreenHandler instanceof ShulkerBoxScreenHandler
                     || INSTANCE.regearState == RegearState.OPENING_ECHEST && mc.player.currentScreenHandler instanceof GenericContainerScreenHandler
               );
      }
   }

   public static boolean shouldShowProgress() {
      return INSTANCE != null && INSTANCE.isEnabled() && INSTANCE.silentDisplaySetting.getValue() ? shouldDisplaySilently() || INSTANCE.containerOpenedByPlace : false;
   }

   public boolean isRunning() {
      return this.isEnabled() && this.regearState != RegearState.IDLE && this.regearState != RegearState.DONE;
   }

   public static Path getKitDir() {
      return FabricLoader.getInstance().getGameDir().resolve("lalahack").resolve("kits");
   }

   public static Path resolveKitPath(String text) {
      return text != null && text.matches("[\\p{L}\\p{N}_-]+") ? getKitDir().resolve(text + ".kit").normalize() : null;
   }

   @Override
   public void onEnable() {
      this.resetState();
      if ((Boolean)this.takeSetting.getValue() && !this.loadKit((String)this.kitNameSetting.getValue())) {
         Command.notify("{red} [AutoRegear] Failed to load kit: %s.kit", LhColors.errorMessageKey, new Object[]{this.kitNameSetting.getValue()});
         this.syncState();
      } else if (!isNotInGame()) {
         BlockPos pos = this.findShulkerBox();
         if (pos != null) {
            this.blockPos = pos;
            this.regearState = RegearState.OPENING_SHULKER;
         }
      }
   }

   @Override
   public void onDisable() {
      if (lalahack.LaLaHack.rotationManager != null) {
         lalahack.LaLaHack.rotationManager.cancel(this);
      }

      if (lalahack.LaLaHack.itemSwitchManager != null) {
         lalahack.LaLaHack.itemSwitchManager.revertOwned(this);
      }

      this.resetState();
   }

   @Override
   public void fromJson(JsonElement element) {
      if (element != null && element.isJsonObject()) {
         JsonObject json = element.getAsJsonObject();

         for (Setting setting : this.getSettings()) {
            if (!"Enabled".equals(setting.getName())) {
               try {
                  JsonElement element2 = json.get(setting.getName());
                  if (element2 != null && !element2.isJsonNull()) {
                     ConfigManager.applyJsonToSetting(this, setting, element2);
                  }
               } catch (Throwable cause) {
                  lalahack.LaLaHack.LOGGER.error("Failed to load AutoRegear setting {}", setting.getName(), cause);
               }
            }
         }

         if (json.has("Enabled")) {
            boolean flag = json.get("Enabled").getAsBoolean();
            if (flag && !this.isEnabled()) {
               this.enableSilently();
            } else if (!flag && this.isEnabled()) {
               this.syncState();
            }
         }
      }
   }

   private void resetState() {
      this.regearState = RegearState.IDLE;
      this.blockPos = null;
      this.containerPos = null;
      this.flagValue = false;
      this.silentTriggered = false;
      this.actionLocked = false;
      this.containerOpenedByPlace = false;
      long now = System.currentTimeMillis();
      this.timeValue = now;
      this.lastOpenTime = now;
      this.lastPlaceTime = now;
      this.lastActionTime = now;
      this.mapValue.clear();
   }

   @Subscribe
   public void onClientTick(ClientTickEvent param1) {
      if (isNotInGame() || mc.interactionManager == null) return;
      switch (this.regearState.ordinal()) {
         case 0 -> this.tickPlaceShulker(); case 1 -> this.tickOpenShulker(); case 2 -> this.tickTakeFromShulker();
         case 3 -> this.tickAwaitShulkerScreen(); case 4 -> this.tickPlaceEnderChest(); case 5 -> this.tickTakeFromEnderChest();
         case 6 -> this.tickAwaitEnderChest(); case 7 -> this.syncState(); default -> {}
      }
   }

   private void tickPlaceShulker() {
      BlockPos pos = this.findShulkerBox();
      if (pos != null) {
         this.blockPos = pos;
         this.regearState = RegearState.OPENING_SHULKER;
      } else if ((Boolean)this.placeSetting.getValue() && this.findShulkerInHotbar() != -1) {
         this.regearState = RegearState.PLACING_SHULKER;
      } else {
         if ((Boolean)this.enderChestSetting.getValue()) {
            BlockPos pos2 = this.findEnderChest();
            if (pos2 != null) {
               this.blockPos = pos2;
               this.containerPos = pos2;
               this.regearState = RegearState.OPENING_ECHEST;
               return;
            }

            if ((Boolean)this.placeSetting.getValue() && this.findItemInInventory(Items.ENDER_CHEST) != -1) {
               this.regearState = RegearState.PLACING_ECHEST;
               return;
            }
         }

         if ((Boolean)this.autoDisableSetting.getValue()) {
            this.syncState();
         }
      }
   }

   private void tickOpenShulker() {
      if (!this.actionLocked && this.elapsedSince(this.lastPlaceTime) >= (Long)this.placeDelaySetting.getValue()) {
         BlockPos pos = this.findShulkerBox();
         if (pos != null) {
            this.blockPos = pos;
            this.regearState = RegearState.OPENING_SHULKER;
         } else if (this.findShulkerInHotbar() == -1) {
            this.regearState = RegearState.IDLE;
         } else {
            ShulkerPlaceTarget shulkerPlaceTarget = this.findShulkerPlaceTarget();
            if (shulkerPlaceTarget != null) {
               this.tryPlaceBlock(shulkerPlaceTarget.getBlockPos(), shulkerPlaceTarget.getDirection(), this::isShulkerBox, () -> this.onShulkerPlaced(shulkerPlaceTarget));
            }
         }
      }
   }

   private void tickTakeFromShulker() {
      if (mc.player.currentScreenHandler instanceof ShulkerBoxScreenHandler) {
         this.silentTriggered = (Boolean)this.silentDisplaySetting.getValue();
         this.containerOpenedByPlace = false;
         this.containerPos = this.blockPos;
         this.regearState = RegearState.INSIDE_SHULKER;
      } else {
         this.containerOpenedByPlace = false;
         if (!this.actionLocked && this.elapsedSince(this.lastOpenTime) >= (Long)this.openDelaySetting.getValue() && this.blockPos != null) {
            BlockPos pos = this.blockPos;
            if (!this.isPlaceableSolid(pos)) {
               if ((Boolean)this.mineSetting.getValue() && mc.world.getBlockState(pos).getBlock() instanceof ShulkerBoxBlock) {
                  this.notifySpeedMine(pos);
               }

               this.blockPos = null;
               this.containerPos = null;
               this.regearState = RegearState.IDLE;
            } else {
               this.runPlaceAction(pos, () -> this.onShulkerOpened(pos), () -> this.isOpeningShulkerAt(pos));
            }
         }
      }
   }

   private void tickAwaitShulkerScreen() {
      if (!(mc.player.currentScreenHandler instanceof ShulkerBoxScreenHandler shulkerBoxScreenHandler)) {
         this.silentTriggered = false;
         this.flagValue = false;
         if ((Boolean)this.mineSetting.getValue()
            && this.containerPos != null
            && mc.world.getBlockState(this.containerPos).getBlock() instanceof ShulkerBoxBlock) {
            this.notifySpeedMine(this.containerPos);
         }

         this.containerPos = null;
         this.blockPos = null;
         this.lastPlaceTime = System.currentTimeMillis();
         this.regearState = this.autoDisableSetting.getValue() ? RegearState.DONE : RegearState.IDLE;
      } else {
         this.silentTriggered = (Boolean)this.silentDisplaySetting.getValue();
         if (!(Boolean)this.takeSetting.getValue()) {
            this.closeScreen();
            this.lastPlaceTime = System.currentTimeMillis();
            this.regearState = RegearState.DONE;
         } else if (this.elapsedSince(this.timeValue) >= (Long)this.regearDelaySetting.getValue()) {
            if ((Boolean)this.regearArmorSetting.getValue() && !this.flagValue) {
               if (this.hasArmorInShulker(shulkerBoxScreenHandler)) {
                  this.markTimer();
                  return;
               }

               this.flagValue = true;
            }

            boolean flag = false;

            for (int i = 0; i < this.perActionSetting.getValue(); i++) {
               boolean flag2 = (Boolean)this.returnExtrasSetting.getValue() && this.hasMatchingItemInShulker(shulkerBoxScreenHandler);
               if (!flag2) {
                  flag2 = this.hasRequiredItemInShulker(shulkerBoxScreenHandler);
               }

               if (!flag2) {
                  flag2 = this.hasKitItemInShulker(shulkerBoxScreenHandler);
               }

               if (!flag2) {
                  break;
               }

               flag = true;
            }

            if (flag) {
               this.markTimer();
            } else if ((Boolean)this.autoDisableSetting.getValue() && this.elapsedSince(this.lastActionTime) > (Long)this.disableTimeSetting.getValue()) {
               this.closeScreen();
               this.lastPlaceTime = System.currentTimeMillis();
            }
         }
      }
   }

   private void tickPlaceEnderChest() {
      if (!this.actionLocked && this.elapsedSince(this.lastPlaceTime) >= (Long)this.placeDelaySetting.getValue()) {
         BlockPos pos = this.findEnderChest();
         if (pos != null) {
            this.blockPos = pos;
            this.containerPos = pos;
            this.regearState = RegearState.OPENING_ECHEST;
         } else if (this.findItemInInventory(Items.ENDER_CHEST) == -1) {
            this.regearState = RegearState.IDLE;
         } else {
            BlockPos pos2 = this.findPlacePos();
            if (pos2 != null) {
               this.placeWithItem(pos2, AutoRegearModule::isEnderChestItem, () -> this.onEchestPlaced(pos2));
            }
         }
      }
   }

   private void tickTakeFromEnderChest() {
      if (mc.player.currentScreenHandler instanceof GenericContainerScreenHandler) {
         this.silentTriggered = (Boolean)this.silentDisplaySetting.getValue();
         this.containerOpenedByPlace = false;
         this.regearState = RegearState.INSIDE_ECHEST;
      } else {
         this.containerOpenedByPlace = false;
         if (!this.actionLocked && this.elapsedSince(this.lastOpenTime) >= (Long)this.openDelaySetting.getValue()) {
            BlockPos pos = this.blockPos;
            if (pos != null && mc.world.getBlockState(pos).getBlock() instanceof EnderChestBlock) {
               this.runPlaceAction(pos, () -> this.onEchestOpened(pos), () -> this.isOpeningEchestAt(pos));
            } else {
               BlockPos pos2 = this.findEnderChest();
               if (pos2 != null) {
                  this.blockPos = pos2;
                  this.containerPos = pos2;
               } else {
                  this.blockPos = null;
                  this.containerPos = null;
                  this.regearState = RegearState.IDLE;
               }
            }
         }
      }
   }

   private void tickAwaitEnderChest() {
      if (mc.player.currentScreenHandler instanceof GenericContainerScreenHandler genericContainerScreenHandler) {
         this.silentTriggered = (Boolean)this.silentDisplaySetting.getValue();
         if (this.elapsedSince(this.timeValue) >= (Long)this.enderChestDelaySetting.getValue()) {
            if (this.findShulkerInHotbar() != -1) {
               this.closeScreen();
               this.lastPlaceTime = System.currentTimeMillis();
            } else {
               int index = this.findEnderChestSlot(genericContainerScreenHandler);
               if (index != -1 && this.hasEmptySlot()) {
                  this.clickSlot(genericContainerScreenHandler.syncId, index, 0, SlotActionType.QUICK_MOVE);
                  this.markTimer();
               } else {
                  this.closeScreen();
                  this.regearState = RegearState.DONE;
               }
            }
         }
      } else {
         this.silentTriggered = false;
         this.regearState = this.findShulkerInHotbar() != -1 ? RegearState.PLACING_SHULKER : RegearState.DONE;
         if (this.regearState == RegearState.PLACING_SHULKER) {
            this.blockPos = null;
            this.containerPos = null;
         }
      }
   }

   private void placeWithItem(BlockPos pos, Predicate<ItemStack> predicate, Runnable action) {
      this.tryPlaceBlock(pos, BlockUtil.findDirection(pos, (Double)this.rangeSetting.getValue()), predicate, action);
   }

   private void tryPlaceBlock(BlockPos param1, Direction param2, Predicate<ItemStack> param3, Runnable param4) {
      if (this.actionLocked || !BlockUtil.isPlaceable(param1, true) || param2 == null) return;
      double range = this.rangeSetting.getValue();
      if (BlockUtil.findDirection(param1, range) != param2) return;
      Vec3d hit = BlockUtil.getPlacementVec(param1, param2);
      if (mc.player.getEyePos().squaredDistanceTo(hit) > range * range) return;
      this.actionLocked = true;
      Runnable action = () -> this.tryPlaceItemAndRun(param1, param2, param3, param4);
      switch (this.getRotateMode().ordinal()) {
         case 0, 1 -> action.run();
         case 4 -> lalahack.LaLaHack.rotationManager.rotateOnTick(AimRotation.fromVec(hit), 8, action);
         case 2, 3 -> lalahack.LaLaHack.rotationManager.rotate(AimRotation.fromVec(hit), 8, action, (this.getRotateMode() == RotateMode14.SMOOTH ? RotateMode.SMOOTH : RotateMode.ONTICK), this, this::isEnabled);
         default -> {}
      }
   }

   private void runPlaceAction(BlockPos param1, Runnable param2, BooleanSupplier param3) {
      if (this.actionLocked || param1 == null) return;
      this.actionLocked = true;
      Runnable action = () -> this.rotateThenExecute(param3, param2);
      switch (this.getRotateMode().ordinal()) {
         case 0, 1 -> action.run();
         case 4 -> lalahack.LaLaHack.rotationManager.rotateOnTick(AimRotation.fromVec(Vec3d.ofCenter(param1)), 8, action);
         case 2, 3 -> lalahack.LaLaHack.rotationManager.rotate(AimRotation.fromVec(Vec3d.ofCenter(param1)), 8, action, (this.getRotateMode() == RotateMode14.SMOOTH ? RotateMode.SMOOTH : RotateMode.ONTICK), this, this::isEnabled);
         default -> {}
      }
   }

   private void afterPlace(BlockPos pos) {
      if (mc.interactionManager != null && mc.player != null) {
         this.containerOpenedByPlace = (Boolean)this.silentDisplaySetting.getValue();
         Vec3d vec = Vec3d.ofCenter(pos).add(0.0, 0.5, 0.0);
         Direction dir = mc.world.getBlockState(pos.up()).isAir() ? Direction.UP : Direction.NORTH;
         if (dir == Direction.NORTH) {
            vec = Vec3d.ofCenter(pos);
         }

         mc.interactionManager.interactBlock(mc.player, Hand.MAIN_HAND, new BlockHitResult(vec, dir, pos, false));
         this.swingHand(Hand.MAIN_HAND);
      }
   }

   private void notifySpeedMine(BlockPos pos) {
      if (SpeedMineModule.INSTANCE != null && SpeedMineModule.INSTANCE.isEnabled()) {
         SpeedMineModule.INSTANCE.damageBlock(pos);
      } else if (mc.interactionManager != null) {
         mc.interactionManager.attackBlock(pos, Direction.UP);
      }
   }

   private BlockPos findShulkerBox() {
      return this.findNearestBlock(ShulkerBoxBlock.class, true);
   }

   private BlockPos findEnderChest() {
      return this.findNearestBlock(EnderChestBlock.class, false);
   }

   private BlockPos findNearestBlock(Class type, boolean flag) {
      BlockPos pos = mc.player.getBlockPos();
      int index = ((Double)this.rangeSetting.getValue()).intValue();

      for (int i = -index; i <= index; i++) {
         for (int j = -index; j <= index; j++) {
            for (int k = -index; k <= index; k++) {
               BlockPos pos2 = pos.add(i, j, k);
               if (type.isInstance(mc.world.getBlockState(pos2).getBlock())
                  && (type == ShulkerBoxBlock.class ? this.isPlaceableSolid(pos2) : mc.world.getBlockState(pos2.up()).isAir())
                  && (!flag || mc.world.getOtherEntities(null, new Box(pos2)).isEmpty())) {
                  return pos2;
               }
            }
         }
      }

      return null;
   }

   private double distanceTo(BlockPos pos) {
      if (mc.world != null && mc.player != null) {
         double value = 10000.0;
         Vec3d vec = Vec3d.ofCenter(pos);

         for (PlayerEntity player : mc.world.getPlayers()) {
            if (player != mc.player
               && player.isAlive()
               && !player.isSpectator()
               && (lalahack.LaLaHack.friendManager == null || !lalahack.LaLaHack.friendManager.isFriend(player))) {
               double value2 = player.squaredDistanceTo(vec);
               if (value2 < value) {
                  value = value2;
               }
            }
         }

         return value;
      } else {
         return 10000.0;
      }
   }

   private BlockPos findPlacePos() {
      BlockPos pos = mc.player.getBlockPos();
      int index = ((Double)this.rangeSetting.getValue()).intValue();
      BlockPos pos2 = null;
      double value = -1.0 / 0.0;
      double value2 = (Double)this.rangeSetting.getValue() * (Double)this.rangeSetting.getValue();

      for (int i = -index; i <= index; i++) {
         for (int j = -index; j <= index; j++) {
            for (int k = -index; k <= index; k++) {
               BlockPos pos3 = pos.add(i, j, k);
               if (!this.isBreakingAt(pos3)
                  && BlockUtil.isPlaceable(pos3, true)
                  && !mc.world.getBlockState(pos3.down()).isReplaceable()
                  && mc.world.getBlockState(pos3.up()).isAir()
                  && BlockUtil.findDirection(pos3, (Double)this.rangeSetting.getValue()) != null) {
                  double value3 = mc.player
                     .squaredDistanceTo((double)pos3.getX() + 0.5, (double)pos3.getY() + 0.5, (double)pos3.getZ() + 0.5);
                  if (!(value3 < 1.0) && !(value3 > value2)) {
                     int count = 0;

                     for (Direction dir : net.minecraft.util.math.Direction.Type.HORIZONTAL) {
                        if (!mc.world.getBlockState(pos3.offset(dir)).isReplaceable()) {
                           count++;
                        }
                     }

                     double value4 = (double)count * 0.5;
                     if ((Boolean)this.antiAntiRegearSetting.getValue()) {
                        double value5 = this.distanceTo(pos3);
                        if (value5 != 10000.0) {
                           value4 += value5 - value3 * 0.01;
                        } else {
                           value4 -= value3;
                        }
                     } else {
                        value4 -= value3;
                     }

                     if (value4 > value) {
                        value = value4;
                        pos2 = pos3;
                     }
                  }
               }
            }
         }
      }

      return pos2;
   }

   private ShulkerPlaceTarget findShulkerPlaceTarget() {
      BlockPos pos = mc.player.getBlockPos();
      int index = ((Double)this.rangeSetting.getValue()).intValue();
      ShulkerPlaceTarget shulkerPlaceTarget = null;
      double value = -1.0 / 0.0;
      double value2 = (Double)this.rangeSetting.getValue() * (Double)this.rangeSetting.getValue();

      for (int i = -index; i <= index; i++) {
         for (int j = -index; j <= index; j++) {
            for (int k = -index; k <= index; k++) {
               BlockPos pos2 = pos.add(i, j, k);
               if (!this.isBreakingAt(pos2) && BlockUtil.isPlaceable(pos2, true) && !mc.world.getBlockState(pos2.down()).isReplaceable()) {
                  Direction dir = BlockUtil.findDirection(pos2, (Double)this.rangeSetting.getValue());
                  if (dir != null && this.isAirAt(pos2.offset(dir.getOpposite()))) {
                     double value3 = mc.player
                        .squaredDistanceTo((double)pos2.getX() + 0.5, (double)pos2.getY() + 0.5, (double)pos2.getZ() + 0.5);
                     if (!(value3 < 1.0) && !(value3 > value2)) {
                        int count = 0;

                        for (Direction dir2 : net.minecraft.util.math.Direction.Type.HORIZONTAL) {
                           if (!mc.world.getBlockState(pos2.offset(dir2)).isReplaceable()) {
                              count++;
                           }
                        }

                        double value4 = (double)count * 0.5;
                        if ((Boolean)this.antiAntiRegearSetting.getValue()) {
                           double value5 = this.distanceTo(pos2);
                           if (value5 != 10000.0) {
                              value4 += value5 - value3 * 0.01;
                           } else {
                              value4 -= value3;
                           }
                        } else {
                           value4 -= value3;
                        }

                        if (value4 > value) {
                           value = value4;
                           shulkerPlaceTarget = new ShulkerPlaceTarget(pos2.toImmutable(), dir);
                        }
                     }
                  }
               }
            }
         }
      }

      return shulkerPlaceTarget;
   }

   private boolean isBreakingAt(BlockPos pos) {
      BlockPos pos2 = SpeedMineModule.getTargetBlockPos();
      return pos2 != null && pos.equals(pos2) ? true : pos.equals(SpeedMineModule.blockPos);
   }

   private boolean isPlaceableSolid(BlockPos pos) {
      BlockState state = mc.world.getBlockState(pos);
      return !(state.getBlock() instanceof ShulkerBoxBlock) ? false : this.isAirAt(pos.offset((Direction)state.get(ShulkerBoxBlock.FACING)));
   }

   private boolean isAirAt(BlockPos pos) {
      return mc.world.getBlockState(pos).getCollisionShape(mc.world, pos).isEmpty();
   }

   private boolean hasArmorInShulker(ShulkerBoxScreenHandler shulkerBoxScreenHandler) {

      for (int i = 36; i <= 39; i++) {
         Item item = (Item)this.mapValue.get(i);
         if (item != null && item != Items.AIR && !mc.player.getInventory().getStack(i).isOf(item)) {
            for (int j = 0; j < 27; j++) {
               if (shulkerBoxScreenHandler.getSlot(j).getStack().isOf(item)) {
                  this.clickSlot(shulkerBoxScreenHandler.syncId, j, 0, SlotActionType.QUICK_MOVE);
                  return true;
               }
            }
         }
      }

      return false;
   }

   private boolean hasMatchingItemInShulker(ShulkerBoxScreenHandler shulkerBoxScreenHandler) {
      for (int i = 0; i < 36; i++) {
         int index = this.toSlotIndex(i);
         ItemStack stack = shulkerBoxScreenHandler.getSlot(index).getStack();
         if (!stack.isEmpty()) {
            Item item = stack.getItem();
            Item item2 = this.mapValue.getOrDefault(i, Items.AIR);
            if (!this.isSameItem(item, item2) && !this.hasItemElsewhere(shulkerBoxScreenHandler, item, i) && !this.isShulkerBox(stack) && this.findEmptyShulkerSlot(shulkerBoxScreenHandler) != -1) {
               this.clickSlot(shulkerBoxScreenHandler.syncId, index, 0, SlotActionType.QUICK_MOVE);
               return true;
            }
         }
      }

      return false;
   }

   private boolean hasRequiredItemInShulker(ShulkerBoxScreenHandler shulkerBoxScreenHandler) {
      for (int i = 0; i < 36; i++) {
         Item item = this.mapValue.getOrDefault(i, Items.AIR);
         if (item != null && item != Items.AIR) {
            int index = this.toSlotIndex(i);
            if (!this.isSameItem(shulkerBoxScreenHandler.getSlot(index).getStack().getItem(), item)) {
               int index2 = this.findDuplicateSlot(shulkerBoxScreenHandler, item, i);
               if (index2 != -1) {
                  int index3 = this.toSlotIndex(index2);
                  this.clickSlot(shulkerBoxScreenHandler.syncId, index, 0, SlotActionType.PICKUP);
                  this.clickSlot(shulkerBoxScreenHandler.syncId, index3, 0, SlotActionType.PICKUP);
                  this.clickSlot(shulkerBoxScreenHandler.syncId, index, 0, SlotActionType.PICKUP);
                  return true;
               }
            }
         }
      }

      return false;
   }

   private boolean hasKitItemInShulker(ShulkerBoxScreenHandler shulkerBoxScreenHandler) {

      for (Entry entry : this.mapValue.entrySet()) {
         int index = (Integer)entry.getKey();
         if (index >= 0 && index < 36) {
            Item item = (Item)entry.getValue();
            if (item != null && item != Items.AIR) {
               int index2 = this.toSlotIndex(index);
               ItemStack stack = shulkerBoxScreenHandler.getSlot(index2).getStack();
               int index3;
               if (!stack.isEmpty()) {
                  if (!this.isSameItem(stack.getItem(), item) || stack.getCount() >= stack.getMaxCount()) {
                     continue;
                  }

                  index3 = this.findMatchingSlot(shulkerBoxScreenHandler, stack);
               } else {
                  index3 = this.findItemSlotInShulker(shulkerBoxScreenHandler, item);
               }

               if (index3 != -1) {
                  this.clickSlot(shulkerBoxScreenHandler.syncId, index3, 0, SlotActionType.PICKUP);
                  this.clickSlot(shulkerBoxScreenHandler.syncId, index2, 0, SlotActionType.PICKUP);
                  if (!shulkerBoxScreenHandler.getCursorStack().isEmpty()) {
                     this.clickSlot(shulkerBoxScreenHandler.syncId, index3, 0, SlotActionType.PICKUP);
                  }

                  return true;
               }
            }
         }
      }

      return false;
   }

   private int findEnderChestSlot(GenericContainerScreenHandler genericContainerScreenHandler) {
      int size = Math.min(27, genericContainerScreenHandler.slots.size());
      if (!(Boolean)this.smartSearchSetting.getValue()) {
         for (int i = 0; i < size; i++) {
            if (this.isShulkerBox(genericContainerScreenHandler.getSlot(i).getStack())) {
               return i;
            }
         }

         return -1;
      } else {
         List<Item> list = this.getKitItems();
         int count = -1;
         byte value = -1;

         for (int j = 0; j < size; j++) {
            ItemStack stack = genericContainerScreenHandler.getSlot(j).getStack();
            if (this.isShulkerBox(stack)) {
               int index = this.countItemsIn(stack, list);
               if (index > value) {
                  count = j;
               }
            }
         }

         if (count != -1) {
            return count;
         } else {
            for (int k = 0; k < size; k++) {
               if (this.isShulkerBox(genericContainerScreenHandler.getSlot(k).getStack())) {
                  return k;
               }
            }

            return -1;
         }
      }
   }

   private List<Item> getKitItems() {
      ArrayList<Item> list = new ArrayList<>();

      for (Entry entry : this.mapValue.entrySet()) {
         int index = (Integer)entry.getKey();
         Item item = (Item)entry.getValue();
         if (index >= 0 && index < 40 && item != null && item != Items.AIR) {
            ItemStack stack = mc.player.getInventory().getStack(index);
            boolean flag = !this.isSameItem(stack.getItem(), item) || stack.isStackable() && stack.getCount() < stack.getMaxCount();
            if (flag) {
               boolean flag2 = false;

               for (Item item2 : list) {
                  if (this.isSameItem(item2, item)) {
                     flag2 = true;
                     break;
                  }
               }

               if (!flag2) {
                  list.add(item);
               }
            }
         }
      }

      return list;
   }

   private int countItemsIn(ItemStack stack, List<Item> list) {
      int count = 0;

      for (ItemStack stack2 : this.readShulkerContents(stack)) {
         if (!stack2.isEmpty()) {
            for (Item item : list) {
               if (this.isSameItem(item, stack2.getItem())) {
                  count += this.getItemScore(stack2.getItem());
                  break;
               }
            }
         }
      }

      return count;
   }

   private List<ItemStack> readShulkerContents(ItemStack stack) {
      ContainerComponent containerComponent = (ContainerComponent)stack.get(DataComponentTypes.CONTAINER);
      if (containerComponent == null) {
         return List.of();
      } else {
         ArrayList<ItemStack> list = new ArrayList<>();

         for (ItemStack stack2 : containerComponent.iterateNonEmpty()) {
            list.add(stack2);
         }

         return list;
      }
   }

   private int getItemScore(Item item) {
      if (this.isArmorItem(item)) {
         return (Integer)this.armorCoinSetting.getValue();
      } else {
         return this.isSwordItem(item) ? (Integer)this.weaponCoinSetting.getValue() : (Integer)this.regearItemCoinSetting.getValue();
      }
   }

   private boolean isArmorItem(Item item) {
      return item == Items.NETHERITE_HELMET
         || item == Items.NETHERITE_CHESTPLATE
         || item == Items.NETHERITE_LEGGINGS
         || item == Items.NETHERITE_BOOTS
         || item == Items.DIAMOND_HELMET
         || item == Items.DIAMOND_CHESTPLATE
         || item == Items.DIAMOND_LEGGINGS
         || item == Items.DIAMOND_BOOTS
         || item == Items.ELYTRA
         || item == Items.TURTLE_HELMET;
   }

   private boolean isSwordItem(Item item) {
      return item == Items.NETHERITE_SWORD
         || item == Items.DIAMOND_SWORD
         || item == Items.IRON_SWORD
         || item == Items.NETHERITE_PICKAXE
         || item == Items.DIAMOND_PICKAXE
         || item == Items.IRON_PICKAXE;
   }

   private boolean isSameItem(Item item, Item item2) {
      if (item == item2) {
         return true;
      } else {
         boolean flag = item == Items.PISTON || item == Items.STICKY_PISTON;
         boolean flag2 = item2 == Items.PISTON || item2 == Items.STICKY_PISTON;
         return flag && flag2;
      }
   }

   private boolean isShulkerBox(ItemStack stack) {
      return !stack.isEmpty() && stack.getItem() instanceof BlockItem blockItem && blockItem.getBlock() instanceof ShulkerBoxBlock;
   }

   private boolean hasItemElsewhere(ShulkerBoxScreenHandler shulkerBoxScreenHandler, Item item, int index) {

      for (Entry entry : this.mapValue.entrySet()) {
         int index2 = (Integer)entry.getKey();
         if (index2 < 36
            && index2 != index
            && this.isSameItem((Item)entry.getValue(), item)
            && !this.isSameItem(shulkerBoxScreenHandler.getSlot(this.toSlotIndex(index2)).getStack().getItem(), (Item)entry.getValue())) {
            return true;
         }
      }

      return false;
   }

   private int findDuplicateSlot(ShulkerBoxScreenHandler shulkerBoxScreenHandler, Item item, int count) {
      for (int i = 0; i < 36; i++) {
         if (i != count) {
            ItemStack stack = shulkerBoxScreenHandler.getSlot(this.toSlotIndex(i)).getStack();
            if (this.isSameItem(stack.getItem(), item) && !this.isSameItem(this.mapValue.getOrDefault(i, Items.AIR), item)) {
               return i;
            }
         }
      }

      return -1;
   }

   private int findItemSlotInShulker(ShulkerBoxScreenHandler shulkerBoxScreenHandler, Item item) {
      int count = -1;
      int count2 = -1;

      for (int i = 0; i < 27; i++) {
         ItemStack stack = shulkerBoxScreenHandler.getSlot(i).getStack();
         if (this.isSameItem(stack.getItem(), item) && stack.getCount() > count2) {
            count2 = stack.getCount();
            count = i;
         }
      }

      return count;
   }

   private int findMatchingSlot(ShulkerBoxScreenHandler shulkerBoxScreenHandler, ItemStack stack) {
      for (int i = 0; i < 27; i++) {
         ItemStack stack2 = shulkerBoxScreenHandler.getSlot(i).getStack();
         if (stack2.getItem() == stack.getItem() && ItemStack.areItemsAndComponentsEqual(stack2, stack)) {
            return i;
         }
      }

      return -1;
   }

   private int findEmptyShulkerSlot(ShulkerBoxScreenHandler shulkerBoxScreenHandler) {
      for (int i = 0; i < 27; i++) {
         if (shulkerBoxScreenHandler.getSlot(i).getStack().isEmpty()) {
            return i;
         }
      }

      return -1;
   }

   private int findShulkerInHotbar() {
      for (int i = 0; i < 36; i++) {
         if (this.isShulkerBox(mc.player.getInventory().getStack(i))) {
            return i;
         }
      }

      return -1;
   }

   private int findItemInInventory(Item item) {
      for (int i = 0; i < 36; i++) {
         if (mc.player.getInventory().getStack(i).isOf(item)) {
            return i;
         }
      }

      return -1;
   }

   private boolean hasEmptySlot() {
      for (int i = 0; i < 36; i++) {
         if (mc.player.getInventory().getStack(i).isEmpty()) {
            return true;
         }
      }

      return false;
   }

   private boolean isHolding(Predicate<ItemStack> predicate) {
      return predicate.test(mc.player.getInventory().getStack(mc.player.getInventory().getSelectedSlot()));
   }

   private void clickSlot(int index, int index2, int index3, SlotActionType slotActionType) {
      mc.interactionManager.clickSlot(index, index2, index3, slotActionType, mc.player);
   }

   private void closeScreen() {
      if (mc.player != null) {
         mc.player.closeHandledScreen();
      }
   }

   private void markTimer() {
      long now = System.currentTimeMillis();
      this.timeValue = now;
      this.lastActionTime = now;
   }

   private long elapsedSince(long time) {
      return System.currentTimeMillis() - time;
   }

   private int toSlotIndex(int index) {
      return index < 9 ? 54 + index : 27 + index - 9;
   }

   private SwitchMode getSwitchMode() {
      if (this.switchModeSetting.getValue() != SwitchMode17.DEFAULT) {
         return ((SwitchMode17)this.switchModeSetting.getValue()).toSwitchMode();
      } else {
         AntiCheatModule antiCheatModule = AntiCheatModule.getInstance();
         return antiCheatModule == null ? SwitchMode.NONE : (SwitchMode)antiCheatModule.switchModeSetting.getValue();
      }
   }

   private RotateMode14 getRotateMode() {
      if (this.rotateModeSetting.getValue() != RotateMode14.DEFAULT) {
         return (RotateMode14)this.rotateModeSetting.getValue();
      } else {
         AntiCheatModule antiCheatModule = AntiCheatModule.getInstance();
         if (antiCheatModule == null) {
            return RotateMode14.NONE;
         } else {
            return switch (RotateModeSwitchMap3.intArray[((RotateMode)antiCheatModule.rotateModeSetting.getValue()).ordinal()]) {
               case 1 -> RotateMode14.NONE;
               case 2 -> RotateMode14.SMOOTH;
               case 3 -> RotateMode14.ONTICK;
               case 4 -> RotateMode14.C06;
               default -> throw new MatchException(null, null);
            };
         }
      }
   }

   private boolean loadKit(String text) {
      this.mapValue.clear();
      Path path = resolveKitPath(text);
      if (path != null && Files.isRegularFile(path)) {
         try {
            boolean flag;
            try (BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(Files.newInputStream(path), StandardCharsets.UTF_8))) {
               String text2;
               while ((text2 = bufferedReader.readLine()) != null) {
                  String[] names = text2.split(":");
                  if (names.length >= 3) {
                     int index = Integer.parseInt(names[0].trim());
                     if (index != 40 && index >= 0 && index <= 39) {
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
            this.mapValue.clear();
            return false;
         }
      } else {
         return false;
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

   private void rotateThenExecute(BooleanSupplier condition, Runnable action) {
      try {
         if (condition.getAsBoolean()) {
            action.run();
         }
      } finally {
         this.actionLocked = false;
      }
   }

   private void tryPlaceItemAndRun(BlockPos pos, Direction dir, Predicate<ItemStack> predicate, Runnable action) {

      try {
         if (!BlockUtil.isPlaceable(pos, true)) {
            return;
         }

         if (BlockUtil.findDirection(pos, (Double)this.rangeSetting.getValue()) != dir) {
            return;
         }

         SwitchMode switchMode = this.getSwitchMode();
         if (lalahack.LaLaHack.itemSwitchManager == null) {
            return;
         }

         SwitchResult switchResult = lalahack.LaLaHack.itemSwitchManager.switchItem(predicate, switchMode, this);
         if (!switchResult.isSuccess()) {
            return;
         }

         try {
            if (!this.isHolding(predicate)) {
               return;
            }

            if (BlockUtil.tryPlaceBlock(pos, false, Hand.MAIN_HAND, false, dir)) {
               this.swingHand(Hand.MAIN_HAND);
               action.run();
            }
         } finally {
            if (switchMode == SwitchMode.SILENT || switchMode == SwitchMode.INVENTORY) {
               lalahack.LaLaHack.itemSwitchManager.revertSwitch(switchResult);
            }
         }
      } finally {
         this.actionLocked = false;
      }
   }

   private boolean isOpeningEchestAt(BlockPos pos) {
      return this.regearState == RegearState.OPENING_ECHEST && pos.equals(this.blockPos);
   }

   private void onEchestOpened(BlockPos now) {
      this.afterPlace(now);
      this.lastOpenTime = System.currentTimeMillis();
   }

   private void onEchestPlaced(BlockPos pos) {
      this.blockPos = pos;
      this.containerPos = pos;
      this.lastPlaceTime = System.currentTimeMillis();
      this.regearState = RegearState.OPENING_ECHEST;
   }

   private static boolean isEnderChestItem(ItemStack stack) {
      return stack.isOf(Items.ENDER_CHEST);
   }

   private boolean isOpeningShulkerAt(BlockPos pos) {
      return this.regearState == RegearState.OPENING_SHULKER && pos.equals(this.blockPos);
   }

   private void onShulkerOpened(BlockPos now) {
      this.afterPlace(now);
      this.lastOpenTime = System.currentTimeMillis();
   }

   private void onShulkerPlaced(ShulkerPlaceTarget shulkerPlaceTarget) {
      this.blockPos = shulkerPlaceTarget.getBlockPos();
      this.lastPlaceTime = System.currentTimeMillis();
      this.regearState = RegearState.OPENING_SHULKER;
   }
}
