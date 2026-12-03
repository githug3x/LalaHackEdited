package lalahack.util.render.graphics;

import com.mojang.blaze3d.opengl.GlStateManager;
import java.nio.ByteBuffer;
import net.minecraft.client.texture.GlTexture;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import org.lwjgl.opengl.GL11C;
import org.lwjgl.opengl.GL20C;

public final class GlRenderUtil {
   private GlRenderUtil() {
   }

   public static void _glBindVertexArray(int index) {
      GlStateManager._glBindVertexArray(index);
   }

   public static void bindIndexBuffer(int index) {
      if (index != 0) {
      }

      GlStateManager._glBindBuffer(34963, index != 0 ? index : 0);
   }

   public static void compileShader(int index) {
      GlStateManager.glCompileShader(index);
      if (GlStateManager.glGetShaderi(index, 35713) == 0) {
         throw new IllegalStateException(GlStateManager.glGetShaderInfoLog(index, 4096));
      }
   }

   public static void linkProgram(int index, int index2, int index3) {
      GlStateManager.glAttachShader(index, index2);
      GlStateManager.glAttachShader(index, index3);
      GL20C.glBindAttribLocation(index, 0, "pos");
      GlStateManager.glLinkProgram(index);
      if (GL20C.glGetProgrami(index, 35714) == 0) {
         throw new IllegalStateException(GL20C.glGetProgramInfoLog(index, 4096));
      }
   }

   public static int _glGetUniformLocation(int index, String text) {
      return GlStateManager._glGetUniformLocation(index, text);
   }

   public static void glUniform1f(int index, float value) {
      GL20C.glUniform1f(index, value);
   }

   public static void glUniform2f(int index, float value, float value2) {
      GL20C.glUniform2f(index, value, value2);
   }

   public static void setDefaultPixelStore() {
      GlStateManager._pixelStore(3314, 0);
      GlStateManager._pixelStore(3317, 4);
   }

   public static void glTexImage2D(int index, int index2, int index3, int index4, int index5, int index6, int index7, int index8, ByteBuffer byteBuffer) {
      GL11C.glTexImage2D(index, index2, index3, index4, index5, index6, index7, index8, byteBuffer);
   }

   public static void bindTextureByIdentifier(Identifier id) {
      if (MinecraftClient.getInstance().getTextureManager().getTexture(id).getGlTexture() instanceof GlTexture glTexture) {
         bindTexture(glTexture.getGlId(), 0);
      }
   }

   public static void bindTexture(int index, int index2) {
      GlStateManager._activeTexture(33984 + index2);
      GlStateManager._bindTexture(index);
   }

   public static void bindTexture(int index) {
      bindTexture(index, 0);
   }

   public static void _bindTexture(int index) {
      GlStateManager._bindTexture(index);
   }
}
