package mixin.player;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import lalahack.mod.modules.player.MineTweakModule;
import lalahack.mod.modules.player.SpeedMineModule;
import lalahack.mod.settings.enums.ui.Configurable;

@Mixin({ClientPlayerInteractionManager.class})
public class MixinMultiPlayerGameMode {
   @Shadow
   private ItemStack selectedStack;

   @Inject(
      method = {"attackBlock"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void lalahack$speedMineStartDestroyBlock(BlockPos pos, Direction dir, CallbackInfoReturnable callbackInfoReturnable) {
      if (SpeedMineModule.tryMine(pos, dir)) {
         callbackInfoReturnable.setReturnValue(false);
      }
   }

   @Inject(
      method = {"cancelBlockBreaking"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void lalahack$noMineAbort(CallbackInfo callbackInfo) {
      if (Configurable.isNotInGame()) {
         callbackInfo.cancel();
      }
   }

   @ModifyVariable(
      method = {"isCurrentlyBreaking"},
      at = @At("STORE"),
      ordinal = 0
   )
   private ItemStack lalahack$noMineReset(ItemStack stack) {
      return MineTweakModule.isNoMineResetEnabled() ? this.selectedStack : stack;
   }

   @ModifyConstant(
      method = {"updateBlockBreakingProgress"},
      constant = {@Constant(
         intValue = 5
      )}
   )
   private int lalahack$noMineDelay(int index) {
      return MineTweakModule.isNoMineDelayEnabled() ? 0 : index;
   }
}
