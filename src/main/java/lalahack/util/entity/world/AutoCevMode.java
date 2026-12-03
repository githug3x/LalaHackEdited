package lalahack.util.entity.world;

public enum AutoCevMode {
   CEV, CEV_CLEAR, CIV, CIV_CLEAR;
   private static final AutoCevMode[] autoCevModeArray = getValues();

   private static AutoCevMode[] getValues() {
      return new AutoCevMode[]{CEV, CEV_CLEAR, CIV, CIV_CLEAR};
   }
}
