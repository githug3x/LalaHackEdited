package lalahack.util.types.records;

import lalahack.util.gui.ModuleListEntry;

public class ArrayListRowEntry {
   private final ModuleListEntry moduleListEntry;
   private final float amount;
   private final float textX;
   private final int countValue;
   private final int rowColor;

   public ArrayListRowEntry(
      ModuleListEntry IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllI11I,
      float IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlllII1,
      float IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlllIIl,
      int IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlll1l1,
      int IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlll11l
   ) {
      this.moduleListEntry = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllI11I;
      this.amount = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlllII1;
      this.textX = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlllIIl;
      this.countValue = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlll1l1;
      this.rowColor = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlll11l;
   }

   public ModuleListEntry getModuleListEntry() {
      return this.moduleListEntry;
   }

   public float getAmount() {
      return this.amount;
   }

   public float getAmount2() {
      return this.textX;
   }

   public int getCountValue() {
      return this.countValue;
   }

   public int getCountValue2() {
      return this.rowColor;
   }
}
