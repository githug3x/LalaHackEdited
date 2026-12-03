package bichi.event.system;
import java.lang.reflect.Method;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import lalahack.mod.modules.support.Module;
public class EventBus {
   private final Map<Class<?>, CopyOnWriteArrayList<Listener>> listeners = new ConcurrentHashMap<>();

   public void register(Object host) {
      this.register(host, host.getClass());
   }

   public void unregister(Object host) {
      for (CopyOnWriteArrayList<Listener> entries : this.listeners.values()) {
         entries.removeIf(listener -> listener.getHost().equals(host));
      }
   }

   public boolean post(lalahack.api.events.base.Event event) {
      List<Listener> entries = this.listeners.get(event.getClass());
      if (entries == null) {
         return false;
      }
      for (Listener listener : entries) {
         listener.invoke(event);
         if (event.isCancelled()) {
            return true;
         }
      }
      return false;
   }

   private void register(Object host, Class<?> type) {
      for (Method method : type.getDeclaredMethods()) {
         if (method.getAnnotation(Subscribe.class) != null && method.getParameterCount() == 1) {
            Class<?> eventType = method.getParameterTypes()[0];
            method.setAccessible(true);
            Listener listener = Listener.of(host, this.resolvePriority(host, eventType), method);
            List<Listener> entries = this.listeners.computeIfAbsent(eventType, key -> new CopyOnWriteArrayList<>());
            this.register(entries, listener);
         }
      }
      if (type.getSuperclass() != null) {
         this.register(host, type.getSuperclass());
      }
   }

   private void register(List<Listener> entries, Listener listener) {
      int index = 0;
      for (Listener current : entries) {
         if (listener.priority() > current.priority()) {
            break;
         }
         index++;
      }
      entries.add(index, listener);
   }

   private int resolvePriority(Object host, Class<?> eventType) {
      return host instanceof Module module ? module.getEventPriority(eventType) : 0;
   }
}
