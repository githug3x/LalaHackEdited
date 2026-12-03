package mixin.render;
import net.minecraft.client.render.entity.state.ItemEntityRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import lalahack.util.entity.inventory.ItemRenderStateAccessor;

@Mixin({ItemEntityRenderState.class})
public class MixinItemEntityRenderState implements ItemRenderStateAccessor {
   @Unique
   private boolean lalahack$onGround;
   @Unique
   private float lalahack$yRot;

   @Override
   public boolean lalahack$isOnGround() {
      return this.lalahack$onGround;
   }

   @Override
   public void lalahack$setOnGround(boolean flag) {
      this.lalahack$onGround = flag;
   }

   @Override
   public float lalahack$getYRot() {
      return this.lalahack$yRot;
   }

   @Override
   public void lalahack$setYRot(float value) {
      this.lalahack$yRot = value;
   }
}
