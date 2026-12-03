package lalahack.util.types.settings;

public enum ModuleOption {
   GENERAL, CHECK, PLACE, ROTATION, RENDER;
   private static final ModuleOption[] moduleOptionArray = getAllOptions();

   private static ModuleOption[] getAllOptions() {
      return new ModuleOption[]{GENERAL, CHECK, PLACE, ROTATION, RENDER};
   }
}
