package lalahack.util.domain.common.game_state;

import net.minecraft.entity.EquipmentSlot;
public class ArmorSwapTask {
   private final EquipmentSlot equipmentSlot;
   private final int countValue;

   public ArmorSwapTask(
      EquipmentSlot IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllI1ll, int IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIIlI
   ) {
      this.equipmentSlot = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllI1ll;
      this.countValue = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIIlI;
   }

   public EquipmentSlot getEquipmentSlot() {
      return this.equipmentSlot;
   }

   public int getCountValue() {
      return this.countValue;
   }
}
