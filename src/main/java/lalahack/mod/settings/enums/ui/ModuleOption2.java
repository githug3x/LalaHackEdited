package lalahack.mod.settings.enums.ui;

public enum ModuleOption2 {
   GENERAL, CALC, ROTATION, RENDER;
   private static final ModuleOption2[] moduleOption2Array = getAllValues();

   private static ModuleOption2[] getAllValues() {
      return new ModuleOption2[]{GENERAL, CALC, ROTATION, RENDER};
   }
}
