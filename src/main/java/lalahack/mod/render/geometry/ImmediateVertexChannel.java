package lalahack.mod.render.geometry;

// Recovered from zkm-final.jar with CFR 0.152. Missing String-supplier
// bootstrap targets use descriptive GPU debug labels; rendering logic is retained.

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexFormatElement;
import java.nio.ByteBuffer;
import java.util.OptionalDouble;
import java.util.OptionalInt;
import net.minecraft.client.texture.AbstractTexture;
import net.minecraft.client.render.TextureTransform;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.ColorHelper;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.joml.Vector4f;
import org.joml.Vector4fc;
import org.lwjgl.system.MemoryUtil;
import lalahack.api.runtime.Globals;
import lalahack.mod.gui.support.LuminRingBuffer;
import lalahack.util.gui.LhGuiRenderState;
public class ImmediateVertexChannel {
    private final LuminRingBuffer luminRingBuffer;
    private final VertexFormat drawVertexFormat;
    private final VertexFormat.DrawMode drawMode;
    private final int countValue;
    private final int positionOffset;
    private final int colorOffset;
    private final int uvOffset;
    private final int normalOffset;
    private final int lineWidthOffset;
    private final Vector3f vector3f = new Vector3f();
    private boolean flagValue;
    private long timeValue;
    private long baseAddress;
    private long submitOffset;
    private int vertexCount;
    private boolean ownsBuffer;
    private long vertexAddress;
    private RenderPipeline drawPipeline;
    private Identifier identifier;

    public ImmediateVertexChannel(VertexFormat vertexFormat, VertexFormat.DrawMode class_55962) {
        this.luminRingBuffer = new LuminRingBuffer(0x100000L, 32);
        this.drawVertexFormat = vertexFormat;
        this.drawMode = class_55962;
        this.countValue = vertexFormat.getVertexSize();
        this.positionOffset = ImmediateVertexChannel.getElementOffset(vertexFormat, VertexFormatElement.POSITION);
        this.colorOffset = ImmediateVertexChannel.getElementOffset(vertexFormat, VertexFormatElement.COLOR);
        this.uvOffset = ImmediateVertexChannel.getElementOffset(vertexFormat, VertexFormatElement.UV0);
        this.normalOffset = ImmediateVertexChannel.getElementOffset(vertexFormat, VertexFormatElement.NORMAL);
        this.lineWidthOffset = ImmediateVertexChannel.getElementOffset(vertexFormat, VertexFormatElement.LINE_WIDTH);
    }

    private static int getElementOffset(VertexFormat vertexFormat, VertexFormatElement vertexFormatElement) {
        return vertexFormat.contains(vertexFormatElement) ? vertexFormat.getOffset(vertexFormatElement) : -1;
    }

    public ImmediateVertexChannel begin(RenderPipeline renderPipeline, Identifier class_29602) {
        if (this.flagValue) {
            throw new IllegalStateException("Immediate channel is already building");
        }
        this.flagValue = true;
        this.timeValue = this.baseAddress;
        this.submitOffset = this.baseAddress;
        this.vertexCount = 0;
        this.drawPipeline = renderPipeline;
        this.identifier = class_29602;
        this.luminRingBuffer.mapCurrentSlot();
        return this;
    }

    public void writePosition(Matrix4f matrix4f, float f, float f2, float f3) {
        if (this.positionOffset < 0 || !this.ensureBuffer()) {
            return;
        }
        matrix4f.transformPosition(f, f2, f3, this.vector3f);
        long l = this.vertexAddress + (long)this.positionOffset;
        MemoryUtil.memPutFloat((long)l, (float)this.vector3f.x);
        MemoryUtil.memPutFloat((long)(l + 4L), (float)this.vector3f.y);
        MemoryUtil.memPutFloat((long)(l + 8L), (float)this.vector3f.z);
    }

    public void writeColor(int n) {
        if (this.colorOffset < 0 || !this.ensureBuffer()) {
            return;
        }
        int n2 = ColorHelper.toAbgr((int)n);
        long l = this.vertexAddress + (long)this.colorOffset;
        MemoryUtil.memPutInt((long)l, (int)(java.nio.ByteOrder.nativeOrder() == java.nio.ByteOrder.LITTLE_ENDIAN ? n2 : Integer.reverseBytes(n2)));
    }

    public void writeVec2(float f, float f2) {
        if (this.uvOffset < 0 || !this.ensureBuffer()) {
            return;
        }
        long l = this.vertexAddress + (long)this.uvOffset;
        MemoryUtil.memPutFloat((long)l, (float)f);
        MemoryUtil.memPutFloat((long)(l + 4L), (float)f2);
    }

    public void writeColor(float f, float f2, float f3) {
        if (this.normalOffset < 0 || !this.ensureBuffer()) {
            return;
        }
        long l = this.vertexAddress + (long)this.normalOffset;
        MemoryUtil.memPutByte((long)l, (byte)ImmediateVertexChannel.packNormalizedByte(f));
        MemoryUtil.memPutByte((long)(l + 1L), (byte)ImmediateVertexChannel.packNormalizedByte(f2));
        MemoryUtil.memPutByte((long)(l + 2L), (byte)ImmediateVertexChannel.packNormalizedByte(f3));
    }

    public void writeFloat(float f) {
        if (this.lineWidthOffset < 0 || !this.ensureBuffer()) {
            return;
        }
        MemoryUtil.memPutFloat((long)(this.vertexAddress + (long)this.lineWidthOffset), (float)f);
    }

    public void uploadBuffer() {
        if (!this.flagValue || this.vertexAddress == 0L) {
            return;
        }
        long l = this.vertexAddress;
        this.timeValue += (long)this.countValue;
        ++this.vertexCount;
        if (this.drawMode == VertexFormat.DrawMode.LINES) {
            long l2 = MemoryUtil.memAddress((ByteBuffer)this.luminRingBuffer.getMappedByteBuffer()) + this.timeValue;
            MemoryUtil.memCopy((long)l, (long)l2, (long)this.countValue);
            this.timeValue += (long)this.countValue;
            ++this.vertexCount;
        }
        this.vertexAddress = 0L;
    }

    private boolean ensureBuffer() {
        if (!this.flagValue) {
            return false;
        }
        if (this.vertexAddress != 0L) {
            return true;
        }
        long l = this.drawMode == VertexFormat.DrawMode.LINES ? (long)this.countValue * 2L : (long)this.countValue;
        this.luminRingBuffer.ensureCapacity(this.timeValue + l);
        if (!this.luminRingBuffer.isFlagValue()) {
            this.luminRingBuffer.mapCurrentSlot();
        }
        this.vertexAddress = MemoryUtil.memAddress((ByteBuffer)this.luminRingBuffer.getMappedByteBuffer()) + this.timeValue;
        return true;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled force condition propagation
     * Lifted jumps to return sites
     */
    public void render() {
        GpuTextureView gpuTextureView;
        GpuTextureView gpuTextureView2;
        long l;
        boolean bl;
        block22: {
            block21: {
                bl = false;
                l = this.timeValue;
                if (this.vertexCount > 0) break block21;
                if (this.luminRingBuffer.isFlagValue()) {
                    this.luminRingBuffer.unmap();
                }
                this.flagValue = false;
                this.timeValue = this.baseAddress;
                this.submitOffset = this.baseAddress;
                this.vertexCount = 0;
                this.vertexAddress = 0L;
                this.drawPipeline = null;
                this.identifier = null;
                return;
            }
            if (this.luminRingBuffer.isFlagValue()) {
                this.luminRingBuffer.unmap();
            }
            gpuTextureView2 = LhGuiRenderState.getColorAttachmentView();
            gpuTextureView = LhGuiRenderState.getDepthAttachmentView();
            if (gpuTextureView2 != null) break block22;
            if (this.luminRingBuffer.isFlagValue()) {
                this.luminRingBuffer.unmap();
            }
            this.flagValue = false;
            this.timeValue = this.baseAddress;
            this.submitOffset = this.baseAddress;
            this.vertexCount = 0;
            this.vertexAddress = 0L;
            this.drawPipeline = null;
            this.identifier = null;
            return;
        }
        try {
            GpuBufferSlice gpuBufferSlice = RenderSystem.getDynamicUniforms().write((Matrix4fc)RenderSystem.getModelViewMatrix(), (Vector4fc)new Vector4f(1.0f, 1.0f, 1.0f, 1.0f), (Vector3fc)new Vector3f(0.0f, 0.0f, 0.0f), (Matrix4fc)TextureTransform.DEFAULT_TEXTURING.getTransformSupplier());
            try (RenderPass renderPass = RenderSystem.getDevice().createCommandEncoder().createRenderPass(() -> "ImmediateVertexChannel", gpuTextureView2, OptionalInt.empty(), gpuTextureView, OptionalDouble.empty());){
                renderPass.setPipeline(this.drawPipeline);
                RenderSystem.bindDefaultUniforms((RenderPass)renderPass);
                renderPass.setUniform("DynamicTransforms", gpuBufferSlice);
                renderPass.setVertexBuffer(0, this.luminRingBuffer.getCurrentGpuBuffer());
                if (this.identifier != null) {
                    AbstractTexture ItemModelManager = Globals.mc.getTextureManager().getTexture(this.identifier);
                    renderPass.bindTexture("Sampler0", ItemModelManager.getGlTextureView(), ItemModelManager.getSampler());
                }
                switch (this.drawMode) {
                    case LINES: 
                    case QUADS: {
                        int n = this.drawMode.getIndexCount(this.vertexCount);
                        if (n <= 0) return;
                        RenderSystem.ShapeIndexBuffer class_55902 = RenderSystem.getSequentialBuffer((VertexFormat.DrawMode)this.drawMode);
                        GpuBuffer gpuBuffer = class_55902.getIndexBuffer(n);
                        renderPass.setIndexBuffer(gpuBuffer, class_55902.getIndexType());
                        renderPass.drawIndexed(Math.toIntExact(this.submitOffset / (long)this.countValue), 0, n, 1);
                        bl = true;
                        return;
                    }
                    default: {
                        renderPass.draw(Math.toIntExact(this.submitOffset / (long)this.countValue), this.vertexCount);
                        bl = true;
                        return;
                    }
                }
            }
        }
        finally {
            if (this.luminRingBuffer.isFlagValue()) {
                this.luminRingBuffer.unmap();
            }
            if (bl) {
                this.ownsBuffer = true;
                this.baseAddress = l;
            }
            this.flagValue = false;
            this.timeValue = this.baseAddress;
            this.submitOffset = this.baseAddress;
            this.vertexCount = 0;
            this.vertexAddress = 0L;
            this.drawPipeline = null;
            this.identifier = null;
        }
    }

    public void reset() {
        if (this.luminRingBuffer.isFlagValue()) {
            this.luminRingBuffer.unmap();
        }
        if (this.ownsBuffer) {
            this.luminRingBuffer.advanceSlot();
        }
        this.ownsBuffer = false;
        this.baseAddress = 0L;
        this.timeValue = 0L;
        this.submitOffset = 0L;
    }

    private static byte packNormalizedByte(float f) {
        float f2 = MathHelper.clamp((float)f, (float)-1.0f, (float)1.0f);
        return (byte)((int)(f2 * 127.0f) & 0xFF);
    }
}

