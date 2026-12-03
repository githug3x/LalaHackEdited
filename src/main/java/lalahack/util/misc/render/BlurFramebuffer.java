package lalahack.util.misc.render;

// Recovered from zkm-final.jar with CFR 0.152. Missing String-supplier
// bootstrap targets use descriptive GPU debug labels; rendering logic is retained.

import com.mojang.blaze3d.opengl.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.TextureFormat;
import net.minecraft.client.util.Window;
import net.minecraft.client.gl.GlBackend;
import net.minecraft.client.texture.GlTexture;
import net.minecraft.client.MinecraftClient;
import org.lwjgl.opengl.GL11C;
public class BlurFramebuffer {
    private int countValue = -1;
    private GpuTexture colorTexture;
    public int textureId = -1;
    public double ratio;
    public int width;
    public int height;

    public BlurFramebuffer(double d) {
        this.ratio = d;
        this.resizeTargets();
    }

    private void resizeTargets() {
        Window PackageInfo10412 = MinecraftClient.getInstance().getWindow();
        this.width = Math.max(1, (int)((double)PackageInfo10412.getFramebufferWidth() * this.ratio));
        this.height = Math.max(1, (int)((double)PackageInfo10412.getFramebufferHeight() * this.ratio));
        this.colorTexture = RenderSystem.getDevice().createTexture(() -> "BlurFramebuffer", 15, TextureFormat.RGBA8, this.width, this.height, 1, 1);
        GpuTexture gpuTexture = this.colorTexture;
        if (!(gpuTexture instanceof GlTexture)) {
            throw new IllegalStateException("Blur framebuffer requires OpenGL texture backend");
        }
        GlTexture class_108682 = (GlTexture)gpuTexture;
        this.textureId = class_108682.getGlId();
        this.countValue = class_108682.getOrCreateFramebuffer(((GlBackend)RenderSystem.getDevice()).getBufferManager(), null);
        GlStateManager._glBindFramebuffer((int)36160, (int)this.countValue);
        GlStateManager._bindTexture((int)this.textureId);
        GlStateManager._texParameter((int)3553, (int)10242, (int)33071);
        GlStateManager._texParameter((int)3553, (int)10243, (int)33071);
        GlStateManager._texParameter((int)3553, (int)10241, (int)9729);
        GlStateManager._texParameter((int)3553, (int)10240, (int)9729);
        GL11C.glDrawBuffer((int)36064);
        GL11C.glReadBuffer((int)36064);
        this._glBindFramebuffer();
    }

    public void bind() {
        GlStateManager._glBindFramebuffer((int)36160, (int)this.countValue);
        GL11C.glDrawBuffer((int)36064);
    }

    public int getCountValue() {
        return this.countValue;
    }

    public void _viewport() {
        GlStateManager._viewport((int)0, (int)0, (int)this.width, (int)this.height);
    }

    public void _glBindFramebuffer() {
        GlStateManager._glBindFramebuffer((int)36160, (int)GlStateManager.getFrameBuffer((int)36160));
    }

    public void destroy() {
        if (this.colorTexture != null) {
            this.colorTexture.close();
        }
        this.colorTexture = null;
        this.countValue = -1;
        this.textureId = -1;
        this.resizeTargets();
    }

    public void release() {
        if (this.colorTexture != null) {
            this.colorTexture.close();
        }
        this.colorTexture = null;
        this.countValue = -1;
        this.textureId = -1;
        this.width = 0;
        this.height = 0;
    }
}

