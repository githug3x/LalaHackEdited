package lalahack.util.domain.common.integration;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
public class IrisReflectionCache {
   final Method method = Class.forName("net.irisshaders.iris.Iris").getMethod("isPackInUseQuick");
   final Method shadowsRenderingMethod = Class.forName("net.irisshaders.iris.shadows.ShadowRenderingState").getMethod("areShadowsCurrentlyBeingRendered");
   final Class typeValue = Class.forName("net.irisshaders.iris.pipeline.IrisRenderingPipeline");
   final Method pipelineManagerMethod = Class.forName("net.irisshaders.iris.Iris").getMethod("getPipelineManager");
   final Method pipelineMethod = Class.forName("net.irisshaders.iris.pipeline.PipelineManager").getMethod("getPipeline");
   final Method setMainBoundMethod = this.typeValue.getMethod("setIsMainBound", boolean.class);
   final Method bindDefaultMethod = this.typeValue.getMethod("bindDefault");
   final Field field = this.typeValue.getDeclaredField("isMainBound");

   IrisReflectionCache() throws ReflectiveOperationException {
      this.field.setAccessible(true);
   }
}
