package mixin.render;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.BossBarHud;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import lalahack.mod.modules.render.NoRenderModule;

@Mixin({BossBarHud.class})
public class MixinBossHealthOverlay {
   @Inject(
      method = {"render"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void lalahack$onRenderBossHealth(DrawContext context, CallbackInfo callbackInfo) {
      if (NoRenderModule.getNoRenderModule() != null && NoRenderModule.isSettingActive(NoRenderModule.getNoRenderModule().bossBarSetting)) {
         callbackInfo.cancel();
      }
   }
}
