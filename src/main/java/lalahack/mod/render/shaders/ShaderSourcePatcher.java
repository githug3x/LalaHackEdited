package lalahack.mod.render.shaders;

public final class ShaderSourcePatcher {
   private ShaderSourcePatcher() {
   }

   public static String patchFragmentShader(String text) {
      String text2 = "uniform sampler2D MaskOccupancy;\nuniform int MaskTileSize;\nbool hasNearbyMask() {\n    if (MaskTileSize <= 0) return true;\n    ivec2 size = textureSize(DiffuseSampler, 0);\n    ivec2 pixel = ivec2(texCoord * vec2(size));\n    // One extra texel covers interpolation and float rounding at the edge.\n    ivec2 lo = max(pixel - ivec2(quality + 1), ivec2(0)) / MaskTileSize;\n    ivec2 hi = min(pixel + ivec2(quality + 1), size - 1) / MaskTileSize;\n    return texelFetch(MaskOccupancy, lo, 0).r > 0.0\n        || texelFetch(MaskOccupancy, ivec2(hi.x, lo.y), 0).r > 0.0\n        || texelFetch(MaskOccupancy, ivec2(lo.x, hi.y), 0).r > 0.0\n        || texelFetch(MaskOccupancy, hi, 0).r > 0.0;\n}\n";
      String text3 = "void main() {";
      if (!text.contains(text3)) {
         throw new IllegalArgumentException("Missing entity shader entrypoint");
      } else {
         return text.replace(text3, text2 + "\nvoid main() {\n    if (!hasNearbyMask()) discard;");
      }
   }

   public static String patchShaderSource(String text, String text2) {
      if (!"glow.fsh".equals(text) && text2.contains("uniform int quality;")) {
         text2 = text2.replace("uniform int quality;", "uniform int quality;\nuniform int sampleStep;\nuniform float sampleWeight;");
         text2 = text2.replace("for (int x = -quality; x <= quality; x++)", "for (int x = -quality; x <= quality; x += sampleStep)");
         text2 = text2.replace("for (int y = -quality; y <= quality; y++)", "for (int y = -quality; y <= quality; y += sampleStep)");
         text2 = text2.replace("for (int x = -quality; x < quality + 1; x++)", "for (int x = -quality; x < quality + 1; x += sampleStep)");
         text2 = text2.replace("for (int y = -quality; y < quality + 1; y++)", "for (int y = -quality; y < quality + 1; y += sampleStep)");
         StringBuilder stringBuilder = new StringBuilder(text2.length() + 256);

         for (String text4 : text2.split("\\R", -1)) {
            String text3 = text4.trim();
            if (text4.contains("vec2 offset = vec2(x, y);") && !text3.startsWith("//")) {
               stringBuilder.append(text4).append('\n');
               stringBuilder.append("            if (dot(offset, offset) > float(quality * quality)) continue;\n");
            } else {
               if (text4.contains("alphaOutline +=") && !text3.startsWith("//")) {
                  int index = text4.indexOf(59);
                  if (index >= 0) {
                     text4 = text4.substring(0, index) + " * sampleWeight" + text4.substring(index);
                     text4 = text4 + "\n                if (alphaOutline >= 1.0) { x = quality; break; }";
                  }
               }

               stringBuilder.append(text4).append('\n');
            }
         }

         return stringBuilder.toString();
      } else {
         return text2;
      }
   }
}
