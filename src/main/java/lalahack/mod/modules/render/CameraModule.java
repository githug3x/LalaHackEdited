package lalahack.mod.modules.render;

import com.mojang.blaze3d.opengl.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gl.GlBackend;
import net.minecraft.client.texture.GlTexture;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.opengl.GL11C;
import lalahack.mod.gui.clickgui.ScreenQuadRenderer;
import lalahack.mod.modules.support.Module;
import lalahack.mod.render.shaders.LhShaderProgram;
import lalahack.mod.settings.enums.ui.Category;
import lalahack.util.misc.render.BlurFramebuffer;
import lalahack.util.render.graphics.GlRenderUtil;
import lalahack.util.types.settings.Setting;
public class CameraModule extends Module {
   private static CameraModule cameraModule;
   public final Setting<Boolean> cameraClipSetting = this.addBoolean("CameraClip", true);
   public final Setting<Double> clipDistanceSetting = this.addNumber("ClipDistance", 4.0, 1.0, 20.0, 0.1);
   public final Setting<Boolean> aspectRatioSetting = this.addBoolean("AspectRatio", false);
   public final Setting<Double> ratioSetting = this.addNumber("Ratio", 1.7100000000000002, 0.1, 5.0, 0.01);
   public final Setting<Boolean> fovSetting = this.addBoolean("Fov", true);
   public final Setting<Double> fovValueSetting = this.addNumber("FovValue", 125.0, 30.0, 170.0, 1.0);
   public final Setting<Double> itemFovSetting = this.addNumber("ItemFov", 70.0, 30.0, 170.0, 1.0);
   public final Setting<Boolean> motionCameraSetting = this.addBoolean("MotionCamera", false);
   public final Setting<Boolean> motionNoFirstPersonSetting = this.addBoolean("MotionNoFirstPerson", true);
   public final Setting<Double> motionFPSpeedSetting = this.addNumber("MotionFPSpeed", 0.6, 0.0, 1.0, 0.01);
   public final Setting<Double> motionSpeedSetting = this.addNumber("MotionSpeed", 0.3, 0.0, 1.0, 0.01);
   public final Setting<Boolean> motionBlurSetting = this.addBoolean("MotionBlur", true);
   public final Setting<Double> blurAmountSetting = this.addNumber("BlurAmount", 60.0, 0.0, 99.0, 1.0);
   private double ratio;
   private double eyeY;
   private double eyeZ;
   private double previousX;
   private double previousY;
   private double previousZ;
   private LhShaderProgram shaderProgram;
   private LhShaderProgram blurShaderProgram;
   private BlurFramebuffer blurFramebuffer;
   private boolean flagValue;

   public CameraModule() {
      super("Camera", "Camera clip, FOV, motion camera and motion blur.", Category.RENDER);
      this.cameraClipSetting.setVisibility(this::cameraClipVisible);
      this.clipDistanceSetting.setVisibility(this::clipDistanceVisible);
      this.aspectRatioSetting.setVisibility(this::aspectRatioVisible);
      this.ratioSetting.setVisibility(this::aspectRatioValueVisible);
      this.fovSetting.setVisibility(this::fovVisible);
      this.fovValueSetting.setVisibility(this::fovValueVisible);
      this.itemFovSetting.setVisibility(this::itemFovVisible);
      this.motionCameraSetting.setVisibility(this::motionCameraVisible);
      this.motionNoFirstPersonSetting.setVisibility(this::motionNoFirstPersonVisible);
      this.motionFPSpeedSetting.setVisibility(this::motionFPSpeedVisible);
      this.motionSpeedSetting.setVisibility(this::motionSpeedVisible);
      this.motionBlurSetting.setVisibility(this::motionBlurVisible);
      this.blurAmountSetting.setVisibility(this::blurAmountVisible);
      cameraModule = this;
   }

   public static CameraModule getCameraModule() {
      return cameraModule;
   }

   @Override
   public void onEnable() {
      if (!isNotInGame() && (Boolean)this.motionCameraSetting.getValue()) {
         this.ratio = mc.player.getX();
         this.eyeY = mc.player.getY() + (double)mc.player.getStandingEyeHeight();
         this.eyeZ = mc.player.getZ();
         this.previousX = this.ratio;
         this.previousY = this.eyeY;
         this.previousZ = this.eyeZ;
      }
   }

   @Override
   public void onDisable() {
      this.releaseResources();
   }

   @Override
   public void onTick() {
      if (isNotInGame()) {
         if (this.flagValue) {
            this.releaseResources();
         }
      } else {
         if (this.isMotionCameraEnabled()) {
            this.previousX = this.ratio;
            this.previousY = this.eyeY;
            this.previousZ = this.eyeZ;
            double value = mc.options.getPerspective().isFirstPerson() ? (Double)this.motionFPSpeedSetting.getValue() : (Double)this.motionSpeedSetting.getValue();
            this.ratio = lerpClamped(this.ratio, mc.player.getX(), value);
            this.eyeY = lerpClamped(this.eyeY, mc.player.getY() + (double)mc.player.getStandingEyeHeight(), value);
            this.eyeZ = lerpClamped(this.eyeZ, mc.player.getZ(), value);
         }

         if ((Boolean)this.motionBlurSetting.getValue()) {
            if (!this.flagValue) {
               this.initShaders();
            }
         } else if (this.flagValue) {
            this.releaseResources();
         }
      }
   }

   public void applyMotionBlur() {
      if (this.isMotionBlurEnabled() && this.shaderProgram != null && this.blurShaderProgram != null && this.blurFramebuffer != null) {
         try {
            int index = mc.getWindow().getFramebufferWidth();
            int index2 = mc.getWindow().getFramebufferHeight();
            if (index <= 0 || index2 <= 0) {
               return;
            }

            if (this.blurFramebuffer.width != index || this.blurFramebuffer.height != index2) {
               this.blurFramebuffer.destroy();
            }

            int index3 = this.getMainTextureId();
            int index4 = this.getMainFramebufferId();
            if (index3 <= 0 || index4 <= 0) {
               return;
            }

            float value = (float)Math.min((Double)this.blurAmountSetting.getValue(), 99.0) / 100.0F;
            GlStateManager._glBindFramebuffer(36160, index4);
            GlStateManager._viewport(0, 0, index, index2);
            GlStateManager._disableDepthTest();
            GlStateManager._disableBlend();
            this.shaderProgram._glUseProgram();
            GlRenderUtil.bindTexture(index3, 0);
            this.shaderProgram._glUniform1i("uCurrent", 0);
            GlRenderUtil.bindTexture(this.blurFramebuffer.textureId, 1);
            this.shaderProgram._glUniform1i("uPrevious", 1);
            this.shaderProgram.glUniform1f("uBlendFactor", (double)value);
            ScreenQuadRenderer.drawQuad();
            ScreenQuadRenderer.endQuad();
            ScreenQuadRenderer.beginQuad();
            GlStateManager._glUseProgram(0);
            this.blurFramebuffer.bind();
            this.blurFramebuffer._viewport();
            GlStateManager._disableDepthTest();
            GlStateManager._disableBlend();
            this.blurShaderProgram._glUseProgram();
            GlRenderUtil.bindTexture(index3, 0);
            this.blurShaderProgram._glUniform1i("uTexture", 0);
            ScreenQuadRenderer.drawQuad();
            ScreenQuadRenderer.endQuad();
            ScreenQuadRenderer.beginQuad();
            GlStateManager._glUseProgram(0);
            GlStateManager._glBindFramebuffer(36160, index4);
            GlStateManager._viewport(0, 0, index, index2);
            GlStateManager._enableBlend();
         } catch (Throwable cause) {
            GlStateManager._glUseProgram(0);
         }
      }
   }

   private void initShaders() {
      try {
         this.shaderProgram = new LhShaderProgram("passthrough.vert", "motion_blur.frag");
         this.blurShaderProgram = new LhShaderProgram("passthrough.vert", "passthrough.frag");
         this.blurFramebuffer = new BlurFramebuffer(1.0);
         this.flagValue = true;
      } catch (Throwable cause) {
         this.releaseResources();
      }
   }

   private void releaseResources() {
      if (this.blurFramebuffer != null) {
         this.blurFramebuffer.release();
         this.blurFramebuffer = null;
      }

      this.shaderProgram = null;
      this.blurShaderProgram = null;
      this.flagValue = false;
   }

   private int getMainFramebufferId() {
      if (mc.getFramebuffer().getColorAttachment() instanceof GlTexture glTexture && RenderSystem.getDevice() instanceof GlBackend glBackend) {
         return glTexture.getOrCreateFramebuffer(glBackend.getBufferManager(), null);
      }

      return 0;
   }

   private int getMainTextureId() {
      if (mc.getFramebuffer().getColorAttachment() instanceof GlTexture glTexture) {
         int index = glTexture.getGlId();
         return GL11C.glIsTexture(index) ? index : 0;
      } else {
         return 0;
      }
   }

   private static double lerpClamped(double value, double value2, double value3) {
      return value + (value2 - value) * MathHelper.clamp(value3, 0.0, 1.0);
   }

   public boolean isCameraClipEnabled() {
      return this.isEnabled() && (Boolean)this.cameraClipSetting.getValue();
   }

   public boolean isAspectRatioEnabled() {
      return this.isEnabled() && (Boolean)this.aspectRatioSetting.getValue();
   }

   public boolean isFovEnabled() {
      return this.isEnabled() && (Boolean)this.fovSetting.getValue();
   }

   public boolean isMotionCameraEnabled() {
      return this.isEnabled()
         && (Boolean)this.motionCameraSetting.getValue()
         && (!(Boolean)this.motionNoFirstPersonSetting.getValue() || !mc.options.getPerspective().isFirstPerson());
   }

   public boolean isMotionBlurEnabled() {
      return this.isEnabled() && (Boolean)this.motionBlurSetting.getValue() && this.flagValue;
   }

   public double getSmoothCameraX() {
      return (double)MathHelper.lerp(mc.getRenderTickCounter().getTickProgress(true), (float)this.previousX, (float)this.ratio);
   }

   public double getSmoothCameraY() {
      return (double)MathHelper.lerp(mc.getRenderTickCounter().getTickProgress(true), (float)this.previousY, (float)this.eyeY);
   }

   public double getSmoothCameraZ() {
      return (double)MathHelper.lerp(mc.getRenderTickCounter().getTickProgress(true), (float)this.previousZ, (float)this.eyeZ);
   }

   private boolean blurAmountVisible(Double value) {
      return (Boolean)this.motionBlurSetting.getValue();
   }

   private boolean motionBlurVisible(Boolean value) {
      return this.isEnabled();
   }

   private boolean motionSpeedVisible(Double value) {
      return (Boolean)this.motionCameraSetting.getValue();
   }

   private boolean motionFPSpeedVisible(Double value) {
      return (Boolean)this.motionCameraSetting.getValue();
   }

   private boolean motionNoFirstPersonVisible(Boolean value) {
      return (Boolean)this.motionCameraSetting.getValue();
   }

   private boolean motionCameraVisible(Boolean value) {
      return this.isEnabled();
   }

   private boolean itemFovVisible(Double value) {
      return (Boolean)this.fovSetting.getValue();
   }

   private boolean fovValueVisible(Double value) {
      return (Boolean)this.fovSetting.getValue();
   }

   private boolean fovVisible(Boolean value) {
      return this.isEnabled();
   }

   private boolean aspectRatioValueVisible(Double value) {
      return (Boolean)this.aspectRatioSetting.getValue();
   }

   private boolean aspectRatioVisible(Boolean value) {
      return this.isEnabled();
   }

   private boolean clipDistanceVisible(Double value) {
      return (Boolean)this.cameraClipSetting.getValue();
   }

   private boolean cameraClipVisible(Boolean value) {
      return this.isEnabled();
   }
}
