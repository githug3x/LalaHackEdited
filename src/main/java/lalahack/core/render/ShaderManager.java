package lalahack.core.render;

import net.minecraft.client.gui.DrawContext;
import lalahack.mod.gui.render.RoundedBlurRenderer;
import lalahack.mod.gui.text.TextureBatchRenderer;
import lalahack.mod.modules.client.FontsModule;
import lalahack.util.gui.LhGuiRenderState;

public final class ShaderManager {
   private final TextureBatchRenderer textureBatchRenderer = new TextureBatchRenderer();

   public void flushRenderers() {
      LhGuiRenderState.incrementFrameCounter();
      RoundedBlurRenderer.invalidateBlurCache();
   }

   public TextureBatchRenderer getTextureBatchRenderer() {
      return this.textureBatchRenderer;
   }

   public void setupBatchRendering(DrawContext context) {
      FontsModule fontsModule = lalahack.LaLaHack.moduleManager == null ? null : (FontsModule)lalahack.LaLaHack.moduleManager.getModule(FontsModule.class);
      if (fontsModule != null && fontsModule.isEnabled() && (Boolean)fontsModule.batchRenderingSetting.getValue()) {
         this.textureBatchRenderer.beginBatch(context);
      }
   }

   public void flushTextBatch() {
      if (this.textureBatchRenderer.isFlagValue()) {
         this.textureBatchRenderer.flush();
      }
   }
}
