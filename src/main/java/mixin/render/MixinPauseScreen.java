package mixin.render;
import net.minecraft.text.Text;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.GameMenuScreen;
import net.minecraft.client.gui.screen.Screen;
import java.awt.Color;
import java.util.Objects;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({GameMenuScreen.class})
public abstract class MixinPauseScreen extends Screen {
   protected MixinPauseScreen(Text text) {
      super(text);
   }

   @Inject(
      method = {"render"},
      at = {@At("RETURN")}
   )
   private void lalahack$renderPoweredBy(DrawContext context, int index, int index2, float value, CallbackInfo callbackInfo) {
      int index3 = this.textRenderer.getWidth("lalahack.LaLaHack");
      int index4 = this.textRenderer.getWidth("Powered By kiss_O_o");
      Objects.requireNonNull(this.textRenderer);
      int index5 = this.height - 4 - 9;
      int index6 = index5 - 9 - 2;
      int index7 = this.width - 5 - index3;
      int index8 = this.width - 5 - index4;
      this.lalahack$drawBrightRainbowString(context, "lalahack.LaLaHack", index7, index6, 0L);
      this.lalahack$drawBrightRainbowString(context, "Powered By kiss_O_o", index8, index5, 180L);
   }

   @Unique
   private void lalahack$drawBrightRainbowString(DrawContext now, String now2, int now3, int now4, long now5) {
      long now6 = System.currentTimeMillis() + now5;
      int index = now3;

      for (int i = 0; i < now2.length(); i++) {
         char ch = now2.charAt(i);
         String text = String.valueOf(ch);
         float value = (float)((now6 + (long)i * 65L) % 1300L) / 1300.0F;
         int index2 = Color.HSBtoRGB(value, 0.48F, 1.0F);
         now.drawText(this.textRenderer, text, index, now4, index2, true);
         index += this.textRenderer.getWidth(text);
      }
   }
}
