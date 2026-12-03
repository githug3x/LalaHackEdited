package lalahack.util.render.graphics;

import lalahack.util.misc.render.BlurFramebuffer;

public class BlurFramebufferPair {
   public final BlurFramebuffer blurFramebuffer;
   public final BlurFramebuffer secondaryFramebuffer;
   public long timeValue = -1L;

   public BlurFramebufferPair() {
      this.blurFramebuffer = new BlurFramebuffer(0.5);
      this.secondaryFramebuffer = new BlurFramebuffer(0.5);
   }

   public void destroy() {
      this.blurFramebuffer.destroy();
      this.secondaryFramebuffer.destroy();
   }

   public void release() {
      this.blurFramebuffer.release();
      this.secondaryFramebuffer.release();
   }
}
