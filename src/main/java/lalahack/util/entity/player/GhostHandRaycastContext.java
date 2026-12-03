package lalahack.util.entity.player;

import net.minecraft.entity.Entity;
import net.minecraft.world.BlockView;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.block.BlockState;
import net.minecraft.world.RaycastContext;
import lalahack.mod.modules.player.GhostHandModule;
public final class GhostHandRaycastContext extends RaycastContext {
   public GhostHandRaycastContext(Vec3d vec, Vec3d vec2, boolean flag, Entity entity) {
      super(vec, vec2, net.minecraft.world.RaycastContext.ShapeType.OUTLINE, flag ? net.minecraft.world.RaycastContext.FluidHandling.ANY : net.minecraft.world.RaycastContext.FluidHandling.NONE, entity);
   }

   public VoxelShape getBlockShape(BlockState state, BlockView blockView, BlockPos pos) {
      return GhostHandModule.shouldBypassBlock(state) ? VoxelShapes.empty() : super.getBlockShape(state, blockView, pos);
   }
}
