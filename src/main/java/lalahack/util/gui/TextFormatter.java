package lalahack.util.gui;

import dev.cattyn.catformat.CatFormat;
import dev.cattyn.catformat.fabric.FabricCatFormat;
import net.minecraft.text.MutableText;

public final class TextFormatter {
   private static CatFormat catFormat;

   private TextFormatter() {
      throw new AssertionError("Can't create an instance of utility class");
   }

   public static void initialize() {
      if (catFormat != null) {
         throw new IllegalStateException("Formatter is already initialized");
      } else {
         catFormat = new FabricCatFormat(true);
         registerColorFunctions();
      }
   }

   public static MutableText format(String text, Object[] value) {
      return value != null && value.length != 0 ? (MutableText)catFormat.format(text, value) : (MutableText)catFormat.format(text);
   }

   public static CatFormat getCatFormat() {
      return catFormat;
   }

   private static void registerColorFunctions() {
      catFormat.add("global", TextFormatter::themeColorProvider);
   }

   private static Integer themeColorProvider() {
      return lalahack.LaLaHack.themeColor.getRgb();
   }
}
