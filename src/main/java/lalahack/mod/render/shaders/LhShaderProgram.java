package lalahack.mod.render.shaders;

import com.mojang.blaze3d.opengl.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import java.io.IOException;
import java.nio.FloatBuffer;
import java.nio.charset.StandardCharsets;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.resource.Resource;
import org.joml.Matrix4f;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL20C;
import lalahack.util.render.graphics.GlRenderUtil;
public class LhShaderProgram {
   private static final FloatBuffer constantValue = BufferUtils.createFloatBuffer(16);
   private final int countValue;

   public LhShaderProgram(String text, String text2) {
      int index = GlStateManager.glCreateShader(35633);
      int index2 = GlStateManager.glCreateShader(35632);
      int count = 0;

      try {
         GlStateManager.glShaderSource(index, this.loadShaderSource(text));
         GlRenderUtil.compileShader(index);
         GlStateManager.glShaderSource(index2, this.loadShaderSource(text2));
         GlRenderUtil.compileShader(index2);
         count = GlStateManager.glCreateProgram();
         GlRenderUtil.linkProgram(count, index, index2);
         this.countValue = count;
      } catch (RuntimeException runtimeException) {
         if (count != 0) {
            GL20C.glDeleteProgram(count);
         }

         throw new IllegalStateException("Failed to create shader program: " + text + " + " + text2, runtimeException);
      } finally {
         GlStateManager.glDeleteShader(index);
         GlStateManager.glDeleteShader(index2);
      }
   }

   private String loadShaderSource(String text) {
      try {
         Identifier id = Identifier.of("lalahack", "shaders/strinova/" + text);
         String text2 = new String(
            ((Resource)MinecraftClient.getInstance().getResourceManager().getResource(id).orElseThrow()).getInputStream().readAllBytes(), StandardCharsets.UTF_8
         );
         return normalizeShaderSource(text2);
      } catch (IOException iOException) {
         throw new IllegalStateException("Shader not found: " + text, iOException);
      }
   }

   private static String normalizeShaderSource(String text) {
      if (text != null && !text.isBlank()) {
         String text2 = text.startsWith("\ufeff") ? text.substring(1) : text;
         text2 = text2.replace("\r\n", "\n").replace('\r', '\n');
         if (text2.startsWith("#version")) {
            return text2;
         } else {
            int index = text2.indexOf("#version");
            if (index >= 0) {
               int index2 = text2.indexOf(10, index);
               String text3 = index2 >= 0 ? text2.substring(index, index2).trim() : text2.substring(index).trim();
               String text4 = text2.substring(0, index).trim();
               String text5 = index2 >= 0 ? text2.substring(index2 + 1) : "";
               StringBuilder stringBuilder = new StringBuilder(text3).append('\n');
               if (!text4.isBlank()) {
                  stringBuilder.append(text4).append('\n');
               }

               stringBuilder.append(text5);
               return stringBuilder.toString();
            } else {
               return "#version 120\n" + text2;
            }
         }
      } else {
         return "#version 120\n";
      }
   }

   public void _glUseProgram() {
      GlStateManager._glUseProgram(this.countValue);
   }

   public int getCountValue() {
      return this.countValue;
   }

   public String getDiagnostics(String[] names) {
      StringBuilder stringBuilder = new StringBuilder();
      stringBuilder.append("program=")
         .append(this.countValue)
         .append(",link=")
         .append(GL20C.glGetProgrami(this.countValue, 35714))
         .append(",info='")
         .append(GL20C.glGetProgramInfoLog(this.countValue, 512).replace('\n', ' ').replace('\r', ' '))
         .append('\'');

      for (String text : names) {
         stringBuilder.append(',').append(text).append('=').append(GlRenderUtil._glGetUniformLocation(this.countValue, text));
      }

      return stringBuilder.toString();
   }

   public void _glUniform1i(String text, int index) {
      GlStateManager._glUniform1i(GlRenderUtil._glGetUniformLocation(this.countValue, text), index);
   }

   public void glUniform1f(String text, double value) {
      GL20C.glUniform1f(GlRenderUtil._glGetUniformLocation(this.countValue, text), (float)value);
   }

   public void glUniform2f(String text, double value, double value2) {
      GL20C.glUniform2f(GlRenderUtil._glGetUniformLocation(this.countValue, text), (float)value, (float)value2);
   }

   public void glUniform4f(String text, double value, double value2, double value3, double value4) {
      GL20C.glUniform4f(GlRenderUtil._glGetUniformLocation(this.countValue, text), (float)value, (float)value2, (float)value3, (float)value4);
   }

   public void cacheUniformLocations() {
      int index = GlRenderUtil._glGetUniformLocation(this.countValue, "u_Proj");
      int index2 = GlRenderUtil._glGetUniformLocation(this.countValue, "u_ModelView");
      new Matrix4f().get(constantValue);
      GL20C.glUniformMatrix4fv(index, false, constantValue);
      RenderSystem.getModelViewMatrix().get(constantValue);
      GL20C.glUniformMatrix4fv(index2, false, constantValue);
   }
}
