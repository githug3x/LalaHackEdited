package lalahack.mod.modules.player;

import bichi.event.system.Subscribe;
import net.minecraft.block.Blocks;
import net.minecraft.block.Block;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Direction.Axis;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.block.PistonBlock;
import net.minecraft.block.entity.PistonBlockEntity;
import net.minecraft.block.BlockState;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.PositionAndOnGround;
import net.minecraft.util.math.Boxes;
import lalahack.api.events.lifecycle.ClientTickEvent;
import lalahack.mod.modules.support.Module;
import lalahack.mod.settings.enums.ui.Category;
import lalahack.util.misc.game.PistonPushCandidate;
import lalahack.util.misc.game.PushOffset;
import lalahack.util.misc.support.AntiPushAxisSwitchMap;
import lalahack.util.types.settings.Setting;
public class AntiPushModule extends Module {
   public static AntiPushModule INSTANCE;
   private final Setting<Double> skipHeightSetting = this.addNumber("SkipHeight", 0.02, 0.001, 1.5, 0.001);
   private final Setting<Integer> maxPacketsSetting = this.addNumber("MaxPackets", 3, 1, 10, 1);
   private final Setting<Boolean> gradualReturnSetting = this.addBoolean("GradualReturn", true);
   private final Setting<Double> stepSizeSetting = this.addNumber("StepSize", 0.0624, 0.01, 1.5, 0.01);
   private final Setting<Boolean> movePauseSetting = this.addBoolean("MovePause", true);
   private boolean flagValue = false;
   private double ratio = 0.0;
   private net.minecraft.util.math.Direction.Axis axis = null;
   private int countValue = 1;

   public AntiPushModule() {
      super("AntiPush", "Evades piston pushes with minimal vertical position spoofing.", Category.PLAYER);
      INSTANCE = this;
   }

   @Override
   public void onEnable() {
      this.flagValue = false;
      this.ratio = 0.0;
   }

   @Override
   public void onDisable() {
      this.flagValue = false;
      this.ratio = 0.0;
   }

   @Subscribe
   public void onTickEvent(ClientTickEvent event) {
      if (!isNotInGame()) {
         if ((Boolean)this.movePauseSetting.getValue() && this.isMovementKeyPressed()) {
            this.resetState();
         } else if (!this.isCollidingWithBlock()) {
            this.resetState();
         } else {
            PistonPushCandidate pistonPushCandidate = this.findPistonCandidate();
            if (pistonPushCandidate == null) {
               if (this.flagValue) {
                  if ((Boolean)this.gradualReturnSetting.getValue()) {
                     this.tickPushRecovery();
                  } else {
                     this.resetState();
                  }
               }
            } else {
               PushOffset pushOffset = this.calcPushOffset(pistonPushCandidate);
               if (pushOffset != null) {
                  this.setTargetOffset(pushOffset);
               }
            }
         }
      }
   }

   private PushOffset calcPushOffset(PistonPushCandidate pistonPushCandidate) {
      Box box = mc.player.getBoundingBox();
      Box box2 = this.getPushBox(pistonPushCandidate);
      if (!box.intersects(box2)) {
         return null;
      } else {
         double value = (Double)this.skipHeightSetting.getValue();
         return this.calcEscapeOffset(box, box2, value);
      }
   }

   private PushOffset calcEscapeOffset(Box box, Box box2, double value) {
      double value2 = this.calcAxisOverlap(box, box2, net.minecraft.util.math.Direction.Axis.Y, 1, value);
      double value3 = this.calcAxisOverlap(box, box2, net.minecraft.util.math.Direction.Axis.Y, -1, value);
      if (!(value2 > 0.0) || !(value3 <= 0.0) && !(value2 < value3)) {
         return value3 > 0.0 ? new PushOffset(net.minecraft.util.math.Direction.Axis.Y, -1, value3) : null;
      } else {
         return new PushOffset(net.minecraft.util.math.Direction.Axis.Y, 1, value2);
      }
   }

   private double calcAxisOverlap(Box box, Box box2, net.minecraft.util.math.Direction.Axis axis2, int index, double value) {
      double value2;
      double value3;
      double value4;
      double value5;
      switch (AntiPushAxisSwitchMap.intArray[axis2.ordinal()]) {
         case 1:
            value2 = box.minX;
            value3 = box.maxX;
            value4 = box2.minX;
            value5 = box2.maxX;
            break;
         case 2:
            value2 = box.minY;
            value3 = box.maxY;
            value4 = box2.minY;
            value5 = box2.maxY;
            break;
         case 3:
            value2 = box.minZ;
            value3 = box.maxZ;
            value4 = box2.minZ;
            value5 = box2.maxZ;
            break;
         default:
            return -1.0;
      }

      if (value3 <= value4 || value2 >= value5) {
         return -1.0;
      } else {
         return index > 0 ? value5 - value2 + value : value3 - value4 + value;
      }
   }

   private void setTargetOffset(PushOffset pushOffset) {
      double value = pushOffset.ratio;
      double value2 = (Double)this.stepSizeSetting.getValue();
      if (this.axis != null && this.axis != pushOffset.axis) {
         this.resetState();
      }

      this.axis = pushOffset.axis;
      this.countValue = pushOffset.countValue;
      if (this.ratio < value) {
         this.ratio = Math.min(this.ratio + value2, value);
      }

      this.sendPushCorrection();
      this.flagValue = true;
   }

   private void tickPushRecovery() {
      double value = (Double)this.stepSizeSetting.getValue();
      this.ratio -= value;
      if (this.ratio <= 0.001) {
         this.resetState();
      } else {
         this.sendPushCorrection();
      }
   }

   private void sendPushCorrection() {
      if (mc.player != null && mc.player.networkHandler != null) {
         double value = 0.0;
         double value2 = 0.0;
         double value3 = 0.0;
         double value4 = this.ratio * (double)this.countValue;
         switch (AntiPushAxisSwitchMap.intArray[this.axis.ordinal()]) {
            case 1:
               value = value4;
               break;
            case 2:
               value2 = value4;
               break;
            case 3:
               value3 = value4;
         }

         int index = Math.min((Integer)this.maxPacketsSetting.getValue(), (int)Math.ceil(Math.abs(value4) / 0.0624));
         index = Math.max(index, 1);
         if (index == 1) {
            mc.player
               .networkHandler
               .sendPacket(
                  new net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.PositionAndOnGround(
                     mc.player.getX() + value,
                     mc.player.getY() + value2,
                     mc.player.getZ() + value3,
                     mc.player.isOnGround(),
                     mc.player.horizontalCollision
                  )
               );
         } else {
            for (int i = 1; i <= index; i++) {
               double value5 = (double)i / (double)index;
               mc.player
                  .networkHandler
                  .sendPacket(
                     new net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.PositionAndOnGround(
                        mc.player.getX() + value * value5,
                        mc.player.getY() + value2 * value5,
                        mc.player.getZ() + value3 * value5,
                        mc.player.isOnGround(),
                        mc.player.horizontalCollision
                     )
                  );
            }
         }
      }
   }

   private PistonPushCandidate findPistonCandidate() {
      if (mc.world != null && mc.player != null) {
         Vec3d vec = mc.player.getEntityPos();
         byte value = 6;
         BlockPos pos = mc.player.getBlockPos();
         PistonPushCandidate pistonPushCandidate = null;
         double value2 = 1.7976931348623157E308;

         for (int i = -6; i <= value; i++) {
            for (int j = -6; j <= value; j++) {
               for (int k = -6; k <= value; k++) {
                  BlockPos pos2 = pos.add(i, j, k);
                  BlockState state = mc.world.getBlockState(pos2);
                  Block block = state.getBlock();
                  if (block == Blocks.MOVING_PISTON
                     && mc.world.getBlockEntity(pos2) instanceof PistonBlockEntity pistonBlockEntity
                     && pistonBlockEntity.isExtending()
                     && pistonBlockEntity.getProgress(0.0F) < 1.0F) {
                     Direction dir = pistonBlockEntity.getMovementDirection();
                     double value3 = Vec3d.ofCenter(pos2).squaredDistanceTo(vec);
                     if (value3 < value2) {
                        value2 = value3;
                        pistonPushCandidate = new PistonPushCandidate(pos2, dir, pistonBlockEntity);
                     }
                  }

                  if (block instanceof PistonBlock && !(Boolean)state.get(PistonBlock.EXTENDED)) {
                     Direction dir2 = (Direction)state.get(PistonBlock.FACING);
                     if (this.isPistonPushable(pos2, state)) {
                        double value4 = Vec3d.ofCenter(pos2).squaredDistanceTo(vec);
                        if (value4 < value2) {
                           value2 = value4;
                           pistonPushCandidate = new PistonPushCandidate(pos2, dir2, null);
                        }
                     }
                  }
               }
            }
         }

         return pistonPushCandidate;
      } else {
         return null;
      }
   }

   private boolean isPistonPushable(BlockPos pos, BlockState state) {
      Direction dir = (Direction)state.get(PistonBlock.FACING);
      Direction[] value = Direction.values();

      for (Direction dir2 : value) {
         if (dir2 != dir) {
            BlockPos pos2 = pos.offset(dir2);
            BlockState state2 = mc.world.getBlockState(pos2);
            if (state2.isOf(Blocks.REDSTONE_BLOCK)) {
               return true;
            }

            if (state2.isOf(Blocks.REDSTONE_TORCH)) {
               return true;
            }

            if (state2.isOf(Blocks.REDSTONE_WALL_TORCH)) {
               return true;
            }
         }
      }

      return false;
   }

   private Box getPushBox(PistonPushCandidate pistonPushCandidate) {
      Direction dir = pistonPushCandidate.direction;
      BlockPos pos = pistonPushCandidate.blockPos.offset(dir);
      Box box = new Box(pos);
      return Boxes.stretch(box, dir, 0.5).union(box);
   }

   private void resetState() {
      this.flagValue = false;
      this.ratio = 0.0;
      this.axis = null;
   }

   private boolean isMovementKeyPressed() {
      return mc.player == null
         ? false
         : mc.player.forwardSpeed != 0.0F
            || mc.player.sidewaysSpeed != 0.0F
            || mc.options != null
               && (
                  mc.options.forwardKey.isPressed()
                     || mc.options.backKey.isPressed()
                     || mc.options.leftKey.isPressed()
                     || mc.options.rightKey.isPressed()
               );
   }

   private boolean isCollidingWithBlock() {
      return mc.world != null
         && mc.world.getBlockCollisions(mc.player, mc.player.getBoundingBox().contract(1.0E-7)).iterator().hasNext();
   }

   @Override
   public String getPingText() {
      return !this.flagValue ? null : String.format("%.3f %s", this.ratio, this.axis != null ? this.axis.name() : "");
   }
}
