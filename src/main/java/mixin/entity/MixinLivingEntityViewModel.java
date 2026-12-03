package mixin.entity;
import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import lalahack.mod.modules.render.ViewModelModule;

@Mixin({LivingEntity.class})
public abstract class MixinLivingEntityViewModel {
   @Inject(
      method = {"getHandSwingDuration"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void lalahack$swingDuration(CallbackInfoReturnable callbackInfoReturnable) {
      ViewModelModule viewModelModule = ViewModelModule.getViewModelModule();
      if (viewModelModule != null && viewModelModule.isEnabled() && (Boolean)viewModelModule.swingSpeed.getValue()) {
         callbackInfoReturnable.setReturnValue((Integer)viewModelModule.value.getValue());
      }
   }
}
