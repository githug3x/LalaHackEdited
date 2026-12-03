package lalahack.util.domain.world;

import com.mojang.blaze3d.opengl.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import org.lwjgl.opengl.GL;
import org.lwjgl.opengl.GL33C;
import lalahack.mod.render.shaders.SkyShaderProgram;
import lalahack.util.render.graphics.GlStateHelper;
public class BlackHoleSkyCache implements AutoCloseable {
   private int countValue;
   private int lensCacheTexture;

   public BlackHoleSkyCache() {
      RenderSystem.assertOnRenderThread();
      int index = GlStateHelper.glGenFramebuffers();

      try {
         this.lensCacheTexture = createTexture(512, 34836, false);
         renderSkyBlit(index, this.lensCacheTexture, 512, "lens-cache.frag");
         this.countValue = createTexture(1024, 35898, true);
         renderSkyBlit(index, this.countValue, 1024, "star-cache.frag");
         this.bindPrimaryTexture(0);
         GL33C.glGenerateMipmap(34067);
      } catch (RuntimeException runtimeException) {
         this.close();
         throw runtimeException;
      } finally {
         GlStateHelper.deleteFramebuffer(index);
      }
   }

   private static int createTexture(int index, int index2, boolean flag) {
      int index3 = GlStateHelper.glGenTextures();
      bindTextureUnit(index3, 0);
      GL33C.glTexParameteri(34067, 10241, flag ? 9987 : 9729);
      GL33C.glTexParameteri(34067, 10240, 9729);
      GL33C.glTexParameteri(34067, 10242, 33071);
      GL33C.glTexParameteri(34067, 10243, 33071);
      GL33C.glTexParameteri(34067, 32882, 33071);
      GL33C.glTexParameteri(34067, 33085, flag ? 10 : 0);
      if (flag && GL.getCapabilities().GL_EXT_texture_filter_anisotropic) {
         GL33C.glTexParameterf(34067, 34046, Math.min(4.0F, GL33C.glGetFloat(34047)));
      }

      for (int i = 0; i < 6; i++) {
         GL33C.glTexImage2D(34069 + i, 0, index2, index, index, 0, 6408, 5126, 0L);
      }

      return index3;
   }

   private static void renderSkyBlit(int index, int index2, int index3, String text) {
      SkyShaderProgram skyShaderProgram = new SkyShaderProgram("sky/blackhole/fullscreen.vert", "sky/blackhole/" + text);

      try {
         GlStateHelper._glBindFramebuffer(index);
         GlStateHelper._viewport(0, 0, index3, index3);
         skyShaderProgram.use();
         skyShaderProgram.glUniform2f("iResolution", (double)index3, (double)index3);
         skyShaderProgram.glUniform1f("u_StarFieldHeight", 1080.0);
         skyShaderProgram.glUniform1f("u_StarPixelAngle", 0.0);

         for (int i = 0; i < 6; i++) {
            GL33C.glFramebufferTexture2D(36160, 36064, 34069 + i, index2, 0);
            if (GL33C.glCheckFramebufferStatus(36160) != 36053) {
               throw new IllegalStateException("Incomplete directional sky cache");
            }

            skyShaderProgram._glUniform1i("u_Face", i);
            GL33C.glDrawArrays(4, 0, 3);
         }
      } finally {
         skyShaderProgram.close();
      }
   }

   public void bindSecondaryTexture(int index) {
      bindTextureUnit(this.lensCacheTexture, index);
   }

   public void bindPrimaryTexture(int index) {
      bindTextureUnit(this.countValue, index);
   }

   private static void bindTextureUnit(int index, int index2) {
      GlStateManager._activeTexture(33984 + index2);
      GL33C.glBindTexture(34067, index);
   }

   @Override
   public void close() {
      if (this.countValue != 0) {
         GlStateHelper._deleteTexture(this.countValue);
      }

      if (this.lensCacheTexture != 0) {
         GlStateHelper._deleteTexture(this.lensCacheTexture);
      }

      this.countValue = this.lensCacheTexture = 0;
   }
}
