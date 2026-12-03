package lalahack.mod.settings.enums.ui;

public enum ConfigScope {
   GENERAL, SERVER, CLIENT;
   private static final ConfigScope[] configScopeArray = getAllValues();

   private static ConfigScope[] getAllValues() {
      return new ConfigScope[]{GENERAL, SERVER, CLIENT};
   }
}
