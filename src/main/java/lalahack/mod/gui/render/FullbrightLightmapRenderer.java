package lalahack.mod.gui.render;

// Recovered from zkm-final.jar with CFR 0.152. Missing String-supplier
// bootstrap targets use descriptive GPU debug labels; rendering logic is retained.

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.Std140Builder;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTextureView;
import java.awt.Color;
import java.nio.ByteBuffer;
import java.util.OptionalInt;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gl.MappableRingBuffer;
import org.joml.Vector3f;
import org.joml.Vector3fc;

public final class FullbrightLightmapRenderer {
    private static MappableRingBuffer mappableRingBuffer;
    private static GpuTextureView lightmapTextureView;

    private FullbrightLightmapRenderer() {
    }

    public static void updateLightmapTargets(MappableRingBuffer class_112852, GpuTextureView gpuTextureView) {
        mappableRingBuffer = class_112852;
        lightmapTextureView = gpuTextureView;
    }

    public static boolean hasLightmapTargets() {
        return mappableRingBuffer != null && lightmapTextureView != null;
    }

    public static void updateLightmapColor(Color color) {
        if (!FullbrightLightmapRenderer.hasLightmapTargets()) {
            return;
        }
        MappableRingBuffer class_112852 = mappableRingBuffer;
        GpuTextureView gpuTextureView = lightmapTextureView;
        CommandEncoder commandEncoder = RenderSystem.getDevice().createCommandEncoder();
        try (GpuBuffer.MappedView mappedView = commandEncoder.mapBuffer(class_112852.getBlocking(), false, true);){
            Std140Builder std140Builder = Std140Builder.intoBuffer((ByteBuffer)mappedView.data());
            std140Builder.putFloat(1.0f);
            std140Builder.putFloat(0.0f);
            std140Builder.putFloat(0.0f);
            std140Builder.putFloat(0.0f);
            std140Builder.putFloat(0.0f);
            std140Builder.putFloat(0.0f);
            std140Builder.putFloat(1.0f);
            std140Builder.putVec3((Vector3fc)new Vector3f(0.0f, 0.0f, 0.0f));
            std140Builder.putVec3((Vector3fc)new Vector3f((float)color.getRed() / 255.0f, (float)color.getGreen() / 255.0f, (float)color.getBlue() / 255.0f));
        }
        RenderPass renderPass = commandEncoder.createRenderPass(() -> "FullbrightLightmapRenderer", gpuTextureView, OptionalInt.empty());
        try {
            renderPass.setPipeline(RenderPipelines.BILT_SCREEN_LIGHTMAP);
            RenderSystem.bindDefaultUniforms((RenderPass)renderPass);
            renderPass.setUniform("LightmapInfo", class_112852.getBlocking());
            renderPass.draw(0, 3);
        }
        finally {
            if (renderPass != null) {
                renderPass.close();
            }
        }
        class_112852.rotate();
    }
}

