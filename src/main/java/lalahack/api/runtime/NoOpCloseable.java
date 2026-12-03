package lalahack.api.runtime;

public final class NoOpCloseable implements AutoCloseable {
   public static final NoOpCloseable constantValue = new NoOpCloseable();

   private NoOpCloseable() {
   }

   @Override
   public void close() {
   }
}
