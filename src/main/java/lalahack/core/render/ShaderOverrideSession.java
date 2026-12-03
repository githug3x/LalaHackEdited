package lalahack.core.render;

public interface ShaderOverrideSession extends AutoCloseable {
   @Override
   void close() throws ReflectiveOperationException;
}
