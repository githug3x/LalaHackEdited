package lalahack.mod.render.state;

import com.mojang.blaze3d.opengl.GlStateManager;
import org.lwjgl.opengl.GL33C;
import lalahack.mod.render.shaders.SkyShaderProgram;
import lalahack.util.render.graphics.GlStateHelper;
public class GlStateSnapshot2 implements AutoCloseable {
   private final int countValue = GL33C.glGetInteger(36006);
   private final int drawFramebuffer = GL33C.glGetInteger(36010);
   private final int currentProgram = GL33C.glGetInteger(35725);
   private final int vertexArrayBinding = GL33C.glGetInteger(34229);
   private final int arrayBufferBinding = GL33C.glGetInteger(34964);
   private final int activeTextureUnit = GL33C.glGetInteger(34016);
   private final int[] intArray = new int[5];
   private final int[] cubeMapTextures = new int[5];
   private final int[] samplerBindings = new int[5];
   private final boolean flagValue = GL33C.glIsEnabled(34895);
   private final int[] viewport = new int[4];
   private final boolean depthTestEnabled = GL33C.glIsEnabled(2929);
   private final boolean depthMask = GL33C.glGetBoolean(2930);
   private final int depthFunc = GL33C.glGetInteger(2932);
   private final boolean blendEnabled = GL33C.glIsEnabled(3042);
   private final int blendSrcRgb = GL33C.glGetInteger(32969);
   private final int blendDstRgb = GL33C.glGetInteger(32968);
   private final int blendSrcAlpha = GL33C.glGetInteger(32971);
   private final int blendDstAlpha = GL33C.glGetInteger(32970);
   private final boolean cullEnabled = GL33C.glIsEnabled(2884);
   private final boolean scissorTestEnabled = GL33C.glIsEnabled(3089);
   private final int[] colorMask = new int[4];
   private final SkyShaderProgram skyShaderProgram = SkyShaderProgram.skyShaderProgram;

   public GlStateSnapshot2() {
      GL33C.glGetIntegerv(2978, this.viewport);
      GL33C.glGetIntegerv(3107, this.colorMask);

      for (int i = 0; i < this.intArray.length; i++) {
         GlStateManager._activeTexture(33984 + i);
         this.intArray[i] = GL33C.glGetInteger(32873);
         this.cubeMapTextures[i] = GL33C.glGetInteger(34068);
         this.samplerBindings[i] = GL33C.glGetInteger(35097);
         GL33C.glBindSampler(i, 0);
      }

      GlStateManager._activeTexture(this.activeTextureUnit);
   }

   public void restore() {
      GlStateManager._glBindFramebuffer(36009, this.countValue);
      GlStateHelper._viewport(this.viewport[0], this.viewport[1], this.viewport[2], this.viewport[3]);
   }

   @Override
   public void close() {
      this.restore();
      GlStateManager._glBindFramebuffer(36008, this.drawFramebuffer);
      GlStateHelper._glBindVertexArray(this.vertexArrayBinding);
      GlStateHelper._glBindBuffer(this.arrayBufferBinding);
      GlStateHelper._glUseProgram(this.currentProgram);
      SkyShaderProgram.skyShaderProgram = this.skyShaderProgram;

      for (int i = 0; i < this.intArray.length; i++) {
         GlStateManager._activeTexture(33984 + i);
         GlStateManager._bindTexture(this.intArray[i]);
         GL33C.glBindTexture(34067, this.cubeMapTextures[i]);
         GL33C.glBindSampler(i, this.samplerBindings[i]);
      }

      GlStateManager._activeTexture(this.activeTextureUnit);
      if (this.flagValue) {
         GL33C.glEnable(34895);
      } else {
         GL33C.glDisable(34895);
      }

      GlStateHelper._depthMask(this.depthMask);
      GlStateHelper._depthFunc(this.depthFunc);
      if (this.depthTestEnabled) {
         GlStateHelper._enableDepthTest();
      } else {
         GlStateHelper._disableDepthTest();
      }

      GlStateManager._blendFuncSeparate(this.blendSrcRgb, this.blendDstRgb, this.blendSrcAlpha, this.blendDstAlpha);
      if (this.blendEnabled) {
         GlStateHelper._enableBlend();
      } else {
         GlStateHelper._disableBlend();
      }

      if (this.cullEnabled) {
         GlStateHelper._enableCull();
      } else {
         GlStateHelper._disableCull();
      }

      if (this.scissorTestEnabled) {
         GlStateManager._enableScissorTest();
      } else {
         GlStateHelper._disableScissorTest();
      }

      GlStateHelper._colorMask(this.colorMask[0] != 0, this.colorMask[1] != 0, this.colorMask[2] != 0, this.colorMask[3] != 0);
   }
}
