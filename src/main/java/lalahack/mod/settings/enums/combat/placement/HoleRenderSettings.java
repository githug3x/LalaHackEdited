package lalahack.mod.settings.enums.combat.placement;

import java.awt.Color;
public class HoleRenderSettings {
   public final boolean flagValue;
   public final Color color;
   public final Color lineColor;
   public final Color glowColor;
   public final boolean glowEnabled;
   public final float amount;
   public final float width;

   public HoleRenderSettings(
      boolean IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllll1I,
      Color IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlll1lI,
      Color IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllll11,
      Color IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlll1Il,
      boolean IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlll1ll,
      float IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll1llI,
      float IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllI1111
   ) {
      this.flagValue = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllll1I;
      this.color = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlll1lI;
      this.lineColor = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllll11;
      this.glowColor = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlll1Il;
      this.glowEnabled = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlll1ll;
      this.amount = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll1llI;
      this.width = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllI1111;
   }

   public boolean isFlagValue() {
      return this.flagValue;
   }

   public Color getColor() {
      return this.color;
   }

   public Color getColor2() {
      return this.lineColor;
   }

   public Color getColor3() {
      return this.glowColor;
   }

   public boolean isFlagValue2() {
      return this.glowEnabled;
   }

   public float getAmount() {
      return this.amount;
   }

   public float getAmount2() {
      return this.width;
   }
}
