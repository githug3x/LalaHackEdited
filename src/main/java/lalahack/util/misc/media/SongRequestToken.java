package lalahack.util.misc.media;

import java.lang.runtime.ObjectMethods;
public class SongRequestToken {
   public final String label;
   public final boolean flagValue;
   public final long timeValue;
   public final long expiresAt;

   public SongRequestToken(
      String IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllllIll,
      boolean IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlll111I,
      long IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll1l1II,
      long IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll1l1I1
   ) {
      this.label = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllllIll;
      this.flagValue = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlll111I;
      this.timeValue = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll1l1II;
      this.expiresAt = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll1l1I1;
   }

   public final String toString() {
      return "SongRequestToken[" + "label=" + this.label + ", " + "flagValue=" + this.flagValue + ", " + "timeValue=" + this.timeValue + ", " + "timeValue2=" + this.expiresAt + "]";
   }

   public final int hash() {
      return java.util.Objects.hash(this.label, this.flagValue, this.timeValue, this.expiresAt);
   }

   public final boolean equals(Object object) {
      if (this == object) {
         return true;
      } else if (!(object instanceof SongRequestToken)) {
         return false;
      } else {
         SongRequestToken o = (SongRequestToken)object;
         return java.util.Objects.equals(this.label, o.label)
            && this.flagValue == o.flagValue
            && this.timeValue == o.timeValue
            && this.expiresAt == o.expiresAt;
      }
   }

   public String getLabel() {
      return this.label;
   }

   public boolean isFlagValue() {
      return this.flagValue;
   }

   public long getTimeValue() {
      return this.timeValue;
   }

   public long getTimeValue2() {
      return this.expiresAt;
   }
}
