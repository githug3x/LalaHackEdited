package mixin.render.gui;
import net.minecraft.text.Text;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import java.awt.Color;
import java.util.Objects;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({TitleScreen.class})
public abstract class MixinTitleScreen extends Screen {
   protected MixinTitleScreen(Text text) {
      super(text);
   }

   @Redirect(
      method = {"render"},
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/DrawContext;drawTextWithShadow(Lnet/minecraft/client/font/TextRenderer;Ljava/lang/String;III)V"
      )
   )
   private void lalahack$cancelVersionDraw(DrawContext context, TextRenderer textRenderer2, String text, int index, int index2, int index3) {
   }

   @Inject(
      method = {"render"},
      at = {@At("RETURN")}
   )
   private void lalahack$renderBottomLeftBrand(DrawContext context, int index, int index2, float value, CallbackInfo callbackInfo) {
      Objects.requireNonNull(this.textRenderer);
      int index3 = this.height - 4 - 9;
      int index4 = index3 - 9 - 2;
      this.lalahack$drawBrightRainbowString(context, "lalahack.LaLaHack", 4, index4, 0L);
      this.lalahack$drawBrightRainbowString(context, "Powered By kiss_O_o", 4, index3, 180L);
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
