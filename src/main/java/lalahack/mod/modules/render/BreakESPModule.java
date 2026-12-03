package lalahack.mod.modules.render;

import bichi.event.system.Subscribe;
import java.awt.Color;
import java.text.DecimalFormat;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.network.packet.s2c.play.BlockBreakingProgressS2CPacket;
import net.minecraft.block.BlockState;
import net.minecraft.client.util.math.MatrixStack;
import lalahack.api.events.render.Render3DEvent;
import lalahack.api.events.world.PacketInboundEvent;
import lalahack.mod.modules.support.Module;
import lalahack.mod.settings.enums.general.EasingFunction2;
import lalahack.mod.settings.enums.ui.Category;
import lalahack.util.entity.world.BreakProgressEntry;
import lalahack.util.render.effects.Render2DUtil;
import lalahack.util.types.settings.Setting;

public final class BreakESPModule extends Module {
   public static BreakESPModule breakESPModule;
   public final Setting<Boolean> progressSetting = this.addBoolean("Progress", true);
   public final Setting<Float> damageSetting = this.addNumber("Damage", 0.64F, 0.0F, 2.0F, 0.01F);
   public final Setting<Color> boxSetting = this.addColor("Box", 225, 62, 73, 134);
   public final Setting<Color> fillSetting = this.addColor("Fill", 234, 36, 36, 52);
   public final Setting<Color> friendBoxSetting = this.addColor("FriendBox", 30, 169, 60, 255);
   public final Setting<Color> friendFillSetting = this.addColor("FriendFill", 30, 169, 50, 78);
   public final Setting setting = this.addEnum("Ease", EasingFunction2.OUT_CUBIC);
   public final Setting<Boolean> secondSetting = this.addBoolean("Second", true);
   public final Setting<Color> secondBoxSetting = this.addColor("SecondBox", 255, 255, 255, 255);
   public final Setting<Color> secondFillSetting = this.addColor("SecondFill", 255, 255, 255, 24);
   private final Map<Integer, BreakProgressEntry> mapValue = new ConcurrentHashMap<>();
   private final Map<Integer, BreakProgressEntry> breakProgressEntries = new ConcurrentHashMap<>();
   private final DecimalFormat decimalFormat = new DecimalFormat("0.0");
   private static final Color color = new Color(255, 6, 6);
   private static final Color completedColor = new Color(0, 255, 12);
   private static final Color doubleMineColor = new Color(255, 179, 96);

   public BreakESPModule() {
      super("BreakESP", "Shows remote players' block-breaking progress.", Category.RENDER);
      breakESPModule = this;
      this.boxSetting.setDescription("Outline for normal remote breaks.");
      this.fillSetting.setDescription("Fill for normal remote breaks.");
   }

   @Override
   public void onDisable() {
      this.mapValue.clear();
      this.breakProgressEntries.clear();
   }

   @Override
   public void onTick() {
      if (!isNotInGame()) {
         long now = System.currentTimeMillis();
         this.mapValue.entrySet().removeIf(entry -> this.lambdaOnTickProgress(now, entry));
         this.breakProgressEntries.entrySet().removeIf(entry -> lambdaOnTickCleanup(now, entry));
      }
   }

   private boolean isEntryRenderable(BreakProgressEntry breakProgressEntry, long time) {
      PlayerEntity player = breakProgressEntry.getPlayer();
      if (player != null && player.isAlive() && !(mc.player.squaredDistanceTo(player) > 4096.0)) {
         BlockState state = mc.world.getBlockState(breakProgressEntry.blockPos);
         if (state.isAir()) {
            breakProgressEntry.broken = true;
            return breakProgressEntry.getElapsedTime(time) > 500L;
         } else {
            breakProgressEntry.ratio = Math.max(50.0, estimateBreakMillis(breakProgressEntry.blockPos, false));
            if (!breakProgressEntry.broken && (double)breakProgressEntry.getElapsedTime(time) > Math.max(1500.0, breakProgressEntry.ratio * 2.5)) {
               breakProgressEntry.flagValue = true;
            }

            return breakProgressEntry.flagValue && breakProgressEntry.getElapsedTime(time) > 300L;
         }
      } else {
         return true;
      }
   }

   @Subscribe
   public void onPacketReceiveEvent(PacketInboundEvent event) {
      if (!isNotInGame() && event.getPacket() instanceof BlockBreakingProgressS2CPacket blockBreakingProgressS2CPacket) {
         int index = blockBreakingProgressS2CPacket.getEntityId();
         BlockPos pos = blockBreakingProgressS2CPacket.getPos();
         if (!(mc.world.getEntityById(index) instanceof PlayerEntity player) || player == mc.player) {
            return;
         }

         if (!(player.getEyePos().squaredDistanceTo(Vec3d.ofCenter(pos)) > 64.0)) {
            int index2 = blockBreakingProgressS2CPacket.getProgress();
            if (index2 >= 10) {
               this.mapValue.remove(index);
               this.breakProgressEntries.remove(index);
            } else {
               long now = System.currentTimeMillis();
               BreakProgressEntry breakProgressEntry = (BreakProgressEntry)this.mapValue.get(index);
               if (breakProgressEntry != null && !breakProgressEntry.blockPos.equals(pos)) {
                  this.breakProgressEntries.put(index, breakProgressEntry);
                  breakProgressEntry = new BreakProgressEntry(this, pos, index, false);
                  this.mapValue.put(index, breakProgressEntry);
               } else if (breakProgressEntry == null) {
                  breakProgressEntry = new BreakProgressEntry(this, pos, index, false);
                  this.mapValue.put(index, breakProgressEntry);
               }

               breakProgressEntry.lastUpdateTime = now;
            }
         }
      }
   }

   @Override
   public void onRender3D(Render3DEvent event) {
      if (!isNotInGame()) {
         for (BreakProgressEntry breakProgressEntry : this.mapValue.values()) {
            this.renderBreakProgress(event, breakProgressEntry, false);
         }

         if ((Boolean)this.secondSetting.getValue()) {
            for (BreakProgressEntry breakProgressEntry2 : this.breakProgressEntries.values()) {
               if (breakProgressEntry2 != null && !breakProgressEntry2.blockPos.equals(this.mapValue.getOrDefault(breakProgressEntry2.countValue, breakProgressEntry2).blockPos)) {
                  this.renderBreakProgress(event, breakProgressEntry2, true);
               }
            }
         }
      }
   }

   private void renderBreakProgress(Render3DEvent event, BreakProgressEntry breakProgressEntry, boolean flag) {
      PlayerEntity player = breakProgressEntry.getPlayer();
      if (player != null && breakProgressEntry.blockPos != null && (breakProgressEntry.broken || !breakProgressEntry.flagValue)) {
         double now = breakProgressEntry.broken ? 1.0 : Math.min(1.0, (double)breakProgressEntry.max(System.currentTimeMillis()) / breakProgressEntry.ratio);
         double value = (double)((EasingFunction2)this.setting.getValue()).easeClamped((float)now);
         double value2 = 0.5 * (1.0 - value);
         Box box = new Box(breakProgressEntry.blockPos).expand(-value2);
         Color color4 = flag
            ? (Color)this.secondFillSetting.getValue()
            : (this.isFriend(player) ? (Color)this.friendFillSetting.getValue() : (Color)this.fillSetting.getValue());
         Color color5 = flag
            ? (Color)this.secondBoxSetting.getValue()
            : (this.isFriend(player) ? (Color)this.friendBoxSetting.getValue() : (Color)this.boxSetting.getValue());
         if (color4.getAlpha() > 0) {
            Render2DUtil.drawBoxOutline(event.getMatrices(), box, color4);
         }

         if (color5.getAlpha() > 0) {
            Render2DUtil.drawBoxOutlineWithWidth(event.getMatrices(), box, color5, 1.0F);
         }

         if ((Boolean)this.progressSetting.getValue()) {
            String text = flag ? "Double" : (breakProgressEntry.flagValue ? "Failed" : (breakProgressEntry.broken ? "Broke" : this.decimalFormat.format(now * 100.0)));
            int index = flag
               ? doubleMineColor.getRGB()
               : (
                  breakProgressEntry.broken
                     ? (mc.world.getBlockState(breakProgressEntry.blockPos).isAir() ? completedColor.getRGB() : color.getRGB())
                     : lerpColor(color, completedColor, now).getRGB()
               );
            this.drawProgressLabel(event.getMatrices(), player.getName().getString(), breakProgressEntry.blockPos, 0.15, Color.WHITE.getRGB());
            this.drawProgressLabel(event.getMatrices(), text, breakProgressEntry.blockPos, -0.15, index);
         } else {
            this.drawProgressLabel(event.getMatrices(), player.getName().getString(), breakProgressEntry.blockPos, 0.0, Color.WHITE.getRGB());
         }
      }
   }

   private void drawProgressLabel(MatrixStack matrices, String text, BlockPos pos, double value, int index) {
      Render2DUtil.drawText3D(Vec3d.ofCenter(pos).add(0.0, value, 0.0), text, 1.0F, 14.5F, index, true);
   }

   private boolean isFriend(PlayerEntity player) {
      return lalahack.LaLaHack.friendManager != null && lalahack.LaLaHack.friendManager.isFriend(player);
   }

   public static double estimateBreakMillis(BlockPos pos, boolean flag) {
      if (breakESPModule != null && !isNotInGame()) {
         BlockState state = mc.world.getBlockState(pos);
         float value = state.calcBlockBreakingDelta(mc.player, mc.world, pos);
         return value <= 0.0F ? 100000.0 : 1000.0 / ((double)value * 20.0) * (double)((Float)breakESPModule.damageSetting.getValue()).floatValue();
      } else {
         return 1000.0;
      }
   }

   private static Color lerpColor(Color color, Color completedColor, double value) {
      value = Math.max(0.0, Math.min(1.0, value));
      return new Color(
         (int)Math.round((double)color.getRed() + (double)(completedColor.getRed() - color.getRed()) * value),
         (int)Math.round((double)color.getGreen() + (double)(completedColor.getGreen() - color.getGreen()) * value),
         (int)Math.round((double)color.getBlue() + (double)(completedColor.getBlue() - color.getBlue()) * value)
      );
   }

   private static boolean lambdaOnTickCleanup(long time, Entry entry) {
      BreakProgressEntry breakProgressEntry = (BreakProgressEntry)entry.getValue();
      return breakProgressEntry == null || breakProgressEntry.getPlayer() == null || breakProgressEntry.getElapsedTime(time) > 1600L || mc.world.getBlockState(breakProgressEntry.blockPos).isAir();
   }

   private boolean lambdaOnTickProgress(long time, Entry entry) {
      return this.isEntryRenderable((BreakProgressEntry)entry.getValue(), time);
   }
}
