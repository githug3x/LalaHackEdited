package lalahack.mod.settings.enums.render;

import java.util.Arrays;
import java.util.List;
import net.minecraft.util.Identifier;
public class HaloPreset {
   public final double ratio;
   public final List<Identifier> listValue;

   public HaloPreset(double value, String[] names) {
      this(value, Arrays.stream(names).map(HaloPreset::haloTextureId).toList());
   }

   public HaloPreset(double IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlllI11, List<Identifier> IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllll1l) {
      this.ratio = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlllI11;
      this.listValue = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllll1l;
   }

   public double getRatio() {
      return this.ratio;
   }

   public List<Identifier> getListValue() {
      return this.listValue;
   }

   private static Identifier haloTextureId(String text) {
      return Identifier.of("lalahack", "textures/halo/" + text);
   }
}
