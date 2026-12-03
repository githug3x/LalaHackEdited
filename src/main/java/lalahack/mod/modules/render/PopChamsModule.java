package lalahack.mod.modules.render;

import bichi.event.system.Subscribe;
import java.awt.Color;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.network.packet.s2c.play.EntityStatusS2CPacket;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.RotationAxis;
import lalahack.api.events.lifecycle.TotemPopEvent;
import lalahack.api.events.render.Render3DEvent;
import lalahack.api.events.world.PacketInboundEvent;
import lalahack.mod.modules.support.Module;
import lalahack.mod.settings.enums.render.ColorMode2;
import lalahack.mod.settings.enums.ui.Category;
import lalahack.util.entity.combat.PopChamsSnapshot;
import lalahack.util.misc.game.FakePlayerVisual;
import lalahack.util.render.cache.ColorMode;
import lalahack.util.render.effects.Render2DUtil;
import lalahack.util.types.settings.Setting;
public class PopChamsModule extends Module {
   public final Setting<FakePlayerVisual> modelSetting = this.addEnum("Model", FakePlayerVisual.BOX);
   public final Setting<ColorMode2> colorModeSetting = this.addEnum("ColorMode", ColorMode2.CUSTOM);
   public final Setting<Color> fillColorSetting = this.addColor("FillColor", new Color(106, 175, 213, 60));
   public final Setting<Color> outlineColorSetting = this.addColor("OutlineColor", new Color(121, 193, 222, 255));
   public final Setting<Boolean> filledSetting = this.addBoolean("Filled", true);
   public final Setting<Boolean> outlineSetting = this.addBoolean("Outline", true);
   public final Setting<Float> lineWidthSetting = this.addNumber("LineWidth", 1.5F, 0.5F, 5.0F, 0.1F);
   public final Setting<Double> riseSetting = this.addNumber("Rise", 0.0, 0.0, 5.0, 0.1);
   public final Setting<Long> durationSetting = this.addNumber("Duration", 1500L, 400L, 4000L, 100L);
   public final Setting<Double> scaleExpandSetting = this.addNumber("ScaleExpand", 0.0, 0.0, 0.5, 0.01);
   public final Setting<Boolean> selfSetting = this.addBoolean("Self", false);
   public final Setting<Integer> maxGhostsSetting = this.addNumber("MaxGhosts", 6, 1, 20);
   public final Setting<Boolean> testSetting = this.addBoolean("Test", false);
   private final List<PopChamsSnapshot> listValue = new CopyOnWriteArrayList();
   private final Map<Integer, Long> mapValue = new ConcurrentHashMap();

   public PopChamsModule() {
      super("PopChams", "Spawns aesthetic ascending holographic souls on totem pop.", Category.RENDER);
      this.fillColorSetting.setVisibility(this::fillColorVisible);
      this.outlineColorSetting.setVisibility(this::outlineColorVisible);
      this.lineWidthSetting.setVisibility(this::lineWidthVisible);
   }

   @Override
   public void onDisable() {
      this.clearGhosts();
   }

   @Override
   public void onUnload() {
      this.clearGhosts();
   }

   private void clearGhosts() {
      this.listValue.clear();
      this.mapValue.clear();
   }

   @Override
   public void onTick() {
      if (!isNotInGame()) {
         if ((Boolean)this.testSetting.getValue()) {
            this.testSetting.setValue(false);
            this.addGhostSnapshot(mc.player);
         }

         long now = System.currentTimeMillis();
         this.mapValue.entrySet().removeIf(entry -> PopChamsModule.isCooldownExpired(now, entry));
      } else {
         if (!this.listValue.isEmpty() || !this.mapValue.isEmpty()) {
            this.clearGhosts();
         }
      }
   }

   @Subscribe
   public void onTotemPopEvent(TotemPopEvent totemPopEvent) {
      if (!isNotInGame()) {
         PlayerEntity player = totemPopEvent.getPlayer2();
         if (player != null) {
            this.spawnGhostWithCooldown(player);
         }
      }
   }

   @Subscribe
   public void onPacketInboundEvent(PacketInboundEvent event) {
      if (!isNotInGame()) {
         if (event.getPacket() instanceof EntityStatusS2CPacket entityStatusS2CPacket && entityStatusS2CPacket.getStatus() == 35 && entityStatusS2CPacket.getEntity(mc.world) instanceof PlayerEntity player) {
            this.spawnGhostWithCooldown(player);
         }
      }
   }

   private void spawnGhostWithCooldown(PlayerEntity now) {
      if ((Boolean)this.selfSetting.getValue() || now != mc.player) {
         long now2 = System.currentTimeMillis();
         Long value = (Long)this.mapValue.get(now.getId());
         if (value == null || now2 - value >= 50L) {
            this.mapValue.put(now.getId(), now2);
            this.addGhostSnapshot(now);
         }
      }
   }

   private void addGhostSnapshot(PlayerEntity player) {

      while (this.listValue.size() >= this.maxGhostsSetting.getValue()) {
         this.listValue.remove(0);
      }

      this.listValue
         .add(
            new PopChamsSnapshot(
               player.getX(),
               player.getY(),
               player.getZ(),
               player.bodyYaw,
               player.getHeadYaw(),
               player.getPitch(),
               (Long)this.durationSetting.getValue()
            )
         );
   }

   @Subscribe
   @Override
   public void onRender3D(Render3DEvent now) {
      if (!isNotInGame() && !this.listValue.isEmpty()) {
         long now2 = System.currentTimeMillis();
         this.listValue.removeIf(snapshot -> PopChamsModule.isSnapshotExpired(now2, snapshot));
         if (!this.listValue.isEmpty()) {
            MatrixStack matrices = now.getMatrices();
            Vec3d vec = mc.gameRenderer.getCamera().getCameraPos();

            for (PopChamsSnapshot popChamsSnapshot : this.listValue) {
               long time = now2 - popChamsSnapshot.timeValue;
               float value = (float)time / (float)popChamsSnapshot.durationMillis;
               float value2 = Math.max(0.0F, 1.0F - value);
               double value3 = Math.sin((double)value * 3.141592653589793 * 0.5) * (Double)this.riseSetting.getValue();
               float value4 = 1.0F + value * ((Double)this.scaleExpandSetting.getValue()).floatValue();
               double value5 = popChamsSnapshot.ratio;
               double value6 = popChamsSnapshot.posY + value3;
               double value7 = popChamsSnapshot.posZ;
               Color color = createColor(this.resolveGhostColor(now2, popChamsSnapshot.timeValue, true), value2);
               Color color2 = createColor(this.resolveGhostColor(now2, popChamsSnapshot.timeValue, false), value2);
               if (color.getAlpha() > 2 || color2.getAlpha() > 2) {
                  matrices.push();
                  matrices.translate(value5 - vec.x, value6 - vec.y, value7 - vec.z);
                  matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-popChamsSnapshot.amount));
                  matrices.scale(value4, value4, value4);
                  matrices.translate(-(value5 - vec.x), -(value6 - vec.y), -(value7 - vec.z));
                  if (this.modelSetting.getValue() == FakePlayerVisual.BOX) {
                     Box box = new Box(value5 - 0.35, value6, value7 - 0.35, value5 + 0.35, value6 + 1.85, value7 + 0.35);
                     this.renderBox(matrices, box, color, color2);
                  } else {
                     this.renderGhostBox(matrices, value5, value6, value7, popChamsSnapshot, color, color2);
                  }

                  matrices.pop();
               }
            }
         }
      }
   }

   private void renderGhostBox(MatrixStack matrices, double value, double value2, double value3, PopChamsSnapshot popChamsSnapshot, Color color, Color color2) {
      Box box = new Box(value - 0.22, value2 + 0.72, value3 - 0.12, value + 0.22, value2 + 1.42, value3 + 0.12);
      this.renderBox(matrices, box, color, color2);
      Box box2 = new Box(value - 0.34, value2 + 0.72, value3 - 0.1, value - 0.22, value2 + 1.4, value3 + 0.1);
      Box box3 = new Box(value + 0.22, value2 + 0.72, value3 - 0.1, value + 0.34, value2 + 1.4, value3 + 0.1);
      this.renderBox(matrices, box2, color, color2);
      this.renderBox(matrices, box3, color, color2);
      Box box4 = new Box(value - 0.21, value2, value3 - 0.1, value - 0.01, value2 + 0.72, value3 + 0.1);
      Box box5 = new Box(value + 0.01, value2, value3 - 0.1, value + 0.21, value2 + 0.72, value3 + 0.1);
      this.renderBox(matrices, box4, color, color2);
      this.renderBox(matrices, box5, color, color2);
      Vec3d vec = mc.gameRenderer.getCamera().getCameraPos();
      matrices.push();
      matrices.translate(value - vec.x, value2 + 1.42 - vec.y, value3 - vec.z);
      matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-(popChamsSnapshot.headYaw - popChamsSnapshot.amount)));
      matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(popChamsSnapshot.pitch));
      matrices.translate(-(value - vec.x), -(value2 + 1.42 - vec.y), -(value3 - vec.z));
      Box box6 = new Box(value - 0.24, value2 + 1.42, value3 - 0.24, value + 0.24, value2 + 1.9, value3 + 0.24);
      this.renderBox(matrices, box6, color, color2);
      matrices.pop();
   }

   private void renderBox(MatrixStack matrices, Box box, Color color, Color color2) {
      if ((Boolean)this.filledSetting.getValue() && color.getAlpha() > 0) {
         Render2DUtil.drawBoxOutline(matrices, box, color);
      }

      if ((Boolean)this.outlineSetting.getValue() && color2.getAlpha() > 0) {
         Render2DUtil.drawBoxOutlineWithWidth(matrices, box, color2, (Float)this.lineWidthSetting.getValue());
      }
   }

   private Color resolveGhostColor(long now, long start, boolean fill) {
      Color base = fill ? (Color)this.fillColorSetting.getValue() : (Color)this.outlineColorSetting.getValue();
      return switch (this.colorModeSetting.getValue()) {
         case CUSTOM -> base;
         case RAINBOW -> { int rgb = Color.HSBtoRGB((float)((now + start) % 4000L) / 4000.0F, 0.75F, 1.0F); yield new Color(rgb >> 16 & 255, rgb >> 8 & 255, rgb & 255, base.getAlpha()); }
         case ASTOLFO -> { float phase = (float)((now + start) % 2500L) / 2500.0F; if (phase > 0.5F) phase = 1.0F - phase; phase += 0.5F; int rgb = Color.HSBtoRGB(phase, 0.65F, 1.0F); yield new Color(rgb >> 16 & 255, rgb >> 8 & 255, rgb & 255, base.getAlpha()); }
      };
   }
   private static Color createColor(Color color, float value) {
      return new Color(color.getRed(), color.getGreen(), color.getBlue(), Math.max(0, Math.min(255, Math.round((float)color.getAlpha() * value))));
   }

   private static boolean isSnapshotExpired(long time, PopChamsSnapshot popChamsSnapshot) {
      return time - popChamsSnapshot.timeValue >= popChamsSnapshot.durationMillis;
   }

   private static boolean isCooldownExpired(long time, Entry entry) {
      return time - (Long)entry.getValue() > 5000L;
   }

   private boolean lineWidthVisible(Float value) {
      return (Boolean)this.outlineSetting.getValue();
   }

   private boolean outlineColorVisible(Color color) {
      return this.colorModeSetting.getValue() == ColorMode2.CUSTOM;
   }

   private boolean fillColorVisible(Color color) {
      return this.colorModeSetting.getValue() == ColorMode2.CUSTOM;
   }
}
