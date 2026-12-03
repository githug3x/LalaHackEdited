package lalahack.mod.gui.render;

import com.mojang.blaze3d.systems.RenderSystem;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL32C;
import lalahack.api.runtime.SparseStrideController;
import lalahack.mod.gui.support.FrameBudgetThrottle;
import lalahack.mod.render.geometry.CubeMesh;
import lalahack.mod.render.shaders.GpuTimerQuery;
import lalahack.mod.render.shaders.ShaderTimeAccumulator;
import lalahack.mod.render.shaders.SkyFramebuffer;
import lalahack.mod.render.shaders.SkyShaderProgram;
import lalahack.mod.render.state.GlStateSnapshot2;
import lalahack.util.domain.world.BlackHoleSkyCache;
import lalahack.util.render.cache.SkyMatrixCache;
import lalahack.util.render.graphics.GlStateHelper;

public final class BlackHoleSkyRenderer implements AutoCloseable {
   private final ShaderTimeAccumulator shaderTimeAccumulator = new ShaderTimeAccumulator();
   private final Matrix4f matrix4f = new Matrix4f();
   private final Matrix4f previousViewProjection = new Matrix4f();
   private final Matrix4f depthViewProjection = new Matrix4f();
   private final SkyMatrixCache skyMatrixCache = new SkyMatrixCache();
   private final SparseStrideController sparseStrideController = new SparseStrideController();
   private final FrameBudgetThrottle frameBudgetThrottle = new FrameBudgetThrottle();
   private final SkyFramebuffer[] skyFramebufferArray = new SkyFramebuffer[2];
   private SkyFramebuffer skyFramebuffer;
   private SkyFramebuffer starCacheFramebuffer;
   private SkyFramebuffer composeFramebuffer;
   private BlackHoleSkyCache blackHoleSkyCache;
   private SkyFramebuffer bloomFramebuffer;
   private final SkyFramebuffer[] blurPingPongFramebuffers = new SkyFramebuffer[2];
   private SkyShaderProgram skyShaderProgram;
   private SkyShaderProgram reconstructProgram;
   private SkyShaderProgram bloomVerticalProgram;
   private SkyShaderProgram bloomHorizontalProgram;
   private SkyShaderProgram blurProgram;
   private SkyShaderProgram cacheBloomProgram;
   private SkyShaderProgram cachedProgram;
   private SkyShaderProgram composeProgram;
   private CubeMesh cubeMesh;
   private GpuTimerQuery gpuTimerQuery;
   private int countValue;
   private int framebufferHeight;
   private int historyIndex;
   private boolean flagValue;
   private double ratio;
   private int failureCount;
   private long timeValue;

   public boolean ensureSkyResources(int now, int now2) {
      RenderSystem.assertOnRenderThread();
      if (now > 0 && now2 > 0) {
         long now3 = System.nanoTime();
         if (this.failureCount < 3 && (this.failureCount <= 0 || now3 - this.timeValue >= 0L)) {
            int index = now + 64;
            int index2 = now2 + 64;
            if (this.cubeMesh != null && this.countValue == index && this.framebufferHeight == index2) {
               return true;
            } else {
               try {
                  boolean flag;
                  try (GlStateSnapshot2 glStateSnapshot2 = new GlStateSnapshot2()) {
                     GlStateHelper._disableScissorTest();
                     GlStateHelper._colorMask(true, true, true, true);
                     if (this.skyShaderProgram == null) {
                        this.skyShaderProgram = new SkyShaderProgram("sky/blackhole/fullscreen.vert", "sky/blackhole/sparse.frag");
                     }

                     if (this.reconstructProgram == null) {
                        this.reconstructProgram = new SkyShaderProgram("sky/star.vert", "sky/blackhole/reconstruct.frag");
                     }

                     if (this.bloomVerticalProgram == null) {
                        this.bloomVerticalProgram = new SkyShaderProgram("sky/blackhole/fullscreen.vert", "sky/blackhole/bloom-vertical.frag");
                     }

                     if (this.bloomHorizontalProgram == null) {
                        this.bloomHorizontalProgram = new SkyShaderProgram("sky/blackhole/fullscreen.vert", "sky/blackhole/bloom-horizontal.frag");
                     }

                     if (this.blurProgram == null) {
                        this.blurProgram = new SkyShaderProgram("sky/blackhole/fullscreen.vert", "sky/blackhole/blur.frag");
                     }

                     if (this.cacheBloomProgram == null) {
                        this.cacheBloomProgram = new SkyShaderProgram("sky/star.vert", "sky/blackhole/cache-bloom.frag");
                     }

                     if (this.cachedProgram == null) {
                        this.cachedProgram = new SkyShaderProgram("sky/star.vert", "sky/blackhole/cached.frag");
                     }

                     if (this.composeProgram == null) {
                        this.composeProgram = new SkyShaderProgram("sky/star.vert", "sky/blackhole/compose.frag");
                     }

                     if (this.cubeMesh == null) {
                        this.cubeMesh = CubeMesh.createCubeMesh();
                     }

                     if (this.blackHoleSkyCache == null) {
                        GlStateHelper._disableDepthTest();
                        GlStateHelper._disableBlend();
                        GlStateHelper._disableCull();
                        this.cubeMesh._glBindVertexArray();
                        this.blackHoleSkyCache = new BlackHoleSkyCache();
                     }

                     if (this.gpuTimerQuery == null) {
                        this.gpuTimerQuery = new GpuTimerQuery();
                     }

                     this.ensureSkyFramebuffers(index, index2);
                     flag = true;
                  }

                  return flag;
               } catch (RuntimeException runtimeException) {
                  this.handleRenderFailure(now3, runtimeException);
                  return false;
               }
            }
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public void resetSkyState() {
      this.flagValue = false;
      this.ratio = 0.0;
      this.previousViewProjection.identity();
      this.historyIndex = 0;
      this.sparseStrideController.resetStride();
      this.frameBudgetThrottle.reset();
   }

   public boolean renderBlackHoleSky(int now, int now2, int now3, Matrix4f now4, Matrix4f now5, double now6, double now7, boolean now8) {
      RenderSystem.assertOnRenderThread();
      long now9 = System.nanoTime();
      double value = this.shaderTimeAccumulator.accumulateTime(now9, now6);
      if (!this.ensureSkyResources(now, now2)) {
         return false;
      } else {
         try {
            boolean flag;
            try (GlStateSnapshot2 glStateSnapshot2 = new GlStateSnapshot2()) {
               now7 = Double.isFinite(now7) ? Math.max(0.25, Math.min(8.0, now7)) : 1.25;
               this.gpuTimerQuery.resolveQueryResults(this.sparseStrideController, this.frameBudgetThrottle, now7);
               GlStateHelper._disableScissorTest();
               GlStateHelper._disableBlend();
               GlStateHelper._disableCull();
               GlStateHelper._depthMask(false);
               GlStateHelper._colorMask(true, true, true, true);
               GL32C.glEnable(34895);
               this.matrix4f.set(now4).setTranslation(0.0F, 0.0F, 0.0F);
               this.depthViewProjection.set(now5).mul(this.matrix4f);
               this.cubeMesh._glBindVertexArray();
               boolean flag2 = this.flagValue && this.skyMatrixCache.isViewUnchanged(this.matrix4f, now5, now, now2);
               if (!this.frameBudgetThrottle.shouldRunFrame(now9, now7, !this.flagValue || !flag2)) {
                  this.gpuTimerQuery.beginQuery(0);
                  this.gpuTimerQuery.recordMidTimestamp();
                  this.renderSkyCachePass(now5, now8);
                  this.gpuTimerQuery.recordEndTimestamp();
                  return true;
               }

               int index = this.sparseStrideController.getCountValue();
               int index2 = this.sparseStrideController.getRowIndex();
               int index3 = this.sparseStrideController.getColumnIndex();
               this.skyMatrixCache.updateMatrices(this.matrix4f, now5, now, now2, this.flagValue);
               this.gpuTimerQuery.beginQuery(index);
               this.skyFramebuffer.bindViewport((this.countValue + index - 1) / index, (this.framebufferHeight + index - 1) / index);
               GlStateHelper._disableDepthTest();
               this.skyShaderProgram.use();
               this.skyShaderProgram.glUniform2f("iResolution", (double)this.countValue, (double)this.framebufferHeight);
               this.skyShaderProgram.setUniformMatrix4f("u_InverseViewProjection", this.skyMatrixCache.getMatrix4f5());
               this.skyShaderProgram.setUniformMatrix4f("u_DepthViewProjection", this.depthViewProjection);
               this.skyShaderProgram.glUniform1f("u_Time", value);
               this.skyShaderProgram._glUniform1i("u_Stride", index);
               this.skyShaderProgram.glUniform2f("u_Offset", (double)index2, (double)index3);
               this.skyShaderProgram._glUniform1i("u_Depth", 0);
               this.skyShaderProgram.setUniformBool("u_UseDepth", now8 && now3 > 0);
               GlStateHelper.bindTexture(now8 ? now3 : 0, 0);
               this.skyShaderProgram._glUniform1i("u_LensCube", 1);
               this.blackHoleSkyCache.bindSecondaryTexture(1);
               GL32C.glDrawArrays(4, 0, 3);
               this.gpuTimerQuery.recordMidTimestamp();
               SkyFramebuffer skyFramebuffer5 = this.skyFramebufferArray[this.historyIndex];
               skyFramebuffer5.bindViewport(this.countValue, this.framebufferHeight);
               skyFramebuffer5.clearTargets();
               this.reconstructProgram.use();
               this.applyCachedViewUniforms(this.reconstructProgram);
               this.reconstructProgram._glUniform1i("u_Current", 0);
               this.reconstructProgram._glUniform1i("u_History", 1);
               this.reconstructProgram._glUniform1i("u_CurrentMap", 2);
               this.reconstructProgram._glUniform1i("u_HistoryMap", 3);
               this.reconstructProgram._glUniform1i("u_Stride", index);
               this.reconstructProgram.glUniform2f("u_Offset", (double)index2, (double)index3);
               this.reconstructProgram.glUniform1f("u_DetailRetention", Math.exp(-Math.min(1.0, Math.abs(value - this.ratio)) * 0.75));
               this.reconstructProgram.setUniformBool("u_HistoryValid", this.flagValue);
               this.reconstructProgram.setUniformBool("u_StableGrid", this.flagValue && this.skyMatrixCache.getMatrix4f4().equals(this.previousViewProjection));
               this.reconstructProgram.setUniformMatrix4f("u_PreviousViewProjection", this.previousViewProjection);
               GlStateHelper.bindTexture(this.skyFramebuffer.getCountValue2(), 0);
               GlStateHelper.bindTexture(this.skyFramebufferArray[this.historyIndex ^ 1].getCountValue2(), 1);
               GlStateHelper.bindTexture(this.skyFramebuffer.getCountValue3(), 2);
               GlStateHelper.bindTexture(this.skyFramebufferArray[this.historyIndex ^ 1].getCountValue3(), 3);
               this.cubeMesh.glDrawArrays();
               GlStateHelper._disableDepthTest();
               this.composeFramebuffer.bindViewport(this.countValue, this.framebufferHeight);
               this.composeProgram.use();
               this.applyCachedViewUniforms(this.composeProgram);
               this.composeProgram.glUniform1f("u_StarPixelAngle", 2.0 / (double)(Math.abs(this.skyMatrixCache.getMatrix4f2().m11()) * (float)this.framebufferHeight));
               this.bindSkyTextureUnits(this.composeProgram, skyFramebuffer5, 0);
               this.cubeMesh.glDrawArrays();
               this.bloomFramebuffer.bindViewport((this.countValue + 1) / 2 + 8, this.framebufferHeight);
               this.bloomHorizontalProgram.use();
               this.bloomHorizontalProgram._glUniform1i("iChannel0", 0);
               this.bloomHorizontalProgram.glUniform2f("iResolution", (double)this.countValue, (double)this.framebufferHeight);
               GlStateHelper.bindTexture(this.composeFramebuffer.getCountValue2(), 0);
               GL32C.glDrawArrays(4, 0, 3);
               this.bloomVerticalProgram.use();
               this.bloomVerticalProgram._glUniform1i("u_Horizontal", 1);
               GlStateHelper.bindTexture(this.bloomFramebuffer.getCountValue2(), 1);
               this.renderCompositePass(this.bloomVerticalProgram, this.composeFramebuffer, this.blurPingPongFramebuffers[0]);
               this.blurProgram.use();
               this.blurProgram.glUniform2f("u_Direction", 0.5, 0.0);
               this.renderCompositePass(this.blurProgram, this.blurPingPongFramebuffers[0], this.blurPingPongFramebuffers[1]);
               this.blurProgram.glUniform2f("u_Direction", 0.0, 0.5);
               this.renderCompositePass(this.blurProgram, this.blurPingPongFramebuffers[1], this.blurPingPongFramebuffers[0]);
               this.starCacheFramebuffer.bindViewport(this.countValue, this.framebufferHeight);
               this.cacheBloomProgram.use();
               this.applyCachedViewUniforms(this.cacheBloomProgram);
               this.cacheBloomProgram._glUniform1i("iChannel3", 1);
               GlStateHelper.bindTexture(this.blurPingPongFramebuffers[0].getCountValue2(), 1);
               this.cubeMesh.glDrawArrays();
               this.previousViewProjection.set(this.skyMatrixCache.getMatrix4f4());
               this.ratio = value;
               this.flagValue = true;
               this.historyIndex ^= 1;
               this.sparseStrideController.advanceStride();
               glStateSnapshot2.restore();
               this.renderSkyCachePass(now5, now8);
               this.gpuTimerQuery.recordEndTimestamp();
               this.failureCount = 0;
               flag = true;
            }

            return flag;
         } catch (RuntimeException runtimeException) {
            this.handleRenderFailure(now9, runtimeException);
            return false;
         }
      }
   }

   private void applyViewProjectionUniforms(SkyShaderProgram skyShaderProgram9, Matrix4f matrix) {
      skyShaderProgram9.setUniformMatrix4f("u_SkyView", this.matrix4f);
      skyShaderProgram9.setUniformMatrix4f("u_SkyProjection", matrix);
      skyShaderProgram9.glUniform2f("iResolution", (double)this.countValue, (double)this.framebufferHeight);
   }

   private void applyCachedViewUniforms(SkyShaderProgram skyShaderProgram9) {
      skyShaderProgram9.setUniformMatrix4f("u_SkyView", this.skyMatrixCache.getMatrix4f());
      skyShaderProgram9.setUniformMatrix4f("u_SkyProjection", this.skyMatrixCache.getMatrix4f2());
      skyShaderProgram9.glUniform2f("iResolution", (double)this.countValue, (double)this.framebufferHeight);
   }

   private void renderSkyCachePass(Matrix4f matrix, boolean flag) {
      applyDepthState(flag);
      this.cachedProgram.use();
      this.applyViewProjectionUniforms(this.cachedProgram, matrix);
      this.cachedProgram.setUniformMatrix4f("u_CacheViewProjection", this.previousViewProjection);
      this.cachedProgram._glUniform1i("u_Cache", 0);
      this.cachedProgram.glUniform1f("u_StarPixelAngle", 2.0 / (double)(Math.abs(matrix.m11()) * (float)(this.framebufferHeight - 64)));
      GlStateHelper.bindTexture(this.starCacheFramebuffer.getCountValue2(), 0);
      this.bindSkyTextureUnits(this.cachedProgram, this.skyFramebufferArray[this.historyIndex ^ 1], 1);
      this.cubeMesh.glDrawArrays();
   }

   private void bindSkyTextureUnits(SkyShaderProgram skyShaderProgram9, SkyFramebuffer skyFramebuffer5, int index) {
      skyShaderProgram9._glUniform1i("u_Disk", index);
      skyShaderProgram9._glUniform1i("u_RayMap", index + 1);
      skyShaderProgram9._glUniform1i("u_LensCube", index + 2);
      skyShaderProgram9._glUniform1i("u_StarCube", index + 3);
      skyShaderProgram9.glUniform1f("u_StarFieldHeight", 1080.0);
      GlStateHelper.bindTexture(skyFramebuffer5.getCountValue2(), index);
      GlStateHelper.bindTexture(skyFramebuffer5.getCountValue3(), index + 1);
      this.blackHoleSkyCache.bindSecondaryTexture(index + 2);
      this.blackHoleSkyCache.bindPrimaryTexture(index + 3);
   }

   private void renderCompositePass(SkyShaderProgram skyShaderProgram9, SkyFramebuffer skyFramebuffer5, SkyFramebuffer skyFramebuffer6) {
      skyFramebuffer6.bindViewport(this.countValue, this.framebufferHeight);
      skyShaderProgram9.use();
      skyShaderProgram9._glUniform1i("iChannel0", 0);
      skyShaderProgram9.glUniform2f("iResolution", (double)this.countValue, (double)this.framebufferHeight);
      GlStateHelper.bindTexture(skyFramebuffer5.getCountValue2(), 0);
      GL32C.glDrawArrays(4, 0, 3);
   }

   private static void applyDepthState(boolean flag) {
      if (flag) {
         GlStateHelper._enableDepthTest();
         GlStateHelper._depthFunc(515);
      } else {
         GlStateHelper._disableDepthTest();
      }
   }

   private void ensureSkyFramebuffers(int index, int index2) {
      if (this.countValue != index || this.framebufferHeight != index2) {
         this.closeSkyFramebuffers();
         int index3 = GL32C.glGetInteger(3379);
         if (index <= index3 && index2 <= index3) {
            for (int i = 0; i < this.skyFramebufferArray.length; i++) {
               this.skyFramebufferArray[i] = new SkyFramebuffer(index, index2);
               this.skyFramebufferArray[i].createAuxiliaryTarget(index, index2);
               this.blurPingPongFramebuffers[i] = new SkyFramebuffer(index, index2);
            }

            this.skyFramebuffer = new SkyFramebuffer((index + 2 - 1) / 2, (index2 + 2 - 1) / 2);
            this.skyFramebuffer.createAuxiliaryTarget((index + 2 - 1) / 2, (index2 + 2 - 1) / 2);
            this.starCacheFramebuffer = new SkyFramebuffer(index, index2);
            this.composeFramebuffer = new SkyFramebuffer(index, index2);
            this.bloomFramebuffer = new SkyFramebuffer((index + 1) / 2 + 8, index2, 34836);
            this.countValue = index;
            this.framebufferHeight = index2;
         } else {
            throw new IllegalStateException("Sky dimensions exceed GPU texture limit: " + index + "x" + index2);
         }
      }
   }

   private void closeSkyFramebuffers() {
      for (int i = 0; i < this.skyFramebufferArray.length; i++) {
         if (this.skyFramebufferArray[i] != null) {
            this.skyFramebufferArray[i].close();
         }

         if (this.blurPingPongFramebuffers[i] != null) {
            this.blurPingPongFramebuffers[i].close();
         }

         this.skyFramebufferArray[i] = null;
         this.blurPingPongFramebuffers[i] = null;
      }

      if (this.skyFramebuffer != null) {
         this.skyFramebuffer.close();
      }

      if (this.starCacheFramebuffer != null) {
         this.starCacheFramebuffer.close();
      }

      if (this.composeFramebuffer != null) {
         this.composeFramebuffer.close();
      }

      if (this.bloomFramebuffer != null) {
         this.bloomFramebuffer.close();
      }

      this.skyFramebuffer = this.starCacheFramebuffer = this.composeFramebuffer = null;
      this.bloomFramebuffer = null;
      this.countValue = this.framebufferHeight = this.historyIndex = 0;
      this.resetSkyState();
   }

   private void handleRenderFailure(long time, RuntimeException runtimeException) {
      this.failureCount++;
      this.timeValue = time + 5000000000L;
      this.closeSkyResources();
      lalahack.LaLaHack.LOGGER.error("BlackHole2 sky rendering failed (attempt {}/{}); using the existing sky fallback.", this.failureCount, 3, runtimeException);
   }

   private void closeSkyResources() {
      this.closeSkyFramebuffers();
      if (this.cubeMesh != null) {
         this.cubeMesh.close();
      }

      if (this.skyShaderProgram != null) {
         this.skyShaderProgram.close();
      }

      if (this.reconstructProgram != null) {
         this.reconstructProgram.close();
      }

      if (this.bloomVerticalProgram != null) {
         this.bloomVerticalProgram.close();
      }

      if (this.bloomHorizontalProgram != null) {
         this.bloomHorizontalProgram.close();
      }

      if (this.blurProgram != null) {
         this.blurProgram.close();
      }

      if (this.cacheBloomProgram != null) {
         this.cacheBloomProgram.close();
      }

      if (this.cachedProgram != null) {
         this.cachedProgram.close();
      }

      if (this.composeProgram != null) {
         this.composeProgram.close();
      }

      if (this.blackHoleSkyCache != null) {
         this.blackHoleSkyCache.close();
      }

      if (this.gpuTimerQuery != null) {
         this.gpuTimerQuery.close();
      }

      this.gpuTimerQuery = null;
      this.cubeMesh = null;
      this.skyShaderProgram = this.reconstructProgram = this.bloomVerticalProgram = this.blurProgram = this.cacheBloomProgram = this.cachedProgram = null;
      this.bloomHorizontalProgram = null;
      this.composeProgram = null;
      this.blackHoleSkyCache = null;
   }

   @Override
   public void close() {
      RenderSystem.assertOnRenderThread();
      this.closeSkyResources();
      this.shaderTimeAccumulator.reset();
      this.failureCount = 0;
      this.timeValue = 0L;
   }
}
