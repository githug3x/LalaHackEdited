package mixin.player;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.hit.HitResult;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.component.DataComponentTypes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import lalahack.mod.settings.enums.ui.Configurable;

@Mixin({MinecraftClient.class})
public class MixinMinecraftMultiTask {
   @Shadow
   public ClientPlayerEntity player;
   @Shadow
   public ClientWorld world;
   @Shadow
   public ClientPlayerInteractionManager interactionManager;
   @Shadow
   public HitResult crosshairTarget;
   @Shadow
   public int attackCooldown;

   @Inject(
      method = {"handleBlockBreaking"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void lalahack$multiTaskContinueAttack(boolean flag, CallbackInfo callbackInfo) {
      if (Configurable.isNotInGame() && this.player != null && this.world != null && this.interactionManager != null && this.player.isUsingItem()) {
         if (!flag) {
            this.attackCooldown = 0;
         }

         if (this.attackCooldown <= 0 && !this.player.getStackInHand(Hand.MAIN_HAND).contains(DataComponentTypes.PIERCING_WEAPON)) {
            if (flag && this.crosshairTarget instanceof BlockHitResult hit) {
               BlockPos pos = hit.getBlockPos();
               if (!this.world.getBlockState(pos).isAir()) {
                  Direction dir = hit.getSide();
                  if (this.interactionManager.updateBlockBreakingProgress(pos, dir)) {
                     this.world.spawnBlockBreakingParticle(pos, dir);
                     this.player.swingHand(Hand.MAIN_HAND);
                  }

                  callbackInfo.cancel();
                  return;
               }
            }

            this.interactionManager.cancelBlockBreaking();
            callbackInfo.cancel();
         } else {
            callbackInfo.cancel();
         }
      }
   }
}
