package lalahack.mod.modules.player;

import bichi.event.system.Subscribe;
import java.awt.Color;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.util.math.MathHelper;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.RotationAxis;
import lalahack.api.events.render.Render3DEvent;
import lalahack.api.events.world.PacketSendEvent;
import lalahack.mod.modules.support.Module;
import lalahack.mod.settings.enums.ui.Category;
import lalahack.util.network.ReleaseMode;
import lalahack.util.render.effects.Render2DUtil;
import lalahack.util.types.settings.Setting;
public class BlinkModule extends Module {
   public final Setting<ReleaseMode> modeSetting = this.addEnum("Mode", ReleaseMode.PULSE);
   public final Setting<Integer> maxPacketsSetting = this.addNumber("MaxPackets", 10, 10, 300);
   public final Setting<Integer> pulseDelaySetting = this.addNumber("PulseDelay", 12, 5, 100);
   public final Setting<Boolean> cancelOnDisableSetting = this.addBoolean("CancelOnDisable", false);
   public final Setting<Boolean> renderSetting = this.addBoolean("Render", true);
   public final Setting<Color> fillColorSetting = this.addColor("FillColor", 80, 255, 217, 27);
   public final Setting<Color> outlineColorSetting = this.addColor("OutlineColor", 120, 245, 255, 220);
   public final Setting<Boolean> filledSetting = this.addBoolean("Filled", true);
   public final Setting<Boolean> outlineSetting = this.addBoolean("Outline", true);
   public final Setting<Float> lineWidthSetting = this.addNumber("LineWidth", 1.5F, 0.5F, 5.0F, 0.1F);
   private final Queue queue = new ConcurrentLinkedQueue();
   private boolean flagValue;
   private double ratio;
   private double renderY;
   private double renderZ;
   private float amount;
   private float renderPitch;
   private double targetX;
   private double targetY;
   private double targetZ;
   private float targetYaw;
   private float targetPitch;
   private boolean onGround;
   private int countValue;
   private boolean blinkActive;

   public BlinkModule() {
      super("Blink", "Buffers movement packets to simulate fake lag and instant teleportation.", Category.PLAYER);
      this.pulseDelaySetting.setVisibility(this::pulseDelayVisibility);
      this.fillColorSetting.setVisibility(this::fillColorVisibility);
      this.outlineColorSetting.setVisibility(this::outlineColorVisibility);
      this.lineWidthSetting.setVisibility(this::lineWidthVisibility);
   }

   @Override
   public void onEnable() {
      this.queue.clear();
      this.countValue = 0;
      this.blinkActive = false;
      this.flagValue = mc.player != null && mc.world != null && (Boolean)this.renderSetting.getValue();
      if (this.flagValue) {
         this.ratio = mc.player.getX();
         this.renderY = mc.player.getY();
         this.renderZ = mc.player.getZ();
         this.amount = mc.player.getYaw();
         this.renderPitch = mc.player.getPitch();
         this.capturePlayerState(mc.player);
      }
   }

   @Override
   public void onDisable() {
      this.flagValue = false;
      if ((Boolean)this.cancelOnDisableSetting.getValue()) {
         this.queue.clear();
      } else {
         this.flushQueue();
      }
   }

   @Override
   public void onTick() {
      if (isNotInGame()) {
         this.flagValue = false;
         this.queue.clear();
      } else {
         this.interpolateToLatest();
         if (this.modeSetting.getValue() == ReleaseMode.PULSE) {
            this.countValue++;
            if (this.countValue >= (Integer)this.pulseDelaySetting.getValue()) {
               this.flushQueue();
               this.countValue = 0;
               this.capturePlayerState(mc.player);
            }
         } else {
            if (this.modeSetting.getValue() == ReleaseMode.MANUAL && this.queue.size() >= (Integer)this.maxPacketsSetting.getValue()) {
               this.syncState();
            }
         }
      }
   }

   @Subscribe
   public void onPacketSendEvent(PacketSendEvent event) {
      if (!isNotInGame() && !this.blinkActive) {
         if (event.getPacket() instanceof PlayerMoveC2SPacket playerMoveC2SPacket) {
            if (this.modeSetting.getValue() == ReleaseMode.SLOW_RELEASE && this.queue.size() >= (Integer)this.maxPacketsSetting.getValue()) {
               Packet packet = (Packet)this.queue.poll();
               if (packet instanceof PlayerMoveC2SPacket polledMovePacket && mc.player.networkHandler != null) {
                  this.blinkActive = true;

                  try {
                     mc.player.networkHandler.sendPacket(polledMovePacket);
                     this.capturePacketState(polledMovePacket);
                  } finally {
                     this.blinkActive = false;
                  }
               }
            }

            this.queue.add(playerMoveC2SPacket);
            event.cancel();
         }
      }
   }

   @Override
   public void onRender3D(Render3DEvent event) {
      if (this.flagValue && (Boolean)this.renderSetting.getValue() && !isNotInGame()) {
         if (!mc.options.getPerspective().isFirstPerson() || !(this.sqrt(mc.player) <= 1.0)) {
            Color color = this.filledSetting.getValue() ? (Color)this.fillColorSetting.getValue() : new Color(0, 0, 0, 0);
            Color color2 = this.outlineSetting.getValue() ? (Color)this.outlineColorSetting.getValue() : new Color(0, 0, 0, 0);
            if (color.getAlpha() > 0 || color2.getAlpha() > 0) {
               MatrixStack matrices = event.getMatrices();
               Vec3d vec = mc.gameRenderer.getCamera().getCameraPos();
               matrices.push();
               matrices.translate(this.ratio - vec.x, this.renderY - vec.y, this.renderZ - vec.z);
               matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-this.amount));
               matrices.translate(-(this.ratio - vec.x), -(this.renderY - vec.y), -(this.renderZ - vec.z));
               this.renderBlinkBoxes(matrices, color, color2);
               matrices.pop();
            }
         }
      }
   }

   private void flushQueue() {
      if (mc.player != null && mc.player.networkHandler != null && !this.queue.isEmpty()) {
         this.blinkActive = true;

         try {
            while (!this.queue.isEmpty()) {
               mc.player.networkHandler.sendPacket((Packet)this.queue.poll());
            }
         } finally {
            this.blinkActive = false;
         }
      }
   }

   private void capturePlayerState(PlayerEntity player) {
      this.targetX = player.getX();
      this.targetY = player.getY();
      this.targetZ = player.getZ();
      this.targetYaw = player.getYaw();
      this.targetPitch = player.getPitch();
      this.onGround = player.isOnGround();
   }

   private void capturePacketState(PlayerMoveC2SPacket playerMoveC2SPacket) {
      this.targetX = playerMoveC2SPacket.getX(this.targetX);
      this.targetY = playerMoveC2SPacket.getY(this.targetY);
      this.targetZ = playerMoveC2SPacket.getZ(this.targetZ);
      this.targetYaw = playerMoveC2SPacket.getYaw(this.targetYaw);
      this.targetPitch = playerMoveC2SPacket.getPitch(this.targetPitch);
      this.onGround = playerMoveC2SPacket.isOnGround();
   }

   private void interpolateToLatest() {
      if (this.flagValue) {
         double value = this.ratio;
         double value2 = this.renderY;
         double value3 = this.renderZ;
         this.ratio = MathHelper.lerp(0.35, value, this.targetX);
         this.renderY = MathHelper.lerp(0.35, value2, this.targetY);
         this.renderZ = MathHelper.lerp(0.35, value3, this.targetZ);
         if (Math.abs(this.ratio - this.targetX) < 0.002) {
            this.ratio = this.targetX;
         }

         if (Math.abs(this.renderY - this.targetY) < 0.002) {
            this.renderY = this.targetY;
         }

         if (Math.abs(this.renderZ - this.targetZ) < 0.002) {
            this.renderZ = this.targetZ;
         }

         this.amount = MathHelper.lerpAngleDegrees(0.35F, this.amount, this.targetYaw);
         this.renderPitch = MathHelper.lerpAngleDegrees(0.35F, this.renderPitch, this.targetPitch);
      }
   }

   private double sqrt(PlayerEntity player) {
      return Math.sqrt(player.squaredDistanceTo(this.ratio, this.renderY, this.renderZ));
   }

   private void renderBlinkBoxes(MatrixStack matrices, Color color, Color color2) {
      this.renderBoxes(
         matrices,
         new Box(this.ratio - 0.22, this.renderY + 0.72, this.renderZ - 0.12, this.ratio + 0.22, this.renderY + 1.42, this.renderZ + 0.12),
         color,
         color2
      );
      this.renderBoxes(
         matrices,
         new Box(this.ratio - 0.34, this.renderY + 0.72, this.renderZ - 0.1, this.ratio - 0.22, this.renderY + 1.4, this.renderZ + 0.1),
         color,
         color2
      );
      this.renderBoxes(
         matrices,
         new Box(this.ratio + 0.22, this.renderY + 0.72, this.renderZ - 0.1, this.ratio + 0.34, this.renderY + 1.4, this.renderZ + 0.1),
         color,
         color2
      );
      this.renderBoxes(
         matrices,
         new Box(this.ratio - 0.21, this.renderY, this.renderZ - 0.1, this.ratio - 0.01, this.renderY + 0.72, this.renderZ + 0.1),
         color,
         color2
      );
      this.renderBoxes(
         matrices,
         new Box(this.ratio + 0.01, this.renderY, this.renderZ - 0.1, this.ratio + 0.21, this.renderY + 0.72, this.renderZ + 0.1),
         color,
         color2
      );
      Vec3d vec = mc.gameRenderer.getCamera().getCameraPos();
      matrices.push();
      matrices.translate(this.ratio - vec.x, this.renderY + 1.42 - vec.y, this.renderZ - vec.z);
      matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(this.renderPitch));
      matrices.translate(-(this.ratio - vec.x), -(this.renderY + 1.42 - vec.y), -(this.renderZ - vec.z));
      this.renderBoxes(
         matrices,
         new Box(this.ratio - 0.24, this.renderY + 1.42, this.renderZ - 0.24, this.ratio + 0.24, this.renderY + 1.9, this.renderZ + 0.24),
         color,
         color2
      );
      matrices.pop();
   }

   private void renderBoxes(MatrixStack matrices, Box box, Color color, Color color2) {
      if (color.getAlpha() > 0) {
         Render2DUtil.drawBoxOutline(matrices, box, color);
      }

      if (color2.getAlpha() > 0) {
         Render2DUtil.drawBoxOutlineWithWidth(matrices, box, color2, (Float)this.lineWidthSetting.getValue());
      }
   }

   @Override
   public String getPingText() {
      return Integer.toString(this.queue.size());
   }

   private boolean lineWidthVisibility(Float value) {
      return (Boolean)this.outlineSetting.getValue();
   }

   private boolean outlineColorVisibility(Color color) {
      return (Boolean)this.outlineSetting.getValue();
   }

   private boolean fillColorVisibility(Color color) {
      return (Boolean)this.filledSetting.getValue();
   }

   private boolean pulseDelayVisibility(Integer integer) {
      return this.modeSetting.getValue() == ReleaseMode.PULSE;
   }
}
