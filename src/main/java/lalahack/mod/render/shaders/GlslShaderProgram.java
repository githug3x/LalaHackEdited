package lalahack.mod.render.shaders;

import com.mojang.blaze3d.opengl.GlStateManager;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.resource.Resource;
import org.lwjgl.opengl.GL20C;

public final class GlslShaderProgram implements AutoCloseable {
   private final int countValue;
   private final Map<String, Integer> mapValue = new HashMap<>();

   public GlslShaderProgram(String text) {
      int index = GlStateManager.glCreateShader(35633);
      int index2 = GlStateManager.glCreateShader(35632);
      int count = 0;

      try {
         GlStateManager.glShaderSource(
            index,
            "#version 150\n\nin vec2 pos;\nout vec2 texCoord;\nout vec2 oneTexel;\nuniform vec2 InSize;\n\nvoid main() {\n    gl_Position = vec4(pos, 0.0, 1.0);\n    texCoord = (pos + 1.0) * 0.5;\n    oneTexel = 1.0 / max(InSize, vec2(1.0));\n}\n"
         );
         compileShaderChecked(index, "full-screen vertex shader");
         GlStateManager.glShaderSource(index2, readShaderSource(text));
         compileShaderChecked(index2, text);
         count = GlStateManager.glCreateProgram();
         GlStateManager.glAttachShader(count, index);
         GlStateManager.glAttachShader(count, index2);
         GL20C.glBindAttribLocation(count, 0, "pos");
         GlStateManager.glLinkProgram(count);
         if (GlStateManager.glGetProgrami(count, 35714) == 0) {
            throw new IllegalStateException(GlStateManager.glGetProgramInfoLog(count, 8192));
         }

         this.countValue = count;
      } catch (RuntimeException runtimeException) {
         if (count != 0) {
            GlStateManager.glDeleteProgram(count);
         }

         throw new IllegalStateException("Failed to create Earthhack shader program " + text, runtimeException);
      } finally {
         GlStateManager.glDeleteShader(index);
         GlStateManager.glDeleteShader(index2);
      }
   }

   public void _glUseProgram() {
      GlStateManager._glUseProgram(this.countValue);
   }

   public int getCountValue() {
      return this.countValue;
   }

   public void setUniform1i(String text, int index) {
      int index2 = this.getUniformLocation(text);
      if (index2 >= 0) {
         GlStateManager._glUniform1i(index2, index);
      }
   }

   public void setUniform1f(String text, float value) {
      int index = this.getUniformLocation(text);
      if (index >= 0) {
         GL20C.glUniform1f(index, value);
      }
   }

   public void setUniform2f(String text, float value, float value2) {
      int index = this.getUniformLocation(text);
      if (index >= 0) {
         GL20C.glUniform2f(index, value, value2);
      }
   }

   public void setUniform3f(String text, float value, float value2, float value3) {
      int index = this.getUniformLocation(text);
      if (index >= 0) {
         GL20C.glUniform3f(index, value, value2, value3);
      }
   }

   public void setUniform4f(String text, float value, float value2, float value3, float value4) {
      int index = this.getUniformLocation(text);
      if (index >= 0) {
         GL20C.glUniform4f(index, value, value2, value3, value4);
      }
   }

   @Override
   public void close() {
      GlStateManager.glDeleteProgram(this.countValue);
      this.mapValue.clear();
   }

   private int getUniformLocation(String text) {
      return this.mapValue.computeIfAbsent(text, this::resolveUniform);
   }

   private static void compileShaderChecked(int index, String text) {
      GlStateManager.glCompileShader(index);
      if (GlStateManager.glGetShaderi(index, 35713) == 0) {
         throw new IllegalStateException(text + ": " + GlStateManager.glGetShaderInfoLog(index, 8192));
      }
   }

   private static String readShaderSource(String text) {
      Identifier id = Identifier.of("lalahack", "shaders/earthhack/" + text);

      try {
         String text2;
         try (InputStream stream = ((Resource)MinecraftClient.getInstance().getResourceManager().getResource(id).orElseThrow(() -> missingResource(id)))
               .getInputStream()) {
            String text3 = new String(stream.readAllBytes(), StandardCharsets.UTF_8);
            text3 = text3.startsWith("\ufeff") ? text3.substring(1) : text3;
            text3 = ShaderSourcePatcher.patchShaderSource(text, text3);
            text2 = !"glow.fsh".equals(text) && text3.contains("uniform int quality;") ? ShaderSourcePatcher.patchFragmentShader(text3) : text3;
         }

         return text2;
      } catch (IOException iOException) {
         throw new IllegalStateException("Unable to read shader resource " + id, iOException);
      }
   }

   private static IllegalStateException missingResource(Identifier id) {
      return new IllegalStateException("Missing shader resource " + id);
   }

   private Integer resolveUniform(String text) {
      return GlStateManager._glGetUniformLocation(this.countValue, text);
   }
}
