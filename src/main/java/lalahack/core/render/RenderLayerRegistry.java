package lalahack.core.render;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.render.RenderSetup;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.util.Identifier;
import lalahack.util.misc.render.RenderPipelineRegistry;
public class RenderLayerRegistry {
   private static final RenderLayer renderLayer = RenderLayer.of("global_fill", RenderSetup.builder(RenderPipelineRegistry.globalFill).build());
   private static final RenderLayer globalFillDepthLayer = RenderLayer.of("global_fill_depth", RenderSetup.builder(RenderPipelineRegistry.globalFillDepth).build());
   private static final RenderLayer globalLinesLayer = RenderLayer.of("global_lines", RenderSetup.builder(RenderPipelineRegistry.globalLines).build());
   private static final RenderLayer globalLinesDepthLayer = RenderLayer.of("global_lines_depth", RenderSetup.builder(RenderPipelineRegistry.globalLinesDepth).build());
   private static final RenderLayer skyTextureLayer = RenderLayer.of(
      "sky_texture",
      RenderSetup.builder(RenderPipelineRegistry.skyTexture).texture("Sampler0", Identifier.of("lalahack", "textures/shader.png")).build()
   );
   private static final RenderLayer skyShaderLayer = RenderLayer.of("sky_shader", RenderSetup.builder(RenderPipelineRegistry.skyShader).build());
   private static final Map<Identifier, RenderLayer> mapValue = new ConcurrentHashMap<>();
   private static final Map<Identifier, RenderLayer> particleLayerCache = new ConcurrentHashMap<>();

   public static RenderLayer getRenderLayer() {
      return renderLayer;
   }

   public static RenderLayer getRenderLayer3() {
      return globalLinesLayer;
   }

   public static RenderLayer getFillRenderLayer(boolean flag) {
      return flag ? globalFillDepthLayer : renderLayer;
   }

   public static RenderLayer getLineRenderLayer(boolean flag) {
      return flag ? globalLinesDepthLayer : globalLinesLayer;
   }

   public static RenderLayer getRenderLayer5() {
      return skyTextureLayer;
   }

   public static RenderLayer getRenderLayer6() {
      return skyShaderLayer;
   }

   public static RenderLayer getFontRenderLayer(Identifier id) {
      return mapValue.computeIfAbsent(id, key -> RenderLayerRegistry.createWorldFontLayer(key));
   }

   public static RenderLayer getParticleRenderLayer(Identifier id) {
      return particleLayerCache.computeIfAbsent(id, key -> RenderLayerRegistry.createParticleLayer(key));
   }

   private static RenderLayer createParticleLayer(Identifier id) {
      return RenderLayer.of(
         "particle_" + id.getNamespace() + "_" + id.getPath().replace('/', '_'),
         RenderSetup.builder(RenderPipelineRegistry.worldFont).texture("Sampler0", id).build()
      );
   }

   private static RenderLayer createWorldFontLayer(Identifier id) {
      return RenderLayer.of(
         "world_font_" + id.getNamespace() + "_" + id.getPath().replace('/', '_'),
         RenderSetup.builder(RenderPipelineRegistry.worldFont).texture("Sampler0", id).build()
      );
   }
}
