package lalahack.util.gui;

public enum HudIconStyle {
   BOLT, FLAME, FLARE, EQUALIZER, SPEED, STARS, SHIELD, INFINITY, NONE;
   private static final HudIconStyle[] hudIconStyleArray = getAllValues();

   private static HudIconStyle[] getAllValues() {
      return new HudIconStyle[]{BOLT, FLAME, FLARE, EQUALIZER, SPEED, STARS, SHIELD, INFINITY, NONE};
   }
}
