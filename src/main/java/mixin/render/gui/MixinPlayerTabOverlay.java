package mixin.render.gui;

import java.util.stream.Stream;
import net.minecraft.client.gui.hud.PlayerListHud;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin({PlayerListHud.class})
public abstract class MixinPlayerTabOverlay {
   @ModifyConstant(
      method = {"collectPlayerEntries"},
      constant = {@Constant(
         longValue = 80L
      )},
      require = 0
   )
   private long lalahack$modifyTabLimit(long time) {
      return 1000L;
   }

   @Redirect(
      method = {"collectPlayerEntries"},
      at = @At(
         value = "INVOKE",
         target = "Ljava/util/stream/Stream;limit(J)Ljava/util/stream/Stream;"
      ),
      require = 0
   )
   private Stream lalahack$redirectTabLimit(Stream stream, long time) {
      return stream.limit(1000L);
   }
}
