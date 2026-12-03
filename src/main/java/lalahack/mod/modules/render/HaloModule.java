package lalahack.mod.modules.render;

import com.mojang.blaze3d.vertex.VertexFormat.DrawMode;
import java.awt.Color;
import java.util.List;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.RotationAxis;
import org.joml.Matrix4f;
import lalahack.api.events.render.Render3DEvent;
import lalahack.core.render.RenderLayerRegistry;
import lalahack.mod.modules.support.Module;
import lalahack.mod.settings.enums.render.HaloPreset;
import lalahack.mod.settings.enums.ui.Category;
import lalahack.util.types.settings.Setting;

public final class HaloModule extends Module {
   public static HaloModule haloModule;
   public final Setting<Boolean> firstPersonSetting = this.addBoolean("FirstPerson", true);
   public final Setting<Boolean> followPitchSetting = this.addBoolean("FollowPitch", false);
   public final Setting<Integer> styleIDSetting = this.addNumber("StyleID", 0, 0, 3, 1);
   public final Setting<Float> sizeSetting = this.addNumber("Size", 1.1F, 0.1F, 3.0F, 0.1F);
   public final Setting<Float> spacingSetting = this.addNumber("Spacing", 0.9F, 0.5F, 2.0F, 0.05F);
   public final Setting<Float> rotateXSetting = this.addNumber("RotateX", 0.0F, -180.0F, 180.0F, 1.0F);
   public final Setting<Float> rotateYSetting = this.addNumber("RotateY", -1.0F, -180.0F, 180.0F, 1.0F);
   public final Setting<Color> colorSetting = this.addColor("Color", Color.WHITE);
   private final List listValue = List.of(
      new HaloPreset(0.08, new String[]{"shiroko/layer0.png", "shiroko/layer1.png"}),
      new HaloPreset(0.08, new String[]{"serika/layer0.png", "serika/layer1.png"}),
      new HaloPreset(0.06, new String[]{"hoshino/layer0.png", "hoshino/layer1.png", "hoshino/layer2.png"}),
      new HaloPreset(0.0, new String[]{"logo.png"})
   );

   public HaloModule() {
      super("Halo", "Renders a layered Blue Archive style halo.", Category.RENDER);
      haloModule = this;
   }

   @Override
   public void onRender3D(Render3DEvent event) {
      if (!isNotInGame()) {
         if (!mc.options.getPerspective().isFirstPerson() || (Boolean)this.firstPersonSetting.getValue()) {
            HaloPreset haloPreset = (HaloPreset)this.listValue.get(Math.max(0, Math.min((Integer)this.styleIDSetting.getValue(), this.listValue.size() - 1)));
            float value = event.getAmount();
            Vec3d vec = mc.getEntityRenderDispatcher().camera.getCameraPos();
            Vec3d vec2 = new Vec3d(
               MathHelper.lerp((double)value, mc.player.lastRenderX, mc.player.getX()),
               MathHelper.lerp((double)value, mc.player.lastRenderY, mc.player.getY())
                  + (double)mc.player.getHeight()
                  + 0.3,
               MathHelper.lerp((double)value, mc.player.lastRenderZ, mc.player.getZ())
            );
            double now = Math.sin((double)(System.currentTimeMillis() % 4000L) / 2000.0 * 3.141592653589793) * 0.05 + 0.05;
            vec2 = vec2.add(0.0, now, 0.0);
            MatrixStack matrices = event.getMatrices();
            matrices.push();
            matrices.translate(vec2.x - vec.x, vec2.y - vec.y, vec2.z - vec.z);
            float value2 = MathHelper.lerpAngleDegrees(value, mc.player.lastBodyYaw, mc.player.bodyYaw);
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(value2));
            if ((Boolean)this.followPitchSetting.getValue()) {
               matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(mc.gameRenderer.getCamera().getPitch()));
            }

            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees((Float)this.rotateXSetting.getValue()));
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees((Float)this.rotateYSetting.getValue()));
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(90.0F));
            float value3 = (Float)this.sizeSetting.getValue();
            float value4 = value3 / 2.0F;
            Matrix4f matrix = matrices.peek().getPositionMatrix();
            Color color = (Color)this.colorSetting.getValue();
            int count = 0;

            for (Identifier id : haloPreset.listValue) {
               BufferBuilder buffer = Tessellator.getInstance().begin(com.mojang.blaze3d.vertex.VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);
               float value5 = (float)(-haloPreset.ratio * (double)value3 / 1.5 * (double)count);
               addHaloVertex(buffer, matrix, -value4, value4, value5, 0.0F, 1.0F, color);
               addHaloVertex(buffer, matrix, value4, value4, value5, 1.0F, 1.0F, color);
               addHaloVertex(buffer, matrix, value4, -value4, value5, 1.0F, 0.0F, color);
               addHaloVertex(buffer, matrix, -value4, -value4, value5, 0.0F, 0.0F, color);
               RenderLayerRegistry.getParticleRenderLayer(id).draw(buffer.end());
               count++;
            }

            matrices.pop();
         }
      }
   }

   private static void addHaloVertex(BufferBuilder buffer, Matrix4f matrix, float value, float value2, float value3, float value4, float value5, Color color) {
      buffer.vertex(matrix, value, value2, value3).texture(value4, value5).color(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha());
   }
}
