package mixin.world;
import net.minecraft.world.BlockView;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.block.ShapeContext;
import net.minecraft.block.AbstractBlock.AbstractBlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import lalahack.mod.modules.player.SpeedMineModule;

@Mixin({net.minecraft.block.AbstractBlock.AbstractBlockState.class})
public abstract class MixinBlockStateBase {
   @Inject(
      method = {"getCollisionShape(Lnet/minecraft/world/BlockView;Lnet/minecraft/util/math/BlockPos;)Lnet/minecraft/util/shape/VoxelShape;"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void lalahack$noCollide(BlockView blockView, BlockPos pos, CallbackInfoReturnable callbackInfoReturnable) {
      if (shouldRemoveCollision(pos)) {
         callbackInfoReturnable.setReturnValue(VoxelShapes.empty());
      }
   }

   @Inject(
      method = {"getCollisionShape(Lnet/minecraft/world/BlockView;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/ShapeContext;)Lnet/minecraft/util/shape/VoxelShape;"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void lalahack$noCollideWithContext(BlockView blockView, BlockPos pos, ShapeContext shapeContext, CallbackInfoReturnable callbackInfoReturnable) {
      if (shouldRemoveCollision(pos)) {
         callbackInfoReturnable.setReturnValue(VoxelShapes.empty());
      }
   }

   private static boolean shouldRemoveCollision(BlockPos pos) {
      BlockPos pos2 = SpeedMineModule.noCollidePos;
      return pos2 != null && pos2.equals(pos);
   }
}
