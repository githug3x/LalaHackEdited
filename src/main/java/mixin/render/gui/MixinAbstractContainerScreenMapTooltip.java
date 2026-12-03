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
public abstract class MixinAbstractContainerScreenMapTooltip {
   @Shadow
   protected Slot focusedSlot;

   @Inject(
      method = {"drawMouseoverTooltip"},
      at = {@At("TAIL")}
   )
   private void lalahack$renderMapPreview(DrawContext context, int index, int index2, CallbackInfo callbackInfo) {
      if (this.focusedSlot != null && this.focusedSlot.hasStack()) {
         ToolTipsModule.renderMapTooltip(context, this.focusedSlot.getStack(), index, index2);
      }
   }
}
