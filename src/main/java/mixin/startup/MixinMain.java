package mixin.startup;
import net.minecraft.client.main.Main;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import lalahack.core.auth.session.AuthBootstrap;

@Mixin({Main.class})
public abstract class MixinMain {
   @Inject(
      method = {"main"},
      at = {@At("HEAD")}
   )
   private static void lalahack$loginPreflight(String[] names, CallbackInfo callbackInfo) {
      AuthBootstrap.bootstrapAuth();
   }

   @ModifyConstant(
      method = {"main"},
      constant = {@Constant(
         intValue = 854
      )}
   )
   private static int didahack$defaultWindowWidth(int index) {
      return 1280;
   }

   @ModifyConstant(
      method = {"main"},
      constant = {@Constant(
         intValue = 480
      )}
   )
   private static int didahack$defaultWindowHeight(int index) {
      return 720;
   }
}
