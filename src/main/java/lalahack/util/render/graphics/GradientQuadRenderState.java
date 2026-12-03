package lalahack.util.render.graphics;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import net.minecraft.client.texture.TextureSetup;
import net.minecraft.client.gui.render.state.SimpleGuiElementRenderState;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.gui.ScreenRect;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix3x2f;
public class GradientQuadRenderState implements SimpleGuiElementRenderState {
   private final RenderPipeline fillPipeline;
   private final TextureSetup fillTextureSetup;
   private final Matrix3x2f matrix3x2f;
   private final int countValue;
   private final int topY;
   private final int rightX;
   private final int bottomY;
   private final int topLeftColor;
   private final int bottomLeftColor;
   private final int bottomRightColor;
   private final int topRightColor;
   @Nullable
   private final ScreenRect screenRect;
   @Nullable
   private final ScreenRect boundsRect;

   public GradientQuadRenderState(
      RenderPipeline renderPipeline,
      TextureSetup textureSetup3,
      Matrix3x2f matrix3x2f2,
      int index,
      int index2,
      int index3,
      int index4,
      int index5,
      int index6,
      int index7,
      int index8,
      @Nullable ScreenRect screenRect3
   ) {
      this(renderPipeline, textureSetup3, matrix3x2f2, index, index2, index3, index4, index5, index6, index7, index8, screenRect3, transformAndClipRect(index, index2, index3, index4, matrix3x2f2, screenRect3));
   }

   public GradientQuadRenderState(
      RenderPipeline IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlll,
      TextureSetup IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll1,
      Matrix3x2f IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllll1I1,
      int IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll111lI,
      int IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll111ll,
      int IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll111II,
      int IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll111l1,
      int IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll111I1,
      int IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll111Il,
      int IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll11l11,
      int IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll11l1l,
      @Nullable ScreenRect IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllI1,
      @Nullable ScreenRect IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllI
   ) {
      this.fillPipeline = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlll;
      this.fillTextureSetup = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll1;
      this.matrix3x2f = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllll1I1;
      this.countValue = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll111lI;
      this.topY = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll111ll;
      this.rightX = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll111II;
      this.bottomY = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll111l1;
      this.topLeftColor = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll111I1;
      this.bottomLeftColor = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll111Il;
      this.bottomRightColor = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll11l11;
      this.topRightColor = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll11l1l;
      this.screenRect = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllI1;
      this.boundsRect = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllI;
   }

   public void setupVertices(VertexConsumer consumer) {
      consumer.vertex(this.getMatrix3x2f(), (float)this.getCountValue(), (float)this.getCountValue2()).color(this.getCountValue5());
      consumer.vertex(this.getMatrix3x2f(), (float)this.getCountValue(), (float)this.getCountValue4()).color(this.getCountValue6());
      consumer.vertex(this.getMatrix3x2f(), (float)this.getCountValue3(), (float)this.getCountValue4()).color(this.getCountValue7());
      consumer.vertex(this.getMatrix3x2f(), (float)this.getCountValue3(), (float)this.getCountValue2()).color(this.getCountValue8());
   }

   @Nullable
   private static ScreenRect transformAndClipRect(int index, int index2, int index3, int index4, Matrix3x2f matrix3x2f2, @Nullable ScreenRect screenRect3) {
      ScreenRect screenRect4 = new ScreenRect(index, index2, index3 - index, index4 - index2).transformEachVertex(matrix3x2f2);
      return screenRect3 != null ? screenRect3.intersection(screenRect4) : screenRect4;
   }

   public RenderPipeline pipeline() {
      return this.fillPipeline;
   }

   public TextureSetup textureSetup() {
      return this.fillTextureSetup;
   }

   public Matrix3x2f getMatrix3x2f() {
      return this.matrix3x2f;
   }

   public int getCountValue() {
      return this.countValue;
   }

   public int getCountValue2() {
      return this.topY;
   }

   public int getCountValue3() {
      return this.rightX;
   }

   public int getCountValue4() {
      return this.bottomY;
   }

   public int getCountValue5() {
      return this.topLeftColor;
   }

   public int getCountValue6() {
      return this.bottomLeftColor;
   }

   public int getCountValue7() {
      return this.bottomRightColor;
   }

   public int getCountValue8() {
      return this.topRightColor;
   }

   @Nullable
   public ScreenRect scissorArea() {
      return this.screenRect;
   }

   @Nullable
   public ScreenRect bounds() {
      return this.boundsRect;
   }
}
