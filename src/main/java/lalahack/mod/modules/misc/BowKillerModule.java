package lalahack.mod.modules.misc;

import bichi.event.system.Subscribe;
import net.minecraft.util.Hand;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Items;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.network.packet.Packet;
import net.minecraft.block.BlockState;
import net.minecraft.network.packet.s2c.play.PlayerPositionLookS2CPacket;
import net.minecraft.network.packet.c2s.play.TeleportConfirmC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.PositionAndOnGround;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.Full;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.OnGroundOnly;
import net.minecraft.network.packet.c2s.play.VehicleMoveC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket.Action;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket.Mode;
import net.minecraft.network.packet.c2s.play.PlayerInteractItemC2SPacket;
import net.minecraft.util.math.MathHelper;
import lalahack.api.events.lifecycle.ClientTickEvent;
import lalahack.api.events.world.PacketInboundEvent;
import lalahack.api.events.world.PacketSendEvent;
import lalahack.mod.modules.support.Module;
import lalahack.mod.settings.enums.ui.Category;
import lalahack.util.types.enums.GroundMode;
import lalahack.util.types.settings.Setting;
public class BowKillerModule extends Module {
   public static BowKillerModule INSTANCE;
   public final Setting<GroundMode> modeSetting = this.addEnum("Mode", GroundMode.Default);
   public final Setting<Double> runsSetting = this.addNumber("Runs", 10.0, 0.0, 200.0, 1.0);
   public final Setting<Double> bufferSetting = this.addNumber("Buffer", 70.0, 0.0, 200.0, 1.0);
   public final Setting<Integer> teleportsSetting = this.addNumber("Teleports", 0, 0, 100);
   public final Setting<Integer> intervalSetting = this.addNumber("Interval", 25, 0, 100);
   public final Setting<Boolean> alwaysSetting = this.addBoolean("Always", false);
   public final Setting<Boolean> rotateSetting = this.addBoolean("Rotate", false);
   public final Setting<Boolean> predictSetting = this.addBoolean("Predict", false);
   public final Setting<Integer> ticksSetting = this.addNumber("Ticks", 1, 0, 5);
   public final Setting<Integer> heightSetting = this.addNumber("Height", 10, 0, 170);
   private int countValue = 0;
   private boolean flagValue = false;
   private int lastTeleportId = 0;

   public BowKillerModule() {
      super("BowKiller", "Instant bow exploit that deals insane damage.", Category.MISC);
      INSTANCE = this;
      this.heightSetting.setVisibility(this::heightVisibility);
      this.predictSetting.setVisibility(this::predictVisibility);
      this.ticksSetting.setVisibility(this::ticksVisibility);
   }

   @Override
   public void onEnable() {
      this.countValue = 0;
      this.flagValue = false;
      this.lastTeleportId = 0;
   }

   @Subscribe
   public void onTickEvent(ClientTickEvent event) {
      if (!isNotInGame()) {
         if (!mc.player.getStackInHand(Hand.MAIN_HAND).isOf(Items.BOW)
            && !mc.player.getStackInHand(Hand.OFF_HAND).isOf(Items.BOW)) {
            this.flagValue = false;
            this.countValue = 0;
         } else {
            if (mc.player.isUsingItem()) {
               if (this.flagValue) {
                  this.countValue++;
               }
            } else {
               this.countValue = 0;
            }
         }
      }
   }

   @Subscribe
   public void onPacketReceiveEvent(PacketInboundEvent event) {
      if (!isNotInGame()) {
         if (event.getPacket() instanceof PlayerPositionLookS2CPacket playerPositionLookS2CPacket) {
            this.lastTeleportId = playerPositionLookS2CPacket.teleportId();
         }
      }
   }

   @Subscribe
   public void onPacketSendEvent(PacketSendEvent event) {
      if (!isNotInGame()) {
         if (event.getPacket() instanceof PlayerInteractItemC2SPacket
            && mc.player.isOnGround()
            && (
               mc.player.getStackInHand(Hand.MAIN_HAND).isOf(Items.BOW)
                  || mc.player.getStackInHand(Hand.OFF_HAND).isOf(Items.BOW)
            )) {
            this.flagValue = true;
         }

         if (event.getPacket() instanceof PlayerActionC2SPacket playerActionC2SPacket
            && playerActionC2SPacket.getAction() == net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket.Action.RELEASE_USE_ITEM
            && (
               mc.player.getStackInHand(Hand.MAIN_HAND).isOf(Items.BOW)
                  || mc.player.getStackInHand(Hand.OFF_HAND).isOf(Items.BOW)
            )) {
            this.flagValue = false;
            this.sendPacket(new ClientCommandC2SPacket(mc.player, net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket.Mode.START_SPRINTING));
            if ((double)this.countValue < (Double)this.runsSetting.getValue() * 2.0 && !(Boolean)this.alwaysSetting.getValue()) {
               return;
            }

            boolean flag = mc.player.horizontalCollision;
            int index = (int)((Double)this.runsSetting.getValue() + (Double)this.bufferSetting.getValue());

            for (int i = 0; i < index; i++) {
               if ((Integer)this.intervalSetting.getValue() != 0 && i != 0 && i % (Integer)this.intervalSetting.getValue() == 0) {
                  for (int j = 0; j < this.teleportsSetting.getValue(); j++) {
                     this.sendPacket(new TeleportConfirmC2SPacket(this.lastTeleportId));
                  }
               }

               float[] values = this.calcTargetRotation();
               float value = values != null ? values[0] : mc.player.getYaw();
               float value2 = values != null ? values[1] : mc.player.getPitch();
               if (this.modeSetting.getValue() == GroundMode.Default) {
                  this.sendPacket(
                     new net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.Full(
                        mc.player.getX(),
                        mc.player.getY() + 1.3E-13,
                        mc.player.getZ(),
                        value,
                        value2,
                        true,
                        flag
                     )
                  );
                  this.sendPacket(
                     new net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.Full(
                        mc.player.getX(),
                        mc.player.getY() + 2.7E-13,
                        mc.player.getZ(),
                        value,
                        value2,
                        false,
                        flag
                     )
                  );
               } else if (this.modeSetting.getValue() == GroundMode.Height) {
                  this.shootVerticalBow((Integer)this.heightSetting.getValue());
                  mc.player.setOnGround(true);
               }
            }

            this.countValue = 0;
         }
      }
   }

   private void shootVerticalBow(int index) {
      int index2 = this.findVerticalClearance(index);
      int index3 = (int)Math.abs((double)index2 / 10.0);
      index3 = index3 > 20 ? 1 : index3;
      BlockPos pos = mc.player.getBlockPos();
      BlockPos pos2 = pos.add(0, index2, 0);
      BlockPos pos3 = pos.add(0, index2 + 1, 0);
      Vec3d vec = mc.player.getEntityPos();
      boolean flag = mc.player.horizontalCollision;
      if (this.areBothReplaceable(pos2, pos3)) {
         Entity entity = mc.player.getVehicle();
         if (entity != null) {
            for (int i = 0; i < index3 - 1; i++) {
               this.sendPacket(VehicleMoveC2SPacket.fromVehicle(entity));
            }

            double value = entity.getX();
            double value2 = entity.getY();
            double value3 = entity.getZ();
            entity.setPosition(value, value2 + (double)index2, value3);
            this.sendPacket(VehicleMoveC2SPacket.fromVehicle(entity));

            for (int j = 0; j < 2; j++) {
               entity.setPosition(vec);
               this.sendPacket(VehicleMoveC2SPacket.fromVehicle(entity));
            }
         } else {
            for (int k = 0; k < index3 - 1; k++) {
               this.sendPacket(new net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.OnGroundOnly(false, flag));
            }

            this.sendPacket(
               new net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.PositionAndOnGround(
                  mc.player.getX(), mc.player.getY() + (double)index2, mc.player.getZ(), false, flag
               )
            );

            for (int l = 0; l < 2; l++) {
               this.sendPacket(new net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.PositionAndOnGround(vec.x, vec.y, vec.z, false, flag));
            }
         }
      }
   }

   private int findVerticalClearance(int index) {
      BlockPos pos = mc.player.getBlockPos();

      for (int i = pos.getY() + index; i > pos.getY(); i--) {
         BlockPos pos2 = new BlockPos(pos.getX(), i, pos.getZ());
         if (this.areBothReplaceable(pos2, pos2.up())) {
            return i - pos.getY();
         }
      }

      return 0;
   }

   private boolean areBothReplaceable(BlockPos pos, BlockPos pos2) {
      return this.isReplaceableBlock(pos) && this.isReplaceableBlock(pos2);
   }

   private boolean isReplaceableBlock(BlockPos pos) {
      BlockState state = mc.world.getBlockState(pos);
      return state.isReplaceable() && mc.world.getFluidState(pos).isEmpty() && !state.isOf(Blocks.POWDER_SNOW);
   }

   private float[] calcTargetRotation() {
      if (!(Boolean)this.rotateSetting.getValue()) {
         return null;
      } else {
         PlayerEntity player = this.findNearestTarget();
         if (player == null) {
            return null;
         } else {
            Vec3d vec = player.getEntityPos().add(0.0, (double)player.getStandingEyeHeight() / 2.0, 0.0);
            if ((Boolean)this.predictSetting.getValue()) {
               Vec3d vec2 = player.getVelocity();
               vec = vec.add(vec2.multiply((double)((Integer)this.ticksSetting.getValue()).intValue()));
            }

            return this.calcAnglesTo(mc.player.getEyePos(), vec);
         }
      }
   }

   private PlayerEntity findNearestTarget() {
      double value = 1.7976931348623157E308;
      PlayerEntity player = null;

      for (PlayerEntity player2 : mc.world.getPlayers()) {
         if (player2 != mc.player && player2.isAlive() && !player2.isSpectator() && (lalahack.LaLaHack.friendManager == null || !lalahack.LaLaHack.friendManager.isFriend(player2))) {
            double value2 = mc.player.squaredDistanceTo(player2);
            if (value2 < value) {
               value = value2;
               player = player2;
            }
         }
      }

      return player;
   }

   private float[] calcAnglesTo(Vec3d vec, Vec3d vec2) {
      double value = vec2.x - vec.x;
      double value2 = vec2.y - vec.y;
      double value3 = vec2.z - vec.z;
      double value4 = Math.sqrt(value * value + value3 * value3);
      float value5 = (float)Math.toDegrees(Math.atan2(value3, value)) - 90.0F;
      float value6 = (float)(-Math.toDegrees(Math.atan2(value2, value4)));
      return new float[]{
         mc.player.getYaw() + MathHelper.wrapDegrees(value5 - mc.player.getYaw()),
         mc.player.getPitch() + MathHelper.wrapDegrees(value6 - mc.player.getPitch())
      };
   }

   private void sendPacket(Packet packet) {
      if (mc.player != null && mc.player.networkHandler != null) {
         mc.player.networkHandler.sendPacket(packet);
      }
   }

   private boolean ticksVisibility(Integer integer) {
      return (Boolean)this.rotateSetting.getValue();
   }

   private boolean predictVisibility(Boolean value) {
      return (Boolean)this.rotateSetting.getValue();
   }

   private boolean heightVisibility(Integer integer) {
      return this.modeSetting.getValue() == GroundMode.Height;
   }
}
