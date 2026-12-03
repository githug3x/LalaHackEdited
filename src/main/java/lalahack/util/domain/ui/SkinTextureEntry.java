package lalahack.util.domain.ui;

import net.minecraft.util.Identifier;

public final class SkinTextureEntry {
   private final Identifier identifier;
   private final boolean flagValue;
   private final String label;
   private final long timeValue;
   private volatile boolean registered;

   public SkinTextureEntry(Identifier id, boolean flag, String text, long time) {
      this.identifier = id;
      this.flagValue = flag;
      this.label = text;
      this.timeValue = time;
   }

   public Identifier getIdentifier() {
      return this.identifier;
   }

   public boolean isFlagValue() {
      return this.flagValue;
   }

   public String getLabel() {
      return this.label;
   }

   public boolean isExpired() {
      return System.currentTimeMillis() - this.timeValue > 1800000L;
   }

   public boolean isFlagValue2() {
      return this.registered;
   }

   public void setFlagValue2() {
      this.registered = true;
   }
}
