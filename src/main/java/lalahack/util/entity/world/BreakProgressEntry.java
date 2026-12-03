package lalahack.util.entity.world;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import lalahack.api.runtime.Globals;
import lalahack.mod.modules.render.BreakESPModule;
public class BreakProgressEntry {
   public BlockPos blockPos;
   public final int countValue;
   private final long timeValue = System.currentTimeMillis();
   public long lastUpdateTime = this.timeValue;
   public double ratio;
   public boolean flagValue;
   public boolean broken;

   public BreakProgressEntry(BreakESPModule breakESPModule, BlockPos pos, int index, boolean flag) {
      this.blockPos = pos.toImmutable();
      this.countValue = index;
      this.ratio = Math.max(50.0, BreakESPModule.estimateBreakMillis(pos, flag));
   }

   public PlayerEntity getPlayer() {
      return (Globals.mc.world == null ? null : Globals.mc.world.getEntityById(this.countValue)) instanceof PlayerEntity player ? player : null;
   }

   public long getElapsedTime(long time) {
      return time - Math.max(this.timeValue, this.lastUpdateTime);
   }

   public long max(long time) {
      return Math.max(0L, time - this.timeValue);
   }
}
