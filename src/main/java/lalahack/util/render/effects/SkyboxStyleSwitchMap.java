package lalahack.util.render.effects;

// $VF: synthetic class
public class SkyboxStyleSwitchMap {
   public static final int[] intArray = new int[SkyboxStyle.values().length];

   static {
      try {
         intArray[SkyboxStyle.Cine.ordinal()] = 1;
      } catch (NoSuchFieldError noSuchFieldError) {
      }

      try {
         intArray[SkyboxStyle.Aurora.ordinal()] = 2;
      } catch (NoSuchFieldError caught) {
      }

      try {
         intArray[SkyboxStyle.BlackHole.ordinal()] = 3;
      } catch (NoSuchFieldError caught) {
      }

      try {
         intArray[SkyboxStyle.Dusk.ordinal()] = 4;
      } catch (NoSuchFieldError caught) {
      }

      try {
         intArray[SkyboxStyle.Local.ordinal()] = 5;
      } catch (NoSuchFieldError caught) {
      }
   }
}
