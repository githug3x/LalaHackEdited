package lalahack.util.gui;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import java.util.function.Consumer;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.texture.TextureSetup;
import net.minecraft.client.gui.render.state.SimpleGuiElementRenderState;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.gui.ScreenRect;
import org.jetbrains.annotations.Nullable;
public class GuiTextRenderState implements SimpleGuiElementRenderState {
   private final TextureSetup textureBinding;
   @Nullable
   private final ScreenRect screenRect;
   private final ScreenRect elementBounds;
   private final Consumer<VertexConsumer> consumer;

   public GuiTextRenderState(
      TextureSetup IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll1,
      @Nullable ScreenRect IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllI,
      ScreenRect IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlll,
      Consumer<VertexConsumer> IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlll1I11
   ) {
      this.textureBinding = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll1;
      this.screenRect = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllI;
      this.elementBounds = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlll;
      this.consumer = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlll1I11;
   }

   public RenderPipeline pipeline() {
      return RenderPipelines.GUI_TEXTURED;
   }

   public void setupVertices(VertexConsumer consumer2) {
      this.consumer.accept(consumer2);
   }

   public TextureSetup textureSetup() {
      return this.textureBinding;
   }

   @Nullable
   public ScreenRect scissorArea() {
      return this.screenRect;
   }

   public ScreenRect bounds() {
      return this.elementBounds;
   }

   public Consumer<VertexConsumer> getConsumer() {
      return this.consumer;
   }
}
