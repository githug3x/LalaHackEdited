package lalahack.util.entity.player;

import java.util.List;
import java.util.UUID;
public class EntityTrailPath {
   private final UUID uUID;
   private final int countValue;
   private final List listValue;

   public EntityTrailPath(
      UUID IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll11I,
      int IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllllI,
      List IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlllIl
   ) {
      this.uUID = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll11I;
      this.countValue = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllllI;
      this.listValue = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlllIl;
   }

   public UUID getUUID() {
      return this.uUID;
   }

   public int getCountValue() {
      return this.countValue;
   }

   public List getListValue() {
      return this.listValue;
   }
}
