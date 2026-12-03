package lalahack.util.misc.render;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.vertex.VertexFormat.DrawMode;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Identifier;

public class RenderPipelineRegistry {
   // The artifact lost this snippet array; match the shipped line shader's transform, fog and global uniforms.
   static final Snippet constantValue = RenderPipeline.builder(RenderPipelines.TRANSFORMS_PROJECTION_FOG_SNIPPET, RenderPipelines.GLOBALS_SNIPPET)
      .withVertexShader(Identifier.of("lalahack", "core/rendertype_lines_smooth"))
      .withFragmentShader(Identifier.of("lalahack", "core/rendertype_lines_smooth"))
      .withVertexFormat(VertexFormats.POSITION_COLOR_NORMAL_LINE_WIDTH, com.mojang.blaze3d.vertex.VertexFormat.DrawMode.LINES)
      .withBlend(BlendFunction.TRANSLUCENT)
      .withCull(false)
      .buildSnippet();
   public static final RenderPipeline globalFill = RenderPipeline.builder(new Snippet[]{RenderPipelines.POSITION_COLOR_SNIPPET})
      .withLocation("pipeline/global_fill_pipeline")
      .withVertexFormat(VertexFormats.POSITION_COLOR, com.mojang.blaze3d.vertex.VertexFormat.DrawMode.QUADS)
      .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
      .withBlend(BlendFunction.TRANSLUCENT)
      .withDepthWrite(false)
      .withCull(false)
      .build();
   public static final RenderPipeline globalLines = RenderPipeline.builder(new Snippet[]{constantValue})
      .withLocation("pipeline/global_lines_pipeline")
      .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
      .withDepthWrite(false)
      .build();
   public static final RenderPipeline globalFillDepth = RenderPipeline.builder(new Snippet[]{RenderPipelines.POSITION_COLOR_SNIPPET})
      .withLocation("pipeline/global_fill_depth_pipeline")
      .withVertexFormat(VertexFormats.POSITION_COLOR, com.mojang.blaze3d.vertex.VertexFormat.DrawMode.QUADS)
      .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
      .withBlend(BlendFunction.TRANSLUCENT)
      .withDepthWrite(false)
      .withCull(false)
      .build();
   public static final RenderPipeline globalLinesDepth = RenderPipeline.builder(new Snippet[]{constantValue})
      .withLocation("pipeline/global_lines_depth_pipeline")
      .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
      .withDepthWrite(false)
      .build();
   public static final RenderPipeline worldFont = RenderPipeline.builder(new Snippet[]{RenderPipelines.TRANSFORMS_AND_PROJECTION_SNIPPET})
      .withLocation("pipeline/world_font")
      .withVertexShader(Identifier.of("lalahack", "core/world_font"))
      .withFragmentShader(Identifier.of("lalahack", "core/world_font"))
      .withVertexFormat(VertexFormats.POSITION_TEXTURE_COLOR, com.mojang.blaze3d.vertex.VertexFormat.DrawMode.QUADS)
      .withSampler("Sampler0")
      .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
      .withDepthWrite(false)
      .withBlend(BlendFunction.TRANSLUCENT)
      .withCull(false)
      .build();
   public static final RenderPipeline skyTexture = RenderPipeline.builder(new Snippet[]{RenderPipelines.TRANSFORMS_AND_PROJECTION_SNIPPET})
      .withLocation("pipeline/sky_texture")
      .withVertexShader(Identifier.of("lalahack", "core/sky_texture"))
      .withFragmentShader(Identifier.of("lalahack", "core/sky_texture"))
      .withVertexFormat(VertexFormats.POSITION_TEXTURE_COLOR, com.mojang.blaze3d.vertex.VertexFormat.DrawMode.QUADS)
      .withSampler("Sampler0")
      .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
      .withDepthWrite(false)
      .withCull(false)
      .withBlend(BlendFunction.TRANSLUCENT)
      .build();
   public static final RenderPipeline skyShader = RenderPipeline.builder(new Snippet[]{RenderPipelines.TRANSFORMS_AND_PROJECTION_SNIPPET, RenderPipelines.GLOBALS_SNIPPET})
      .withLocation("pipeline/sky_shader")
      .withVertexShader(Identifier.of("lalahack", "core/skybox"))
      .withFragmentShader(Identifier.of("lalahack", "core/skybox"))
      .withVertexFormat(VertexFormats.POSITION_TEXTURE_COLOR, com.mojang.blaze3d.vertex.VertexFormat.DrawMode.QUADS)
      .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
      .withDepthWrite(false)
      .withCull(false)
      .withBlend(BlendFunction.TRANSLUCENT)
      .build();
}
