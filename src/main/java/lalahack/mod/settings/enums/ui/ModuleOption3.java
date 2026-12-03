package lalahack.mod.settings.enums.ui;

public enum ModuleOption3 {
   GENERAL, BREAK, SPECIAL, MINING, RENDER;
   private static final ModuleOption3[] moduleOption3Array = getOptions();

   private static ModuleOption3[] getOptions() {
      return new ModuleOption3[]{GENERAL, BREAK, SPECIAL, MINING, RENDER};
   }
}
