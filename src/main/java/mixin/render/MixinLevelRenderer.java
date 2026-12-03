package mixin.render;
import net.minecraft.client.gl.ShaderLoader;
import net.minecraft.client.render.state.WorldRenderState;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.state.SkyRenderState;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.gl.PostEffectProcessor;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.profiler.Profiler;
import net.minecraft.client.render.Camera;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.VertexConsumerProvider.Immediate;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.util.memory.ObjectAllocator;
import net.minecraft.client.render.SkyRendering;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.Set;
import org.joml.Matrix4f;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import lalahack.LaLaHack;
import lalahack.api.events.render.Render3DEvent;
import lalahack.api.events.world.BlockOutlineEvent;
import lalahack.api.runtime.Globals;
import lalahack.mod.gui.render.AmbienceRenderer;
import lalahack.mod.modules.render.AmbienceModule;
import lalahack.mod.modules.render.DeadESPModule;
import lalahack.mod.modules.render.ShaderModule;
import lalahack.mod.settings.enums.ui.Configurable;
import lalahack.util.render.effects.EspRenderStyle;
import lalahack.util.render.effects.HaloStyle;

@Mixin({WorldRenderer.class})
public class MixinLevelRenderer {
   private static final Identifier ENTITY_OUTLINE_POST_CHAIN = Identifier.of("minecraft", "entity_outline");

   @Inject(
      method = {"render"},
      at = {@At("HEAD")}
   )
   private void lalahack$captureSkyProjection(
      ObjectAllocator objectAllocator,
      RenderTickCounter renderTickCounter,
      boolean flag,
      Camera camera,
      Matrix4f matrix,
      Matrix4f matrix2,
      Matrix4f matrix3,
      GpuBufferSlice gpuBufferSlice,
      Vector4f vector4f,
      boolean flag2,
      CallbackInfo callbackInfo
   ) {
      AmbienceRenderer.updateMatrices(matrix, matrix2);
   }

   @WrapMethod(
      method = {"method_62215"}
   )
   private static void lalahack$renderPeakSky(GpuBufferSlice gpuBufferSlice, SkyRenderState skyRenderState, SkyRendering skyRendering, Operation operation) {
      AmbienceModule ambienceModule = AmbienceModule.INSTANCE;
      if (ambienceModule != null && ambienceModule.isEnabled() && ambienceModule.isSkyActive()) {
         RenderSystem.setShaderFog(gpuBufferSlice);
         if (AmbienceRenderer.renderWithPeakRenderer(ambienceModule, () -> renderPeakSkyCallback(operation, gpuBufferSlice, skyRenderState, skyRendering))) {
            return;
         }
      }

      operation.call(new Object[]{gpuBufferSlice, skyRenderState, skyRendering});
   }

   @Inject(
      method = {"method_62215"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void lalahack$renderShaderSky(GpuBufferSlice gpuBufferSlice, SkyRenderState skyRenderState, SkyRendering skyRendering, CallbackInfo callbackInfo) {
      AmbienceModule ambienceModule = AmbienceModule.INSTANCE;
      if (ambienceModule != null
         && ambienceModule.isEnabled()
         && (Boolean)ambienceModule.skySetting.getValue()
         && ambienceModule.skyModeSetting.getValue() != EspRenderStyle.COLOR
         && ambienceModule.skyModeSetting.getValue() != EspRenderStyle.New) {
         if (ambienceModule.skyModeSetting.getValue() != EspRenderStyle.TEXTURE || AmbienceRenderer.isIrisSkyActive()) {
            if (ambienceModule.skyModeSetting.getValue() == EspRenderStyle.SHADER && ambienceModule.shaderStyleSetting.getValue() == HaloStyle.BLACKHOLE2) {
               callbackInfo.cancel();
            } else {
               if (AmbienceRenderer.renderSkyWithIris(ambienceModule, ambienceModule.skyModeSetting.getValue() == EspRenderStyle.SHADER)) {
                  callbackInfo.cancel();
               }
            }
         }
      }
   }

   @Inject(
      method = {"method_62214"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/render/SectionRenderState;renderSection(Lnet/minecraft/client/render/BlockRenderLayerGroup;Lnet/minecraft/client/gl/GpuSampler;)V",
         ordinal = 0,
         shift = Shift.AFTER
      )}
   )
   private void lalahack$renderBlackHoleAfterOpaqueTerrain(CallbackInfo callbackInfo) {
      AmbienceModule ambienceModule = AmbienceModule.INSTANCE;
      if (ambienceModule != null
         && ambienceModule.isEnabled()
         && (Boolean)ambienceModule.skySetting.getValue()
         && ambienceModule.skyModeSetting.getValue() == EspRenderStyle.SHADER
         && ambienceModule.shaderStyleSetting.getValue() == HaloStyle.BLACKHOLE2) {
         AmbienceRenderer.renderBlackHoleSky(ambienceModule, null, null);
      }
   }

   @Inject(
      method = {"pushEntityRenders"},
      at = {@At("HEAD")}
   )
   private void lalahack$submitDeadEspGhosts(MatrixStack matrices, WorldRenderState worldRenderState, OrderedRenderCommandQueue orderedRenderCommandQueue, CallbackInfo callbackInfo) {
      DeadESPModule.renderDeadPlayers(matrices, worldRenderState.cameraRenderState, orderedRenderCommandQueue);
   }

   @Inject(
      method = {"renderTargetBlockOutline"},
      at = {@At("HEAD")},
      cancellable = true
   )
   public void renderBlockOutline(net.minecraft.client.render.VertexConsumerProvider.Immediate immediate, MatrixStack matrices, boolean flag, WorldRenderState worldRenderState, CallbackInfo callbackInfo) {
      if (Globals.eventBus.post(new BlockOutlineEvent())) {
         callbackInfo.cancel();
      }
   }

   @Inject(
      method = {"render"},
      at = {@At("RETURN")}
   )
   private void render(
      ObjectAllocator objectAllocator,
      RenderTickCounter renderTickCounter,
      boolean flag,
      Camera camera,
      Matrix4f matrix,
      Matrix4f matrix2,
      Matrix4f matrix3,
      GpuBufferSlice gpuBufferSlice,
      Vector4f vector4f,
      boolean flag2,
      CallbackInfo callbackInfo,
      @Local Profiler profiler
   ) {
      MatrixStack matrices = new MatrixStack();
      matrices.push();
      matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(MinecraftClient.getInstance().gameRenderer.getCamera().getPitch()));
      matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(MinecraftClient.getInstance().gameRenderer.getCamera().getYaw() + 180.0F));
      profiler.push("oyvey-render-3d");
      Render3DEvent event = new Render3DEvent(matrices, renderTickCounter.getTickProgress(true));
      Globals.eventBus.post(event);
      matrices.pop();
      profiler.pop();
      AmbienceModule ambienceModule = AmbienceModule.INSTANCE;
      if (ambienceModule != null && ambienceModule.isEnabled() && (Boolean)ambienceModule.bloomSetting.getValue() && LaLaHack.renderShaderManager != null) {
         LaLaHack.renderShaderManager.renderBloomPass((Float)ambienceModule.blurSetting.getValue(), (Float)ambienceModule.bloomIntensitySetting.getValue());
      }
   }

   @Redirect(
      method = {"render"},
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gl/ShaderLoader;loadPostEffect(Lnet/minecraft/util/Identifier;Ljava/util/Set;)Lnet/minecraft/client/gl/PostEffectProcessor;"
      )
   )
   private PostEffectProcessor lalahack$skipVanillaOutlinePost(ShaderLoader shaderLoader, Identifier id, Set set) {
      return ENTITY_OUTLINE_POST_CHAIN.equals(id) && Configurable.isNotInGame() ? null : shaderLoader.loadPostEffect(id, set);
   }

   @Inject(
      method = {"drawEntityOutlinesFramebuffer"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void lalahack$renderEarthhackOutline(CallbackInfo callbackInfo) {
      ShaderModule shaderModule = ShaderModule.getShaderModule();
      if (shaderModule != null && shaderModule.isEnabled() && LaLaHack.renderShaderManager != null) {
         WorldRenderer worldRenderer = (WorldRenderer)(Object)this;
         Framebuffer framebuffer = ((AccessorLevelRenderer)worldRenderer).lalahack$getPersistentEntityOutlineTarget();
         if (LaLaHack.renderShaderManager.drawHandMaskOverlay(shaderModule, framebuffer)) {
            callbackInfo.cancel();
         }
      }
   }

   private static void renderPeakSkyCallback(Operation operation, GpuBufferSlice gpuBufferSlice, SkyRenderState skyRenderState, SkyRendering skyRendering) {
      operation.call(new Object[]{gpuBufferSlice, skyRenderState, skyRendering});
   }
}
