package lalahack.util.render.effects;

import com.mojang.blaze3d.vertex.VertexFormat.DrawMode;
// $VF: synthetic class
public class DrawModeSwitchMap {
   static final int[] intArray = new int[com.mojang.blaze3d.vertex.VertexFormat.DrawMode.values().length];

   static {
      try {
         intArray[com.mojang.blaze3d.vertex.VertexFormat.DrawMode.LINES.ordinal()] = 1;
      } catch (NoSuchFieldError noSuchFieldError) {
      }

      try {
         intArray[com.mojang.blaze3d.vertex.VertexFormat.DrawMode.QUADS.ordinal()] = 2;
      } catch (NoSuchFieldError caught) {
      }
   }
}
