package lalahack.mod.render.shaders;

import org.lwjgl.opengl.GL32C;
import lalahack.util.render.graphics.GlStateHelper;
public class SkyFramebuffer implements AutoCloseable {
   private static final float[] floatArray = new float[]{0.0F, 0.0F, 0.0F, 0.0F};
   private int countValue;
   private int colorTextureId;
   private int auxiliaryTextureId;
   public SkyFramebuffer(int index, int index2) {
      this(index, index2, 34842);
   }
   public SkyFramebuffer(int index, int index2, int index3) {
      try {
         this.countValue = GlStateHelper.glGenFramebuffers();
         this.colorTextureId = GlStateHelper.glGenTextures();
         GlStateHelper.bindTexture(this.colorTextureId, 0);
         GL32C.glTexParameteri(3553, 10241, 9729);
         GL32C.glTexParameteri(3553, 10240, 9729);
         GL32C.glTexParameteri(3553, 10242, 33071);
         GL32C.glTexParameteri(3553, 10243, 33071);
         GL32C.glTexImage2D(3553, 0, index3, index, index2, 0, 6408, 5126, 0L);
         GlStateHelper._glBindFramebuffer(this.countValue);
         GL32C.glFramebufferTexture2D(36160, 36064, 3553, this.colorTextureId, 0);
         this.checkFramebufferStatus();
         this.clearTargets();
      } catch (RuntimeException runtimeException) {
         this.close();
         throw runtimeException;
      }
   }

   public int getCountValue2() {
      return this.colorTextureId;
   }

   public void createAuxiliaryTarget(int index, int index2) {
      if (this.auxiliaryTextureId != 0) {
         throw new IllegalStateException("Sky auxiliary target already exists");
      } else {
         GlStateHelper._glBindFramebuffer(this.countValue);
         this.auxiliaryTextureId = GlStateHelper.glGenTextures();
         GlStateHelper.bindTexture(this.auxiliaryTextureId, 0);
         GL32C.glTexParameteri(3553, 10241, 9729);
         GL32C.glTexParameteri(3553, 10240, 9729);
         GL32C.glTexParameteri(3553, 10242, 33071);
         GL32C.glTexParameteri(3553, 10243, 33071);
         GL32C.glTexImage2D(3553, 0, 34842, index, index2, 0, 6408, 5126, 0L);
         GL32C.glFramebufferTexture2D(36160, 36065, 3553, this.auxiliaryTextureId, 0);
         GL32C.glDrawBuffers(new int[]{36064, 36065});
         this.checkFramebufferStatus();
         this.clearTargets();
      }
   }

   public int getCountValue3() {
      return this.auxiliaryTextureId;
   }

   public void bindViewport(int index, int index2) {
      GlStateHelper._glBindFramebuffer(this.countValue);
      GlStateHelper._viewport(0, 0, index, index2);
   }

   void attachDepthTexture(int index) {
      GL32C.glFramebufferTexture2D(36160, 36096, 3553, index, 0);
      this.checkFramebufferStatus();
   }

   public void clearTargets() {
      GL32C.glClearBufferfv(6144, 0, floatArray);
      if (this.auxiliaryTextureId != 0) {
         GL32C.glClearBufferfv(6144, 1, floatArray);
      }
   }

   private void checkFramebufferStatus() {
      int index = GL32C.glCheckFramebufferStatus(36160);
      if (index != 36053) {
         throw new IllegalStateException("Incomplete sky framebuffer: 0x" + Integer.toHexString(index));
      }
   }

   @Override
   public void close() {
      if (this.countValue != 0) {
         GlStateHelper.deleteFramebuffer(this.countValue);
      }

      if (this.colorTextureId != 0) {
         GlStateHelper._deleteTexture(this.colorTextureId);
      }

      if (this.auxiliaryTextureId != 0) {
         GlStateHelper._deleteTexture(this.auxiliaryTextureId);
      }

      this.countValue = this.colorTextureId = this.auxiliaryTextureId = 0;
   }
}
