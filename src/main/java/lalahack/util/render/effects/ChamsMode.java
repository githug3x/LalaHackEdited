package lalahack.util.render.effects;

public enum ChamsMode {
   SOLID, GLOW, OVERLAY, MULTILAYER;
   private static final ChamsMode[] chamsModeArray = getAllValues();

   private static ChamsMode[] getAllValues() {
      return new ChamsMode[]{SOLID, GLOW, OVERLAY, MULTILAYER};
   }
}
