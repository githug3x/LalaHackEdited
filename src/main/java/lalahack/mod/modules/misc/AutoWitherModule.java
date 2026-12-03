package lalahack.mod.modules.misc;

import bichi.event.system.Subscribe;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.util.Hand;
import net.minecraft.entity.Entity;
import net.minecraft.entity.boss.WitherEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Direction.Axis;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.text.Text;
import lalahack.api.events.lifecycle.ClientTickEvent;
import lalahack.mod.modules.support.Module;
import lalahack.mod.settings.enums.ui.Category;
import lalahack.util.domain.common.game_state.RotateMode;
import lalahack.util.domain.movement.AimRotation;
import lalahack.util.domain.world.BlockUtil;
import lalahack.util.entity.world.WitherBuildState;
import lalahack.util.misc.game.WitherStructurePositions;
import lalahack.util.types.enums.SwitchMode;
import lalahack.util.types.enums.SwitchResult;
import lalahack.util.types.settings.Setting;
public class AutoWitherModule extends Module {
   public final Setting<Integer> placeDelaySetting = this.addNumber("PlaceDelay", 150, 0, 1000);
   public final Setting<Integer> scanRadiusSetting = this.addNumber("ScanRadius", 5, 2, 8);
   public final Setting<Integer> buildTimeoutSetting = this.addNumber("BuildTimeout", 10, 3, 60);
   public final Setting<Boolean> autoNameTagSetting = this.addBoolean("AutoNameTag", true);
   public final Setting<Integer> waitEntityTimeoutSetting = this.addNumber("WaitEntityTimeout", 3500, 500, 5000);
   public final Setting<Boolean> packetPlaceSetting = this.addBoolean("PacketPlace", false);
   public final Setting<SwitchMode> switchModeSetting = this.addEnum("SwitchMode", SwitchMode.NORMAL);
   public final Setting<RotateMode> rotateModeSetting = this.addEnum("RotateMode", RotateMode.NONE);
   public final Setting<Boolean> chatNoticeSetting = this.addBoolean("ChatNotice", true);
   private WitherBuildState witherBuildState = WitherBuildState.IDLE;
   private WitherStructurePositions witherStructurePositions = null;
   private final Set setValue = new HashSet();
   private long timeValue = 0L;
   private long nextPlaceTime = 0L;
   private long witherWaitDeadline = 0L;
   private boolean flagValue = false;

   public AutoWitherModule() {
      super("AutoWither", "Builds a wither with strict verification, timeout aborting, and auto-naming.", Category.MISC);
   }

   @Override
   public void onEnable() {
      this.setValue.clear();
      this.resetBuild();
   }

   @Override
   public void onDisable() {
      this.resetBuild();
      if (lalahack.LaLaHack.rotationManager != null) {
         lalahack.LaLaHack.rotationManager.cancel(this);
      }

      if (lalahack.LaLaHack.itemSwitchManager != null) {
         lalahack.LaLaHack.itemSwitchManager.revertOwned(this);
      }
   }

   private void resetBuild() {
      this.witherBuildState = WitherBuildState.IDLE;
      this.witherStructurePositions = null;
      this.timeValue = 0L;
      this.nextPlaceTime = 0L;
      this.flagValue = false;
   }

   @Override
   public String getDisplayInfo() {
      return switch (this.witherBuildState.ordinal()) {
         case 0 -> "Waiting"; case 1 -> "Body..."; case 2 -> "Heads..."; case 3 -> "Naming...";
         default -> throw new MatchException(null, null);
      };
   }

   private void notifyChat(String text) {
      if ((Boolean)this.chatNoticeSetting.getValue() && mc.player != null) {
         mc.inGameHud.getChatHud().addMessage(Text.literal("\u00a78[\u00a7cAutoWither\u00a78] \u00a7f" + text));
      }
   }

   private String getItemDisplayName(Item item) {
      if (item == Items.SOUL_SAND) {
         return "\u00a76\u7075\u9b42\u6c99";
      } else if (item == Items.WITHER_SKELETON_SKULL) {
         return "\u00a78\u51cb\u96f6\u9ab7\u9ac5\u5934";
      } else {
         return item == Items.NAME_TAG ? "\u00a7b\u547d\u540d\u724c" : "\u00a77\u672a\u77e5\u7269\u54c1";
      }
   }

   private boolean hasItemInInventory(Item item) {
      if (item != null && mc.player != null) {
         for (int i = 0; i < mc.player.getInventory().size(); i++) {
            ItemStack stack = mc.player.getInventory().getStack(i);
            if (stack != null && stack.getItem() == item) {
               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   private Direction findPlaceDirection(BlockPos pos) {
      return BlockUtil.resolvePlaceDirection(pos, Direction.DOWN, 6.0) != null ? Direction.DOWN : BlockUtil.findDirection(pos, 6.0);
   }

   @Subscribe
   public void onClientTickEvent(ClientTickEvent param1) {
      if (isNotInGame() || mc.player == null || mc.world == null || this.flagValue) return;
      switch (this.witherBuildState.ordinal()) {
         case 0 -> this.scanAndStartBuild(); case 1 -> this.placeSoulSand(); case 2 -> this.placeSkillSkull(); case 3 -> this.awaitWitherSpawn(); default -> {}
      }
   }

   private boolean hasBuildTimedOut() {
      if (this.witherStructurePositions != null && System.currentTimeMillis() - this.timeValue > (long)((Integer)this.buildTimeoutSetting.getValue()).intValue() * 1000L) {
         this.notifyChat(
            "\u00a7c\u5efa\u9020\u5df2\u8d85\u8fc7 "
               + this.buildTimeoutSetting.getValue()
               + " \u79d2\u672a\u5b8c\u6210\uff0c\u5df2\u653e\u5f03\u8be5\u5e95\u5ea7\u5e76\u62c9\u9ed1\uff01"
         );
         this.setValue.add(this.witherStructurePositions.blockPos);
         this.resetBuild();
         return true;
      } else {
         return false;
      }
   }

   private void placeSoulSand() {
      if (!this.hasBuildTimedOut()) {
         if (System.currentTimeMillis() >= this.nextPlaceTime && this.witherStructurePositions != null) {
            if (this.isReplaceableAt(this.witherStructurePositions.centerSoulSand)) {
               this.placeBlockAt(this.witherStructurePositions.centerSoulSand, Items.SOUL_SAND);
            } else if (this.isReplaceableAt(this.witherStructurePositions.sideASoulSand)) {
               this.placeBlockAt(this.witherStructurePositions.sideASoulSand, Items.SOUL_SAND);
            } else if (this.isReplaceableAt(this.witherStructurePositions.sideBSoulSand)) {
               this.placeBlockAt(this.witherStructurePositions.sideBSoulSand, Items.SOUL_SAND);
            } else {
               this.witherBuildState = WitherBuildState.BUILDING_HEADS;
            }
         }
      }
   }

   private void placeSkillSkull() {
      if (!this.hasBuildTimedOut()) {
         if (System.currentTimeMillis() >= this.nextPlaceTime && this.witherStructurePositions != null) {
            if (this.isReplaceableAt(this.witherStructurePositions.centerSoulSand)) {
               if ((Boolean)this.autoNameTagSetting.getValue()) {
                  this.witherBuildState = WitherBuildState.WAITING_FOR_WITHER;
                  this.witherWaitDeadline = System.currentTimeMillis() + (long)((Integer)this.waitEntityTimeoutSetting.getValue()).intValue();
                  this.notifyChat("\u00a7e\u65b9\u5757\u574d\u584c\uff0c\u51cb\u96f6\u9635\u6cd5\u6fc0\u6d3b\uff01\u5bfb\u627e\u5b9e\u4f53\u4e2d...");
               } else {
                  this.notifyChat("\u00a7a\u51cb\u96f6\u53ec\u5524\u6210\u529f\uff01");
                  this.resetBuild();
               }
            } else if (this.isReplaceableAt(this.witherStructurePositions.centerSkull)) {
               this.placeBlockAt(this.witherStructurePositions.centerSkull, Items.WITHER_SKELETON_SKULL);
            } else if (this.isReplaceableAt(this.witherStructurePositions.sideASkull)) {
               this.placeBlockAt(this.witherStructurePositions.sideASkull, Items.WITHER_SKELETON_SKULL);
            } else if (this.isReplaceableAt(this.witherStructurePositions.sideBSkull)) {
               this.placeBlockAt(this.witherStructurePositions.sideBSkull, Items.WITHER_SKELETON_SKULL);
            }
         }
      }
   }

   private boolean isReplaceableAt(BlockPos pos) {
      return mc.world.getBlockState(pos).isReplaceable();
   }

   private void placeBlockAt(BlockPos param1, Item param2) {
      if (!this.hasItemInInventory(param2)) {
         this.notifyChat("§c背包缺少: " + this.getItemDisplayName(param2) + "§c，暂停并等待..."); return;
      }
      Direction side = this.findPlaceDirection(param1);
      if (side == null) return;
      Vec3d hit = BlockUtil.getPlacementVec(param1, side);
      this.flagValue = true;
      Runnable action = () -> this.placeStructureBlock(param2, param1, side);
      switch (this.rotateModeSetting.getValue()) {
         case C06 -> lalahack.LaLaHack.rotationManager.rotateOnTick(AimRotation.fromVec(hit), 20, action);
         case SMOOTH, ONTICK -> lalahack.LaLaHack.rotationManager.rotate(AimRotation.fromVec(hit), 20, action, this.rotateModeSetting.getValue(), this, this::isBuildingStructure);
         case NONE -> action.run(); default -> {}
      }
   }

   private void awaitWitherSpawn() {
      if (System.currentTimeMillis() > this.witherWaitDeadline) {
         this.notifyChat("§c超时未找到凋零实体，已结束当前任务。"); this.resetBuild(); return;
      }
      if (this.witherStructurePositions == null) return;
      net.minecraft.entity.boss.WitherEntity target = null;
      for (Entity entity : mc.world.getOtherEntities(null, new Box(this.witherStructurePositions.centerSkull).expand(5.0))) {
         if (entity instanceof net.minecraft.entity.boss.WitherEntity wither) { target = wither; break; }
      }
      if (target == null) return;
      if (!this.hasItemInInventory(Items.NAME_TAG)) {
         this.notifyChat("§e没有找到命名牌！已跳过命名。"); this.resetBuild(); return;
      }
      Vec3d hit = target.getBoundingBox().getCenter();
      this.flagValue = true;
      net.minecraft.entity.boss.WitherEntity selected = target;
      Runnable action = () -> this.nameWither(selected);
      switch (this.rotateModeSetting.getValue()) {
         case C06 -> lalahack.LaLaHack.rotationManager.rotateOnTick(AimRotation.fromVec(hit), 20, action);
         case SMOOTH, ONTICK -> lalahack.LaLaHack.rotationManager.rotate(AimRotation.fromVec(hit), 20, action, this.rotateModeSetting.getValue(), this, this::isWaitingForWither);
         case NONE -> action.run(); default -> {}
      }
   }

   private void scanAndStartBuild() {
      if (mc.player != null && mc.world != null) {
         BlockPos pos = mc.player.getBlockPos();
         int index = (Integer)this.scanRadiusSetting.getValue();

         for (int i = -index; i <= index; i++) {
            for (int j = -index; j <= index; j++) {
               for (int k = -index; k <= index; k++) {
                  BlockPos pos2 = pos.add(i, j, k);
                  if (!this.setValue.contains(pos2) && mc.world.getBlockState(pos2).getBlock() == Blocks.SOUL_SAND) {
                     net.minecraft.util.math.Direction.Axis axis = this.findStructureAxis(pos2);
                     if (axis != null) {
                        this.startBuildAt(pos2, axis);
                        return;
                     }
                  }
               }
            }
         }
      }
   }

   private net.minecraft.util.math.Direction.Axis findStructureAxis(BlockPos pos) {
      if (mc.world == null) {
         return null;
      } else {
         BlockPos pos2 = pos.up();
         if (!this.isReplaceableAt(pos2)) {
            return null;
         } else if (!this.isReplaceableAt(pos2.up())) {
            return null;
         } else {
            BlockPos pos3 = pos2.east();
            BlockPos pos4 = pos2.west();
            if (this.isReplaceableAt(pos3) && this.isReplaceableAt(pos4) && this.isReplaceableAt(pos3.up()) && this.isReplaceableAt(pos4.up())) {
               return net.minecraft.util.math.Direction.Axis.X;
            } else {
               BlockPos pos5 = pos2.south();
               BlockPos pos6 = pos2.north();
               return this.isReplaceableAt(pos5) && this.isReplaceableAt(pos6) && this.isReplaceableAt(pos5.up()) && this.isReplaceableAt(pos6.up())
                  ? net.minecraft.util.math.Direction.Axis.Z
                  : null;
            }
         }
      }
   }

   private void startBuildAt(BlockPos pos, net.minecraft.util.math.Direction.Axis axis) {
      this.resetBuild();
      this.notifyChat("\u00a7b\u9501\u5b9a\u9635\u773c\uff0c\u5f00\u59cb\u653e\u7f6e\u8eaf\u5e72...");
      BlockPos pos2 = pos.up();
      BlockPos pos3 = axis == net.minecraft.util.math.Direction.Axis.X ? pos2.east() : pos2.south();
      BlockPos pos4 = axis == net.minecraft.util.math.Direction.Axis.X ? pos2.west() : pos2.north();
      this.witherStructurePositions = new WitherStructurePositions(pos, pos2, pos3, pos4, pos2.up(), pos3.up(), pos4.up());
      this.timeValue = System.currentTimeMillis();
      this.witherBuildState = WitherBuildState.BUILDING_BODY;
   }

   private boolean isWaitingForWither() {
      return this.witherBuildState == WitherBuildState.WAITING_FOR_WITHER;
   }

   private void nameWither(WitherEntity witherEntity) {

      try {
         if (lalahack.LaLaHack.itemSwitchManager == null || mc.player == null || mc.interactionManager == null) {
            return;
         }

         SwitchResult switchResult = lalahack.LaLaHack.itemSwitchManager.switchItem(AutoWitherModule::isNameTag, (SwitchMode)this.switchModeSetting.getValue(), this);
         if (switchResult.isSuccess()) {
            try {
               mc.interactionManager.interactEntity(mc.player, witherEntity, Hand.MAIN_HAND);
               mc.player.swingHand(Hand.MAIN_HAND);
               this.notifyChat(
                  "\u00a7a\ud83c\udf89 \u6210\u529f\u53ec\u5524\u5e76\u547d\u540d\u4e86\u51cb\u96f6\uff01\u51c6\u5907\u8fce\u63a5\u4e0b\u4e00\u53ea\u3002"
               );
               this.resetBuild();
               return;
            } finally {
               lalahack.LaLaHack.itemSwitchManager.revertSwitch(switchResult);
            }
         }
      } finally {
         this.flagValue = false;
      }
   }

   private static boolean isNameTag(ItemStack stack) {
      return stack != null && stack.getItem() == Items.NAME_TAG;
   }

   private boolean isBuildingStructure() {
      return this.witherBuildState == WitherBuildState.BUILDING_BODY || this.witherBuildState == WitherBuildState.BUILDING_HEADS;
   }

   private void placeStructureBlock(Item item, BlockPos pos, Direction dir) {

      try {
         if (lalahack.LaLaHack.itemSwitchManager == null) {
            return;
         }

         SwitchResult switchResult = lalahack.LaLaHack.itemSwitchManager.switchItem(stack -> isMatchingItem(item, stack), (SwitchMode)this.switchModeSetting.getValue(), this);
         if (switchResult.isSuccess()) {
            try {
               BlockUtil.tryPlaceBlock(pos, false, Hand.MAIN_HAND, (Boolean)this.packetPlaceSetting.getValue(), dir);
               this.nextPlaceTime = System.currentTimeMillis() + (long)((Integer)this.placeDelaySetting.getValue()).intValue();
               return;
            } finally {
               lalahack.LaLaHack.itemSwitchManager.revertSwitch(switchResult);
            }
         }
      } finally {
         this.flagValue = false;
      }
   }

   private static boolean isMatchingItem(Item item, ItemStack stack) {
      return stack != null && stack.getItem() == item;
   }
}
