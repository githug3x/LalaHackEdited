package lalahack.mod.gui.clickgui;

import net.minecraft.text.Text;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.math.MathHelper;
import net.minecraft.client.gui.screen.Screen;
import lalahack.mod.gui.render.MenuShaderRenderer;

public final class LoadingTransitionScreen extends Screen {
   private final Screen nextScreen;
   private final long timeValue = System.currentTimeMillis();
   private long lastFrameTime = System.nanoTime();
   private float amount;
   private boolean flagValue;

   public LoadingTransitionScreen(Screen screen) {
      super(Text.empty());
      this.nextScreen = screen;
   }

   public void render(DrawContext now, int now2, int now3, float now4) {
      long now5 = System.currentTimeMillis() - this.timeValue;
      long now6 = System.nanoTime();
      float value = this.lastFrameTime == 0L ? 0.0F : MathHelper.clamp((float)(now6 - this.lastFrameTime) / 1.0E9F, 0.0F, 0.25F);
      this.lastFrameTime = now6;
      float value2 = now5 < 6000L ? 1.0F : 0.0F;
      float value3 = Math.abs(value2 - this.amount);
      float value4 = value * 60.0F;
      float value5 = Math.min(10.0F, value3 * 0.02F) * 6.7F * value4;
      if (value5 >= value3) {
         this.amount = value2;
      } else if (value2 > this.amount) {
         this.amount += value5;
      } else {
         this.amount -= value5;
      }

      if (!MenuShaderRenderer.drawLoadingShader(now, this.amount)) {
         now.fill(0, 0, now.getScaledWindowWidth(), now.getScaledWindowHeight(), -16777216);
      }

      if (!this.flagValue && now5 >= 8000L) {
         this.flagValue = true;
         MinecraftClient.getInstance().setScreen(this.nextScreen);
      }
   }

   public boolean shouldCloseOnEsc() {
      return false;
   }

   public boolean shouldPause() {
      return false;
   }
}
