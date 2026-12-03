package lalahack.util.render.graphics;

import com.mojang.blaze3d.opengl.GlStateManager;
import java.nio.FloatBuffer;
import org.lwjgl.opengl.GL11C;
import org.lwjgl.opengl.GL13C;
import org.lwjgl.opengl.GL33C;
import org.lwjgl.system.MemoryStack;
public class GlTextureState {
   private final int countValue;
   private final int previousTexture;
   private final int previousSampler;
   private final int boundTexture;
   private final int wrapS;
   private final int wrapT;
   private final int minFilter;
   private final int magFilter;
   private final float amount;
   private final float borderGreen;
   private final float borderBlue;
   private final float borderAlpha;

   private GlTextureState(
      int IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlllII1I,
      int IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlllII11,
      int IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlllIIll,
      int IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlllIII1,
      int IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlllIIIl,
      int IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlllIIlI,
      int IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlllIIl1,
      int IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlllII1l,
      float IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllI11Il,
      float IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllI11II,
      float IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllI11lI,
      float IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllI11l1
   ) {
      this.countValue = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlllII1I;
      this.previousTexture = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlllII11;
      this.previousSampler = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlllIIll;
      this.boundTexture = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlllIII1;
      this.wrapS = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlllIIIl;
      this.wrapT = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlllIIlI;
      this.minFilter = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlllIIl1;
      this.magFilter = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlllII1l;
      this.amount = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllI11Il;
      this.borderGreen = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllI11II;
      this.borderBlue = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllI11lI;
      this.borderAlpha = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllI11l1;
   }

   public static GlTextureState capture(int index) {
      MemoryStack memoryStack = MemoryStack.stackPush();

      GlTextureState glTextureState;
      try {
         int index2 = GL13C.glGetInteger(34016);
         GlStateManager._activeTexture(33984);
         int index3 = GL11C.glGetInteger(32873);
         int index4 = GL33C.glGetInteger(35097);
         GL33C.glBindSampler(0, 0);
         GlStateManager._bindTexture(index);
         FloatBuffer floatBuffer = memoryStack.mallocFloat(4);
         GL11C.glGetTexParameterfv(3553, 4100, floatBuffer);
         GlTextureState glTextureState2 = new GlTextureState(
            index2,
            index3,
            index4,
            index,
            GL11C.glGetTexParameteri(3553, 10242),
            GL11C.glGetTexParameteri(3553, 10243),
            GL11C.glGetTexParameteri(3553, 10241),
            GL11C.glGetTexParameteri(3553, 10240),
            floatBuffer.get(0),
            floatBuffer.get(1),
            floatBuffer.get(2),
            floatBuffer.get(3)
         );
         GL11C.glTexParameterfv(3553, 4100, memoryStack.floats(0.0F, 0.0F, 0.0F, 0.0F));
         GL11C.glTexParameteri(3553, 10242, 33069);
         GL11C.glTexParameteri(3553, 10243, 33069);
         GL11C.glTexParameteri(3553, 10241, 9728);
         GL11C.glTexParameteri(3553, 10240, 9728);
         glTextureState = glTextureState2;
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

      return glTextureState;
   }

   public void restore() {
      GlStateManager._activeTexture(33984);
      GlStateManager._bindTexture(this.boundTexture);
      MemoryStack memoryStack = MemoryStack.stackPush();

      try {
         GL11C.glTexParameterfv(3553, 4100, memoryStack.floats(this.amount, this.borderGreen, this.borderBlue, this.borderAlpha));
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

      GL11C.glTexParameteri(3553, 10242, this.wrapS);
      GL11C.glTexParameteri(3553, 10243, this.wrapT);
      GL11C.glTexParameteri(3553, 10241, this.minFilter);
      GL11C.glTexParameteri(3553, 10240, this.magFilter);
      GlStateManager._bindTexture(this.previousTexture);
      GL33C.glBindSampler(0, this.previousSampler);
      GlStateManager._activeTexture(this.countValue);
   }

   public int getCountValue() {
      return this.countValue;
   }

   public int getCountValue2() {
      return this.previousTexture;
   }

   public int getCountValue3() {
      return this.previousSampler;
   }

   public int getCountValue4() {
      return this.boundTexture;
   }

   public int getCountValue5() {
      return this.wrapS;
   }

   public int getCountValue6() {
      return this.wrapT;
   }

   public int getCountValue7() {
      return this.minFilter;
   }

   public int getCountValue8() {
      return this.magFilter;
   }

   public float getAmount() {
      return this.amount;
   }

   public float getAmount2() {
      return this.borderGreen;
   }

   public float getAmount3() {
      return this.borderBlue;
   }

   public float getAmount4() {
      return this.borderAlpha;
   }
}
