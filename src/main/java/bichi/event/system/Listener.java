package bichi.event.system;
import java.lang.invoke.CallSite;
import java.lang.invoke.LambdaMetafactory;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.invoke.MethodHandles.Lookup;
import java.lang.reflect.Method;
import java.util.function.Consumer;
import lalahack.mod.modules.support.Module;
public class Listener {
   private final Object host;
   private final int priority;
   private final Consumer<Object> consumer;

   private Listener(Object host, int priority, Consumer<Object> consumer) {
      this.host = host;
      this.priority = priority;
      this.consumer = consumer;
   }

   public int priority() {
      return this.priority;
   }

   public static Listener of(Object object, int index, Method method) {
      return new Listener(object, index, buildLambdaMetafactory(object, method));
   }

   public void invoke(Object object) {
      if (this.host instanceof Module module && !module.hasSessionOwner()) {
         return;
      }

      this.consumer.accept(object);
   }

   public Object getHost() {
      return this.host;
   }

   private static Consumer<Object> buildLambdaMetafactory(Object object, Method method) {
      try {
         Lookup lookup = MethodHandles.privateLookupIn(object.getClass(), MethodHandles.lookup());
         CallSite callSite = LambdaMetafactory.metafactory(
            lookup,
            "accept",
            MethodType.methodType(Consumer.class, object.getClass()),
            MethodType.methodType(void.class, Object.class),
            lookup.unreflect(method),
            MethodType.methodType(void.class, method.getParameterTypes()[0])
         );
         MethodHandle methodHandle = callSite.getTarget();
         return (Consumer)methodHandle.invoke((Object)object);
      } catch (Throwable cause) {
         throw new RuntimeException("Failed to build lambda from %s method".formatted(method.getName()), cause);
      }
   }
}
