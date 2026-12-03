package lalahack.mod.modules.movement;

import net.minecraft.util.Hand;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.block.BlockState;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.PositionAndOnGround;
import net.minecraft.network.packet.c2s.play.PlayerInteractItemC2SPacket;
import lalahack.mod.modules.support.Module;
import lalahack.mod.settings.enums.ui.Category;
import lalahack.util.domain.movement.AimRotation;
import lalahack.util.types.enums.SwitchMode;
import lalahack.util.types.enums.SwitchResult;
import lalahack.util.types.settings.Setting;
public class VClipModule extends Module {
   public final Setting<Double> heightSetting = this.addNumber("Height", 4.0, 1.0, 5.0, 1.0);
   public final Setting<Boolean> useWindChargeSetting = this.addBoolean("UseWindCharge", true);
   public final Setting<Integer> windChargeDelaySetting = this.addNumber("WindChargeDelay", 1, 0, 10);
   public final Setting<Boolean> autoSetting = this.addBoolean("Auto", true);
   public final Setting<Integer> checkRangeSetting = this.addNumber("CheckRange", 3, 1, 3);
   public final Setting<Integer> delaySetting = this.addNumber("Delay", 5, 0, 100, 5);
   private int countValue;
   private boolean flagValue;
   private boolean singleClipDone;
   private int windChargeDelayTicks = -1;

   public VClipModule() {
      super("VClip", "Clips the player through the ceiling.", Category.MOVEMENT);
      this.windChargeDelaySetting.setParent(this.useWindChargeSetting);
      this.checkRangeSetting.setParent(this.autoSetting);
      this.delaySetting.setParent(this.autoSetting);
   }

   @Override
   public void onEnable() {
      this.countValue = 0;
      this.flagValue = false;
      this.singleClipDone = false;
      this.windChargeDelayTicks = -1;
   }

   @Override
   public void onDisable() {
      this.flagValue = false;
      this.singleClipDone = false;
      this.windChargeDelayTicks = -1;
      if (lalahack.LaLaHack.itemSwitchManager != null) {
         lalahack.LaLaHack.itemSwitchManager.revertOwned(this);
      }

      if (lalahack.LaLaHack.rotationManager != null) {
         lalahack.LaLaHack.rotationManager.cancel(this);
      }
   }

   @Override
   public void onTick() {
      if (!isNotInGame()) {
         if (this.windChargeDelayTicks > 0) {
            this.windChargeDelayTicks--;
            if (this.windChargeDelayTicks == 0) {
               this.clipAndSync();
               this.windChargeDelayTicks = -1;
            }
         } else if (this.windChargeDelayTicks == 0) {
            this.clipAndSync();
            this.windChargeDelayTicks = -1;
         } else if ((Boolean)this.autoSetting.getValue()) {
            if (this.countValue++ >= (Integer)this.delaySetting.getValue()) {
               this.countValue = 0;
               boolean flag = this.hasRoomAbove();
               if (flag && !this.flagValue) {
                  this.performClip();
               }

               this.flagValue = flag;
            }
         } else {
            if (!this.singleClipDone) {
               this.singleClipDone = true;
               this.performClip();
            }
         }
      }
   }

   private void performClip() {
      if ((Boolean)this.useWindChargeSetting.getValue() && this.tryUseWindCharge()) {
         this.windChargeDelayTicks = (Integer)this.windChargeDelaySetting.getValue();
         if (this.windChargeDelayTicks <= 0) {
            this.clipAndSync();
            this.windChargeDelayTicks = -1;
         }
      } else {
         this.clipAndSync();
      }
   }

   private boolean tryUseWindCharge() {
      if (lalahack.LaLaHack.itemSwitchManager != null && lalahack.LaLaHack.rotationManager != null && mc.player.networkHandler != null) {
         SwitchResult switchResult = lalahack.LaLaHack.itemSwitchManager.switchItem(this::isWindCharge, SwitchMode.INVENTORY, this);
         if (!switchResult.isSuccess()) {
            return false;
         } else {
            float value = mc.player.getYaw();

            boolean flag;
            try {
               lalahack.LaLaHack.rotationManager.rotateOnTick(new AimRotation(value, 90.0F), 2147483647, () -> VClipModule.throwWindChargeDownward(value));
               flag = true;
            } finally {
               lalahack.LaLaHack.itemSwitchManager.revertSwitch(switchResult);
            }

            return flag;
         }
      } else {
         return false;
      }
   }

   private boolean hasRoomAbove() {
      BlockPos pos = mc.player.getBlockPos();
      int index = (Integer)this.checkRangeSetting.getValue();
      if (!this.isSolidBlock(mc.world.getBlockState(pos.up(2)))) {
         return false;
      } else {
         boolean flag = false;

         for (int i = 1; i <= index; i++) {
            if (this.isSolidBlock(mc.world.getBlockState(pos.up(i)))) {
               flag = true;
               break;
            }
         }

         if (!flag) {
            return false;
         } else {
            for (int j = index + 1; j <= index + 2; j++) {
               if (!this.isPassableBlock(mc.world.getBlockState(pos.up(j)))) {
                  return false;
               }
            }

            return true;
         }
      }
   }

   private boolean isSolidBlock(BlockState state) {
      if (state.isAir() || !state.getFluidState().isEmpty()) {
         return false;
      } else {
         return state.blocksMovement()
            ? true
            : state.isOf(Blocks.GLASS)
               || state.isOf(Blocks.GLASS_PANE)
               || state.isOf(Blocks.ICE)
               || state.isOf(Blocks.PACKED_ICE)
               || state.isOf(Blocks.BLUE_ICE)
               || state.isOf(Blocks.BARRIER);
      }
   }

   private boolean isPassableBlock(BlockState state) {
      if (state.isAir() || !state.getFluidState().isEmpty()) {
         return true;
      } else {
         return !state.isOf(Blocks.GLASS)
               && !state.isOf(Blocks.GLASS_PANE)
               && !state.isOf(Blocks.ICE)
               && !state.isOf(Blocks.PACKED_ICE)
               && !state.isOf(Blocks.BLUE_ICE)
               && !state.isOf(Blocks.BARRIER)
            ? !state.blocksMovement()
            : false;
      }
   }

   private void clipAndSync() {
      this.sendClipPacket();
      if (!(Boolean)this.autoSetting.getValue()) {
         this.syncState();
      }
   }

   private void sendClipPacket() {
      if (mc.player.networkHandler != null) {
         Vec3d vec = mc.player.getEntityPos().add(0.0, (Double)this.heightSetting.getValue(), 0.0);
         mc.player.networkHandler.sendPacket(new net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.PositionAndOnGround(vec.x, vec.y, vec.z, true, mc.player.horizontalCollision));
         mc.player.setPosition(vec.x, vec.y, vec.z);
      }
   }

   private boolean isWindCharge(ItemStack stack) {
      return stack.isOf(Items.WIND_CHARGE);
   }

   @Override
   public String getPingText() {
      return this.autoSetting.getValue() ? "Auto" : "SameCommand";
   }

   private static void throwWindChargeDownward(float value) {
      mc.player.networkHandler.sendPacket(new PlayerInteractItemC2SPacket(Hand.MAIN_HAND, 0, value, 90.0F));
      mc.player.swingHand(Hand.MAIN_HAND);
   }
}
