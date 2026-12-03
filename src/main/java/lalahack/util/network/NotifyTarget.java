package lalahack.util.network;

public enum NotifyTarget {
   Chat, Hud, Both, Modern;
   private static final NotifyTarget[] notifyTargetArray = getAllValues();

   private static NotifyTarget[] getAllValues() {
      return new NotifyTarget[]{Chat, Hud, Both, Modern};
   }
}
