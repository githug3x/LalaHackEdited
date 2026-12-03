package lalahack.util.misc.support;

public enum AntiHungerMode {
   OFF, SPRINT_PACKET;
   private static final AntiHungerMode[] antiHungerModeArray = getAllModes();

   private static AntiHungerMode[] getAllModes() {
      return new AntiHungerMode[]{OFF, SPRINT_PACKET};
   }
}
