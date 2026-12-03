package bichi.bootstrap;
import java.util.concurrent.atomic.AtomicBoolean;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.ModInitializer;

public final class OyVeyEntrypoint implements ModInitializer, ClientModInitializer {
   private static final Object DELEGATE = createDelegate();
   private static final AtomicBoolean COMMON_INITIALIZED = new AtomicBoolean();
   private static final AtomicBoolean CLIENT_INITIALIZED = new AtomicBoolean();

   public void onInitialize() {
      initializeCommon();
   }

   public void onInitializeClient() {
      initializeCommon();
      if (CLIENT_INITIALIZED.compareAndSet(false, true)) {
         invoke("onInitializeClient");
      }
   }

   private static void initializeCommon() {
      if (COMMON_INITIALIZED.compareAndSet(false, true)) {
         invoke("onInitialize");
      }
   }
   private static void invoke(String method) {
      try {
         DELEGATE.getClass().getMethod(method).invoke(DELEGATE);
      } catch (ReflectiveOperationException e) {
         throw new IllegalStateException(e);
      }
   }

   private static Object createDelegate() {
      try {
         Class<?> type = Class.forName("lalahack.LaLaHack");
         var constructor = type.getDeclaredConstructor();
         constructor.setAccessible(true);
         return constructor.newInstance();
      } catch (ReflectiveOperationException e) {
         throw new IllegalStateException(e);
      }
   }}
