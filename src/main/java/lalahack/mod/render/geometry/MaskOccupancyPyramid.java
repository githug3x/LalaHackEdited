package lalahack.mod.render.geometry;

// Recovered from zkm-final.jar with CFR 0.152. Missing String-supplier
// bootstrap targets use descriptive GPU debug labels; rendering logic is retained.

import com.mojang.blaze3d.opengl.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.TextureFormat;
import net.minecraft.client.gl.GlBackend;
import net.minecraft.client.texture.GlTexture;
import org.lwjgl.opengl.GL33C;
import lalahack.mod.gui.clickgui.ScreenQuadRenderer;
import lalahack.mod.render.shaders.GlslShaderProgram;

public final class MaskOccupancyPyramid
implements AutoCloseable {
    private final GlTexture[] glTextureArray = new GlTexture[4];
    private GlslShaderProgram occupancyShader;
    private int countValue;
    private int sourceHeight;
    private int maskTileSize;
    private int resultTextureId;

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public void updatePyramid(int n, int n2, int n3, int n4) {
        if (n2 != this.countValue || n3 != this.sourceHeight) {
            this.releaseTextures();
            this.countValue = n2;
            this.sourceHeight = n3;
        }
        if (this.occupancyShader == null) {
            this.occupancyShader = new GlslShaderProgram("mask_occupancy.fsh");
        }
        this.occupancyShader._glUseProgram();
        this.occupancyShader.setUniform1i("DiffuseSampler", 0);
        GlStateManager._activeTexture((int)33984);
        GL33C.glBindSampler((int)0, (int)0);
        GlStateManager._disableBlend();
        GlStateManager._disableDepthTest();
        GlStateManager._disableCull();
        GlStateManager._disableScissorTest();
        GlStateManager._colorMask((boolean)true, (boolean)true, (boolean)true, (boolean)true);
        int n5 = n;
        int n6 = n2;
        int n7 = n3;
        this.maskTileSize = 1;
        for (int i = 0; i < this.glTextureArray.length; ++i) {
            int n8 = (n6 + 3) / 4;
            int n9 = (n7 + 3) / 4;
            if (this.glTextureArray[i] == null) {
                this.glTextureArray[i] = (GlTexture)RenderSystem.getDevice().createTexture(() -> "MaskOccupancyPyramid", 12, TextureFormat.RGBA8, n8, n9, 1, 1);
            }
            GlTexture class_108682 = this.glTextureArray[i];
            int n10 = class_108682.getOrCreateFramebuffer(((GlBackend)RenderSystem.getDevice()).getBufferManager(), null);
            GlStateManager._glBindFramebuffer((int)36160, (int)n10);
            GlStateManager._viewport((int)0, (int)0, (int)n8, (int)n9);
            GlStateManager._bindTexture((int)n5);
            this.occupancyShader.setUniform1i("SourceIsMask", i == 0 ? 1 : 0);
            ScreenQuadRenderer.drawQuad();
            try {
                ScreenQuadRenderer.endQuad();
            }
            finally {
                ScreenQuadRenderer.beginQuad();
            }
            n5 = class_108682.getGlId();
            this.maskTileSize *= 4;
            if (this.maskTileSize >= n4 * 2 + 3) break;
        }
        this.resultTextureId = n5;
    }

    public void bindTextures(GlslShaderProgram glslShaderProgram) {
        GlStateManager._activeTexture((int)33986);
        GL33C.glBindSampler((int)2, (int)0);
        GlStateManager._bindTexture((int)this.resultTextureId);
        GL33C.glTexParameteri((int)3553, (int)10241, (int)9728);
        GL33C.glTexParameteri((int)3553, (int)10240, (int)9728);
        glslShaderProgram.setUniform1i("MaskOccupancy", 2);
        glslShaderProgram.setUniform1i("MaskTileSize", this.maskTileSize);
        GlStateManager._activeTexture((int)33984);
    }

    private void releaseTextures() {
        for (int i = 0; i < this.glTextureArray.length; ++i) {
            if (this.glTextureArray[i] != null) {
                this.glTextureArray[i].close();
            }
            this.glTextureArray[i] = null;
        }
        this.resultTextureId = 0;
    }

    @Override
    public void close() {
        this.releaseTextures();
        if (this.occupancyShader != null) {
            this.occupancyShader.close();
        }
        this.occupancyShader = null;
        this.sourceHeight = 0;
        this.countValue = 0;
    }
}

