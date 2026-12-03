package lalahack.mod.render.shaders;

import java.lang.reflect.Method;
public class IrisPackReflector {
   final Method method = Class.forName("net.irisshaders.iris.Iris").getMethod("getCurrentPack");
   private final Class typeValue = Class.forName("net.irisshaders.iris.shaderpack.ShaderPack");
   final Method getLanguageMapMethod = this.typeValue.getMethod("getLanguageMap");
   final Method getShaderPackOptionsMethod = this.typeValue.getMethod("getShaderPackOptions");
   final Method getOptionValuesMethod = Class.forName("net.irisshaders.iris.shaderpack.option.ShaderPackOptions").getMethod("getOptionValues");
   final Method getOptionSetMethod = Class.forName("net.irisshaders.iris.shaderpack.option.ShaderPackOptions").getMethod("getOptionSet");
   final Method getStringOptionsMethod = Class.forName("net.irisshaders.iris.shaderpack.option.OptionSet").getMethod("getStringOptions");
   final Method getStringValueOrDefaultMethod = Class.forName("net.irisshaders.iris.shaderpack.option.values.OptionValues")
      .getMethod("getStringValueOrDefault", String.class);

   IrisPackReflector() throws ReflectiveOperationException {
   }
}
