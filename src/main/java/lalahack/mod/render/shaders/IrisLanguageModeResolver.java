package lalahack.mod.render.shaders;

import java.util.Map;
import java.util.Optional;

public final class IrisLanguageModeResolver {
   private static IrisPackReflector irisPackReflector;
   private static Object objectValue;
   private static Object languageMap;
   private static String label;
   private static boolean flagValue;

   private IrisLanguageModeResolver() {
   }

   public static String resolveLanguageMode(Object object) {
      if (flagValue) {
         return null;
      } else {
         try {
            if (irisPackReflector == null) {
               irisPackReflector = new IrisPackReflector();
            }

            Object object2 = ((Optional)irisPackReflector.method.invoke(null)).orElse(null);
            if (object2 != objectValue) {
               objectValue = object2;
               languageMap = null;
               label = null;
               if (object2 != null) {
                  languageMap = irisPackReflector.getLanguageMapMethod.invoke(object2);
                  Object object3 = irisPackReflector.getShaderPackOptionsMethod.invoke(object2);
                  Object object4 = irisPackReflector.getOptionSetMethod.invoke(object3);
                  if (!((Map)irisPackReflector.getStringOptionsMethod.invoke(object4)).containsKey("LALA_LANGUAGE_MODE")) {
                     return null;
                  }

                  Object object5 = irisPackReflector.getOptionValuesMethod.invoke(object3);
                  String text = (String)irisPackReflector.getStringValueOrDefaultMethod.invoke(object5, "LALA_LANGUAGE_MODE");
                  String text2 = text == null ? "0" : text;

                  label = switch (text2) {
                     case "1" -> "zh_cn";
                     case "2" -> "en_us";
                     default -> null;
                  };
               }
            }

            return object == languageMap ? label : null;
         } catch (RuntimeException | ReflectiveOperationException reflectiveOperationException) {
            flagValue = true;
            lalahack.LaLaHack.LOGGER.warn("Could not read Iris LanguageMode; using game language", reflectiveOperationException);
            return null;
         }
      }
   }
}
