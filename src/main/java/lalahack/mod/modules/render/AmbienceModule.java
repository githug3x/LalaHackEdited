package lalahack.mod.modules.render;

import com.mojang.blaze3d.vertex.VertexFormat.DrawMode;
import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.minecraft.util.math.Vec3d;
import net.minecraft.network.packet.s2c.play.WorldTimeUpdateS2CPacket;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.client.util.math.MatrixStack;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import lalahack.api.events.render.Render3DEvent;
import lalahack.core.render.RenderLayerRegistry;
import lalahack.mod.gui.render.AmbienceRenderer;
import lalahack.mod.modules.support.Module;
import lalahack.mod.render.particles.AmbienceParticle;
import lalahack.mod.render.particles.TrailAmbienceParticle;
import lalahack.mod.settings.enums.combat.rotation.direction_policy.RotationSource;
import lalahack.mod.settings.enums.player.ItemAction;
import lalahack.mod.settings.enums.ui.Category;
import lalahack.util.render.effects.EspRenderStyle;
import lalahack.util.render.effects.HaloStyle;
import lalahack.util.render.effects.ParticleStyle;
import lalahack.util.render.effects.SkyboxStyle;
import lalahack.util.types.settings.Setting;
public class AmbienceModule extends Module {
   public static AmbienceModule INSTANCE;
   public final Setting<Boolean> customTimeSetting = this.addBoolean("CustomTime", true);
   public final Setting<Integer> timeSetting = this.addNumber("Time", 18058, 0, 24000, 1);
   public final Setting<Boolean> fogSetting = this.addBoolean("Fog", false);
   public final Setting<Boolean> fogTerrainSetting = this.addBoolean("FogTerrain", false);
   public final Setting<Float> terrainStartSetting = this.addNumber("TerrainStart", 1.0F, 0.0F, 100.0F, 1.0F);
   public final Setting<Float> terrainEndSetting = this.addNumber("TerrainEnd", 1.45F, 0.0F, 100.0F, 1.0F);
   public final Setting<Boolean> fogSkySetting = this.addBoolean("FogSky", false);
   public final Setting<Float> skyStartSetting = this.addNumber("SkyStart", 1.0F, 0.0F, 100.0F, 1.0F);
   public final Setting<Float> skyEndSetting = this.addNumber("SkyEnd", 1.45F, 0.0F, 100.0F, 1.0F);
   public final Setting<Color> fogColorSetting = this.addColor("FogColor", Color.WHITE);
   public final Setting<Boolean> skySetting = this.addBoolean("Sky", true);
   public final Setting<EspRenderStyle> skyModeSetting = this.addEnum("SkyMode", EspRenderStyle.TEXTURE);
   public final Setting<SkyboxStyle> newSkyStyleSetting = this.addEnum("NewSkyStyle", SkyboxStyle.Cine);
   public final Setting<Float> newSkySpeedSetting = this.addNumber("NewSkySpeed", 4.0F, 0.0F, 20.0F, 0.1F);
   public final Setting<Color> newSkyColorSetting = this.addColor("NewSkyColor", new Color(255, 255, 255, 200));
   public final Setting<Color> newSkyBackgroundSetting = this.addColor("NewSkyBackground", new Color(16, 24, 48, 255));
   public final Setting<RotationSource> localSkyModeSetting = this.addEnum("LocalSkyMode", RotationSource.MouseFollow);
   public final Setting<Float> nebulaBrightnessSetting = this.addNumber("NebulaBrightness", 1.0F, 0.25F, 2.0F, 0.05F);
   public final Setting<Float> nebulaRotationSetting = this.addNumber("NebulaRotation", 0.0F, 0.0F, 360.0F, 1.0F);
   public final Setting<HaloStyle> shaderStyleSetting = this.addEnum("ShaderStyle", HaloStyle.BLACKHOLE);
   public final Setting<Float> shaderSpeedSetting = this.addNumber("ShaderSpeed", 5.0F, 0.0F, 5.0F, 0.1F);
   public final Setting<Float> blackHole2BudgetSetting = this.addNumber("BlackHole2Budget", 2.1000001F, 0.25F, 8.0F, 0.05F);
   public final Setting<Color> skyColorSetting = this.addColor("SkyColor", Color.BLACK);
   public final Setting<Boolean> bloomSetting = this.addBoolean("Bloom", true);
   public final Setting<Float> blurSetting = this.addNumber("Blur", 510.0F, 1.0F, 1000.0F, 1.0F);
   public final Setting<Float> bloomIntensitySetting = this.addNumber("BloomIntensity", 0.14999999F, 0.0F, 1.0F, 0.01F);
   public final Setting<Boolean> lightningSetting = this.addBoolean("Lightning", false);
   public final Setting<Color> lightningColorSetting = this.addColor("LightningColor", Color.WHITE);
   public final Setting<Boolean> particlesSetting = this.addBoolean("Particles", false);
   public final Setting<Boolean> firefliesSetting = this.addBoolean("Fireflies", true);
   public final Setting<Color> fFColor = this.addColor("FF-Color", Color.WHITE);
   public final Setting<Integer> fFCount = this.addNumber("FF-Count", 91, 10, 200, 1);
   public final Setting<Float> fFSize = this.addNumber("FF-Size", 10.25F, 0.1F, 15.0F, 0.05F);
   public final Setting<Boolean> fFTrails = this.addBoolean("FF-Trails", true);
   public final Setting<Integer> trailLen;
   public final Setting<ParticleStyle> mode;
   public final Setting<Integer> count;
   public final Setting<Float> size;
   public final Setting<Color> color;
   public final Setting<ItemAction> physics;
   public final Setting<Boolean> performance;
   public final Setting<Float> cullDist;
   private long timeValue;
   private static final Random constantValue = new Random();
   private static final Identifier identifier = Identifier.of("lalahack", "textures/particles/star.png");
   private static final Identifier heartTexture = Identifier.of("lalahack", "textures/particles/heart.png");
   private static final Identifier dollarTexture = Identifier.of("lalahack", "textures/particles/dollar.png");
   private static final Identifier snowflakeTexture = Identifier.of("lalahack", "textures/particles/snowflake.png");
   private static final Identifier fireflyTexture = Identifier.of("lalahack", "textures/particles/firefly.png");
   private final List<AmbienceParticle> listValue;
   private final List<AmbienceParticle> modeParticles;
   private static final long e = 2000L;

   public AmbienceModule() {
      super("Ambience", "Custom time, weather, fog and sky colors.", Category.RENDER);
      this.trailLen = this.addNumber("TrailLen", 10, 3, 20, 1);
      this.mode = this.addEnum("Mode", ParticleStyle.SNOWFLAKE);
      this.count = this.addNumber("Count", 43, 20, 400, 1);
      this.size = this.addNumber("Size", 15.0F, 0.1F, 15.0F, 0.05F);
      this.color = this.addColor("Color", Color.WHITE);
      this.physics = this.addEnum("Physics", ItemAction.DROP);
      this.performance = this.addBoolean("Performance", true);
      this.cullDist = this.addNumber("CullDist", 34.0F, 10.0F, 100.0F, 1.0F);
      this.listValue = new ArrayList<>();
      this.modeParticles = new ArrayList<>();
      INSTANCE = this;
      this.fogTerrainSetting.setVisibility(this::fogTerrainVisible);
      this.terrainStartSetting.setVisibility(this::terrainStartVisible);
      this.terrainEndSetting.setVisibility(this::terrainEndVisible);
      this.fogSkySetting.setVisibility(this::fogSkyVisible);
      this.skyStartSetting.setVisibility(this::skyStartVisible);
      this.skyEndSetting.setVisibility(this::skyEndVisible);
      this.fogColorSetting.setVisibility(this::fogColorVisible);
      this.skyModeSetting.setVisibility(this::skyModeVisible);
      this.newSkyStyleSetting.setVisibility(this::newSkyStyleVisible);
      this.newSkySpeedSetting.setVisibility(this::newSkySpeedVisible);
      this.newSkyColorSetting.setVisibility(this::newSkyColorVisible);
      this.newSkyBackgroundSetting.setVisibility(this::newSkyBackgroundVisible);
      this.localSkyModeSetting.setVisibility(this::localSkyModeVisible);
      this.nebulaBrightnessSetting.setVisibility(this::nebulaBrightnessVisible);
      this.nebulaRotationSetting.setVisibility(this::nebulaRotationVisible);
      this.shaderStyleSetting.setVisibility(this::shaderStyleVisible);
      this.shaderSpeedSetting.setVisibility(this::shaderSpeedVisible);
      this.blackHole2BudgetSetting.setVisibility(this::blackHole2BudgetVisible);
      this.skyColorSetting.setVisibility(this::skyColorVisible);
      this.blurSetting.setVisibility(this::bloomBlurVisible);
      this.bloomIntensitySetting.setVisibility(this::bloomIntensityVisible);
      this.lightningColorSetting.setVisibility(this::lightningColorVisible);
      this.firefliesSetting.setParent(this.particlesSetting);
      this.fFColor.setParent(this.firefliesSetting);
      this.fFCount.setParent(this.firefliesSetting);
      this.fFSize.setParent(this.firefliesSetting);
      this.fFTrails.setParent(this.firefliesSetting);
      this.trailLen.setParent(this.fFTrails);
      this.mode.setParent(this.particlesSetting);
      this.count.setParent(this.particlesSetting);
      this.size.setParent(this.particlesSetting);
      this.color.setParent(this.particlesSetting);
      this.physics.setParent(this.particlesSetting);
      this.performance.setParent(this.particlesSetting);
      this.cullDist.setParent(this.particlesSetting);
      this.fFCount.setVisibility(this::fireflyCountVisible);
      this.fFColor.setVisibility(this::fireflyColorVisible);
      this.fFSize.setVisibility(this::fireflySizeVisible);
      this.fFTrails.setVisibility(this::fireflyTrailsVisible);
      this.trailLen.setVisibility(this::fireflyTrailLengthVisible);
      this.count.setVisibility(this::particleCountVisible);
      this.size.setVisibility(this::particleSizeVisible);
      this.color.setVisibility(this::particleColorVisible);
      this.mode.setVisibility(this::particleModeVisible);
      this.physics.setVisibility(this::particlePhysicsVisible);
      this.performance.setVisibility(this::particlePerformanceVisible);
      this.cullDist.setVisibility(this::particleCullDistVisible);
   }

   @Override
   public void onEnable() {
      if (!isNotInGame()) {
         this.timeValue = mc.world.getTimeOfDay();
         this.listValue.clear();
         this.modeParticles.clear();
         this.applyCustomTime();
      }
   }

   @Override
   public void onDisable() {
      AmbienceRenderer.closeAllRenderers();
      if (!isNotInGame()) {
         mc.world.getLevelProperties().setTimeOfDay(this.timeValue);
         mc.worldRenderer.reload();
         this.listValue.clear();
         this.modeParticles.clear();
      }
   }

   @Override
   public void onTick() {
      if (!isNotInGame()) {
         this.applyCustomTime();
         this.tickParticles();
      }
   }

   @Override
   public void onRender3D(Render3DEvent event) {
      if (!isNotInGame()) {
         this.renderParticles(event);
      }
   }

   public void onWorldTimeUpdate(WorldTimeUpdateS2CPacket worldTimeUpdateS2CPacket) {
      if ((Boolean)this.customTimeSetting.getValue()) {
         this.timeValue = worldTimeUpdateS2CPacket.timeOfDay();
      }
   }

   public boolean isCustomTimeEnabled() {
      return this.isEnabled() && (Boolean)this.customTimeSetting.getValue();
   }

   private void applyCustomTime() {
      if ((Boolean)this.customTimeSetting.getValue()) {
         mc.world.getLevelProperties().setTimeOfDay((long)((Integer)this.timeSetting.getValue()).intValue());
      }
   }

   private void tickParticles() {
      if (!(Boolean)this.particlesSetting.getValue()) {
         this.listValue.clear();
         this.modeParticles.clear();
      } else {
         this.listValue.removeIf(AmbienceParticle::tickParticle);
         this.modeParticles.removeIf(AmbienceParticle::tickParticle);
         if ((Boolean)this.firefliesSetting.getValue()) {
            while (this.listValue.size() < this.fFCount.getValue()) {
               this.listValue
                  .add(
                     new TrailAmbienceParticle(
                        this,
                        (float)(mc.player.getX() + (double)randomFloat(-30.0F, 30.0F)),
                        (float)(mc.player.getY() + (double)randomFloat(2.0F, 18.0F)),
                        (float)(mc.player.getZ() + (double)randomFloat(-30.0F, 30.0F)),
                        randomFloat(-0.25F, 0.25F),
                        randomFloat(-0.15F, 0.15F),
                        randomFloat(-0.25F, 0.25F)
                     )
                  );
            }
         } else {
            this.listValue.clear();
         }

         if (this.mode.getValue() != ParticleStyle.OFF) {
            boolean flag = this.physics.getValue() == ItemAction.DROP;

            while (this.modeParticles.size() < this.count.getValue()) {
               this.modeParticles
                  .add(
                     new AmbienceParticle(
                        this,
                        (float)(mc.player.getX() + (double)randomFloat(-40.0F, 40.0F)),
                        (float)(mc.player.getY() + (double)randomFloat(2.0F, 40.0F)),
                        (float)(mc.player.getZ() + (double)randomFloat(-40.0F, 40.0F)),
                        flag ? 0.0F : randomFloat(-0.4F, 0.4F),
                        flag ? randomFloat(-0.2F, -0.05F) : randomFloat(-0.1F, 0.1F),
                        flag ? 0.0F : randomFloat(-0.4F, 0.4F)
                     )
                  );
            }
         }
      }
   }

   private void renderParticles(Render3DEvent event) {
      if ((Boolean)this.particlesSetting.getValue() && (!this.listValue.isEmpty() || !this.modeParticles.isEmpty())) {
         Vec3d vec = mc.getEntityRenderDispatcher().camera.getCameraPos();
         if ((Boolean)this.firefliesSetting.getValue() && !this.listValue.isEmpty()) {
            this.renderParticleBatch(event, fireflyTexture, this.listValue, (Float)this.fFSize.getValue(), (Color)this.fFColor.getValue(), vec, true);
         }

         if (this.mode.getValue() != ParticleStyle.OFF && !this.modeParticles.isEmpty()) {
            this.renderParticleBatch(event, this.getParticleTexture(), this.modeParticles, (Float)this.size.getValue(), (Color)this.color.getValue(), vec, false);
         }
      }
   }

   private void renderParticleBatch(Render3DEvent event, Identifier id, List<AmbienceParticle> list, float value, Color color2, Vec3d vec, boolean flag) {
      BufferBuilder buffer = Tessellator.getInstance().begin(com.mojang.blaze3d.vertex.VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);
      byte value2 = 0;
      float value3 = event.getAmount();

      for (AmbienceParticle ambienceParticle : list) {
         if (ambienceParticle.isWithinRenderDistance(vec, (Float)this.cullDist.getValue())) {
            this.writeParticleQuad(buffer, event.getMatrices(), value3, ambienceParticle, value, color2, vec);
            value2 += 4;
            if (flag && (Boolean)this.fFTrails.getValue() && ambienceParticle instanceof TrailAmbienceParticle trailAmbienceParticle) {
               trailAmbienceParticle.renderTrailQuads(buffer, event.getMatrices(), value3, value * 0.6F, color2, vec);
            }
         }
      }

      if (value2 > 0) {
         RenderLayerRegistry.getParticleRenderLayer(id).draw(buffer.end());
      }
   }

   private void writeParticleQuad(BufferBuilder buffer, MatrixStack matrices, float value, AmbienceParticle ambienceParticle, float value2, Color color2, Vec3d vec) {
      Vec3d vec2 = ambienceParticle.createVec3d(value);
      float now = (float)(System.currentTimeMillis() % e) / 2000.0F;
      float value3 = 0.9F + 0.2F * MathHelper.sin((double)(now * 6.2831855F));
      float value4 = value2 * value3 * 0.1F;
      int index = (int)(200.0F * Math.max(0.0F, Math.min(1.0F, (float)ambienceParticle.countValue / (float)ambienceParticle.initialLifetime)));
      Matrix4f matrix = matrices.peek().getPositionMatrix();
      float value5 = (ambienceParticle.currentX * 73.0F + ambienceParticle.currentZ * 137.0F) % 360.0F;
      Vector3f vec3 = this.rotateBillboardOffset(1.0F, 0.0F, value5);
      Vector3f vec4 = this.rotateBillboardOffset(0.0F, 1.0F, value5);
      emitParticleVertex(buffer, matrix, vec2, vec3, vec4, -value4, value4, 0.0F, 1.0F, index, color2, vec);
      emitParticleVertex(buffer, matrix, vec2, vec3, vec4, value4, value4, 1.0F, 1.0F, index, color2, vec);
      emitParticleVertex(buffer, matrix, vec2, vec3, vec4, value4, -value4, 1.0F, 0.0F, index, color2, vec);
      emitParticleVertex(buffer, matrix, vec2, vec3, vec4, -value4, -value4, 0.0F, 0.0F, index, color2, vec);
   }

   public static void emitParticleVertex(
      BufferBuilder buffer,
      Matrix4f matrix,
      Vec3d vec,
      Vector3f vec2,
      Vector3f vec3,
      float value,
      float value2,
      float value3,
      float value4,
      int index,
      Color color2,
      Vec3d vec4
   ) {
      float value5 = (float)(vec.x - vec4.x) + vec2.x() * value + vec3.x() * value2;
      float value6 = (float)(vec.y - vec4.y) + vec2.y() * value + vec3.y() * value2;
      float value7 = (float)(vec.z - vec4.z) + vec2.z() * value + vec3.z() * value2;
      int index2 = Math.round((float)index * ((float)color2.getAlpha() / 255.0F));
      buffer.vertex(matrix, value5, value6, value7).texture(value3, value4).color(color2.getRed(), color2.getGreen(), color2.getBlue(), index2);
   }

   public Vector3f rotateBillboardOffset(float value, float value2, float value3) {
      Vector3f vec = new Vector3f(value, value2, 0.0F).rotateZ((float)Math.toRadians((double)value3));
      return vec.rotate(new Quaternionf(mc.gameRenderer.getCamera().getRotation()));
   }

   private Identifier getParticleTexture() {
      return switch (this.mode.getValue().ordinal()) {
         case 2 -> identifier;
         case 3 -> heartTexture;
         case 4 -> dollarTexture;
         case 5 -> fireflyTexture;
         default -> snowflakeTexture;
      };
   }

   private static float randomFloat(float value, float value2) {
      return value + constantValue.nextFloat() * (value2 - value);
   }

   public static int randomRange(int index, int index2) {
      return index + constantValue.nextInt(Math.max(1, index2 - index + 1));
   }

   public boolean isEnabled() {
      return super.isEnabled();
   }

   public int toArgb(Color color2) {
      return color2.getRGB();
   }

   public boolean isSkyActive() {
      return (Boolean)this.skySetting.getValue() && this.skyModeSetting.getValue() == EspRenderStyle.New;
   }

   private boolean particleCullDistVisible(Float value) {
      return (Boolean)this.particlesSetting.getValue() && this.particlesSetting.isAvailable() && (Boolean)this.performance.getValue();
   }

   private boolean particlePerformanceVisible(Boolean value) {
      return (Boolean)this.particlesSetting.getValue() && this.particlesSetting.isAvailable();
   }

   private boolean particlePhysicsVisible(ItemAction itemAction) {
      return (Boolean)this.particlesSetting.getValue() && this.particlesSetting.isAvailable();
   }

   private boolean particleModeVisible(ParticleStyle particleStyle) {
      return (Boolean)this.particlesSetting.getValue() && this.particlesSetting.isAvailable();
   }

   private boolean particleColorVisible(Color color2) {
      return (Boolean)this.particlesSetting.getValue() && this.particlesSetting.isAvailable();
   }

   private boolean particleSizeVisible(Float value) {
      return (Boolean)this.particlesSetting.getValue() && this.particlesSetting.isAvailable();
   }

   private boolean particleCountVisible(Integer integer) {
      return (Boolean)this.particlesSetting.getValue() && this.particlesSetting.isAvailable();
   }

   private boolean fireflyTrailLengthVisible(Integer integer) {
      return (Boolean)this.particlesSetting.getValue()
         && (Boolean)this.firefliesSetting.getValue()
         && this.firefliesSetting.isAvailable()
         && (Boolean)this.fFTrails.getValue();
   }

   private boolean fireflyTrailsVisible(Boolean value) {
      return (Boolean)this.particlesSetting.getValue() && (Boolean)this.firefliesSetting.getValue() && this.firefliesSetting.isAvailable();
   }

   private boolean fireflySizeVisible(Float value) {
      return (Boolean)this.particlesSetting.getValue() && (Boolean)this.firefliesSetting.getValue() && this.firefliesSetting.isAvailable();
   }

   private boolean fireflyColorVisible(Color color2) {
      return (Boolean)this.particlesSetting.getValue() && (Boolean)this.firefliesSetting.getValue() && this.firefliesSetting.isAvailable();
   }

   private boolean fireflyCountVisible(Integer integer) {
      return (Boolean)this.particlesSetting.getValue() && (Boolean)this.firefliesSetting.getValue() && this.firefliesSetting.isAvailable();
   }

   private boolean lightningColorVisible(Color color2) {
      return (Boolean)this.lightningSetting.getValue();
   }

   private boolean bloomIntensityVisible(Float value) {
      return (Boolean)this.bloomSetting.getValue();
   }

   private boolean bloomBlurVisible(Float value) {
      return (Boolean)this.bloomSetting.getValue();
   }

   private boolean skyColorVisible(Color color2) {
      return (Boolean)this.skySetting.getValue() && this.skyModeSetting.getValue() != EspRenderStyle.New;
   }

   private boolean blackHole2BudgetVisible(Float value) {
      return (Boolean)this.skySetting.getValue()
         && this.skyModeSetting.getValue() == EspRenderStyle.SHADER
         && this.shaderStyleSetting.getValue() == HaloStyle.BLACKHOLE2;
   }

   private boolean shaderSpeedVisible(Float value) {
      return (Boolean)this.skySetting.getValue() && this.skyModeSetting.getValue() == EspRenderStyle.SHADER;
   }

   private boolean shaderStyleVisible(HaloStyle haloStyle) {
      return (Boolean)this.skySetting.getValue() && this.skyModeSetting.getValue() == EspRenderStyle.SHADER;
   }

   private boolean nebulaRotationVisible(Float value) {
      return this.isSkyActive() && this.newSkyStyleSetting.getValue() == SkyboxStyle.Nebula;
   }

   private boolean nebulaBrightnessVisible(Float value) {
      return this.isSkyActive() && this.newSkyStyleSetting.getValue() == SkyboxStyle.Nebula;
   }

   private boolean localSkyModeVisible(RotationSource rotationSource) {
      return this.isSkyActive() && this.newSkyStyleSetting.getValue() == SkyboxStyle.Local;
   }

   private boolean newSkyBackgroundVisible(Color color2) {
      return this.isSkyActive() && this.newSkyStyleSetting.getValue() == SkyboxStyle.Local;
   }

   private boolean newSkyColorVisible(Color color2) {
      return this.isSkyActive() && this.newSkyStyleSetting.getValue() != SkyboxStyle.Nebula;
   }

   private boolean newSkySpeedVisible(Float value) {
      return this.isSkyActive() && this.newSkyStyleSetting.getValue() != SkyboxStyle.Nebula;
   }

   private boolean newSkyStyleVisible(SkyboxStyle skyboxStyle) {
      return this.isSkyActive();
   }

   private boolean skyModeVisible(EspRenderStyle espRenderStyle) {
      return (Boolean)this.skySetting.getValue();
   }

   private boolean fogColorVisible(Color color2) {
      return (Boolean)this.fogSetting.getValue();
   }

   private boolean skyEndVisible(Float value) {
      return (Boolean)this.fogSetting.getValue() && (Boolean)this.fogSkySetting.getValue();
   }

   private boolean skyStartVisible(Float value) {
      return (Boolean)this.fogSetting.getValue() && (Boolean)this.fogSkySetting.getValue();
   }

   private boolean fogSkyVisible(Boolean value) {
      return (Boolean)this.fogSetting.getValue();
   }

   private boolean terrainEndVisible(Float value) {
      return (Boolean)this.fogSetting.getValue() && (Boolean)this.fogTerrainSetting.getValue();
   }

   private boolean terrainStartVisible(Float value) {
      return (Boolean)this.fogSetting.getValue() && (Boolean)this.fogTerrainSetting.getValue();
   }

   private boolean fogTerrainVisible(Boolean value) {
      return (Boolean)this.fogSetting.getValue();
   }

   static {
      long time = 6019684943486039394L;
      long time2 = 6019684943486038706L;
      byte value = -1;
   }
}
