package lalahack.mod.settings.enums.ui;

public enum ModuleOption4 {
   MAIN, INTERACTION, CALCULATIONS, BASE, PREDICTION, RENDER;
   private static final ModuleOption4[] moduleOption4Array = getAllOptions();

   private static ModuleOption4[] getAllOptions() {
      return new ModuleOption4[]{MAIN, INTERACTION, CALCULATIONS, BASE, PREDICTION, RENDER};
   }
}
