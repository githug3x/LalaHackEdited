package lalahack.util.render.graphics;

import com.mojang.blaze3d.opengl.GlStateManager;
import org.lwjgl.opengl.GL11C;
import org.lwjgl.opengl.GL30C;
public class GlStateHelper {
   private GlStateHelper() {
   }

   public static int glGenFramebuffers() {
      return GL30C.glGenFramebuffers();
   }

   public static int glGenTextures() {
      return GL11C.glGenTextures();
   }

   public static void deleteFramebuffer(int index) {
      if (index != 0) {
         if (GL11C.glGetInteger(36006) == index) {
            GlStateManager._glBindFramebuffer(36160, 0);
         }

         GL30C.glDeleteFramebuffers(index);
      }
   }

   public static void _deleteTexture(int index) {
      GlStateManager._deleteTexture(index);
   }

   public static void _glBindFramebuffer(int index) {
      GlStateManager._glBindFramebuffer(36160, index);
   }

   public static void bindTexture(int index, int index2) {
      GlStateManager._activeTexture(33984 + index2);
      GlStateManager._bindTexture(index);
   }

   public static void _glBindVertexArray(int index) {
      GlStateManager._glBindVertexArray(index);
   }

   public static void _glBindBuffer(int index) {
      GlStateManager._glBindBuffer(34962, index);
   }

   public static void _glUseProgram(int index) {
      GlStateManager._glUseProgram(index);
   }

   public static void _viewport(int index, int index2, int index3, int index4) {
      GlStateManager._viewport(index, index2, index3, index4);
   }

   public static void _disableScissorTest() {
      GlStateManager._disableScissorTest();
   }

   public static void _enableDepthTest() {
      GlStateManager._enableDepthTest();
   }

   public static void _disableDepthTest() {
      GlStateManager._disableDepthTest();
   }

   public static void _enableBlend() {
      GlStateManager._enableBlend();
   }

   public static void _disableBlend() {
      GlStateManager._disableBlend();
   }

   public static void _enableCull() {
      GlStateManager._enableCull();
   }

   public static void _disableCull() {
      GlStateManager._disableCull();
   }

   public static void _depthMask(boolean flag) {
      GlStateManager._depthMask(flag);
   }

   public static void _depthFunc(int index) {
      GlStateManager._depthFunc(index);
   }

   public static void _colorMask(boolean flag, boolean flag2, boolean flag3, boolean flag4) {
      GlStateManager._colorMask(flag, flag2, flag3, flag4);
   }
}
