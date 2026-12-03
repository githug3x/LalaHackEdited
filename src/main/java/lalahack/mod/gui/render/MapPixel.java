package lalahack.mod.gui.render;

import net.minecraft.block.Block;
public class MapPixel {
   private final int countValue;
   private final int row;
   private final int red;
   private final int green;
   private final int blue;
   private final boolean flagValue;
   private final Block whiteOrangeBlock;
   private final Block dyeBlock;

   MapPixel(
      int IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlll1I,
      int IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlll1l,
      int IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlll11,
      int IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlllI1,
      int IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlllI,
      boolean IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll1II,
      Block IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllII,
      Block IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlllII
   ) {
      this.countValue = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlll1I;
      this.row = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlll1l;
      this.red = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlll11;
      this.green = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlllI1;
      this.blue = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlllI;
      this.flagValue = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll1II;
      this.whiteOrangeBlock = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllII;
      this.dyeBlock = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlllII;
   }

   public int getCountValue() {
      return this.countValue;
   }

   public int getCountValue2() {
      return this.row;
   }

   public int getCountValue3() {
      return this.red;
   }

   public int getCountValue4() {
      return this.green;
   }

   public int getCountValue5() {
      return this.blue;
   }

   public boolean isFlagValue() {
      return this.flagValue;
   }

   public Block getBlock2() {
      return this.whiteOrangeBlock;
   }

   public Block getBlock3() {
      return this.dyeBlock;
   }
}
