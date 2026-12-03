package lalahack.util.render.graphics;

import net.minecraft.client.gui.DrawContext;
public class ScissorStack {
   private static int countValue;
   private static int rectTop;
   private static int rectRight;
   private static int rectBottom;
   private static int depth;

   public static void pushScissor(DrawContext context, int index, int index2, int index3, int index4) {
      context.enableScissor(index, index2, index3, index4);
      depth++;
      countValue = index;
      rectTop = index2;
      rectRight = index3;
      rectBottom = index4;
   }

   public static void popScissor(DrawContext context) {
      if (depth > 0) {
         context.disableScissor();
         depth--;
      }
   }

   public static void reapplyScissor(DrawContext context) {
      context.enableScissor(countValue, rectTop, rectRight, rectBottom);
      depth++;
   }

   public static boolean isScissorActive() {
      return depth > 0;
   }
}
