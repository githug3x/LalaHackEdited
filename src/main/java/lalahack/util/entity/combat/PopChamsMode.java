package lalahack.util.entity.combat;

public enum PopChamsMode {
   FADE, SHRINK, ALL;
   private static final PopChamsMode[] popChamsModeArray = buildValuesArray();

   private static PopChamsMode[] buildValuesArray() {
      return new PopChamsMode[]{FADE, SHRINK, ALL};
   }
}
