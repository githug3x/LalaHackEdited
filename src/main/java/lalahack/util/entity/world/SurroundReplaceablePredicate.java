package lalahack.util.entity.world;

import java.util.function.BooleanSupplier;
import net.minecraft.util.math.BlockPos;
import lalahack.mod.modules.combat.SurroundModule;
public class SurroundReplaceablePredicate implements BooleanSupplier {
   final BlockPos blockPos;
   final SurroundModule surroundModule;

   public SurroundReplaceablePredicate(SurroundModule surroundModule2, BlockPos pos) {
      this.surroundModule = surroundModule2;
      this.blockPos = pos;
   }

   @Override
   public boolean getAsBoolean() {
      return this.surroundModule.canReplace(this.blockPos);
   }
}
