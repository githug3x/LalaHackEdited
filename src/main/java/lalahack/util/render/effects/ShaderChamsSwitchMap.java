package lalahack.util.render.effects;

// $VF: synthetic class
public class ShaderChamsSwitchMap {
   public static final int[] intArray;
   public static final int[] shaderModeSwitchMap = new int[ShaderMode.values().length];

   static {
      try {
         shaderModeSwitchMap[ShaderMode.COLOR.ordinal()] = 1;
      } catch (NoSuchFieldError noSuchFieldError) {
      }

      try {
         shaderModeSwitchMap[ShaderMode.SMOOTH.ordinal()] = 2;
      } catch (NoSuchFieldError caught) {
      }

      try {
         shaderModeSwitchMap[ShaderMode.GRADIENT.ordinal()] = 3;
      } catch (NoSuchFieldError caught) {
      }

      try {
         shaderModeSwitchMap[ShaderMode.TRUCHET.ordinal()] = 4;
      } catch (NoSuchFieldError caught) {
      }

      try {
         shaderModeSwitchMap[ShaderMode.LINES.ordinal()] = 5;
      } catch (NoSuchFieldError caught) {
      }

      try {
         shaderModeSwitchMap[ShaderMode.FLOWERS.ordinal()] = 6;
      } catch (NoSuchFieldError caught) {
      }

      try {
         shaderModeSwitchMap[ShaderMode.SOUP.ordinal()] = 7;
      } catch (NoSuchFieldError caught) {
      }

      try {
         shaderModeSwitchMap[ShaderMode.FLUID.ordinal()] = 8;
      } catch (NoSuchFieldError caught) {
      }

      try {
         shaderModeSwitchMap[ShaderMode.CIRCLE.ordinal()] = 9;
      } catch (NoSuchFieldError caught) {
      }

      try {
         shaderModeSwitchMap[ShaderMode.NEON.ordinal()] = 10;
      } catch (NoSuchFieldError caught) {
      }

      try {
         shaderModeSwitchMap[ShaderMode.TEXTURE.ordinal()] = 11;
      } catch (NoSuchFieldError caught) {
      }

      intArray = new int[ChamsMode.values().length];

      try {
         intArray[ChamsMode.SOLID.ordinal()] = 1;
      } catch (NoSuchFieldError caught) {
      }

      try {
         intArray[ChamsMode.GLOW.ordinal()] = 2;
      } catch (NoSuchFieldError caught) {
      }

      try {
         intArray[ChamsMode.OVERLAY.ordinal()] = 3;
      } catch (NoSuchFieldError caught) {
      }

      try {
         intArray[ChamsMode.MULTILAYER.ordinal()] = 4;
      } catch (NoSuchFieldError caught) {
      }
   }
}
