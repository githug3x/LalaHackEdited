package lalahack.mod.render.shaders;

import com.mojang.blaze3d.opengl.GlStateManager;
import java.io.IOException;
import java.io.InputStream;
import java.nio.FloatBuffer;
import java.nio.charset.StandardCharsets;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.resource.Resource;
import org.joml.Matrix4f;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL20C;
import lalahack.util.render.graphics.GlStateHelper;
public class SkyShaderProgram implements AutoCloseable {
   private static final Pattern constantValue = Pattern.compile("\\s*#include\\s+\"([a-zA-Z0-9_./-]+)\"\\s*");
   private static final FloatBuffer matrixScratchBuffer = BufferUtils.createFloatBuffer(16);
   public static SkyShaderProgram skyShaderProgram;
   private final int countValue;
   private final Map<String, Integer> mapValue = new HashMap<>();

   public SkyShaderProgram(String text, String text2) {
      int index = compileShader(35633, text);
      int index2 = compileShader(35632, text2);
      int index3 = GlStateManager.glCreateProgram();

      try {
         GlStateManager.glAttachShader(index3, index);
         GlStateManager.glAttachShader(index3, index2);
         GlStateManager.glLinkProgram(index3);
         if (GlStateManager.glGetProgrami(index3, 35714) == 0) {
            throw new IllegalStateException("Failed to link sky shader (" + text + ", " + text2 + "): " + GL20C.glGetProgramInfoLog(index3, 8192));
         }

         this.countValue = index3;
      } catch (RuntimeException runtimeException) {
         GlStateManager.glDeleteProgram(index3);
         throw runtimeException;
      } finally {
         GlStateManager.glDeleteShader(index);
         GlStateManager.glDeleteShader(index2);
      }
   }

   private static int compileShader(int index, String text) {
      int index2 = GlStateManager.glCreateShader(index);

      try {
         GlStateManager.glShaderSource(index2, expandShaderIncludes(text));
         GlStateManager.glCompileShader(index2);
         if (GlStateManager.glGetShaderi(index2, 35713) == 0) {
            throw new IllegalStateException("Failed to compile sky shader (" + text + "): " + GL20C.glGetShaderInfoLog(index2, 8192));
         } else {
            return index2;
         }
      } catch (RuntimeException runtimeException) {
         GlStateManager.glDeleteShader(index2);
         throw runtimeException;
      }
   }

   private static String expandShaderIncludes(String text) {
      StringBuilder stringBuilder = new StringBuilder();
      appendShaderSource(text, new ArrayDeque<>(), stringBuilder);
      return stringBuilder.toString();
   }

   private static void appendShaderSource(String text, Deque<String> queue, StringBuilder stringBuilder) {
      if (!text.startsWith("/") && !text.contains("..") && !text.contains(":")) {
         if (queue.size() < 24 && !queue.contains(text)) {
            queue.push(text);
            Identifier id = Identifier.of("lalahack", "shaders/" + text);

            String text2;
            try (InputStream stream = ((Resource)MinecraftClient.getInstance().getResourceManager().getResource(id).orElseThrow(() -> missingShaderResource(id)))
                  .getInputStream()) {
               text2 = new String(stream.readAllBytes(), StandardCharsets.UTF_8);
            } catch (IOException iOException) {
               throw new IllegalStateException("Could not read sky shader '" + text + "'", iOException);
            }

            if (text2.startsWith("\ufeff")) {
               text2 = text2.substring(1);
            }

            String text3 = text.substring(0, text.lastIndexOf(47) + 1);
            int count = 0;

            for (String text4 : text2.replace("\r\n", "\n").replace('\r', '\n').split("\n", -1)) {
               count++;
               Matcher matcher = constantValue.matcher(text4);
               if (matcher.matches()) {
                  appendExpandedSource(stringBuilder, "#line 1\n");
                  appendShaderSource(text3 + matcher.group(1), queue, stringBuilder);
                  appendExpandedSource(stringBuilder, "#line " + (count + 1) + "\n");
               } else {
                  appendExpandedSource(stringBuilder, text4 + "\n");
               }
            }

            queue.pop();
         } else {
            throw new IllegalStateException("Recursive sky shader include: " + queue + " -> " + text);
         }
      } else {
         throw new IllegalArgumentException("Invalid sky shader path: " + text);
      }
   }

   private static void appendExpandedSource(StringBuilder stringBuilder, String text) {
      if ((long)stringBuilder.length() + (long)text.length() > 4194304L) {
         throw new IllegalStateException("Expanded sky shader source exceeds 4194304 characters");
      } else {
         stringBuilder.append(text);
      }
   }

   public void use() {
      GlStateManager._glUseProgram(this.countValue);
      skyShaderProgram = this;
   }

   public void setUniformBool(String text, boolean flag) {
      this._glUniform1i(text, flag ? 1 : 0);
   }

   public void _glUniform1i(String text, int index) {
      GlStateManager._glUniform1i(this.getUniformLocation(text), index);
   }

   public void glUniform1f(String text, double value) {
      GL20C.glUniform1f(this.getUniformLocation(text), (float)value);
   }

   public void glUniform2f(String text, double value, double value2) {
      GL20C.glUniform2f(this.getUniformLocation(text), (float)value, (float)value2);
   }

   public void glUniform3f(String text, double value, double value2, double value3) {
      GL20C.glUniform3f(this.getUniformLocation(text), (float)value, (float)value2, (float)value3);
   }

   public void glUniform4f(String text, double value, double value2, double value3, double value4) {
      GL20C.glUniform4f(this.getUniformLocation(text), (float)value, (float)value2, (float)value3, (float)value4);
   }

   public void setUniformMatrix4f(String text, Matrix4f matrix) {
      matrix.get(matrixScratchBuffer);
      GL20C.glUniformMatrix4fv(this.getUniformLocation(text), false, matrixScratchBuffer);
   }

   private int getUniformLocation(String text) {
      return this.mapValue.computeIfAbsent(text, this::resolveUniformLocation);
   }

   @Override
   public void close() {
      if (skyShaderProgram == this) {
         GlStateHelper._glUseProgram(0);
         skyShaderProgram = null;
      }

      GlStateManager.glDeleteProgram(this.countValue);
      this.mapValue.clear();
   }

   void releaseProgram() {
      this.close();
   }

   private Integer resolveUniformLocation(String text) {
      return GL20C.glGetUniformLocation(this.countValue, text);
   }

   private static IllegalStateException missingShaderResource(Identifier id) {
      return new IllegalStateException("Missing sky shader resource " + id);
   }
}
