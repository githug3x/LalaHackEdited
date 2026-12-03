package lalahack.util.types.enums;

public enum CapeType {
   CIALLO("ciallo.png"), CREEPER("creeper.png"), HAOCHEN("haochen.png"), MONV("monv.png"), RINAN("rinan.png"), XINGYE("xingye.png"), ZHENXUN("zhenxun.png");
   private final String label;
   private static final CapeType[] capeTypeArray = getAllCapes();

   private CapeType(String text) {
      this.label = text;
   }

   public String getLabel() {
      return this.label;
   }

   private static CapeType[] getAllCapes() {
      return new CapeType[]{CIALLO, CREEPER, HAOCHEN, MONV, RINAN, XINGYE, ZHENXUN};
   }
}
