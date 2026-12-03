package mixin.render;
import net.minecraft.client.render.command.OrderedRenderCommandQueueImpl.ModelCommand;
import net.minecraft.client.render.command.ModelCommandRenderer;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.model.Model;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.util.math.MatrixStack.Entry;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider.Immediate;
import net.minecraft.client.render.OutlineVertexConsumerProvider;
import net.minecraft.client.model.ModelPart.Quad;
import net.minecraft.client.model.ModelPart.Vertex;
import net.minecraft.client.model.ModelPart.Cuboid;
import net.minecraft.util.math.ColorHelper;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.Locale;
import org.joml.Matrix3f;
import org.joml.Matrix4fStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import lalahack.core.render.RenderLayerRegistry;
import lalahack.mod.gui.render.IrisChamsRenderer;
import lalahack.mod.modules.render.ChamsModule;
import lalahack.mod.modules.render.CrystalChamsModule;

@Mixin({ModelCommandRenderer.class})
public abstract class MixinModelFeatureRendererChams {
   @Shadow
   @Final
   private MatrixStack matrices;

   @Inject(
      method = {"render(Lnet/minecraft/client/render/command/OrderedRenderCommandQueueImpl$ModelCommand;Lnet/minecraft/client/render/RenderLayer;Lnet/minecraft/client/render/VertexConsumer;Lnet/minecraft/client/render/OutlineVertexConsumerProvider;Lnet/minecraft/client/render/VertexConsumerProvider$Immediate;)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void lalahack$renderChams(net.minecraft.client.render.command.OrderedRenderCommandQueueImpl.ModelCommand modelCommand, RenderLayer renderLayer, VertexConsumer consumer, OutlineVertexConsumerProvider outlineVertexConsumerProvider, net.minecraft.client.render.VertexConsumerProvider.Immediate immediate, CallbackInfo callbackInfo) {
      ChamsModule chamsModule = ChamsModule.INSTANCE;
      CrystalChamsModule crystalChamsModule = CrystalChamsModule.INSTANCE;
      boolean flag = chamsModule != null && chamsModule.isEnabled() && chamsModule.isChamsRenderState(modelCommand.state()) && chamsModule.isStoredModel(modelCommand.state(), modelCommand.model());
      boolean flag2 = crystalChamsModule != null && crystalChamsModule.isEnabled() && crystalChamsModule.isTracked(modelCommand.state()) && crystalChamsModule.isCachedModel(modelCommand.state(), modelCommand.model());
      if (flag || flag2) {
         if (!IrisChamsRenderer.isFlagValue() || !IrisChamsRenderer.isShadowPassActive()) {
            Model model = modelCommand.model();
            this.matrices.push();
            this.matrices.peek().copy(modelCommand.matricesEntry());

            try {
               boolean flag3 = IrisChamsRenderer.isFlagValue();
               if (flag3) {
                  Matrix4fStack matrix4fStack = RenderSystem.getModelViewStack();
                  this.matrices.peek().getPositionMatrix().mulLocal(matrix4fStack);
                  this.matrices.peek().getNormalMatrix().mulLocal(matrix4fStack.normal(new Matrix3f()));
               }

               model.setAngles(modelCommand.state());
               boolean flag4 = flag ? chamsModule.isFilledEnabled() : crystalChamsModule.isFilledActive();
               boolean flag5 = flag ? chamsModule.isOutlineEnabled() : crystalChamsModule.isOutlineActive();
               boolean flag6 = flag ? (Boolean)chamsModule.throughWallSetting.getValue() : !crystalChamsModule.isFilledDepthActive();
               boolean flag7 = flag ? (Boolean)chamsModule.throughWallSetting.getValue() : !crystalChamsModule.isOutlineDepthActive();
               int index = flag ? chamsModule.getFillColor() : crystalChamsModule.getFilledColorArgb();
               int index2 = flag ? chamsModule.getOutlineColor() : crystalChamsModule.getOutlineColorArgb();
               if (flag4) {
                  this.renderFilled(
                     model,
                     flag3
                        ? IrisChamsRenderer.getChamsBuffer(false, !flag6)
                        : immediate.getBuffer(flag6 ? RenderLayerRegistry.getRenderLayer() : RenderLayers.debugQuads()),
                     index,
                     flag2,
                     crystalChamsModule
                  );
               }

               if (flag5) {
                  this.renderOutline(
                     model,
                     flag3
                        ? IrisChamsRenderer.getChamsBuffer(true, !flag7)
                        : immediate.getBuffer(flag7 ? RenderLayerRegistry.getRenderLayer3() : RenderLayers.lines()),
                     index2,
                     flag ? chamsModule.getLineWidthSetting() : crystalChamsModule.getLineWidth(),
                     flag2,
                     crystalChamsModule
                  );
               }
            } finally {
               this.matrices.pop();
            }

            if (flag ? chamsModule.isCancelVanillaEnabled() : crystalChamsModule.shouldHideVanillaCrystal()) {
               callbackInfo.cancel();
            }
         }
      }
   }

   private void renderFilled(Model model, VertexConsumer consumer, int index2, boolean flag, CrystalChamsModule crystalChamsModule) {
      if (ColorHelper.getAlpha(index2) != 0) {
         model.getRootPart().forEachCuboid(this.matrices, (entry, name, index, cuboid) -> this.drawModelFilledCuboid(flag, crystalChamsModule, consumer, index2, entry, name, index, cuboid));
      }
   }

   private void renderOutline(Model model, VertexConsumer consumer, int index2, float value, boolean flag, CrystalChamsModule crystalChamsModule) {
      if (ColorHelper.getAlpha(index2) != 0) {
         model.getRootPart().forEachCuboid(this.matrices, (entry, name, index, cuboid) -> this.drawModelOutlineCuboid(flag, crystalChamsModule, consumer, index2, value, entry, name, index, cuboid));
      }
   }

   private static float getScaleCompensation(String text, CrystalChamsModule crystalChamsModule) {
      if (crystalChamsModule == null) {
         return 1.0F;
      } else {
         String text2 = text.toLowerCase(Locale.ROOT);
         if (text2.endsWith("cube") && !(Boolean)crystalChamsModule.vanillaCoreSetting.getValue()) {
            return Math.max(0.01F, (Float)crystalChamsModule.coreScaleSetting.getValue()) / 1.0E-5F;
         } else if (text2.endsWith("inner_glass") && !(Boolean)crystalChamsModule.vanillaInnerSetting.getValue()) {
            return Math.max(0.01F, (Float)crystalChamsModule.innerScaleSetting.getValue()) / 1.0E-5F;
         } else if (text2.endsWith("outer_glass") && !(Boolean)crystalChamsModule.vanillaOuterSetting.getValue()) {
            return Math.max(0.01F, (Float)crystalChamsModule.outerScaleSetting.getValue()) / 1.0E-5F;
         } else {
            return text2.contains("base") && !crystalChamsModule.vanillaBaseSetting.getValue() ? Math.max(0.01F, (Float)crystalChamsModule.baseScaleSetting.getValue()) / 1.0E-5F : 1.0F;
         }
      }
   }

   private static boolean shouldSkipFill(String text, CrystalChamsModule crystalChamsModule) {
      if (crystalChamsModule == null) {
         return false;
      } else {
         String text2 = text.toLowerCase(Locale.ROOT);
         if (text2.contains("base")) {
            return !(Boolean)crystalChamsModule.fillBaseSetting.getValue();
         } else if (text2.endsWith("cube")) {
            return !(Boolean)crystalChamsModule.fillCoreSetting.getValue();
         } else if (text2.endsWith("inner_glass")) {
            return !(Boolean)crystalChamsModule.fillInnerSetting.getValue();
         } else {
            return text2.endsWith("outer_glass") ? !(Boolean)crystalChamsModule.fillOuterSetting.getValue() : false;
         }
      }
   }

   private static boolean shouldSkipOutline(String text, CrystalChamsModule crystalChamsModule) {
      if (crystalChamsModule == null) {
         return false;
      } else {
         String text2 = text.toLowerCase(Locale.ROOT);
         if (text2.contains("base")) {
            return !(Boolean)crystalChamsModule.outlineBase.getValue();
         } else if (text2.endsWith("cube")) {
            return !(Boolean)crystalChamsModule.outlineCore.getValue();
         } else if (text2.endsWith("inner_glass")) {
            return !(Boolean)crystalChamsModule.outlineInner.getValue();
         } else {
            return text2.endsWith("outer_glass") ? !(Boolean)crystalChamsModule.outlineOuter.getValue() : false;
         }
      }
   }

   private static boolean isPlayerOuterLayer(String text) {
      String text2 = text.toLowerCase(Locale.ROOT);
      return text2.contains("hat") || text2.contains("jacket") || text2.contains("sleeve") || text2.contains("pants");
   }

   private void drawModelOutlineCuboid(
      boolean flag, CrystalChamsModule crystalChamsModule, VertexConsumer consumer, int index, float value, net.minecraft.client.util.math.MatrixStack.Entry entry, String text, int index2, net.minecraft.client.model.ModelPart.Cuboid cuboid
   ) {
      if (!isPlayerOuterLayer(text)) {
         if (!flag || !shouldSkipOutline(text, crystalChamsModule)) {
            float value2 = flag ? getScaleCompensation(text, crystalChamsModule) : 1.0F;
            this.matrices.push();
            if (value2 != 1.0F) {
               this.matrices.scale(value2, value2, value2);
            }

            net.minecraft.client.util.math.MatrixStack.Entry entry2 = this.matrices.peek();

            for (net.minecraft.client.model.ModelPart.Quad quad : cuboid.sides) {
               net.minecraft.client.model.ModelPart.Vertex[] value3 = quad.vertices();

               for (int i = 0; i < value3.length; i++) {
                  net.minecraft.client.model.ModelPart.Vertex vertex = value3[i];
                  net.minecraft.client.model.ModelPart.Vertex vertex2 = value3[(i + 1) % value3.length];
                  float value4 = vertex2.worldX() - vertex.worldX();
                  float value5 = vertex2.worldY() - vertex.worldY();
                  float value6 = vertex2.worldZ() - vertex.worldZ();
                  float value7 = (float)Math.sqrt((double)(value4 * value4 + value5 * value5 + value6 * value6));
                  if (value7 != 0.0F) {
                     consumer.vertex(entry2, vertex.worldX(), vertex.worldY(), vertex.worldZ())
                        .color(index)
                        .normal(entry2, value4 / value7, value5 / value7, value6 / value7)
                        .lineWidth(value);
                     consumer.vertex(entry2, vertex2.worldX(), vertex2.worldY(), vertex2.worldZ())
                        .color(index)
                        .normal(entry2, value4 / value7, value5 / value7, value6 / value7)
                        .lineWidth(value);
                  }
               }
            }

            this.matrices.pop();
         }
      }
   }

   private void drawModelFilledCuboid(boolean flag, CrystalChamsModule crystalChamsModule, VertexConsumer consumer, int index, net.minecraft.client.util.math.MatrixStack.Entry entry, String text, int index2, net.minecraft.client.model.ModelPart.Cuboid cuboid) {
      if (!isPlayerOuterLayer(text)) {
         if (!flag || !shouldSkipFill(text, crystalChamsModule)) {
            float value = flag ? getScaleCompensation(text, crystalChamsModule) : 1.0F;
            this.matrices.push();
            if (value != 1.0F) {
               this.matrices.scale(value, value, value);
            }

            net.minecraft.client.util.math.MatrixStack.Entry entry2 = this.matrices.peek();

            for (net.minecraft.client.model.ModelPart.Quad quad : cuboid.sides) {
               for (net.minecraft.client.model.ModelPart.Vertex vertex : quad.vertices()) {
                  consumer.vertex(entry2, vertex.worldX(), vertex.worldY(), vertex.worldZ()).color(index);
               }
            }

            this.matrices.pop();
         }
      }
   }
}
