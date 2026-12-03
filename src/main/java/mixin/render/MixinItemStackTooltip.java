package mixin.render;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.tag.ItemTags;
import java.util.Optional;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import lalahack.mod.modules.misc.ToolTipsModule;

@Mixin({ItemStack.class})
public abstract class MixinItemStackTooltip {
   @Inject(
      method = {"getTooltipData"},
      at = {@At("RETURN")},
      cancellable = true
   )
   private void lalahack$filterTooltipImage(CallbackInfoReturnable callbackInfoReturnable) {
      ToolTipsModule toolTipsModule = (ToolTipsModule)lalahack.LaLaHack.moduleManager.getModule(ToolTipsModule.class);
      if (toolTipsModule != null && toolTipsModule.isEnabled() && !((Optional)callbackInfoReturnable.getReturnValue()).isEmpty()) {
         ItemStack stack = (ItemStack)(Object)this;
         if (stack.isOf(Items.FILLED_MAP) && !(Boolean)toolTipsModule.mapsEnabled.getValue()) {
            callbackInfoReturnable.setReturnValue(Optional.empty());
         } else if (stack.isIn(ItemTags.SHULKER_BOXES) && !(Boolean)toolTipsModule.booleanSetting.getValue()) {
            callbackInfoReturnable.setReturnValue(Optional.empty());
         }
      }
   }
}
