package lalahack.util.entity.combat;

import java.util.Set;
import net.minecraft.entity.decoration.EndCrystalEntity;
public class CrystalPlacementInfo {
   private final boolean flagValue;
   private final EndCrystalEntity endCrystalEntity;
   private final Set setValue;

   public CrystalPlacementInfo(
      boolean IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll1III,
      EndCrystalEntity IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll11ll,
      Set IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllI111
   ) {
      this.flagValue = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll1III;
      this.endCrystalEntity = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll11ll;
      this.setValue = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllI111;
   }

   public boolean isFlagValue() {
      return this.flagValue;
   }

   public EndCrystalEntity getEndCrystalEntity() {
      return this.endCrystalEntity;
   }

   public Set getSetValue() {
      return this.setValue;
   }
}
