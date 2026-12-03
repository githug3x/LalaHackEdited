package mixin.render.gui;
import net.minecraft.screen.slot.Slot;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import lalahack.mod.modules.misc.ToolTipsModule;

@Mixin({HandledScreen.class})
public abstract class MixinAbstractContainerScreenTooltip {
   @Shadow
   protected Slot focusedSlot;

   @Inject(
      method = {"drawMouseoverTooltip"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void lalahack$renderShulkerTooltip(DrawContext context, int index, int index2, CallbackInfo callbackInfo) {
      if (this.focusedSlot != null && this.focusedSlot.hasStack() && ToolTipsModule.renderShulkerTooltip(context, this.focusedSlot.getStack(), index, index2)) {
         callbackInfo.cancel();
      }
   }
}
