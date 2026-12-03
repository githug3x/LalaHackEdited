package lalahack.util.misc.support;

public enum BypassMode {
   UpdatedNCP, Strict, NCP, OldNCP, Hypixel2K22, Packet, Ground, BBTT;
   private static final BypassMode[] bypassModeArray = getAllValues();

   private static BypassMode[] getAllValues() {
      return new BypassMode[]{UpdatedNCP, Strict, NCP, OldNCP, Hypixel2K22, Packet, Ground, BBTT};
   }
}
