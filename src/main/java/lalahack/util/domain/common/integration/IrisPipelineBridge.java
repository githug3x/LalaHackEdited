package lalahack.util.domain.common.integration;

import java.util.Optional;
import net.fabricmc.loader.api.FabricLoader;
import lalahack.core.render.ShaderOverrideSession;

public final class IrisPipelineBridge {
   private static final ShaderOverrideSession constantValue = IrisPipelineBridge::emptyOverrideSession;
   private static IrisReflectionCache irisReflectionCache;

   private IrisPipelineBridge() {
   }

   public static boolean isShaderPackActive() throws ReflectiveOperationException {
      if (!FabricLoader.getInstance().isModLoaded("iris")) {
         return false;
      } else {
         if (irisReflectionCache == null) {
            irisReflectionCache = new IrisReflectionCache();
         }

         return (Boolean)irisReflectionCache.method.invoke(null);
      }
   }

   public static boolean isDeferredActive() throws ReflectiveOperationException {
      if (!FabricLoader.getInstance().isModLoaded("iris")) {
         return false;
      } else {
         if (irisReflectionCache == null) {
            irisReflectionCache = new IrisReflectionCache();
         }

         return (Boolean)irisReflectionCache.shadowsRenderingMethod.invoke(null);
      }
   }

   public static ShaderOverrideSession beginShaderOverride() throws ReflectiveOperationException {
      if (!FabricLoader.getInstance().isModLoaded("iris")) {
         return constantValue;
      } else {
         if (irisReflectionCache == null) {
            irisReflectionCache = new IrisReflectionCache();
         }

         Object object = irisReflectionCache.pipelineManagerMethod.invoke(null);
         Object object2 = ((Optional)irisReflectionCache.pipelineMethod.invoke(object)).orElse(null);
         if (!irisReflectionCache.typeValue.isInstance(object2)) {
            return constantValue;
         } else {
            boolean flag = irisReflectionCache.field.getBoolean(object2);
            irisReflectionCache.setMainBoundMethod.invoke(object2, false);
            return () -> toggleShaderOverridePause(object2, flag);
         }
      }
   }

   public static boolean isOverrideActive() throws ReflectiveOperationException {
      if (isShaderPackActive() && !isDeferredActive()) {
         Object object = irisReflectionCache.pipelineManagerMethod.invoke(null);
         Object object2 = ((Optional)irisReflectionCache.pipelineMethod.invoke(object)).orElse(null);
         if (!irisReflectionCache.typeValue.isInstance(object2)) {
            return false;
         } else {
            irisReflectionCache.bindDefaultMethod.invoke(object2);
            return true;
         }
      } else {
         return false;
      }
   }

   private static void toggleShaderOverridePause(Object object, boolean flag) throws ReflectiveOperationException {
      irisReflectionCache.setMainBoundMethod.invoke(object, flag);
   }

   private static void emptyOverrideSession() throws ReflectiveOperationException {
   }
}
