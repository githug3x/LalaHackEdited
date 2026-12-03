package mixin.render;
import net.minecraft.client.MinecraftClient;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import org.spongepowered.asm.mixin.Mixin;
import lalahack.mod.modules.client.AntiCrashModule;

@Mixin({MinecraftClient.class})
public class MixinMinecraftAntiCrash {
   @WrapMethod(
      method = {"render"}
   )
   private void lalahack$recoverRunTick(boolean flag, Operation operation) {
      try {
         operation.call(new Object[]{flag});
      } catch (Throwable cause) {
         if (!AntiCrashModule.shouldSuppressCrash((MinecraftClient)(Object)this, cause)) {
            if (cause instanceof Error error) {
               throw error;
            }

            throw new RuntimeException(cause);
         }
      }
   }
}
