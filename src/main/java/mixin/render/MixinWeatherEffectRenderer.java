package mixin.render;
import net.minecraft.client.render.state.WeatherRenderState;
import net.minecraft.world.World;
import net.minecraft.util.math.BlockPos.Mutable;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.MathHelper;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.option.GraphicsMode;
import net.minecraft.util.math.random.Random;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.WeatherRendering;
import net.minecraft.client.render.WeatherRendering.Piece;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import lalahack.LaLaHack;
import lalahack.mod.modules.render.NoRenderModule;
import lalahack.mod.modules.render.WeatherModule;

@Mixin({WeatherRendering.class})
public class MixinWeatherEffectRenderer {
   @Inject(
      method = {"buildPrecipitationPieces(Lnet/minecraft/world/World;IFLnet/minecraft/util/math/Vec3d;Lnet/minecraft/client/render/state/WeatherRenderState;)V"},
      at = {@At("RETURN")}
   )
   private void lalahack$extractEarthhackWeather(World world, int index, float value, Vec3d vec, WeatherRenderState weatherRenderState, CallbackInfo callbackInfo) {
      WeatherModule weatherModule = (WeatherModule)LaLaHack.moduleManager.getModule(WeatherModule.class);
      if (weatherModule != null && weatherModule.isEnabled()) {
         int index2 = MinecraftClient.getInstance().options.getPreset().getValue() == GraphicsMode.FAST ? 5 : 10;
         weatherRenderState.radius = index2;
         weatherRenderState.intensity = (Float)weatherModule.floatSetting.getValue();
         weatherRenderState.rainPieces.clear();
         weatherRenderState.snowPieces.clear();
         int index3 = MathHelper.floor(vec.x);
         int index4 = MathHelper.floor(vec.y);
         int index5 = MathHelper.floor(vec.z);
         int index6 = (Integer)weatherModule.integerSetting.getValue();
         net.minecraft.util.math.BlockPos.Mutable mutable = new net.minecraft.util.math.BlockPos.Mutable();
         Random random = Random.create();

         for (int i = index5 - index2; i <= index5 + index2; i++) {
            for (int j = index3 - index2; j <= index3 + index2; j++) {
               if (world.getChunkManager().isChunkLoaded(j >> 4, i >> 4)) {
                  int index7 = index4 + index2;
                  int index8 = Math.max(world.getBottomY(), Math.min(index4 - index2, index6));
                  if (index7 <= index8) {
                     index7 = index8 + 16;
                  }

                  int index9 = j * j * 3121 + j * 45238971 ^ i * i * 418711 + i * 13761;
                  random.setSeed((long)index9);
                  int index10 = WorldRenderer.getLightmapCoordinates(world, mutable.set(j, Math.max(index4, index6), i));
                  if ((Boolean)weatherModule.booleanSetting.getValue()) {
                     float value2 = (float)(index & 511) + value;
                     float value3 = (float)(random.nextDouble() * (double)((float)index4 + value2) * 0.01 * random.nextGaussian());
                     float value4 = (float)(
                        (double)(-((float)(index & 511) + value)) / 512.0 + random.nextDouble() * (double)((float)index4 + value2) * random.nextGaussian() * 0.001
                     );
                     int index11 = LightmapTextureManager.pack((LightmapTextureManager.getBlockLightCoordinates(index10) * 3 + 15) / 4, (LightmapTextureManager.getSkyLightCoordinates(index10) * 3 + 15) / 4);
                     weatherRenderState.snowPieces.add(new net.minecraft.client.render.WeatherRendering.Piece(j, i, index8, index7, value3, value4, index11));
                  } else {
                     int index12 = index + index9 & 31;
                     float value5 = -(((float)index12 + value) / 32.0F) * (3.0F + random.nextFloat());
                     weatherRenderState.rainPieces.add(new net.minecraft.client.render.WeatherRendering.Piece(j, i, index8, index7, 0.0F, value5 % 32.0F, index10));
                  }
               }
            }
         }
      }
   }

   @Inject(
      method = {"renderPrecipitation(Lnet/minecraft/client/render/VertexConsumerProvider;Lnet/minecraft/util/math/Vec3d;Lnet/minecraft/client/render/state/WeatherRenderState;)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void lalahack$noWeather(VertexConsumerProvider vertexConsumerProvider, Vec3d vec, WeatherRenderState weatherRenderState, CallbackInfo callbackInfo) {
      NoRenderModule noRenderModule = NoRenderModule.getNoRenderModule();
      if (noRenderModule != null && NoRenderModule.isSettingActive(noRenderModule.weatherSetting)) {
         callbackInfo.cancel();
      }
   }
}
