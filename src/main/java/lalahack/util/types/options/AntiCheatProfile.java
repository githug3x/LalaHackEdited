package lalahack.util.types.options;

public enum AntiCheatProfile {
   NORMAL, INTAVE, GRIM;
   private static final AntiCheatProfile[] antiCheatProfileArray = getAllValues();

   private static AntiCheatProfile[] getAllValues() {
      return new AntiCheatProfile[]{NORMAL, INTAVE, GRIM};
   }
}
