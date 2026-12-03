package lalahack.util.types.enums;

public enum InteractMode {
   NONE, CANCEL, DELAY;
   private static final InteractMode[] interactModeArray = getAllValues();

   private static InteractMode[] getAllValues() {
      return new InteractMode[]{NONE, CANCEL, DELAY};
   }
}
