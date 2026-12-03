package mixin.world;
import net.minecraft.entity.EntityCollisionHandler;
import net.minecraft.entity.Entity;
import net.minecraft.world.World;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.block.CobwebBlock;
import net.minecraft.block.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import lalahack.mod.modules.movement.NoWebModule;
import lalahack.mod.settings.enums.combat.rotation.direction_policy.RotationPolicy;

@Mixin({CobwebBlock.class})
public class MixinWebBlock {
   @Inject(
      method = {"onEntityCollision"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void lalahack$applyNoWeb(BlockState state, World world, BlockPos pos, Entity entity, EntityCollisionHandler entityCollisionHandler, boolean flag, CallbackInfo callbackInfo) {
      NoWebModule noWebModule = NoWebModule.noWebModule;
      if (noWebModule != null && noWebModule.isSpeedAllowed(entity)) {
         RotationPolicy rotationPolicy = (RotationPolicy)noWebModule.modeSetting.getValue();
         if (rotationPolicy == RotationPolicy.IGNORE) {
            callbackInfo.cancel();
            entity.onLanding();
         } else if (rotationPolicy == RotationPolicy.CUSTOM) {
            callbackInfo.cancel();
            entity.slowMovement(state, new Vec3d(noWebModule.getHorizontalSpeed(), noWebModule.getVerticalSpeed(), noWebModule.getHorizontalSpeed()));
         }
      }
   }
}
