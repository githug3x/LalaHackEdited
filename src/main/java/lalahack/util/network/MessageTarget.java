package lalahack.util.network;

public enum MessageTarget {
   CHAT, HUD, NONE;
   private static final MessageTarget[] messageTargetArray = getAllTargets();

   private static MessageTarget[] getAllTargets() {
      return new MessageTarget[]{CHAT, HUD, NONE};
   }
}
