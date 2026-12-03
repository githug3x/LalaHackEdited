package lalahack.util.entity.world;

import net.minecraft.util.math.BlockPos;
import lalahack.mod.settings.enums.combat.placement.HoleKind;
public class HoleInfo {
   private final BlockPos blockPos;
   private final HoleKind holeKind;
   private final int countValue;
   private final int widthAlongZ;

   public HoleInfo(BlockPos pos, HoleKind holeKind2) {
      this(pos, holeKind2, 1, 1);
   }

   public HoleInfo(
      BlockPos IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllI111l,
      HoleKind IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIIIII,
      int IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll1lll1,
      int IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll1llll
   ) {
      this.blockPos = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllI111l;
      this.holeKind = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIIIII;
      this.countValue = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll1lll1;
      this.widthAlongZ = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll1llll;
   }

   public BlockPos getBlockPos() {
      return this.blockPos;
   }

   public HoleKind getHoleKind() {
      return this.holeKind;
   }

   public int getCountValue() {
      return this.countValue;
   }

   public int getCountValue2() {
      return this.widthAlongZ;
   }
}
