package lalahack.util.network;

import java.awt.Color;
import net.minecraft.util.math.BlockPos;
public class ChatMarkerPayload {
   private final BlockPos blockPos;
   private final Color color;

   public ChatMarkerPayload(
      BlockPos IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlll1II, Color IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllII1I
   ) {
      this.blockPos = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlll1II;
      this.color = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllII1I;
   }

   public BlockPos getBlockPos() {
      return this.blockPos;
   }

   public Color getColor() {
      return this.color;
   }
}
