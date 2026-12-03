package mixin.render.gui;
import net.minecraft.client.gui.render.GuiRenderer;
import net.minecraft.client.MinecraftClient;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import java.awt.Color;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import lalahack.mod.gui.render.FullbrightLightmapRenderer;
import lalahack.mod.modules.render.FullbrightModule;
import lalahack.mod.settings.enums.ui.Configurable;

@Mixin({GuiRenderer.class})
public class MixinGuiRenderer {
   @Inject(
      method = {"render"},
      at = {@At("HEAD")}
   )
   private void lalahack$resetFullbrightForGui(GpuBufferSlice gpuBufferSlice, CallbackInfo callbackInfo) {
      if (isFullbrightLightmapActive() && MinecraftClient.getInstance().world != null) {
         FullbrightLightmapRenderer.updateLightmapColor(Color.WHITE);
      }
   }

   @Inject(
      method = {"render"},
      at = {@At("TAIL")}
   )
   private void lalahack$restoreFullbrightAfterGui(GpuBufferSlice gpuBufferSlice, CallbackInfo callbackInfo) {
      if (isFullbrightLightmapActive() && MinecraftClient.getInstance().world != null) {
         FullbrightLightmapRenderer.updateLightmapColor(Configurable.isNotInGame() ? FullbrightModule.getFullbrightColor() : Color.WHITE);
      }
   }

   private static boolean isFullbrightLightmapActive() {
      return (FullbrightModule.isFullbrightActive() || Configurable.isNotInGame()) && FullbrightLightmapRenderer.hasLightmapTargets();
   }
}
