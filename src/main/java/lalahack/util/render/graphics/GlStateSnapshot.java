package lalahack.util.render.graphics;

import com.mojang.blaze3d.opengl.GlStateManager;
import java.nio.IntBuffer;
import org.lwjgl.opengl.GL11C;
import org.lwjgl.opengl.GL15C;
import org.lwjgl.opengl.GL20C;
import org.lwjgl.opengl.GL30C;
import org.lwjgl.opengl.GL33C;
import org.lwjgl.system.MemoryStack;
public class GlStateSnapshot {
   private final int countValue;
   private final int boundDrawFramebuffer;
   private final int boundProgram;
   private final int activeTextureUnit;
   private final int boundTextureUnit0;
   private final int boundTextureUnit1;
   private final int boundTextureUnit2;
   private final int boundSampler0;
   private final int boundSampler1;
   private final int boundSampler2;
   private final int boundVertexArray;
   private final int boundArrayBuffer;
   private final int boundElementArrayBuffer;
   private final int blendSrcRgb;
   private final int blendDstRgb;
   private final int blendSrcAlpha;
   private final int blendDstAlpha;
   private final boolean flagValue;
   private final boolean depthTestEnabled;
   private final boolean cullEnabled;
   private final boolean scissorTestEnabled;
   private final int colorMaskBits;
   private final int viewportX;
   private final int viewportY;
   private final int viewportWidth;
   private final int viewportHeight;

   private GlStateSnapshot(
      int IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlllI1ll,
      int IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlllIlI1,
      int IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlllI1I1,
      int IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlllI1l1,
      int IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlllIl1I,
      int IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlllIl11,
      int IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlllI1II,
      int IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlll1I1I,
      int IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlll1III,
      int IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlllI111,
      int IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlllIllI,
      int IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlll1II1,
      int IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlllI1Il,
      int IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlllI11l,
      int IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlll1IIl,
      int IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlllIll1,
      int IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlllIlII,
      boolean IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll1ll1l,
      boolean IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll1llII,
      boolean IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll1llIl,
      boolean IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll1llI1,
      int IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlllI1lI,
      int IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlllI11I,
      int IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlllIlIl,
      int IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlllIlll,
      int IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlllIl1l
   ) {
      this.countValue = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlllI1ll;
      this.boundDrawFramebuffer = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlllIlI1;
      this.boundProgram = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlllI1I1;
      this.activeTextureUnit = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlllI1l1;
      this.boundTextureUnit0 = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlllIl1I;
      this.boundTextureUnit1 = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlllIl11;
      this.boundTextureUnit2 = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlllI1II;
      this.boundSampler0 = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlll1I1I;
      this.boundSampler1 = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlll1III;
      this.boundSampler2 = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlllI111;
      this.boundVertexArray = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlllIllI;
      this.boundArrayBuffer = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlll1II1;
      this.boundElementArrayBuffer = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlllI1Il;
      this.blendSrcRgb = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlllI11l;
      this.blendDstRgb = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlll1IIl;
      this.blendSrcAlpha = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlllIll1;
      this.blendDstAlpha = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlllIlII;
      this.flagValue = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll1ll1l;
      this.depthTestEnabled = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll1llII;
      this.cullEnabled = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll1llIl;
      this.scissorTestEnabled = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll1llI1;
      this.colorMaskBits = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlllI1lI;
      this.viewportX = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlllI11I;
      this.viewportY = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlllIlIl;
      this.viewportWidth = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlllIlll;
      this.viewportHeight = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlllIl1l;
   }

   public static GlStateSnapshot captureGlState() {
      MemoryStack memoryStack = MemoryStack.stackPush();

      GlStateSnapshot glStateSnapshot;
      try {
         IntBuffer intBuffer = memoryStack.mallocInt(4);
         IntBuffer intBuffer2 = memoryStack.mallocInt(4);
         GL11C.glGetIntegerv(3107, intBuffer2);
         GL11C.glGetIntegerv(2978, intBuffer);
         int index = GL11C.glGetInteger(34016);
         GlStateManager._activeTexture(33984);
         int index2 = GL11C.glGetInteger(32873);
         int index3 = GL33C.glGetInteger(35097);
         GlStateManager._activeTexture(33985);
         int index4 = GL11C.glGetInteger(32873);
         int index5 = GL33C.glGetInteger(35097);
         GlStateManager._activeTexture(33986);
         int index6 = GL11C.glGetInteger(32873);
         int index7 = GL33C.glGetInteger(35097);
         GlStateManager._activeTexture(index);
         glStateSnapshot = new GlStateSnapshot(
            GL30C.glGetInteger(36006),
            GL30C.glGetInteger(36010),
            GL20C.glGetInteger(35725),
            index,
            index2,
            index4,
            index6,
            index3,
            index5,
            index7,
            GL30C.glGetInteger(34229),
            GL15C.glGetInteger(34964),
            GL15C.glGetInteger(34965),
            GL11C.glGetInteger(32969),
            GL11C.glGetInteger(32968),
            GL11C.glGetInteger(32971),
            GL11C.glGetInteger(32970),
            GL11C.glIsEnabled(3042),
            GL11C.glIsEnabled(2929),
            GL11C.glIsEnabled(2884),
            GL11C.glIsEnabled(3089),
            intBuffer2.get(0) | intBuffer2.get(1) << 1 | intBuffer2.get(2) << 2 | intBuffer2.get(3) << 3,
            intBuffer.get(0),
            intBuffer.get(1),
            intBuffer.get(2),
            intBuffer.get(3)
         );
      } catch (Throwable cause) {
         if (memoryStack != null) {
            try {
               memoryStack.close();
            } catch (Throwable caught) {
               cause.addSuppressed(caught);
            }
         }

         throw cause;
      }

      if (memoryStack != null) {
         memoryStack.close();
      }

      return glStateSnapshot;
   }

   public void restoreGlState() {
      GlStateManager._glUseProgram(this.boundProgram);
      GlStateManager._glBindFramebuffer(36160, this.countValue);
      GlStateManager._glBindFramebuffer(36008, this.boundDrawFramebuffer);
      GlStateManager._viewport(this.viewportX, this.viewportY, this.viewportWidth, this.viewportHeight);
      GlStateManager._glBindVertexArray(this.boundVertexArray);
      GlStateManager._glBindBuffer(34962, this.boundArrayBuffer);
      GlStateManager._glBindBuffer(34963, this.boundElementArrayBuffer);
      GlStateManager._activeTexture(33984);
      GlStateManager._bindTexture(this.boundTextureUnit0);
      GL33C.glBindSampler(0, this.boundSampler0);
      GlStateManager._activeTexture(33985);
      GlStateManager._bindTexture(this.boundTextureUnit1);
      GL33C.glBindSampler(1, this.boundSampler1);
      GlStateManager._activeTexture(33986);
      GlStateManager._bindTexture(this.boundTextureUnit2);
      GL33C.glBindSampler(2, this.boundSampler2);
      GlStateManager._activeTexture(this.activeTextureUnit);
      if (this.scissorTestEnabled) {
         GlStateManager._enableScissorTest();
      } else {
         GlStateManager._disableScissorTest();
      }

      GlStateManager._colorMask((this.colorMaskBits & 1) != 0, (this.colorMaskBits & 2) != 0, (this.colorMaskBits & 4) != 0, (this.colorMaskBits & 8) != 0);
      GlStateManager._blendFuncSeparate(this.blendSrcRgb, this.blendDstRgb, this.blendSrcAlpha, this.blendDstAlpha);
      if (this.flagValue) {
         GlStateManager._enableBlend();
      } else {
         GlStateManager._disableBlend();
      }

      if (this.depthTestEnabled) {
         GlStateManager._enableDepthTest();
      } else {
         GlStateManager._disableDepthTest();
      }

      if (this.cullEnabled) {
         GlStateManager._enableCull();
      } else {
         GlStateManager._disableCull();
      }
   }

   public int getCountValue() {
      return this.countValue;
   }

   public int getCountValue2() {
      return this.boundDrawFramebuffer;
   }

   public int getCountValue3() {
      return this.boundProgram;
   }

   public int getCountValue4() {
      return this.activeTextureUnit;
   }

   public int getCountValue5() {
      return this.boundTextureUnit0;
   }

   public int getCountValue6() {
      return this.boundTextureUnit1;
   }

   public int getCountValue7() {
      return this.boundTextureUnit2;
   }

   public int getCountValue8() {
      return this.boundSampler0;
   }

   public int getCountValue9() {
      return this.boundSampler1;
   }

   public int getCountValue10() {
      return this.boundSampler2;
   }

   public int getCountValue11() {
      return this.boundVertexArray;
   }

   public int getCountValue12() {
      return this.boundArrayBuffer;
   }

   public int getCountValue13() {
      return this.boundElementArrayBuffer;
   }

   public int getCountValue14() {
      return this.blendSrcRgb;
   }

   public int getCountValue15() {
      return this.blendDstRgb;
   }

   public int getCountValue16() {
      return this.blendSrcAlpha;
   }

   public int getCountValue17() {
      return this.blendDstAlpha;
   }

   public boolean isFlagValue() {
      return this.flagValue;
   }

   public boolean isFlagValue2() {
      return this.depthTestEnabled;
   }

   public boolean isFlagValue3() {
      return this.cullEnabled;
   }

   public boolean isFlagValue4() {
      return this.scissorTestEnabled;
   }

   public int getCountValue18() {
      return this.colorMaskBits;
   }

   public int getCountValue19() {
      return this.viewportX;
   }

   public int getCountValue20() {
      return this.viewportY;
   }

   public int getCountValue21() {
      return this.viewportWidth;
   }

   public int getCountValue22() {
      return this.viewportHeight;
   }
}
