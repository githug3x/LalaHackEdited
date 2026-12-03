package lalahack.mod.settings.enums.render;

public enum SkinModel {
   AUTO, DEFAULT, SLIM;
   private static final SkinModel[] skinModelArray = getValues();

   private static SkinModel[] getValues() {
      return new SkinModel[]{AUTO, DEFAULT, SLIM};
   }
}
